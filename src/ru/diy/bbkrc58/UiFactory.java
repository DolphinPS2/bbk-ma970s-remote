package ru.diy.bbkrc58;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

public final class UiFactory {
    private UiFactory() {}

    // Многослойная 3D-поверхность: нижняя толщина (фаска) + верхний блик + тело кнопки
    public static Drawable bevel3D(int topCol, int botCol, int brdCol, int rad, float dp) {
        int padB = Math.round(3.5f * dp);
        int padT = Math.round(1.2f * dp);

        GradientDrawable baseShadow = new GradientDrawable();
        baseShadow.setCornerRadius(rad);
        baseShadow.setColor(shade(botCol, 0.52f));

        GradientDrawable topHighlight = new GradientDrawable();
        topHighlight.setCornerRadius(rad);
        topHighlight.setColor(shade(topCol, 1.32f));

        GradientDrawable face = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM, new int[]{topCol, botCol}
        );
        face.setCornerRadius(rad);
        face.setStroke(Math.max(1, Math.round(dp)), brdCol);

        LayerDrawable ld = new LayerDrawable(new Drawable[]{baseShadow, topHighlight, face});
        ld.setLayerInset(1, 0, 0, 0, padB);
        ld.setLayerInset(2, 0, padT, 0, padB);

        return new RippleDrawable(ColorStateList.valueOf(0x45FFFFFF), ld, null);
    }

    // Углублённая 3D-ниша (капсула) под группу кнопок
    public static Drawable recess3D(int bgCol, int brdCol, int rad, float dp) {
        GradientDrawable outer = new GradientDrawable();
        outer.setCornerRadius(rad);
        outer.setColor(shade(bgCol, 0.68f));
        outer.setStroke(Math.max(1, Math.round(dp)), brdCol);

        GradientDrawable inner = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{shade(bgCol, 0.85f), shade(bgCol, 1.08f)}
        );
        inner.setCornerRadius(rad);

        LayerDrawable ld = new LayerDrawable(new Drawable[]{outer, inner});
        int inset = Math.round(1.8f * dp);
        ld.setLayerInset(1, inset, inset, inset, Math.round(0.8f * dp));
        return ld;
    }

    public static int shade(int col, float factor) {
        int a = Color.alpha(col);
        int r = Math.min(255, Math.max(0, Math.round(Color.red(col) * factor)));
        int g = Math.min(255, Math.max(0, Math.round(Color.green(col) * factor)));
        int b = Math.min(255, Math.max(0, Math.round(Color.blue(col) * factor)));
        return Color.argb(a, r, g, b);
    }

    public static TextView label(Context c, String text, int col, float sp, boolean bold) {
        TextView tv = new TextView(c);
        tv.setText(text);
        tv.setTextColor(col);
        tv.setTextSize(sp);
        if (bold) tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setShadowLayer(2.5f, 0f, 1.5f, 0x99000000);
        return tv;
    }

    // Векторные иконки (1=Power, 2=Mute, 3=Input, 4=Reset)
    public static final class IconView extends View {
        private final int type;
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        public IconView(Context c, int t, int col) {
            super(c);
            type = t;
            p.setColor(col);
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeCap(Paint.Cap.ROUND);
            p.setStrokeJoin(Paint.Join.ROUND);
            p.setShadowLayer(3f, 0f, 1.5f, 0x88000000);
        }

        @Override
        protected void onDraw(Canvas c) {
            float cx = getWidth() / 2f, cy = getHeight() / 2f, r = Math.min(cx, cy) * 0.72f;
            p.setStrokeWidth(Math.max(3f, r * 0.25f));
            RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
            if (type == 1) {
                c.drawArc(o, -55f, 290f, false, p);
                c.drawLine(cx, cy - r * 1.15f, cx, cy - r * 0.1f, p);
            } else if (type == 2) {
                Path sp = new Path();
                sp.moveTo(cx - r * .9f, cy - r * .35f); sp.lineTo(cx - r * .45f, cy - r * .35f);
                sp.lineTo(cx + r * .05f, cy - r * .85f); sp.lineTo(cx + r * .05f, cy + r * .85f);
                sp.lineTo(cx - r * .45f, cy + r * .35f); sp.lineTo(cx - r * .9f, cy + r * .35f);
                sp.close();
                c.drawPath(sp, p);
                c.drawLine(cx + r * .35f, cy - r * .35f, cx + r * .95f, cy + r * .35f, p);
                c.drawLine(cx + r * .95f, cy - r * .35f, cx + r * .35f, cy + r * .35f, p);
            } else if (type == 3) {
                c.drawArc(new RectF(cx - r * .7f, cy - r * .8f, cx + r * .9f, cy + r * .8f), -135f, 270f, false, p);
                c.drawLine(cx - r, cy, cx + r * .35f, cy, p);
                c.drawLine(cx + r * .05f, cy - r * .3f, cx + r * .38f, cy, p);
                c.drawLine(cx + r * .05f, cy + r * .3f, cx + r * .38f, cy, p);
            } else if (type == 4) {
                c.drawArc(o, -45f, 285f, false, p);
                float ax = cx + r * .72f, ay = cy - r * .72f;
                c.drawLine(ax, ay - r * .42f, ax, ay + r * .05f, p);
                c.drawLine(ax - r * .42f, ay, ax + r * .05f, ay, p);
            }
        }
    }
}
