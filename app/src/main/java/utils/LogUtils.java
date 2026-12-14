package utils;

import android.content.Context;
import android.util.Log;

import de.robv.android.xposed.XposedBridge;

import xposed.Hook;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class LogUtils {

    private static PrintWriter sLogWriter;

    private LogUtils() {}

    public static void verbose(String message) {
        if (Hook.isDeveloperMode()) log(message);
    }

    public static void log(String message) {
        XposedBridge.log(message);
        Context ctx = Hook.getStaticContext();
        if (Hook.isDeveloperMode() && ctx != null) {
            try {
                if (sLogWriter == null) {
                    init();
                }
                if (sLogWriter != null) {
                    SimpleDateFormat sdf =
                            new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.getDefault());
                    String timestamp = sdf.format(new Date());
                    sLogWriter.println("[" + timestamp + "] " + message);
                    sLogWriter.flush();
                }
            } catch (Exception e) {
            }
        }
    }

    public static void init() {
        if (sLogWriter != null) return;
        try {
            Context ctx = Hook.getStaticContext();
            if (ctx == null) {
                XposedBridge.log("[BetterVia] LogUtils.init: Context 为 null，延迟初始化");
                return;
            }
            Context appCtx = ctx.getApplicationContext();
            if (appCtx == null) appCtx = ctx;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault());
            String timestamp = sdf.format(new Date());
            File baseDir = appCtx.getExternalFilesDir(null);
            if (baseDir == null) {
                XposedBridge.log("[BetterVia] LogUtils.init: getExternalFilesDir 返回 null");
                return;
            }
            File logDir = new File(baseDir, "BetterVia");
            if (!logDir.exists()) {
                boolean ok = logDir.mkdirs();
                if (!ok) {
                    XposedBridge.log(
                            "[BetterVia] LogUtils.init: 无法创建目录 " + logDir.getAbsolutePath());
                }
            }

            String logFilePath =
                    new File(logDir, "BetterVia_" + timestamp + ".log").getAbsolutePath();
            sLogWriter =
                    new PrintWriter(new BufferedWriter(new FileWriter(logFilePath, true)), true);
            XposedBridge.log("[BetterVia] LogUtils.init: 日志文件已创建 -> " + logFilePath);
        } catch (Exception e) {
            XposedBridge.log("[BetterVia] LogUtils.init 异常: " + Log.getStackTraceString(e));
        }
    }

    public static void close() {
        if (sLogWriter != null) {
            try {
                sLogWriter.flush();
                sLogWriter.close();
                XposedBridge.log("[BetterVia] LogUtils.close: 日志文件已关闭");
            } catch (Exception e) {
                XposedBridge.log("[BetterVia] LogUtils.close 异常: " + Log.getStackTraceString(e));
            }
            sLogWriter = null;
        }
    }
}
