package glass;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.RelativeLayout;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

import mapping.ViaClassMapping;

import utils.LogUtils;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

public final class GlassBarStyler {

    private static final int INNER_PADDING_DP = 6;
    private static final int ENGINE_FADE_MIN_MS = 160;

    static final int TAG_STATE = 0x7F0F0001;
    private static volatile float sSearchProgress;
    private static volatile boolean sSearchAnchorTop;
    private static final int TAG_COLUMN = 0x7F0F0005;
    private static final int TAG_DIVIDER_BACKUP = 0x7F0F0007;
    private static final String TAG = "[BetterVia][Glass]";

    public static final class State {
        final WeakReference<View> root;
        final WeakReference<View> topNative;
        final WeakReference<View> bottomNative;
        final WeakReference<ViewGroup> parent;
        final WeakReference<View> windowBg;
        final WeakReference<ProgressBar> progressBar;
        final WeakReference<View> mask;
        ViewGroup.LayoutParams maskOriginParams;
        int maskPadLeft = Integer.MIN_VALUE;
        int maskPadTop = Integer.MIN_VALUE;
        int maskPadRight = Integer.MIN_VALUE;
        int maskPadBottom = Integer.MIN_VALUE;
        final GlassBar topBar;
        final GlassBar bottomBar;
        GlassBar rimBar;
        XC_MethodHook.Unhook progressUnhook;
        float loadRatio;
        GlassShadowLayer bottomShadow;
        final List<View> topChildren = new ArrayList<View>();
        final List<View> bottomChildren = new ArrayList<View>();
        final List<ViewGroup.LayoutParams> topParams = new ArrayList<ViewGroup.LayoutParams>();
        final List<ViewGroup.LayoutParams> bottomParams = new ArrayList<ViewGroup.LayoutParams>();
        boolean parentClipChildren;
        boolean parentClipPadding;
        boolean topHiddenBeforeSearch;
        boolean bottomHiddenBeforeSearch;
        ViewTreeObserver.OnPreDrawListener listener;

        int configRevision = -1;
        int radiusPx;
        int sidePx;
        int topPx;
        int gapPx;
        int opacity;
        boolean followTransparent;
        boolean topBgSeen;
        boolean bottomBgSeen;
        WeakReference<View> engineBar;
        boolean engineRaised;
        int engineSavedVisibility = -1;
        float engineSavedAlpha = 1f;
        boolean engineHiding;
        int topShadowPx;
        int bottomShadowPx;
        int topShadowDensity;
        int bottomShadowDensity;
        int topExtraPx;
        int bottomExtraPx;
        float curvature;
        int appliedShape = Integer.MIN_VALUE;
        int appliedColorTop = Integer.MIN_VALUE;
        int appliedColorBottom = Integer.MIN_VALUE;
        int appliedTopShadow = Integer.MIN_VALUE;
        int appliedBottomShadow = Integer.MIN_VALUE;
        int appliedInk = Integer.MIN_VALUE;
        WeakReference<View> topChildHeightOwner;
        int topChildHeightApplied = -1;

        State(
                View root,
                View topNative,
                View bottomNative,
                ViewGroup parent,
                View windowBg,
                GlassBar topBar,
                GlassBar bottomBar,
                ProgressBar progressBar,
                View mask) {
            this.root = new WeakReference<View>(root);
            this.topNative = new WeakReference<View>(topNative);
            this.bottomNative = new WeakReference<View>(bottomNative);
            this.parent = new WeakReference<ViewGroup>(parent);
            this.windowBg = new WeakReference<View>(windowBg);
            this.progressBar = new WeakReference<ProgressBar>(progressBar);
            this.mask = new WeakReference<View>(mask);
            this.topBar = topBar;
            this.bottomBar = bottomBar;
        }
    }

    private GlassBarStyler() {}

    public static State attach(
            View root,
            View topNative,
            View bottomNative,
            View windowBg,
            ProgressBar progressBar,
            View mask) {
        if (root == null || topNative == null || bottomNative == null) {
            return null;
        }
        if (!(topNative.getParent() instanceof ViewGroup)
                || topNative.getParent() != bottomNative.getParent()) {
            return null;
        }
        ViewGroup parent = (ViewGroup) topNative.getParent();
        Context ctx = root.getContext();
        GlassBar topBar =
                new GlassBar(
                        ctx,
                        GlassMetrics.dp(ctx, GlassPrefs.radius(ctx)),
                        GlassPath.curvature(GlassPrefs.curve(ctx)));
        GlassBar bottomBar =
                new GlassBar(
                        ctx,
                        GlassMetrics.dp(ctx, GlassPrefs.radius(ctx)),
                        GlassPath.curvature(GlassPrefs.curve(ctx)));
        final State state =
                new State(
                        root,
                        topNative,
                        bottomNative,
                        parent,
                        windowBg,
                        topBar,
                        bottomBar,
                        progressBar,
                        mask);
        expandMask(state, mask);
        state.parentClipChildren = parent.getClipChildren();
        state.parentClipPadding = parent.getClipToPadding();
        moveChildren(state, true);
        moveChildren(state, false);
        addBar(parent, topBar, true);
        addBar(parent, bottomBar, false);
        parent.setClipChildren(false);
        parent.setClipToPadding(false);
        state.rimBar = findRimTarget(state);
        installProgressHook(state);

        state.listener =
                new ViewTreeObserver.OnPreDrawListener() {
                    @Override
                    public boolean onPreDraw() {
                        sync(state);
                        return true;
                    }
                };
        root.post(
                new Runnable() {
                    @Override
                    public void run() {
                        View r = state.root.get();
                        if (r == null || state.listener == null) {
                            return;
                        }
                        try {
                            r.getViewTreeObserver().addOnPreDrawListener(state.listener);
                        } catch (Throwable ignored) {
                            return;
                        }
                        sync(state);
                    }
                });
        root.setTag(TAG_STATE, state);
        sync(state);
        LogUtils.log(
                "[BetterVia][Glass] 已接管: 上 "
                        + childCount(topNative)
                        + " / 下 "
                        + childCount(bottomNative));
        return state;
    }

    public static void detach(State state) {
        if (state == null) {
            return;
        }
        sSearchProgress = 0f;
        sSearchAnchorTop = false;
        releaseProgressHook(state);
        if (state.bottomShadow != null) {
            View root = state.root.get();
            View window = root == null ? null : root.getRootView();
            if (window != null) {
                try {
                    window.getOverlay().remove(state.bottomShadow);
                } catch (Throwable ignored) {
                }
            }
            state.bottomShadow = null;
        }
        state.topBar.setScaleX(1f);
        state.topBar.setScaleY(1f);
        state.bottomBar.setScaleX(1f);
        state.bottomBar.setScaleY(1f);
        View root = state.root.get();
        ViewGroup parent = state.parent.get();
        if (root != null && state.listener != null) {
            try {
                root.getViewTreeObserver().removeOnPreDrawListener(state.listener);
            } catch (Throwable ignored) {
            }
        }
        state.listener = null;
        restoreMask(state);
        restoreChildren(state, true);
        restoreChildren(state, false);
        View engine = state.engineBar == null ? null : state.engineBar.get();
        if (engine != null) {
            restoreEngineVisibility(state, engine);
            engine.setTranslationY(0f);
        }
        state.engineBar = null;
        if (parent != null) {
            try {
                parent.removeView(state.topBar);
                parent.removeView(state.bottomBar);
            } catch (Throwable ignored) {
            }
            parent.setClipChildren(state.parentClipChildren);
            parent.setClipToPadding(state.parentClipPadding);
        }
    }

    private static void expandMask(State state, View mask) {
        if (mask == null) {
            return;
        }
        try {
            state.maskOriginParams = mask.getLayoutParams();
            RelativeLayout.LayoutParams lp =
                    new RelativeLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT);
            mask.setLayoutParams(lp);
            syncMask(state);
        } catch (Throwable ignored) {
        }
    }

    private static void syncMask(State state) {
        View mask = state.mask == null ? null : state.mask.get();
        if (mask == null || state.maskOriginParams == null) {
            return;
        }
        View parentView = mask.getParent() instanceof View ? (View) mask.getParent() : null;
        if (!(parentView instanceof ViewGroup)) {
            return;
        }
        ViewGroup parent = (ViewGroup) parentView;
        int l = parent.getPaddingLeft();
        int t = parent.getPaddingTop();
        int r = parent.getPaddingRight();
        int b = parent.getPaddingBottom();
        if (l == state.maskPadLeft
                && t == state.maskPadTop
                && r == state.maskPadRight
                && b == state.maskPadBottom) {
            return;
        }
        state.maskPadLeft = l;
        state.maskPadTop = t;
        state.maskPadRight = r;
        state.maskPadBottom = b;
        ViewGroup.LayoutParams raw = mask.getLayoutParams();
        if (raw instanceof ViewGroup.MarginLayoutParams) {
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
            lp.setMargins(-l, -t, -r, -b);
            mask.setLayoutParams(lp);
        }
    }

    private static void restoreMask(State state) {
        View mask = state.mask == null ? null : state.mask.get();
        if (mask == null || state.maskOriginParams == null) {
            return;
        }
        try {
            mask.setLayoutParams(state.maskOriginParams);
        } catch (Throwable ignored) {
        }
        state.maskOriginParams = null;
    }

    public static void sync(State state) {
        View root = state.root.get();
        View topNative = state.topNative.get();
        View bottomNative = state.bottomNative.get();
        if (root == null || topNative == null || bottomNative == null) {
            return;
        }
        Context ctx = root.getContext();
        if (ctx == null) {
            return;
        }
        if (state.configRevision != GlassPrefs.revision()) {
            readConfig(ctx, state);
        }
        ViewGroup parent = state.parent.get();
        if (parent != null) {
            if (parent.getClipChildren()) {
                parent.setClipChildren(false);
            }
            if (parent.getClipToPadding()) {
                parent.setClipToPadding(false);
            }
        }
        syncMask(state);
        View windowBg = state.windowBg == null ? null : state.windowBg.get();
        if (windowBg != null && windowBg.getBackground() != null) {
            windowBg.setBackground(null);
        }
        boolean rebuilt = false;
        if (childCount(topNative) > 0) {
            clear(state.topBar, state.topChildren, state.topParams);
            moveChildren(state, true);
            rebuilt = true;
        }
        if (childCount(bottomNative) > 0) {
            clear(state.bottomBar, state.bottomChildren, state.bottomParams);
            moveChildren(state, false);
            rebuilt = true;
        }
        int inner = GlassMetrics.dp(ctx, INNER_PADDING_DP);
        applyBar(ctx, state, true, topNative, state.topBar, inner);
        applyBar(ctx, state, false, bottomNative, state.bottomBar, inner);
        keepEngineBarAboveCard(state);
        int ink = GlassPalette.ink(ctx);
        if (state.appliedInk != ink) {
            state.appliedInk = ink;
            int hint = GlassPalette.hint(ctx);
            GlassPalette.tint(state.topBar, ink, hint);
            GlassPalette.tint(state.bottomBar, ink, hint);
        }
        preserveNativeHeight(bottomNative, state.bottomBar);
        liftRecommendation(state, bottomNative, state.bottomBar);
        if (rebuilt) {
            refreshRimTarget(state);
        }
        ProgressBar progressBar = state.progressBar.get();
        if (progressBar != null && progressBar.getVisibility() != View.GONE) {
            progressBar.setVisibility(View.GONE);
        }
    }

    private static void readConfig(Context ctx, State state) {
        state.configRevision = GlassPrefs.revision();
        state.radiusPx = GlassMetrics.dp(ctx, GlassPrefs.radius(ctx));
        state.sidePx = GlassMetrics.dp(ctx, GlassPrefs.side(ctx));
        state.topPx = GlassMetrics.dp(ctx, GlassPrefs.top(ctx));
        state.gapPx = GlassMetrics.dp(ctx, GlassPrefs.gap(ctx));
        state.opacity = GlassPrefs.opacity(ctx);
        state.followTransparent = GlassPrefs.followTransparent(ctx);
        state.topShadowPx = GlassMetrics.dp(ctx, GlassPrefs.shadowTopSize(ctx));
        state.bottomShadowPx = GlassMetrics.dp(ctx, GlassPrefs.shadowBottomSize(ctx));
        state.topShadowDensity = GlassPrefs.shadowTopDensity(ctx);
        state.bottomShadowDensity = GlassPrefs.shadowBottomDensity(ctx);
        state.topExtraPx = GlassMetrics.dp(ctx, GlassPrefs.topExtra(ctx));
        state.bottomExtraPx = GlassMetrics.dp(ctx, GlassPrefs.bottomExtra(ctx));
        state.curvature = GlassPath.curvature(GlassPrefs.curve(ctx));
    }

    private static void keepEngineBarAboveCard(State state) {
        View nativeBottom = state.bottomNative.get();
        if (nativeBottom == null || state.bottomBar == null) {
            return;
        }
        Context ctx = nativeBottom.getContext();
        String className =
                ViaClassMapping.getClassName(
                        ViaClassMapping.ClassMethodKey.GLASS_SEARCH_ENGINE_BAR, ctx);
        if (className == null || className.length() == 0) {
            return;
        }
        View engine = state.engineBar == null ? null : state.engineBar.get();
        if (engine == null) {
            engine = findSiblingByClass(nativeBottom, className);
            if (engine == null) {
                return;
            }
            state.engineBar = new WeakReference<View>(engine);
        }
        if (GlassPanelStyler.hasVisiblePanel()) {
            hideEngineForPanel(state, engine);
            return;
        }
        restoreEngineVisibility(state, engine);
        boolean shown =
                engine.getVisibility() == View.VISIBLE
                        && engine.isShown()
                        && engine.getAlpha() > 0.01f
                        && engine.getHeight() > 0;
        if (!shown) {
            if (state.engineRaised) {
                state.engineRaised = false;
                if (state.bottomBar != null) {
                    state.bottomBar.bringToFront();
                }
            }
            return;
        }
        if (!state.engineRaised) {
            engine.bringToFront();
            state.engineRaised = true;
        }
        int[] barLoc = new int[2];
        int[] cardLoc = new int[2];
        nativeBottom.getLocationOnScreen(barLoc);
        state.bottomBar.getLocationOnScreen(cardLoc);
        int overlap = barLoc[1] - cardLoc[1];
        int gap = GlassMetrics.dp(ctx, 6);
        engine.setTranslationY(overlap > 0 ? -(overlap + gap) : -gap);
    }

    private static void hideEngineForPanel(final State state, final View engine) {
        if (state.engineSavedVisibility != -1) {
            if (!state.engineHiding && engine.getVisibility() == View.VISIBLE) {
                engine.setVisibility(View.INVISIBLE);
            }
            return;
        }
        boolean shown =
                engine.getVisibility() == View.VISIBLE
                        && engine.isShown()
                        && engine.getAlpha() > 0.01f
                        && engine.getHeight() > 0;
        if (!shown) {
            return;
        }
        state.engineSavedVisibility = engine.getVisibility();
        state.engineSavedAlpha = engine.getAlpha();
        int duration = engineFadeMs(engine, true);
        if (duration <= 0) {
            engine.setVisibility(View.INVISIBLE);
            return;
        }
        state.engineHiding = true;
        engine.animate().cancel();
        engine.animate()
                .alpha(0f)
                .setDuration(duration)
                .setListener(
                        new AnimatorListenerAdapter() {
                            @Override
                            public void onAnimationEnd(Animator animation) {
                                state.engineHiding = false;
                                if (state.engineSavedVisibility != -1
                                        && engine.getAlpha() <= 0.01f) {
                                    engine.setVisibility(View.INVISIBLE);
                                }
                            }
                        })
                .start();
    }

    private static void restoreEngineVisibility(State state, final View engine) {
        if (state.engineSavedVisibility == -1) {
            return;
        }
        int saved = state.engineSavedVisibility;
        float savedAlpha = state.engineSavedAlpha;
        state.engineSavedVisibility = -1;
        state.engineHiding = false;
        engine.animate().cancel();
        engine.setTranslationY(0f);
        if (engine.getVisibility() == View.INVISIBLE) {
            engine.setVisibility(saved);
        }
        if (engine.getAlpha() >= savedAlpha - 0.01f) {
            return;
        }
        int duration = engineFadeMs(engine, false);
        if (duration > 0 && saved == View.VISIBLE) {
            engine.animate().alpha(savedAlpha).setDuration(duration).start();
            return;
        }
        engine.setAlpha(savedAlpha);
    }

    private static int engineFadeMs(View engine, boolean hiding) {
        Context ctx = engine.getContext();
        if (ctx == null) {
            return 0;
        }
        int base = hiding ? GlassPrefs.panelAnimIn(ctx) : GlassPrefs.panelAnimOut(ctx);
        if (base <= 0) {
            return 0;
        }
        return Math.max(base, ENGINE_FADE_MIN_MS);
    }

    private static View findSiblingByClass(View anchor, String className) {
        ViewGroup parent =
                anchor.getParent() instanceof ViewGroup ? (ViewGroup) anchor.getParent() : null;
        for (int depth = 0; depth < 5 && parent != null; depth++) {
            for (int i = 0; i < parent.getChildCount(); i++) {
                View child = parent.getChildAt(i);
                if (child != anchor && className.equals(child.getClass().getName())) {
                    return child;
                }
            }
            parent =
                    parent.getParent() instanceof ViewGroup ? (ViewGroup) parent.getParent() : null;
        }
        return null;
    }

    private static void applyBar(
            Context ctx, State state, boolean top, View nativeBar, GlassBar bar, int inner) {
        android.graphics.drawable.Drawable nativeBg = nativeBar.getBackground();
        boolean seen = top ? state.topBgSeen : state.bottomBgSeen;
        if (!seen && nativeBg != null) {
            if (top) {
                state.topBgSeen = true;
            } else {
                state.bottomBgSeen = true;
            }
            LogUtils.log(
                    TAG
                            + " 条["
                            + (top ? "上" : "下")
                            + "] 原生背景="
                            + (nativeBg.getClass().getSimpleName())
                            + (nativeBg instanceof android.graphics.drawable.ColorDrawable
                                    ? ("#"
                                            + Integer.toHexString(
                                                    ((android.graphics.drawable.ColorDrawable)
                                                                    nativeBg)
                                                            .getColor()))
                                    : ""));
        }
        if (nativeBg != null) {
            nativeBar.setBackground(null);
        }
        int vertical = inner + (top ? state.topExtraPx : state.bottomExtraPx);
        if (bar.getPaddingTop() != vertical || bar.getPaddingLeft() != inner) {
            bar.setPadding(inner, vertical, inner, vertical);
        }
        boolean unify = state.followTransparent;
        int unifyColor = unify ? GlassPalette.surfaceOpaque(ctx) : 0;
        for (int i = 0; i < bar.getChildCount(); i++) {
            View childView = bar.getChildAt(i);
            if (unify) {
                childView.setBackgroundColor(unifyColor);
            } else if (childView.getBackground() != null) {
                childView.setBackground(null);
            }
            if (childView.getTag(TAG_DIVIDER_HIDDEN) != null) {
                childView.setWillNotDraw(true);
            }
            if (childView.getTag(TAG_COLUMN) != null && childView instanceof ViewGroup) {
                ViewGroup column = (ViewGroup) childView;
                for (int j = 0; j < column.getChildCount(); j++) {
                    View row = column.getChildAt(j);
                    if (unify) {
                        row.setBackgroundColor(unifyColor);
                    } else if (row.getBackground() != null) {
                        row.setBackground(null);
                    }
                    if (row.getTag(TAG_DIVIDER_HIDDEN) != null) {
                        row.setWillNotDraw(true);
                    }
                }
            }
        }
        if (top && bar.getChildCount() == 1 && nativeBar.getHeight() > 0) {
            View topChild = bar.getChildAt(0);
            int nativeH = nativeBar.getHeight();
            ViewGroup.LayoutParams childLp = topChild.getLayoutParams();
            if (childLp != null) {
                boolean owned =
                        state.topChildHeightOwner != null
                                && state.topChildHeightOwner.get() == topChild
                                && state.topChildHeightApplied > 0;
                if (owned) {
                    if (childLp.height != nativeH) {
                        childLp.height = nativeH;
                        topChild.setLayoutParams(childLp);
                        state.topChildHeightApplied = nativeH;
                    }
                } else if (childLp.height != nativeH && topChild.getHeight() > nativeH) {
                    childLp.height = nativeH;
                    topChild.setLayoutParams(childLp);
                    state.topChildHeightOwner = new WeakReference<View>(topChild);
                    state.topChildHeightApplied = nativeH;
                }
            }
        }
        int shape = state.radiusPx * 31 + Math.round(state.curvature * 1000f);
        if (shape != state.appliedShape) {
            state.appliedShape = shape;
            state.topBar.setShape(state.radiusPx, state.curvature);
            state.bottomBar.setShape(state.radiusPx, state.curvature);
        }
        int color =
                state.followTransparent
                        ? GlassPalette.surfaceOpaque(ctx)
                        : GlassPalette.alpha(GlassPalette.surface(ctx), state.opacity);
        if (top ? color != state.appliedColorTop : color != state.appliedColorBottom) {
            if (top) {
                state.appliedColorTop = color;
                state.topBar.setSurfaceColor(color);
            } else {
                state.appliedColorBottom = color;
                state.bottomBar.setSurfaceColor(color);
            }
        }
        int shadowPx = top ? state.topShadowPx : state.bottomShadowPx;
        int shadowKey =
                (shadowPx << 8) | (top ? state.topShadowDensity : state.bottomShadowDensity);
        if (top ? shadowKey != state.appliedTopShadow : shadowKey != state.appliedBottomShadow) {
            if (top) {
                state.appliedTopShadow = shadowKey;
            } else {
                state.appliedBottomShadow = shadowKey;
            }
            if (top) {
                bar.setOutlineShadow(shadowPx, state.topShadowDensity);
            } else {
                bar.setBlurShadow(shadowPx, state.bottomShadowDensity);
            }
        }

        ViewGroup.LayoutParams raw = bar.getLayoutParams();
        if (!(raw instanceof ViewGroup.MarginLayoutParams)) {
            return;
        }
        ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
        int left = nativeBar.getPaddingLeft() + state.sidePx;
        int right = nativeBar.getPaddingRight() + state.sidePx;
        int topMargin = top ? nativeBar.getPaddingTop() + state.topPx : 0;
        int bottomMargin = top ? 0 : nativeBar.getPaddingBottom() + state.gapPx;
        if (lp.leftMargin != left
                || lp.rightMargin != right
                || lp.topMargin != topMargin
                || lp.bottomMargin != bottomMargin) {
            lp.leftMargin = left;
            lp.rightMargin = right;
            lp.topMargin = topMargin;
            lp.bottomMargin = bottomMargin;
            bar.setLayoutParams(lp);
        }
        boolean onSearchSide = (top == sSearchAnchorTop);
        float search = onSearchSide ? sSearchProgress : 0f;
        boolean hiddenBefore = top ? state.topHiddenBeforeSearch : state.bottomHiddenBeforeSearch;
        if (onSearchSide && search <= 0f) {
            hiddenBefore = isBarHidden(nativeBar, bar);
            if (top) {
                state.topHiddenBeforeSearch = hiddenBefore;
            } else {
                state.bottomHiddenBeforeSearch = hiddenBefore;
            }
        }
        float fade = hiddenBefore ? 0f : search;
        if (fade > 0f && bar.getChildCount() > 0) {
            bar.setVisibility(fade < 0.999f ? View.VISIBLE : View.INVISIBLE);
        } else {
            bar.setVisibility(bar.getChildCount() > 0 ? nativeBar.getVisibility() : View.GONE);
        }
        bar.setAlpha(nativeBar.getAlpha() * (1f - fade));
        if (fade > 0f) {
            bar.setPivotX(bar.getWidth() / 2f);
            bar.setPivotY(bar.getHeight() / 2f);
            bar.setScaleX(1f - 0.5f * fade);
            bar.setScaleY(1f - 0.5f * fade);
        } else if (bar.getScaleX() != 1f || bar.getScaleY() != 1f) {
            bar.setScaleX(1f);
            bar.setScaleY(1f);
        }
        follow(nativeBar, bar);
        if (!top) {
            bar.setShadowHosted(true);
            ensureShadowLayer(state, bar);
        }
    }

    private static boolean isBarHidden(View nativeBar, GlassBar bar) {
        if (nativeBar.getVisibility() != View.VISIBLE || bar.getVisibility() != View.VISIBLE) {
            return true;
        }
        if (nativeBar.getAlpha() <= 0.05f || bar.getAlpha() <= 0.05f) {
            return true;
        }
        int height = bar.getHeight();
        return height > 0 && Math.abs(bar.getTranslationY()) >= height * 0.5f;
    }

    private static void ensureShadowLayer(State state, GlassBar bar) {
        if (state.bottomShadow == null) {
            View root = state.root.get();
            if (root == null) {
                return;
            }
            View window = root.getRootView();
            if (window == null) {
                return;
            }
            GlassShadowLayer layer = new GlassShadowLayer(bar, window);
            try {
                window.getOverlay().add(layer);
            } catch (Throwable ignored) {
                return;
            }
            state.bottomShadow = layer;
        }
        state.bottomShadow.sync();
    }

    static void setSearchProgress(float progress) {
        setSearchProgress(progress, false);
    }

    static void setSearchProgress(float progress, boolean anchorTop) {
        sSearchAnchorTop = anchorTop;
        sSearchProgress = Math.max(0f, Math.min(1f, progress));
    }

    static float searchProgress() {
        return sSearchProgress;
    }

    private static void follow(View nativeBar, GlassBar bar) {
        float absorbedX = 0f;
        float absorbedY = 0f;
        if (bar.getChildCount() > 0) {
            View child = bar.getChildAt(0);
            absorbedX = child.getTranslationX();
            absorbedY = child.getTranslationY();
            if (absorbedX != 0f) {
                child.setTranslationX(0f);
            }
            if (absorbedY != 0f) {
                child.setTranslationY(0f);
            }
            int baseLeft = bar.getPaddingLeft();
            int baseTop = bar.getPaddingTop();
            int dx = child.getLeft() - baseLeft;
            int dy = child.getTop() - baseTop;
            if (dx != 0) {
                child.offsetLeftAndRight(-dx);
                absorbedX += dx;
            }
            if (dy != 0) {
                child.offsetTopAndBottom(-dy);
                absorbedY += dy;
            }
        }
        bar.setTranslationX(nativeBar.getTranslationX() + absorbedX);
        bar.setTranslationY(nativeBar.getTranslationY() + absorbedY);
    }

    private static void preserveNativeHeight(View nativeBar, GlassBar bar) {
        if (bar.getChildCount() == 0 || !(nativeBar instanceof View)) {
            return;
        }
        View child = bar.getChildAt(0);
        int height = child.getHeight();
        if (height <= 0) {
            return;
        }
        int want = height + nativeBar.getPaddingTop() + nativeBar.getPaddingBottom();
        if (((View) nativeBar).getMinimumHeight() != want) {
            ((View) nativeBar).setMinimumHeight(want);
        }
    }

    private static void liftRecommendation(State state, View bottomNative, GlassBar bar) {
        ViewGroup parent = state.parent.get();
        if (parent == null || bar.getTop() <= 0 || bottomNative.getTop() <= 0) {
            return;
        }
        int overlap = bottomNative.getTop() - bar.getTop();
        if (overlap < 0) {
            overlap = 0;
        }
        int spacing = GlassMetrics.dp(bar.getContext(), 4);
        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (!"mark.via.common.widget.m".equals(child.getClass().getName())) {
                continue;
            }
            ViewGroup.LayoutParams raw = child.getLayoutParams();
            if (!(raw instanceof ViewGroup.MarginLayoutParams)) {
                continue;
            }
            ViewGroup.MarginLayoutParams lp = (ViewGroup.MarginLayoutParams) raw;
            int want = overlap + spacing;
            if (lp.bottomMargin != want) {
                lp.bottomMargin = want;
                child.setLayoutParams(lp);
            }
        }
    }

    private static void addBar(ViewGroup parent, GlassBar bar, boolean top) {
        RelativeLayout.LayoutParams lp =
                new RelativeLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        if (top) {
            lp.addRule(RelativeLayout.ALIGN_PARENT_TOP);
        } else {
            lp.addRule(RelativeLayout.ALIGN_PARENT_BOTTOM);
        }
        parent.addView(bar, lp);
    }

    private static void moveChildren(State state, boolean top) {
        View nativeBar = (top ? state.topNative : state.bottomNative).get();
        GlassBar bar = top ? state.topBar : state.bottomBar;
        if (!(nativeBar instanceof ViewGroup) || bar == null) {
            return;
        }
        ViewGroup group = (ViewGroup) nativeBar;
        List<View> children = top ? state.topChildren : state.bottomChildren;
        List<ViewGroup.LayoutParams> params = top ? state.topParams : state.bottomParams;
        try {
            for (int i = 0; i < group.getChildCount(); i++) {
                View child = group.getChildAt(i);
                children.add(child);
                params.add(child.getLayoutParams());
            }
            group.removeAllViews();
            if (children.size() > 1) {
                LogUtils.log(
                        "[BetterVia][Glass] "
                                + (top ? "上" : "下")
                                + "条含 "
                                + children.size()
                                + " 个子视图，改为竖向排列");
                LinearLayout column = new LinearLayout(bar.getContext());
                column.setOrientation(LinearLayout.VERTICAL);
                column.setTag(TAG_COLUMN, Boolean.TRUE);
                for (int i = 0; i < children.size(); i++) {
                    View child = children.get(i);
                    detachFromParent(child);
                    column.addView(child, columnParams(params.get(i)));
                }
                bar.addView(
                        column,
                        new android.widget.FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT));
            } else {
                for (int i = 0; i < children.size(); i++) {
                    View child = children.get(i);
                    detachFromParent(child);
                    bar.addView(
                            child,
                            new android.widget.FrameLayout.LayoutParams(
                                    ViewGroup.LayoutParams.MATCH_PARENT,
                                    ViewGroup.LayoutParams.WRAP_CONTENT));
                }
            }
            Context barCtx = bar.getContext();
            GlassPalette.tint(bar, GlassPalette.ink(barCtx), GlassPalette.hint(barCtx));
            hideBuiltInDividers(bar);
        } catch (Throwable t) {
            LogUtils.log("[BetterVia][Glass] 搬移失败: " + t);
        }
    }

    private static void hideBuiltInDividers(ViewGroup bar) {
        if (bar == null) {
            return;
        }
        for (int i = 0; i < bar.getChildCount(); i++) {
            View child = bar.getChildAt(i);
            hideBuiltInDivider(child);
            if (child.getTag(TAG_COLUMN) != null && child instanceof ViewGroup) {
                ViewGroup column = (ViewGroup) child;
                for (int j = 0; j < column.getChildCount(); j++) {
                    hideBuiltInDivider(column.getChildAt(j));
                }
            }
        }
    }

    private static final int TAG_DIVIDER_HIDDEN = 0x7F0F0008;

    private static void hideBuiltInDivider(View child) {
        if (child == null) {
            return;
        }
        try {
            Method setter = null;
            try {
                setter = child.getClass().getMethod("setDividerColor", int.class);
                setter.setAccessible(true);
            } catch (Throwable ignored) {
            }
            if (setter == null) {
                return;
            }
            Field field = findSingleIntField(child);
            if (child.getTag(TAG_DIVIDER_BACKUP) == null && field != null) {
                try {
                    child.setTag(TAG_DIVIDER_BACKUP, Integer.valueOf(field.getInt(child)));
                } catch (Throwable ignored) {
                }
            }
            if (setter != null) {
                setter.invoke(child, Integer.valueOf(0));
            }
            if (field != null) {
                field.setInt(child, 0);
            }
            child.setTag(TAG_DIVIDER_HIDDEN, Boolean.TRUE);
            child.setWillNotDraw(true);
        } catch (Throwable ignored) {
        }
    }

    private static Field findSingleIntField(View child) {
        try {
            Field found = null;
            for (Class<?> c = child.getClass();
                    c != null && c != Object.class;
                    c = c.getSuperclass()) {
                Field[] fields = c.getDeclaredFields();
                for (int i = 0; i < fields.length; i++) {
                    Field field = fields[i];
                    if (Modifier.isStatic(field.getModifiers()) || field.getType() != int.class) {
                        continue;
                    }
                    if (found != null) {
                        return null;
                    }
                    found = field;
                }
            }
            if (found != null) {
                found.setAccessible(true);
            }
            return found;
        } catch (Throwable t) {
            return null;
        }
    }

    private static void restoreBuiltInDivider(View child) {
        if (child == null) {
            return;
        }
        Object tag = child.getTag(TAG_DIVIDER_BACKUP);
        if (tag instanceof Integer) {
            try {
                Method setter = null;
                try {
                    setter = child.getClass().getMethod("setDividerColor", int.class);
                    setter.setAccessible(true);
                } catch (Throwable ignored) {
                }
                if (setter != null) {
                    setter.invoke(child, tag);
                }
                Field field = findSingleIntField(child);
                if (field != null) {
                    field.setInt(child, ((Integer) tag).intValue());
                }
            } catch (Throwable ignored) {
            }
        }
        child.setTag(TAG_DIVIDER_BACKUP, null);
        if (child.getTag(TAG_DIVIDER_HIDDEN) != null) {
            child.setTag(TAG_DIVIDER_HIDDEN, null);
            child.setWillNotDraw(false);
        }
    }

    private static LinearLayout.LayoutParams columnParams(ViewGroup.LayoutParams raw) {
        LinearLayout.LayoutParams lp;
        if (raw instanceof LinearLayout.LayoutParams) {
            lp = new LinearLayout.LayoutParams((LinearLayout.LayoutParams) raw);
        } else {
            int width = raw != null ? raw.width : ViewGroup.LayoutParams.MATCH_PARENT;
            int height = raw != null ? raw.height : ViewGroup.LayoutParams.WRAP_CONTENT;
            lp = new LinearLayout.LayoutParams(width, height);
            if (raw instanceof ViewGroup.MarginLayoutParams) {
                ViewGroup.MarginLayoutParams margin = (ViewGroup.MarginLayoutParams) raw;
                lp.leftMargin = margin.leftMargin;
                lp.topMargin = margin.topMargin;
                lp.rightMargin = margin.rightMargin;
                lp.bottomMargin = margin.bottomMargin;
            }
        }
        if (lp.width == 0) {
            lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        }
        if (lp.height == 0 || lp.height == ViewGroup.LayoutParams.MATCH_PARENT) {
            lp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            lp.weight = 0f;
        }
        return lp;
    }

    private static void detachFromParent(View child) {
        if (child.getParent() instanceof ViewGroup) {
            try {
                ((ViewGroup) child.getParent()).removeView(child);
            } catch (Throwable ignored) {
            }
        }
    }

    private static void clear(
            GlassBar bar, List<View> children, List<ViewGroup.LayoutParams> params) {
        try {
            bar.removeAllViews();
        } catch (Throwable ignored) {
        }
        children.clear();
        params.clear();
    }

    private static void restoreChildren(State state, boolean top) {
        View nativeBar = (top ? state.topNative : state.bottomNative).get();
        GlassBar bar = top ? state.topBar : state.bottomBar;
        List<View> children = top ? state.topChildren : state.bottomChildren;
        List<ViewGroup.LayoutParams> params = top ? state.topParams : state.bottomParams;
        if (bar != null) {
            try {
                bar.removeAllViews();
            } catch (Throwable ignored) {
            }
        }
        if (!(nativeBar instanceof ViewGroup)) {
            children.clear();
            params.clear();
            return;
        }
        ViewGroup group = (ViewGroup) nativeBar;
        if (group.getChildCount() > 0) {
            children.clear();
            params.clear();
            return;
        }
        for (int i = 0; i < children.size(); i++) {
            View child = children.get(i);
            ViewGroup.LayoutParams lp = params.get(i);
            try {
                detachFromParent(child);
                GlassPalette.clearTint(child);
                restoreBuiltInDivider(child);
                if (lp != null) {
                    child.setLayoutParams(lp);
                }
                group.addView(child);
            } catch (Throwable ignored) {
            }
        }
        children.clear();
        params.clear();
    }

    private static GlassBar findRimTarget(State state) {
        if (containsEditText(state.topBar, 5)) {
            return state.topBar;
        }
        if (containsEditText(state.bottomBar, 5)) {
            return state.bottomBar;
        }
        if (state.topBar.getChildCount() > 0) {
            return state.topBar;
        }
        if (state.bottomBar.getChildCount() > 0) {
            return state.bottomBar;
        }
        return null;
    }

    private static boolean containsEditText(View view, int depth) {
        if (view instanceof EditText) {
            return true;
        }
        if (depth <= 0 || !(view instanceof ViewGroup)) {
            return false;
        }
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (containsEditText(group.getChildAt(i), depth - 1)) {
                return true;
            }
        }
        return false;
    }

    private static void installProgressHook(final State state) {
        final ProgressBar bar = state.progressBar.get();
        if (bar == null) {
            return;
        }
        try {
            state.progressUnhook =
                    XposedHelpers.findAndHookMethod(
                            ProgressBar.class,
                            "setProgress",
                            int.class,
                            new XC_MethodHook() {
                                @Override
                                protected void afterHookedMethod(MethodHookParam param) {
                                    if (param.thisObject != bar) {
                                        return;
                                    }
                                    try {
                                        if (bar.getVisibility() != View.GONE) {
                                            bar.setVisibility(View.GONE);
                                        }
                                        int max = bar.getMax();
                                        float ratio =
                                                max > 0
                                                        ? (float) bar.getProgress() / (float) max
                                                        : 0f;
                                        onLoadProgress(state, ratio);
                                    } catch (Throwable ignored) {
                                    }
                                }
                            });
        } catch (Throwable t) {
            LogUtils.log("[BetterVia][Glass] 进度 hook 失败: " + t);
        }
        int max = bar.getMax();
        float ratio = max > 0 ? (float) bar.getProgress() / (float) max : 0f;
        if (ratio > 0f && ratio < 0.999f) {
            state.loadRatio = ratio;
            if (state.rimBar != null) {
                state.rimBar.setLoadProgress(ratio);
            }
            if (bar.getVisibility() != View.GONE) {
                bar.setVisibility(View.GONE);
            }
        }
    }

    private static void onLoadProgress(State state, float ratio) {
        state.loadRatio = GlassMetrics.clamp(ratio, 0f, 1f);
        GlassBar bar = state.rimBar;
        if (bar == null) {
            refreshRimTarget(state);
            bar = state.rimBar;
        }
        if (bar == null) {
            return;
        }
        bar.setLoadProgress(state.loadRatio);
    }

    private static void refreshRimTarget(State state) {
        GlassBar target = findRimTarget(state);
        if (target == state.rimBar) {
            return;
        }
        if (state.rimBar != null) {
            state.rimBar.hideLoadProgress();
        }
        state.rimBar = target;
        if (target != null && state.loadRatio > 0f) {
            target.setLoadProgress(state.loadRatio);
        }
    }

    private static void releaseProgressHook(State state) {
        if (state.progressUnhook != null) {
            try {
                state.progressUnhook.unhook();
            } catch (Throwable ignored) {
            }
            state.progressUnhook = null;
        }
        state.loadRatio = 0f;
        if (state.topBar != null) {
            state.topBar.hideLoadProgress();
        }
        if (state.bottomBar != null) {
            state.bottomBar.hideLoadProgress();
        }
        state.rimBar = null;
        ProgressBar bar = state.progressBar.get();
        if (bar != null) {
            int max = bar.getMax();
            int value = bar.getProgress();
            if (value > 0 && value < max) {
                bar.setVisibility(View.VISIBLE);
            }
        }
    }

    private static int childCount(View view) {
        return view instanceof ViewGroup ? ((ViewGroup) view).getChildCount() : 0;
    }
}
