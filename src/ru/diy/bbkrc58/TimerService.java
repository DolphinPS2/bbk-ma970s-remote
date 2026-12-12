package ru.diy.bbkrc58;

import android.app.*;
import android.content.*;
import android.hardware.ConsumerIrManager;
import android.os.*;

public class TimerService extends Service {
    public static final String ACT_START = "ru.diy.bbkrc58.TIMER_START";
    public static final String ACT_STOP  = "ru.diy.bbkrc58.TIMER_STOP";
    public static final String ACT_WAKE  = "ru.diy.bbkrc58.TIMER_WAKE";
    public static final String ACT_TICK  = "ru.diy.bbkrc58.TIMER_TICK";
    private static final String CH_ID    = "bbk_timer_ch";

    public static long endElapsedMs = 0;
    public static boolean isWakeMode = false;
    public static boolean isSoftFade = false;

    private final Handler h = new Handler(Looper.getMainLooper());
    private PowerManager.WakeLock wl;
    private int lastFadeStep = -1;

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (endElapsedMs <= 0) return;
            long remMs = endElapsedMs - SystemClock.elapsedRealtime();
            int remSec = (int) Math.max(0, (remMs + 500L) / 1000L);

            if (remSec > 0) {
                if (!isWakeMode && isSoftFade && remSec <= 180) {
                    int step = (180 - remSec) / 20;
                    if (step > lastFadeStep) {
                        lastFadeStep = step;
                        sendIr(Rc58Codes.VOL_DN);
                    }
                }
                sendBroadcast(new Intent(ACT_TICK).setPackage(getPackageName())
                    .putExtra("rem", remSec).putExtra("wake", isWakeMode));
                if (remSec % 10 == 0 || remSec <= 10) updateNotif(remSec);
                h.postDelayed(this, 1000L);
            } else {
                vibe(80);
                sendIr(Rc58Codes.STANDBY);
                sendBroadcast(new Intent(ACT_TICK).setPackage(getPackageName())
                    .putExtra("rem", 0).putExtra("wake", false).putExtra("done", true).putExtra("wasWake", isWakeMode));
                stopAll();
            }
        }
    };

    @Override public int onStartCommand(Intent i, int flags, int startId) {
        if (i == null) return START_NOT_STICKY;
        String act = i.getAction();
        if (ACT_STOP.equals(act)) {
            stopAll();
            return START_NOT_STICKY;
        }
        if (ACT_START.equals(act)) {
            int sec = i.getIntExtra("sec", 0);
            isWakeMode = i.getBooleanExtra("wake", false);
            isSoftFade = i.getBooleanExtra("fade", false);
            lastFadeStep = -1;
            endElapsedMs = SystemClock.elapsedRealtime() + sec * 1000L;

            startForeground(101, buildNotif(sec));
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            if (pm != null) {
                if (wl == null) wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "bbk:fgs_timer");
                if (!wl.isHeld()) wl.acquire((sec + 20) * 1000L);
            }
            scheduleExact(endElapsedMs);
            if (!isWakeMode && isSoftFade && sec > 180) scheduleExact(endElapsedMs - 180_000L);
            h.removeCallbacks(tick);
            h.post(tick);
        } else if (ACT_WAKE.equals(act)) {
            h.removeCallbacks(tick);
            h.post(tick);
        }
        return START_STICKY;
    }

    private void scheduleExact(long triggerAt) {
        AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
        if (am == null) return;
        PendingIntent pi = PendingIntent.getService(this, (int) (triggerAt % 100000),
            new Intent(this, TimerService.class).setAction(ACT_WAKE),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        try {
            if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi);
            else am.setExact(AlarmManager.ELAPSED_REALTIME_WAKEUP, triggerAt, pi);
        } catch (Exception ignored) {}
    }

    private void stopAll() {
        h.removeCallbacks(tick);
        endElapsedMs = 0;
        if (wl != null && wl.isHeld()) wl.release();
        stopForeground(true);
        stopSelf();
    }

    private Notification buildNotif(int sec) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= 26 && nm != null && nm.getNotificationChannel(CH_ID) == null) {
            NotificationChannel ch = new NotificationChannel(CH_ID, "Таймер BBK MA-970S", NotificationManager.IMPORTANCE_LOW);
            nm.createNotificationChannel(ch);
        }
        PendingIntent openPi = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class), PendingIntent.FLAG_IMMUTABLE);
        Notification.Builder b = (Build.VERSION.SDK_INT >= 26) ? new Notification.Builder(this, CH_ID) : new Notification.Builder(this);
        return b.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle(isWakeMode ? "Будильник BBK MA-970S" : "Таймер сна BBK MA-970S")
            .setContentText("Осталось: " + SleepModalView.formatTime(sec))
            .setContentIntent(openPi).setOngoing(true).build();
    }

    private void updateNotif(int sec) {
        NotificationManager nm = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (nm != null) nm.notify(101, buildNotif(sec));
    }

    private void sendIr(int cmd) {
        ConsumerIrManager ir = (ConsumerIrManager) getSystemService(CONSUMER_IR_SERVICE);
        if (ir == null || !ir.hasIrEmitter()) return;
        long full = (((long) (Rc58Codes.SYS_ADDR & 0xFFFF)) << 16) | (((long) (cmd & 0xFF)) << 8) | ((~cmd) & 0xFF);
        int[] pat = new int[67];
        pat[0] = 9000; pat[1] = 4500;
        for (int i = 31, k = 2; i >= 0; i--) {
            pat[k++] = 560;
            pat[k++] = (((full >> i) & 1L) == 1L) ? 1690 : 560;
        }
        pat[66] = 560;
        ir.transmit(Rc58Codes.CARRIER_HZ, pat);
    }

    private void vibe(int ms) {
        Vibrator v = (Vibrator) getSystemService(VIBRATOR_SERVICE);
        if (v != null && v.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= 26) v.vibrate(VibrationEffect.createOneShot(ms, -1));
            else v.vibrate(ms);
        }
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
