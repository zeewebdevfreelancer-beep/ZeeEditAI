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
import android.widget.SeekBar;
import android.widget.Toast;
import android.media.MediaExtractor;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.content.ContentValues;
import android.provider.MediaStore;
import java.io.File;
import java.io.IOException;


public class EditorActivity extends Activity {

    VideoView videoView;
    int trimStartMs = 0;
    int trimEndMs = 0;
    int videoDurationMs = 0;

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

        TextView trimLabel = new TextView(this);
        trimLabel.setText("TRIM VIDEO");
        trimLabel.setTextColor(Color.rgb(180, 140, 255));
        trimLabel.setTextSize(20);
        trimLabel.setGravity(Gravity.CENTER);
        layout.addView(trimLabel);

        TextView startLabel = new TextView(this);
        startLabel.setText("Start: 0 seconds");
        startLabel.setTextColor(Color.WHITE);
        layout.addView(startLabel);

        SeekBar startSeek = new SeekBar(this);
        layout.addView(startSeek);

        TextView endLabel = new TextView(this);
        endLabel.setText("End: select a video");
        endLabel.setTextColor(Color.WHITE);
        layout.addView(endLabel);

        SeekBar endSeek = new SeekBar(this);
        layout.addView(endSeek);

        videoView.setOnPreparedListener(mp -> {
            videoDurationMs = mp.getDuration();
            int durationSeconds = videoDurationMs / 1000;

            startSeek.setMax(durationSeconds);
            endSeek.setMax(durationSeconds);
            endSeek.setProgress(durationSeconds);
            trimEndMs = videoDurationMs;

            startLabel.setText("Start: 0 seconds");
            endLabel.setText("End: " + durationSeconds + " seconds");
            videoView.start();
        });

        startSeek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar, int progress, boolean user) {
                    if (progress > endSeek.getProgress()) {
                        endSeek.setProgress(progress);
                    }
                    trimStartMs = progress * 1000;
                    startLabel.setText("Start: " + progress + " seconds");
                }
                public void onStartTrackingTouch(SeekBar bar) {}
                public void onStopTrackingTouch(SeekBar bar) {}
            });

        endSeek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar, int progress, boolean user) {
                    if (progress < startSeek.getProgress()) {
                        startSeek.setProgress(progress);
                    }
                    trimEndMs = progress * 1000;
                    endLabel.setText("End: " + progress + " seconds");
                }
                public void onStartTrackingTouch(SeekBar bar) {}
                public void onStopTrackingTouch(SeekBar bar) {}
            });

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

