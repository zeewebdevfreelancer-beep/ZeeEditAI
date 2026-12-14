package com.zeeedit.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

public class EditorActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(20, 30, 20, 20);
        layout.setBackgroundColor(Color.rgb(15, 15, 25));

        TextView title = new TextView(this);
        title.setText("ZeeEdit AI Editor");
        title.setTextColor(Color.rgb(180, 140, 255));
        title.setTextSize(25);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        TextView preview = new TextView(this);
        preview.setText("\n\n\n▶\n\n\nVIDEO PREVIEW");
        preview.setTextColor(Color.WHITE);
        preview.setTextSize(20);
        preview.setGravity(Gravity.CENTER);
        preview.setBackgroundColor(Color.rgb(35, 35, 50));

        LinearLayout.LayoutParams previewParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 300);
        previewParams.topMargin = 25;
        layout.addView(preview, previewParams);

        TextView timeline = new TextView(this);
        timeline.setText("\nTIMELINE\n\n＋ Add video clip");
        timeline.setTextColor(Color.WHITE);
        timeline.setTextSize(17);
        timeline.setGravity(Gravity.CENTER);
        timeline.setBackgroundColor(Color.rgb(30, 30, 45));

        LinearLayout.LayoutParams timelineParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 130);
        timelineParams.topMargin = 20;
        layout.addView(timeline, timelineParams);

        Button back = new Button(this);
        back.setText("Back to Home");
        back.setOnClickListener(v -> finish());

        layout.addView(back);

        setContentView(layout);
    }
}
