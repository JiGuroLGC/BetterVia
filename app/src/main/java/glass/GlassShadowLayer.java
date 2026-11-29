package glass;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.PixelFormat;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.view.ViewParent;

final class GlassShadowLayer extends Drawable {

    private final int[] cardXY = new int[2];
    private final int[] windowXY = new int[2];

    private final GlassBar target;
    private final View window;

    private int lastLeft = Integer.MIN_VALUE;
    private int lastTop = Integer.MIN_VALUE;
    private int lastWidth = -1;
    private int lastHeight = -1;
    private float lastScaleX = Float.NaN;
    private float lastScaleY = Float.NaN;
    private float lastAlpha = -1f;
    private float lastTranslationX = Float.NaN;
    private float lastTranslationY = Float.NaN;
    private float lastPivotX = Float.NaN;
    private float lastPivotY = Float.NaN;
    private boolean synced;

    GlassShadowLayer(GlassBar target, View window) {
        this.target = target;
        this.window = window;
    }

    void sync() {
        if (!target.isShadowHosted()) {
            return;
        }
        locationInWindow(target, window, cardXY);
        locationInWindow(window, null, windowXY);
        int left = cardXY[0] - windowXY[0];
        int top = cardXY[1] - windowXY[1];
        int width = target.getWidth();
        int height = target.getHeight();
        float scaleX = target.getScaleX();
        float scaleY = target.getScaleY();
        float alpha = target.getAlpha();
        float translationX = target.getTranslationX();
        float translationY = target.getTranslationY();
        float pivotX = target.getPivotX();
        float pivotY = target.getPivotY();
        if (left == lastLeft
                && top == lastTop
                && width == lastWidth
                && height == lastHeight
                && scaleX == lastScaleX
                && scaleY == lastScaleY
                && alpha == lastAlpha
                && translationX == lastTranslationX
                && translationY == lastTranslationY
                && pivotX == lastPivotX
                && pivotY == lastPivotY) {
            return;
        }
        lastLeft = left;
        lastTop = top;
        lastWidth = width;
        lastHeight = height;
        lastScaleX = scaleX;
        lastScaleY = scaleY;
        lastAlpha = alpha;
        lastTranslationX = translationX;
        lastTranslationY = translationY;
        lastPivotX = pivotX;
        lastPivotY = pivotY;
        synced = true;
        invalidateSelf();
    }

    @Override
    public void draw(Canvas canvas) {
        if (!synced || !target.isShadowHosted() || target.getVisibility() != View.VISIBLE) {
            return;
        }
        float alpha = target.getAlpha();
        if (alpha <= 0f) {
            return;
        }
        int save = canvas.save();
        canvas.translate(
                lastLeft + target.getTranslationX() + target.getPivotX(),
                lastTop + target.getTranslationY() + target.getPivotY());
        canvas.scale(target.getScaleX(), target.getScaleY());
        canvas.translate(-target.getPivotX(), -target.getPivotY());
        target.drawShadow(canvas, alpha);
        canvas.restoreToCount(save);
    }

    private static void locationInWindow(View view, View stop, int[] out) {
        int x = 0;
        int y = 0;
        View cur = view;
        while (cur != null && cur != stop) {
            x += cur.getLeft();
            y += cur.getTop();
            ViewParent parent = cur.getParent();
            cur = parent instanceof View ? (View) parent : null;
        }
        out[0] = x;
        out[1] = y;
    }

    @Override
    public void setAlpha(int alpha) {}

    @Override
    public void setColorFilter(ColorFilter colorFilter) {}

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
