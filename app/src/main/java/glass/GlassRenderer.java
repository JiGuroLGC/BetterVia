package glass;

import android.graphics.Canvas;

public interface GlassRenderer {

    void setSource(Object node, int offsetX, int offsetY, float blurPx, int tint);

    void draw(Canvas canvas, int width, int height);

    void release();
}
