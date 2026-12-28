package com.oranje.app;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.WindowManager;
import android.widget.TextView;

public class OverlayService extends Service {

    private WindowManager windowManager;
    private TextView oranjeView;
    private WindowManager.LayoutParams params;
    private int tapCount = 0;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (oranjeView != null) {
            return START_STICKY;
        }

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        oranjeView = new TextView(this);
        oranjeView.setText("🐱\nOranje");
        oranjeView.setTextSize(28);
        oranjeView.setGravity(Gravity.CENTER);
        oranjeView.setPadding(30, 30, 30, 30);

        params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 100;
        params.y = 400;

        oranjeView.setOnTouchListener(new android.view.View.OnTouchListener() {
            private int startX, startY;
            private float touchX, touchY;
            private long downTime;

            @Override
            public boolean onTouch(android.view.View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = params.x;
                        startY = params.y;
                        touchX = event.getRawX();
                        touchY = event.getRawY();
                        downTime = System.currentTimeMillis();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = startX + (int) (event.getRawX() - touchX);
                        params.y = startY + (int) (event.getRawY() - touchY);
                        windowManager.updateViewLayout(oranjeView, params);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (System.currentTimeMillis() - downTime < 250) {
                            tapCount++;
                            String[] lines = {
                                "🐱\nHi Naman!",
                                "🐱\nI live here now",
                                "🐱\nDrag me!",
                                "🐱\nOranje"
                            };
                            oranjeView.setText(lines[tapCount % lines.length]);
                        }
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(oranjeView, params);
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (oranjeView != null) {
            windowManager.removeView(oranjeView);
        }
    }
}
