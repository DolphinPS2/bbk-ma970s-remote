package ru.diy.bbkrc58;

import android.os.Handler;
import android.os.Looper;
import java.util.Calendar;

public final class SoundMacroEngine {
    public interface TxCallback {
        void sendStep(String stepLabel, int cmd, boolean isLast);
    }

    private final Handler h = new Handler(Looper.getMainLooper());
    private boolean running = false;

    public boolean isRunning() { return running; }

    public static boolean isCurfewTime() {
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        return (hour >= 23 || hour < 7);
    }

    public void runDailyStart(boolean curfewEnabled, TxCallback cb) {
        if (running) return;
        if (curfewEnabled && isCurfewTime()) {
            runNightMaxOne(cb);
        } else {
            // +1 первый импульс на каждую функцию для активации индикации на экране ВВК:
            // 6x BASS+ (1 активация + 5 шагов), 6x TREB+ (1 + 5), 3x VOL+ (1 + 2)
            int[] seq = new int[]{
                Rc58Codes.BASS_UP, Rc58Codes.BASS_UP, Rc58Codes.BASS_UP, Rc58Codes.BASS_UP, Rc58Codes.BASS_UP, Rc58Codes.BASS_UP,
                Rc58Codes.TREB_UP, Rc58Codes.TREB_UP, Rc58Codes.TREB_UP, Rc58Codes.TREB_UP, Rc58Codes.TREB_UP, Rc58Codes.TREB_UP,
                Rc58Codes.VOL_UP, Rc58Codes.VOL_UP, Rc58Codes.VOL_UP
            };
            runSequence("СТАРТ +5/+5/+2", seq, cb);
        }
    }

    public void runNightMaxOne(TxCallback cb) {
        if (running) return;
        // 17x VOL- (1 активация + 16 шагов до 0) + 2x VOL+ (активация/шаг на 1)
        int[] seq = new int[19];
        for (int i = 0; i < 17; i++) seq[i] = Rc58Codes.VOL_DN;
        seq[17] = Rc58Codes.VOL_UP;
        seq[18] = Rc58Codes.VOL_UP;
        runSequence("НОЧЬ MAX=1", seq, cb);
    }

    private void runSequence(String title, int[] cmds, TxCallback cb) {
        running = true;
        long delayMs = 0L;
        for (int i = 0; i < cmds.length; i++) {
            final int step = i;
            final boolean last = (i == cmds.length - 1);
            if (i > 0) {
                delayMs += (cmds[i] != cmds[i - 1]) ? 460L : 280L;
            }
            h.postDelayed(() -> {
                cb.sendStep(title + " " + (step + 1) + "/" + cmds.length, cmds[step], last);
                if (last) running = false;
            }, delayMs);
        }
    }
}
