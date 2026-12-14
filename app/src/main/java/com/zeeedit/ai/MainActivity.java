package com.zeeedit.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout main;
    int purple = Color.rgb(135, 85, 255);
    int white = Color.WHITE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(12, 12, 20));
        getWindow().setNavigationBarColor(Color.rgb(12, 12, 20));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.rgb(12, 12, 20));

        main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(22, 30, 22, 30);

        scroll.addView(main);
        setContentView(scroll);

ImageView logo = new ImageView(this);
logo.setImageResource(R.drawable.zeeedit_logo);
logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
logo.setAdjustViewBounds(true);

LinearLayout.LayoutParams logoParams =
    new LinearLayout.LayoutParams(220, 180);

logoParams.gravity = Gravity.CENTER_HORIZONTAL;
logoParams.bottomMargin = 16;

main.addView(logo, logoParams);

addText("EDIT SMARTER. CREATE BETTER.", 12, white, true);


        addSpace(28);

        addText("Your creativity,", 25, white, true);
        addText("powered by AI.", 25, purple, true);

        addSpace(20);

        addButton("＋  Create New Project", () -> openVideoPicker());

        addSpace(12);

        addButton("✦  AI Editing Assistant", () ->
            showAssistant()
        );

        addSpace(30);

        addText("CREATIVE STUDIO", 14, purple, true);

        addSpace(12);

        addButton("✂  Video Editor", () -> openEditor());

        addButton("◉  AI Captions", () -> showMessage(
            "Automatic captions are planned for a future update."
        ));

        addButton("♫  Audio & Music", () -> showMessage(
            "Audio editing is coming soon."
        ));

        addButton("◈  Effects & Filters", () -> showMessage(
            "Creative effects are coming soon."
        ));

        addSpace(30);

        addText("RECENT PROJECTS", 14, purple, true);

        addSpace(10);

        addText("No projects yet. Start creating!", 15,
            Color.LTGRAY, false);

        addSpace(35);

        addText("ZeeEdit AI  •  Version 1.0", 12,
            Color.GRAY, false);
    }

    void addText(String value, int size, int color, boolean bold) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);

        if (bold) {
            text.setTypeface(null, Typeface.BOLD);
        }

        text.setPadding(0, 5, 0, 5);
        main.addView(text);
    }

    void addSpace(int height) {
        Space space = new Space(this);
        main.addView(space, new LinearLayout.LayoutParams(
            1, height
        ));
    }

    void addButton(String label, Runnable action) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(white);
        button.setTextSize(15);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER_VERTICAL);
        button.setPadding(18, 12, 18, 12);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(Color.rgb(35, 32, 52));
        shape.setCornerRadius(22);
        shape.setStroke(1, purple);

        button.setBackground(shape);

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 62
            );

        params.bottomMargin = 12;
        main.addView(button, params);

        button.setOnClickListener(v -> action.run());
    }

    void openVideoPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("video/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        startActivityForResult(intent, 100);
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == 100 && resultCode == RESULT_OK
            && data != null) {

            android.net.Uri videoUri = data.getData();

            Intent editorIntent = new Intent(this, EditorActivity.class);
            editorIntent.setData(videoUri);
            editorIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(editorIntent);
        }
    }

    void showAssistant() {
        new android.app.AlertDialog.Builder(this)
            .setTitle("✦ ZeeEdit AI Assistant")
            .setMessage(
                "Your AI editing assistant is being developed. " +
                "Soon you'll be able to describe your video " +
                "and receive intelligent editing suggestions."
            )
            .setPositiveButton("Let's create", (d, w) -> {})
            .show();
    }

    void showMessage(String message) {
        Toast.makeText(this, message,
            Toast.LENGTH_LONG).show();
    }

    void openEditor() {
        Intent intent = new Intent(this, EditorActivity.class);
        startActivity(intent);
    }
}
