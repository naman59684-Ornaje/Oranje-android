package com.oranje.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 80, 60, 60);

        TextView title = new TextView(this);
        title.setText("Oranje");
        title.setTextSize(32);

        TextView info = new TextView(this);
        info.setText("Tap the button. Allow display over other apps. Then Oranje will float over WhatsApp and other apps.");
        info.setTextSize(18);
        info.setPadding(0, 40, 0, 40);

        Button button = new Button(this);
        button.setText("Start Oranje");
        button.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName())
                );
                startActivity(intent);
            } else {
                startService(new Intent(this, OverlayService.class));
                finish();
            }
        });

        layout.addView(title);
        layout.addView(info);
        layout.addView(button);
        setContentView(layout);
    }
}
