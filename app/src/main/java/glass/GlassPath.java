package glass;

import android.graphics.Path;
import android.graphics.RectF;

public final class GlassPath {

    public static float curvature(int percent) {
        return 0.76f + GlassMetrics.clamp(percent, 0, 100) * 0.0014f;
    }

    private GlassPath() {}

    public static Path create(RectF bounds, float radiusPx, float curvature) {
        Path path = new Path();
        trace(path, bounds.left, bounds.top, bounds.right, bounds.bottom, radiusPx, curvature);
        return path;
    }

    private static void trace(
            Path path,
            float left,
            float top,
            float right,
            float bottom,
            float radius,
            float curvature) {
        float r = Math.max(0f, Math.min(radius, Math.min(right - left, bottom - top) * 0.5f));
        if (r <= 0f) {
            path.addRect(left, top, right, bottom, Path.Direction.CW);
            return;
        }
        float k1 = 4f * curvature - 3f;
        float k2 = 2f * curvature - 1f;
        path.reset();
        float innerLeft = left + r;
        float innerRight = right - r;
        float innerBottom = bottom - r;
        float innerTop = top + r;
        path.moveTo(innerLeft, top);
        path.lineTo(innerRight, top);
        corner(path, innerRight, top, r, 1f, 0f, 0f, 1f, k1, k2, curvature);
        path.lineTo(right, innerBottom);
        corner(path, right, innerBottom, r, 0f, 1f, -1f, 0f, k1, k2, curvature);
        path.lineTo(innerLeft, bottom);
        corner(path, innerLeft, bottom, r, -1f, 0f, 0f, -1f, k1, k2, curvature);
        path.lineTo(left, innerTop);
        corner(path, left, innerTop, r, 0f, -1f, 1f, 0f, k1, k2, curvature);
        path.close();
    }

    private static void corner(
            Path path,
            float x,
            float y,
            float r,
            float ax,
            float ay,
            float bx,
            float by,
            float k1,
            float k2,
            float k) {
        float inv = 1f - k;
        path.cubicTo(
                x + r * k1 * ax,
                y + r * k1 * ay,
                x + r * k2 * ax,
                y + r * k2 * ay,
                x + r * (k * ax + inv * bx),
                y + r * (k * ay + inv * by));
        path.cubicTo(
                x + r * (ax + (1f - k2) * bx),
                y + r * (ay + (1f - k2) * by),
                x + r * (ax + (1f - k1) * bx),
                y + r * (ay + (1f - k1) * by),
                x + r * (ax + bx),
                y + r * (ay + by));
    }
}
