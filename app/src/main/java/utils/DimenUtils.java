package utils;

import android.content.Context;
import android.util.TypedValue;
import android.view.View;

public final class DimenUtils {

    private DimenUtils() {}

    public static int dp(Context ctx, int dp) {
        return (int)
                TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics());
    }

    public static int dp(Context ctx, float dp) {
        return (int)
                TypedValue.applyDimension(
                        TypedValue.COMPLEX_UNIT_DIP, dp, ctx.getResources().getDisplayMetrics());
    }

    public static int dp(View v, int dp) {
        return dp(v.getContext(), dp);
    }
}
