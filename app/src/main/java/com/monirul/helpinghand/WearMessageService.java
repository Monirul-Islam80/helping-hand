package com.monirul.helpinghand;

import android.content.Context;
import android.content.Intent;
import android.os.PowerManager;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.wearable.MessageEvent;
import com.google.android.gms.wearable.WearableListenerService;

public class WearMessageService extends WearableListenerService {

    private static final String TAG = "WearMessageService";
    private static final String MESSAGE_PATH = "/helping_hand_command";
    private PowerManager.WakeLock wakeLock;

    @Override
    public void onMessageReceived(@NonNull MessageEvent messageEvent) {
        Log.d(TAG, "Message received: " + messageEvent.getPath());

        if (MESSAGE_PATH.equals(messageEvent.getPath())) {
            String command = new String(messageEvent.getData());
            Log.d(TAG, "Command: " + command);

            wakeUpPhone();

            executeAction(command);
        }
    }

    private void wakeUpPhone() {
        PowerManager powerManager = (PowerManager) getSystemService(Context.POWER_SERVICE);
        if (powerManager != null) {
            if (wakeLock != null && wakeLock.isHeld()) {
                wakeLock.release();
            }

            wakeLock = powerManager.newWakeLock(
                    PowerManager.SCREEN_BRIGHT_WAKE_LOCK | 
                    PowerManager.ACQUIRE_CAUSES_WAKEUP |
                    PowerManager.ON_AFTER_RELEASE,
                    "HelpingHand:WakeUp"
            );
            wakeLock.acquire(10000);
            Log.d(TAG, "Phone woken up");
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (wakeLock != null && wakeLock.isHeld()) {
            wakeLock.release();
            wakeLock = null;
        }
    }

    private void executeAction(String action) {
        ActionStore store = new ActionStore(this);

        if (!store.isConfigured(action)) {
            Log.w(TAG, "Action not configured: " + action);
            return;
        }

        String packageName = store.getPackage();
        String activityName = store.getActivity();
        int x = store.getX(action);
        int y = store.getY(action);
        long delay = store.getDelay(action);

        try {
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
                Log.d(TAG, "Launched app: " + packageName);
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to launch app", e);
            return;
        }

        MyAccessibilityService.triggerClick(x, y, delay);
        Log.d(TAG, "Triggered click at (" + x + ", " + y + ") after " + delay + "ms");
    }
}
