package com.printxpress.app.util;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * Rounded tile with a soft diagonal gradient, a light highlight in the top-left corner and
 * an optional icon centred inside. Used for category, product and order thumbnails so they
 * all share the same look. The icon always stays square, whatever shape the tile is.
 */
public class TileDrawable extends Drawable {

    private static final float ICON_SCALE = 0.70f;   // icon size compared with the shorter side of the tile

    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final RectF rect = new RectF();
    private final int lightColor;
    private final int darkColor;
    private final float radius;
    @Nullable private final Drawable icon;

    public TileDrawable(int baseColor, float cornerRadiusPx, @Nullable Drawable icon) {
        this.radius = cornerRadiusPx;
        this.icon = icon;
        this.lightColor = blend(baseColor, Color.WHITE, 0.22f);
        this.darkColor = blend(baseColor, Color.BLACK, 0.25f);
        glossPaint.setColor(Color.argb(40, 255, 255, 255));
    }

    private static int blend(int from, int to, float amount) {
        int r = (int) (Color.red(from) + (Color.red(to) - Color.red(from)) * amount);
        int g = (int) (Color.green(from) + (Color.green(to) - Color.green(from)) * amount);
        int b = (int) (Color.blue(from) + (Color.blue(to) - Color.blue(from)) * amount);
        return Color.rgb(r, g, b);
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        rect.set(bounds);
        clip.reset();
        clip.addRoundRect(rect, radius, radius, Path.Direction.CW);
        fillPaint.setShader(new LinearGradient(bounds.left, bounds.top, bounds.right, bounds.bottom,
                lightColor, darkColor, Shader.TileMode.CLAMP));

        if (icon != null) {
            int size = Math.round(Math.min(bounds.width(), bounds.height()) * ICON_SCALE);
            int left = bounds.centerX() - size / 2;
            int top = bounds.centerY() - size / 2;
            icon.setBounds(left, top, left + size, top + size);
        }
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        canvas.drawRoundRect(rect, radius, radius, fillPaint);

        // soft highlight, clipped so it never leaves the rounded corners
        canvas.save();
        canvas.clipPath(clip);
        canvas.drawCircle(rect.left + rect.width() * 0.22f, rect.top + rect.height() * 0.10f,
                Math.min(rect.width(), rect.height()) * 0.55f, glossPaint);
        canvas.restore();

        if (icon != null) icon.draw(canvas);
    }

    @Override
    public void getOutline(@NonNull Outline outline) {
        // lets a view's elevation cast a shadow that follows the rounded shape
        outline.setRoundRect(getBounds(), radius);
    }

    @Override public void setAlpha(int alpha) { fillPaint.setAlpha(alpha); if (icon != null) icon.setAlpha(alpha); }
    @Override public void setColorFilter(@Nullable ColorFilter colorFilter) { fillPaint.setColorFilter(colorFilter); }
    @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
}
