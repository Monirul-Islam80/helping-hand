package com.monirul.helpinghand;

import android.content.Context;
import android.content.SharedPreferences;

public class CoordinateStore {

    public static void save(Context ctx, String key, int x, int y) {
        SharedPreferences prefs = ctx.getSharedPreferences("coords", Context.MODE_PRIVATE);
        prefs.edit()
                .putInt(key + "_x", x)
                .putInt(key + "_y", y)
                .apply();
    }

    public static int[] load(Context ctx, String key) {
        SharedPreferences prefs = ctx.getSharedPreferences("coords", Context.MODE_PRIVATE);
        int x = prefs.getInt(key + "_x", -1);
        int y = prefs.getInt(key + "_y", -1);
        return new int[]{x, y};
    }
}
