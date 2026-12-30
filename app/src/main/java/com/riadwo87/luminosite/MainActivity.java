package com.riadwo87.luminosite;

import android.Manifest;
import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

public final class MainActivity extends Activity {
    private TextView statusText;
    private Button permissionButton;
    private int pendingPercent = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        if (checkSelfPermission(Manifest.permission.READ_PHONE_STATE) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.READ_PHONE_STATE}, 1);
        }
        statusText = findViewById(R.id.status_text);
        permissionButton = findViewById(R.id.permission_button);
        findViewById(R.id.brightness_50).setOnClickListener(view -> setBrightness(50));
        findViewById(R.id.brightness_75).setOnClickListener(view -> setBrightness(75));
        findViewById(R.id.brightness_100).setOnClickListener(view -> setBrightness(100));
        permissionButton.setOnClickListener(view -> openWriteSettings());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (Settings.System.canWrite(this) && pendingPercent >= 0) {
            int percent = pendingPercent;
            pendingPercent = -1;
            setBrightness(percent);
        } else {
            updatePermissionState();
        }
        BrightnessTileService.refresh(this);
    }

    private void updatePermissionState() {
        boolean canWrite = Settings.System.canWrite(this);
        permissionButton.setVisibility(canWrite ? View.GONE : View.VISIBLE);
        if (canWrite) {
            statusText.setText(getString(R.string.current_brightness, currentPercent()));
        } else {
            statusText.setText(R.string.permission_required);
        }
    }

    private void setBrightness(int percent) {
        int systemValue = BrightnessUtils.percentToSystem(percent);
        if (Settings.System.canWrite(this) && applyBrightnessWithSystem(systemValue)) {
            showBrightnessUpdated(percent);
            return;
        }
        applyBrightnessWithRoot(systemValue, percent);
    }

    private boolean applyBrightnessWithSystem(int systemValue) {
        try {
            boolean modeUpdated = Settings.System.putInt(
                    getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS_MODE,
                    Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            );
            boolean brightnessUpdated = Settings.System.putInt(
                    getContentResolver(),
                    Settings.System.SCREEN_BRIGHTNESS,
                    systemValue
            );
            return modeUpdated && brightnessUpdated && isBrightnessActual(systemValue);
        } catch (SecurityException exception) {
            return false;
        }
    }

    private void applyBrightnessWithRoot(int systemValue, int percent) {
        new Thread(() -> {
            boolean updated = RootUtils.setBrightness(systemValue) && isBrightnessActual(systemValue);
            runOnUiThread(() -> {
                if (updated) {
                    showBrightnessUpdated(percent);
                } else if (!Settings.System.canWrite(this)) {
                    pendingPercent = percent;
                    statusText.setText(R.string.permission_required);
                    Toast.makeText(this, R.string.permission_required, Toast.LENGTH_LONG).show();
                    openWriteSettings();
                } else {
                    showBrightnessError();
                }
            });
        }).start();
    }

    private boolean isBrightnessActual(int systemValue) {
        int actualValue = Settings.System.getInt(
                getContentResolver(),
                Settings.System.SCREEN_BRIGHTNESS,
                -1
        );
        return actualValue == systemValue;
    }

    private void showBrightnessUpdated(int percent) {
        statusText.setText(getString(R.string.brightness_updated, percent));
        Toast.makeText(this, getString(R.string.brightness_updated, percent), Toast.LENGTH_SHORT).show();
        BrightnessTileService.refresh(this);
    }

    private void showBrightnessError() {
        statusText.setText(R.string.brightness_error);
        Toast.makeText(this, R.string.brightness_error, Toast.LENGTH_LONG).show();
    }

    private int currentPercent() {
        int value = Settings.System.getInt(
                getContentResolver(),
                Settings.System.SCREEN_BRIGHTNESS,
                BrightnessUtils.percentToSystem(50)
        );
        return BrightnessUtils.systemToPercent(value);
    }

    private void openWriteSettings() {
        Intent intent = new Intent(
                Settings.ACTION_MANAGE_WRITE_SETTINGS,
                Uri.parse("package:" + getPackageName())
        );
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException exception) {
            startActivity(new Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS));
        }
    }
}
