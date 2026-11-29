package glass;

import android.graphics.Canvas;
import android.graphics.RecordingCanvas;
import android.graphics.RenderEffect;
import android.graphics.RenderNode;
import android.graphics.Shader;

import com.jiguro.bettervia.Hook;

final class GlassSampler implements GlassRenderer {

    private static final float SAMPLE = 1f / 3f;

    private RenderNode source;
    private RenderNode blur;
    private int pad;
    private int sampleOffsetX;
    private int sampleOffsetY;
    private float blurPx;
    private int tint;
    private int width;
    private int height;
    private boolean dirty = true;
    private boolean failed;
    private boolean logged;

    @Override
    public void setSource(Object node, int offsetX, int offsetY, float blurPx, int tint) {
        RenderNode next = node instanceof RenderNode ? (RenderNode) node : null;
        if (next != source
                || offsetX != sampleOffsetX
                || offsetY != sampleOffsetY
                || blurPx != this.blurPx
                || tint != this.tint) {
            source = next;
            sampleOffsetX = offsetX;
            sampleOffsetY = offsetY;
            this.blurPx = blurPx;
            this.tint = tint;
            dirty = true;
        }
    }

    @Override
    public void draw(Canvas canvas, int width, int height) {
        if (source == null || failed || !canvas.isHardwareAccelerated()) {
            return;
        }
        if (width <= 0 || height <= 0) {
            return;
        }
        if (width != this.width || height != this.height) {
            this.width = width;
            this.height = height;
            dirty = true;
        }
        try {
            if (dirty) {
                rebuild();
            }
            if (blur == null) {
                return;
            }
            canvas.save();
            canvas.scale(1f / SAMPLE, 1f / SAMPLE);
            canvas.translate(-pad, -pad);
            canvas.drawRenderNode(blur);
            canvas.restore();
            if (!logged) {
                logged = true;
                Hook.bvLog(
                        "[BetterVia][Glass] 采样已生效: "
                                + width
                                + "x"
                                + height
                                + " offset="
                                + sampleOffsetX
                                + ","
                                + sampleOffsetY
                                + " blur="
                                + blurPx);
            }
        } catch (Throwable t) {
            failed = true;
            release();
        }
    }

    private void rebuild() {
        int sampleWidth = Math.max(1, (int) Math.ceil(width * SAMPLE));
        int sampleHeight = Math.max(1, (int) Math.ceil(height * SAMPLE));
        pad = Math.max(1, (int) Math.ceil(blurPx * SAMPLE * 2f));
        int nodeWidth = sampleWidth + pad * 2;
        int nodeHeight = sampleHeight + pad * 2;
        if (blur == null) {
            blur = new RenderNode("BetterViaGlassBlur");
        }
        blur.setPosition(0, 0, nodeWidth, nodeHeight);
        RecordingCanvas canvas = blur.beginRecording(nodeWidth, nodeHeight);
        boolean ended = false;
        try {
            canvas.drawColor(0xFF000000 | (tint & 0xFFFFFF));
            canvas.translate(pad, pad);
            canvas.scale(SAMPLE, SAMPLE);
            canvas.translate(-sampleOffsetX, -sampleOffsetY);
            canvas.drawRenderNode(source);
            blur.endRecording();
            ended = true;
        } finally {
            if (!ended) {
                try {
                    blur.endRecording();
                } catch (Throwable ignored) {
                }
            }
        }
        if (blurPx > 0.5f) {
            blur.setRenderEffect(
                    RenderEffect.createBlurEffect(
                            blurPx * SAMPLE, blurPx * SAMPLE, Shader.TileMode.CLAMP));
        } else {
            blur.setRenderEffect(null);
        }
        dirty = false;
    }

    @Override
    public void release() {
        if (blur != null) {
            try {
                blur.discardDisplayList();
            } catch (Throwable ignored) {
            }
            blur = null;
        }
        source = null;
    }
}
