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
import java.util.ArrayList;
import java.util.List;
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
        View list = findRecycler(root, 6);
        EditText edit = list == null ? null : findInlineEdit(root, list, root, 6);
        if (list == null || edit == null) {
            LogUtils.log(TAG + " 搜索页结构不符，跳过: list=" + typeOf(list) + " edit=" + typeOf(edit));
            return;
        }
        View row = findRowContainer(root, edit, list);
        if (!(row instanceof ViewGroup) || row == root) {
            LogUtils.log(TAG + " 搜索页结构不符，跳过: row=" + typeOf(row));
            return;
        }
        ViewGroup panel = row.getParent() instanceof ViewGroup ? (ViewGroup) row.getParent() : null;
        if (panel == null) {
            return;
        }
        boolean nested = panel != root;
        boolean anchorTop = false;
        if (nested) {
            ViewGroup.LayoutParams panelLp = panel.getLayoutParams();
            if (panelLp instanceof FrameLayout.LayoutParams) {
                int vg =
                        ((FrameLayout.LayoutParams) panelLp).gravity
                                & Gravity.VERTICAL_GRAVITY_MASK;
                anchorTop = vg == Gravity.TOP;
            }
        }
        Context ctx = row.getContext();
        if (ctx == null) {
            return;
        }
        List<View> nativeChildren = null;
        List<ViewGroup.LayoutParams> nativeParams = null;
        View extraEdit = null;
        if (nested) {
            nativeChildren = new ArrayList<View>();
            nativeParams = new ArrayList<ViewGroup.LayoutParams>();
            for (int i = 0; i < panel.getChildCount(); i++) {
                View child = panel.getChildAt(i);
                nativeChildren.add(child);
                nativeParams.add(child.getLayoutParams());
                if (child instanceof EditText && child != row) {
                    extraEdit = child;
                }
            }
        }

        if (!nested) {
            detach(list);
            detach(row);
        }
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
        if (nested) {
            for (int i = 0; i < nativeChildren.size(); i++) {
                View child = nativeChildren.get(i);
                detach(child);
                column.addView(child, columnParamsFor(nativeParams.get(i)));
            }
        } else {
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
        }
        FrameLayout.LayoutParams columnParams =
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.WRAP_CONTENT);
        columnParams.gravity = Gravity.CENTER_VERTICAL;
        card.addView(column, columnParams);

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
                        lightScrim,
                        anchorTop,
                        extraEdit);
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
        LogUtils.log(
                TAG
                        + " 搜索栏已卡片化: row="
                        + typeOf(row)
                        + " list="
                        + typeOf(list)
                        + " nested="
                        + nested
                        + " top="
                        + anchorTop
                        + " extraEdit="
                        + typeOf(extraEdit));
    }

    private static View findRowContainer(ViewGroup root, View edit, View list) {
        View child = edit;
        View cur = edit;
        while (cur != null) {
            View parent = cur.getParent() instanceof View ? (View) cur.getParent() : null;
            if (parent == null || parent == root) {
                break;
            }
            if (parent instanceof ViewGroup && containsView((ViewGroup) parent, list)) {
                break;
            }
            child = parent;
            cur = parent;
        }
        return child;
    }

    private static EditText findInlineEdit(ViewGroup group, View list, ViewGroup root, int depth) {
        if (depth < 0) {
            return null;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == list) {
                continue;
            }
            if (child instanceof EditText) {
                View row = findRowContainer(root, child, list);
                if (row instanceof ViewGroup && row != child) {
                    return (EditText) child;
                }
            }
            if (child instanceof ViewGroup) {
                EditText found = findInlineEdit((ViewGroup) child, list, root, depth - 1);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static boolean containsView(ViewGroup group, View target) {
        if (group == null || target == null) {
            return false;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child == target) {
                return true;
            }
            if (child instanceof ViewGroup && containsView((ViewGroup) child, target)) {
                return true;
            }
        }
        return false;
    }

    private static LinearLayout.LayoutParams columnParamsFor(ViewGroup.LayoutParams raw) {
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
        lp.width = ViewGroup.LayoutParams.MATCH_PARENT;
        return lp;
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
