package glass;

import android.content.Context;
import android.graphics.Canvas;
import android.os.Build;
import android.widget.FrameLayout;

import com.jiguro.bettervia.Hook;

public final class GlassContent extends FrameLayout {

    private Object node;
    private boolean active;
    private boolean failed;
    private Runnable frameListener;

    public GlassContent(Context context) {
        super(context);
        setClipChildren(true);
    }

    public Object node() {
        return node;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public void setFrameListener(Runnable listener) {
        this.frameListener = listener;
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        if (!active
                || failed
                || Build.VERSION.SDK_INT < 29
                || !canvas.isHardwareAccelerated()
                || getWidth() <= 0
                || getHeight() <= 0) {
            super.dispatchDraw(canvas);
            return;
        }
        try {
            if (node == null) {
                node = SamplerApi29.create();
            }
            if (SamplerApi29.record(this, node)) {
                Runnable listener = frameListener;
                if (listener != null) {
                    listener.run();
                }
            } else {
                failed = true;
            }
        } catch (Throwable t) {
            failed = true;
            Hook.bvLog("[BetterVia][Glass] 采样录制失败，已退回普通绘制: " + t);
        }
        super.dispatchDraw(canvas);
    }

    void drawContent(Canvas canvas) {
        super.dispatchDraw(canvas);
    }

    public boolean isSampling() {
        return node != null && !failed;
    }

    @Override
    protected void onDetachedFromWindow() {
        if (node != null) {
            try {
                SamplerApi29.release(node);
            } catch (Throwable ignored) {
            }
            node = null;
        }
        super.onDetachedFromWindow();
    }
}
