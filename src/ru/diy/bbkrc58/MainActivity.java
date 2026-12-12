package ru.diy.bbkrc58;

import android.app.Activity;
import android.content.*;
import android.content.pm.PackageManager;
import android.graphics.drawable.GradientDrawable;
import android.hardware.ConsumerIrManager;
import android.os.*;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {
    private ConsumerIrManager ir;
    private Vibrator vib;
    private VfdHeaderView header;
    private ShakeDetector shaker;
    private FrameLayout frameRoot;
    private LinearLayout mainUi;
    private SleepModalView modal;
    private final SoundMacroEngine macro = new SoundMacroEngine();

    private int themeIdx = 0;
    private String lastTx = null;
    private boolean nightDim = false;
    private boolean curfewEnabled = true;
    private int remSec = 0;
    private boolean softFade = true;
    private boolean wakeMode = false;

    private final BroadcastReceiver tickRx = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            remSec = i.getIntExtra("rem", 0);
            wakeMode = i.getBooleanExtra("wake", false);
            if (modal != null) modal.updateClock(remSec, wakeMode);
            if (remSec > 0) {
                if (remSec % 5 == 0 || remSec <= 10) {
                    header.setCustomStatus((wakeMode ? "БУДИЛЬНИК: " : "СОН: ") + SleepModalView.formatTime(remSec));
                }
            } else if (i.getBooleanExtra("done", false)) {
                boolean wasWake = i.getBooleanExtra("wasWake", false);
                header.showTx(wasWake ? "БУДИЛЬНИК (ВКЛ)" : "АВТО-ВЫКЛ (СОН)", Rc58Codes.STANDBY);
            }
        }
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        ir = (ConsumerIrManager) getSystemService(Context.CONSUMER_IR_SERVICE);
        vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        themeIdx = ThemeManager.getIdx(this);
        curfewEnabled = getSharedPreferences("bbk_rc58_prefs", MODE_PRIVATE).getBoolean("curfew_on", true);
        shaker = new ShakeDetector(this, () -> { if (modal == null) switchThemeSmooth((themeIdx + 1) % ThemeManager.SKINS.length); });
        syncFromService();
        render(false);
    }

    private void syncFromService() {
        if (TimerService.endElapsedMs > 0) {
            long remMs = TimerService.endElapsedMs - SystemClock.elapsedRealtime();
            remSec = (int) Math.max(0, (remMs + 500L) / 1000L);
            wakeMode = TimerService.isWakeMode;
            softFade = TimerService.isSoftFade;
        } else {
            remSec = 0;
            wakeMode = false;
        }
    }

    @Override protected void onResume() {
        super.onResume();
        shaker.start();
        syncFromService();
        if (modal != null) modal.updateClock(remSec, wakeMode);
        if (header != null) {
            if (remSec > 0) header.setCustomStatus((wakeMode ? "БУДИЛЬНИК: " : "СОН: ") + SleepModalView.formatTime(remSec));
            else header.setCustomStatus("ТАЙМЕР ЗАВЕРШЁН (00:00:00)");
        }
        IntentFilter f = new IntentFilter(TimerService.ACT_TICK);
        if (Build.VERSION.SDK_INT >= 33) registerReceiver(tickRx, f, Context.RECEIVER_NOT_EXPORTED);
        else registerReceiver(tickRx, f);
    }

    @Override protected void onPause() {
        try { unregisterReceiver(tickRx); } catch (Exception ignored) {}
        shaker.stop();
        super.onPause();
    }

    private void switchThemeSmooth(int idx) {
        if (themeIdx == idx) return;
        vibe(35); themeIdx = idx; ThemeManager.setIdx(this, idx);
        if (mainUi != null) mainUi.animate().alpha(0.35f).setDuration(110).withEndAction(() -> render(true)).start();
        else render(false);
    }

    private void openModal(boolean alarmTab) {
        if (modal != null) return;
        vibe(35);
        syncFromService();
        float d = getResources().getDisplayMetrics().density;
        ThemeManager.Skin s = ThemeManager.SKINS[themeIdx];
        modal = new SleepModalView(this, s, d, remSec, wakeMode, softFade, alarmTab, new SleepModalView.Listener() {
            @Override public void onStartCountdown(int seconds, boolean fade, boolean isAlarm) {
                vibe(45);
                if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
                    requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 10);
                }
                remSec = seconds; wakeMode = isAlarm;
                if (!isAlarm) softFade = fade;
                Intent svc = new Intent(MainActivity.this, TimerService.class).setAction(TimerService.ACT_START)
                    .putExtra("sec", seconds).putExtra("fade", fade).putExtra("wake", isAlarm);
                if (Build.VERSION.SDK_INT >= 26) startForegroundService(svc);
                else startService(svc);
                modal.updateClock(remSec, wakeMode);
                header.setCustomStatus((isAlarm ? "БУДИЛЬНИК: " : "СОН: ") + SleepModalView.formatTime(remSec));
            }
            @Override public void onCancel() {
                vibe(30);
                startService(new Intent(MainActivity.this, TimerService.class).setAction(TimerService.ACT_STOP));
                remSec = 0; wakeMode = false;
                modal.updateClock(0, false);
                header.setCustomStatus("ТАЙМЕР ОТМЕНЁН");
            }
            @Override public void onClose() { closeModal(); }
        });
        modal.setAlpha(0f);
        frameRoot.addView(modal, new FrameLayout.LayoutParams(-1, -1));
        modal.animate().alpha(1f).setDuration(200).start();
    }

    private void closeModal() {
        if (modal == null) return;
        vibe(25); View m = modal; modal = null;
        m.animate().alpha(0f).setDuration(160).withEndAction(() -> frameRoot.removeView(m)).start();
    }

    @Override public void onBackPressed() {
        if (modal != null) closeModal();
        else super.onBackPressed();
    }

    private void render(boolean fadeIn) {
        ThemeManager.Skin s = ThemeManager.SKINS[themeIdx];
        float d = getResources().getDisplayMetrics().density;
        if (Build.VERSION.SDK_INT >= 21) {
            getWindow().setStatusBarColor(s.bgTop);
            getWindow().setNavigationBarColor(s.bgBot);
        }

        frameRoot = new FrameLayout(this);
        mainUi = new LinearLayout(this);
        mainUi.setOrientation(LinearLayout.VERTICAL);
        mainUi.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{s.bgTop, s.bgBot}));
        int p = Math.round(12 * d);
        mainUi.setPadding(p, Math.round(8 * d), p, p);

        boolean hasIr = (ir != null && ir.hasIrEmitter());
        header = new VfdHeaderView(this, themeIdx, hasIr, lastTx, d, new VfdHeaderView.Callbacks() {
            @Override public void onSelectTheme(int idx) { switchThemeSmooth(idx); }
            @Override public void onOpenModal(boolean alarmTab) { openModal(alarmTab); }
            @Override public void onToggleNightDim() {
                vibe(25); nightDim = !nightDim;
                mainUi.animate().alpha(nightDim ? 0.38f : 1.0f).setDuration(220).start();
                header.setCustomStatus(nightDim ? "НОЧНОЙ КИНО-РЕЖИМ" : "ЯРКОСТЬ: 100%");
            }
        });
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.setMargins(0, 0, 0, Math.round(7 * d));
        header.setLayoutParams(hp);
        mainUi.addView(header);

        RemoteDeckView deck = new RemoteDeckView(this, s, d, curfewEnabled, new RemoteDeckView.OnCmd() {
            @Override public void send(String name, int cmd, int vibeMs) {
                if (cmd == Rc58Codes.VOL_UP && curfewEnabled && SoundMacroEngine.isCurfewTime()) {
                    vibe(50);
                    header.setCustomStatus("КОМЕНД. ЧАС (23-07): MAX VOL=1");
                    return;
                }
                vibe(vibeMs); tx(name, cmd);
            }
            @Override public void onPowerHold() { openModal(false); }
            @Override public void onMacroStart() {
                vibe(45);
                macro.runDailyStart(curfewEnabled, (lbl, cmd, last) -> {
                    vibe(last ? 45 : 14); txRaw(cmd);
                    header.setCustomStatus(last ? "ГОТОВО: " + lbl : lbl);
                });
            }
            @Override public void onMacroNight1() {
                vibe(45);
                macro.runNightMaxOne((lbl, cmd, last) -> {
                    vibe(last ? 45 : 14); txRaw(cmd);
                    header.setCustomStatus(last ? "НОЧЬ: ГРОМКОСТЬ = 1" : lbl);
                });
            }
            @Override public void onToggleCurfew() {
                vibe(35); curfewEnabled = !curfewEnabled;
                getSharedPreferences("bbk_rc58_prefs", MODE_PRIVATE).edit().putBoolean("curfew_on", curfewEnabled).apply();
                lastTx = curfewEnabled ? "КОМЕНД. ЧАС ВКЛ (23:00-07:00)" : "КОМЕНД. ЧАС ВЫКЛ";
                render(false);
            }
        });
        deck.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1f));
        mainUi.addView(deck);

        float targetAlpha = nightDim ? 0.38f : 1.0f;
        mainUi.setAlpha(fadeIn ? 0.25f : targetAlpha);
        frameRoot.addView(mainUi, new FrameLayout.LayoutParams(-1, -1));
        setContentView(frameRoot);
        if (fadeIn) mainUi.animate().alpha(targetAlpha).setDuration(220).start();
    }

    private void tx(String name, int cmd) {
        txRaw(cmd);
        lastTx = (remSec > 0)
            ? String.format("TX: %-7s [0x%02X] • %s", name, cmd, SleepModalView.formatTime(remSec))
            : String.format("СИГНАЛ: %-11s [0x%02X]", name, cmd);
        header.showTx(name, cmd);
    }

    private void txRaw(int cmd) {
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
        if (vib != null && vib.hasVibrator()) {
            if (Build.VERSION.SDK_INT >= 26) vib.vibrate(VibrationEffect.createOneShot(ms, -1));
            else vib.vibrate(ms);
        }
    }
}
