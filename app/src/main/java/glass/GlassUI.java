package glass;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

import mapping.ViaClassMapping;
import mapping.ViaClassMapping.ClassMethodKey;

import utils.LogUtils;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.Map;
import java.util.WeakHashMap;

public final class GlassUI {

    private static final String TAG = "[BetterVia][Glass]";

    private static boolean sInstalled = false;
    private static XC_MethodHook.Unhook sRootUnhook;

    private static final WeakHashMap<View, Boolean> sRoots = new WeakHashMap<View, Boolean>();

    private static WeakReference<View> sRoot = new WeakReference<View>(null);

    private GlassUI() {}

    public static void install(Context ctx) {
        if (ctx == null) {
            return;
        }
        GlassMenuStyler.install(ctx);
        GlassPanelStyler.install(ctx);
        GlassSearchStyler.install(ctx);
        if (sInstalled) {
            return;
        }
        final Context app = ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx;
        try {
            ClassLoader cl = app.getClassLoader();
            String rootClass = ViaClassMapping.getClassName(ClassMethodKey.GLASS_ROOT, app);
            String rebuild = ViaClassMapping.getMethodName(ClassMethodKey.GLASS_ROOT_REBUILD, app);
            if (rootClass == null
                    || rootClass.length() == 0
                    || rebuild == null
                    || rebuild.length() == 0) {
                LogUtils.log(TAG + " 映射为空，跳过安装");
                return;
            }
            Class<?> clazz;
            try {
                clazz = XposedHelpers.findClass(rootClass, cl);
            } catch (Throwable t) {
                LogUtils.verbose(TAG + " 宿主无 " + rootClass + "，跳过");
                return;
            }
            sRootUnhook =
                    XposedHelpers.findAndHookMethod(
                            clazz,
                            rebuild,
                            new XC_MethodHook() {
                                @Override
                                protected void afterHookedMethod(MethodHookParam param) {
                                    Object obj = param.thisObject;
                                    if (!(obj instanceof View)) {
                                        return;
                                    }
                                    try {
                                        onRoot((View) obj);
                                    } catch (Throwable t) {
                                        LogUtils.log(TAG + " 接管异常: " + t);
                                    }
                                }
                            });
            sInstalled = true;
            LogUtils.log(TAG + " 已安装: " + rootClass + "#" + rebuild);
        } catch (Throwable t) {
            sInstalled = false;
            sRootUnhook = null;
            LogUtils.log(TAG + " 安装失败: " + t);
        }
    }

    public static void refresh(Context ctx) {
        if (ctx == null) {
            return;
        }
        GlassMenuStyler.syncDismissHook(ctx);
        GlassSearchStyler.syncCloseHook(ctx);
        if (!GlassPrefs.isEnabled(ctx)) {
            detachAll();
            LogUtils.log(TAG + " 已关闭，还原外观");
            return;
        }
        install(ctx);
        synchronized (sRoots) {
            Iterator<Map.Entry<View, Boolean>> it = sRoots.entrySet().iterator();
            while (it.hasNext()) {
                View root = it.next().getKey();
                if (root == null || root.getParent() == null) {
                    it.remove();
                    continue;
                }
                attachRoot(root);
            }
        }
    }

    public static void unhook() {
        if (sRootUnhook != null) {
            try {
                sRootUnhook.unhook();
            } catch (Throwable t) {
                LogUtils.log(TAG + " 卸载失败: " + t);
            }
            sRootUnhook = null;
        }
        sInstalled = false;
        detachAll();
        sRoot = new WeakReference<View>(null);
    }

    static View bottomBar() {
        View root = sRoot.get();
        if (root == null) {
            return null;
        }
        Object tag = root.getTag(GlassBarStyler.TAG_STATE);
        return tag instanceof GlassBarStyler.State ? ((GlassBarStyler.State) tag).bottomBar : null;
    }

    static View topBar() {
        View root = sRoot.get();
        if (root == null) {
            return null;
        }
        Object tag = root.getTag(GlassBarStyler.TAG_STATE);
        return tag instanceof GlassBarStyler.State ? ((GlassBarStyler.State) tag).topBar : null;
    }

    static View menuAnchor() {
        View bottom = bottomBar();
        if (bottom instanceof ViewGroup && ((ViewGroup) bottom).getChildCount() > 0) {
            return bottom;
        }
        View top = topBar();
        if (top instanceof ViewGroup && ((ViewGroup) top).getChildCount() > 0) {
            return top;
        }
        return null;
    }

    static boolean isTopBar(View bar) {
        return bar != null && bar == topBar();
    }

    public static boolean isReady() {
        return sRoot.get() != null;
    }

    private static void onRoot(View root) {
        Context ctx = root.getContext();
        if (ctx == null) {
            return;
        }
        synchronized (sRoots) {
            sRoots.put(root, Boolean.TRUE);
        }
        if (!GlassPrefs.isEnabled(ctx)) {
            return;
        }
        attachRoot(root);
    }

    private static void attachRoot(View root) {
        Context ctx = root.getContext();
        if (ctx == null) {
            return;
        }
        View content = field(root, ClassMethodKey.GLASS_FIELD_CONTENT);
        View top = field(root, ClassMethodKey.GLASS_FIELD_TOP);
        View bottom = field(root, ClassMethodKey.GLASS_FIELD_BOTTOM);
        View windowBg = field(root, ClassMethodKey.GLASS_FIELD_WINDOW_BG);
        View progressView = field(root, ClassMethodKey.GLASS_FIELD_PROGRESS);
        ProgressBar progressBar =
                progressView instanceof ProgressBar ? (ProgressBar) progressView : null;
        if (progressBar == null) {
            LogUtils.verbose(TAG + " 进度条字段缺失，加载进度线不可用");
        }
        if (content == null || top == null || bottom == null) {
            LogUtils.log(TAG + " 关键字段缺失，跳过: top=" + typeOf(top) + ", bottom=" + typeOf(bottom));
            return;
        }
        sRoot = new WeakReference<View>(root);
        Object tag = root.getTag(GlassBarStyler.TAG_STATE);
        GlassBarStyler.State old =
                tag instanceof GlassBarStyler.State ? (GlassBarStyler.State) tag : null;
        if (old != null) {
            if (old.topNative.get() == top && old.bottomNative.get() == bottom) {
                GlassBarStyler.sync(old);
                return;
            }
            GlassBarStyler.detach(old);
            root.setTag(GlassBarStyler.TAG_STATE, null);
        }
        GlassBarStyler.State state =
                GlassBarStyler.attach(root, top, bottom, windowBg, progressBar);
        if (state != null) {
            LogUtils.log(TAG + " 已接管工具条: top=" + typeOf(top) + ", bottom=" + typeOf(bottom));
        } else {
            LogUtils.log(TAG + " 接管失败（布局结构不符）");
        }
    }

    private static void detachAll() {
        synchronized (sRoots) {
            Iterator<Map.Entry<View, Boolean>> it = sRoots.entrySet().iterator();
            while (it.hasNext()) {
                View root = it.next().getKey();
                if (root != null) {
                    Object tag = root.getTag(GlassBarStyler.TAG_STATE);
                    if (tag instanceof GlassBarStyler.State) {
                        try {
                            GlassBarStyler.detach((GlassBarStyler.State) tag);
                        } catch (Throwable ignored) {
                        }
                        root.setTag(GlassBarStyler.TAG_STATE, null);
                    }
                }
            }
        }
    }

    private static View field(View root, ClassMethodKey key) {
        String name = ViaClassMapping.getMethodName(key, root.getContext());
        if (name == null || name.length() == 0) {
            return null;
        }
        try {
            Object value = XposedHelpers.getObjectField(root, name);
            return value instanceof View ? (View) value : null;
        } catch (Throwable t) {
            LogUtils.log(TAG + " 字段读取失败 " + name + ": " + t);
            return null;
        }
    }

    private static String typeOf(View view) {
        return view == null ? "null" : view.getClass().getSimpleName();
    }
}
