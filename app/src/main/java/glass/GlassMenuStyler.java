package glass;


import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;

import mapping.ViaClassMapping;
import mapping.ViaClassMapping.ClassMethodKey;

import ui.ViaSystemUi;

import utils.ActivityUtils;
import utils.LogUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Member;
import java.util.WeakHashMap;

public final class GlassMenuStyler {

    private static final String TAG = "[BetterVia][Glass]";
    private static final float GAP_DP = 8f;
    private static final float INNER_DP = 6f;
    private static final int TAG_HOST = 0x7F0F0002;

    private static boolean sInstalled;
    private static final WeakHashMap<Dialog, GlassCardHost> sHosts =
            new WeakHashMap<Dialog, GlassCardHost>();
    private static XC_MethodHook.Unhook sDismissHook;

    private GlassMenuStyler() {}

    public static void install(Context ctx) {
        if (sInstalled || ctx == null) {
            return;
        }
        final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        final String className = ViaClassMapping.getClassName(ClassMethodKey.GLASS_MENU_START, app);
        final String methodName =
                ViaClassMapping.getMethodName(ClassMethodKey.GLASS_MENU_START, app);
        if (className == null
                || className.length() == 0
                || methodName == null
                || methodName.length() == 0) {
            LogUtils.log(TAG + " 菜单映射为空，跳过");
            return;
        }
        try {
            Class<?> clazz = XposedHelpers.findClass(className, app.getClassLoader());
            XposedHelpers.findAndHookMethod(
                    clazz,
                    methodName,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                style(app, param.thisObject);
                            } catch (Throwable t) {
                                LogUtils.log(TAG + " 菜单样式失败: " + t);
                            }
                        }
                    });
            syncDismissHook(app);
            sInstalled = true;
            LogUtils.log(TAG + " 菜单已接管: " + className + "#" + methodName);
        } catch (Throwable t) {
            LogUtils.log(TAG + " 菜单 Hook 失败: " + t);
        }
    }

    static void syncDismissHook(Context ctx) {
        if (GlassPrefs.isEnabled(ctx)) {
            installDismissHook();
        } else {
            uninstallDismissHook();
        }
    }

    private static void installDismissHook() {
        if (sDismissHook != null) {
            return;
        }
        try {
            sDismissHook =
                    XposedHelpers.findAndHookMethod(
                            Dialog.class,
                            "dismiss",
                            new XC_MethodHook() {
                                @Override
                                protected void beforeHookedMethod(MethodHookParam param) {
                                    final Dialog dialog = (Dialog) param.thisObject;
                                    final GlassCardHost host;
                                    synchronized (sHosts) {
                                        host = sHosts.remove(dialog);
                                    }
                                    if (host == null) {
                                        return;
                                    }
                                    final Member method = param.method;
                                    final Object[] args = param.args;
                                    param.setResult(null);
                                    host.animateOut(
                                            new Runnable() {
                                                @Override
                                                public void run() {
                                                    try {
                                                        XposedBridge.invokeOriginalMethod(
                                                                method, dialog, args);
                                                    } catch (Throwable t) {
                                                        LogUtils.log(TAG + " 菜单关闭失败: " + t);
                                                        try {
                                                            dialog.dismiss();
                                                        } catch (Throwable ignored) {
                                                        }
                                                    }
                                                }
                                            });
                                }
                            });
        } catch (Throwable t) {
            LogUtils.log(TAG + " 菜单收回 Hook 失败: " + t);
        }
    }

    private static void uninstallDismissHook() {
        if (sDismissHook != null) {
            try {
                sDismissHook.unhook();
            } catch (Throwable ignored) {
            }
            sDismissHook = null;
        }
    }

    private static void style(Context app, Object fragment) {
        if (!GlassPrefs.isEnabled(app)) {
            return;
        }
        Dialog dialog = findDialog(fragment);
        if (dialog == null) {
            return;
        }
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        View decor = window.getDecorView();
        if (decor == null) {
            return;
        }
        View found = decor.findViewById(android.R.id.content);
        if (!(found instanceof ViewGroup)) {
            return;
        }
        ViewGroup content = (ViewGroup) found;
        if (content.getChildCount() == 0) {
            return;
        }
        View menu = content.getChildAt(0);
        if (menu.getTag(TAG_HOST) != null) {
            applyWindowLayout(window, isFullscreen(menu.getContext()));
            content.setClipChildren(false);
            return;
        }
        View bar = GlassUI.menuAnchor();
        if (bar == null || bar.getWidth() <= 0) {
            LogUtils.log(TAG + " 菜单跳过：锚点未就绪 bar=" + (bar == null ? "null" : bar.getWidth()));
            return;
        }
        boolean anchorTop = GlassUI.isTopBar(bar);
        if (!(menu instanceof ViewGroup)) {
            LogUtils.log(TAG + " 菜单跳过：内容不是容器 " + menu.getClass().getSimpleName());
            return;
        }
        if (!hasRecycler((ViewGroup) menu, 4)) {
            LogUtils.log(TAG + " 菜单跳过：内容里没有列表 " + menu.getClass().getSimpleName());
            return;
        }
        Context ctx = menu.getContext();
        if (ctx == null) {
            return;
        }

        int marginPx = GlassMetrics.dp(ctx, GlassPrefs.side(ctx));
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
        int heightPx = GlassMetrics.dp(ctx, GlassPrefs.menuHeight(ctx));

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

        ViewGroup oldParent = (ViewGroup) menu.getParent();
        oldParent.removeView(menu);
        menu.setBackground(null);
        int childHeight =
                heightPx > 0
                        ? FrameLayout.LayoutParams.MATCH_PARENT
                        : FrameLayout.LayoutParams.WRAP_CONTENT;
        if (heightPx > 0) {
            GlassCardHost.weightRecycler((ViewGroup) menu, 4);
        }
        card.addView(
                menu,
                new FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, childHeight));
        final View tintRoot = menu;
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
                        GlassMetrics.dp(ctx, GAP_DP),
                        marginPx,
                        dialog,
                        true,
                        anchorTop,
                        GlassAnimator.menuSpec(ctx));
        synchronized (sHosts) {
            sHosts.put(dialog, host);
        }
        host.setTag(TAG_HOST, Boolean.TRUE);
        host.addView(
                card,
                new FrameLayout.LayoutParams(
                        widthPx, heightPx > 0 ? heightPx : FrameLayout.LayoutParams.WRAP_CONTENT));
        content.removeAllViews();
        content.setClipChildren(false);
        content.addView(
                host,
                new FrameLayout.LayoutParams(
                        FrameLayout.LayoutParams.MATCH_PARENT,
                        FrameLayout.LayoutParams.MATCH_PARENT));

        applyWindowLayout(window, isFullscreen(ctx));
        LogUtils.log(
                TAG
                        + " 菜单已卡片化: w="
                        + widthPx
                        + " barTop="
                        + bar.getTop()
                        + " anchorTop="
                        + anchorTop);
    }

    private static boolean isFullscreen(Context ctx) {
        try {
            Activity act = ActivityUtils.findActivity(ctx);
            if (act == null) {
                act = ActivityUtils.getActivityFrom(ctx);
            }
            return act != null && ViaSystemUi.isFullscreenByViaAppFlag(act);
        } catch (Throwable t) {
            return false;
        }
    }

    private static void applyWindowLayout(Window window, boolean fullscreen) {
        window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        window.setDimAmount(0f);
        WindowManager.LayoutParams lp = window.getAttributes();
        lp.gravity = Gravity.TOP | Gravity.START;
        lp.width = WindowManager.LayoutParams.MATCH_PARENT;
        lp.height = WindowManager.LayoutParams.MATCH_PARENT;
        lp.x = 0;
        lp.y = 0;
        lp.windowAnimations = 0;
        if (fullscreen) {
            lp.flags |= WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN;
            if (Build.VERSION.SDK_INT >= 30) {
                lp.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS;
                lp.setFitInsetsTypes(0);
            } else if (Build.VERSION.SDK_INT >= 28) {
                lp.layoutInDisplayCutoutMode =
                        WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            }
        }
        window.setAttributes(lp);
    }

    private static boolean hasRecycler(ViewGroup group, int depth) {
        if (depth <= 0) {
            return false;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child.getClass().getName().equals("androidx.recyclerview.widget.RecyclerView")) {
                return true;
            }
            if (child instanceof ViewGroup && hasRecycler((ViewGroup) child, depth - 1)) {
                return true;
            }
        }
        return false;
    }

    private static Dialog findDialog(Object fragment) {
        Class<?> c = fragment.getClass();
        while (c != null && c != Object.class) {
            Field[] fields = c.getDeclaredFields();
            for (int i = 0; i < fields.length; i++) {
                Field field = fields[i];
                if (!Dialog.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(fragment);
                    if (value instanceof Dialog) {
                        return (Dialog) value;
                    }
                } catch (Throwable ignored) {
                }
            }
            c = c.getSuperclass();
        }
        return null;
    }
}
