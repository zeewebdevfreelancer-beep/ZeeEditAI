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
