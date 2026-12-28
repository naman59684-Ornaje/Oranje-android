package com.oranje.app;

import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Service;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.io.InputStream;

public class OverlayService extends Service {

    private WindowManager windowManager;
    private LinearLayout overlayView;
    private ImageView catView;
    private TextView bubble;
    private Bitmap[] poses = new Bitmap[7];
    private Handler handler = new Handler(Looper.getMainLooper());
    private ObjectAnimator bob;
    private int seqIndex = 0;
    private boolean dragging = false;

    // 0 sleep, 1 sit-up, 2 walk, 3 stretch, 4 yarn, 5 paw, 6 idle
    private final int[] sequence = {6, 1, 5, 3, 4, 2, 6, 0};
    private final String[] captions = {
        "Zzz...", "Treats?", "Exploring your screen.",
        "Stretching...", "Mine.", "Pet me.", "Drag me!"
    };

    private Runnable cycle = new Runnable() {
        @Override
        public void run() {
            if (!dragging) {
                int pose = sequence[seqIndex % sequence.length];
                showPose(pose);
                seqIndex++;
            }
            handler.postDelayed(this, 2600);
        }
    };

    private void showPose(int pose) {
        if (poses[pose] != null) {
            catView.setImageBitmap(poses[pose]);
        }
        bubble.setText(captions[pose]);
    }

    private Bitmap cropPose(Bitmap sheet, float x1, float y1, float x2, float y2) {
        int left = (int) (sheet.getWidth() * x1);
        int top = (int) (sheet.getHeight() * y1);
        int width = (int) (sheet.getWidth() * (x2 - x1));
        int height = (int) (sheet.getHeight() * (y2 - y1));
        Bitmap crop = Bitmap.createBitmap(sheet, left, top, width, height);
        Bitmap out = crop.copy(Bitmap.Config.ARGB_8888, true);
        int[] pixels = new int[out.getWidth() * out.getHeight()];
        out.getPixels(pixels, 0, out.getWidth(), 0, 0, out.getWidth(), out.getHeight());
        for (int i = 0; i < pixels.length; i++) {
            int p = pixels[i];
            if (Color.red(p) > 242 && Color.green(p) > 242 && Color.blue(p) > 242) {
                pixels[i] = Color.TRANSPARENT;
            }
        }
        out.setPixels(pixels, 0, out.getWidth(), 0, 0, out.getWidth(), out.getHeight());
        return out;
    }

    private void loadPoses() {
        try {
            InputStream in = getAssets().open("oranje.jpg");
            Bitmap sheet = BitmapFactory.decodeStream(in);
            in.close();
            poses[0] = cropPose(sheet, 0.01f, 0.01f, 0.33f, 0.32f);
            poses[1] = cropPose(sheet, 0.36f, 0.02f, 0.64f, 0.34f);
            poses[2] = cropPose(sheet, 0.64f, 0.07f, 0.99f, 0.34f);
            poses[3] = cropPose(sheet, 0.02f, 0.40f, 0.40f, 0.67f);
            poses[4] = cropPose(sheet, 0.40f, 0.40f, 0.70f, 0.67f);
            poses[5] = cropPose(sheet, 0.72f, 0.40f, 0.99f, 0.67f);
            poses[6] = cropPose(sheet, 0.36f, 0.70f, 0.64f, 0.99f);
        } catch (Exception e) {
            bubble.setText("Oranje image missing");
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        overlayView = new LinearLayout(this);
        overlayView.setOrientation(LinearLayout.VERTICAL);
        overlayView.setGravity(Gravity.CENTER_HORIZONTAL);

        bubble = new TextView(this);
        bubble.setText("Drag me!");
        bubble.setTextColor(Color.BLACK);
        bubble.setTextSize(15);
        bubble.setPadding(28, 16, 28, 16);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.WHITE);
        bg.setCornerRadius(36);
        bg.setStroke(3, Color.rgb(255, 140, 0));
        bubble.setBackground(bg);

        catView = new ImageView(this);
        catView.setLayoutParams(new LinearLayout.LayoutParams(420, 420));
        catView.setScaleType(ImageView.ScaleType.FIT_CENTER);

        overlayView.addView(bubble);
        overlayView.addView(catView);

        loadPoses();
        showPose(6);

        bob = ObjectAnimator.ofFloat(catView, "translationY", 0f, -16f);
        bob.setDuration(900);
        bob.setRepeatMode(ValueAnimator.REVERSE);
        bob.setRepeatCount(ValueAnimator.INFINITE);
        bob.start();

        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 300;
        params.y = 350;

        overlayView.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float touchX, touchY;
            private long downTime;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        startX = params.x;
                        startY = params.y;
                        touchX = event.getRawX();
                        touchY = event.getRawY();
                        downTime = System.currentTimeMillis();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float dx = event.getRawX() - touchX;
                        float dy = event.getRawY() - touchY;
                        if (Math.abs(dx) > 25 || Math.abs(dy) > 25) {
                            dragging = true;
                            showPose(2);
                        }
                        params.x = startX + (int) dx;
                        params.y = startY + (int) dy;
                        windowManager.updateViewLayout(overlayView, params);
                        return true;
                    case MotionEvent.ACTION_UP:
                        long dt = System.currentTimeMillis() - downTime;
                        if (!dragging && dt < 400) {
                            showPose(5);
                        }
                        dragging = false;
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(overlayView, params);
        handler.postDelayed(cycle, 2600);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(cycle);
        if (bob != null) bob.cancel();
        if (overlayView != null) windowManager.removeView(overlayView);
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
