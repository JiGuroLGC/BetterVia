package glass;


import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.WindowInsets;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import utils.ActivityUtils;
import utils.LogUtils;

import java.lang.ref.WeakReference;

final class GlassSearchHost extends FrameLayout {

    private static final int SCRIM_ALPHA = 80;
    private static final float EXIT_CARD_RATIO = 220f / 420f;
    private static final float KEYBOARD_GAP_DP = 16f;
    private static final float TOP_DP = 16f;
    private static final float BAR_GAP_DP = 8f;

    private final GlassBar card;
    private final View row;
    private final View editField;
    private final View extraEdit;
    private final boolean anchorTop;
    private boolean expandedForced;
    private final ViewGroup suggestions;
    private final int sidePx;
    private final int gapPx;
    private final int topPx;
    private final int scrimRgb;
    private int imeBottom;
    private int navBottom;
    private int safeLeft;
    private int safeTop;
    private int safeRight;
    private final int[] barXY = new int[2];
    private final int[] hostXY = new int[2];
    private boolean heightClamped;
    private boolean appeared;
    private View scrollChild;
    private int lastSelStart = -1;
    private int lastSelEnd = -1;
    private int lastListHeight = -1;
    private int lastSuggestionCount = -1;
    private int appliedHeightDp = -1;
    private int appliedHeightRevision = -1;
    private ValueAnimator revealAnim;
    private float currentReveal;
    private float riseOffset;
    private int visibleBottom;
    private float startScale = 0.5f;
    private GlassShadowLayer shadowLayer;
    private View shadowWindow;
    private WindowInsets lastInsets;
    private int lastHostHeight = -1;
    private ColorDrawable scrim;
    private boolean scrimDetached;
    private static WeakReference<GlassSearchHost> sExiting;
    private boolean exiting;
    private boolean finished;
    private int exitLeft;
    private int exitTop;
    private ViewTreeObserver.OnPreDrawListener listener;

    GlassSearchHost(
            Context context,
            GlassBar card,
            View row,
            View editField,
            ViewGroup suggestions,
            int sidePx,
            int gapPx,
            boolean lightScrim,
            boolean anchorTop,
            View extraEdit) {
        super(context);
        this.card = card;
        this.row = row;
        this.editField = editField;
        this.extraEdit = extraEdit;
        this.anchorTop = anchorTop;
        this.suggestions = suggestions;
        this.sidePx = sidePx;
        this.gapPx = gapPx;
        this.topPx = GlassMetrics.dp(context, TOP_DP);
        this.scrimRgb = lightScrim ? Color.WHITE : Color.BLACK;
        setClipChildren(false);
        setFocusable(false);
        setFocusableInTouchMode(false);
        card.setShadowHosted(true);
        card.setVisibility(INVISIBLE);
        card.setAlpha(0f);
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
        if (exiting) {
            return;
        }
        releaseShadow();
        if (!finished) {
            GlassBarStyler.setSearchProgress(0f, anchorTop);
        }
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (exiting && isInsideCard(event.getX(), event.getY())) {
            return true;
        }
        return super.dispatchTouchEvent(event);
    }

    private boolean isInsideCard(float x, float y) {
        float left = card.getLeft() + card.getTranslationX();
        float top = card.getTop() + card.getTranslationY();
        return x >= left && x <= left + card.getWidth() && y >= top && y <= top + card.getHeight();
    }

    void startExitBeforeClose() {
        if (exiting || finished) {
            return;
        }
        Activity activity = ActivityUtils.findActivity(getContext());
        if (activity == null || activity.isFinishing() || activity.isChangingConfigurations()) {
            GlassBarStyler.setSearchProgress(0f, anchorTop);
            return;
        }
        final ViewGroup parent = getParent() instanceof ViewGroup ? (ViewGroup) getParent() : null;
        final ViewGroup overlay = findOverlayParent();
        if (parent == null || overlay == null || card.getWidth() <= 0 || card.getHeight() <= 0) {
            GlassBarStyler.setSearchProgress(0f, anchorTop);
            return;
        }
        int[] hostPos = new int[2];
        int[] overlayPos = new int[2];
        getLocationOnScreen(hostPos);
        overlay.getLocationOnScreen(overlayPos);
        exitLeft = card.getLeft() + hostPos[0] - overlayPos[0];
        exitTop = card.getTop() + hostPos[1] - overlayPos[1];
        exiting = true;
        if (editField != null) {
            editField.clearFocus();
        }
        if (extraEdit != null) {
            extraEdit.clearFocus();
        }
        if (card.isFocused()) {
            card.clearFocus();
        }
        try {
            parent.removeView(this);
            scrimDetached = true;
            setBackground(null);
            scrim = null;
            setClickable(false);
            overlay.addView(
                    this,
                    new FrameLayout.LayoutParams(
                            LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        } catch (Throwable t) {
            LogUtils.log("[BetterVia][Glass] 搜索收回接管失败: " + t);
            exiting = false;
            GlassBarStyler.setSearchProgress(0f, anchorTop);
            return;
        }
        LogUtils.log(
                "[BetterVia][Glass] 搜索收回: card="
                        + card.getWidth()
                        + "x"
                        + card.getHeight()
                        + " at "
                        + exitLeft
                        + ","
                        + exitTop);
        sExiting = new WeakReference<GlassSearchHost>(this);
        playExit(
                new Runnable() {
                    @Override
                    public void run() {
                        sExiting = null;
                        finished = true;
                        exiting = false;
                        ViewGroup owner =
                                getParent() instanceof ViewGroup ? (ViewGroup) getParent() : null;
                        if (owner != null) {
                            owner.removeView(GlassSearchHost.this);
                        }
                    }
                });
    }

    void hideForCover() {
        if (card.getVisibility() != GONE) {
            card.setVisibility(GONE);
        }
    }

    static void dismissExiting() {
        GlassSearchHost host = sExiting == null ? null : sExiting.get();
        sExiting = null;
        if (host != null) {
            host.cancelExit();
        }
    }

    private void cancelExit() {
        if (revealAnim != null) {
            revealAnim.cancel();
            revealAnim = null;
        }
        finished = true;
        exiting = false;
        ViewGroup owner = getParent() instanceof ViewGroup ? (ViewGroup) getParent() : null;
        if (owner != null) {
            owner.removeView(this);
        }
        releaseShadow();
    }

    private void syncShadow() {
        if (shadowLayer == null) {
            Activity activity = ActivityUtils.findActivity(getContext());
            if (activity == null) {
                return;
            }
            View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
            if (decor == null) {
                return;
            }
            shadowWindow = decor;
            shadowLayer = new GlassShadowLayer(card, decor);
            try {
                decor.getOverlay().add(shadowLayer);
            } catch (Throwable t) {
                shadowLayer = null;
                shadowWindow = null;
                return;
            }
        }
        shadowLayer.sync();
    }

    private void releaseShadow() {
        if (shadowLayer == null) {
            return;
        }
        GlassShadowLayer layer = shadowLayer;
        shadowLayer = null;
        View window = shadowWindow;
        shadowWindow = null;
        if (window != null) {
            try {
                window.getOverlay().remove(layer);
            } catch (Throwable ignored) {
            }
        }
    }

    private ViewGroup findOverlayParent() {
        Activity activity = ActivityUtils.findActivity(getContext());
        if (activity == null || activity.isFinishing()) {
            return null;
        }
        View content = activity.findViewById(android.R.id.content);
        if (content instanceof ViewGroup && content.isAttachedToWindow()) {
            return (ViewGroup) content;
        }
        View decor = activity.getWindow() == null ? null : activity.getWindow().getDecorView();
        return decor instanceof ViewGroup ? (ViewGroup) decor : null;
    }

    private void place(View view, float x, float y) {
        int left = Math.round(x);
        int top = Math.round(y);
        boolean moved = false;
        if (view.getLeft() != left) {
            view.offsetLeftAndRight(left - view.getLeft());
            moved = true;
        }
        if (view.getTop() != top) {
            view.offsetTopAndBottom(top - view.getTop());
            moved = true;
        }
        if (moved) {
            invalidate();
        }
    }

    private void position() {
        if (exiting) {
            place(card, exitLeft, exitTop);
            syncShadow();
            return;
        }
        int hostWidth = getWidth();
        int hostHeight = getHeight();
        if (hostWidth <= 0 || hostHeight <= 0) {
            return;
        }
        if (row != null && row.isAttachedToWindow() && !isDescendantOfCard(row)) {
            if (card.getVisibility() != GONE) {
                card.setVisibility(GONE);
            }
            return;
        }
        WindowInsets insets = getRootView().getRootWindowInsets();
        if (insets != lastInsets || hostHeight != lastHostHeight) {
            lastInsets = insets;
            lastHostHeight = hostHeight;
            readInsets();
        }
        clearRowInsets();
        applySearchHeight();
        ViewGroup.LayoutParams raw = card.getLayoutParams();
        if (raw != null) {
            int want = hostWidth - sidePx * 2 - safeLeft - safeRight;
            if (want > 0 && raw.width != want) {
                raw.width = want;
                card.setLayoutParams(raw);
                return;
            }
        }
        if (card.getWidth() <= 0 || card.getHeight() <= 0) {
            return;
        }
        getLocationInWindow(hostXY);
        int hostBottom = hostXY[1] + hostHeight;
        int windowBottom = getRootView().getHeight() - Math.max(imeBottom, navBottom);
        int cut = Math.max(0, hostBottom - windowBottom);
        visibleBottom = hostHeight - cut;
        boolean keyboard = imeBottom > 0;
        int gap = keyboard ? GlassMetrics.dp(getContext(), KEYBOARD_GAP_DP) : gapPx;
        int topLimit = topPx + safeTop;
        int bottom;
        if (anchorTop) {
            bottom = hostHeight - cut - gap;
            if (!keyboard) {
                View bar = GlassUI.topBar();
                if (bar != null
                        && bar.isAttachedToWindow()
                        && bar.isShown()
                        && bar.getHeight() > 0
                        && bar.getAlpha() > 0.05f
                        && Math.abs(bar.getTranslationY()) < bar.getHeight() * 0.5f) {
                    bar.getLocationOnScreen(barXY);
                    getLocationOnScreen(hostXY);
                    int barBottom = barXY[1] - hostXY[1] + bar.getHeight();
                    if (barBottom > 0) {
                        topLimit =
                                Math.max(
                                        topLimit,
                                        barBottom + GlassMetrics.dp(getContext(), BAR_GAP_DP));
                    }
                }
            }
        } else {
            bottom = hostHeight - cut - gap;
            if (!keyboard) {
                View bar = GlassUI.bottomBar();
                if (bar != null
                        && bar.isAttachedToWindow()
                        && bar.isShown()
                        && bar.getHeight() > 0) {
                    bar.getLocationOnScreen(barXY);
                    getLocationOnScreen(hostXY);
                    int barTop = barXY[1] - hostXY[1];
                    if (barTop > 0) {
                        bottom =
                                Math.min(
                                        bottom, barTop - GlassMetrics.dp(getContext(), BAR_GAP_DP));
                    }
                }
            }
        }
        int available = bottom - topLimit;
        if (available <= 0) {
            return;
        }
        boolean expanded = extraEdit != null && extraEdit.getVisibility() == VISIBLE;
        if (expanded) {
            expandedForced = true;
            if (raw != null && raw.height != available) {
                raw.height = available;
                card.setLayoutParams(raw);
            }
            if (card.getChildCount() == 1) {
                View content = card.getChildAt(0);
                ViewGroup.LayoutParams clp = content.getLayoutParams();
                if (clp != null && clp.height != LayoutParams.MATCH_PARENT) {
                    clp.height = LayoutParams.MATCH_PARENT;
                    content.setLayoutParams(clp);
                }
                if (content instanceof ViewGroup) {
                    scrollChild = GlassCardHost.weightRecycler((ViewGroup) content, 4);
                }
            }
            float ey = anchorTop ? topLimit : bottom - available;
            place(card, sidePx + safeLeft, ey);
            syncShadow();
            if (card.getVisibility() != VISIBLE) {
                card.setVisibility(VISIBLE);
            }
            if (!appeared) {
                appeared = true;
                playEnter();
            }
            return;
        }
        if (expandedForced) {
            expandedForced = false;
            relaxHeight();
            return;
        }
        syncSuggestions();
        View active = activeEdit();
        if (active instanceof EditText && active.hasFocus()) {
            EditText edit = (EditText) active;
            lastSelStart = edit.getSelectionStart();
            lastSelEnd = edit.getSelectionEnd();
        }
        if (keyboard && active != null && active.isShown() && !active.hasFocus()) {
            restoreFocus();
        }
        if (heightClamped && scrollChild != null && contentShrunk()) {
            relaxHeight();
            return;
        }
        if (heightClamped && Math.abs(card.getHeight() - available) > 1) {
            if (raw != null) {
                raw.height = available;
                card.setLayoutParams(raw);
            }
        }
        if (!heightClamped && card.getHeight() > available) {
            if (raw != null) {
                raw.height = available;
                card.setLayoutParams(raw);
                heightClamped = true;
                clampContent();
            }
            return;
        }
        float y = anchorTop ? topLimit : bottom - (heightClamped ? available : card.getHeight());
        if (y < topLimit) {
            y = topLimit;
        }
        place(card, sidePx + safeLeft, y);
        syncShadow();
        if (card.getVisibility() != VISIBLE) {
            card.setVisibility(VISIBLE);
        }
        if (!appeared) {
            appeared = true;
            playEnter();
        }
    }

    private void clearRowInsets() {
        if (row == null) {
            return;
        }
        if (row.getPaddingLeft() != 0
                || row.getPaddingTop() != 0
                || row.getPaddingRight() != 0
                || row.getPaddingBottom() != 0) {
            row.setPadding(0, 0, 0, 0);
        }
    }

    private void applySearchHeight() {
        int revision = GlassPrefs.revision();
        if (revision == appliedHeightRevision) {
            return;
        }
        appliedHeightRevision = revision;
        int heightDp = GlassPrefs.searchHeight(getContext());
        if (heightDp != appliedHeightDp) {
            appliedHeightDp = heightDp;
            card.setMinimumHeight(GlassMetrics.dp(getContext(), heightDp));
        }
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
            scrollChild = GlassCardHost.weightRecycler((ViewGroup) content, 4);
        }
    }

    private View activeEdit() {
        if (extraEdit != null && extraEdit.getVisibility() == VISIBLE) {
            return extraEdit;
        }
        return editField;
    }

    private void restoreFocus() {
        View target = activeEdit();
        if (target == null) {
            return;
        }
        target.requestFocus();
        if (target instanceof EditText && lastSelStart >= 0 && lastSelEnd >= lastSelStart) {
            try {
                ((EditText) target).setSelection(lastSelStart, lastSelEnd);
            } catch (Throwable ignored) {
            }
        }
    }

    private void syncSuggestions() {
        if (suggestions == null) {
            return;
        }
        int count = suggestions.getChildCount();
        if (count != lastSuggestionCount) {
            lastSuggestionCount = count;
            int ink = GlassPalette.ink(getContext());
            GlassPalette.tint(suggestions, ink, GlassPalette.hint(getContext()));
        }
        int height = suggestions.getHeight();
        if (height == lastListHeight) {
            return;
        }
        int previous = lastListHeight;
        lastListHeight = height;
        if (height <= 0) {
            suggestions.setAlpha(1f);
            suggestions.setScaleX(1f);
            suggestions.setScaleY(1f);
            return;
        }
        if (heightClamped) {
            return;
        }
        if (previous >= 0 && Math.abs(height - previous) < GlassMetrics.dp(getContext(), 2f)) {
            return;
        }
        revealSuggestions(previous <= 0);
    }

    private void revealSuggestions(boolean first) {
        int width = suggestions.getWidth();
        int height = suggestions.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        suggestions.setPivotX(width / 2f);
        suggestions.setPivotY(anchorTop ? 0f : height);
        float scale = first ? 0.75f : 0.9f;
        suggestions.setAlpha(first ? 0f : 0.35f);
        suggestions.setScaleX(scale);
        suggestions.setScaleY(scale);
        suggestions
                .animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(first ? 240L : 160L)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    private boolean contentShrunk() {
        if (!(scrollChild instanceof ViewGroup)) {
            return false;
        }
        ViewGroup list = (ViewGroup) scrollChild;
        int count = list.getChildCount();
        if (count == 0) {
            return true;
        }
        int content = 0;
        for (int i = 0; i < count; i++) {
            View item = list.getChildAt(i);
            content += item.getHeight();
            ViewGroup.LayoutParams lp = item.getLayoutParams();
            if (lp instanceof ViewGroup.MarginLayoutParams) {
                content +=
                        ((ViewGroup.MarginLayoutParams) lp).topMargin
                                + ((ViewGroup.MarginLayoutParams) lp).bottomMargin;
            }
        }
        int viewHeight = scrollChild.getHeight();
        return viewHeight > 0
                && content > 0
                && content < viewHeight - GlassMetrics.dp(getContext(), 16f);
    }

    private void relaxHeight() {
        heightClamped = false;
        ViewGroup.LayoutParams lp = card.getLayoutParams();
        if (lp != null && lp.height != LayoutParams.WRAP_CONTENT) {
            lp.height = LayoutParams.WRAP_CONTENT;
            card.setLayoutParams(lp);
        }
        if (card.getChildCount() == 1) {
            View content = card.getChildAt(0);
            ViewGroup.LayoutParams contentLp = content.getLayoutParams();
            if (contentLp != null && contentLp.height != LayoutParams.WRAP_CONTENT) {
                contentLp.height = LayoutParams.WRAP_CONTENT;
                content.setLayoutParams(contentLp);
            }
        }
        if (scrollChild != null) {
            ViewGroup.LayoutParams raw = scrollChild.getLayoutParams();
            if (raw instanceof LinearLayout.LayoutParams) {
                LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) raw;
                params.height = LayoutParams.WRAP_CONTENT;
                params.weight = 0f;
                scrollChild.setLayoutParams(params);
            }
        }
    }

    private void playEnter() {
        startScale = GlassPrefs.searchAnimScale(getContext()) / 100f;
        riseOffset = computeRise();
        animate(true, null);
    }

    void playExit(Runnable end) {
        animate(false, end);
    }

    private void animate(final boolean enter, final Runnable end) {
        if (revealAnim != null) {
            revealAnim.cancel();
            revealAnim = null;
        }
        final float fromReveal = currentReveal;
        final float fromBar = GlassBarStyler.searchProgress();
        final int duration =
                enter
                        ? GlassPrefs.searchAnimIn(getContext())
                        : GlassPrefs.searchAnimOut(getContext());
        if (duration <= 0) {
            applyReveal(enter ? 1f : 0f);
            GlassBarStyler.setSearchProgress(enter ? 1f : 0f, anchorTop);
            if (end != null) {
                end.run();
            }
            return;
        }
        ValueAnimator anim = ValueAnimator.ofFloat(0f, 1f);
        anim.setDuration(Math.max(1, duration));
        anim.setInterpolator(new LinearInterpolator());
        anim.addUpdateListener(
                new ValueAnimator.AnimatorUpdateListener() {
                    private final AccelerateInterpolator accel = new AccelerateInterpolator(1.5f);
                    private final DecelerateInterpolator decel = new DecelerateInterpolator(2f);

                    @Override
                    public void onAnimationUpdate(ValueAnimator animation) {
                        Object value = animation.getAnimatedValue();
                        float t = value instanceof Float ? ((Float) value).floatValue() : 1f;
                        float cardReveal;
                        float barReveal;
                        if (enter) {
                            cardReveal = fromReveal + (1f - fromReveal) * decel.getInterpolation(t);
                            barReveal = fromBar + (1f - fromBar) * decel.getInterpolation(t);
                        } else {
                            float fast = Math.min(1f, t / EXIT_CARD_RATIO);
                            cardReveal = fromReveal * (1f - accel.getInterpolation(fast));
                            barReveal = fromBar * (1f - decel.getInterpolation(t));
                        }
                        applyReveal(cardReveal);
                        GlassBarStyler.setSearchProgress(barReveal, anchorTop);
                    }
                });
        anim.addListener(
                new AnimatorListenerAdapter() {
                    private boolean cancelled;

                    @Override
                    public void onAnimationCancel(Animator animation) {
                        cancelled = true;
                    }

                    @Override
                    public void onAnimationEnd(Animator animation) {
                        if (cancelled) {
                            return;
                        }
                        applyReveal(enter ? 1f : 0f);
                        GlassBarStyler.setSearchProgress(enter ? 1f : 0f, anchorTop);
                        if (end != null) {
                            end.run();
                        }
                    }
                });
        revealAnim = anim;
        applyReveal(fromReveal);
        GlassBarStyler.setSearchProgress(fromBar, anchorTop);
        anim.start();
    }

    private boolean isDescendantOfCard(View view) {
        View cur = view;
        while (cur != null) {
            if (cur == card) {
                return true;
            }
            cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
        }
        return false;
    }

    private int rowPivotY() {
        int height = card.getHeight();
        if (height <= 0) {
            return 0;
        }
        int pivotY = height / 2;
        if (row != null) {
            int top = 0;
            View cur = row;
            while (cur != null && cur != card) {
                top += cur.getTop();
                cur = cur.getParent() instanceof View ? (View) cur.getParent() : null;
            }
            pivotY = top + row.getHeight() / 2;
        }
        if (pivotY <= 0 || pivotY > height) {
            pivotY = height;
        }
        return pivotY;
    }

    private float computeRise() {
        if (card.getHeight() <= 0) {
            return 0f;
        }
        int percent = GlassPrefs.searchAnimRise(getContext());
        if (percent <= 0) {
            return 0f;
        }
        int pivotY = rowPivotY();
        float full = 0f;
        View bar = anchorTop ? GlassUI.topBar() : GlassUI.bottomBar();
        if (bar != null
                && bar.getHeight() > 0
                && bar.isShown()
                && bar.getAlpha() > 0.05f
                && Math.abs(bar.getTranslationY()) < bar.getHeight() * 0.5f) {
            int[] barXY = new int[2];
            int[] cardXY = new int[2];
            bar.getLocationOnScreen(barXY);
            card.getLocationOnScreen(cardXY);
            float barCenter = barXY[1] + bar.getHeight() / 2f;
            float pivotScreen = cardXY[1] - card.getTranslationY() + pivotY;
            if (anchorTop) {
                if (pivotScreen > barCenter) {
                    full = pivotScreen - barCenter;
                }
            } else if (barCenter > pivotScreen) {
                full = barCenter - pivotScreen;
            }
        }
        if (full <= 0f) {
            if (anchorTop) {
                full = (card.getTop() + pivotY) - (topPx + safeTop);
            } else {
                full = visibleBottom - (card.getTop() + pivotY);
            }
            if (full < 0f) {
                full = 0f;
            }
        }
        return full * percent / 100f;
    }

    private void applyReveal(float progress) {
        currentReveal = progress;
        int width = card.getWidth();
        int height = card.getHeight();
        if (width <= 0 || height <= 0) {
            return;
        }
        int pivotY = rowPivotY();
        float scale = startScale + (1f - startScale) * progress;
        card.setPivotX(width / 2f);
        card.setPivotY(pivotY);
        card.setScaleX(scale);
        card.setScaleY(scale);
        card.setAlpha(progress);
        card.setTranslationY((anchorTop ? -riseOffset : riseOffset) * (1f - progress));
        setScrim(progress);
        invalidate();
    }

    private void setScrim(float fraction) {
        if (scrimDetached) {
            return;
        }
        int alpha = Math.round(SCRIM_ALPHA * fraction);
        int color = (alpha << 24) | (scrimRgb & 0xFFFFFF);
        if (scrim == null) {
            scrim = new ColorDrawable(color);
            setBackground(scrim);
        } else if (scrim.getColor() != color) {
            scrim.setColor(color);
        }
    }

    private void readInsets() {
        imeBottom = 0;
        navBottom = 0;
        safeLeft = 0;
        safeTop = 0;
        safeRight = 0;
        if (Build.VERSION.SDK_INT >= 30) {
            Api30.read(this);
        } else if (Build.VERSION.SDK_INT >= 23) {
            WindowInsets insets = getRootView().getRootWindowInsets();
            if (insets != null) {
                safeLeft = insets.getSystemWindowInsetLeft();
                safeTop = insets.getSystemWindowInsetTop();
                safeRight = insets.getSystemWindowInsetRight();
                imeBottom = insets.getSystemWindowInsetBottom();
                navBottom = imeBottom;
            }
        }
    }

    private static final class Api30 {
        static void read(GlassSearchHost host) {
            WindowInsets insets = host.getRootView().getRootWindowInsets();
            if (insets == null) {
                return;
            }
            host.imeBottom = insets.getInsets(WindowInsets.Type.ime()).bottom;
            android.graphics.Insets bars =
                    insets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            host.navBottom = bars.bottom;
            host.safeLeft = bars.left;
            host.safeTop = bars.top;
            host.safeRight = bars.right;
        }
    }
}
