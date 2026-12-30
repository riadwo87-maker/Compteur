package com.riadwo87.luminosite;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public final class BrightnessTileService extends TileService {
    @Override
    public void onClick() {
        super.onClick();
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            PendingIntent pendingIntent = PendingIntent.getActivity(
                    this,
                    0,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
            );
            startActivityAndCollapse(pendingIntent);
        } else {
            startActivity(intent);
        }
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

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        boolean canWrite = Settings.System.canWrite(this);
        int percent = currentPercent();
        tile.setIcon(Icon.createWithResource(this, R.drawable.ic_tile_luminosity));
        tile.setState(canWrite ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(getString(R.string.tile_percentage, percent));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(canWrite
                    ? getString(R.string.tile_subtitle)
                    : getString(R.string.tile_subtitle_permission));
        }
        tile.updateTile();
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
