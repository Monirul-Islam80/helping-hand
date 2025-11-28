package com.monirul.helpinghand;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.InputStream;

public class SetCoordinateActivity extends AppCompatActivity {

    public static final String EXTRA_SCREENSHOT_URI = "screenshot_uri";
    public static final String EXTRA_SCREENSHOT_PATH = "screenshot_path";
    public static final String EXTRA_RETURN_RESULT = "return_result";

    private String key;
    private boolean returnResult;
    private TextView tvInstruction;
    private TextView tvCoords;
    private ImageView ivScreenshot;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_set_coordinate);

        key = getIntent().getStringExtra("key");
        returnResult = getIntent().getBooleanExtra(EXTRA_RETURN_RESULT, false);

        tvInstruction = findViewById(R.id.tvInstruction);
        tvCoords = findViewById(R.id.tvCoords);
        ivScreenshot = findViewById(R.id.ivScreenshot);
        View overlay = findViewById(R.id.overlayView);

        loadScreenshot();

        tvInstruction.setText("Tap anywhere to set click position");

        overlay.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN || 
                event.getAction() == MotionEvent.ACTION_MOVE) {
                
                int x = (int) event.getRawX();
                int y = (int) event.getRawY();

                tvCoords.setText("(" + x + ", " + y + ")");
                tvCoords.setVisibility(View.VISIBLE);
            }

            if (event.getAction() == MotionEvent.ACTION_UP) {
                int x = (int) event.getRawX();
                int y = (int) event.getRawY();

                if (returnResult) {
                    Intent result = new Intent();
                    result.putExtra("x", x);
                    result.putExtra("y", y);
                    setResult(RESULT_OK, result);
                } else if (key != null) {
                    CoordinateStore.save(this, key, x, y);
                }

                overlay.postDelayed(this::finish, 200);
            }
            return true;
        });

        findViewById(R.id.btnCancel).setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });
    }

    private void loadScreenshot() {
        String uriString = getIntent().getStringExtra(EXTRA_SCREENSHOT_URI);
        if (uriString != null) {
            try {
                Uri uri = Uri.parse(uriString);
                InputStream inputStream = getContentResolver().openInputStream(uri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                if (bitmap != null) {
                    ivScreenshot.setImageBitmap(bitmap);
                    ivScreenshot.setVisibility(View.VISIBLE);
                }
                if (inputStream != null) inputStream.close();
                return;
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        String path = getIntent().getStringExtra(EXTRA_SCREENSHOT_PATH);
        if (path != null) {
            File file = new File(path);
            if (file.exists()) {
                Bitmap bitmap = BitmapFactory.decodeFile(path);
                if (bitmap != null) {
                    ivScreenshot.setImageBitmap(bitmap);
                    ivScreenshot.setVisibility(View.VISIBLE);
                }
            }
        }
    }
}
