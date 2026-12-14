package utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.webkit.WebView;
import android.widget.ScrollView;

import i18n.LocalizedStringProvider;

public final class ViewUtils {

    private ViewUtils() {}

    public static GradientDrawable getRoundBg(Context ctx, int color, int radiusDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(color);
        gd.setCornerRadius(DimenUtils.dp(ctx, radiusDp));
        return gd;
    }

    public static GradientDrawable getRoundBgWithStroke(
            Context ctx, int fillColor, int strokeColor, int radiusDp, int strokeDp) {
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(fillColor);
        gd.setCornerRadius(DimenUtils.dp(ctx, radiusDp));
        gd.setStroke(DimenUtils.dp(ctx, strokeDp), strokeColor);
        return gd;
    }

    public static void animateDialogEntrance(final ViewGroup root, final Activity act) {
        if (root == null || act == null) return;

        final int childCount = root.getChildCount();
        final int baseDelay = 60;
        int delay = 0;

        if (childCount > 0) {
            final View maybeTitle = root.getChildAt(0);
            maybeTitle.setAlpha(0f);
            maybeTitle.setTranslationY(DimenUtils.dp(act, 6));
            maybeTitle.setScaleX(0.98f);
            maybeTitle.setScaleY(0.98f);
            maybeTitle
                    .animate()
                    .alpha(1f)
                    .translationY(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setStartDelay(delay)
                    .setDuration(320)
                    .setInterpolator(new OvershootInterpolator(1.0f))
                    .start();
            delay += baseDelay;
        }

        for (int i = 1; i < childCount; i++) {
            final View v = root.getChildAt(i);
            if (v == null) continue;
            v.setAlpha(0f);
            v.setTranslationY(DimenUtils.dp(act, 10));
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(delay)
                    .setDuration(220)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
            delay += baseDelay;
        }
    }

    public static void applyClickAnim(final View v) {
        if (v == null) return;

        v.animate().cancel();

        v.setClickable(true);
        v.setOnTouchListener(
                new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent event) {
                        switch (event.getAction()) {
                            case MotionEvent.ACTION_DOWN:
                                view.animate()
                                        .scaleX(0.96f)
                                        .scaleY(0.96f)
                                        .setDuration(80)
                                        .setInterpolator(new DecelerateInterpolator())
                                        .start();
                                break;

                            case MotionEvent.ACTION_UP:
                            case MotionEvent.ACTION_CANCEL:
                                view.animate()
                                        .scaleX(1f)
                                        .scaleY(1f)
                                        .setDuration(120)
                                        .setInterpolator(new OvershootInterpolator(1.1f))
                                        .start();
                                break;
                        }
                        return false;
                    }
                });
    }

    public static void openUrl(Context ctx, String url) {
        try {
            ctx.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            ToastUtils.showToast(
                    ctx, LocalizedStringProvider.getInstance().get(ctx, "cannot_open_url"));
        }
    }

    public static void applyViaScrollStyle(ScrollView scroll) {
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setHorizontalScrollBarEnabled(false);
    }

    public static WebView findWebViewRecursive(View view) {
        if (view instanceof WebView) {
            return (WebView) view;
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                WebView webView = findWebViewRecursive(group.getChildAt(i));
                if (webView != null) {
                    return webView;
                }
            }
        }
        return null;
    }
}
