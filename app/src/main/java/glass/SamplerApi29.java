package glass;

import android.graphics.RecordingCanvas;
import android.graphics.RenderNode;

final class SamplerApi29 {

    private SamplerApi29() {}

    static Object create() {
        return new RenderNode("BetterViaGlassSource");
    }

    static boolean record(GlassContent content, Object node) {
        RenderNode renderNode = (RenderNode) node;
        int width = content.getWidth();
        int height = content.getHeight();
        renderNode.setPosition(0, 0, width, height);
        RecordingCanvas recording = renderNode.beginRecording(width, height);
        boolean ended = false;
        try {
            content.drawContent(recording);
            renderNode.endRecording();
            ended = true;
        } finally {
            if (!ended) {
                try {
                    renderNode.endRecording();
                } catch (Throwable ignored) {
                }
            }
        }
        return renderNode.hasDisplayList();
    }

    static void release(Object node) {
        ((RenderNode) node).discardDisplayList();
    }
}
