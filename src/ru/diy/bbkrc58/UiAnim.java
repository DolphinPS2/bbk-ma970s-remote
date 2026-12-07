package ru.diy.bbkrc58;

import android.animation.ValueAnimator;
import android.graphics.*;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;

public final class UiAnim {
    private UiAnim() {}

    // 3D-вдавливание + яркая неоновая вспышка самой кнопки при касании
    public static void press3D(View v, float dp, int glowColor) {
        v.animate().cancel();
        v.animate()
         .scaleX(0.93f)
         .scaleY(0.93f)
         .translationY(2.8f * dp)
         .translationZ(1f * dp)
         .setDuration(65)
         .start();

        // Мгновенная вспышка подсветки кнопки (AMOLED-эффект)
        int bright = Color.rgb(
            Math.min(255, Color.red(glowColor) / 2 + 128),
            Math.min(255, Color.green(glowColor) / 2 + 128),
            Math.min(255, Color.blue(glowColor) / 2 + 128)
        );
        v.getBackground().setColorFilter(new PorterDuffColorFilter(
            (bright & 0x00FFFFFF) | 0x77000000, PorterDuff.Mode.SRC_ATOP
        ));
        v.invalidate();
    }

    // Пружинящий возврат кнопки + плавное затухание неонового свечения
    public static void release3D(View v, float dp, int glowColor) {
        v.animate().cancel();
        v.animate()
         .scaleX(1.0f)
         .scaleY(1.0f)
         .translationY(0f)
         .translationZ(7f * dp)
         .setInterpolator(new OvershootInterpolator(2.3f))
         .setDuration(200)
         .start();

        ValueAnimator fade = ValueAnimator.ofInt(0x77, 0x00);
        fade.setDuration(340);
        fade.setInterpolator(new DecelerateInterpolator());
        fade.addUpdateListener(anim -> {
            int alpha = (Integer) anim.getAnimatedValue();
            if (alpha == 0) {
                v.getBackground().clearColorFilter();
            } else {
                v.getBackground().setColorFilter(new PorterDuffColorFilter(
                    (glowColor & 0x00FFFFFF) | (alpha << 24), PorterDuff.Mode.SRC_ATOP
                ));
            }
            v.invalidate();
        });
        fade.start();
    }

    // Вспышка ИК-светодиода и импульс текста на VFD-дисплее
    public static void flashIr(View led, TextView status) {
        if (led != null) {
            led.animate().cancel();
            led.setScaleX(1.55f);
            led.setScaleY(1.55f);
            led.setAlpha(1.0f);
            led.animate().scaleX(1.0f).scaleY(1.0f).alpha(0.35f).setDuration(260).start();
        }
        if (status != null) {
            status.animate().cancel();
            status.setScaleX(1.04f);
            status.setScaleY(1.04f);
            status.animate().scaleX(1.0f).scaleY(1.0f).setDuration(160).start();
        }
    }
}
