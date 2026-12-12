package ru.diy.bbkrc58;

import android.content.Context;
import android.graphics.Typeface;
import android.view.*;
import android.widget.*;
import java.util.Calendar;

public final class SleepModalView extends LinearLayout {
    public interface Listener {
        void onStartCountdown(int seconds, boolean softFade, boolean isAlarm);
        void onCancel();
        void onClose();
    }

    private final TextView clockTxt, statusSub, tabAlarm, tabSleep;
    private final LinearLayout card, contentBox;
    private final ThemeManager.Skin s;
    private final float d;
    private final Listener cb;
    private boolean isAlarmTab, softFadeOpt;
    private int alarmHour = 8, alarmMin = 0;
    private int sleepMins = 30;
    private int curRemSec = 0;
    private boolean curActiveAlarm = false;

    public SleepModalView(Context ctx, ThemeManager.Skin s, float d, int remSec, boolean activeAlarm, boolean curFade, boolean openAlarm, Listener cb) {
        super(ctx);
        this.s = s; this.d = d; this.cb = cb;
        this.isAlarmTab = openAlarm;
        this.softFadeOpt = curFade;
        this.curRemSec = remSec;
        this.curActiveAlarm = activeAlarm;

        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.HOUR_OF_DAY, 1);
        alarmHour = cal.get(Calendar.HOUR_OF_DAY);
        alarmMin = (cal.get(Calendar.MINUTE) / 15) * 15;

        setOrientation(VERTICAL);
        setBackgroundColor(0xF5050608);
        int pad = dp(12);
        setPadding(pad, dp(10), pad, dp(12));
        setOnClickListener(v -> {});

        card = new LinearLayout(ctx);
        card.setOrientation(VERTICAL);
        card.setPadding(pad, pad, pad, pad);
        card.setLayoutParams(new LayoutParams(-1, -1));

        LinearLayout tabs = new LinearLayout(ctx);
        tabs.setLayoutParams(new LayoutParams(-1, dp(50)));

        tabAlarm = UiFactory.label(ctx, "БУДИЛЬНИК", 0xFFFFFFFF, 14f, true);
        LayoutParams tlp1 = new LayoutParams(0, -1, 1f);
        tlp1.setMargins(0, 0, dp(8), 0);
        tabAlarm.setLayoutParams(tlp1);
        tabAlarm.setOnClickListener(v -> { if (!isAlarmTab) { isAlarmTab = true; rebuildBody(ctx); } });

        tabSleep = UiFactory.label(ctx, "ТАЙМЕР СНА", 0xFFFFFFFF, 14f, true);
        tabSleep.setLayoutParams(new LayoutParams(0, -1, 1f));
        tabSleep.setOnClickListener(v -> { if (isAlarmTab) { isAlarmTab = false; rebuildBody(ctx); } });

        tabs.addView(tabAlarm); tabs.addView(tabSleep);
        card.addView(tabs);

        LinearLayout disp = new LinearLayout(ctx);
        disp.setOrientation(VERTICAL); disp.setGravity(Gravity.CENTER);
        disp.setPadding(pad, dp(8), pad, dp(8));
        disp.setBackground(UiFactory.recess3D(s.vfdBot, 0xFF546E7A, dp(18), d));
        LayoutParams dlp = new LayoutParams(-1, -2);
        dlp.setMargins(0, dp(8), 0, dp(8));
        disp.setLayoutParams(dlp);

        clockTxt = UiFactory.label(ctx, formatTime(remSec), remSec > 0 ? (activeAlarm ? 0xFFFFD54F : 0xFFFF5252) : s.vfdTitle, 38f, true);
        clockTxt.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        disp.addView(clockTxt);

        statusSub = UiFactory.label(ctx, remSec > 0 ? (activeAlarm ? "БУДИЛЬНИК АКТИВЕН (ВКЛ 0x50)" : "ТАЙМЕР СНА АКТИВЕН (ВЫКЛ 0x50)") : "ВЫБЕРИТЕ ВРЕМЯ", s.vfdSub, 11f, true);
        disp.addView(statusSub);
        card.addView(disp);

        contentBox = new LinearLayout(ctx);
        contentBox.setOrientation(VERTICAL);
        contentBox.setLayoutParams(new LayoutParams(-1, 0, 1f));
        card.addView(contentBox);

        LinearLayout botRow = new LinearLayout(ctx);
        LayoutParams blp = new LayoutParams(-1, dp(50));
        blp.setMargins(0, dp(6), 0, 0);
        botRow.setLayoutParams(blp);
        TextView btnStop = UiFactory.label(ctx, "ОТМЕНИТЬ", 0xFFFFFFFF, 14f, true);
        btnStop.setBackground(UiFactory.bevel3D(0xFFC62828, 0xFF7F0000, 0xFFFF8A80, dp(15), d));
        LayoutParams slp = new LayoutParams(0, -1, 1f); slp.setMargins(0, 0, dp(8), 0);
        btnStop.setLayoutParams(slp); btnStop.setOnClickListener(v -> cb.onCancel());
        TextView btnClose = UiFactory.label(ctx, "К ПУЛЬТУ", s.btnTxt, 14.5f, true);
        btnClose.setBackground(UiFactory.bevel3D(s.btnTop, s.btnBot, s.btnBrd, dp(15), d));
        btnClose.setLayoutParams(new LayoutParams(0, -1, 1f)); btnClose.setOnClickListener(v -> cb.onClose());
        botRow.addView(btnStop); botRow.addView(btnClose);
        card.addView(botRow);
        addView(card);
        rebuildBody(ctx);
    }

    private void updateTabsStyle() {
        card.setBackground(UiFactory.bevel3D(s.panTop, s.panBot, isAlarmTab ? 0xFFFFCA28 : 0xFFFF5252, dp(22), d));
        if (isAlarmTab) {
            tabAlarm.setText("● БУДИЛЬНИК (ВКЛ)");
            tabAlarm.setTextColor(0xFF121016);
            tabAlarm.setBackground(UiFactory.bevel3D(0xFFFFD54F, 0xFFFF8F00, 0xFFFFFFFF, dp(14), d));
            tabAlarm.setAlpha(1.0f); tabAlarm.setElevation(10 * d);

            tabSleep.setText("ТАЙМЕР СНА");
            tabSleep.setTextColor(0xFFB0BEC5);
            tabSleep.setBackground(UiFactory.recess3D(s.vfdBot, 0xFF455A64, dp(14), d));
            tabSleep.setAlpha(0.55f); tabSleep.setElevation(0f);
        } else {
            tabSleep.setText("● ТАЙМЕР СНА (ВЫКЛ)");
            tabSleep.setTextColor(0xFFFFFFFF);
            tabSleep.setBackground(UiFactory.bevel3D(0xFFE53935, 0xFF9A0007, 0xFFFFFFFF, dp(14), d));
            tabSleep.setAlpha(1.0f); tabSleep.setElevation(10 * d);

            tabAlarm.setText("БУДИЛЬНИК");
            tabAlarm.setTextColor(0xFFB0BEC5);
            tabAlarm.setBackground(UiFactory.recess3D(s.vfdBot, 0xFF455A64, dp(14), d));
            tabAlarm.setAlpha(0.55f); tabAlarm.setElevation(0f);
        }
    }

    private void rebuildBody(Context ctx) {
        updateTabsStyle();
        contentBox.removeAllViews();
        if (!isAlarmTab) {
            contentBox.addView(gridRow(ctx, new String[]{"10 МИН", "15 МИН", "20 МИН"}, new int[]{10, 15, 20}, false));
            contentBox.addView(gridRow(ctx, new String[]{"30 МИН", "45 МИН", "60 МИН"}, new int[]{30, 45, 60}, false));
            contentBox.addView(gridRow(ctx, new String[]{"90 МИН", "2 ЧАСА", "3 ЧАСА"}, new int[]{90, 120, 180}, false));

            LinearLayout adj = new LinearLayout(ctx);
            LayoutParams alp = new LayoutParams(-1, dp(48));
            alp.setMargins(0, dp(2), 0, dp(4));
            adj.setLayoutParams(alp);

            TextView m1 = UiFactory.label(ctx, "−1М", s.btnTxt, 13.5f, true);
            m1.setBackground(UiFactory.bevel3D(s.btnTop, s.btnBot, s.btnBrd, dp(13), d));
            m1.setLayoutParams(new LayoutParams(0, -1, 0.85f));

            TextView tvMin = UiFactory.label(ctx, sleepMins + " МИН", 0xFFFF8A80, 18f, true);
            tvMin.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            tvMin.setLayoutParams(new LayoutParams(0, -1, 1.15f));

            TextView p1 = UiFactory.label(ctx, "+1М", s.btnTxt, 13.5f, true);
            p1.setBackground(UiFactory.bevel3D(s.btnTop, s.btnBot, s.btnBrd, dp(13), d));
            p1.setLayoutParams(new LayoutParams(0, -1, 0.85f));

            TextView btnGo = UiFactory.label(ctx, "СТАРТ", 0xFFFFFFFF, 13.5f, true);
            btnGo.setBackground(UiFactory.bevel3D(0xFFE53935, 0xFF9A0007, 0xFFFF8A80, dp(13), d));
            LayoutParams glp = new LayoutParams(0, -1, 1.05f); glp.setMargins(dp(6), 0, 0, 0);
            btnGo.setLayoutParams(glp);

            m1.setOnClickListener(v -> {
                if (curRemSec > 0 && !curActiveAlarm) {
                    int next = Math.max(60, curRemSec - 60);
                    sleepMins = Math.max(1, next / 60);
                    tvMin.setText(sleepMins + " МИН");
                    cb.onStartCountdown(next, softFadeOpt, false);
                } else {
                    sleepMins = Math.max(1, sleepMins - 1);
                    tvMin.setText(sleepMins + " МИН");
                }
            });
            p1.setOnClickListener(v -> {
                if (curRemSec > 0 && !curActiveAlarm) {
                    int next = Math.min(180 * 60, curRemSec + 60);
                    sleepMins = Math.max(1, next / 60);
                    tvMin.setText(sleepMins + " МИН");
                    cb.onStartCountdown(next, softFadeOpt, false);
                } else {
                    sleepMins = Math.min(180, sleepMins + 1);
                    tvMin.setText(sleepMins + " МИН");
                }
            });
            btnGo.setOnClickListener(v -> cb.onStartCountdown(sleepMins * 60, softFadeOpt, false));

            adj.addView(m1); adj.addView(tvMin); adj.addView(p1); adj.addView(btnGo);
            contentBox.addView(adj);

            TextView optFade = UiFactory.label(ctx,
                (softFadeOpt ? "☑ " : "☐ ") + "ЗАТУХАНИЕ ЗВУКА ВНИЗ ЗА 3 МИН ДО ВЫКЛ",
                softFadeOpt ? 0xFFFFD54F : s.btnTxt, 12f, true);
            optFade.setBackground(UiFactory.bevel3D(softFadeOpt ? 0xFF3A2E18 : s.btnTop, softFadeOpt ? 0xFF241C0E : s.btnBot, softFadeOpt ? 0xFFFFD54F : s.btnBrd, dp(14), d));
            LayoutParams olp = new LayoutParams(-1, dp(48));
            olp.setMargins(0, dp(2), 0, 0);
            optFade.setLayoutParams(olp);
            optFade.setOnClickListener(v -> { softFadeOpt = !softFadeOpt; rebuildBody(ctx); });
            contentBox.addView(optFade);
        } else {
            contentBox.addView(gridRow(ctx, new String[]{"10 МИН", "15 МИН", "20 МИН"}, new int[]{10, 15, 20}, true));
            contentBox.addView(gridRow(ctx, new String[]{"30 МИН", "40 МИН", "45 МИН"}, new int[]{30, 40, 45}, true));
            contentBox.addView(gridRow(ctx, new String[]{"60 МИН", "90 МИН", "120 МИН"}, new int[]{60, 90, 120}, true));

            LinearLayout tp = new LinearLayout(ctx);
            LayoutParams tplp = new LayoutParams(-1, dp(50));
            tplp.setMargins(0, dp(2), 0, 0);
            tp.setLayoutParams(tplp);

            TextView m15 = UiFactory.label(ctx, "−15М", s.btnTxt, 13f, true);
            m15.setBackground(UiFactory.bevel3D(s.btnTop, s.btnBot, s.btnBrd, dp(13), d));
            m15.setLayoutParams(new LayoutParams(0, -1, 0.85f));

            TextView tv = UiFactory.label(ctx, String.format("%02d:%02d", alarmHour, alarmMin), 0xFFFFD54F, 22f, true);
            tv.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            tv.setLayoutParams(new LayoutParams(0, -1, 1.1f));

            TextView p15 = UiFactory.label(ctx, "+15М", s.btnTxt, 13f, true);
            p15.setBackground(UiFactory.bevel3D(s.btnTop, s.btnBot, s.btnBrd, dp(13), d));
            p15.setLayoutParams(new LayoutParams(0, -1, 0.85f));

            TextView btnSet = UiFactory.label(ctx, "СТАРТ", 0xFF121016, 13.5f, true);
            btnSet.setBackground(UiFactory.bevel3D(0xFFFFCA28, 0xFFFF8F00, 0xFFFFE082, dp(13), d));
            LayoutParams slp = new LayoutParams(0, -1, 1.1f); slp.setMargins(dp(6), 0, 0, 0);
            btnSet.setLayoutParams(slp);

            m15.setOnClickListener(v -> { shift(-15); tv.setText(String.format("%02d:%02d", alarmHour, alarmMin)); });
            p15.setOnClickListener(v -> { shift(15); tv.setText(String.format("%02d:%02d", alarmHour, alarmMin)); });
            btnSet.setOnClickListener(v -> cb.onStartCountdown(calcSec(alarmHour, alarmMin), false, true));

            tp.addView(m15); tp.addView(tv); tp.addView(p15); tp.addView(btnSet);
            contentBox.addView(tp);
        }
    }

    private LinearLayout gridRow(Context ctx, String[] labels, int[] mins, boolean isAlarm) {
        LinearLayout r = new LinearLayout(ctx);
        LayoutParams rlp = new LayoutParams(-1, 0, 1f); rlp.setMargins(0, 0, 0, dp(6));
        r.setLayoutParams(rlp);
        for (int i = 0; i < mins.length; i++) {
            final int m = mins[i];
            TextView b = UiFactory.label(ctx, labels[i], s.btnTxt, 15f, true);
            b.setBackground(UiFactory.bevel3D(s.btnTop, s.btnBot, s.btnBrd, dp(14), d));
            LayoutParams lp = new LayoutParams(0, -1, 1f); if (i > 0) lp.setMargins(dp(7), 0, 0, 0);
            b.setLayoutParams(lp);
            b.setOnClickListener(v -> {
                if (!isAlarm) { sleepMins = m; rebuildBody(ctx); }
                cb.onStartCountdown(m * 60, !isAlarm && softFadeOpt, isAlarm);
            });
            r.addView(b);
        }
        return r;
    }

    private void shift(int delta) {
        int tot = (alarmHour * 60 + alarmMin + delta + 1440) % 1440;
        alarmHour = tot / 60; alarmMin = tot % 60;
    }

    private static int calcSec(int h, int m) {
        Calendar now = Calendar.getInstance(), tgt = (Calendar) now.clone();
        tgt.set(Calendar.HOUR_OF_DAY, h); tgt.set(Calendar.MINUTE, m); tgt.set(Calendar.SECOND, 0);
        if (!tgt.after(now)) tgt.add(Calendar.DAY_OF_YEAR, 1);
        return (int) ((tgt.getTimeInMillis() - now.getTimeInMillis()) / 1000L);
    }

    public void updateClock(int remSec, boolean activeAlarm) {
        this.curRemSec = remSec;
        this.curActiveAlarm = activeAlarm;
        clockTxt.setText(formatTime(remSec));
        clockTxt.setTextColor(remSec > 0 ? (activeAlarm ? 0xFFFFD54F : 0xFFFF5252) : s.vfdTitle);
        statusSub.setText(remSec > 0 ? (activeAlarm ? "БУДИЛЬНИК АКТИВЕН (ТОЛЬКО ВКЛ 0x50)" : "ТАЙМЕР СНА АКТИВЕН (ВЫКЛ 0x50)") : "ТАЙМЕР ОТКЛЮЧЕН");
    }

    public static String formatTime(int sec) {
        if (sec <= 0) return "00:00:00";
        return String.format("%02d:%02d:%02d", sec / 3600, (sec % 3600) / 60, sec % 60);
    }

    private int dp(int v) { return Math.round(v * d); }
}
