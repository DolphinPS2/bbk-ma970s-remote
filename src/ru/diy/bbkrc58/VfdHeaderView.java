package ru.diy.bbkrc58;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;

public final class VfdHeaderView extends LinearLayout {
    public interface Callbacks {
        void onSelectTheme(int idx);
        void onOpenModal(boolean alarmTab);
        void onToggleNightDim();
    }

    private final TextView statusTxt;
    private final View irLed;
    private final ThemeManager.Skin skin;
    private final HorizontalScrollView hsv;
    private final LinearLayout pillRow;
    private final int themeIdx;
    private final Callbacks cb;

    private final Runnable snapCheck = new Runnable() {
        private int lastX = -99999;
        @Override public void run() {
            int curX = hsv.getScrollX();
            if (Math.abs(curX - lastX) <= 2) {
                int center = curX + hsv.getWidth() / 2;
                int best = themeIdx + 1, bestDist = Integer.MAX_VALUE;
                for (int i = 0; i < pillRow.getChildCount(); i++) {
                    View c = pillRow.getChildAt(i);
                    int dist = Math.abs((c.getLeft() + c.getWidth() / 2) - center);
                    if (dist < bestDist) { bestDist = dist; best = i; }
                }
                if (best == 0) { scrollToChild(1, true); cb.onOpenModal(true); return; }
                if (best == pillRow.getChildCount() - 1) { scrollToChild(pillRow.getChildCount() - 2, true); cb.onOpenModal(false); return; }
                scrollToChild(best, true);
                int skinIndex = best - 1;
                if (skinIndex != themeIdx) cb.onSelectTheme(skinIndex);
            } else {
                lastX = curX;
                hsv.postDelayed(this, 65);
            }
        }
    };

    private void scrollToChild(int childIdx, boolean smooth) {
        View target = pillRow.getChildAt(childIdx);
        if (target != null) {
            int tx = Math.max(0, target.getLeft() - (hsv.getWidth() - target.getWidth()) / 2);
            if (smooth) hsv.smoothScrollTo(tx, 0);
            else hsv.scrollTo(tx, 0);
        }
    }
    public VfdHeaderView(Context ctx, int themeIdx, boolean hasIr, String lastTx, float d, Callbacks cb) {
        super(ctx);
        this.themeIdx = themeIdx; this.cb = cb;
        this.skin = ThemeManager.SKINS[themeIdx];
        setOrientation(VERTICAL); setGravity(Gravity.CENTER_VERTICAL);
        int pad = Math.round(13 * d);
        setPadding(pad, Math.round(12 * d), pad, Math.round(12 * d));
        setBackground(UiFactory.recess3D(skin.vfdBot, skin.vfdBrd, Math.round(20 * d), d));
        setElevation(8 * d);

        GestureDetector gd = new GestureDetector(ctx, new GestureDetector.SimpleOnGestureListener() {
            @Override public boolean onDoubleTap(MotionEvent e) { cb.onToggleNightDim(); return true; }
        });
        setOnTouchListener((v, e) -> gd.onTouchEvent(e));

        hsv = new HorizontalScrollView(ctx);
        hsv.setHorizontalScrollBarEnabled(false);
        hsv.setOverScrollMode(OVER_SCROLL_NEVER);
        pillRow = new LinearLayout(ctx);
        pillRow.setGravity(Gravity.CENTER_VERTICAL);
        int sidePad = Math.round(120 * d);
        pillRow.setPadding(sidePad, Math.round(2 * d), sidePad, Math.round(2 * d));

        pillRow.addView(specialPill(ctx, "БУДИЛЬНИК", 0xFF121016, 0xFFFFCA28, 0xFFFF8F00, 0xFFFFE082, 0, d, () -> cb.onOpenModal(true)));

        for (int i = 0; i < ThemeManager.SKINS.length; i++) {
            final int idx = i;
            boolean act = (i == themeIdx);
            TextView pill = UiFactory.label(ctx, ThemeManager.SKINS[i].shortName, act ? skin.pillTxt : skin.vfdSub, act ? 14f : 12.5f, true);
            pill.setShadowLayer(0, 0, 0, 0);
            pill.setPadding(Math.round(15 * d), Math.round(7 * d), Math.round(15 * d), Math.round(7 * d));
            GradientDrawable pb = new GradientDrawable();
            pb.setCornerRadius(Math.round(12 * d));
            pb.setColor(act ? skin.pillBg : ((skin.vfdBrd & 0x00FFFFFF) | 0x38000000));
            pill.setBackground(pb);
            LayoutParams pp = new LayoutParams(-2, -2);
            pp.setMargins(Math.round(8 * d), 0, 0, 0);
            pill.setLayoutParams(pp);
            pill.setOnClickListener(v -> { if (themeIdx != idx) cb.onSelectTheme(idx); });
            pillRow.addView(pill);
        }

        pillRow.addView(specialPill(ctx, "ТАЙМЕР", 0xFFFFFFFF, 0xFFE53935, 0xFF9A0007, 0xFFFF8A80, Math.round(10 * d), d, () -> cb.onOpenModal(false)));
        hsv.addView(pillRow);
        addView(hsv);

        hsv.getViewTreeObserver().addOnScrollChangedListener(this::updateDrum3D);
        hsv.post(() -> { scrollToChild(themeIdx + 1, false); updateDrum3D(); });
        hsv.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) hsv.removeCallbacks(snapCheck);
            else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) hsv.postDelayed(snapCheck, 90);
            return false;
        });

        final TextView title = UiFactory.label(ctx, skin.subtitle, skin.vfdTitle, 20f, true);
        title.setLetterSpacing(0.08f);
        title.setPadding(0, Math.round(9 * d), 0, Math.round(6 * d));
        addView(title);

        View line = new View(ctx);
        line.setBackgroundColor((skin.vfdBrd & 0x00FFFFFF) | 0x55000000);
        LayoutParams lineLp = new LayoutParams(Math.round(180 * d), Math.max(1, Math.round(d)));
        lineLp.gravity = Gravity.CENTER_HORIZONTAL;
        lineLp.setMargins(0, 0, 0, Math.round(6 * d));
        line.setLayoutParams(lineLp);
        addView(line);

        LinearLayout bot = new LinearLayout(ctx);
        bot.setGravity(Gravity.CENTER);
        bot.setOnClickListener(v -> cb.onOpenModal(false));
        irLed = new View(ctx);
        GradientDrawable ledBg = new GradientDrawable();
        ledBg.setShape(GradientDrawable.OVAL);
        ledBg.setColor(0xFFFF1744);
        ledBg.setStroke(Math.max(1, Math.round(d)), 0xFFFF8A80);
        irLed.setBackground(ledBg);
        irLed.setAlpha(0.35f);
        LayoutParams lpLed = new LayoutParams(Math.round(11 * d), Math.round(11 * d));
        lpLed.setMargins(0, 0, Math.round(8 * d), 0);
        irLed.setLayoutParams(lpLed);
        bot.addView(irLed);

        String initText = lastTx != null ? lastTx : (hasIr ? "← БУДИЛЬНИК  |  БАРАБАН  |  ТАЙМЕР →" : "● НЕТ ИК-ПЕРЕДАТЧИКА");
        statusTxt = UiFactory.label(ctx, initText, hasIr ? skin.vfdAct : 0xFFFF5252, 11.5f, true);
        statusTxt.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        bot.addView(statusTxt);
        addView(bot);

        // Живой бегущий световой перелив (лазерный блик Shader) по тексту VFD
        title.post(() -> {
            float w = Math.max(200f, title.getWidth());
            int baseCol = skin.vfdTitle;
            LinearGradient shader = new LinearGradient(
                -w, 0f, 0f, 0f,
                new int[]{baseCol, baseCol, 0xFFFFFFFF, baseCol, baseCol},
                new float[]{0f, 0.35f, 0.50f, 0.65f, 1f},
                Shader.TileMode.CLAMP
            );
            Matrix mat = new Matrix();
            title.getPaint().setShader(shader);
            ValueAnimator wave = ValueAnimator.ofFloat(-0.3f * w, 2.3f * w);
            wave.setDuration(2500);
            wave.setRepeatCount(ValueAnimator.INFINITE);
            wave.addUpdateListener(a -> {
                float dx = (Float) a.getAnimatedValue();
                mat.setTranslate(dx, 0f);
                shader.setLocalMatrix(mat);
                title.invalidate();
                float pulse = (float) Math.sin((dx / (2.3f * w)) * Math.PI);
                irLed.setAlpha(0.25f + 0.70f * Math.max(0f, pulse));
            });
            wave.start();
        });
    }

    private TextView specialPill(Context ctx, String text, int tc, int topC, int botC, int brdC, int ml, float d, Runnable onClick) {
        TextView p = UiFactory.label(ctx, text, tc, 13f, true);
        p.setShadowLayer(0, 0, 0, 0);
        p.setPadding(Math.round(14 * d), Math.round(7 * d), Math.round(14 * d), Math.round(7 * d));
        GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topC, botC});
        bg.setCornerRadius(Math.round(12 * d));
        bg.setStroke(Math.max(1, Math.round(d)), brdC);
        p.setBackground(bg);
        LayoutParams lp = new LayoutParams(-2, -2);
        if (ml > 0) lp.setMargins(ml, 0, 0, 0);
        p.setLayoutParams(lp);
        p.setOnClickListener(v -> onClick.run());
        return p;
    }

    private void updateDrum3D() {
        int w = hsv.getWidth();
        if (w <= 0) return;
        float center = hsv.getScrollX() + w / 2f;
        float halfW = w / 2f;
        for (int i = 0; i < pillRow.getChildCount(); i++) {
            View c = pillRow.getChildAt(i);
            float norm = Math.min(1f, Math.abs((c.getLeft() + c.getWidth() / 2f) - center) / halfW);
            float scale = 1.08f - 0.30f * norm;
            c.setScaleX(scale); c.setScaleY(scale);
            c.setAlpha(1.0f - 0.50f * norm);
        }
    }

    public void showTx(String name, int cmd) {
        statusTxt.setText(String.format("СИГНАЛ: %-11s [0x%02X]", name, cmd));
        statusTxt.setTextColor(skin.vfdAct);
        UiAnim.flashIr(irLed, statusTxt);
    }

    public void setCustomStatus(String msg) {
        statusTxt.setText(msg);
        UiAnim.flashIr(irLed, statusTxt);
    }
}
