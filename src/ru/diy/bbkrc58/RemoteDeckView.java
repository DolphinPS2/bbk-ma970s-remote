package ru.diy.bbkrc58;

import android.content.Context;
import android.os.*;
import android.view.*;
import android.widget.*;

public final class RemoteDeckView extends LinearLayout {
    public interface OnCmd { void send(String name, int cmd, int vibeMs); void onPowerHold(); void onMacroStart(); void onMacroNight1(); void onToggleCurfew(); }

    private final Handler h = new Handler(Looper.getMainLooper());
    private Runnable repRun;
    private final OnCmd callback;
    private final float d;

    public RemoteDeckView(Context ctx, ThemeManager.Skin s, float d, boolean curfewOn, OnCmd cb) {
        super(ctx);
        this.d = d;
        this.callback = cb;
        setOrientation(VERTICAL);
        int p = dp(10);
        setPadding(p, p, p, p);
        setBackground(UiFactory.bevel3D(s.panTop, s.panBot, s.panBrd, dp(22), d));
        setElevation(10 * d);

        // 1-я линия (самый верх): ВХОД, РЕЖИМ 5.1/2.1, СБРОС
        LinearLayout rTop = row(0.68f, dp(6));
        rTop.addView(tile(ctx, "ВХОД", "INPUT", 3, Rc58Codes.INPUT, s, false, 0));
        rTop.addView(tile(ctx, "РЕЖИМ", "5.1 / 2.1", 0, Rc58Codes.MODE, s, false, dp(6)));
        rTop.addView(tile(ctx, "СБРОС", "DEFAULT", 4, Rc58Codes.DEFAULT, s, false, dp(6)));
        addView(rTop);

        // 2-я линия (ниже): КОМЕНД.ЧАС (слева), НОЧЬ MAX=1 (центр), БЕЗ ЗВУКА / MUTE (справа)
        LinearLayout rMacro = row(0.66f, dp(6));
        String cLabel = curfewOn ? "КОМЕНД.ЧАС: ВКЛ" : "КОМЕНД.ЧАС: ВЫКЛ";
        rMacro.addView(macroBtn(ctx, cLabel,
            curfewOn ? 0xFF4A141C : s.btnTop,
            curfewOn ? 0xFF2B0A0F : s.btnBot,
            curfewOn ? 0xFFFF5252 : s.btnBrd,
            curfewOn ? 0xFFFF8A80 : s.vfdSub, 0, cb::onToggleCurfew));
        rMacro.addView(macroBtn(ctx, "НОЧЬ MAX=1", s.btnTop, s.btnBot, s.btnBrd, s.btnTxt, dp(5), cb::onMacroNight1));
        rMacro.addView(tile(ctx, "БЕЗ ЗВУКА", "MUTE", 2, Rc58Codes.MUTE, s, false, dp(5)));
        addView(rMacro);

        // ЗОНА 2 (центр): каналы 5.1 и тембр
        LinearLayout tuneFrame = row(1.80f, dp(8));
        tuneFrame.setOrientation(VERTICAL);
        tuneFrame.setPadding(dp(7), dp(6), dp(7), dp(7));
        tuneFrame.setBackground(UiFactory.recess3D(s.capBg, s.capBrd, dp(16), d));

        LinearLayout rChan = row(1.0f, dp(6));
        rChan.addView(hCap(ctx, "ТЫЛ (SURR)", Rc58Codes.SURR_DN, Rc58Codes.SURR_UP, s, 0));
        rChan.addView(hCap(ctx, "ЦЕНТР", Rc58Codes.CENT_DN, Rc58Codes.CENT_UP, s, dp(5)));
        rChan.addView(hCap(ctx, "САБ (SUB)", Rc58Codes.SW_DN, Rc58Codes.SW_UP, s, dp(5)));
        tuneFrame.addView(rChan);

        LinearLayout rTone = row(1.0f, 0);
        rTone.addView(hCap(ctx, "БАС (BASS)", Rc58Codes.BASS_DN, Rc58Codes.BASS_UP, s, 0));
        rTone.addView(hCap(ctx, "ВЫСОКИЕ (TREB)", Rc58Codes.TREB_DN, Rc58Codes.TREB_UP, s, dp(6)));
        tuneFrame.addView(rTone);
        addView(tuneFrame);

        // ЗОНА 3 (компактный низ под большой палец): MUTE сверху, POWER снизу + VOLUME
        LinearLayout rHot = row(1.45f, 0);
        LinearLayout leftHot = new LinearLayout(ctx);
        leftHot.setOrientation(VERTICAL);
        LayoutParams lhp = new LayoutParams(0, -1, 1.05f);
        lhp.setMargins(0, 0, dp(8), 0);
        leftHot.setLayoutParams(lhp);

        TextView startBtn = macroBtn(ctx, "СТАРТ\n+5 / +5 / +2", s.volTop, s.volBot, s.volBrd, s.volTxt, 0, cb::onMacroStart);
        startBtn.setTextSize(12.5f);
        LayoutParams startLp = new LayoutParams(-1, 0, 1f);
        startLp.setMargins(0, 0, 0, dp(6));
        startBtn.setLayoutParams(startLp);
        leftHot.addView(startBtn);

        LinearLayout pwrBtn = tile(ctx, "ПИТАНИЕ", "POWER", 1, Rc58Codes.STANDBY, s, true, 0);
        pwrBtn.setLayoutParams(new LayoutParams(-1, 0, 1f));
        leftHot.addView(pwrBtn);
        rHot.addView(leftHot);

        LinearLayout vol = vCap(ctx, "ГРОМКОСТЬ", "VOLUME", Rc58Codes.VOL_UP, Rc58Codes.VOL_DN, s);
        vol.setLayoutParams(new LayoutParams(0, -1, 1.45f));
        rHot.addView(vol);
        addView(rHot);
    }
    private TextView macroBtn(Context ctx, String txt, int t, int b, int brd, int tc, int ml, Runnable act) {
        TextView btn = UiFactory.label(ctx, txt, tc, 9.5f, true);
        btn.setIncludeFontPadding(false);
        LayoutParams lp = new LayoutParams(0, -1, 1f);
        if (ml > 0) lp.setMargins(ml, 0, 0, 0);
        btn.setLayoutParams(lp);
        btn.setBackground(UiFactory.bevel3D(t, b, brd, dp(12), d));
        btn.setElevation(6 * d);
        btn.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) { UiAnim.press3D(v, d, tc); act.run(); return true; }
            if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) { UiAnim.release3D(v, d, tc); return true; }
            return false;
        });
        return btn;
    }

    private LinearLayout tile(Context ctx, String t, String sub, int ico, int cmd, ThemeManager.Skin s, boolean pwr, int ml) {
        LinearLayout box = new LinearLayout(ctx);
        box.setOrientation(VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(2), dp(2), dp(2), dp(2));
        LayoutParams lp = new LayoutParams(0, -1, 1f);
        if (ml > 0) lp.setMargins(ml, 0, 0, 0);
        box.setLayoutParams(lp);
        int tc = pwr ? 0xFFFFFFFF : s.btnTxt;
        box.setBackground(UiFactory.bevel3D(pwr ? s.pwrTop : s.btnTop, pwr ? s.pwrBot : s.btnBot, pwr ? s.pwrBrd : s.btnBrd, dp(15), d));
        box.setElevation(7 * d);
        if (ico > 0) {
            View iv = new UiFactory.IconView(ctx, ico, tc);
            iv.setLayoutParams(new LayoutParams(dp(19), dp(19)));
            box.addView(iv);
        } else {
            TextView m = UiFactory.label(ctx, "5.1", tc, 16f, true);
            m.setIncludeFontPadding(false);
            box.addView(m);
        }
        TextView tv1 = UiFactory.label(ctx, t, tc, 10.5f, true);
        tv1.setIncludeFontPadding(false);
        box.addView(tv1);
        TextView tv2 = UiFactory.label(ctx, sub, pwr ? 0xFFFFCDD2 : s.vfdSub, 8f, true);
        tv2.setIncludeFontPadding(false);
        box.addView(tv2);
        bind(box, t, cmd, false, pwr ? 0xFFFF5252 : s.vfdTitle, pwr);
        return box;
    }

    private LinearLayout hCap(Context ctx, String lbl, int dn, int up, ThemeManager.Skin s, int ml) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(VERTICAL);
        LayoutParams lp = new LayoutParams(0, -1, 1f);
        if (ml > 0) lp.setMargins(ml, 0, 0, 0);
        c.setLayoutParams(lp);
        TextView h = UiFactory.label(ctx, lbl, s.capTitle, 10f, true);
        h.setIncludeFontPadding(false);
        h.setPadding(0, 0, 0, dp(3));
        c.addView(h);
        LinearLayout br = new LinearLayout(ctx);
        br.setLayoutParams(new LayoutParams(-1, 0, 1f));
        br.addView(step(ctx, "−", lbl + " −", dn, s, false, false, 0));
        br.addView(step(ctx, "+", lbl + " +", up, s, false, false, dp(4)));
        c.addView(br);
        return c;
    }

    private LinearLayout vCap(Context ctx, String t, String sub, int up, int dn, ThemeManager.Skin s) {
        LinearLayout c = new LinearLayout(ctx);
        c.setOrientation(VERTICAL);
        c.setPadding(dp(8), dp(5), dp(8), dp(6));
        c.setBackground(UiFactory.recess3D(s.volBg, s.volBrd, dp(18), d));
        TextView tv = UiFactory.label(ctx, t, s.volTxt, 12f, true);
        tv.setIncludeFontPadding(false);
        c.addView(tv);
        TextView sb = UiFactory.label(ctx, sub, s.vfdSub, 8.5f, true);
        sb.setIncludeFontPadding(false);
        sb.setPadding(0, dp(1), 0, dp(4));
        c.addView(sb);
        c.addView(step(ctx, "▲", t + " +", up, s, true, true, 0));
        c.addView(step(ctx, "▼", t + " −", dn, s, true, true, dp(6)));
        return c;
    }

    private TextView step(Context ctx, String sym, String name, int cmd, ThemeManager.Skin s, boolean vol, boolean vert, int m) {
        TextView b = UiFactory.label(ctx, sym, vol ? s.volTxt : s.btnTxt, vol ? 22f : 20f, true);
        LayoutParams lp = vert ? new LayoutParams(-1, 0, 1f) : new LayoutParams(0, -1, 1f);
        if (vert) lp.setMargins(0, m, 0, 0); else lp.setMargins(m, 0, 0, 0);
        b.setLayoutParams(lp);
        b.setBackground(UiFactory.bevel3D(vol ? s.volTop : s.btnTop, vol ? s.volBot : s.btnBot, vol ? s.volBrd : s.btnBrd, dp(12), d));
        b.setElevation(7 * d);
        bind(b, name, cmd, true, vol ? s.volTxt : s.vfdTitle, false);
        return b;
    }

    private void bind(View v, String name, int cmd, boolean rep, int glow, boolean isPower) {
        v.setOnTouchListener((view, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                UiAnim.press3D(view, d, glow); callback.send(name, cmd, 30);
                if (rep) {
                    repRun = new Runnable() { public void run() { UiAnim.press3D(view, d, glow); callback.send(name, cmd, 18); h.postDelayed(this, 155); } };
                    h.postDelayed(repRun, 380);
                } else if (isPower) {
                    repRun = () -> callback.onPowerHold();
                    h.postDelayed(repRun, 750);
                }
                return true;
            } else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
                UiAnim.release3D(view, d, glow);
                if (repRun != null) { h.removeCallbacks(repRun); repRun = null; }
                return true;
            }
            return false;
        });
    }

    private LinearLayout row(float w, int mb) {
        LinearLayout r = new LinearLayout(getContext());
        LayoutParams lp = new LayoutParams(-1, 0, w);
        lp.setMargins(0, 0, 0, mb);
        r.setLayoutParams(lp);
        return r;
    }

    private int dp(int v) { return Math.round(v * d); }
}
