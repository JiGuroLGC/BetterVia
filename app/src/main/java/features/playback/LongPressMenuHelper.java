package features.playback;

import android.app.Dialog;
import android.content.Context;
import android.os.Build;
import android.view.*;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

import mapping.ViaClassMapping;

import utils.DimenUtils;
import utils.LogUtils;
import utils.PrefsUtils;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

public class LongPressMenuHelper {

    public static final String KEY_ENABLE = "long_press_menu_down";

    private static final float GAP_DP = 8f;
    private static final float EDGE_DP = 4f;

    private static boolean sInitialized = false;

    private static final ThreadLocal<Integer> sAnchorDepth = new ThreadLocal<Integer>();

    private static final Map<Class<?>, Field> sDialogFieldCache = new HashMap<Class<?>, Field>();

    private LongPressMenuHelper() {}

    public static void init(final Context ctx, final ClassLoader cl) {
        if (sInitialized) {
            return;
        }
        sInitialized = true;
        installHook(ctx, cl);
    }

    private static void installHook(final Context ctx, final ClassLoader cl) {
        final String className =
                ViaClassMapping.getClassName(
                        ViaClassMapping.ClassMethodKey.LONG_PRESS_MENU_SHOW_AT, ctx);
        final String methodName =
                ViaClassMapping.getMethodName(
                        ViaClassMapping.ClassMethodKey.LONG_PRESS_MENU_SHOW_AT, ctx);
        if (className == null
                || className.isEmpty()
                || methodName == null
                || methodName.isEmpty()) {
            LogUtils.log("[BetterVia] 长按菜单：类名/方法名未就绪，跳过 Hook");
            return;
        }
        final XC_MethodHook showAtHook =
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        try {
                            if (isAnchoredCall()) {
                                return;
                            }
                            if (!PrefsUtils.getPrefBoolean(ctx, KEY_ENABLE, false)) {
                                return;
                            }
                            Integer fingerY = (Integer) param.args[1];
                            if (fingerY == null) {
                                return;
                            }
                            applyAtPoint(ctx, param.thisObject, fingerY);
                        } catch (Throwable t) {
                            LogUtils.log("[BetterVia] 长按菜单定位失败: " + t);
                        }
                    }
                };
        boolean installed = false;
        try {
            XposedHelpers.findAndHookMethod(
                    className,
                    cl,
                    methodName,
                    int.class,
                    int.class,
                    boolean.class,
                    int.class,
                    showAtHook);
            installed = true;
            LogUtils.log(
                    "[BetterVia] 长按菜单 Hook 已挂载: "
                            + className
                            + "."
                            + methodName
                            + "(int,int,boolean,int)");
        } catch (Throwable ignored) {
        }
        if (!installed) {
            try {
                XposedHelpers.findAndHookMethod(
                        className, cl, methodName, int.class, int.class, showAtHook);
                LogUtils.log(
                        "[BetterVia] 长按菜单 Hook 已挂载: " + className + "." + methodName + "(int,int)");
            } catch (Throwable t) {
                LogUtils.log("[BetterVia] 长按菜单 Hook 挂载失败: " + t);
                return;
            }
        }
        flagAnchorCalls(
                ctx,
                cl,
                ViaClassMapping.ClassMethodKey.LONG_PRESS_MENU_ANCHOR_VIEW,
                new Class<?>[] {View.class, boolean.class},
                new Class<?>[] {View.class});
        flagAnchorCalls(
                ctx,
                cl,
                ViaClassMapping.ClassMethodKey.LONG_PRESS_MENU_ANCHOR_VIEW_XY,
                new Class<?>[] {View.class, int.class, int.class},
                new Class<?>[] {View.class});
    }

    private static void flagAnchorCalls(
            final Context ctx,
            final ClassLoader cl,
            final ViaClassMapping.ClassMethodKey key,
            final Class<?>[]... signatureVariants) {
        String className = ViaClassMapping.getClassName(key, ctx);
        String methodName = ViaClassMapping.getMethodName(key, ctx);
        if (className == null || methodName == null || methodName.isEmpty()) {
            return;
        }
        XC_MethodHook flag =
                new XC_MethodHook() {
                    @Override
                    protected void beforeHookedMethod(MethodHookParam param) {
                        pushAnchor();
                    }

                    @Override
                    protected void afterHookedMethod(MethodHookParam param) {
                        popAnchor();
                    }
                };
        Throwable last = null;
        for (int i = 0; i < signatureVariants.length; i++) {
            Class<?>[] params = signatureVariants[i];
            Object[] args = new Object[params.length + 1];
            System.arraycopy(params, 0, args, 0, params.length);
            args[params.length] = flag;
            try {
                XposedHelpers.findAndHookMethod(className, cl, methodName, args);
                return;
            } catch (Throwable t) {
                last = t;
            }
        }
        LogUtils.log("[BetterVia] 长按菜单锚定标记挂载失败(" + methodName + "): " + last);
    }

    private static void applyAtPoint(final Context ctx, final Object builder, final int fingerY) {
        if (applyAtPointNow(ctx, builder, fingerY)) {
            return;
        }
        Dialog dialog = findDialog(builder);
        if (dialog == null) {
            return;
        }
        Window window = dialog.getWindow();
        if (window == null) {
            return;
        }
        final View decor = window.getDecorView();
        if (decor == null) {
            return;
        }
        if (decor.isAttachedToWindow()) {
            waitFirstDraw(decor, ctx, builder, fingerY);
        } else {
            decor.addOnAttachStateChangeListener(
                    new View.OnAttachStateChangeListener() {
                        @Override
                        public void onViewAttachedToWindow(View v) {
                            v.removeOnAttachStateChangeListener(this);
                            waitFirstDraw(v, ctx, builder, fingerY);
                        }

                        @Override
                        public void onViewDetachedFromWindow(View v) {}
                    });
        }
    }

    private static void waitFirstDraw(
            final View decor, final Context ctx, final Object builder, final int fingerY) {
        final int[] attempts = new int[] {0};
        decor.getViewTreeObserver()
                .addOnPreDrawListener(
                        new ViewTreeObserver.OnPreDrawListener() {
                            @Override
                            public boolean onPreDraw() {
                                attempts[0]++;
                                boolean positioned = applyAtPointNow(ctx, builder, fingerY);
                                if (!positioned && attempts[0] < 3) {
                                    return true;
                                }
                                ViewTreeObserver vto = decor.getViewTreeObserver();
                                if (vto.isAlive()) {
                                    vto.removeOnPreDrawListener(this);
                                }
                                return !positioned;
                            }
                        });
    }

    private static boolean applyAtPointNow(Context ctx, Object builder, int fingerY) {
        Dialog dialog = findDialog(builder);
        if (dialog == null) {
            return false;
        }
        Window window = dialog.getWindow();
        if (window == null) {
            return false;
        }
        View decor = window.getDecorView();
        if (decor == null) {
            return false;
        }
        if (!decor.isAttachedToWindow()) {
            return false;
        }
        int menuHeight = measuredHeight(decor);
        if (menuHeight <= 0) {
            return false;
        }

        int[] loc = new int[2];
        decor.getLocationOnScreen(loc);
        int currentTop = loc[1];
        int[] frame = resolveFrame(ctx, decor, builder);
        int targetTop =
                clampTop(
                        fingerY + DimenUtils.dp(ctx, GAP_DP),
                        menuHeight,
                        frame[0],
                        frame[1],
                        DimenUtils.dp(ctx, EDGE_DP));
        int delta = targetTop - currentTop;
        if (delta == 0) {
            return true;
        }

        WindowManager.LayoutParams lp = window.getAttributes();
        if ((lp.gravity & Gravity.VERTICAL_GRAVITY_MASK) == Gravity.BOTTOM) {
            lp.y -= delta;
        } else {
            lp.y += delta;
        }
        window.setAttributes(lp);

        LogUtils.log(
                "[BetterVia] 长按菜单: fingerY="
                        + fingerY
                        + " 菜单高="
                        + menuHeight
                        + " 当前顶="
                        + currentTop
                        + " 目标顶="
                        + targetTop
                        + " 位移="
                        + delta);
        return true;
    }

    private static int clampTop(
            int desiredTop, int menuHeight, int frameTop, int frameBottom, int margin) {
        int min = frameTop + margin;
        int max = frameBottom - menuHeight - margin;
        if (max < min) {
            max = min;
        }
        if (desiredTop < min) {
            return min;
        }
        if (desiredTop > max) {
            return max;
        }
        return desiredTop;
    }

    private static int[] resolveFrame(Context ctx, View decor, Object builder) {
        int screenHeight = ctx.getResources().getDisplayMetrics().heightPixels;
        int top = 0;
        int bottom = screenHeight;
        boolean resolved = false;

        if (Build.VERSION.SDK_INT >= 23) {
            WindowInsets insets = decor.getRootWindowInsets();
            if (insets != null) {
                int insetTop;
                int insetBottom;
                if (Build.VERSION.SDK_INT >= 30) {
                    insetTop = insets.getInsets(WindowInsets.Type.statusBars()).top;
                    insetBottom = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                } else {
                    insetTop = insets.getSystemWindowInsetTop();
                    insetBottom = insets.getSystemWindowInsetBottom();
                }
                top = insetTop;
                bottom = screenHeight - insetBottom;
                resolved = bottom - top > 0;
            }
        }

        if (!resolved && builder != null) {
            try {
                String heightField =
                        ViaClassMapping.getMethodName(
                                ViaClassMapping.ClassMethodKey.LONG_PRESS_MENU_FIELD_CONTENT_HEIGHT,
                                ctx);
                String topField =
                        ViaClassMapping.getMethodName(
                                ViaClassMapping.ClassMethodKey.LONG_PRESS_MENU_FIELD_CONTENT_TOP,
                                ctx);
                if (heightField != null && !heightField.isEmpty()) {
                    int contentTop = 0;
                    if (topField != null && !topField.isEmpty()) {
                        contentTop = XposedHelpers.getIntField(builder, topField);
                    }
                    int contentHeight = XposedHelpers.getIntField(builder, heightField);
                    if (contentHeight > 0) {
                        top = contentTop;
                        bottom = contentTop + contentHeight;
                        resolved = true;
                    }
                }
            } catch (Throwable ignored) {
            }
        }

        if (!resolved) {
            top = 0;
            bottom = screenHeight;
        }
        return new int[] {top, bottom};
    }

    private static int measuredHeight(View decor) {
        int height = decor.getMeasuredHeight();
        return height > 0 ? height : decor.getHeight();
    }

    private static Dialog findDialog(Object builder) {
        if (builder == null) {
            return null;
        }
        Class<?> cls = builder.getClass();
        Field cached;
        synchronized (sDialogFieldCache) {
            cached = sDialogFieldCache.get(cls);
        }
        if (cached != null) {
            try {
                return (Dialog) cached.get(builder);
            } catch (Throwable ignored) {
            }
        }
        for (Class<?> c = cls; c != null && c != Object.class; c = c.getSuperclass()) {
            Field[] fields = c.getDeclaredFields();
            for (Field field : fields) {
                if (!Dialog.class.isAssignableFrom(field.getType())) {
                    continue;
                }
                try {
                    field.setAccessible(true);
                    Object value = field.get(builder);
                    if (value instanceof Dialog) {
                        synchronized (sDialogFieldCache) {
                            sDialogFieldCache.put(cls, field);
                        }
                        return (Dialog) value;
                    }
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static void pushAnchor() {
        Integer depth = sAnchorDepth.get();
        sAnchorDepth.set(depth == null ? 1 : depth + 1);
    }

    private static void popAnchor() {
        Integer depth = sAnchorDepth.get();
        if (depth == null || depth <= 1) {
            sAnchorDepth.remove();
        } else {
            sAnchorDepth.set(depth - 1);
        }
    }

    private static boolean isAnchoredCall() {
        Integer depth = sAnchorDepth.get();
        return depth != null && depth > 0;
    }
}
