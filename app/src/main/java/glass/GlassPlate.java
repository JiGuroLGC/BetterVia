package glass;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.drawable.Drawable;
import android.view.View;

public final class GlassPlate extends View {

    private GlassRenderer renderer;

    public GlassPlate(Context context) {
        super(context);
        setWillNotDraw(true);
        setClickable(false);
        setFocusable(false);
        setClipToOutline(false);
    }

    public void setRenderer(GlassRenderer renderer) {
        this.renderer = renderer;
        invalidate();
    }

    public GlassRenderer getRenderer() {
        return renderer;
    }

    @Override
    public void draw(Canvas canvas) {
        if (renderer != null && getWidth() > 0 && getHeight() > 0) {
            Drawable background = getBackground();
            Path clip =
                    background instanceof GlassSurfaceDrawable
                            ? ((GlassSurfaceDrawable) background).getPath()
                            : null;
            int save = canvas.save();
            if (clip != null && !clip.isEmpty()) {
                canvas.clipPath(clip);
            }
            try {
                renderer.draw(canvas, getWidth(), getHeight());
            } catch (Throwable t) {
                renderer = null;
            }
            canvas.restoreToCount(save);
        }
        super.draw(canvas);
    }
}
