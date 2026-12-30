package com.riadwo87.luminosite;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;

public final class TileIconUtils {
    private TileIconUtils() {
    }

    public static Bitmap createTextIcon(String text, boolean active) {
        int size = 192;
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setColor(active ? Color.WHITE : Color.DKGRAY);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(80f);
        paint.setFakeBoldText(true);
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
}
