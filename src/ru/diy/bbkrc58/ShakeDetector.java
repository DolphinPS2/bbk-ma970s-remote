package ru.diy.bbkrc58;

import android.content.Context;
import android.hardware.*;

public final class ShakeDetector implements SensorEventListener {
    public interface OnShake { void onShake(); }

    private final SensorManager sm;
    private final Sensor accel;
    private final OnShake listener;
    private long lastTriggerMs = 0;

    public ShakeDetector(Context ctx, OnShake listener) {
        this.listener = listener;
        sm = (SensorManager) ctx.getSystemService(Context.SENSOR_SERVICE);
        accel = (sm != null) ? sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) : null;
    }

    public void start() {
        if (sm != null && accel != null) sm.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI);
    }

    public void stop() {
        if (sm != null) sm.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent e) {
        float gx = e.values[0] / SensorManager.GRAVITY_EARTH;
        float gy = e.values[1] / SensorManager.GRAVITY_EARTH;
        float gz = e.values[2] / SensorManager.GRAVITY_EARTH;
        double gForce = Math.sqrt(gx * gx + gy * gy + gz * gz);
        if (gForce > 2.15) {
            long now = System.currentTimeMillis();
            if (now - lastTriggerMs > 650) {
                lastTriggerMs = now;
                listener.onShake();
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
