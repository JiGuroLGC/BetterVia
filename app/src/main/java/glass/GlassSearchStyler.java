package glass;

import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

import mapping.ViaClassMapping;
import mapping.ViaClassMapping.ClassMethodKey;

import utils.LogUtils;

import java.lang.ref.WeakReference;
import java.util.WeakHashMap;

public final class GlassSearchStyler {

    private static final String TAG = "[BetterVia][Glass]";
    private static final String RECYCLER = "androidx.recyclerview.widget.RecyclerView";
    private static final int TAG_HOST = 0x7F0F0004;
    private static final float INNER_DP = 6f;

    private static boolean sInstalled;
    private static final WeakHashMap<View, GlassSearchHost> sRoots =
            new WeakHashMap<View, GlassSearchHost>();
    private static WeakReference<GlassSearchHost> sActiveHost;
    private static boolean sCloseHookInstalled;
    private static XC_MethodHook.Unhook sCloseHook;

    private GlassSearchStyler() {}

    public static void install(Context ctx) {
        if (sInstalled || ctx == null) {
            return;
        }
        final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        String className = ViaClassMapping.getClassName(ClassMethodKey.GLASS_SEARCH_CREATE, app);
        String methodName = ViaClassMapping.getMethodName(ClassMethodKey.GLASS_SEARCH_CREATE, app);
        if (className == null
                || className.length() == 0
                || methodName == null
                || methodName.length() == 0) {
            LogUtils.log(TAG + " 搜索页映射为空，跳过");
            return;
        }
        try {
            Class<?> clazz = XposedHelpers.findClass(className, app.getClassLoader());
            XposedHelpers.findAndHookMethod(
                    clazz,
                    methodName,
                    View.class,
                    Bundle.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                if (param.args[0] instanceof ViewGroup) {
                                    style(app, (ViewGroup) param.args[0]);
                                }
                            } catch (Throwable t) {
                                LogUtils.log(TAG + " 搜索栏样式失败: " + t);
                            }
                        }
                    });
            syncCloseHook(app);
            sInstalled = true;
            LogUtils.log(TAG + " 搜索栏已接管: " + className + "#" + methodName);
        } catch (Throwable t) {
            LogUtils.log(TAG + " 搜索栏 Hook 失败: " + t);
        }
    }

    static void syncCloseHook(Context ctx) {
        if (GlassPrefs.isEnabled(ctx)) {
            installCloseHook();
        } else {
            uninstallCloseHook();
        }
    }

    private static void installCloseHook() {
        if (sCloseHookInstalled) {
            return;
        }
        try {
            sCloseHook =
                    XposedHelpers.findAndHookMethod(
                            ViewGroup.class,
                            "removeView",
                            View.class,
                            new XC_MethodHook() {
                                @Override
                                protected void beforeHookedMethod(MethodHookParam param) {
                                    if (sRoots.isEmpty()) {
                                        return;
                                    }
                                    GlassSearchHost host;
                                    synchronized (sRoots) {
                                        host = sRoots.remove(param.args[0]);
                                    }
                                    if (host == null) {
                                        return;
                                    }
                                    try {
                                        host.startExitBeforeClose();
                                    } catch (Throwable t) {
                                        LogUtils.log(TAG + " 搜索收回失败: " + t);
                                    }
                                }
                            });
            sCloseHookInstalled = true;
        } catch (Throwable t) {
            LogUtils.log(TAG + " 搜索收回 Hook 失败: " + t);
        }
    }

    private static void uninstallCloseHook() {
        if (sCloseHook != null) {
            try {
                sCloseHook.unhook();
            } catch (Throwable ignored) {
            }
            sCloseHook = null;
        }
        sCloseHookInstalled = false;
    }

    private static void style(Context app, ViewGroup root) {
        if (!GlassPrefs.isEnabled(app)) {
            return;
        }
        GlassSearchHost.dismissExiting();
        Object tag = root.getTag(TAG_HOST);
        if (tag != null) {
            if (root.getChildCount() > 0 && root.getChildAt(0) instanceof GlassSearchHost) {
                return;
            }
            root.setTag(TAG_HOST, null);
        }
        if (root.getClass().getName().startsWith("mark.via.floating.")) {
            return;
        }
        View row = findRow(root);
        View list = findRecycler(root, 4);
        if (row == null || list == null || isInside(list, row)) {
            LogUtils.log(TAG + " 搜索页结构不符，跳过: row=" + typeOf(row) + " list=" + typeOf(list));
            return;
        }
        Context ctx = row.getContext();
        if (ctx == null) {
            return;
        }

        detach(list);
        detach(row);
        root.setBackground(null);
        list.setBackground(null);
        list.setPadding(0, 0, 0, 0);
        row.setBackground(null);
        row.setPadding(0, 0, 0, 0);
        list.setFocusable(false);
        list.setFocusableInTouchMode(false);

        GlassBar card =
                new GlassBar(
                        ctx,
                        GlassMetrics.dp(ctx, GlassPrefs.radius(ctx)),
                        GlassPath.curvature(GlassPrefs.curve(ctx)));
        card.setSurfaceColor(
                GlassPalette.alpha(GlassPalette.surface(ctx), GlassPrefs.opacity(ctx)));
        card.setBlurShadow(
                GlassMetrics.dp(ctx, GlassPrefs.shadowBottomSize(ctx)),
                GlassPrefs.shadowBottomDensity(ctx));
        int inner = GlassMetrics.dp(ctx, INNER_DP);
        card.setPadding(inner, inner, inner, inner);
        card.setClickable(true);
        card.setFocusable(false);
        card.setFocusableInTouchMode(false);

        LinearLayout column = new LinearLayout(ctx);
        column.setOrientation(LinearLayout.VERTICAL);
        column.addView(
                list,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
        column.addView(
                row,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
        FrameLayout.LayoutParams columnParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT);
        columnParams.gravity = Gravity.CENTER_VERTICAL;
        card.addView(column, columnParams);

        EditText edit = findEditText((ViewGroup) row, 3);
        int surface = GlassPalette.surface(ctx);
        int ink = GlassPalette.ink(ctx);
        GlassPalette.tint(column, ink, GlassPalette.hint(ctx));
        boolean lightScrim = GlassPalette.isLight(surface);
        GlassSearchHost host =
                new GlassSearchHost(
                        ctx,
                        card,
                        row,
                        edit,
                        list instanceof ViewGroup ? (ViewGroup) list : null,
                        GlassMetrics.dp(ctx, GlassPrefs.side(ctx)),
                        GlassMetrics.dp(ctx, GlassPrefs.gap(ctx)),
                        lightScrim);
        host.addView(
                card,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT));
        GlassSearchHost previous = sActiveHost == null ? null : sActiveHost.get();
        if (previous != null && previous != host) {
            previous.hideForCover();
        }
        sActiveHost = new WeakReference<GlassSearchHost>(host);
        synchronized (sRoots) {
            sRoots.put(root, host);
        }
        root.setTag(TAG_HOST, Boolean.TRUE);
        root.removeAllViews();
        root.setClipChildren(false);
        root.addView(
                host,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT));
        LogUtils.log(TAG + " 搜索栏已卡片化: row=" + typeOf(row) + " list=" + typeOf(list));
    }

    private static View findRow(ViewGroup root) {
        for (int i = 0; i < root.getChildCount(); i++) {
            View child = root.getChildAt(i);
            if (RECYCLER.equals(child.getClass().getName())) {
                continue;
            }
            if (child instanceof ViewGroup && findEditText((ViewGroup) child, 3) != null) {
                return child;
            }
        }
        return null;
    }

    private static EditText findEditText(ViewGroup group, int depth) {
        if (depth < 0) {
            return null;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof EditText) {
                return (EditText) child;
            }
            if (child instanceof ViewGroup) {
                EditText found = findEditText((ViewGroup) child, depth - 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static View findRecycler(ViewGroup group, int depth) {
        if (depth < 0) {
            return null;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (RECYCLER.equals(child.getClass().getName())) {
                return child;
            }
            if (child instanceof ViewGroup) {
                View found = findRecycler((ViewGroup) child, depth - 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static void detach(View view) {
        View parent = view.getParent() instanceof View ? (View) view.getParent() : null;
        if (parent instanceof ViewGroup) {
            try {
                ((ViewGroup) parent).removeView(view);
            } catch (Throwable ignored) {
            }
        }
    }

    private static boolean isInside(View child, View ancestor) {
        View parent = child.getParent() instanceof View ? (View) child.getParent() : null;
        while (parent != null) {
            if (parent == ancestor) {
                return true;
            }
            parent = parent.getParent() instanceof View ? (View) parent.getParent() : null;
        }
        return false;
    }

    private static String typeOf(View view) {
        return view == null ? "null" : view.getClass().getSimpleName();
    }
}
