package glass;

import android.content.Context;

public final class GlassMetrics {

    private GlassMetrics() {}

    public static int dp(Context ctx, float dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    public static float sp(Context ctx, float sp) {
        return sp * ctx.getResources().getDisplayMetrics().scaledDensity;
    }

    public static int clamp(int value, int min, int max) {
        return value < min ? min : (value > max ? max : value);
    }

    public static float clamp(float value, float min, float max) {
        return value < min ? min : (value > max ? max : value);
    }
}
