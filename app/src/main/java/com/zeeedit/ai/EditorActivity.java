package com.zeeedit.ai;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;
import android.widget.VideoView;
import android.widget.MediaController;
import android.net.Uri;

public class EditorActivity extends Activity {

    VideoView videoView;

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

        videoView = new VideoView(this);

        LinearLayout.LayoutParams videoParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 300);
        videoParams.topMargin = 25;
        layout.addView(videoView, videoParams);

        Uri videoUri = getIntent().getData();

        if (videoUri != null) {
            MediaController controller = new MediaController(this);
            controller.setAnchorView(videoView);
            videoView.setMediaController(controller);
            videoView.setVideoURI(videoUri);

            videoView.setOnPreparedListener(mp -> {
                videoView.start();
            });
        } else {
            TextView message = new TextView(this);
            message.setText("Select a video to start editing.");
            message.setTextColor(Color.WHITE);
            message.setGravity(Gravity.CENTER);
            layout.addView(message);
        }

        TextView timeline = new TextView(this);
        timeline.setText("TIMELINE\n\n＋ Add video clip");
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

