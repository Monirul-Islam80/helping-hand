package com.monirul.helpinghand;

import android.content.Context;
import android.content.SharedPreferences;


public class ActionStore {

    private static final String PREFS_NAME = "action_store";

    public static final String VOL_UP = "vol_up";
    public static final String VOL_DOWN = "vol_down";
    public static final String VOL_MUTE = "vol_mute";
    public static final String P1 = "program_1";
    public static final String P2 = "program_2";
    public static final String P3 = "program_3";

    private final SharedPreferences prefs;

    public ActionStore(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public void setTargetApp(String packageName, String activityName, String appName) {
        prefs.edit()
                .putString("target_package", packageName)
                .putString("target_activity", activityName)
                .putString("target_appname", appName)
                .apply();
    }

    public void setScreenshotPath(String path) {
        prefs.edit().putString("screenshot_path", path).apply();
    }

    public void setCoordinates(String action, int x, int y) {
        prefs.edit()
                .putInt(action + "_x", x)
                .putInt(action + "_y", y)
                .apply();
    }

    public void setDelay(String action, long delay) {
        prefs.edit()
                .putLong(action + "_delay", delay)
                .apply();
    }

    public String getPackage() {
        return prefs.getString("target_package", null);
    }

    public String getActivity() {
        return prefs.getString("target_activity", null);
    }

    public String getAppName() {
        return prefs.getString("target_appname", null);
    }

    public String getScreenshotPath() {
        return prefs.getString("screenshot_path", null);
    }

    public int getX(String action) {
        return prefs.getInt(action + "_x", -1);
    }

    public int getY(String action) {
        return prefs.getInt(action + "_y", -1);
    }

    public long getDelay(String action) {
        return prefs.getLong(action + "_delay", 1000);
    }

    public boolean isConfigured(String action) {
        return getPackage() != null && getX(action) != -1;
    }

    public boolean hasTargetApp() {
        return getPackage() != null;
    }

    public static String getDisplayName(String action) {
        switch (action) {
            case VOL_UP: return "Volume +";
            case VOL_DOWN: return "Volume −";
            case VOL_MUTE: return "Mute";
            case P1: return "Program 1";
            case P2: return "Program 2";
            case P3: return "Program 3";
            default: return action;
        }
    }

    // Get al action keys
    public static String[] getAllActions() {
        return new String[] { VOL_UP, VOL_DOWN, VOL_MUTE, P1, P2, P3 };
    }
}
