package com.tvlauncher;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

/**
 * The "blackboard" mode: plain black, clock, grey app tiles. What it leaves out is never created, and nothing animates,
 * so a key press costs one frame. {@link #on} is set by MainActivity before it builds the screen.
 */
final class Minimal {
    static volatile boolean on;

    /**
     * A tile picture turned grey once, here, instead of filtered on every frame, and then moved to graphics memory.
     * Only usable on a hardware canvas, which is why this mode never draws the screen in software.
     */
    static Bitmap tile(Bitmap colour) {
        Bitmap grey = Bitmap.createBitmap(colour.getWidth(), colour.getHeight(), Bitmap.Config.RGB_565);
        ColorMatrix m = new ColorMatrix();
        m.setSaturation(0f);
        Paint p = new Paint();
        p.setColorFilter(new ColorMatrixColorFilter(m));
        new Canvas(grey).drawBitmap(colour, 0, 0, p);
        colour.recycle();
        Bitmap gpu = grey.copy(Bitmap.Config.HARDWARE, false);
        if (gpu == null) return grey;
        grey.recycle();
        return gpu;
    }

    private Minimal() {}
}
