package com.riadwo87.luminosite;

import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.telephony.TelephonyManager;
import android.widget.Toast;

public final class NetworkTileService extends TileService {
    private static final String PREFS_NAME = "network_tile";
    private static final String KEY_LABEL = "label";
    private static final String GET_BITMASK_COMMAND = "service call phone 88 i32 0";
    private static final String SET_ALLOWED_COMMAND = "service call phone 107 i32 0 i32 0 i64 ";
    private boolean changeInProgress;

    @Override
    public void onClick() {
        super.onClick();
        if (changeInProgress) {
            return;
        }
        String current = getNetworkLabel();
        String target = current.equals(getString(R.string.network_5g))
                ? getString(R.string.network_4g)
                : getString(R.string.network_5g);
        boolean enable5g = target.equals(getString(R.string.network_5g));
        changeInProgress = true;
        new Thread(() -> {
            boolean success = false;
            Long currentMask = getAllowedMask();
            if (currentMask != null) {
                long newMask = enable5g
                        ? currentMask | TelephonyManager.NETWORK_TYPE_BITMASK_NR
                        : currentMask & ~TelephonyManager.NETWORK_TYPE_BITMASK_NR;
                newMask |= TelephonyManager.NETWORK_TYPE_BITMASK_LTE;
                success = RootUtils.execute(SET_ALLOWED_COMMAND + newMask);
                if (success) {
                    try {
                        Thread.sleep(2000);
                    } catch (InterruptedException exception) {
                        Thread.currentThread().interrupt();
                    }
                    Long updatedMask = getAllowedMask();
                    success = updatedMask != null
                            && hasNr(updatedMask, enable5g)
                            && isNetworkApplied(enable5g);
                }
            }
            boolean finalSuccess = success;
            new Handler(Looper.getMainLooper()).post(() -> {
                changeInProgress = false;
                if (finalSuccess) {
                    getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                            .edit()
                            .putString(KEY_LABEL, target)
                            .apply();
                    updateTile(target);
                    Toast.makeText(
                            this,
                            getString(R.string.network_changed_to, target),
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
        updateTile(getNetworkLabel());
    }

    private void updateTile(String label) {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        boolean is5g = label.equals(getString(R.string.network_5g));
        tile.setIcon(Icon.createWithBitmap(TileIconUtils.createTextIcon(label, is5g)));
        tile.setState(is5g ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        tile.setLabel(label);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            tile.setSubtitle(getString(R.string.network_tile_label));
        }
        tile.updateTile();
    }

    private String getNetworkLabel() {
        try {
            TelephonyManager manager = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);
            int type = manager.getDataNetworkType();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                    && type == TelephonyManager.NETWORK_TYPE_NR) {
                return getString(R.string.network_5g);
            }
            return getString(R.string.network_4g);
        } catch (SecurityException exception) {
            return getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                    .getString(KEY_LABEL, getString(R.string.network_4g));
        }
    }

    private Long getAllowedMask() {
        return RootUtils.parseServiceCallInt(RootUtils.getOutput(GET_BITMASK_COMMAND));
    }

    private boolean hasNr(long mask, boolean enable5g) {
        boolean hasNr = (mask & TelephonyManager.NETWORK_TYPE_BITMASK_NR) != 0;
        return enable5g ? hasNr : !hasNr;
    }

    private boolean isNetworkApplied(boolean enable5g) {
        try {
            TelephonyManager manager = (TelephonyManager) getSystemService(TELEPHONY_SERVICE);
            int type = manager.getDataNetworkType();
            if (enable5g) {
                return Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q
                        && type == TelephonyManager.NETWORK_TYPE_NR;
            }
            return type == TelephonyManager.NETWORK_TYPE_LTE;
        } catch (SecurityException exception) {
            Long mask = getAllowedMask();
            return mask != null && hasNr(mask, enable5g);
        }
    }
}
