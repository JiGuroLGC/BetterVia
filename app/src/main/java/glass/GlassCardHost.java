package glass;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Canvas;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

final class GlassCardHost extends FrameLayout {

    private final Dialog dialog;
    private final GlassBar card;
    private final View anchor;
    private final int spacingPx;
    private final int marginPx;
    private final boolean alignEnd;
    private final boolean anchorTop;
    private final GlassAnimator.Spec enterSpec;
    private boolean entered;
    private boolean exiting;
    private ViewTreeObserver.OnPreDrawListener listener;
    private boolean downOutside;
    private View scrollChild;
    private boolean heightClamped;
    private int naturalHeight;
    private int lastClampedHeight = -1;
    private float targetX;
    private float targetY;
    private boolean hasTarget;

    GlassCardHost(
            Context context,
            GlassBar card,
            View anchor,
            int spacingPx,
            int marginPx,
            Dialog dialog,
            boolean alignEnd,
            boolean anchorTop,
            GlassAnimator.Spec enterSpec) {
        super(context);
        this.card = card;
        this.anchor = anchor;
        this.spacingPx = spacingPx;
        this.marginPx = marginPx;
        this.dialog = dialog;
        this.alignEnd = alignEnd;
        this.anchorTop = anchorTop;
        this.enterSpec = enterSpec;
        setClipChildren(false);
        card.setShadowHosted(true);
        card.setVisibility(INVISIBLE);
    }

    @Override
    protected void dispatchDraw(Canvas canvas) {
        if (card.getVisibility() == VISIBLE) {
            float alpha = card.getAlpha();
            if (alpha > 0f) {
                int save = canvas.save();
                canvas.translate(
                        card.getLeft() + card.getTranslationX() + card.getPivotX(),
                        card.getTop() + card.getTranslationY() + card.getPivotY());
                canvas.scale(card.getScaleX(), card.getScaleY());
                canvas.translate(-card.getPivotX(), -card.getPivotY());
                card.drawShadow(canvas, alpha);
                canvas.restoreToCount(save);
            }
        }
        super.dispatchDraw(canvas);
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        super.onLayout(changed, left, top, right, bottom);
        if (hasTarget) {
            place(card, targetX, targetY);
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        listener =
                new ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        position();
                        return true;
                    }
                };
        try {
            getViewTreeObserver().addOnPreDrawListener(listener);
        } catch (Throwable ignored) {
            listener = null;
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        if (listener != null) {
            try {
                getViewTreeObserver().removeOnPreDrawListener(listener);
            } catch (Throwable ignored) {
            }
            listener = null;
        }
        super.onDetachedFromWindow();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (dialog == null) {
            return super.dispatchTouchEvent(ev);
        }
        int action = ev.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            downOutside = !insideCard(ev.getX(), ev.getY());
            if (downOutside) {
                return true;
            }
        } else if (action == MotionEvent.ACTION_UP && downOutside) {
            downOutside = false;
            final Dialog target = dialog;
            animateOut(
                    new Runnable() {
                        @Override
                        public void run() {
                            target.cancel();
                        }
                    });
            return true;
        } else if (action == MotionEvent.ACTION_CANCEL) {
            downOutside = false;
        }
        return super.dispatchTouchEvent(ev);
    }

    private boolean insideCard(float x, float y) {
        float left = card.getX();
        float top = card.getY();
        return x >= left && x <= left + card.getWidth() && y >= top && y <= top + card.getHeight();
    }

    private void position() {
        if (card.getWidth() <= 0 || card.getHeight() <= 0) {
            return;
        }
        if (anchor == null || !anchor.isAttachedToWindow()) {
            targetX = Math.max(marginPx, (getWidth() - card.getWidth()) / 2f);
            targetY = marginPx;
            hasTarget = true;
            if (place(card, targetX, targetY)) {
                invalidate();
            }
            card.setVisibility(VISIBLE);
            ensureEntered();
            return;
        }
        if (scrollChild != null) {
            keepScrollable();
        }
        int[] anchorXY = new int[2];
        int[] hostXY = new int[2];
        anchor.getLocationOnScreen(anchorXY);
        getLocationOnScreen(hostXY);
        int anchorTopPx = anchorXY[1] - hostXY[1];
        int anchorBottomPx = anchorTopPx + anchor.getHeight();
        int available =
                anchorTop
                        ? getHeight() - anchorBottomPx - spacingPx - marginPx
                        : anchorTopPx - spacingPx - marginPx;
        ViewGroup.LayoutParams lp = card.getLayoutParams();
        if (!heightClamped && available > 0 && card.getHeight() > available && lp != null) {
            naturalHeight = card.getHeight();
            lastClampedHeight = available;
            lp.height = available;
            card.setLayoutParams(lp);
            heightClamped = true;
            clampContent();
            return;
        }
        if (heightClamped && lp != null) {
            int want = available > 0 ? Math.min(naturalHeight, available) : naturalHeight;
            if (want != lastClampedHeight) {
                lastClampedHeight = want;
                lp.height = want;
                card.setLayoutParams(lp);
                return;
            }
        }
        float x =
                alignEnd
                        ? anchorXY[0] + anchor.getWidth() - card.getWidth() - hostXY[0]
                        : (getWidth() - card.getWidth()) / 2f;
        float y =
                anchorTop ? anchorBottomPx + spacingPx : anchorTopPx - spacingPx - card.getHeight();
        float maxX = getWidth() - card.getWidth() - marginPx;
        if (x > maxX) {
            x = maxX;
        }
        if (x < marginPx) {
            x = marginPx;
        }
        if (anchorTop) {
            float maxY = getHeight() - card.getHeight() - marginPx;
            if (y > maxY) {
                y = maxY;
            }
        }
        if (y < marginPx) {
            y = marginPx;
        }
        targetX = x;
        targetY = y;
        hasTarget = true;
        if (place(card, x, y)) {
            invalidate();
        }
        if (card.getVisibility() != VISIBLE) {
            card.setVisibility(VISIBLE);
        }
        ensureEntered();
    }

    private static boolean place(View card, float x, float y) {
        int left = Math.round(x);
        int top = Math.round(y);
        boolean moved = false;
        if (card.getLeft() != left) {
            card.offsetLeftAndRight(left - card.getLeft());
            moved = true;
        }
        if (card.getTop() != top) {
            card.offsetTopAndBottom(top - card.getTop());
            moved = true;
        }
        return moved;
    }

    private void ensureEntered() {
        if (entered) {
            return;
        }
        entered = true;
        GlassAnimator.enter(card, anchorTop, alignEnd, enterSpec);
    }

    void animateOut(final Runnable end) {
        if (Looper.myLooper() != Looper.getMainLooper()) {
            post(
                    new Runnable() {
                        @Override
                        public void run() {
                            animateOut(end);
                        }
                    });
            return;
        }
        if (exiting) {
            if (end != null) {
                end.run();
            }
            return;
        }
        exiting = true;
        GlassAnimator.exit(card, anchorTop, alignEnd, enterSpec, end);
    }

    private void clampContent() {
        if (card.getChildCount() != 1) {
            return;
        }
        View content = card.getChildAt(0);
        ViewGroup.LayoutParams lp = content.getLayoutParams();
        if (lp != null && lp.height != LayoutParams.MATCH_PARENT) {
            lp.height = LayoutParams.MATCH_PARENT;
            content.setLayoutParams(lp);
        }
        if (content instanceof ViewGroup) {
            scrollChild = weightRecycler((ViewGroup) content, 4);
        }
    }

    private void keepScrollable() {
        ViewGroup.LayoutParams raw = scrollChild.getLayoutParams();
        if (!(raw instanceof LinearLayout.LayoutParams)) {
            return;
        }
        LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) raw;
        if (lp.height == 0 && lp.weight == 1f) {
            return;
        }
        lp.height = 0;
        lp.weight = 1f;
        scrollChild.setLayoutParams(lp);
    }

    static View weightRecycler(ViewGroup group, int depth) {
        if (depth <= 0) {
            return null;
        }
        if ("androidx.recyclerview.widget.RecyclerView".equals(group.getClass().getName())) {
            return null;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if ("androidx.recyclerview.widget.RecyclerView".equals(child.getClass().getName())) {
                if (!(group instanceof LinearLayout)
                        || ((LinearLayout) group).getOrientation() != LinearLayout.VERTICAL) {
                    return null;
                }
                ViewGroup.LayoutParams raw = child.getLayoutParams();
                if (raw instanceof LinearLayout.LayoutParams) {
                    LinearLayout.LayoutParams lp = (LinearLayout.LayoutParams) raw;
                    if (lp.height != 0 || lp.weight != 1f) {
                        lp.height = 0;
                        lp.weight = 1f;
                        child.setLayoutParams(lp);
                    }
                }
                return child;
            }
            if (child instanceof ViewGroup) {
                View found = weightRecycler((ViewGroup) child, depth - 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
