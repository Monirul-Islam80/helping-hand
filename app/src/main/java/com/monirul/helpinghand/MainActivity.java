package com.monirul.helpinghand;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends AppCompatActivity {

    private ActionStore actionStore;
    private ActionAdapter adapter;
    private TextView tvAccessibilityStatus;
    private TextView tvTargetApp;
    private TextView tvScreenshotStatus;
    private ImageView ivScreenshotPreview;
    private String pendingAction;

    private final ActivityResultLauncher<Intent> appSelectionLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String packageName = result.getData().getStringExtra(AppSelectionActivity.EXTRA_PACKAGE_NAME);
                    String appName = result.getData().getStringExtra(AppSelectionActivity.EXTRA_APP_NAME);
                    String activityName = result.getData().getStringExtra(AppSelectionActivity.EXTRA_ACTIVITY_NAME);

                    actionStore.setTargetApp(packageName, activityName, appName);
                    updateTargetAppDisplay();
                    adapter.notifyDataSetChanged();
                }
            });

    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Uri uri = result.getData().getData();
                    if (uri != null) {
                        saveScreenshotFromUri(uri);
                    }
                }
            });

    private final ActivityResultLauncher<Intent> coordinateLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && pendingAction != null) {
                    int x = result.getData().getIntExtra("x", -1);
                    int y = result.getData().getIntExtra("y", -1);

                    if (x != -1 && y != -1) {
                        actionStore.setCoordinates(pendingAction, x, y);
                        adapter.notifyDataSetChanged();
                    }
                    pendingAction = null;
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        actionStore = new ActionStore(this);

        initViews();
        setupActionsList();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateAccessibilityStatus();
        updateTargetAppDisplay();
        updateScreenshotDisplay();
        adapter.notifyDataSetChanged();
    }

    private void initViews() {
        tvAccessibilityStatus = findViewById(R.id.tvAccessibilityStatus);
        tvTargetApp = findViewById(R.id.tvTargetApp);
        tvScreenshotStatus = findViewById(R.id.tvScreenshotStatus);
        ivScreenshotPreview = findViewById(R.id.ivScreenshotPreview);

        findViewById(R.id.btnEnableAccessibility).setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            startActivity(intent);
        });

        findViewById(R.id.btnSelectApp).setOnClickListener(v -> {
            Intent intent = new Intent(this, AppSelectionActivity.class);
            appSelectionLauncher.launch(intent);
        });

        findViewById(R.id.btnSetScreenshot).setOnClickListener(v -> {
            showScreenshotOptions();
        });
    }

    private void showScreenshotOptions() {
        String[] options = {"Choose from Gallery", "Clear Screenshot"};

        new AlertDialog.Builder(this)
                .setTitle("Screenshot for position picker")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        Intent galleryIntent = new Intent(Intent.ACTION_PICK,
                                MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                        galleryLauncher.launch(galleryIntent);
                    } else {
                        clearScreenshot();
                    }
                })
                .show();
    }

    private void saveScreenshotFromUri(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            if (inputStream != null) inputStream.close();

            if (bitmap != null) {
                File screenshotsDir = new File(getFilesDir(), "screenshots");
                if (!screenshotsDir.exists()) {
                    screenshotsDir.mkdirs();
                }

                File file = new File(screenshotsDir, "target_app.png");
                FileOutputStream fos = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.PNG, 90, fos);
                fos.close();

                actionStore.setScreenshotPath(file.getAbsolutePath());
                updateScreenshotDisplay();
                Toast.makeText(this, "Screenshot saved", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearScreenshot() {
        String path = actionStore.getScreenshotPath();
        if (path != null) {
            File file = new File(path);
            if (file.exists()) {
                file.delete();
            }
        }
        actionStore.setScreenshotPath(null);
        updateScreenshotDisplay();
    }

    private void updateScreenshotDisplay() {
        String path = actionStore.getScreenshotPath();
        if (path != null && new File(path).exists()) {
            Bitmap bitmap = BitmapFactory.decodeFile(path);
            if (bitmap != null) {
                ivScreenshotPreview.setImageBitmap(bitmap);
                ivScreenshotPreview.setVisibility(View.VISIBLE);
                tvScreenshotStatus.setText("✓ Screenshot set");
                tvScreenshotStatus.setTextColor(0xFF4CAF50);
                return;
            }
        }

        ivScreenshotPreview.setVisibility(View.GONE);
        tvScreenshotStatus.setText("No screenshot (optional)");
        tvScreenshotStatus.setTextColor(0xFF888888);
    }

    private void updateTargetAppDisplay() {
        String appName = actionStore.getAppName();
        if (appName != null) {
            tvTargetApp.setText(appName);
            tvTargetApp.setTextColor(0xFF4CAF50);
        } else {
            tvTargetApp.setText("No app selected");
            tvTargetApp.setTextColor(0xFF888888);
        }
    }

    private void setupActionsList() {
        RecyclerView recyclerView = findViewById(R.id.rvActions);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ActionAdapter(ActionStore.getAllActions(), actionStore, new ActionAdapter.Listener() {
            @Override
            public void onSetCoordinate(String action) {
                if (!actionStore.hasTargetApp()) {
                    Toast.makeText(MainActivity.this, "Select target app first", Toast.LENGTH_SHORT).show();
                    return;
                }
                pendingAction = action;
                Intent intent = new Intent(MainActivity.this, SetCoordinateActivity.class);
                intent.putExtra(SetCoordinateActivity.EXTRA_RETURN_RESULT, true);
                String screenshotPath = actionStore.getScreenshotPath();
                if (screenshotPath != null) {
                    intent.putExtra(SetCoordinateActivity.EXTRA_SCREENSHOT_PATH, screenshotPath);
                }
                coordinateLauncher.launch(intent);
            }

            @Override
            public void onTest(String action) {
                testAction(action);
            }
        });
        recyclerView.setAdapter(adapter);
    }

    private void updateAccessibilityStatus() {
        boolean enabled = isAccessibilityServiceEnabled();
        if (enabled) {
            tvAccessibilityStatus.setText("✓ Accessibility Enabled");
            tvAccessibilityStatus.setTextColor(0xFF4CAF50);
        } else {
            tvAccessibilityStatus.setText("✗ Enable Accessibility Service");
            tvAccessibilityStatus.setTextColor(0xFFF44336);
        }
    }

    private boolean isAccessibilityServiceEnabled() {
        String serviceName = getPackageName() + "/" + MyAccessibilityService.class.getCanonicalName();
        String enabledServices = Settings.Secure.getString(
                getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        );
        if (enabledServices == null) return false;
        return enabledServices.contains(serviceName);
    }

    private void testAction(String action) {
        if (!isAccessibilityServiceEnabled()) {
            Toast.makeText(this, "Enable Accessibility Service first", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!actionStore.isConfigured(action)) {
            Toast.makeText(this, "Configure app and coordinates first", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            String packageName = actionStore.getPackage();
            String activityName = actionStore.getActivity();

            Intent intent;
            if (activityName != null) {
                intent = new Intent();
                intent.setClassName(packageName, activityName);
            } else {
                intent = getPackageManager().getLaunchIntentForPackage(packageName);
            }

            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Failed to open app", Toast.LENGTH_SHORT).show();
            return;
        }

        int x = actionStore.getX(action);
        int y = actionStore.getY(action);
        long delay = actionStore.getDelay(action);

        MyAccessibilityService.triggerClick(x, y, delay);
        Toast.makeText(this, "Running: " + ActionStore.getDisplayName(action), Toast.LENGTH_SHORT).show();
    }

    static class ActionAdapter extends RecyclerView.Adapter<ActionAdapter.ViewHolder> {
        private final String[] actions;
        private final ActionStore actionStore;
        private final Listener listener;

        interface Listener {
            void onSetCoordinate(String action);
            void onTest(String action);
        }

        ActionAdapter(String[] actions, ActionStore actionStore, Listener listener) {
            this.actions = actions;
            this.actionStore = actionStore;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_action, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String action = actions[position];

            holder.tvName.setText(ActionStore.getDisplayName(action));

            int x = actionStore.getX(action);
            int y = actionStore.getY(action);
            if (x != -1) {
                holder.tvCoords.setText("(" + x + ", " + y + ")");
                holder.tvCoords.setTextColor(0xFF4CAF50);
            } else {
                holder.tvCoords.setText("Not set");
                holder.tvCoords.setTextColor(0xFF888888);
            }

            holder.btnCoord.setOnClickListener(v -> listener.onSetCoordinate(action));
            holder.btnTest.setOnClickListener(v -> listener.onTest(action));

            boolean configured = actionStore.isConfigured(action);
            holder.itemView.setAlpha(configured ? 1.0f : 0.7f);
        }

        @Override
        public int getItemCount() {
            return actions.length;
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvName, tvCoords;
            Button btnCoord, btnTest;

            ViewHolder(View view) {
                super(view);
                tvName = view.findViewById(R.id.tvActionName);
                tvCoords = view.findViewById(R.id.tvCoordinates);
                btnCoord = view.findViewById(R.id.btnSetCoord);
                btnTest = view.findViewById(R.id.btnTest);
            }
        }
    }
}
