package glass;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.view.View;
import android.view.ViewParent;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;

import com.jiguro.bettervia.Hook;

final class GlassAnimator {

    private static final String TAG = "[BetterVia][Glass]";

    private static final java.util.WeakHashMap<View, ValueAnimator> sRunning =
            new java.util.WeakHashMap<View, ValueAnimator>();

    static final class Spec {
        final int inMs;
        final int outMs;
        final int scalePercent;
        final int offsetDp;

        Spec(int inMs, int outMs, int scalePercent, int offsetDp) {
            this.inMs = inMs;
            this.outMs = outMs;
            this.scalePercent = scalePercent;
            this.offsetDp = offsetDp;
        }
    }

    private GlassAnimator() {}

    static Spec menuSpec(Context ctx) {
        return new Spec(
                GlassPrefs.menuAnimIn(ctx),
                GlassPrefs.menuAnimOut(ctx),
                GlassPrefs.menuAnimScale(ctx),
                GlassPrefs.menuAnimOffset(ctx));
    }

    static Spec panelSpec(Context ctx) {
        return new Spec(
                GlassPrefs.panelAnimIn(ctx),
                GlassPrefs.panelAnimOut(ctx),
                GlassPrefs.panelAnimScale(ctx),
                GlassPrefs.panelAnimOffset(ctx));
    }

    static void enter(View card, boolean anchorTop, boolean alignEnd, Spec spec) {
        if (card == null || spec == null) {
            return;
        }
        applyPivot(card, anchorTop, alignEnd);
        if (spec.inMs <= 0) {
            reset(card);
            invalidateHost(card);
            return;
        }
        float scale = scale(spec);
        float offset = offsetPx(card, anchorTop, spec);
        card.setAlpha(0f);
        card.setScaleX(scale);
        card.setScaleY(scale);
        card.setTranslationY(offset);
        invalidateHost(card);
        ValueAnimator anim =
                transform(
                        card,
                        scale,
                        1f,
                        offset,
                        0f,
                        0f,
                        1f,
                        spec.inMs,
                        new DecelerateInterpolator());
        start(card, anim);
        Hook.bvLog(
                TAG
                        + " 卡片入场: w="
                        + card.getWidth()
                        + " h="
                        + card.getHeight()
                        + " top="
                        + anchorTop
                        + " end="
                        + alignEnd
                        + " scale="
                        + scale
                        + " pivotY="
                        + card.getPivotY()
                        + " "
                        + spec.inMs
                        + "ms");
    }

    static void exit(
            View card, boolean anchorTop, boolean alignEnd, Spec spec, final Runnable end) {
        if (card == null
                || spec == null
                || spec.outMs <= 0
                || !card.isAttachedToWindow()
                || card.getWidth() <= 0
                || card.getHeight() <= 0) {
            if (end != null) {
                end.run();
            }
            return;
        }
        applyPivot(card, anchorTop, alignEnd);
        ValueAnimator anim =
                transform(
                        card,
                        1f,
                        scale(spec),
                        0f,
                        offsetPx(card, anchorTop, spec),
                        1f,
                        0f,
                        spec.outMs,
                        new AccelerateInterpolator());
        if (end != null) {
            anim.addListener(
                    new AnimatorListenerAdapter() {
                        private boolean cancelled;

                        @Override
                        public void onAnimationCancel(Animator animation) {
                            cancelled = true;
                        }

                        @Override
                        public void onAnimationEnd(Animator animation) {
                            if (!cancelled) {
                                end.run();
                            }
                        }
                    });
        }
        start(card, anim);
    }

    static Animator panelAnimator(View card, boolean anchorTop, Spec spec, boolean enter) {
        if (card == null || spec == null || card.getWidth() <= 0 || card.getHeight() <= 0) {
            return null;
        }
        int duration = enter ? spec.inMs : spec.outMs;
        if (duration <= 0) {
            if (enter) {
                reset(card);
                invalidateHost(card);
            } else if (!card.isAttachedToWindow()) {
                return null;
            }
            return null;
        }
        float scale = scale(spec);
        float offset = offsetPx(card, anchorTop, spec);
        applyPivot(card, anchorTop, false);
        if (enter) {
            card.setAlpha(0f);
            card.setScaleX(scale);
            card.setScaleY(scale);
            card.setTranslationY(offset);
        } else {
            card.setAlpha(1f);
            card.setScaleX(1f);
            card.setScaleY(1f);
            card.setTranslationY(0f);
        }
        invalidateHost(card);
        ValueAnimator anim =
                enter
                        ? transform(
                                card,
                                scale,
                                1f,
                                offset,
                                0f,
                                0f,
                                1f,
                                duration,
                                new DecelerateInterpolator())
                        : transform(
                                card,
                                1f,
                                scale,
                                0f,
                                offset,
                                1f,
                                0f,
                                duration,
                                new AccelerateInterpolator());
        ValueAnimator prev = sRunning.put(card, anim);
        if (prev != null) {
            prev.cancel();
        }
        return anim;
    }

    private static ValueAnimator transform(
            final View card,
            final float fromScale,
            final float toScale,
            final float fromOffset,
            final float toOffset,
            final float fromAlpha,
            final float toAlpha,
            int duration,
            android.view.animation.Interpolator interpolator) {
        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(duration);
        anim.setInterpolator(interpolator);
        anim.addUpdateListener(
                new ValueAnimator.AnimatorUpdateListener() {
                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        float f = ((Float) animation.getAnimatedValue()).floatValue();
                        card.setAlpha(fromAlpha + (toAlpha - fromAlpha) * f);
                        float scale = fromScale + (toScale - fromScale) * f;
                        card.setScaleX(scale);
                        card.setScaleY(scale);
                        card.setTranslationY(fromOffset + (toOffset - fromOffset) * f);
                        invalidateHost(card);
                    }
                });
        return anim;
    }

    private static void start(View card, ValueAnimator anim) {
        ValueAnimator prev = sRunning.put(card, anim);
        if (prev != null) {
            prev.cancel();
        }
        anim.start();
    }

    private static void invalidateHost(View card) {
        ViewParent parent = card.getParent();
        if (parent instanceof View) {
            ((View) parent).invalidate();
        }
    }

    private static float scale(Spec spec) {
        return GlassMetrics.clamp(spec.scalePercent, 50, 100) / 100f;
    }

    private static float offsetPx(View card, boolean anchorTop, Spec spec) {
        if (spec.offsetDp <= 0) {
            return 0f;
        }
        float px = GlassMetrics.dp(card.getContext(), spec.offsetDp);
        return anchorTop ? -px : px;
    }

    private static void applyPivot(View card, boolean anchorTop, boolean alignEnd) {
        card.setPivotX(alignEnd ? card.getWidth() : card.getWidth() / 2f);
        card.setPivotY(anchorTop ? 0f : card.getHeight());
    }

    private static void reset(View card) {
        card.setAlpha(1f);
        card.setScaleX(1f);
        card.setScaleY(1f);
        card.setTranslationY(0f);
    }
}
