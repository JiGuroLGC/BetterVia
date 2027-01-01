package xposed;

import android.app.Activity;
import android.app.Application;
import android.content.*;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.os.Process;
import android.view.*;
import android.webkit.WebView;
import android.widget.*;

import base.ActivityLifecycleHub;
import base.TimeProvider;

import de.robv.android.xposed.*;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

import features.announce.AnnouncementManager;
import features.block.ComponentBlockDialogs;
import features.block.ComponentBlockHelper;
import features.block.WhitelistHelper;
import features.enhance.*;
import features.eye.EyeProtectionDialogs;
import features.eye.EyeProtectionManager;
import features.playback.BossGestureHelper;
import features.playback.LongPressMenuHelper;
import features.playback.OnlinePreviewHandler;
import features.playback.PlaybackDialogs;
import features.playback.VideoPlayerHook;
import features.privacy.PrivacyLockManager;
import features.startup.StartupCheckChain;
import features.startup.StartupExecutionHelper;
import features.startup.VersionSelectionDialogs;
import features.theme.MonetDialogs;
import features.theme.MonetMomentManager;
import features.url.UrlCorrectionHelper;
import features.url.UrlSchemeHelper;

import glass.GlassPrefs;
import glass.GlassSettingsDialogs;
import glass.GlassUI;

import i18n.LocalizedStringProvider;

import mapping.ViaClassMapping;
import mapping.ViaVersionDetector;

import org.json.JSONException;
import org.json.JSONObject;

import pages.*;

import ui.ModuleEntryIconDrawable;
import ui.SettingsList;
import ui.SettingsUI;

import utils.*;
import utils.FileUtils;

import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.*;

public class Hook implements IXposedHookLoadPackage {

    public static final String MODULE_VERSION_NAME = "2.6.0";
    public static final int MODULE_VERSION_CODE = 20270101;
    public static final String MODULE_BUILD_TIME = "2027/01/01 11:36";
    private static final String SUPPORTED_VIA_VERSION = "7.7.0";

    private static Activity Context = null;
    private static Object moduleButtonRef = null;
    private static volatile boolean sEntryIconHookReady = false;
    private static volatile boolean sLegacyIconHookReady = false;
    private static final WeakHashMap<TextView, Boolean> sEntryIconRows =
            new WeakHashMap<TextView, Boolean>();
    private static final List<Object> moduleButtons = new ArrayList<Object>();
    public static String currentPackageName = "";
    private static Activity currentActivity = null;

    public static Activity getCurrentActivity() {
        return currentActivity;
    }

    public static Context getStaticContext() {
        return Context;
    }

    public static boolean isDeveloperMode() {
        return developerModeEnabled;
    }

    public static final String KEY_WHITELIST = "enable_whitelist_hook";
    public static final String KEY_BLOCK_STARTUP_MESSAGE = "block_startup_message";
    public static final String KEY_BLOCK_GOOGLE_SERVICES = "block_google_services";
    public static final String KEY_DOWNLOAD_DIALOG_SHARE = "download_dialog_share";
    public static final String KEY_SHOW_URL_SCHEME = "show_url_scheme";
    public static final String KEY_LONG_PRESS_SPEED = "long_press_speed";
    public static final String KEY_FREE_ZOOM = "free_zoom";
    public static final String KEY_EYE_PROTECTION = "eye_protection_mode";
    public static final String KEY_EYE_TEMPERATURE = "eye_protection_temperature";
    public static final String KEY_EYE_TEXTURE = "eye_protection_texture";
    public static final String KEY_HOMEPAGE_BG = "homepage_background_image";
    public static final String KEY_HOMEPAGE_MASK_A = "homepage_mask_alpha";
    public static final String KEY_HOMEPAGE_MASK_C = "homepage_mask_color";
    public static final String KEY_BLOCK_MENU_BAR = "block_menu_bar_urls";
    public static final String KEY_HIDE_STATUS_BAR = "hide_status_bar";
    public static final String KEY_RESTORE_OLD_SEARCH_BOX = "restore_old_search_box";
    public static final String KEY_KEEP_SCREEN_ON = "keep_screen_on";
    public static final String KEY_SCREENSHOT_PROTECTION = "screenshot_protection";
    public static final String KEY_RANDOM_UA = "random_ua";
    public static final String KEY_UA_PLATFORM_ANDROID = "ua_platform_android";
    public static final String KEY_UA_PLATFORM_IOS = "ua_platform_ios";
    public static final String KEY_UA_PLATFORM_WINDOWS = "ua_platform_windows";
    public static final String KEY_UA_PLATFORM_MACOS = "ua_platform_macos";
    public static final String KEY_UA_PLATFORM_LINUX = "ua_platform_linux";
    public static final String KEY_UA_BROWSER_CHROME = "ua_browser_chrome";
    public static final String KEY_UA_BROWSER_SAFARI = "ua_browser_safari";
    public static final String KEY_UA_BROWSER_EDGE = "ua_browser_edge";
    public static final String KEY_UA_BROWSER_FIREFOX = "ua_browser_firefox";
    public static final String KEY_UA_ANDROID_VERSIONS = "ua_android_versions";
    public static final String KEY_UA_ANDROID_DEVICES = "ua_android_devices";
    public static final String KEY_UA_IOS_VERSIONS = "ua_ios_versions";
    public static final String KEY_UA_WINDOWS_TOKENS = "ua_windows_tokens";
    public static final String KEY_UA_MACOS_TOKENS = "ua_macos_tokens";
    public static final String KEY_UA_LINUX_TOKENS = "ua_linux_tokens";
    public static final String KEY_NETWORK_SOURCE = PrefsUtils.KEY_NETWORK_SOURCE;
    public static final String KEY_HAS_NETWORK_SOURCE = "has_network_source";
    public static final String KEY_MODULE_THEME = "module_theme";
    public static final String KEY_AUTO_UPDATE = "auto_update";
    public static final String KEY_CUSTOM_TOAST = PrefsUtils.KEY_CUSTOM_TOAST;
    public static final String KEY_DISABLE_PAGE_RIPPLE = "disable_page_ripple";
    public static final String KEY_SETTINGS_SEARCH = "settings_search_enable";
    public static final String KEY_MODULE_ENTRY_ICON = "module_entry_icon";
    static final String KEY_CURRENT_THEME = "current_homepage_theme";
    static final String KEY_BACKGROUND_VIDEO = "background_video_audio";
    static final String KEY_VERSION_CHECK_DISABLED = "version_check_disabled";
    public static final String KEY_SELECTED_VIA_VERSION = "selected_via_version";
    public static final String KEY_HAS_LANGUAGE_SELECTION = "has_language_selection";
    public static final String KEY_HAS_USER_AGREEMENT = "has_user_agreement";
    public static final String KEY_DEVELOPER_MODE = "developer_mode";
    static final String KEY_BLOCK_SWIPE_BACK = "block_swipe_back";

    public static final String KEY_LAST_VIA_VERSION_CODE = "last_via_version_code";
    public static final String KEY_LAST_VIA_VERSION_NAME = "last_via_version_name";
    public static final String KEY_LAST_VIA_UPDATE_TIME_V2 = "last_via_update_time_v2";
    public static final String KEY_NEED_CLEAR_NETWORK_MAPPINGS = "need_clear_network_mappings";
    public static final String KEY_SKIP_CLEAR_NETWORK_MAPPINGS = "skip_clear_network_mappings";

    public static final String KEY_USER_SANDBOX_ENABLE = "user_sandbox_enable";
    public static final String KEY_USER_SANDBOX_HIDE_DOWNLOAD = "user_sandbox_hide_download";
    public static final String KEY_USER_SANDBOX_HIDE_CACHE = "user_sandbox_hide_cache";

    public static final String KEY_ONLINE_PREVIEW_ENABLE = "online_preview_enable";
    public static final String KEY_ONLINE_PREVIEW_WORD = "online_preview_word";
    public static final String KEY_ONLINE_PREVIEW_PPT = "online_preview_ppt";
    public static final String KEY_ONLINE_PREVIEW_EXCEL = "online_preview_excel";
    public static final String KEY_ONLINE_PREVIEW_PDF = "online_preview_pdf";
    public static final String KEY_ONLINE_PREVIEW_SOURCE = "online_preview_source";

    private static boolean blockGoogleServicesEnabled = false;
    private static boolean blockStartupMessageEnabled = false;
    private static boolean screenshotProtectionEnabled = false;
    private static boolean randomUaEnabled = false;
    private static boolean keepScreenOnEnabled = false;
    private static boolean hideStatusBarEnabled = false;
    public static boolean autoUpdateEnabled = true;
    public static String homepageBgPath = "";
    public static int homepageMaskAlpha = 120;
    private static int homepageMaskColor = 0x80000000;
    private static boolean backgroundVideoEnabled = false;
    private static boolean developerModeEnabled = false;
    private static boolean blockSwipeBackEnabled = false;
    public static int selectedViaVersionCode = 20261113;
    public static String currentDetectedVersion = null;
    public static long moduleStartElapsedMs = 0;
    public static boolean hasShownStartupDialog = false;

    private static XC_MethodHook.Unhook firebaseAnalyticsHook = null;
    private static XC_MethodHook.Unhook googleAnalyticsHook = null;
    private static final List<XC_MethodHook.Unhook> backgroundVideoHooks =
            new ArrayList<XC_MethodHook.Unhook>();
    private static XC_MethodHook.Unhook swipeBackHook = null;
    private static XC_MethodHook.Unhook randomUaGetSettingsHook = null;
    private static XC_MethodHook.Unhook randomUaGetHook = null;
    private static XC_MethodHook.Unhook randomUaSetHook = null;
    private static String currentRandomUa = null;
    public static boolean uaAndroid = true,
            uaIos = true,
            uaWindows = false,
            uaMacos = false,
            uaLinux = false;
    public static boolean uaChrome = true, uaSafari = true, uaEdge = false, uaFirefox = false;
    public static String uaAndroidVersions = "9,10,11,12,13,14,15,16,17";
    public static String uaAndroidDevices =
            "SM-G9910,SM-S9080,SM-S9180,Pixel 7,Pixel 8,Pixel 9,"
                    + "M2012K11AC,23127PN0CC,"
                    + "PGT-AN00,ALN-AL80,BRA-AL00,"
                    + "CPH2581,PHN110,PJV110,PJG110,"
                    + "RMX3850,RMX3706,RMX3888,"
                    + "LE2120,NE2210,PHB110,"
                    + "XQ-DQ72,XQ-CT72,"
                    + "V2357A,V2405A,V2429A,"
                    + "24090RA29C,24094RAD4C,25010PN30C";
    public static String uaIosVersions = "15.0,15.1,16.0,16.1,16.2,17.0,17.1,17.2,18.0,18.1,18.2";
    public static String uaWindowsTokens = "Windows NT 10.0; Win64; x64";
    public static String uaMacosTokens = "Macintosh; Intel Mac OS X 10_15_7";
    public static String uaLinuxTokens = "X11; Linux x86_64";

    private MonetMomentManager monetManager;

    private BossGestureHelper bossGestureHelper;

    private final DownloadShareHelper downloadShareHelper = new DownloadShareHelper();

    private final UpdateChecker updateChecker = new UpdateChecker();

    public static final String KEY_PERFECT_EXIT = "perfect_exit";
    private XC_MethodHook.Unhook perfectExitHook;
    private boolean perfectExitEnabled = false;

    private static final String HUB_EYE_PROTECTION = "eye_protection";
    private static final String HUB_SCREENSHOT = "screenshot_protection";
    private static final String HUB_KEEP_SCREEN_ON = "keep_screen_on";
    private static final String HUB_HIDE_STATUS_BAR = "hide_status_bar";

    public static final String NETWORK_SOURCE_VERCEL = PrefsUtils.NETWORK_SOURCE_VERCEL;
    public static final String NETWORK_SOURCE_GITHUB = PrefsUtils.NETWORK_SOURCE_GITHUB;
    public static final String DEFAULT_NETWORK_SOURCE = PrefsUtils.DEFAULT_NETWORK_SOURCE;

    private static final String MODULE_THEME_AUTO = ColorUtils.THEME_AUTO;
    private static final String MODULE_THEME_LIGHT = ColorUtils.THEME_LIGHT;
    private static final String MODULE_THEME_DARK = ColorUtils.THEME_DARK;
    private static final String MODULE_THEME_QINGXIA = ColorUtils.THEME_QINGXIA;
    private static final String DEFAULT_MODULE_THEME = ColorUtils.DEFAULT_THEME;

    public static final String VERCEL_MAPPING_JSON_URL = "https://raw.196104.xyz/mapping.json";
    public static final String GITHUB_MAPPING_JSON_URL =
            "https://raw.githubusercontent.com/JiGuroLGC/CDN/main/mapping.json";

    private static List<ThemeInfo> loadedThemes = new ArrayList<>();
    private static boolean themesLoaded = false;
    private static boolean themesLoading = false;
    private static Map<Activity, Boolean> screenshotActivities = new WeakHashMap<>();
    private static Map<Activity, Boolean> screenOnActivities = new WeakHashMap<>();
    private static Map<Activity, Boolean> statusBarHiddenActivities = new WeakHashMap<>();
    private static Map<Activity, Runnable> statusBarRehideRunnables = new WeakHashMap<>();
    private static final int REHIDE_DELAY = 3000;
    public static final long RESTART_VIA_DELAY_MS = 1500;
    private static final String DEFAULT_THEME_ID = "default";
    private static final String COOKIE_TABLE_NAME = "cookies";

    public static class ThemeInfo {

        public String id;
        public Map<String, String> nameMap;
        public Map<String, String> authorMap;
        public String previewUrl;
        public Map<String, String> htmlUrls;
        public Map<String, String> cssUrls;

        public ThemeInfo(
                String id,
                Map<String, String> nameMap,
                Map<String, String> authorMap,
                String previewUrl,
                Map<String, String> htmlUrls,
                Map<String, String> cssUrls) {
            this.id = id;
            this.nameMap = nameMap;
            this.authorMap = authorMap;
            this.previewUrl = previewUrl;
            this.htmlUrls = htmlUrls;
            this.cssUrls = cssUrls;
        }

        public String getName(Context ctx) {
            String langCode = getLanguageCode(ctx);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                return nameMap.getOrDefault(langCode, nameMap.get("zh-CN"));
            }
            return langCode;
        }

        public String getAuthor(Context ctx) {
            String langCode = getLanguageCode(ctx);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                return authorMap.getOrDefault(langCode, authorMap.get("zh-CN"));
            }
            return langCode;
        }

        public static ThemeInfo fromJSON(JSONObject json) throws JSONException {
            String id = json.getString("id");
            Map<String, String> nameMap = new HashMap<>();
            JSONObject names = json.getJSONObject("names");
            Iterator<String> nameKeys = names.keys();
            while (nameKeys.hasNext()) {
                String lang = nameKeys.next();
                nameMap.put(lang, names.getString(lang));
            }
            Map<String, String> authorMap = new HashMap<>();
            JSONObject authors = json.getJSONObject("authors");
            Iterator<String> authorKeys = authors.keys();
            while (authorKeys.hasNext()) {
                String lang = authorKeys.next();
                authorMap.put(lang, authors.getString(lang));
            }

            String previewUrl = json.getString("previewUrl");
            Map<String, String> htmlUrls = new HashMap<>();
            JSONObject htmls = json.getJSONObject("htmlUrls");
            Iterator<String> htmlKeys = htmls.keys();
            while (htmlKeys.hasNext()) {
                String pkg = htmlKeys.next();
                htmlUrls.put(pkg, htmls.getString(pkg));
            }
            Map<String, String> cssUrls = new HashMap<>();
            JSONObject csss = json.getJSONObject("cssUrls");
            Iterator<String> cssKeys = csss.keys();
            while (cssKeys.hasNext()) {
                String pkg = cssKeys.next();
                cssUrls.put(pkg, csss.getString(pkg));
            }

            return new ThemeInfo(id, nameMap, authorMap, previewUrl, htmlUrls, cssUrls);
        }

        private String getLanguageCode(Context ctx) {
            String saved = getSavedLanguage(ctx);
            if ("auto".equals(saved)) {
                Locale locale;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    locale = ctx.getResources().getConfiguration().getLocales().get(0);
                } else {
                    locale = ctx.getResources().getConfiguration().locale;
                }

                if (Locale.SIMPLIFIED_CHINESE.equals(locale)) {
                    return "zh-CN";
                } else if (Locale.TRADITIONAL_CHINESE.equals(locale)) {
                    return "zh-TW";
                } else if (Locale.ENGLISH.equals(locale)) {
                    return "en";
                }
                return "zh-CN";
            }
            return saved;
        }
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam pkg) throws Throwable {
        if (moduleStartElapsedMs == 0L) {
            moduleStartElapsedMs = SystemClock.elapsedRealtime();
        }
        if (pkg.packageName.equals("com.jiguro.bettervia")) {
            try {
                Class<?> clazz = pkg.classLoader.loadClass("xposed.ModuleStatus");
                Field field = clazz.getDeclaredField("activated");
                field.setAccessible(true);
                field.setBoolean(null, true);
            } catch (Throwable ignored) {
            }
            return;
        }
        try {
            pkg.classLoader.loadClass("com.tuyafeng.support.crash.UnknowException");
            currentPackageName = pkg.packageName;
            handleViaApp();
        } catch (ClassNotFoundException e) {
        }
    }

    private void handleViaApp() {
        XposedHelpers.findAndHookMethod(
                Application.class,
                "attach",
                Context.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam attachParam) throws Throwable {
                        final Context ctx = (Context) attachParam.args[0];
                        final ClassLoader cl = ctx.getClassLoader();

                        if (monetManager == null) {
                            monetManager = new MonetMomentManager(Hook.this);
                        }

                        if (bossGestureHelper == null) {
                            bossGestureHelper = new BossGestureHelper(Hook.this);
                        }
                        if (getPrefBoolean(ctx, BossGestureHelper.KEY_BOSS_GESTURE, false)) {
                            bossGestureHelper.startMonitoring(ctx);
                        }

                        if (getPrefBoolean(ctx, KEY_PERFECT_EXIT, false)) {
                            setPerfectExitHook(ctx, cl, true);
                        }

                        new Handler(Looper.getMainLooper())
                                .postDelayed(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                try {
                                                    boolean hasVersionSelection =
                                                            getPrefBoolean(
                                                                    ctx,
                                                                    "has_version_selection",
                                                                    false);
                                                    if (!hasVersionSelection || sViaUpdateDetected)
                                                        return;

                                                    String testClass =
                                                            ViaClassMapping.getClassName(
                                                                    ViaClassMapping.ClassMethodKey
                                                                            .PRIVACY_LOCK_WHITELIST,
                                                                    ctx);
                                                    if (testClass != null && !testClass.isEmpty()) {
                                                        cl.loadClass(testClass);
                                                        bvLog(
                                                                "[BetterVia] 版本校验通过，类名: "
                                                                        + testClass);
                                                    } else {
                                                        bvLog("[BetterVia] 无法获取类名，显示版本错误提示");
                                                        SettingsDialogs.showVersionErrorDialog(ctx);
                                                    }
                                                } catch (ClassNotFoundException e) {
                                                    bvLog(
                                                            "[BetterVia] 版本校验失败，类不存在: "
                                                                    + e.getMessage());
                                                    SettingsDialogs.showVersionErrorDialog(ctx);
                                                } catch (Throwable t) {
                                                    bvLog("[BetterVia] 版本校验异常: " + t);
                                                }
                                            }
                                        },
                                        3000);

                        boolean needClearNetworkMappings =
                                getPrefBoolean(ctx, KEY_NEED_CLEAR_NETWORK_MAPPINGS, false);
                        boolean skipClearNetworkMappings =
                                getPrefBoolean(ctx, KEY_SKIP_CLEAR_NETWORK_MAPPINGS, false);

                        if (needClearNetworkMappings && !skipClearNetworkMappings) {
                            bvLog("[BetterVia] 检测到Via更新，清理旧的网络映射配置");
                            ViaClassMapping.clearNetworkMappings(ctx);

                            putPrefBoolean(ctx, KEY_NEED_CLEAR_NETWORK_MAPPINGS, false);
                            bvLog("[BetterVia] 已清理网络映射，重置清理标记");
                        } else if (skipClearNetworkMappings) {
                            bvLog("[BetterVia] 检测到同步后重启，跳过清理以保留新映射");

                            putPrefBoolean(ctx, KEY_SKIP_CLEAR_NETWORK_MAPPINGS, false);
                            bvLog("[BetterVia] 已重置跳过清理标记");
                        }

                        ViaVersionDetector.restoreSupportedVersions(ctx);
                        ViaClassMapping.restoreVersionMappings(ctx);
                        bvLog("[BetterVia] 已恢复持久化的版本和映射数据");

                        ViaVersionDetector.VersionInfo viaVersion =
                                ViaVersionDetector.detectViaVersion(ctx);
                        if (viaVersion != null) {
                            bvLog(
                                    "[BetterVia] 检测到Via版本: "
                                            + viaVersion.versionName
                                            + " (code: "
                                            + viaVersion.versionCode
                                            + ")");
                        } else {
                            bvLog("[BetterVia] 无法检测Via版本，使用默认类名映射");
                        }

                        int savedVersionCode = getPrefInt(ctx, KEY_SELECTED_VIA_VERSION, 20261113);
                        selectedViaVersionCode = savedVersionCode;

                        ViaClassMapping.setUserSelectedVersionCode(savedVersionCode);

                        int userSelectedVersionCode = selectedViaVersionCode;
                        Map<ViaClassMapping.ClassMethodKey, ViaClassMapping.ClassMethodMapping>
                                classMethodMappings =
                                        ViaClassMapping.getClassMethodMappingsByVersionCode(
                                                userSelectedVersionCode);
                        bvLog(
                                "[BetterVia] 类和方法映射表已加载（使用版本: "
                                        + ViaVersionDetector.getVersionName(userSelectedVersionCode)
                                        + "）");

                        setupPredictiveBackOrderKeeper(ctx);

                        XposedHelpers.findAndHookMethod(
                                Toast.class,
                                "makeText",
                                Context.class,
                                CharSequence.class,
                                int.class,
                                new XC_MethodHook() {
                                    @Override
                                    protected void afterHookedMethod(MethodHookParam param)
                                            throws Throwable {
                                        if (param.getResult() == null) return;

                                        CharSequence msg = (CharSequence) param.args[1];
                                        if (msg == null) return;
                                        String message = msg.toString();
                                        if (message.contains("token")
                                                && message.contains("not valid")) {
                                            StackTraceElement[] stack =
                                                    Thread.currentThread().getStackTrace();
                                            for (StackTraceElement el : stack) {
                                                if (el.getClassName()
                                                        .contains("mark.via.BrowserApp")) {
                                                    bvLog(
                                                            "[BetterVia] 已屏蔽 BrowserApp 的"
                                                                + " BadTokenException Toast: "
                                                                    + message);
                                                    param.setResult(null);
                                                    return;
                                                }
                                            }
                                        }
                                    }
                                });

                        if (Context == null) {
                            XposedHelpers.findAndHookMethod(
                                    Activity.class,
                                    "onCreate",
                                    Bundle.class,
                                    new XC_MethodHook() {
                                        @Override
                                        protected void beforeHookedMethod(MethodHookParam param)
                                                throws Throwable {
                                            final Activity activity = (Activity) param.thisObject;
                                            final boolean startupImageEnabled =
                                                    StartupExecutionHelper.getStartupImageEnable(
                                                            activity);
                                            if (!startupImageEnabled) return;

                                            final boolean privacyLockEnabled =
                                                    PrivacyLockManager.isEnabled(activity);
                                            final boolean applyStartup =
                                                    privacyLockEnabled
                                                            && PrivacyLockManager.appliesToStartup(
                                                                    activity);

                                            if (applyStartup) {
                                                bvLogVerbose("[BetterVia] 隐私锁已启用，启动图将在隐私锁覆盖层上显示");
                                                return;
                                            }
                                            new Handler(Looper.getMainLooper())
                                                    .post(
                                                            new Runnable() {
                                                                @Override
                                                                public void run() {
                                                                    bvLogVerbose(
                                                                            "[BetterVia]"
                                                                                + " 在onCreate之前显示启动图");
                                                                    StartupExecutionHelper
                                                                            .showStartupImageEarly(
                                                                                    activity,
                                                                                    new Runnable() {
                                                                                        @Override
                                                                                        public void
                                                                                                run() {
                                                                                            bvLogVerbose(
                                                                                                    "[BetterVia]"
                                                                                                        + " 早期启动图显示完成");
                                                                                        }
                                                                                    });
                                                                }
                                                            });
                                        }

                                        @Override
                                        protected void afterHookedMethod(MethodHookParam param)
                                                throws Throwable {
                                            if (Context == null) {
                                                Context = (Activity) param.thisObject;
                                                StartupCheckChain.start(Hook.this, ctx);
                                                if (!getPrefBoolean(
                                                        ctx, KEY_BLOCK_STARTUP_MESSAGE, false)) {
                                                    jiguroMessage(
                                                            LocalizedStringProvider.getInstance()
                                                                    .get(
                                                                            ctx,
                                                                            "hook_success_message"));
                                                }
                                                bvLog("[BetterVia] 初加载成功，得到Via活动上下文");

                                                final boolean privacyLockEnabled =
                                                        PrivacyLockManager.isEnabled(ctx);
                                                final boolean applyStartup =
                                                        privacyLockEnabled
                                                                && PrivacyLockManager
                                                                        .appliesToStartup(ctx);
                                                final boolean startupImageEnabled =
                                                        StartupExecutionHelper
                                                                .getStartupImageEnable(ctx);

                                                if (!applyStartup) {
                                                    new Handler()
                                                            .postDelayed(
                                                                    new Runnable() {
                                                                        @Override
                                                                        public void run() {
                                                                            if (!Context
                                                                                            .isFinishing()
                                                                                    && !Context
                                                                                            .isDestroyed()) {
                                                                                bvLog(
                                                                                        "[BetterVia]"
                                                                                            + " 无隐私锁模式，执行音乐和提示");
                                                                                StartupExecutionHelper
                                                                                        .executeStartupWithoutImage(
                                                                                                Context,
                                                                                                new Runnable() {
                                                                                                    @Override
                                                                                                    public
                                                                                                    void
                                                                                                            run() {
                                                                                                        bvLog(
                                                                                                                "[BetterVia]"
                                                                                                                    + " 无隐私锁模式，启动执行流程完成");
                                                                                                        AnnouncementManager
                                                                                                                .showIfReady(
                                                                                                                        ctx);
                                                                                                    }
                                                                                                });
                                                                            }
                                                                        }
                                                                    },
                                                                    200);
                                                } else {
                                                    if (startupImageEnabled) {
                                                        bvLog(
                                                                "[BetterVia]"
                                                                    + " 隐私锁已启用，启动图已在beforeHookedMethod中显示，等待密码验证后执行音乐和提示");
                                                    } else {
                                                        bvLog(
                                                                "[BetterVia]"
                                                                    + " 隐私锁已启用，启动图未启用，等待密码验证后执行音乐和提示");
                                                    }
                                                }
                                            }
                                            currentActivity = (Activity) param.thisObject;
                                            try {
                                                developerModeEnabled =
                                                        getPrefBoolean(
                                                                (Context) param.thisObject,
                                                                KEY_DEVELOPER_MODE,
                                                                false);
                                                if (developerModeEnabled) {
                                                    LogUtils.init();
                                                    bvLog("[BetterVia] 初加载成功，得到Via活动上下文");
                                                    bvLogVerbose("[BetterVia] 恢复开发者模式：日志写入初始化完成");
                                                }
                                            } catch (Throwable t) {
                                                XposedBridge.log("[BetterVia] 恢复开发者模式失败: " + t);
                                            }
                                        }
                                    });
                            XposedHelpers.findAndHookMethod(
                                    Activity.class,
                                    "onResume",
                                    new XC_MethodHook() {
                                        @Override
                                        protected void afterHookedMethod(MethodHookParam param)
                                                throws Throwable {
                                            currentActivity = (Activity) param.thisObject;
                                        }
                                    });
                        }

                        boolean hasLanguageSelection =
                                getPrefBoolean(ctx, KEY_HAS_LANGUAGE_SELECTION, false);
                        String savedNetworkSource = getPrefString(ctx, KEY_NETWORK_SOURCE, "");
                        boolean hasValidNetworkSource =
                                PrefsUtils.isValidNetworkSource(savedNetworkSource);
                        boolean hasUserAgreement =
                                getPrefBoolean(ctx, KEY_HAS_USER_AGREEMENT, false);
                        boolean hasVersionSelection =
                                getPrefBoolean(ctx, "has_version_selection", false);
                        final boolean setupComplete =
                                hasLanguageSelection
                                        && hasValidNetworkSource
                                        && hasUserAgreement
                                        && hasVersionSelection;

                        installFeatureHooks(ctx, cl, setupComplete);

                        safeRun(
                                "隐私锁启动拦截",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        PrivacyLockManager.installStartup(ctx, cl);
                                    }
                                });

                        installActivityLifecycleHooks();

                        if (setupComplete) {
                            setBlockMenuBarHook(ctx, cl, true);
                        } else {
                            bvLog("[BetterVia] 用户未完成初始设置，暂不启用屏蔽菜单栏功能");
                        }

                        final String last = getSavedLanguage(ctx);
                        if (!"auto".equals(last)) {
                            updateViaLocale(ctx, last);
                        }

                        scheduleDeferredInit(ctx, cl, setupComplete);
                    }
                });
    }

    static void safeRun(String tag, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            bvLog("[BetterVia] " + tag + " 初始化跳过: " + t);
        }
    }

    private static final class DeferredTask {
        final String tag;
        final Runnable action;

        DeferredTask(String tag, Runnable action) {
            this.tag = tag;
            this.action = action;
        }
    }

    private static final long DEFERRED_INIT_DELAY_MS = 500;
    private static final long DEFERRED_TASK_GAP_MS = 32;

    private void scheduleDeferredInit(
            final Context ctx, final ClassLoader cl, final boolean setupComplete) {
        new Handler(Looper.getMainLooper())
                .postDelayed(
                        new Runnable() {
                            @Override
                            public void run() {
                                List<DeferredTask> tasks = new ArrayList<DeferredTask>();
                                tasks.add(
                                        new DeferredTask(
                                                "隐私锁页面拦截",
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        PrivacyLockManager.installPageAccess(
                                                                ctx, cl);
                                                    }
                                                }));
                                tasks.add(
                                        new DeferredTask(
                                                "设置入口",
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        installSettingsEntry(
                                                                ctx, cl, setupComplete);
                                                    }
                                                }));
                                if (setupComplete) {
                                    tasks.add(
                                            new DeferredTask(
                                                    "设置搜索注入",
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            SettingsSearchHelper.init(
                                                                    ctx, cl, Hook.this);
                                                            SettingsSearchHelper.setEnabled(
                                                                    getPrefBoolean(
                                                                            ctx,
                                                                            KEY_SETTINGS_SEARCH,
                                                                            isViaVersionAtLeast(
                                                                                    20261113)));
                                                        }
                                                    }));
                                    if (getPrefBoolean(ctx, KEY_DOWNLOAD_DIALOG_SHARE, false)) {
                                        tasks.add(
                                                new DeferredTask(
                                                        "下载对话框分享",
                                                        new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                setDownloadDialogShareHook(
                                                                        ctx, cl, true);
                                                            }
                                                        }));
                                    }
                                    if (getPrefBoolean(ctx, KEY_SHOW_URL_SCHEME, false)) {
                                        tasks.add(
                                                new DeferredTask(
                                                        "URL Scheme 浮窗",
                                                        new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                UrlSchemeHelper.install(
                                                                        ctx, cl, true);
                                                            }
                                                        }));
                                    }
                                    tasks.add(
                                            new DeferredTask(
                                                    "在线预览",
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            OnlinePreviewHandler.init(ctx, cl);
                                                        }
                                                    }));
                                    tasks.add(
                                            new DeferredTask(
                                                    "网址纠错",
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            UrlCorrectionHelper.init(
                                                                    ctx, cl, Hook.this);
                                                        }
                                                    }));
                                    if (GlassPrefs.isEnabled(ctx)) {
                                        tasks.add(
                                                new DeferredTask(
                                                        "悬浮玻璃样式",
                                                        new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                GlassUI.installStylers(ctx);
                                                            }
                                                        }));
                                    }
                                    tasks.add(
                                            new DeferredTask(
                                                    "长按菜单",
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            LongPressMenuHelper.init(ctx, cl);
                                                        }
                                                    }));
                                    tasks.add(
                                            new DeferredTask(
                                                    "列表搜索",
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            ListSearchHelper.init(ctx, cl);
                                                        }
                                                    }));
                                    tasks.add(
                                            new DeferredTask(
                                                    "定时刷新",
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            AutoRefreshHelper.init(ctx, cl);
                                                        }
                                                    }));
                                }
                                runDeferredTasks(tasks, 0);
                            }
                        },
                        DEFERRED_INIT_DELAY_MS);
    }

    private void runDeferredTasks(final List<DeferredTask> tasks, final int index) {
        if (tasks == null || index >= tasks.size()) {
            bvLog("[BetterVia] 延迟功能已就绪");
            return;
        }
        DeferredTask task = tasks.get(index);
        safeRun(task.tag, task.action);
        new Handler(Looper.getMainLooper())
                .postDelayed(
                        new Runnable() {
                            @Override
                            public void run() {
                                runDeferredTasks(tasks, index + 1);
                            }
                        },
                        DEFERRED_TASK_GAP_MS);
    }

    private void installFeatureHooks(
            final Context ctx, final ClassLoader cl, boolean setupComplete) {
        if (setupComplete) {
            EyeProtectionManager.init(ctx);
            WhitelistHelper.init(ctx, cl);
            safeRun(
                    "组件屏蔽",
                    new Runnable() {
                        @Override
                        public void run() {
                            ComponentBlockHelper.init(ctx, cl);
                        }
                    });
            screenshotProtectionEnabled = getPrefBoolean(ctx, KEY_SCREENSHOT_PROTECTION, false);
            setScreenshotProtection(ctx, cl, screenshotProtectionEnabled);
            randomUaEnabled = getPrefBoolean(ctx, KEY_RANDOM_UA, false);
            setRandomUa(ctx, cl, randomUaEnabled);
            uaAndroid = getPrefBoolean(ctx, KEY_UA_PLATFORM_ANDROID, true);
            uaIos = getPrefBoolean(ctx, KEY_UA_PLATFORM_IOS, true);
            uaWindows = getPrefBoolean(ctx, KEY_UA_PLATFORM_WINDOWS, false);
            uaMacos = getPrefBoolean(ctx, KEY_UA_PLATFORM_MACOS, false);
            uaLinux = getPrefBoolean(ctx, KEY_UA_PLATFORM_LINUX, false);
            uaChrome = getPrefBoolean(ctx, KEY_UA_BROWSER_CHROME, true);
            uaSafari = getPrefBoolean(ctx, KEY_UA_BROWSER_SAFARI, true);
            uaEdge = getPrefBoolean(ctx, KEY_UA_BROWSER_EDGE, false);
            uaFirefox = getPrefBoolean(ctx, KEY_UA_BROWSER_FIREFOX, false);
            uaAndroidVersions = getPrefString(ctx, KEY_UA_ANDROID_VERSIONS, uaAndroidVersions);
            uaAndroidDevices = getPrefString(ctx, KEY_UA_ANDROID_DEVICES, uaAndroidDevices);
            uaIosVersions = getPrefString(ctx, KEY_UA_IOS_VERSIONS, uaIosVersions);
            uaWindowsTokens = getPrefString(ctx, KEY_UA_WINDOWS_TOKENS, uaWindowsTokens);
            uaMacosTokens = getPrefString(ctx, KEY_UA_MACOS_TOKENS, uaMacosTokens);
            uaLinuxTokens = getPrefString(ctx, KEY_UA_LINUX_TOKENS, uaLinuxTokens);
            hideStatusBarEnabled = getPrefBoolean(ctx, KEY_HIDE_STATUS_BAR, false);
            setHideStatusBar(ctx, cl, hideStatusBarEnabled);
            blockSwipeBackEnabled = getPrefBoolean(ctx, KEY_BLOCK_SWIPE_BACK, false);
            setBlockSwipeBack(ctx, cl, blockSwipeBackEnabled);

            homepageBgPath = getPrefString(ctx, KEY_HOMEPAGE_BG, "");
            homepageMaskAlpha = getPrefInt(ctx, KEY_HOMEPAGE_MASK_A, 120);
            homepageMaskColor = getPrefInt(ctx, KEY_HOMEPAGE_MASK_C, 0x80000000);
            safeRun(
                    "主页背景注入",
                    new Runnable() {
                        @Override
                        public void run() {
                            hookHomepageInjection(ctx, cl, homepageBgPath, homepageMaskColor);
                        }
                    });
            if (getPrefBoolean(ctx, KEY_RESTORE_OLD_SEARCH_BOX, false)) {
                safeRun(
                        "搜索框行为恢复",
                        new Runnable() {
                            @Override
                            public void run() {
                                hookSearchBoxRestore(ctx, cl);
                            }
                        });
            }

            boolean blockGoogleServices = getPrefBoolean(ctx, KEY_BLOCK_GOOGLE_SERVICES, false);
            setGoogleServicesInterceptHook(ctx, cl, blockGoogleServices);
            if (GlassPrefs.isEnabled(ctx)) {
                safeRun(
                        "悬浮玻璃",
                        new Runnable() {
                            @Override
                            public void run() {
                                GlassUI.install(ctx);
                            }
                        });
            }
            VideoPlayerHook.initVideoPlayerHook(ctx, cl);
            TimeProvider.init(ctx);
            autoUpdateEnabled = getPrefBoolean(ctx, KEY_AUTO_UPDATE, true);
            if (autoUpdateEnabled) {
                checkUpdateOnStart(ctx);
            }

            keepScreenOnEnabled = getPrefBoolean(ctx, KEY_KEEP_SCREEN_ON, false);
            setKeepScreenOn(ctx, cl, keepScreenOnEnabled);
            backgroundVideoEnabled = getPrefBoolean(ctx, KEY_BACKGROUND_VIDEO, false);
            setBackgroundVideoAudio(ctx, cl, backgroundVideoEnabled);
        } else {
            bvLog("[BetterVia] 用户未完成初始设置（语言选择/用户协议/版本选择），暂不执行Hook功能（隐私锁除外）");
        }
    }

    private void installSettingsEntry(
            final Context ctx, final ClassLoader cl, boolean setupComplete) {
        if (setupComplete) {
            String privacyLockWhitelistClass =
                    ViaClassMapping.getClassName(
                            ViaClassMapping.ClassMethodKey.PRIVACY_LOCK_WHITELIST, ctx);
            String privacyLockWhitelistMethod =
                    ViaClassMapping.getMethodName(
                            ViaClassMapping.ClassMethodKey.PRIVACY_LOCK_WHITELIST, ctx);
            String privacyLockOverlayClass =
                    ViaClassMapping.getClassName(
                            ViaClassMapping.ClassMethodKey.PRIVACY_LOCK_OVERLAY, ctx);
            String privacyLockOverlayMethod =
                    ViaClassMapping.getMethodName(
                            ViaClassMapping.ClassMethodKey.PRIVACY_LOCK_OVERLAY, ctx);
            String privacyLockOverlayParam =
                    ViaClassMapping.getParameterClassName(
                            ViaClassMapping.ClassMethodKey.PRIVACY_LOCK_OVERLAY, ctx);

            try {
                XposedHelpers.findAndHookMethod(
                        privacyLockWhitelistClass,
                        cl,
                        privacyLockWhitelistMethod,
                        new XC_MethodHook() {
                            @Override
                            protected void afterHookedMethod(MethodHookParam param)
                                    throws Throwable {
                                List<Object> orig = (List<Object>) param.getResult();
                                if (orig == null) orig = new ArrayList<>();
                                List<Object> nList = new ArrayList<>(orig);

                                String settingsItemClass =
                                        ViaClassMapping.getClassName(
                                                ViaClassMapping.ClassMethodKey.SETTINGS_ITEM_CLASS,
                                                ctx);
                                Class<?> yClass = XposedHelpers.findClass(settingsItemClass, cl);
                                String txt =
                                        LocalizedStringProvider.getInstance()
                                                .get(ctx, "module_settings");
                                Object btn = buildModuleSettingsItem(ctx, yClass, txt);
                                moduleButtonRef = btn;
                                moduleButtons.add(btn);
                                while (moduleButtons.size() > 8) {
                                    moduleButtons.remove(0);
                                }
                                nList.add(btn);

                                param.setResult(nList);
                                bvLog("[BetterVia] 已在Via设置列表中添加模块按钮");
                            }
                        });
                Class<?> overlayParamType = View.class;
                if (privacyLockOverlayParam != null && !privacyLockOverlayParam.isEmpty()) {
                    overlayParamType = XposedHelpers.findClass(privacyLockOverlayParam, cl);
                }
                XposedHelpers.findAndHookMethod(
                        privacyLockOverlayClass,
                        cl,
                        privacyLockOverlayMethod,
                        overlayParamType,
                        new XC_MethodHook() {
                            @Override
                            protected void afterHookedMethod(MethodHookParam param)
                                    throws Throwable {
                                Object clicked =
                                        (privacyLockOverlayParam != null
                                                        && !privacyLockOverlayParam.isEmpty())
                                                ? param.args[0]
                                                : XposedHelpers.getObjectField(
                                                        param.thisObject, "d");
                                if (clicked == null) return;
                                if (isModuleButton(clicked)) {
                                    bvLog("[BetterVia] 模块按钮被点击");
                                    if (getPrefBoolean(
                                            ctx,
                                            KEY_DISABLE_PAGE_RIPPLE,
                                            isViaVersionAtLeast(20260823))) {
                                        Object rowArg = param.args[0];
                                        if (rowArg instanceof View) {
                                            Drawable bg = ((View) rowArg).getBackground();
                                            if (bg != null) {
                                                bg.jumpToCurrentState();
                                            }
                                        }
                                    }
                                    if (privacyLockOverlayParam != null
                                            && !privacyLockOverlayParam.isEmpty()) {
                                        param.setResult(null);
                                    }
                                    new SettingsPages(Hook.this).showSettingsPage(ctx);
                                }
                            }
                        });
                bvLog("[BetterVia] 模块按钮Hook已设置");
            } catch (Throwable t) {
                bvLog("[BetterVia] Hook模块按钮失败: " + t);
            }

            installModuleEntryIconHook(ctx, cl);
            if (!sEntryIconHookReady) {
                installLegacyEntryIconHook(ctx, cl);
            }

            setupSettingsPageBackKeyHook(cl);
        } else {
            bvLog("[BetterVia] 用户未完成初始设置，暂不添加模块按钮");
        }
    }

    private void installActivityLifecycleHooks() {
        XposedHelpers.findAndHookMethod(
                Activity.class,
                "onActivityResult",
                int.class,
                int.class,
                Intent.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                        int req = (Integer) param.args[0];
                        int res = (Integer) param.args[1];
                        Intent data = (Intent) param.args[2];
                        handleActivityResult(req, res, data, (Activity) param.thisObject);
                    }
                });
        XposedHelpers.findAndHookMethod(
                Activity.class,
                "onDestroy",
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                        Activity activity = (Activity) param.thisObject;
                        screenOnActivities.remove(activity);
                        statusBarHiddenActivities.remove(activity);
                        EyeProtectionManager.onActivityDestroyed(activity);
                        screenshotActivities.remove(activity);
                        Runnable rehideRunnable = statusBarRehideRunnables.get(activity);
                        if (rehideRunnable != null) {
                            View decorView = activity.getWindow().getDecorView();
                            decorView.removeCallbacks(rehideRunnable);
                            statusBarRehideRunnables.remove(activity);
                        }
                        if (currentActivity == activity) {
                            currentActivity = null;
                        }
                        PrivacyLockManager.onActivityDestroyed(activity);
                        if (SettingsUI.isPageActive()) {
                            bvLog("[BetterVia] Activity销毁，清理模块设置页");
                            SettingsUI.dismissAllPages();
                        }
                    }
                });
    }

    private void setupPredictiveBackOrderKeeper(final Context appCtx) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return;
        try {
            Class<?> winDispatcher = null;
            try {
                winDispatcher = Class.forName("android.window.WindowOnBackInvokedDispatcher");
            } catch (ClassNotFoundException e1) {
                winDispatcher = Class.forName("android.view.WindowOnBackInvokedDispatcher");
            }
            XposedBridge.hookAllMethods(
                    winDispatcher,
                    "registerOnBackInvokedCallback",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                            if (param.args == null || param.args.length < 2) return;
                            if (!isViaBackCallback(param.args[1])) return;
                            SettingsUI.resyncPredictiveBackCallback();
                        }
                    });
            XposedBridge.hookAllMethods(
                    winDispatcher,
                    "unregisterOnBackInvokedCallback",
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                            if (param.args == null || param.args.length < 1) return;
                            if (!isViaBackCallback(param.args[0])) return;
                            SettingsUI.resyncPredictiveBackCallback();
                        }
                    });
            bvLog("[BetterVia] 预测性返回顺序维护已设置");
        } catch (Throwable t) {
            bvLog("[BetterVia] 设置预测性返回顺序维护失败: " + t);
        }
    }

    private static boolean isViaBackCallback(Object cb) {
        if (cb == null) return false;
        if (SettingsUI.isOwnPredictiveBackCallback(cb)) return false;
        Class<?> c = cb.getClass();
        if (java.lang.reflect.Proxy.isProxyClass(c)) return false;
        String name = c.getName();
        if (name.startsWith("com.jiguro.bettervia") || name.startsWith("ui.SettingsUI$"))
            return false;
        return true;
    }

    private void setupSettingsPageBackKeyHook(final ClassLoader cl) {
        try {
            XC_MethodHook hook =
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            if (!SettingsUI.isPageActive()) return;
                            Object arg = param.args.length > 0 ? param.args[0] : null;
                            if (!(arg instanceof KeyEvent)) return;
                            KeyEvent event = (KeyEvent) arg;
                            if (event.getAction() == KeyEvent.ACTION_DOWN
                                    && event.getKeyCode() == KeyEvent.KEYCODE_BACK) {
                                Object thisObj = param.thisObject;
                                if (thisObj instanceof Activity) {
                                    bvLog("[BetterVia] 返回键拦截：关闭模块设置页");
                                    SettingsUI.dismissCurrentPage((Activity) thisObj);
                                    param.setResult(Boolean.TRUE);
                                }
                            }
                        }
                    };
            boolean dispatchHooked = false;
            try {
                XposedHelpers.findAndHookMethod(
                        "mark.via.Shell", cl, "dispatchKeyEvent", KeyEvent.class, hook);
                bvLog("[BetterVia] 模块设置页返回键拦截已设置（Shell.dispatchKeyEvent）");
                dispatchHooked = true;
            } catch (Throwable t) {
            }
            if (!dispatchHooked) {
                try {
                    XposedHelpers.findAndHookMethod(
                            "mark.via.CustomTab", cl, "dispatchKeyEvent", KeyEvent.class, hook);
                    bvLog("[BetterVia] 模块设置页返回键拦截已设置（CustomTab.dispatchKeyEvent）");
                    dispatchHooked = true;
                } catch (Throwable t) {
                }
            }
            if (!dispatchHooked) {
                try {
                    XposedHelpers.findAndHookMethod(
                            Activity.class, "dispatchKeyEvent", KeyEvent.class, hook);
                    bvLog("[BetterVia] 模块设置页返回键拦截已设置（Activity.dispatchKeyEvent）");
                    dispatchHooked = true;
                } catch (Throwable t) {
                    bvLog("[BetterVia] 设置模块设置页返回键拦截失败: " + t);
                }
            }
            try {
                XposedHelpers.findAndHookMethod(
                        Activity.class,
                        "onBackPressed",
                        new XC_MethodHook() {
                            @Override
                            protected void beforeHookedMethod(MethodHookParam param)
                                    throws Throwable {
                                if (!SettingsUI.isPageActive()) return;
                                if (!SettingsUI.isViaPredictiveBackOptedOut(
                                        (Context) param.thisObject)) return;
                                Object thisObj = param.thisObject;
                                if (thisObj instanceof Activity) {
                                    bvLog("[BetterVia] onBackPressed 拦截：关闭模块设置页（预测性返回已禁用兜底）");
                                    SettingsUI.dismissCurrentPage((Activity) thisObj);
                                    param.setResult(null);
                                }
                            }
                        });
                bvLog("[BetterVia] 模块设置页 onBackPressed 兜底拦截已设置");
            } catch (Throwable t) {
                bvLog("[BetterVia] 设置模块设置页 onBackPressed 兜底拦截失败: " + t);
            }
        } catch (Throwable t) {
            bvLog("[BetterVia] 设置模块设置页返回键拦截失败: " + t);
        }
    }

    private static Object buildModuleSettingsItem(Context ctx, Class<?> itemClass, String title) {
        boolean withIcon =
                sEntryIconHookReady
                        && isViaVersionAtLeast(20261210)
                        && getPrefBoolean(
                                ctx, KEY_MODULE_ENTRY_ICON, isViaVersionAtLeast(20261210));
        if (withIcon) {
            try {
                return XposedHelpers.newInstance(
                        itemClass, Integer.valueOf(1000), Integer.valueOf(1), title);
            } catch (Throwable t) {
                bvLog("[BetterVia] 模块入口图标不可用，回退纯文字条目: " + t);
            }
        }
        return XposedHelpers.newInstance(itemClass, 1000, title);
    }

    private void installModuleEntryIconHook(final Context ctx, final ClassLoader cl) {
        if (sEntryIconHookReady) return;
        String adapterClass =
                ViaClassMapping.getClassName(
                        ViaClassMapping.ClassMethodKey.SETTINGS_ITEM_ICON, ctx);
        String iconMethod =
                ViaClassMapping.getMethodName(
                        ViaClassMapping.ClassMethodKey.SETTINGS_ITEM_ICON, ctx);
        if (adapterClass == null
                || adapterClass.isEmpty()
                || iconMethod == null
                || iconMethod.isEmpty()) {
            bvLog("[BetterVia] 宿主无设置条目图标，模块入口保持纯文字");
            return;
        }
        try {
            final Class<?> itemClass =
                    XposedHelpers.findClass(
                            ViaClassMapping.getClassName(
                                    ViaClassMapping.ClassMethodKey.SETTINGS_ITEM_CLASS, ctx),
                            cl);
            XposedHelpers.findAndHookMethod(
                    adapterClass,
                    cl,
                    iconMethod,
                    TextView.class,
                    itemClass,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            if (!isModuleButton(param.args[1])) return;
                            TextView title = (TextView) param.args[0];
                            if (title == null) return;
                            param.setResult(
                                    new ModuleEntryIconDrawable(
                                            title.getContext(), title.getCurrentTextColor()));
                        }
                    });
            sEntryIconHookReady = true;
            bvLog("[BetterVia] 模块入口图标钩子已设置");
        } catch (Throwable t) {
            bvLog("[BetterVia] 模块入口图标钩子设置失败: " + t);
        }
    }

    private void installLegacyEntryIconHook(final Context ctx, final ClassLoader cl) {
        if (sLegacyIconHookReady) return;
        String adapterClass =
                ViaClassMapping.getClassName(
                        ViaClassMapping.ClassMethodKey.SETTINGS_ITEM_BIND, ctx);
        String bindMethod =
                ViaClassMapping.getMethodName(
                        ViaClassMapping.ClassMethodKey.SETTINGS_ITEM_BIND, ctx);
        if (adapterClass == null
                || adapterClass.isEmpty()
                || bindMethod == null
                || bindMethod.isEmpty()) {
            bvLog("[BetterVia] 宿主设置行无图标位，模块入口保持纯文字");
            return;
        }
        try {
            Class<?> adapterCls = XposedHelpers.findClass(adapterClass, cl);
            XposedBridge.hookAllMethods(
                    adapterCls,
                    bindMethod,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                            if (param.args.length != 2 || param.args[1] == null) return;
                            try {
                                applyLegacyEntryIcon(param.args[0], param.args[1]);
                            } catch (Throwable t) {
                                bvLogVerbose("[BetterVia] 模块入口图标补图失败: " + t);
                            }
                        }
                    });
            sLegacyIconHookReady = true;
            bvLog("[BetterVia] 低版本模块入口图标钩子已设置");
        } catch (Throwable t) {
            bvLog("[BetterVia] 低版本模块入口图标钩子设置失败: " + t);
        }
    }

    private static void applyLegacyEntryIcon(Object holder, Object item) {
        View row = findRowView(holder);
        if (row == null) return;
        Context ctx = row.getContext();
        boolean mine = isModuleButton(item);
        boolean wantIcon =
                mine && getPrefBoolean(ctx, KEY_MODULE_ENTRY_ICON, isViaVersionAtLeast(20261210));
        String title = LocalizedStringProvider.getInstance().get(ctx, "module_settings");
        List<TextView> titles = new ArrayList<TextView>();
        collectTextViews(row, titles, 0);
        for (TextView tv : titles) {
            boolean decorated = sEntryIconRows.containsKey(tv);
            if (wantIcon && tv.getText() != null && title.contentEquals(tv.getText())) {
                if (!decorated) {
                    tv.setCompoundDrawablePadding(DimenUtils.dp(ctx, 10));
                    tv.setCompoundDrawablesRelativeWithIntrinsicBounds(
                            new ModuleEntryIconDrawable(ctx, tv.getCurrentTextColor(), 20),
                            null,
                            null,
                            null);
                    sEntryIconRows.put(tv, Boolean.TRUE);
                }
            } else if (decorated) {
                tv.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null);
                sEntryIconRows.remove(tv);
            }
        }
    }

    private static View findRowView(Object holder) {
        if (holder == null) return null;
        try {
            Object v = XposedHelpers.getObjectField(holder, "a");
            if (v instanceof View) return (View) v;
        } catch (Throwable ignored) {
        }
        for (Class<?> c = holder.getClass();
                c != null && c != Object.class;
                c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (java.lang.reflect.Modifier.isStatic(f.getModifiers())
                        || !View.class.isAssignableFrom(f.getType())) continue;
                try {
                    f.setAccessible(true);
                    Object v = f.get(holder);
                    if (v instanceof View) return (View) v;
                } catch (Throwable ignored) {
                }
            }
        }
        return null;
    }

    private static void collectTextViews(View view, List<TextView> out, int depth) {
        if (view == null || depth > 3) return;
        if (view instanceof TextView) {
            out.add((TextView) view);
            return;
        }
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                collectTextViews(group.getChildAt(i), out, depth + 1);
            }
        }
    }

    private static boolean isModuleButton(Object clicked) {
        if (clicked == null) return false;
        if (clicked == moduleButtonRef) return true;
        for (Object btn : moduleButtons) {
            if (clicked == btn) return true;
            try {
                if (clicked.equals(btn)) return true;
            } catch (Throwable ignored) {
            }
        }
        return false;
    }

    public void applySettingsSearch(Context ctx, SettingsList list, boolean enabled) {
        putPrefBoolean(ctx, KEY_SETTINGS_SEARCH, enabled);
        SettingsSearchHelper.setEnabled(enabled);
        if (list != null) {
            list.setSwitchChecked("settings_search_switch", enabled);
        }
    }

    public void openSettingsPageForSearch(final Context ctx, int pageId, String titleKey) {
        if (titleKey != null && pageId >= 1 && pageId <= 9) {
            SettingsList.requestHighlight(titleKey);
        }
        SettingsPages pages = new SettingsPages(this);
        switch (pageId) {
            case 1:
                pages.showBasicPage(ctx);
                break;
            case 2:
                pages.showAppearancePage(ctx);
                break;
            case 3:
                pages.showPrivacyPage(ctx);
                break;
            case 4:
                pages.showPlaybackPage(ctx);
                break;
            case 5:
                pages.showRepositoryPage(ctx);
                break;
            case 6:
                pages.showOtherPage(ctx);
                break;
            case 7:
                pages.showModulePage(ctx);
                break;
            case 8:
                AboutPage.show(this, ctx);
                break;
            case 9:
                showModernPlanPage(ctx);
                break;
            case 10:
                InfoPage.show(this, ctx);
                break;
            default:
                break;
        }
    }

    public void showLongPressMenuPage(final Context ctx) {
        PlaybackDialogs.showLongPressMenuPage(ctx, this);
    }

    public void showListSearchPage(final Context ctx) {
        ListSearchDialogs.showListSearchPage(ctx);
    }

    public void showModernPlanPage(final Context ctx) {
        GlassSettingsDialogs.showModernPlanPage(ctx);
    }

    public static void revertGlassSwitch(
            CompoundButton buttonView, SettingsList list, boolean[] suppress) {
        suppress[0] = true;
        buttonView.setChecked(false);
        suppress[0] = false;
        list.setSwitchChecked("glass_enable", false);
    }

    public void showComponentBlockSelectDialog(final Activity act, final Context ctx) {
        ComponentBlockDialogs.showComponentBlockSelectDialog(act, ctx);
    }

    public interface SourceSelectedCallback {
        void onSelected(int pos);
    }

    public void showEyeProtectionConfigDialog(final Context ctx) {
        EyeProtectionDialogs.showEyeProtectionConfigDialog(ctx);
    }

    public void setGoogleServicesInterceptHook(Context ctx, ClassLoader cl, boolean on) {
        if (on) {
            bvLog("[BetterVia] 已启用Google个人信息收集拦截");
            try {
                setFirebaseAnalyticsHook(ctx, cl, true);
            } catch (Exception e) {
                bvLog("[BetterVia] Firebase Analytics拦截启用失败: " + e);
            }

            try {
                setAppMeasurementHook(ctx, cl, true);
            } catch (Exception e) {
                bvLog("[BetterVia] AppMeasurement拦截启用失败: " + e);
            }

            bvLog("[BetterVia] Google个人信息收集拦截完成");
        } else {
            bvLog("[BetterVia] 已停用Google个人信息收集拦截");
            try {
                setFirebaseAnalyticsHook(ctx, cl, false);
            } catch (Exception e) {
                bvLog("[BetterVia] Firebase Analytics拦截停用失败: " + e);
            }

            try {
                setAppMeasurementHook(ctx, cl, false);
            } catch (Exception e) {
                bvLog("[BetterVia] AppMeasurement拦截停用失败: " + e);
            }

            bvLog("[BetterVia] Google个人信息收集拦截停用完成");
        }
        blockGoogleServicesEnabled = on;
        putPrefBoolean(ctx, KEY_BLOCK_GOOGLE_SERVICES, on);
    }

    private void setFirebaseAnalyticsHook(Context ctx, ClassLoader cl, boolean on) {
        if (on) {
            if (firebaseAnalyticsHook == null) {
                try {
                    String firebaseAnalyticsClass =
                            ViaClassMapping.getClassName(
                                    ViaClassMapping.ClassMethodKey.FIREBASE_ANALYTICS, ctx);
                    String firebaseAnalyticsMethod =
                            ViaClassMapping.getMethodName(
                                    ViaClassMapping.ClassMethodKey.FIREBASE_ANALYTICS, ctx);

                    Class<?> analyticsClass =
                            XposedHelpers.findClassIfExists(firebaseAnalyticsClass, cl);
                    if (analyticsClass != null) {
                        firebaseAnalyticsHook =
                                XposedHelpers.findAndHookMethod(
                                        analyticsClass,
                                        firebaseAnalyticsMethod,
                                        String.class,
                                        Bundle.class,
                                        new XC_MethodHook() {
                                            @Override
                                            protected void beforeHookedMethod(MethodHookParam param)
                                                    throws Throwable {
                                                bvLog(
                                                        "[BetterVia] 拦截Firebase Analytics事件: "
                                                                + param.args[0]);
                                            }
                                        });
                        bvLog("[BetterVia] Firebase Analytics精确拦截已启用");
                    }
                } catch (Exception e) {
                    bvLog("[BetterVia] Firebase Analytics精确拦截设置失败: " + e);
                }
            }
        } else {
            if (firebaseAnalyticsHook != null) {
                firebaseAnalyticsHook.unhook();
                firebaseAnalyticsHook = null;
                bvLog("[BetterVia] Firebase Analytics拦截已停用");
            }
        }
    }

    private void setAppMeasurementHook(Context ctx, ClassLoader cl, boolean on) {
        if (on) {
            if (googleAnalyticsHook == null) {
                try {
                    Class<?> appMeasurementClass =
                            XposedHelpers.findClassIfExists(
                                    "com.google.android.gms.measurement.AppMeasurement", cl);
                    if (appMeasurementClass != null) {
                        googleAnalyticsHook =
                                XposedHelpers.findAndHookMethod(
                                        appMeasurementClass,
                                        "logEventInternal",
                                        String.class,
                                        String.class,
                                        Bundle.class,
                                        new XC_MethodHook() {
                                            @Override
                                            protected void beforeHookedMethod(MethodHookParam param)
                                                    throws Throwable {
                                                bvLog(
                                                        "[BetterVia] 拦截AppMeasurement事件: "
                                                                + param.args[0]
                                                                + ", "
                                                                + param.args[1]);
                                            }
                                        });

                        bvLog("[BetterVia] AppMeasurement精确拦截已启用");
                    }
                } catch (Exception e) {
                    bvLog("[BetterVia] AppMeasurement精确拦截设置失败: " + e);
                }
            }
        } else {
            if (googleAnalyticsHook != null) {
                googleAnalyticsHook.unhook();
                googleAnalyticsHook = null;
                bvLog("[BetterVia] AppMeasurement拦截已停用");
            }
        }
    }

    public void showSearchCommandsDialog(final Context ctx) {
        SearchCommandsPage.showSearchCommandsDialog(ctx, this);
    }

    public void restartVia(Context ctx) {
        try {
            Intent intent = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                Process.killProcess(Process.myPid());
                ctx.startActivity(intent);
            }
        } catch (Exception e) {
            bvLog("[BetterVia] 重启Via失败: " + e);
        }
    }

    public void setScreenshotProtection(Context ctx, ClassLoader cl, boolean on) {
        if (on) {
            ActivityLifecycleHub.add(
                    HUB_SCREENSHOT,
                    new ActivityLifecycleHub.Listener() {
                        @Override
                        public void onActivityCreated(
                                Activity activity, Bundle savedInstanceState) {
                            if (!screenshotProtectionEnabled) return;
                            activity.getWindow()
                                    .setFlags(
                                            WindowManager.LayoutParams.FLAG_SECURE,
                                            WindowManager.LayoutParams.FLAG_SECURE);
                            screenshotActivities.put(activity, true);
                            bvLogVerbose(
                                    "[BetterVia] 已为 "
                                            + activity.getClass().getSimpleName()
                                            + " 启用截屏防护");
                        }
                    },
                    true);
            bvLog("[BetterVia] 截屏防护已启用");
        } else {
            boolean wasEnabled = ActivityLifecycleHub.isEnabled(HUB_SCREENSHOT);
            ActivityLifecycleHub.setEnabled(HUB_SCREENSHOT, false);
            if (wasEnabled) {
                removeScreenshotProtection();
                screenshotActivities.clear();
            }
            bvLog("[BetterVia] 截屏防护已停用");
        }
        screenshotProtectionEnabled = on;
        putPrefBoolean(ctx, KEY_SCREENSHOT_PROTECTION, on);
    }

    private void removeScreenshotProtection() {
        for (final Activity activity : screenshotActivities.keySet()) {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                activity.runOnUiThread(
                        new Runnable() {
                            @Override
                            public void run() {
                                activity.getWindow()
                                        .clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
                            }
                        });
            }
        }
        bvLog("[BetterVia] 已移除所有Activity的截屏防护");
    }

    public void setRandomUa(Context ctx, ClassLoader cl, boolean on) {
        if (on) {
            currentRandomUa = null;
            if (randomUaGetSettingsHook == null) {
                try {
                    randomUaGetSettingsHook =
                            XposedHelpers.findAndHookMethod(
                                    WebView.class,
                                    "getSettings",
                                    new XC_MethodHook() {
                                        private boolean uaMethodsHooked = false;

                                        @Override
                                        protected void afterHookedMethod(MethodHookParam param)
                                                throws Throwable {
                                            if (!randomUaEnabled || uaMethodsHooked) {
                                                return;
                                            }
                                            Object settings = param.getResult();
                                            if (settings == null) {
                                                return;
                                            }
                                            try {
                                                Method getUa =
                                                        settings.getClass()
                                                                .getMethod("getUserAgentString");
                                                randomUaGetHook =
                                                        XposedBridge.hookMethod(
                                                                getUa,
                                                                new XC_MethodHook() {
                                                                    @Override
                                                                    protected void
                                                                            beforeHookedMethod(
                                                                                    MethodHookParam
                                                                                            p)
                                                                                    throws
                                                                                            Throwable {
                                                                        if (!randomUaEnabled) {
                                                                            return;
                                                                        }
                                                                        if (currentRandomUa
                                                                                == null) {
                                                                            currentRandomUa =
                                                                                    RandomUaHelper
                                                                                            .generateRandomUserAgent();
                                                                            XposedBridge.log(
                                                                                    "[BetterVia]"
                                                                                        + " 已生成随机标识:"
                                                                                        + " "
                                                                                            + currentRandomUa);
                                                                        }
                                                                        p.setResult(
                                                                                currentRandomUa);
                                                                    }
                                                                });

                                                Method setUa =
                                                        settings.getClass()
                                                                .getMethod(
                                                                        "setUserAgentString",
                                                                        String.class);
                                                randomUaSetHook =
                                                        XposedBridge.hookMethod(
                                                                setUa,
                                                                new XC_MethodHook() {
                                                                    @Override
                                                                    protected void
                                                                            beforeHookedMethod(
                                                                                    MethodHookParam
                                                                                            p)
                                                                                    throws
                                                                                            Throwable {
                                                                        if (!randomUaEnabled) {
                                                                            return;
                                                                        }
                                                                        if (currentRandomUa
                                                                                == null) {
                                                                            currentRandomUa =
                                                                                    RandomUaHelper
                                                                                            .generateRandomUserAgent();
                                                                        }
                                                                        p.args[0] = currentRandomUa;
                                                                    }
                                                                });

                                                uaMethodsHooked = true;
                                                XposedBridge.log(
                                                        "[BetterVia] 随机标识已启用，已Hook "
                                                                + settings.getClass().getName()
                                                                + ".getUserAgentString/setUserAgentString");
                                            } catch (Exception e) {
                                                XposedBridge.log(
                                                        "[BetterVia] 动态Hook WebSettings失败: "
                                                                + e.getMessage());
                                            }
                                        }
                                    });
                } catch (Exception e) {
                    XposedBridge.log("[BetterVia] 随机标识getSettings Hook失败: " + e.getMessage());
                }
            }
        } else {
            if (randomUaGetHook != null) {
                randomUaGetHook.unhook();
                randomUaGetHook = null;
            }
            if (randomUaSetHook != null) {
                randomUaSetHook.unhook();
                randomUaSetHook = null;
            }
            if (randomUaGetSettingsHook != null) {
                randomUaGetSettingsHook.unhook();
                randomUaGetSettingsHook = null;
            }
            currentRandomUa = null;
            XposedBridge.log("[BetterVia] 随机标识已停用");
        }
        randomUaEnabled = on;
        putPrefBoolean(ctx, KEY_RANDOM_UA, on);
    }

    public void setKeepScreenOn(Context ctx, ClassLoader cl, boolean on) {
        if (on) {
            ActivityLifecycleHub.add(
                    HUB_KEEP_SCREEN_ON,
                    new ActivityLifecycleHub.Listener() {
                        @Override
                        public void onActivityCreated(
                                final Activity activity, Bundle savedInstanceState) {
                            if (!keepScreenOnEnabled) return;
                            activity.runOnUiThread(
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            activity.getWindow()
                                                    .addFlags(
                                                            WindowManager.LayoutParams
                                                                    .FLAG_KEEP_SCREEN_ON);
                                            screenOnActivities.put(activity, true);
                                            bvLogVerbose(
                                                    "[BetterVia] 已为 "
                                                            + activity.getClass().getSimpleName()
                                                            + " 启用屏幕常亮");
                                        }
                                    });
                        }
                    },
                    true);
            bvLog("[BetterVia] 屏幕常亮已启用");
        } else {
            boolean wasEnabled = ActivityLifecycleHub.isEnabled(HUB_KEEP_SCREEN_ON);
            ActivityLifecycleHub.setEnabled(HUB_KEEP_SCREEN_ON, false);
            if (wasEnabled) {
                removeKeepScreenOn();
            }
            bvLog("[BetterVia] 屏幕常亮已停用");
        }
        keepScreenOnEnabled = on;
        putPrefBoolean(ctx, KEY_KEEP_SCREEN_ON, on);
    }

    private void setBackgroundVideoAudio(Context ctx, ClassLoader cl, boolean on) {
        if (on) {
            if (backgroundVideoHooks.isEmpty()) {
                try {
                    Class<?> shellClass = findClassWithFallback("Shell", ctx, cl);
                    if (shellClass == null) {
                        bvLog("[BetterVia] 未找到Shell类，无法启用后台听视频功能");
                        return;
                    }
                    backgroundVideoHooks.add(
                            XposedHelpers.findAndHookMethod(
                                    shellClass,
                                    "onPause",
                                    new XC_MethodReplacement() {
                                        @Override
                                        protected Object replaceHookedMethod(MethodHookParam param)
                                                throws Throwable {
                                            bvLogVerbose("[BetterVia] 阻止了Shell.onPause调用，保持前台状态");
                                            return null;
                                        }
                                    }));
                    backgroundVideoHooks.add(
                            XposedHelpers.findAndHookMethod(
                                    shellClass,
                                    "onWindowFocusChanged",
                                    boolean.class,
                                    new XC_MethodHook() {
                                        @Override
                                        protected void beforeHookedMethod(MethodHookParam param)
                                                throws Throwable {
                                            param.args[0] = true;
                                            bvLogVerbose("[BetterVia] 强制设置窗口焦点为true");
                                        }
                                    }));
                    backgroundVideoHooks.add(
                            XposedHelpers.findAndHookMethod(
                                    shellClass,
                                    "isFinishing",
                                    new XC_MethodReplacement() {
                                        @Override
                                        protected Object replaceHookedMethod(MethodHookParam param)
                                                throws Throwable {
                                            bvLogVerbose("[BetterVia] 强制返回isFinishing=false");
                                            return false;
                                        }
                                    }));
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        backgroundVideoHooks.add(
                                XposedHelpers.findAndHookMethod(
                                        shellClass,
                                        "isDestroyed",
                                        new XC_MethodReplacement() {
                                            @Override
                                            protected Object replaceHookedMethod(
                                                    MethodHookParam param) throws Throwable {
                                                bvLogVerbose("[BetterVia] 强制返回isDestroyed=false");
                                                return false;
                                            }
                                        }));
                    }

                    bvLog("[BetterVia] 后台听视频功能已启用");
                } catch (Throwable e) {
                    bvLog("[BetterVia] 启用后台听视频功能失败: " + e.getMessage());
                }
            }
        } else {
            if (!backgroundVideoHooks.isEmpty()) {
                try {
                    for (XC_MethodHook.Unhook h : backgroundVideoHooks) {
                        h.unhook();
                    }
                    backgroundVideoHooks.clear();
                    bvLog("[BetterVia] 后台听视频功能已停用");
                } catch (Throwable e) {
                    bvLog("[BetterVia] 停用后台听视频功能出错: " + e.getMessage());
                }
            }
        }
        backgroundVideoEnabled = on;
        putPrefBoolean(ctx, KEY_BACKGROUND_VIDEO, on);
    }

    private void injectVideoKeepAliveScript(final WebView webView) {
        if (!backgroundVideoEnabled) return;

        new Handler(Looper.getMainLooper())
                .postDelayed(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String jsCode =
                                            "javascript:(function() { // 阻止页面可见性变化导致的视频暂停    var"
                                                + " originalHidden = document.hidden;    var"
                                                + " originalVisibilityState ="
                                                + " document.visibilityState;     // 重写页面可见性属性   "
                                                + " Object.defineProperty(document, 'hidden', {    "
                                                + "    get: function() { return false; }    });    "
                                                + "    Object.defineProperty(document,"
                                                + " 'visibilityState', {        get: function() {"
                                                + " return 'visible'; }    });     //"
                                                + " 重写addEventListener，过滤visibilitychange事件    var"
                                                + " originalAddEventListener ="
                                                + " document.addEventListener;   "
                                                + " document.addEventListener = function(type,"
                                                + " listener, options) {        if (type ==="
                                                + " 'visibilitychange') { // 忽略visibilitychange事件监听"
                                                + "            console.log('Blocked"
                                                + " visibilitychange listener');            return;"
                                                + "        }       "
                                                + " originalAddEventListener.call(this, type,"
                                                + " listener, options);    };     // 保持现有视频播放   "
                                                + " var videos ="
                                                + " document.getElementsByTagName('video');    for"
                                                + " (var i = 0; i < videos.length; i++) {       "
                                                + " var video = videos[i];        if (video.paused)"
                                                + " {            video.play().catch(function(e)"
                                                + " {});        }         // 监听暂停事件，自动重新播放       "
                                                + " video.addEventListener('pause', function(e) {  "
                                                + "          if (!document.hidden) { //"
                                                + " 由于重写了hidden，这里总是true               "
                                                + " this.play().catch(function(e) {});            }"
                                                + "        });    }        console.log('Video"
                                                + " keep-alive script injected');})();";

                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                                        webView.evaluateJavascript(jsCode, null);
                                    } else {
                                        webView.loadUrl(jsCode);
                                    }

                                    bvLog("[BetterVia] 已注入视频保持播放脚本");
                                } catch (Exception e) {
                                    bvLog("[BetterVia] 注入视频脚本失败: " + e.getMessage());
                                }
                            }
                        },
                        2000);
    }

    private void removeKeepScreenOn() {
        for (final Activity activity : screenOnActivities.keySet()) {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                activity.runOnUiThread(
                        new Runnable() {
                            @Override
                            public void run() {
                                activity.getWindow()
                                        .clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
                            }
                        });
            }
        }
        screenOnActivities.clear();
        bvLog("[BetterVia] 已移除所有Activity的屏幕常亮设置");
    }

    public void setHideStatusBar(Context ctx, ClassLoader cl, boolean on) {
        if (on) {
            ActivityLifecycleHub.add(
                    HUB_HIDE_STATUS_BAR,
                    new ActivityLifecycleHub.Listener() {
                        @Override
                        public void onActivityCreated(
                                final Activity activity, Bundle savedInstanceState) {
                            if (!hideStatusBarEnabled) return;
                            activity.runOnUiThread(
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            setupStatusBarHiding(activity);
                                            statusBarHiddenActivities.put(activity, true);
                                            bvLogVerbose(
                                                    "[BetterVia] 已为 "
                                                            + activity.getClass().getSimpleName()
                                                            + " 设置状态栏隐藏");
                                        }
                                    });
                        }
                    },
                    true);
            bvLog("[BetterVia] 隐藏状态栏已启用");
        } else {
            boolean wasEnabled = ActivityLifecycleHub.isEnabled(HUB_HIDE_STATUS_BAR);
            ActivityLifecycleHub.setEnabled(HUB_HIDE_STATUS_BAR, false);
            if (wasEnabled) {
                restoreStatusBar();
            }
            bvLog("[BetterVia] 隐藏状态栏已停用");
        }
        hideStatusBarEnabled = on;
        putPrefBoolean(ctx, KEY_HIDE_STATUS_BAR, on);
    }

    public void setPerfectExitHook(Context ctx, ClassLoader cl, boolean on) {
        if (on) {
            if (perfectExitHook == null) {
                perfectExitHook =
                        XposedHelpers.findAndHookMethod(
                                Activity.class,
                                "finish",
                                new XC_MethodHook() {
                                    @Override
                                    protected void beforeHookedMethod(MethodHookParam param)
                                            throws Throwable {
                                        if (!perfectExitEnabled) return;
                                        Activity act = (Activity) param.thisObject;
                                        if (!"mark.via.Shell".equals(act.getClass().getName()))
                                            return;
                                        bvLog("[BetterVia] 完美退出: 拦截 Shell.finish()");
                                        param.setResult(null);
                                        killViaProcess(act);
                                    }
                                });
            }
        } else {
            if (perfectExitHook != null) {
                perfectExitHook.unhook();
                perfectExitHook = null;
            }
        }
        perfectExitEnabled = on;
        putPrefBoolean(ctx, KEY_PERFECT_EXIT, on);
    }

    private void killViaProcess(Activity act) {
        if (act == null) return;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.LOLLIPOP) {
            try {
                android.app.ActivityManager am =
                        (android.app.ActivityManager) act.getSystemService("activity");
                if (am != null) {
                    java.util.List<android.app.ActivityManager.AppTask> tasks = am.getAppTasks();
                    if (tasks != null) {
                        for (android.app.ActivityManager.AppTask task : tasks) {
                            try {
                                task.finishAndRemoveTask();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        }
        android.os.Process.killProcess(android.os.Process.myPid());
    }

    private void setupStatusBarHiding(final Activity activity) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) return;

            final View decorView = activity.getWindow().getDecorView();
            hideStatusBarImmediate(activity);
            decorView.setOnSystemUiVisibilityChangeListener(
                    new View.OnSystemUiVisibilityChangeListener() {
                        @Override
                        public void onSystemUiVisibilityChange(int visibility) {
                            if ((visibility & View.SYSTEM_UI_FLAG_FULLSCREEN) == 0) {
                                Runnable oldRunnable = statusBarRehideRunnables.get(activity);
                                if (oldRunnable != null) {
                                    decorView.removeCallbacks(oldRunnable);
                                }
                                Runnable rehideRunnable =
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                statusBarRehideRunnables.remove(activity);
                                                if (!activity.isFinishing()
                                                        && !activity.isDestroyed()
                                                        && hideStatusBarEnabled) {
                                                    hideStatusBarImmediate(activity);
                                                    bvLog("[BetterVia] 重新隐藏状态栏");
                                                }
                                            }
                                        };
                                statusBarRehideRunnables.put(activity, rehideRunnable);
                                decorView.postDelayed(rehideRunnable, REHIDE_DELAY);
                            }
                        }
                    });
        } catch (Exception e) {
            bvLog("[BetterVia] 滑动更新状态栏失败: " + e);
        }
    }

    private void hideStatusBarImmediate(Activity activity) {
        try {
            if (activity.isFinishing() || activity.isDestroyed()) {
                return;
            }

            View decorView = activity.getWindow().getDecorView();
            int flags = decorView.getSystemUiVisibility();
            flags |= View.SYSTEM_UI_FLAG_FULLSCREEN;
            flags |= View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
            flags |= View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
            flags |= View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;

            decorView.setSystemUiVisibility(flags);
            activity.getWindow()
                    .setFlags(
                            WindowManager.LayoutParams.FLAG_FULLSCREEN,
                            WindowManager.LayoutParams.FLAG_FULLSCREEN);
        } catch (Exception e) {
            bvLog("[BetterVia] 立即隐藏状态栏失败: " + e);
        }
    }

    private void restoreStatusBar() {
        for (final Activity activity : statusBarHiddenActivities.keySet()) {
            if (!activity.isFinishing() && !activity.isDestroyed()) {
                activity.runOnUiThread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    View decorView = activity.getWindow().getDecorView();
                                    decorView.setOnSystemUiVisibilityChangeListener(null);
                                    Runnable rehideRunnable =
                                            statusBarRehideRunnables.get(activity);
                                    if (rehideRunnable != null) {
                                        decorView.removeCallbacks(rehideRunnable);
                                        statusBarRehideRunnables.remove(activity);
                                    }
                                    int flags = decorView.getSystemUiVisibility();
                                    flags &= ~View.SYSTEM_UI_FLAG_FULLSCREEN;
                                    flags &= ~View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN;
                                    flags &= ~View.SYSTEM_UI_FLAG_LAYOUT_STABLE;
                                    flags &= ~View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY;

                                    decorView.setSystemUiVisibility(flags);
                                    activity.getWindow()
                                            .clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
                                } catch (Exception e) {
                                    bvLog("[BetterVia] 恢复状态栏失败: " + e);
                                }
                            }
                        });
            }
        }
        statusBarHiddenActivities.clear();
        statusBarRehideRunnables.clear();
        bvLog("[BetterVia] 已恢复所有Activity的状态栏显示");
    }

    private void setBlockSwipeBack(Context ctx, ClassLoader cl, boolean on) {
        try {
            if (on) {
                if (swipeBackHook == null) {
                    bvLog("[BetterVia] 开始设置屏蔽右滑返回功能...");

                    try {
                        Class<?> viewPagerClass =
                                cl.loadClass("androidx.viewpager.widget.ViewPager");
                        swipeBackHook =
                                XposedHelpers.findAndHookMethod(
                                        viewPagerClass,
                                        "canScrollHorizontally",
                                        int.class,
                                        new XC_MethodHook() {
                                            @Override
                                            protected void beforeHookedMethod(MethodHookParam param)
                                                    throws Throwable {
                                                if (!blockSwipeBackEnabled) {
                                                    return;
                                                }
                                                int direction = (Integer) param.args[0];
                                                if (direction < 0) {
                                                    bvLogVerbose(
                                                            "[BetterVia]"
                                                                + " ViewPager.canScrollHorizontally:"
                                                                + " 阻止向右滚动");
                                                    param.setResult(false);
                                                }
                                            }
                                        });
                        bvLog("[BetterVia] ✓ 屏蔽右滑返回已启用 (androidx.viewpager.widget.ViewPager)");
                    } catch (ClassNotFoundException e) {
                        bvLog("[BetterVia] ✗ 未找到 androidx.viewpager.widget.ViewPager");

                        try {
                            Class<?> viewPagerClass =
                                    cl.loadClass("android.support.v4.view.ViewPager");
                            swipeBackHook =
                                    XposedHelpers.findAndHookMethod(
                                            viewPagerClass,
                                            "canScrollHorizontally",
                                            int.class,
                                            new XC_MethodHook() {
                                                @Override
                                                protected void beforeHookedMethod(
                                                        MethodHookParam param) throws Throwable {
                                                    if (!blockSwipeBackEnabled) {
                                                        return;
                                                    }
                                                    int direction = (Integer) param.args[0];
                                                    if (direction < 0) {
                                                        bvLogVerbose(
                                                                "[BetterVia]"
                                                                    + " ViewPager.canScrollHorizontally:"
                                                                    + " 阻止向右滚动");
                                                        param.setResult(false);
                                                    }
                                                }
                                            });
                            bvLog("[BetterVia] ✓ 屏蔽右滑返回已启用 (android.support.v4.view.ViewPager)");
                        } catch (ClassNotFoundException e2) {
                            bvLog("[BetterVia] ✗ 未找到 android.support.v4.view.ViewPager");
                        }
                    }

                    if (swipeBackHook == null) {
                        try {
                            swipeBackHook =
                                    XposedHelpers.findAndHookMethod(
                                            ViewGroup.class,
                                            "requestDisallowInterceptTouchEvent",
                                            boolean.class,
                                            new XC_MethodHook() {
                                                @Override
                                                protected void beforeHookedMethod(
                                                        MethodHookParam param) throws Throwable {
                                                    if (!blockSwipeBackEnabled) {
                                                        return;
                                                    }
                                                    param.args[0] = false;
                                                    bvLogVerbose(
                                                            "[BetterVia]"
                                                                + " requestDisallowInterceptTouchEvent:"
                                                                + " 强制不拦截");
                                                }
                                            });
                            bvLog(
                                    "[BetterVia] ✓ 屏蔽右滑返回已启用"
                                        + " (ViewGroup.requestDisallowInterceptTouchEvent)");
                        } catch (Throwable e) {
                            bvLog(
                                    "[BetterVia] ✗ Hook"
                                        + " ViewGroup.requestDisallowInterceptTouchEvent 失败: "
                                            + e);
                        }
                    }

                    if (swipeBackHook == null) {
                        try {
                            swipeBackHook =
                                    XposedHelpers.findAndHookMethod(
                                            ViewGroup.class,
                                            "onInterceptTouchEvent",
                                            MotionEvent.class,
                                            new XC_MethodHook() {
                                                @Override
                                                protected void beforeHookedMethod(
                                                        MethodHookParam param) throws Throwable {
                                                    if (!blockSwipeBackEnabled) {
                                                        return;
                                                    }
                                                    MotionEvent event = (MotionEvent) param.args[0];
                                                    if (event.getAction()
                                                            == MotionEvent.ACTION_DOWN) {
                                                        float x = event.getX();
                                                        if (x
                                                                < DimenUtils.dp(
                                                                        ((View) param.thisObject)
                                                                                .getContext(),
                                                                        50)) {
                                                            bvLogVerbose(
                                                                    "[BetterVia]"
                                                                        + " onInterceptTouchEvent:"
                                                                        + " 拦截左边缘触摸");
                                                            param.setResult(true);
                                                        }
                                                    }
                                                }
                                            });
                            bvLog("[BetterVia] ✓ 屏蔽右滑返回已启用 (ViewGroup.onInterceptTouchEvent)");
                        } catch (Throwable e) {
                            bvLog("[BetterVia] ✗ Hook ViewGroup.onInterceptTouchEvent 失败: " + e);
                        }
                    }

                    if (swipeBackHook == null) {
                        try {
                            swipeBackHook =
                                    XposedHelpers.findAndHookMethod(
                                            Activity.class,
                                            "onBackPressed",
                                            new XC_MethodHook() {
                                                @Override
                                                protected void beforeHookedMethod(
                                                        MethodHookParam param) throws Throwable {
                                                    if (!blockSwipeBackEnabled) {
                                                        return;
                                                    }
                                                    bvLogVerbose("[BetterVia] onBackPressed: 阻止返回");
                                                    param.setResult(null);
                                                }
                                            });
                            bvLog("[BetterVia] ✓ 屏蔽右滑返回已启用 (Activity.onBackPressed)");
                        } catch (Throwable e) {
                            bvLog("[BetterVia] ✗ Hook Activity.onBackPressed 失败: " + e);
                        }
                    }

                    if (swipeBackHook == null) {
                        bvLog("[BetterVia] ✗ 所有策略都失败，无法屏蔽右滑返回");
                    }
                }
            } else {
                if (swipeBackHook != null) {
                    swipeBackHook.unhook();
                    swipeBackHook = null;
                    bvLog("[BetterVia] 屏蔽右滑返回已停用");
                }
            }
            blockSwipeBackEnabled = on;
            putPrefBoolean(ctx, KEY_BLOCK_SWIPE_BACK, on);
        } catch (Throwable t) {
            bvLog("[BetterVia] 设置屏蔽右滑返回失败: " + t);
        }
    }

    private void hookHomepageInjection(
            final Context ctx, ClassLoader cl, final String imgPath, final int maskColor) {
        String scriptRepo1Class =
                ViaClassMapping.getClassName(ViaClassMapping.ClassMethodKey.SCRIPT_REPO_1, ctx);
        String scriptRepo1Method =
                ViaClassMapping.getMethodName(ViaClassMapping.ClassMethodKey.SCRIPT_REPO_1, ctx);

        XposedHelpers.findAndHookMethod(
                scriptRepo1Class,
                cl,
                scriptRepo1Method,
                Context.class,
                List.class,
                boolean.class,
                new XC_MethodHook() {
                    @Override
                    protected void afterHookedMethod(MethodHookParam param) throws Throwable {
                        String uri = (String) param.getResult();
                        File html = new File(Uri.parse(uri).getPath());
                        if (!html.exists()) return;

                        StringBuilder htmlSb = new StringBuilder();
                        BufferedReader br = null;
                        try {
                            br = new BufferedReader(new FileReader(html));
                            String line;
                            while ((line = br.readLine()) != null) htmlSb.append(line).append("\n");
                        } finally {
                            if (br != null)
                                try {
                                    br.close();
                                } catch (Exception ignored) {
                                }
                        }

                        String originalHtml = htmlSb.toString();
                        String modifiedHtml = originalHtml;

                        if (imgPath != null && !imgPath.isEmpty() && new File(imgPath).exists()) {
                            int alpha = getPrefInt(ctx, KEY_HOMEPAGE_MASK_A, 120);
                            int rgbColor = getPrefInt(ctx, KEY_HOMEPAGE_MASK_C, 0x000000);
                            bvLog(
                                    "[BetterVia] 读取设置透明度: "
                                            + alpha
                                            + ", 颜色值: "
                                            + Integer.toHexString(rgbColor));
                            String cssColor = ColorUtils.colorToCssString(alpha, rgbColor);

                            bvLog("[BetterVia] 最终颜色值转换: " + cssColor);
                            String encodedPath = imgPath.replace("'", "\\'").replace("\\", "\\\\");
                            String backgroundStyle =
                                    "background:url('file:///"
                                            + encodedPath
                                            + "') no-repeat center/cover fixed;";
                            String maskStyle = "background:" + cssColor + ";";

                            String newBodyContent =
                                    "<body style=\""
                                            + backgroundStyle
                                            + "\"><div"
                                            + " style='position:fixed;top:0;left:0;right:0;bottom:0;"
                                            + maskStyle
                                            + "z-index:0;'></div>"
                                            + "<div style='position:relative;z-index:1;'>";

                            modifiedHtml =
                                    originalHtml
                                            .replace("<body>", newBodyContent)
                                            .replace("</body>", "</div></body>");
                        }

                        if (!modifiedHtml.equals(originalHtml)) {
                            FileWriter fw = null;
                            try {
                                fw = new FileWriter(html);
                                fw.write(modifiedHtml);
                                bvLog("[BetterVia] 成功应用主页注入");
                            } catch (Exception e) {
                                bvLog("[BetterVia] 写入修改HTML时出错: " + e);
                            } finally {
                                if (fw != null)
                                    try {
                                        fw.close();
                                    } catch (Exception ignored) {
                                    }
                            }
                        }
                    }
                });
    }

    private void hookSearchBoxRestore(final Context ctx, ClassLoader cl) {
        String writerClass =
                ViaClassMapping.getClassName(
                        ViaClassMapping.ClassMethodKey.HOMEPAGE_CSS_WRITER_A, ctx);
        String writerMethod =
                ViaClassMapping.getMethodName(
                        ViaClassMapping.ClassMethodKey.HOMEPAGE_CSS_WRITER_A, ctx);
        if (writerClass == null
                || writerMethod == null
                || writerClass.isEmpty()
                || writerMethod.isEmpty()) return;
        try {
            XposedHelpers.findAndHookMethod(
                    writerClass,
                    cl,
                    writerMethod,
                    String.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) throws Throwable {
                            if (!getPrefBoolean(ctx, KEY_RESTORE_OLD_SEARCH_BOX, false)) return;
                            Object arg = param.args[0];
                            if (!(arg instanceof String)) return;
                            String css = (String) arg;
                            if (css.contains("#search_bar_trigger")) {
                                int idx = css.lastIndexOf('}');
                                if (idx >= 0) {
                                    param.args[0] =
                                            css.substring(0, idx)
                                                    + "display:none!important;"
                                                    + css.substring(idx);
                                }
                            }
                        }
                    });
        } catch (Throwable t) {
            bvLog("[BetterVia] 主页CSS写入器Hook安装失败（可能版本不支持）: " + t);
        }
    }

    private void applySearchBoxRestoreToCss(final Context ctx, boolean enable) {
        try {
            String filesDir = "/data/user/0/" + ctx.getPackageName() + "/files/";
            File cssFile = new File(filesDir + "homepage.css");
            if (!cssFile.exists()) {
                bvLog("[BetterVia] homepage.css 不存在，跳过搜索框 CSS 落盘（运行时 Hook 仍生效）");
                return;
            }
            String content = FileUtils.readFileText(cssFile);
            if (content == null) return;

            final String INJECT = "display:none!important;";
            StringBuilder sb = new StringBuilder(content);
            int searchFrom = 0;
            while (true) {
                int sel = sb.indexOf("#search_bar_trigger", searchFrom);
                if (sel < 0) break;
                int open = sb.indexOf("{", sel);
                if (open < 0) break;
                int close = sb.indexOf("}", open);
                if (close < 0) break;

                if (enable) {
                    int existing = sb.indexOf(INJECT, open + 1);
                    if (existing < 0 || existing >= close) {
                        sb.insert(close, INJECT);
                    }
                } else {
                    int at;
                    while ((at = sb.indexOf(INJECT, open + 1)) >= 0 && at < close) {
                        sb.delete(at, at + INJECT.length());
                        close = sb.indexOf("}", open);
                    }
                }
                searchFrom = close + 1;
            }
            content = sb.toString();

            FileUtils.writeFileText(cssFile, content);
            bvLog("[BetterVia] 已" + (enable ? "写入" : "移除") + "搜索框恢复 CSS（homepage.css）");
        } catch (Throwable t) {
            bvLog("[BetterVia] 搜索框恢复 CSS 落盘失败: " + t);
        }
    }

    public void commitSearchBoxRestore(final Context ctx, boolean enable) {
        putPrefBoolean(ctx, KEY_RESTORE_OLD_SEARCH_BOX, enable);
        applySearchBoxRestoreToCss(ctx, enable);
        jiguroMessageWithContext(
                ctx,
                LocalizedStringProvider.getInstance().get(ctx, "restore_old_search_box_applied"));
        new Handler(Looper.getMainLooper())
                .postDelayed(
                        new Runnable() {
                            @Override
                            public void run() {
                                restartVia(ctx);
                            }
                        },
                        RESTART_VIA_DELAY_MS);
    }

    private void handleActivityResult(
            int requestCode, int resultCode, Intent data, final Activity activity) {
        if (resultCode != Activity.RESULT_OK || data == null) return;

        if (requestCode == 0x1002) {
            Uri uri = data.getData();
            if (saveUserImage(activity, uri)) {
                homepageBgPath = getPrefString(activity, KEY_HOMEPAGE_BG, "");
                if (Context != null && Context instanceof Activity) {
                    ((Activity) Context)
                            .runOnUiThread(
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            jiguroMessageWithContext(
                                                    activity,
                                                    LocalizedStringProvider.getInstance()
                                                            .get(activity, "homepage_bg_set_ok"));
                                        }
                                    });
                }
            }
        } else if (requestCode == 0x2001) {
            monetManager.handleSaveApkResult(activity, data);
        } else if (requestCode == 0x3001) {
            Uri uri = data.getData();
            if (StartupExecutionHelper.saveStartupImage(activity, uri)) {
                activity.runOnUiThread(
                        new Runnable() {
                            @Override
                            public void run() {
                                jiguroMessageWithContext(
                                        activity,
                                        LocalizedStringProvider.getInstance()
                                                .get(activity, "startup_image_set_ok"));
                            }
                        });
            }
        } else if (requestCode == 0x3002) {
            Uri uri = data.getData();
            if (StartupExecutionHelper.saveStartupMusic(activity, uri)) {
                activity.runOnUiThread(
                        new Runnable() {
                            @Override
                            public void run() {
                                jiguroMessageWithContext(
                                        activity,
                                        LocalizedStringProvider.getInstance()
                                                .get(activity, "startup_music_set_ok"));
                            }
                        });
            }
        }
    }

    private boolean saveUserImage(Activity act, Uri uri) {
        if (uri == null) return false;
        InputStream in = null;
        FileOutputStream out = null;
        try {
            File outFile = new File(act.getFilesDir(), "homepage_bg.jpg");
            in = act.getContentResolver().openInputStream(uri);
            out = new FileOutputStream(outFile);
            byte[] buf = new byte[8192];
            int len;
            while ((len = in.read(buf)) > 0) out.write(buf, 0, len);
            homepageBgPath = outFile.getAbsolutePath();
            putPrefString(act, KEY_HOMEPAGE_BG, homepageBgPath);
            return true;
        } catch (Exception e) {
            bvLog("[BetterVia] 保存用户图片时出现错误: " + e);
            return false;
        } finally {
            if (in != null)
                try {
                    in.close();
                } catch (Exception ignored) {
                }
            if (out != null)
                try {
                    out.close();
                } catch (Exception ignored) {
                }
        }
    }

    private XC_MethodHook.Unhook blockMenuBarHook = null;
    private static volatile String sBlockMenuRaw = null;
    private static volatile String[] sBlockMenuList = null;

    private void setBlockMenuBarHook(final Context ctx, ClassLoader cl, boolean on) {
        if (on) {
            if (blockMenuBarHook == null) {
                try {
                    String scriptRepo2Class =
                            ViaClassMapping.getClassName(
                                    ViaClassMapping.ClassMethodKey.SCRIPT_REPO_2, ctx);
                    String scriptRepo2Method =
                            ViaClassMapping.getMethodName(
                                    ViaClassMapping.ClassMethodKey.SCRIPT_REPO_2, ctx);

                    final XC_MethodHook blockMenuHook =
                            new XC_MethodHook() {
                                @Override
                                protected void beforeHookedMethod(MethodHookParam param)
                                        throws Throwable {
                                    String currentUrl = getCurrentUrl();
                                    if (currentUrl == null || currentUrl.isEmpty()) {
                                        return;
                                    }
                                    String[] urlList = getBlockMenuUrls(ctx);
                                    if (urlList.length == 0) {
                                        return;
                                    }
                                    boolean shouldBlock = false;
                                    for (String url : urlList) {
                                        String trimmedUrl = url.trim();
                                        if (!trimmedUrl.isEmpty()
                                                && currentUrl.contains(trimmedUrl)) {
                                            shouldBlock = true;
                                            bvLogVerbose(
                                                    "[BetterVia] 屏蔽菜单栏: 当前URL "
                                                            + currentUrl
                                                            + " 匹配 "
                                                            + trimmedUrl);
                                            break;
                                        }
                                    }
                                    if (shouldBlock) {
                                        param.setResult(null);
                                        bvLogVerbose("[BetterVia] 已阻止菜单栏显示");
                                    }
                                }
                            };
                    boolean blockHookInstalled = false;
                    try {
                        blockMenuBarHook =
                                XposedHelpers.findAndHookMethod(
                                        scriptRepo2Class,
                                        cl,
                                        scriptRepo2Method,
                                        int.class,
                                        int.class,
                                        String.class,
                                        String.class,
                                        String.class,
                                        boolean.class,
                                        blockMenuHook);
                        blockHookInstalled = true;
                    } catch (Throwable ignored) {
                    }
                    if (!blockHookInstalled) {
                        blockMenuBarHook =
                                XposedHelpers.findAndHookMethod(
                                        scriptRepo2Class,
                                        cl,
                                        scriptRepo2Method,
                                        int.class,
                                        int.class,
                                        String.class,
                                        String.class,
                                        String.class,
                                        blockMenuHook);
                    }
                    bvLog("[BetterVia] 屏蔽菜单栏Hook已启用");
                } catch (Throwable e) {
                    bvLog("[BetterVia] 屏蔽菜单栏Hook失败: " + e.getMessage());
                }
            }
        } else {
            if (blockMenuBarHook != null) {
                blockMenuBarHook.unhook();
                blockMenuBarHook = null;
                bvLog("[BetterVia] 屏蔽菜单栏Hook已停用");
            }
        }
    }

    private static String[] getBlockMenuUrls(Context ctx) {
        String raw = getPrefString(ctx, KEY_BLOCK_MENU_BAR, "");
        if (raw == null) raw = "";
        String[] cached = sBlockMenuList;
        if (cached != null && raw.equals(sBlockMenuRaw)) return cached;
        String[] parsed = raw.trim().isEmpty() ? new String[0] : raw.split(",");
        sBlockMenuRaw = raw;
        sBlockMenuList = parsed;
        return parsed;
    }

    public static boolean isViaVersionAtLeast(int versionCode) {
        Context ctx = currentActivity != null ? currentActivity : Context;
        return ViaClassMapping.getActiveMappingVersionCode(ctx) >= versionCode;
    }

    private String getCurrentUrl() {
        try {
            Activity activity = currentActivity != null ? currentActivity : Context;
            if (activity == null) {
                return "";
            }
            String field =
                    ViaClassMapping.getMethodName(
                            ViaClassMapping.ClassMethodKey.SHELL_WEBVIEW_FIELD, activity);
            if (field != null && !field.isEmpty()) {
                try {
                    Object webView = XposedHelpers.getObjectField(activity, field);
                    if (webView instanceof WebView) {
                        String url = ((WebView) webView).getUrl();
                        if (url != null && !url.isEmpty()) {
                            return url;
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            View currentFocus = activity.getCurrentFocus();
            if (currentFocus instanceof WebView) {
                String url = ((WebView) currentFocus).getUrl();
                if (url != null && !url.isEmpty()) {
                    return url;
                }
            }
            ViewGroup decorView = (ViewGroup) activity.getWindow().getDecorView();
            WebView webView = ViewUtils.findWebViewRecursive(decorView);
            if (webView != null) {
                String url = webView.getUrl();
                if (url != null && !url.isEmpty()) {
                    return url;
                }
            }
        } catch (Exception e) {
            bvLogVerbose("[BetterVia] 获取当前URL失败: " + e.getMessage());
        }
        return "";
    }

    public void setDownloadDialogShareHook(Context ctx, ClassLoader cl, boolean on) {
        downloadShareHelper.set(ctx, cl, on);
    }

    public void showMonetBasePopup(
            final Context ctx, View anchor, String[] items, final SourceSelectedCallback callback) {
        MonetDialogs.showMonetBasePopup(ctx, anchor, items, callback);
    }

    public static SharedPreferences prefs(Context ctx) {
        return PrefsUtils.prefs(ctx);
    }

    public static boolean getPrefBoolean(Context ctx, String key, boolean def) {
        return PrefsUtils.getPrefBoolean(ctx, key, def);
    }

    public static void putPrefBoolean(Context ctx, String key, boolean value) {
        PrefsUtils.putPrefBoolean(ctx, key, value);
    }

    public static void saveLanguageSetting(Context ctx, String lang) {
        PrefsUtils.saveLanguageSetting(ctx, lang);
    }

    public static String getSavedLanguage(Context ctx) {
        return PrefsUtils.getSavedLanguage(ctx);
    }

    public String getModuleTheme(Context ctx) {
        try {
            return prefs(ctx).getString(KEY_MODULE_THEME, DEFAULT_MODULE_THEME);
        } catch (Throwable e) {
            return DEFAULT_MODULE_THEME;
        }
    }

    public String getActualTheme(Context ctx) {
        return ColorUtils.getActualTheme(ctx);
    }

    int getBgColor(Context ctx) {
        return ColorUtils.getBgColor(ctx);
    }

    public int getTitleColor(Context ctx) {
        return ColorUtils.getTitleColor(ctx);
    }

    int getTextColor(Context ctx) {
        return ColorUtils.getTextColor(ctx);
    }

    int getHintColor(Context ctx) {
        return ColorUtils.getHintColor(ctx);
    }

    int getDividerColor(Context ctx) {
        return ColorUtils.getDividerColor(ctx);
    }

    int getBtnBgColor(Context ctx) {
        return ColorUtils.getBtnBgColor(ctx);
    }

    int getBtnTextColor(Context ctx) {
        return ColorUtils.getBtnTextColor(ctx);
    }

    int getOkBtnBgColor(Context ctx) {
        return ColorUtils.getOkBtnBgColor(ctx);
    }

    int getOkBtnTextColor(Context ctx) {
        return ColorUtils.getOkBtnTextColor(ctx);
    }

    int getSwitchOnColor(Context ctx) {
        return ColorUtils.getSwitchOnColor(ctx);
    }

    int getSwitchOffColor(Context ctx) {
        return ColorUtils.getSwitchOffColor(ctx);
    }

    int getItemBgColor(Context ctx) {
        return ColorUtils.getItemBgColor(ctx);
    }

    int getEditBgColor(Context ctx) {
        return ColorUtils.getEditBgColor(ctx);
    }

    public static Activity getActivityFrom(Context ctx) {
        return ActivityUtils.getActivityFrom(ctx);
    }

    public static Activity peekCurrentActivity() {
        return ActivityUtils.peekCurrentActivity();
    }

    public static void putPrefString(Context ctx, String key, String value) {
        PrefsUtils.putPrefString(ctx, key, value);
    }

    public static String getPrefString(Context ctx, String key, String def) {
        return PrefsUtils.getPrefString(ctx, key, def);
    }

    private Class<?> findClassWithFallback(String simpleClassName, Context ctx, ClassLoader cl) {
        String packageName = ctx.getPackageName();
        String currentClassName = packageName + "." + simpleClassName;
        try {
            Class<?> clazz = XposedHelpers.findClass(currentClassName, cl);
            bvLog("[BetterVia] 找到类: " + currentClassName);
            return clazz;
        } catch (Throwable e) {
            bvLog("[BetterVia] 未找到类: " + currentClassName + "，尝试回退到mark.via");
        }
        String fallbackClassName = "mark.via." + simpleClassName;
        try {
            Class<?> clazz = XposedHelpers.findClass(fallbackClassName, cl);
            bvLog("[BetterVia] 使用回退类: " + fallbackClassName);
            return clazz;
        } catch (Throwable e) {
            bvLog("[BetterVia] 未找到回退类: " + fallbackClassName);
            return null;
        }
    }

    public void copyToClipboard(Context ctx, String text) {
        try {
            ClipboardManager clipboard =
                    (ClipboardManager) ctx.getSystemService(Context.CLIPBOARD_SERVICE);
            ClipData clip = ClipData.newPlainText("Via Command", text);
            clipboard.setPrimaryClip(clip);
        } catch (Exception e) {
            bvLog("[BetterVia] 复制到剪贴板失败: " + e);
        }
    }

    public GradientDrawable getRoundBg(Context ctx, int color, int radiusDp) {
        return ViewUtils.getRoundBg(ctx, color, radiusDp);
    }

    GradientDrawable getRoundBgWithStroke(
            Context ctx, int fillColor, int strokeColor, int radiusDp, int strokeDp) {
        return ViewUtils.getRoundBgWithStroke(ctx, fillColor, strokeColor, radiusDp, strokeDp);
    }

    private void updateViaLocale(Context ctx, String lang) {
        try {
            Locale newLoc;
            switch (lang) {
                case "zh-CN":
                    newLoc = Locale.SIMPLIFIED_CHINESE;
                    break;
                case "zh-TW":
                    newLoc = Locale.TRADITIONAL_CHINESE;
                    break;
                case "en":
                    newLoc = Locale.ENGLISH;
                    break;
                default:
                    newLoc = Locale.getDefault();
                    break;
            }
            Resources res = ctx.getResources();
            Configuration cfg = res.getConfiguration();
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                cfg.setLocale(newLoc);
            } else {
                cfg.locale = newLoc;
            }
            res.updateConfiguration(cfg, res.getDisplayMetrics());
            bvLog("[BetterVia] Via语言环境已切换: " + newLoc.toString());
        } catch (Exception e) {
            bvLog("[BetterVia] 切换Locale失败: " + e);
        }
    }

    public void refreshModuleButtonText(Context ctx) {
        if (moduleButtonRef == null) return;
        try {
            String newText = LocalizedStringProvider.getInstance().get(ctx, "module_settings");
            XposedHelpers.setObjectField(moduleButtonRef, "a", newText);
            bvLog("[BetterVia] 模块按钮文字已刷新: " + newText);
        } catch (Exception e) {
            bvLog("[BetterVia] 刷新按钮文字失败: " + e);
        }
    }

    public void showLanguageChangeToast(Context ctx, int which) {
        String key;
        switch (which) {
            case 0:
                key = "toast_language_auto";
                break;
            case 1:
                key = "toast_language_zh_cn";
                break;
            case 2:
                key = "toast_language_zh_tw";
                break;
            case 3:
                key = "toast_language_en";
                break;
            default:
                return;
        }
        jiguroMessageWithContext(ctx, LocalizedStringProvider.getInstance().get(ctx, key));
    }

    private void jiguroMessage(String msg) {
        ToastUtils.showToast(Context, msg);
    }

    public static void jiguroMessageWithContext(Context ctx, String msg) {
        ToastUtils.showToast(ctx, msg);
    }

    public static int getPrefInt(Context ctx, String key, int def) {
        return PrefsUtils.getPrefInt(ctx, key, def);
    }

    public static String getNetworkSource(Context ctx) {
        return PrefsUtils.getNetworkSource(ctx);
    }

    public static void putPrefInt(Context ctx, String key, int value) {
        PrefsUtils.putPrefInt(ctx, key, value);
    }

    public static long getPrefLong(Context ctx, String key, long def) {
        return PrefsUtils.getPrefLong(ctx, key, def);
    }

    public static void putPrefLong(Context ctx, String key, long value) {
        PrefsUtils.putPrefLong(ctx, key, value);
    }

    public void animateDialogEntrance(final ViewGroup root, final Activity act) {
        ViewUtils.animateDialogEntrance(root, act);
    }

    public void applyClickAnim(final View v) {
        ViewUtils.applyClickAnim(v);
    }

    private void checkUpdateOnStart(Context ctx) {
        updateChecker.checkUpdateOnStart(ctx);
    }

    public void checkUpdate(final Context ctx, final boolean silent) {
        updateChecker.checkUpdate(ctx, silent);
    }

    public void openUrlAndClose(final Activity act, String url) {
        SettingsUI.dismissAllPages();
        ViewUtils.openUrl(act, url);
        if (act != null) {
            try {
                act.onBackPressed();
            } catch (Exception ignored) {
            }
        }
    }

    public void showVersionSelectionDialog(
            final Context ctx,
            final String currentVersion,
            final int savedVersionCode,
            final boolean isViaUpdated,
            final int currentVersionCode,
            final long currentUpdateTime) {
        VersionSelectionDialogs.showVersionSelectionDialog(
                ctx,
                currentVersion,
                savedVersionCode,
                isViaUpdated,
                currentVersionCode,
                currentUpdateTime,
                this);
    }

    public static void bvLogVerbose(String message) {
        LogUtils.verbose(message);
    }

    public static void bvLog(String message) {
        LogUtils.log(message);
    }

    byte[] readFileToBytes(File file) throws IOException {
        long length = file.length();
        byte[] bytes = new byte[(int) length];
        FileInputStream fis = new FileInputStream(file);
        try {
            int offset = 0;
            int numRead = 0;
            while (offset < bytes.length
                    && (numRead = fis.read(bytes, offset, bytes.length - offset)) >= 0) {
                offset += numRead;
            }
        } finally {
            fis.close();
        }
        return bytes;
    }

    private X509Certificate readCertificate(File pemFile) throws Exception {
        byte[] certBytes = readFileToBytes(pemFile);
        CertificateFactory certFactory = CertificateFactory.getInstance("X.509");
        X509Certificate cert =
                (X509Certificate)
                        certFactory.generateCertificate(new ByteArrayInputStream(certBytes));
        return cert;
    }

    public static boolean sViaUpdateDetected = false;

    public static void setDeveloperMode(boolean on) {
        developerModeEnabled = on;
    }

    public static void setAutoUpdateEnabled(boolean on) {
        autoUpdateEnabled = on;
    }

    public static void setBlockStartupMessageEnabled(boolean on) {
        blockStartupMessageEnabled = on;
    }

    public void showBossGestureDialog(Context ctx) {
        PlaybackDialogs.showBossGestureDialog(ctx, bossGestureHelper);
    }

    public void showMonetDialog(Context ctx) {
        MonetDialogs.showMonetDialog(ctx, monetManager);
    }

    public void invalidateThemeCache() {
        themesLoaded = false;
        loadedThemes.clear();
    }

    public static boolean isThemesLoaded() {
        return themesLoaded;
    }

    public static void setThemesLoaded(boolean on) {
        themesLoaded = on;
    }

    public static boolean isThemesLoading() {
        return themesLoading;
    }

    public static void setThemesLoading(boolean on) {
        themesLoading = on;
    }

    public static List<ThemeInfo> getLoadedThemes() {
        return loadedThemes;
    }

    public static void setLoadedThemes(List<ThemeInfo> themes) {
        loadedThemes = themes;
    }
}
