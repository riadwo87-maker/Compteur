package com.riadwo87.luminosite;

import android.graphics.drawable.Icon;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.view.Display;
import android.widget.Toast;

public final class RefreshRateTileService extends TileService {
    private boolean changeInProgress;

    @Override
    public void onClick() {
        super.onClick();
        if (changeInProgress) {
            return;
        }
        int target = getCurrentRefreshRate() >= 100 ? 60 : 120;
        changeInProgress = true;
        new Thread(() -> {
            boolean success = RootUtils.execute(
                    "settings put system min_refresh_rate " + target + ".0 && "
                            + "settings put system peak_refresh_rate " + target + ".0"
            );
            new Handler(Looper.getMainLooper()).post(() -> {
                changeInProgress = false;
                if (success) {
                    updateTile(target);
                    Toast.makeText(
                            this,
                            getString(R.string.refresh_rate_changed_to, target),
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

    private void updateTile() {
        updateTile(getCurrentRefreshRate());
    }

    private void updateTile(int rate) {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        boolean active = rate >= 100;
        tile.setIcon(Icon.createWithBitmap(TileIconUtils.createTextIcon(String.valueOf(rate), active)));
        tile.setState(active ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(R.string.refresh_rate_value, rate));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(getString(R.string.refresh_rate_tile_label));
        }
        tile.updateTile();
    }

    private int getCurrentRefreshRate() {
        DisplayManager manager = (DisplayManager) getSystemService(DISPLAY_SERVICE);
        if (manager == null) {
            return 60;
        }
        Display display = manager.getDisplay(Display.DEFAULT_DISPLAY);
        if (display == null) {
            return 60;
        }
        return Math.round(display.getMode().getRefreshRate());
    }
}
