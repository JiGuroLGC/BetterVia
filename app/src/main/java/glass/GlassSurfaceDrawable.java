package glass;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;

public final class GlassSurfaceDrawable extends Drawable {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint stroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF rect = new RectF();
    private float radiusPx;
    private float curvature = 0.76f;
    private int color;

    public GlassSurfaceDrawable(int color, float radiusPx, float curvature) {
        this.color = color;
        this.radiusPx = radiusPx;
        this.curvature = curvature;
        paint.setColor(color);
        stroke.setStyle(Paint.Style.STROKE);
        stroke.setStrokeWidth(1f);
        updateStroke();
    }

    public void setSurfaceColor(int color) {
        this.color = color;
        paint.setColor(color);
        updateStroke();
        invalidateSelf();
    }

    private void updateStroke() {
        stroke.setColor(GlassPalette.isLight(color) ? 0x1A000000 : 0x33FFFFFF);
    }

    public int getSurfaceColor() {
        return color;
    }

    public void setRadius(float radiusPx) {
        this.radiusPx = radiusPx;
        rebuild();
        invalidateSelf();
    }

    public void setCurvature(float curvature) {
        this.curvature = curvature;
        rebuild();
        invalidateSelf();
    }

    public Path getPath() {
        return path;
    }

    private void rebuild() {
        rect.set(getBounds());
        path.set(GlassPath.create(rect, radiusPx, curvature));
    }

    @Override
    protected void onBoundsChange(Rect bounds) {
        rebuild();
    }

    @Override
    public void draw(Canvas canvas) {
        if (android.graphics.Color.alpha(color) == 0) {
            return;
        }
        canvas.drawPath(path, paint);
        canvas.drawPath(path, stroke);
    }

    @Override
    public void getOutline(Outline outline) {
        outline.setConvexPath(path);
        outline.setAlpha(paint.getAlpha() / 255f);
    }

    @Override
    public void setAlpha(int alpha) {
        paint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        paint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
