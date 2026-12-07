package ru.diy.bbkrc58;

import android.app.Activity;
import android.content.Context;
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
    private final Handler h = new Handler(Looper.getMainLooper());
    private final SoundMacroEngine macro = new SoundMacroEngine();

    private int themeIdx = 0;
    private String lastTx = null;
    private boolean nightDim = false;
    private boolean curfewEnabled = true;
    private int remSec = 0;
    private PowerManager.WakeLock wakeLock;
    private boolean softFade = true;
    private boolean wakeMode = false;

    private final Runnable secondTick = new Runnable() {
        @Override public void run() {
            if (remSec <= 0) return;
            remSec--;
            if (modal != null) modal.updateClock(remSec, wakeMode);
            if (remSec > 0) {
                if (!wakeMode && softFade && remSec <= 180 && remSec % 20 == 0) tx("ЗАТУХАНИЕ VOL-", Rc58Codes.VOL_DN);
                if (remSec % 5 == 0 || remSec <= 10) {
                    header.setCustomStatus((wakeMode ? "БУДИЛЬНИК: " : "СОН: ") + SleepModalView.formatTime(remSec));
                }
                h.postDelayed(this, 1000);
            } else {
                vibe(80);
                tx(wakeMode ? "БУДИЛЬНИК (ВКЛ)" : "АВТО-ВЫКЛ (СОН)", Rc58Codes.STANDBY);
                if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
                if (modal != null) modal.updateClock(0, false);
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
        render(false);
    }

    @Override protected void onResume() { super.onResume(); shaker.start(); }
    @Override protected void onPause()  { shaker.stop(); super.onPause(); }

    private void switchThemeSmooth(int idx) {
        if (themeIdx == idx) return;
        vibe(35); themeIdx = idx; ThemeManager.setIdx(this, idx);
        if (mainUi != null) mainUi.animate().alpha(0.35f).setDuration(110).withEndAction(() -> render(true)).start();
        else render(false);
    }

    private void openModal(boolean alarmTab) {
        if (modal != null) return;
        vibe(35);
        float d = getResources().getDisplayMetrics().density;
        ThemeManager.Skin s = ThemeManager.SKINS[themeIdx];
        modal = new SleepModalView(this, s, d, remSec, wakeMode, softFade, alarmTab, new SleepModalView.Listener() {
            @Override public void onStartCountdown(int seconds, boolean fade, boolean isAlarm) {
                vibe(45); h.removeCallbacks(secondTick);
                remSec = seconds; wakeMode = isAlarm;
                if (wakeLock == null) {
                    PowerManager pm = (PowerManager) getSystemService(Context.POWER_SERVICE);
                    if (pm != null) wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "bbk:timer");
                }
                if (wakeLock != null && !wakeLock.isHeld()) wakeLock.acquire((seconds + 15) * 1000L);
                if (!isAlarm) softFade = fade;
                modal.updateClock(remSec, wakeMode);
                header.setCustomStatus((isAlarm ? "БУДИЛЬНИК: " : "СОН: ") + SleepModalView.formatTime(remSec));
                h.postDelayed(secondTick, 1000);
            }
            @Override public void onCancel() {
                vibe(30); h.removeCallbacks(secondTick);
                remSec = 0; wakeMode = false;
                if (wakeLock != null && wakeLock.isHeld()) wakeLock.release();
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
