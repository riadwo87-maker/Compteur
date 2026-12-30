package com.riadwo87.luminosite;

import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.widget.Toast;

public final class FpsTileService extends TileService {
    private static final String PREFS_NAME = "fps_tile";
    private static final String KEY_ENABLED = "enabled";
    private boolean changeInProgress;

    @Override
    public void onClick() {
        super.onClick();
        if (changeInProgress) {
            return;
        }
        boolean enable = !isEnabled();
        changeInProgress = true;
        new Thread(() -> {
            boolean success = RootUtils.execute(
                    "service call SurfaceFlinger 1034 i32 " + (enable ? 1 : 0)
            );
            new Handler(Looper.getMainLooper()).post(() -> {
                changeInProgress = false;
                if (success) {
                    getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                            .edit()
                            .putBoolean(KEY_ENABLED, enable)
                            .apply();
                    updateTile();
                    Toast.makeText(
                            this,
                            enable
                                    ? R.string.show_refresh_rate_enabled
                                    : R.string.show_refresh_rate_disabled,
                            Toast.LENGTH_SHORT
                    ).show();
                } else {
                    updateTile();
                    Toast.makeText(this, R.string.brightness_error, Toast.LENGTH_LONG).show();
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

    private boolean isEnabled() {
        return getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .getBoolean(KEY_ENABLED, false);
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        boolean enabled = isEnabled();
        String label = getString(R.string.fps_tile_label);
        tile.setIcon(Icon.createWithBitmap(TileIconUtils.createTextIcon(label, enabled)));
        tile.setState(enabled ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(label);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(enabled
                    ? getString(R.string.tile_subtitle_enabled)
                    : getString(R.string.tile_subtitle_disabled));
        }
        tile.updateTile();
    }
}
