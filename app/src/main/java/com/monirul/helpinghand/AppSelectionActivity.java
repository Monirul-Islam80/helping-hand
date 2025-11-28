package com.monirul.helpinghand;

import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AppSelectionActivity extends AppCompatActivity {

    public static final String EXTRA_PACKAGE_NAME = "package_name";
    public static final String EXTRA_APP_NAME = "app_name";
    public static final String EXTRA_ACTIVITY_NAME = "activity_name";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_app_selection);

        RecyclerView recyclerView = findViewById(R.id.appsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        List<AppInfo> apps = getInstalledApps();
        AppAdapter adapter = new AppAdapter(apps, app -> {
            Intent result = new Intent();
            result.putExtra(EXTRA_PACKAGE_NAME, app.packageName);
            result.putExtra(EXTRA_APP_NAME, app.appName);
            result.putExtra(EXTRA_ACTIVITY_NAME, app.activityName);
            setResult(RESULT_OK, result);
            finish();
        });
        recyclerView.setAdapter(adapter);
    }

    private List<AppInfo> getInstalledApps() {
        List<AppInfo> apps = new ArrayList<>();
        PackageManager pm = getPackageManager();

        Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
        mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);

        List<ResolveInfo> resolveInfos = pm.queryIntentActivities(mainIntent, 0);

        for (ResolveInfo info : resolveInfos) {
            String packageName = info.activityInfo.packageName;
            if (packageName.equals(getPackageName())) continue;

            String appName = info.loadLabel(pm).toString();
            String activityName = info.activityInfo.name;
            Drawable icon = info.loadIcon(pm);

            apps.add(new AppInfo(appName, packageName, activityName, icon));
        }

        Collections.sort(apps, (a, b) -> a.appName.compareToIgnoreCase(b.appName));
        return apps;
    }

    static class AppInfo {
        String appName;
        String packageName;
        String activityName;
        Drawable icon;

        AppInfo(String appName, String packageName, String activityName, Drawable icon) {
            this.appName = appName;
            this.packageName = packageName;
            this.activityName = activityName;
            this.icon = icon;
        }
    }

    interface OnAppSelectedListener {
        void onAppSelected(AppInfo app);
    }

    static class AppAdapter extends RecyclerView.Adapter<AppAdapter.ViewHolder> {
        private final List<AppInfo> apps;
        private final OnAppSelectedListener listener;

        AppAdapter(List<AppInfo> apps, OnAppSelectedListener listener) {
            this.apps = apps;
            this.listener = listener;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_app, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            AppInfo app = apps.get(position);
            holder.appName.setText(app.appName);
            holder.packageName.setText(app.packageName);
            holder.icon.setImageDrawable(app.icon);
            holder.itemView.setOnClickListener(v -> listener.onAppSelected(app));
        }

        @Override
        public int getItemCount() {
            return apps.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            ImageView icon;
            TextView appName;
            TextView packageName;

            ViewHolder(View view) {
                super(view);
                icon = view.findViewById(R.id.appIcon);
                appName = view.findViewById(R.id.appName);
                packageName = view.findViewById(R.id.appPackage);
            }
        }
    }
}

