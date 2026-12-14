package utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import java.util.Locale;

public final class PrefsUtils {

    public static final String SP_NAME = "BetterVia";
    public static final String KEY_NETWORK_SOURCE = "network_source";
    public static final String KEY_CUSTOM_TOAST = "custom_toast";
    public static final String KEY_LANGUAGE = "preferred_language";

    public static final String NETWORK_SOURCE_VERCEL = "vercel";
    public static final String NETWORK_SOURCE_GITHUB = "github";
    public static final String DEFAULT_NETWORK_SOURCE = NETWORK_SOURCE_VERCEL;

    private static volatile SharedPreferences sPrefs;

    private PrefsUtils() {}

    public static SharedPreferences prefs(Context ctx) {
        SharedPreferences sp = sPrefs;
        if (sp != null) return sp;
        synchronized (PrefsUtils.class) {
            if (sPrefs == null) {
                Context app = ctx.getApplicationContext();
                if (app == null) app = ctx;
                sPrefs = app.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
            }
            return sPrefs;
        }
    }

    public static boolean getPrefBoolean(Context ctx, String key, boolean def) {
        try {
            return prefs(ctx).getBoolean(key, def);
        } catch (Throwable e) {
            return def;
        }
    }

    public static void putPrefBoolean(Context ctx, String key, boolean value) {
        try {
            prefs(ctx).edit().putBoolean(key, value).apply();
        } catch (Throwable e) {
            LogUtils.log("[BetterVia] 写入布尔值时失败: " + e);
        }
    }

    public static String getPrefString(Context ctx, String key, String def) {
        try {
            return prefs(ctx).getString(key, def);
        } catch (Throwable e) {
            return def;
        }
    }

    public static void putPrefString(Context ctx, String key, String value) {
        try {
            prefs(ctx).edit().putString(key, value).apply();
        } catch (Throwable e) {
            LogUtils.log("[BetterVia] 写入字符串值时失败: " + e);
        }
    }

    public static int getPrefInt(Context ctx, String key, int def) {
        try {
            return prefs(ctx).getInt(key, def);
        } catch (Throwable e) {
            return def;
        }
    }

    public static void putPrefInt(Context ctx, String key, int value) {
        try {
            prefs(ctx).edit().putInt(key, value).apply();
        } catch (Throwable e) {
            LogUtils.log("[BetterVia] 写入Int值失败: " + e);
        }
    }

    public static long getPrefLong(Context ctx, String key, long def) {
        try {
            return prefs(ctx).getLong(key, def);
        } catch (Throwable e) {
            return def;
        }
    }

    public static void putPrefLong(Context ctx, String key, long value) {
        try {
            prefs(ctx).edit().putLong(key, value).apply();
        } catch (Throwable e) {
            LogUtils.log("[BetterVia] 写入Long值失败: " + e);
        }
    }

    public static boolean isValidNetworkSource(String source) {
        return NETWORK_SOURCE_VERCEL.equals(source) || NETWORK_SOURCE_GITHUB.equals(source);
    }

    public static String getNetworkSource(Context ctx) {
        try {
            String source = prefs(ctx).getString(KEY_NETWORK_SOURCE, DEFAULT_NETWORK_SOURCE);
            if (!isValidNetworkSource(source)) {
                return DEFAULT_NETWORK_SOURCE;
            }
            return source;
        } catch (Throwable e) {
            return DEFAULT_NETWORK_SOURCE;
        }
    }

    public static void saveLanguageSetting(Context ctx, String lang) {
        try {
            prefs(ctx).edit().putString(KEY_LANGUAGE, lang).apply();
        } catch (Throwable e) {
            LogUtils.log("[BetterVia] 保存语言失败: " + e);
        }
    }

    public static String getSavedLanguage(Context ctx) {
        try {
            return prefs(ctx).getString(KEY_LANGUAGE, "auto");
        } catch (Throwable e) {
            return "auto";
        }
    }

    public static String getCurrentLanguageCode(Context ctx) {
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
            }
            return "en";
        }
        return saved;
    }
}
