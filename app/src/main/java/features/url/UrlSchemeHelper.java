package features.url;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

import pages.SettingsDialogs;

import utils.LogUtils;

import java.util.ArrayList;
import java.util.List;

public final class UrlSchemeHelper {

    private static boolean sEnabled = false;
    private static final List<XC_MethodHook.Unhook> sHooks = new ArrayList<XC_MethodHook.Unhook>();

    private UrlSchemeHelper() {}

    public static void install(final Context ctx, final ClassLoader cl, final boolean enable) {
        try {
            if (enable) {
                if (sEnabled && !sHooks.isEmpty()) return;
                LogUtils.log("[BetterVia] 启用URL Scheme显示功能");
                sEnabled = true;
                installHooks(ctx, cl);
            } else {
                LogUtils.log("[BetterVia] 禁用URL Scheme显示功能");
                sEnabled = false;
                unhook();
            }
        } catch (Throwable t) {
            LogUtils.log("[BetterVia] 设置URL Scheme Hook失败: " + t);
        }
    }

    private static void unhook() {
        for (XC_MethodHook.Unhook h : sHooks) {
            try {
                h.unhook();
            } catch (Throwable ignored) {
            }
        }
        sHooks.clear();
    }

    private static void installHooks(final Context ctx, final ClassLoader cl) {
        unhook();
        try {
            sHooks.add(
                    XposedHelpers.findAndHookMethod(
                            Activity.class,
                            "startActivity",
                            Intent.class,
                            new XC_MethodHook() {
                                @Override
                                protected void beforeHookedMethod(MethodHookParam param)
                                        throws Throwable {
                                    if (!sEnabled) {
                                        return;
                                    }

                                    Intent intent = (Intent) param.args[0];
                                    if (intent != null && intent.getData() != null) {
                                        String scheme = intent.getScheme();
                                        String dataString = intent.getDataString();

                                        if (scheme != null
                                                && !scheme.equals("http")
                                                && !scheme.equals("https")
                                                && !scheme.equals("file")) {
                                            LogUtils.verbose(
                                                    "[BetterVia] 检测到URL Scheme: " + dataString);
                                            SettingsDialogs.showUrlSchemeToast(ctx, dataString);
                                        }
                                    }
                                }
                            }));

            sHooks.add(
                    XposedHelpers.findAndHookMethod(
                            Activity.class,
                            "startActivityForResult",
                            Intent.class,
                            int.class,
                            new XC_MethodHook() {
                                @Override
                                protected void beforeHookedMethod(MethodHookParam param)
                                        throws Throwable {
                                    if (!sEnabled) {
                                        return;
                                    }

                                    Intent intent = (Intent) param.args[0];
                                    if (intent != null && intent.getData() != null) {
                                        String scheme = intent.getScheme();
                                        String dataString = intent.getDataString();

                                        if (scheme != null
                                                && !scheme.equals("http")
                                                && !scheme.equals("https")
                                                && !scheme.equals("file")) {
                                            LogUtils.verbose(
                                                    "[BetterVia] 检测到URL Scheme: " + dataString);
                                            SettingsDialogs.showUrlSchemeToast(ctx, dataString);
                                        }
                                    }
                                }
                            }));

            sHooks.add(
                    XposedHelpers.findAndHookMethod(
                            Context.class,
                            "startActivity",
                            Intent.class,
                            new XC_MethodHook() {
                                @Override
                                protected void beforeHookedMethod(MethodHookParam param)
                                        throws Throwable {
                                    if (!sEnabled) {
                                        return;
                                    }

                                    Intent intent = (Intent) param.args[0];
                                    if (intent != null && intent.getData() != null) {
                                        String scheme = intent.getScheme();
                                        String dataString = intent.getDataString();

                                        if (scheme != null
                                                && !scheme.equals("http")
                                                && !scheme.equals("https")
                                                && !scheme.equals("file")) {
                                            LogUtils.verbose(
                                                    "[BetterVia] 检测到URL Scheme: " + dataString);
                                            SettingsDialogs.showUrlSchemeToast(ctx, dataString);
                                        }
                                    }
                                }
                            }));

            LogUtils.log("[BetterVia] URL Scheme Hook安装成功");
        } catch (Throwable t) {
            LogUtils.log("[BetterVia] 安装URL Scheme Hook失败: " + t);
        }
    }
}
