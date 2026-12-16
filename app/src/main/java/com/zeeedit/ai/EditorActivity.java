package com.zeeedit.ai;

import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.os.Environment;
import android.media.MediaCodec;
import java.nio.ByteBuffer;
import java.io.InputStream;
import java.io.OutputStream;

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
    SeekBar timelineSeek;
    TextView timelinePositionLabel;
    android.os.Handler timelineHandler;
    Runnable timelineUpdater;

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

        Button trimButton = new Button(this);
        trimButton.setText("✂ Trim & Save Video");
        trimButton.setOnClickListener(v -> {
            if (videoUri == null) {
                Toast.makeText(this, "Select a video first",
                    Toast.LENGTH_SHORT).show();
            } else if (trimEndMs <= trimStartMs) {
                Toast.makeText(this, "Choose a valid trim range",
                    Toast.LENGTH_SHORT).show();
            } else {
                trimAndSave(videoUri);
            }
        });
        layout.addView(trimButton);

        TextView timelineTitle = new TextView(this);
        timelineTitle.setText("VIDEO TIMELINE");
        timelineTitle.setTextColor(Color.rgb(180, 140, 255));
        timelineTitle.setTextSize(20);
        timelineTitle.setGravity(Gravity.CENTER);
        layout.addView(timelineTitle);

        TextView clipBlock = new TextView(this);
        clipBlock.setText("▶  VIDEO CLIP  |  Main Track");
        clipBlock.setTextColor(Color.WHITE);
        clipBlock.setTextSize(15);
        clipBlock.setGravity(Gravity.CENTER);
        clipBlock.setBackgroundColor(Color.rgb(85, 55, 145));

        LinearLayout.LayoutParams clipParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 65);
        clipParams.topMargin = 12;
        layout.addView(clipBlock, clipParams);

        timelinePositionLabel = new TextView(this);
        timelinePositionLabel.setText("Playback position: 0 seconds");
        timelinePositionLabel.setTextColor(Color.WHITE);        layout.addView(timelinePositionLabel);

        timelineSeek = new SeekBar(this);
        timelineSeek.setMax(100);
        layout.addView(timelineSeek);

        timelineSeek.setOnSeekBarChangeListener(
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(
                    SeekBar bar, int progress, boolean user) {
                    if (user && videoDurationMs > 0) {
                        int position = progress * videoDurationMs / 100;
                        timelinePositionLabel.setText(
                            "Playback position: " +
                            (position / 1000) + " seconds");
                    }
                }

                public void onStartTrackingTouch(SeekBar bar) {}

                public void onStopTrackingTouch(SeekBar bar) {
                    if (videoDurationMs > 0) {
                        int position =
                            bar.getProgress() * videoDurationMs / 100;
                        videoView.seekTo(position);
                    }
                }
            });


        Button splitButton = new Button(this);
splitButton.setText("✂ Split Clip");
splitButton.setOnClickListener(v -> {
    if (videoDurationMs <= 0) {
        Toast.makeText(this, "Select a video first",
                Toast.LENGTH_SHORT).show();
        return;
    }

    int splitPosition = videoView.getCurrentPosition();

    if (splitPosition <= 0 || splitPosition >= videoDurationMs) {
        Toast.makeText(this, "Move to a position inside the video",
                Toast.LENGTH_SHORT).show();
        return;
    }

    Toast.makeText(this,
            "Split point selected: " + (splitPosition / 1000) + " seconds",
            Toast.LENGTH_LONG).show();
});
        layout.addView(splitButton);
        Button back = new Button(this);
        back.setText("Back to Home");
        back.setOnClickListener(v -> finish());
        layout.addView(back);

        setContentView(layout);

        timelineHandler =
            new android.os.Handler(android.os.Looper.getMainLooper());

        timelineUpdater = new Runnable() {
            @Override
            public void run() {
                if (videoView != null && videoDurationMs > 0
                    && timelineSeek != null) {

                    int currentPosition = videoView.getCurrentPosition();
                    int progress =
                        currentPosition * 100 / videoDurationMs;

                    timelineSeek.setProgress(progress);

                    timelinePositionLabel.setText(
                        "Playback position: " +
                        (currentPosition / 1000) + " seconds");
                }

                timelineHandler.postDelayed(this, 300);
            }
        };

        timelineHandler.post(timelineUpdater);
    }


    @Override
    protected void onDestroy() {
        if (timelineHandler != null && timelineUpdater != null) {
            timelineHandler.removeCallbacks(timelineUpdater);
        }
        super.onDestroy();
    }


    void trimAndSave(Uri sourceUri) {
    new Thread(() -> {
        MediaExtractor extractor = new MediaExtractor();
        MediaMuxer muxer = null;
        boolean muxerStarted = false;
        String message;

        try {
            extractor.setDataSource(this, sourceUri, null);

            int trackCount = extractor.getTrackCount();
            int[] trackMap = new int[trackCount];
            java.util.Arrays.fill(trackMap, -1);

            File folder = getExternalFilesDir(
                Environment.DIRECTORY_MOVIES);
            if (folder == null) {
                throw new IOException("Storage unavailable");
            }

            final File output = new File(folder,
                "ZeeEdit_Trimmed_" + System.currentTimeMillis()
                + ".mp4");
            final String outputPath = output.getAbsolutePath();

            muxer = new MediaMuxer(outputPath,
                MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);

            int bufferSize = 2 * 1024 * 1024;
            int addedTracks = 0;

            for (int i = 0; i < trackCount; i++) {
                MediaFormat format = extractor.getTrackFormat(i);
                String mime = format.getString(MediaFormat.KEY_MIME);

                if (mime != null &&
                    (mime.startsWith("video/") ||
                     mime.startsWith("audio/"))) {
                    trackMap[i] = muxer.addTrack(format);
                    addedTracks++;
                    extractor.selectTrack(i);

                    if (format.containsKey(
                        MediaFormat.KEY_MAX_INPUT_SIZE)) {
                        bufferSize = Math.max(bufferSize,
                            format.getInteger(
                                MediaFormat.KEY_MAX_INPUT_SIZE));
                    }
                }
            }

            if (addedTracks == 0) {
                throw new IOException("No supported audio or video tracks");
            }

            long startUs = trimStartMs * 1000L;
            long endUs = trimEndMs * 1000L;

            extractor.seekTo(startUs,
                MediaExtractor.SEEK_TO_NEXT_SYNC);

            muxer.start();
            muxerStarted = true;

            ByteBuffer buffer = ByteBuffer.allocateDirect(bufferSize);
            MediaCodec.BufferInfo info = new MediaCodec.BufferInfo();
            boolean wroteSamples = false;

            while (true) {
                int track = extractor.getSampleTrackIndex();
                if (track < 0) break;

                long sampleTime = extractor.getSampleTime();
                if (sampleTime < 0 || sampleTime >= endUs) break;

                if (sampleTime >= startUs && trackMap[track] >= 0) {
                    buffer.clear();
                    int size = extractor.readSampleData(buffer, 0);

                    if (size < 0) break;

                    info.set(0, size, sampleTime - startUs,
                        extractor.getSampleFlags());

                    muxer.writeSampleData(trackMap[track], buffer, info);
                    wroteSamples = true;
                }

                extractor.advance();
            }

            if (!wroteSamples) {
                throw new IOException("No samples found in selected range");
            }

            muxer.stop();
            muxerStarted = false;
            muxer.release();
            muxer = null;

            message = "Trimmed video saved: " + outputPath;

        } catch (Exception e) {
            message = "Trimming failed: " + e.getMessage();

        } finally {
            try {
                if (muxer != null) {
                    if (muxerStarted) muxer.stop();
                    muxer.release();
                }
            } catch (Exception ignored) {}

            extractor.release();
        }

        final String resultMessage = message;
        runOnUiThread(() ->
            Toast.makeText(this, resultMessage,
                Toast.LENGTH_LONG).show());
    }).start();
}
}
