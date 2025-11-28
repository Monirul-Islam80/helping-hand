package com.monirul.helpinghand;

import android.media.Image;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.wearable.MessageClient;
import com.google.android.gms.wearable.Node;
import com.google.android.gms.wearable.NodeClient;
import com.google.android.gms.wearable.Wearable;

import java.util.List;

public class MainActivity extends FragmentActivity {

    private static final String TAG = "WearMainActivity";
    private static final String MESSAGE_PATH = "/helping_hand_command";

    // Command constants - these must match the phone app
    public static final String CMD_VOL_UP = "vol_up";
    public static final String CMD_VOL_DOWN = "vol_down";
    public static final String CMD_VOL_MUTE= "vol_mute";
    public static final String CMD_P1 = "program_1";
    public static final String CMD_P2 = "program_2";
    public static final String CMD_P3 = "program_3";

    private MessageClient messageClient;
    private NodeClient nodeClient;
    private TextView tvStatus;
    private Vibrator vibrator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        messageClient = Wearable.getMessageClient(this);
        nodeClient = Wearable.getNodeClient(this);
        vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);


        setupButton(R.id.btnVolUp, CMD_VOL_UP, "Vol +",true);
        setupButton(R.id.btnVolDown, CMD_VOL_DOWN, "Vol −",true);
        setupButton(R.id.btnMute, CMD_VOL_MUTE, "Mute",true);
        setupButton(R.id.btnP1, CMD_P1, "P1",false);
        setupButton(R.id.btnP2, CMD_P2, "P2",false);
        setupButton(R.id.btnP3, CMD_P3, "P3",false);

        checkPhoneConnection();
    }

    private void setupButton(int buttonId, String command, String label,Boolean isib) {
  if(isib){
      ImageButton button = findViewById(buttonId);
      button.setOnClickListener(v -> {
          vibrateButton();
          sendCommandToPhone(command, label);
      });
  }else{
      Button button = findViewById(buttonId);
      button.setOnClickListener(v -> {
          vibrateButton();
          sendCommandToPhone(command, label);
      });
  }
    }

    private void vibrateButton() {
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE));
        }
    }

    private void vibrateSuccess() {
        if (vibrator != null && vibrator.hasVibrator()) {
            vibrator.vibrate(VibrationEffect.createOneShot(100, VibrationEffect.DEFAULT_AMPLITUDE));
        }
    }

    private void vibrateError() {
        if (vibrator != null && vibrator.hasVibrator()) {
            long[] pattern = {0, 100, 100, 100};
            vibrator.vibrate(VibrationEffect.createWaveform(pattern, -1));
        }
    }

    private void checkPhoneConnection() {
        nodeClient.getConnectedNodes()
                .addOnSuccessListener(nodes -> {
                    if (nodes.isEmpty()) {
                        updateStatus("No phone", false);
                    } else {
                        updateStatus("Connected", true);
                    }
                })
                .addOnFailureListener(e -> {
                    updateStatus("Error", false);
                });
    }

    private void sendCommandToPhone(String command, String label) {
        updateStatus("Sending " + label + "...", true);

        nodeClient.getConnectedNodes()
                .addOnSuccessListener(nodes -> {
                    if (nodes.isEmpty()) {
                        updateStatus("No phone found", false);
                        vibrateError();
                        return;
                    }

                    for (Node node : nodes) {
                        messageClient.sendMessage(node.getId(), MESSAGE_PATH, command.getBytes())
                                .addOnSuccessListener(messageId -> {
                                    Log.d(TAG, "Message sent: " + command + " to " + node.getDisplayName());
                                    updateStatus("Sent " + label, true);
                                    vibrateSuccess();

                                })
                                .addOnFailureListener(e -> {
                                    Log.e(TAG, "Failed to send message", e);
                                    updateStatus("Failed", false);
                                    vibrateError();
                                });
                    }
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Failed to get nodes", e);
                    updateStatus("Connection error", false);
                    vibrateError();
                });
    }

    private void updateStatus(String status, boolean isGood) {
//        runOnUiThread(() -> {
////            tvStatus.setTextColor(isGood ? 0xFF4CAF50 : 0xFFF44336);
//        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        checkPhoneConnection();
    }
}

