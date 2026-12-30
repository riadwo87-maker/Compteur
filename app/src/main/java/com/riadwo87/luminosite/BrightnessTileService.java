package com.riadwo87.luminosite;

import android.content.ComponentName;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

public final class BrightnessTileService extends TileService {
    private boolean brightnessChangeInProgress;

    @Override
    public void onClick() {
        super.onClick();
        if (brightnessChangeInProgress) {
            return;
        }
        int nextPercent = BrightnessUtils.nextPercent(currentPercent());
        int systemValue = BrightnessUtils.percentToSystem(nextPercent);
        if (Settings.System.canWrite(this) && setBrightnessWithSystem(systemValue)) {
            updateTile();
            return;
        }
        brightnessChangeInProgress = true;
        new Thread(() -> {
            boolean updated = false;
            try {
                updated = RootUtils.setBrightness(systemValue) && isBrightnessActual(systemValue);
            } catch (SecurityException exception) {
                updated = false;
            }
            boolean finalUpdated = updated;
            new Handler(Looper.getMainLooper()).post(() -> {
                brightnessChangeInProgress = false;
                updateTile();
                if (!finalUpdated) {
                    int message = Settings.System.canWrite(this)
                            ? R.string.brightness_error
                            : R.string.permission_required;
                    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    @Override
    public void onTileAdded() {
        super.onTileAdded();
        updateTile();
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        updateTile();
    }

    public static void refresh(Context context) {
        TileService.requestListeningState(
                context,
                new ComponentName(context, BrightnessTileService.class)
        );
    }

    private boolean setBrightnessWithSystem(int systemValue) {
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

    private boolean isBrightnessActual(int systemValue) {
        int actualValue = Settings.System.getInt(
                getContentResolver(),
                Settings.System.SCREEN_BRIGHTNESS,
                -1
        );
        return actualValue == systemValue;
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        boolean canWrite = Settings.System.canWrite(this);
        int percent = currentPercent();
        tile.setIcon(Icon.createWithBitmap(createPercentageIcon(percent, canWrite)));
        tile.setState(canWrite ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(R.string.tile_percentage, percent));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(canWrite
                    ? getString(R.string.tile_subtitle)
                    : getString(R.string.tile_subtitle_permission));
        }
        tile.updateTile();
    }

    private Bitmap createPercentageIcon(int percent, boolean active) {
        int size = 192;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(active ? Color.WHITE : Color.DKGRAY);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(80f);
        paint.setFakeBoldText(true);
        String text = percent + " %";
        float maxWidth = size * 0.92f;
        float textWidth = paint.measureText(text);
        if (textWidth > maxWidth) {
            paint.setTextSize(paint.getTextSize() * maxWidth / textWidth);
        }
        float x = size / 2f;
        float y = size / 2f - (paint.ascent() + paint.descent()) / 2f;
        canvas.drawText(text, x, y, paint);
        return bitmap;
    }

    private int currentPercent() {
        int value = Settings.System.getInt(
                getContentResolver(),
                Settings.System.SCREEN_BRIGHTNESS,
                BrightnessUtils.percentToSystem(50)
        );
        return BrightnessUtils.systemToPercent(value);
    }
}
