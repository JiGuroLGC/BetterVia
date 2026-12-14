package glass;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Build;
import android.os.SystemClock;
import android.widget.FrameLayout;

public final class GlassBar extends FrameLayout {

    private static final float SHADOW_DY = 0.192f;

    private final GlassSurfaceDrawable surface;
    private final GlassProgressRim rim;
    private final Paint blurPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path blurPath = new Path();
    private int blurRadius = -1;
    private int blurDensity = -1;
    private int outlineSize = -1;
    private int outlineDensity = -1;
    private float blurElevationBase;
    private boolean shadowHosted;
    private int shadowPaintAlpha = -1;

    public GlassBar(Context context, float radiusPx, float curvature) {
        super(context);
        setClipChildren(false);
        setClipToPadding(false);
        surface = new GlassSurfaceDrawable(Color.WHITE, radiusPx, curvature);
        rim = new GlassProgressRim(context, radiusPx, curvature);
        setBackground(surface);
    }

    public void setSurfaceColor(int color) {
        surface.setSurfaceColor(color);
        if (Color.alpha(color) == 0) {
            setElevation(0f);
        } else if (outlineSize >= 0) {
            setElevation(outlineSize);
        }
    }

    private boolean surfaceTransparent() {
        return Color.alpha(surface.getSurfaceColor()) == 0;
    }

    public void setShape(float radiusPx, float curvature) {
        surface.setRadius(radiusPx);
        surface.setCurvature(curvature);
        rim.setShape(radiusPx, curvature);
    }

    public void setLoadProgress(float ratio) {
        if (rim.setProgress(ratio, SystemClock.uptimeMillis())) {
            invalidate();
        }
    }

    public void hideLoadProgress() {
        if (rim.hide()) {
            invalidate();
        }
    }

    public void setOutlineShadow(int sizePx, int density) {
        if (sizePx == outlineSize && density == outlineDensity) {
            return;
        }
        outlineSize = sizePx;
        outlineDensity = density;
        if (surfaceTransparent()) {
            setElevation(0f);
            return;
        }
        setElevation(sizePx);
        if (Build.VERSION.SDK_INT < 28) {
            return;
        }
        int color = Math.round(255f * density / 100f) << 24;
        setOutlineAmbientShadowColor(color);
        setOutlineSpotShadowColor(color);
    }

    public void setBlurShadow(int sizePx, int density) {
        if (sizePx == blurRadius && density == blurDensity) {
            return;
        }
        blurRadius = sizePx;
        blurDensity = density;
        shadowPaintAlpha = -1;
        blurElevationBase = sizePx / 1.5f;
        if (Build.VERSION.SDK_INT < 28) {
            setElevation(blurElevationBase);
            return;
        }
        setElevation(0f);
        invalidate();
    }

    public void setShadowHosted(boolean hosted) {
        if (shadowHosted == hosted) {
            return;
        }
        shadowHosted = hosted;
        invalidate();
    }

    public boolean isShadowHosted() {
        return shadowHosted;
    }

    public void drawShadow(Canvas canvas, float alpha) {
        if (Build.VERSION.SDK_INT < 28 || blurRadius <= 0 || blurDensity <= 0 || alpha <= 0f) {
            return;
        }
        if (android.graphics.Color.alpha(surface.getSurfaceColor()) == 0) {
            return;
        }
        if (getWidth() <= 0 || getHeight() <= 0) {
            postInvalidateOnAnimation();
            return;
        }
        surface.setBounds(0, 0, getWidth(), getHeight());
        blurPath.set(surface.getPath());
        int paintAlpha = Math.round(255f * blurDensity / 100f * alpha);
        if (paintAlpha != shadowPaintAlpha) {
            shadowPaintAlpha = paintAlpha;
            int color = paintAlpha << 24;
            blurPaint.setColor(color);
            blurPaint.setShadowLayer(blurRadius, 0f, blurRadius * SHADOW_DY, color);
        }
        int save = canvas.save();
        canvas.clipOutPath(blurPath);
        canvas.drawPath(blurPath, blurPaint);
        canvas.restoreToCount(save);
    }

    @Override
    public void draw(Canvas canvas) {
        if (!shadowHosted) {
            drawShadow(canvas, 1f);
        }
        super.draw(canvas);
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        int save = canvas.save();
        surface.setBounds(0, 0, getWidth(), getHeight());
        canvas.clipPath(surface.getPath());
        super.dispatchDraw(canvas);
        canvas.restoreToCount(save);
        if (rim.draw(canvas, getWidth(), getHeight(), SystemClock.uptimeMillis())) {
            postInvalidateOnAnimation();
        }
    }
}
