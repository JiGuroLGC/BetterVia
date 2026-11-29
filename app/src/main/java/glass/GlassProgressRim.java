package glass;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RectF;

final class GlassProgressRim {

    private static final float STROKE_DP = 3f;
    private static final int NATIVE_COLOR = 0xFF80A4E2;
    private static final float END_GAP_DP = 24f;
    private static final float TAIL_FADE_DP = 64f;
    private static final int TAIL_FADE_STEPS = 24;
    private static final long CHASE_MS = 480L;
    private static final long FADE_MS = 180L;

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final Path segment = new Path();
    private final PathMeasure measure = new PathMeasure();
    private final RectF rect = new RectF();

    private final float strokePx;
    private final float insetPx;
    private final float gapPx;
    private final float tailFadePx;

    private float radiusPx;
    private float curvature;
    private int builtWidth = -1;
    private int builtHeight = -1;
    private float builtRadius = -1f;
    private float builtCurvature = -1f;
    private float length;

    private float progress;
    private boolean visible;
    private long fadeEnd;
    private long chaseStart;
    private long chaseEnd;

    GlassProgressRim(Context ctx, float radiusPx, float curvature) {
        float density = ctx == null ? 1f : ctx.getResources().getDisplayMetrics().density;
        strokePx = STROKE_DP * density;
        insetPx = strokePx * 0.5f + density;
        gapPx = END_GAP_DP * density;
        tailFadePx = TAIL_FADE_DP * density;
        barPaint.setStyle(Paint.Style.STROKE);
        barPaint.setStrokeWidth(strokePx);
        barPaint.setStrokeCap(Paint.Cap.BUTT);
        barPaint.setColor(NATIVE_COLOR);
        this.radiusPx = radiusPx;
        this.curvature = curvature;
    }

    void setShape(float radiusPx, float curvature) {
        if (this.radiusPx == radiusPx && this.curvature == curvature) {
            return;
        }
        this.radiusPx = radiusPx;
        this.curvature = curvature;
        builtWidth = -1;
    }

    boolean setProgress(float ratio, long now) {
        float value = GlassMetrics.clamp(ratio, 0f, 1f);
        if (chaseEnd > 0L) {
            if (value > 0f && value < 0.999f) {
                chaseStart = 0L;
                chaseEnd = 0L;
                fadeEnd = 0L;
                visible = true;
                progress = value;
                return true;
            }
            return false;
        }
        if (value >= 0.999f) {
            visible = true;
            progress = 1f;
            fadeEnd = 0L;
            chaseStart = now;
            chaseEnd = now + CHASE_MS;
            return true;
        }
        if (value <= 0f) {
            if (!visible) {
                return false;
            }
            if (fadeEnd == 0L) {
                fadeEnd = now + FADE_MS;
            }
            return true;
        }
        boolean changed = !visible || value != progress || fadeEnd != 0L;
        visible = true;
        progress = value;
        fadeEnd = 0L;
        return changed;
    }

    boolean hide() {
        if (!visible && progress <= 0f && chaseEnd == 0L) {
            return false;
        }
        visible = false;
        progress = 0f;
        fadeEnd = 0L;
        chaseStart = 0L;
        chaseEnd = 0L;
        return true;
    }

    boolean draw(Canvas canvas, int width, int height, long now) {
        if (!visible || width <= 0 || height <= 0) {
            return false;
        }
        boolean chasing = chaseEnd > 0L;
        if (chasing && now >= chaseEnd) {
            hide();
            return false;
        }
        if (!chasing && fadeEnd > 0L && now >= fadeEnd) {
            hide();
            return false;
        }
        ensurePath(width, height);
        if (length <= 0f) {
            return chasing;
        }
        float travel = length - gapPx;
        if (travel <= 1f) {
            return chasing;
        }
        float head;
        float tail = 0f;
        float tailFade = 0f;
        if (chasing) {
            float t = GlassMetrics.clamp((now - chaseStart) / (float) CHASE_MS, 0f, 1f);
            float eased = t * t * t * (t * (t * 6f - 15f) + 10f);
            head = travel + gapPx * eased;
            tail = length * eased;
            tailFade = Math.min(tailFadePx, tail);
        } else {
            head = travel * progress;
        }
        if (head - tail <= 0.5f) {
            return chasing;
        }
        float alpha = 1f;
        if (!chasing && fadeEnd > 0L) {
            alpha = GlassMetrics.clamp((fadeEnd - now) / (float) FADE_MS, 0f, 1f);
        }
        int baseAlpha = Math.round(255f * alpha);
        float fadeStop = Math.min(head, tail + tailFade);
        if (tailFade > 0.5f && fadeStop - tail > 0.5f) {
            for (int i = 0; i < TAIL_FADE_STEPS; i++) {
                float start = tail + (fadeStop - tail) * i / TAIL_FADE_STEPS;
                float stop = tail + (fadeStop - tail) * (i + 1) / TAIL_FADE_STEPS;
                float center = (start + stop) * 0.5f;
                float ramp = GlassMetrics.clamp((center - tail) / tailFade, 0f, 1f);
                drawSegment(canvas, start, stop, Math.round(baseAlpha * ramp));
            }
        }
        if (head - fadeStop > 0.5f) {
            drawSegment(canvas, fadeStop, head, baseAlpha);
        }
        return chasing || fadeEnd > 0L;
    }

    private void drawSegment(Canvas canvas, float start, float stop, int alpha) {
        if (stop - start <= 0.1f || alpha <= 0) {
            return;
        }
        segment.reset();
        if (measure.getSegment(start, stop, segment, true)) {
            barPaint.setAlpha(alpha);
            canvas.drawPath(segment, barPaint);
        }
    }

    private void ensurePath(int width, int height) {
        if (width == builtWidth
                && height == builtHeight
                && radiusPx == builtRadius
                && curvature == builtCurvature) {
            return;
        }
        builtWidth = width;
        builtHeight = height;
        builtRadius = radiusPx;
        builtCurvature = curvature;
        length = 0f;
        rect.set(insetPx, insetPx, width - insetPx, height - insetPx);
        if (rect.width() <= 1f || rect.height() <= 1f) {
            return;
        }
        path.set(GlassPath.create(rect, Math.max(0f, radiusPx - insetPx), curvature));
        measure.setPath(path, false);
        length = measure.getLength();
    }
}
