package ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import utils.DimenUtils;

public final class ModuleEntryIconDrawable extends Drawable {

    private static final float DESIGN_SIZE = 24f;
    private static final float STROKE_WIDTH = 1.8f;
    private static final float STAR_CX = 10.7f;
    private static final float STAR_CY = 12.3f;
    private static final float STAR_HALF_W = 7.7f;
    private static final float STAR_HALF_H = 8.7f;
    private static final float DOT_CX = 19.0f;
    private static final float DOT_CY = 5.2f;
    private static final float DOT_RADIUS = 1.5f;

    private final Paint strokePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path starPath = new Path();
    private final int sizePx;

    public ModuleEntryIconDrawable(Context ctx, int color) {
        this(ctx, color, 24);
    }

    public ModuleEntryIconDrawable(Context ctx, int color, int sizeDp) {
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(STROKE_WIDTH);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
        strokePaint.setColor(color);
        fillPaint.setStyle(Paint.Style.FILL);
        fillPaint.setColor(color);

        final float left = STAR_CX - STAR_HALF_W;
        final float right = STAR_CX + STAR_HALF_W;
        final float top = STAR_CY - STAR_HALF_H;
        final float bottom = STAR_CY + STAR_HALF_H;
        final float innerRightX = STAR_CX + 1.6f;
        final float innerLeftX = STAR_CX - 1.6f;
        final float innerTopY = STAR_CY - 1.7f;
        final float innerBottomY = STAR_CY + 1.7f;
        starPath.moveTo(STAR_CX, top);
        starPath.quadTo(innerRightX, innerTopY, right, STAR_CY);
        starPath.quadTo(innerRightX, innerBottomY, STAR_CX, bottom);
        starPath.quadTo(innerLeftX, innerBottomY, left, STAR_CY);
        starPath.quadTo(innerLeftX, innerTopY, STAR_CX, top);
        starPath.close();

        sizePx = DimenUtils.dp(ctx, sizeDp);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect bounds = getBounds();
        if (bounds.width() <= 0 || bounds.height() <= 0) {
            return;
        }
        int save = canvas.save();
        canvas.translate(bounds.left, bounds.top);
        float scale = Math.min(bounds.width(), bounds.height()) / DESIGN_SIZE;
        canvas.scale(scale, scale);
        canvas.drawPath(starPath, strokePaint);
        canvas.drawCircle(DOT_CX, DOT_CY, DOT_RADIUS, fillPaint);
        canvas.restoreToCount(save);
    }

    @Override
    public void setAlpha(int alpha) {
        strokePaint.setAlpha(alpha);
        fillPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        strokePaint.setColorFilter(colorFilter);
        fillPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }

    @Override
    public int getIntrinsicWidth() {
        return sizePx;
    }

    @Override
    public int getIntrinsicHeight() {
        return sizePx;
    }
}
