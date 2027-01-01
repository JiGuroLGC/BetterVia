package glass;

import android.animation.Animator;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

import mapping.ViaClassMapping;
import mapping.ViaClassMapping.ClassMethodKey;

import utils.LogUtils;

import java.util.WeakHashMap;

public final class GlassPanelStyler {

    private static final String TAG = "[BetterVia][Glass]";
    private static final float GAP_DP = 8f;
    private static final float INNER_DP = 6f;
    private static final int TAG_HOST = 0x7F0F0003;
    private static final int TAG_RETRY = 0x7F0F0006;
    private static final String RECYCLER = "androidx.recyclerview.widget.RecyclerView";

    private static boolean sInstalled;

    private static final WeakHashMap<Object, PanelEntry> sEntries =
            new WeakHashMap<Object, PanelEntry>();

    private static final WeakHashMap<View, Boolean> sContainers = new WeakHashMap<View, Boolean>();

    static boolean hasVisiblePanel() {
        synchronized (sContainers) {
            java.util.Iterator<View> it = sContainers.keySet().iterator();
            while (it.hasNext()) {
                View container = it.next();
                if (container == null) {
                    it.remove();
                } else if (container.isShown()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static void trackPanelContainer(final ViewGroup container) {
        synchronized (sContainers) {
            sContainers.put(container, Boolean.TRUE);
        }
        container.addOnAttachStateChangeListener(
                new View.OnAttachStateChangeListener() {
                    @Override
                    public void onViewAttachedToWindow(View v) {
                        v.bringToFront();
                        v.post(
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        container.bringToFront();
                                    }
                                });
                    }

                    @Override
                    public void onViewDetachedFromWindow(View v) {}
                });
        container.post(
                new Runnable() {
                    @Override
                    public void run() {
                        container.bringToFront();
                    }
                });
    }

    private static final class PanelEntry {
        final GlassBar card;
        final boolean anchorTop;

        PanelEntry(GlassBar card, boolean anchorTop) {
            this.card = card;
            this.anchorTop = anchorTop;
        }
    }

    private GlassPanelStyler() {}

    public static void install(Context ctx) {
        if (sInstalled || ctx == null) {
            return;
        }
        final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        String className = ViaClassMapping.getClassName(ClassMethodKey.GLASS_PANEL_CREATE, app);
        String methodName = ViaClassMapping.getMethodName(ClassMethodKey.GLASS_PANEL_CREATE, app);
        if (className == null
                || className.length() == 0
                || methodName == null
                || methodName.length() == 0) {
            LogUtils.log(TAG + " 面板映射为空，跳过");
            return;
        }
        try {
            Class<?> clazz = XposedHelpers.findClass(className, app.getClassLoader());
            XposedHelpers.findAndHookMethod(
                    clazz,
                    methodName,
                    LayoutInflater.class,
                    ViewGroup.class,
                    Bundle.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                if (param.getResult() instanceof ViewGroup) {
                                    final ViewGroup container = (ViewGroup) param.getResult();
                                    trackPanelContainer(container);
                                    style(app, container, param.thisObject);
                                }
                            } catch (Throwable t) {
                                LogUtils.log(TAG + " 面板样式失败: " + t);
                            }
                        }
                    });
            installAnimatorHook(clazz, app);
            sInstalled = true;
            LogUtils.log(TAG + " 面板已接管: " + className + "#" + methodName);
        } catch (Throwable t) {
            LogUtils.log(TAG + " 面板 Hook 失败: " + t);
        }
    }

    private static void installAnimatorHook(Class<?> clazz, final Context app) {
        String animMethod = ViaClassMapping.getMethodName(ClassMethodKey.GLASS_PANEL_ANIM, app);
        if (animMethod == null || animMethod.isEmpty()) {
            return;
        }
        try {
            XposedHelpers.findAndHookMethod(
                    clazz,
                    animMethod,
                    int.class,
                    boolean.class,
                    int.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            PanelEntry entry;
                            synchronized (sEntries) {
                                entry = sEntries.get(param.thisObject);
                            }
                            if (entry == null) {
                                return;
                            }
                            boolean enter = ((Boolean) param.args[1]).booleanValue();
                            if (enter) {
                                param.setResult(new android.animation.AnimatorSet());
                                return;
                            }
                            Animator animator =
                                    GlassAnimator.panelAnimator(
                                            entry.card,
                                            entry.anchorTop,
                                            GlassAnimator.panelSpec(app),
                                            false);
                            LogUtils.log(
                                    TAG
                                            + " 面板收回动画: w="
                                            + entry.card.getWidth()
                                            + " h="
                                            + entry.card.getHeight()
                                            + " top="
                                            + entry.anchorTop
                                            + " anim="
                                            + (animator != null));
                            param.setResult(animator);
                        }
                    });
        } catch (Throwable t) {
            LogUtils.log(TAG + " 面板动画 Hook 失败: " + t);
        }
    }

    private static void style(Context app, ViewGroup container, Object fragment) {
        if (!GlassPrefs.isEnabled(app)) {
            return;
        }
        if (container.getChildCount() != 1) {
            return;
        }
        View panel = container.getChildAt(0);
        LogUtils.log(
                TAG
                        + " 面板检查: 子视图数="
                        + container.getChildCount()
                        + " 首个子视图="
                        + (panel == null ? "null" : panel.getClass().getSimpleName()));
        if (!(panel instanceof ViewGroup) || panel.getTag(TAG_HOST) != null) {
            return;
        }
        ViewGroup panelGroup = (ViewGroup) panel;
        if (!RECYCLER.equals(panelGroup.getClass().getName()) && !hasRecycler(panelGroup, 4)) {
            return;
        }
        Context ctx = panel.getContext();
        if (ctx == null) {
            return;
        }

        ViewGroup.LayoutParams raw = panel.getLayoutParams();
        FrameLayout.LayoutParams old =
                raw instanceof FrameLayout.LayoutParams ? (FrameLayout.LayoutParams) raw : null;
        if (old == null) {
            return;
        }
        int verticalGravity = old.gravity & Gravity.VERTICAL_GRAVITY_MASK;
        boolean panelTop = verticalGravity == Gravity.TOP;
        boolean panelBottom = verticalGravity == Gravity.BOTTOM;
        if (!panelTop && !panelBottom) {
            return;
        }
        View bar = panelTop ? GlassUI.topBar() : GlassUI.bottomBar();
        if (bar == null || bar.getWidth() <= 0) {
            retryLater(app, container, fragment);
            return;
        }
        int[] barXY = new int[2];
        bar.getLocationOnScreen(barXY);
        int marginPx = GlassMetrics.dp(ctx, GlassPrefs.side(ctx));
        int gapPx = GlassMetrics.dp(ctx, GAP_DP);
        int maxWidth = ctx.getResources().getDisplayMetrics().widthPixels - marginPx * 2;
        int widthPx = GlassMetrics.dp(ctx, GlassPrefs.menuWidth(ctx));
        if (widthPx <= 0) {
            widthPx = bar.getWidth();
        }
        if (widthPx > maxWidth) {
            widthPx = maxWidth;
        }
        if (widthPx <= 0) {
            return;
        }
        int available =
                panelTop
                        ? ctx.getResources().getDisplayMetrics().heightPixels
                                - (barXY[1] + bar.getHeight())
                                - gapPx
                                - marginPx
                        : barXY[1] - gapPx - marginPx;
        int heightPx = GlassMetrics.dp(ctx, GlassPrefs.menuHeight(ctx));
        if (heightPx <= 0) {
            heightPx =
                    old.height > 0
                            ? old.height
                            : (old.height == FrameLayout.LayoutParams.MATCH_PARENT
                                    ? available
                                    : FrameLayout.LayoutParams.WRAP_CONTENT);
        }
        if (available > 0 && heightPx > available) {
            heightPx = available;
        }
        if (heightPx <= 0) {
            heightPx = FrameLayout.LayoutParams.WRAP_CONTENT;
        }

        GlassBar card =
                new GlassBar(
                        ctx,
                        GlassMetrics.dp(ctx, GlassPrefs.radius(ctx)),
                        GlassPath.curvature(GlassPrefs.curve(ctx)));
        boolean unify = GlassPrefs.followTransparent(ctx);
        card.setSurfaceColor(
                unify
                        ? GlassPalette.surfaceOpaque(ctx)
                        : GlassPalette.alpha(GlassPalette.surface(ctx), GlassPrefs.opacity(ctx)));
        card.setBlurShadow(
                GlassMetrics.dp(ctx, GlassPrefs.shadowBottomSize(ctx)),
                GlassPrefs.shadowBottomDensity(ctx));
        int inner = GlassMetrics.dp(ctx, INNER_DP);
        card.setPadding(inner, inner, inner, inner);

        container.removeView(panel);
        if (unify) {
            panel.setBackgroundColor(GlassPalette.surfaceOpaque(ctx));
        } else {
            panel.setBackground(null);
        }
        int childHeight =
                heightPx > 0
                        ? FrameLayout.LayoutParams.MATCH_PARENT
                        : FrameLayout.LayoutParams.WRAP_CONTENT;
        if (heightPx > 0) {
            GlassCardHost.weightRecycler(panelGroup, 4);
        }
        card.addView(
                panel,
                new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, childHeight));
        final ViewGroup tintRoot = panelGroup;
        final int tintInk = GlassPalette.ink(ctx);
        final int tintHint = GlassPalette.hint(ctx);
        GlassPalette.tint(tintRoot, tintInk, tintHint);
        tintRoot.post(
                new Runnable() {
                    @Override
                    public void run() {
                        GlassPalette.tint(tintRoot, tintInk, tintHint);
                    }
                });

        GlassCardHost host =
                new GlassCardHost(
                        ctx,
                        card,
                        bar,
                        gapPx,
                        marginPx,
                        null,
                        false,
                        panelTop,
                        GlassAnimator.panelSpec(ctx));
        if (fragment != null) {
            synchronized (sEntries) {
                sEntries.put(fragment, new PanelEntry(card, panelTop));
            }
        }
        host.setTag(TAG_HOST, Boolean.TRUE);
        host.addView(
                card,
                new FrameLayout.LayoutParams(
                        widthPx, heightPx > 0 ? heightPx : FrameLayout.LayoutParams.WRAP_CONTENT));
        container.removeAllViews();
        container.setClipChildren(false);
        container.addView(
                host,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT));
        LogUtils.log(TAG + " 面板已卡片化: w=" + widthPx + " h=" + heightPx + " top=" + panelTop);
    }

    private static void retryLater(
            final Context app, final ViewGroup container, final Object fragment) {
        if (container.getTag(TAG_RETRY) != null) {
            return;
        }
        container.setTag(TAG_RETRY, Boolean.TRUE);
        container.post(
                new Runnable() {
                    @Override
                    public void run() {
                        if (container.isAttachedToWindow()) {
                            style(app, container, fragment);
                        }
                    }
                });
    }

    private static boolean hasRecycler(ViewGroup group, int depth) {
        if (depth <= 0) {
            return false;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (RECYCLER.equals(child.getClass().getName())) {
                return true;
            }
            if (child instanceof ViewGroup && hasRecycler((ViewGroup) child, depth - 1)) {
                return true;
            }
        }
        return false;
    }
}
