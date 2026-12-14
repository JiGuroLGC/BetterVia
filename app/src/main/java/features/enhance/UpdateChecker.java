package features.enhance;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;

import base.TimeProvider;

import i18n.LocalizedStringProvider;

import org.json.JSONException;
import org.json.JSONObject;

import ui.SettingsUI;

import xposed.Hook;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class UpdateChecker {

    private static final String GITHUB_UPDATE_URL =
            "https://raw.githubusercontent.com/JiGuroLGC/CDN/main/update.json";
    private static final String VERCEL_UPDATE_URL = "https://raw.196104.xyz/update.json";
    private static final String KEY_LAST_AUTO_UPDATE_DATE = "last_auto_update_date";

    public void checkUpdateOnStart(final Context ctx) {
        if (isAutoCheckDoneToday(ctx)) {
            return;
        }
        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    Thread.sleep(3000);
                                    checkUpdate(ctx, true);
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                            }
                        })
                .start();
    }

    private boolean isAutoCheckDoneToday(final Context ctx) {
        try {
            String today =
                    new SimpleDateFormat("yyyyMMdd", Locale.US)
                            .format(new Date(TimeProvider.now()));
            String lastCheckDate = Hook.getPrefString(ctx, KEY_LAST_AUTO_UPDATE_DATE, "");
            return today.equals(lastCheckDate);
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isAutoUpdateDueToday(final Context ctx) {
        try {
            String today =
                    new SimpleDateFormat("yyyyMMdd", Locale.US)
                            .format(new Date(TimeProvider.now()));
            String lastCheckDate = Hook.getPrefString(ctx, KEY_LAST_AUTO_UPDATE_DATE, "");
            if (today.equals(lastCheckDate)) {
                return false;
            }
            Hook.putPrefString(ctx, KEY_LAST_AUTO_UPDATE_DATE, today);
            return true;
        } catch (Exception e) {
            return true;
        }
    }

    public void checkUpdate(final Context ctx, final boolean silent) {
        if (silent && (!Hook.autoUpdateEnabled || !isAutoUpdateDueToday(ctx))) {
            return;
        }
        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String networkSource =
                                            Hook.getPrefString(
                                                    ctx,
                                                    Hook.KEY_NETWORK_SOURCE,
                                                    Hook.DEFAULT_NETWORK_SOURCE);
                                    String updateUrl =
                                            networkSource.equals(Hook.NETWORK_SOURCE_VERCEL)
                                                    ? VERCEL_UPDATE_URL
                                                    : GITHUB_UPDATE_URL;

                                    URL url = new URL(updateUrl);
                                    HttpURLConnection conn =
                                            (HttpURLConnection) url.openConnection();
                                    conn.setConnectTimeout(8000);
                                    conn.setReadTimeout(8000);
                                    conn.setRequestMethod("GET");

                                    if (conn.getResponseCode() != HttpURLConnection.HTTP_OK) {
                                        if (!silent) {
                                            Hook.jiguroMessageWithContext(
                                                    ctx,
                                                    LocalizedStringProvider.getInstance()
                                                            .get(ctx, "check_update_failed"));
                                        }
                                        return;
                                    }

                                    BufferedReader br =
                                            new BufferedReader(
                                                    new InputStreamReader(conn.getInputStream()));
                                    StringBuilder sb = new StringBuilder();
                                    String line;
                                    while ((line = br.readLine()) != null) {
                                        sb.append(line);
                                    }
                                    br.close();
                                    conn.disconnect();

                                    String jsonResponse = sb.toString();
                                    JSONObject json = new JSONObject(jsonResponse);
                                    final String remoteVersion = json.getString("versionName");
                                    final String apkUrl = json.getString("apkUrl");
                                    String updateLog = "";
                                    try {
                                        JSONObject updateLogJson = json.getJSONObject("updateLog");
                                        String currentLang = getCurrentLanguageCode(ctx);
                                        if (updateLogJson.has(currentLang)) {
                                            updateLog = updateLogJson.getString(currentLang);
                                        } else {
                                            updateLog = updateLogJson.getString("en");
                                        }
                                    } catch (JSONException e) {
                                        updateLog = json.getString("updateLog");
                                    }
                                    String localVersion = Hook.MODULE_VERSION_NAME;
                                    if (!remoteVersion.equals(localVersion)) {
                                        if (Hook.getStaticContext() != null
                                                && Hook.getStaticContext() instanceof Activity) {
                                            final String finalUpdateLog = updateLog;
                                            ((Activity) Hook.getStaticContext())
                                                    .runOnUiThread(
                                                            new Runnable() {
                                                                @Override
                                                                public void run() {
                                                                    showUpdateDialog(
                                                                            ctx,
                                                                            remoteVersion,
                                                                            finalUpdateLog,
                                                                            apkUrl);
                                                                }
                                                            });
                                        }
                                    } else if (!silent) {
                                        Hook.jiguroMessageWithContext(
                                                ctx,
                                                LocalizedStringProvider.getInstance()
                                                        .get(ctx, "check_update_no_update"));
                                    }
                                } catch (Exception e) {
                                    if (!silent) {
                                        Hook.jiguroMessageWithContext(
                                                ctx,
                                                LocalizedStringProvider.getInstance()
                                                        .get(ctx, "check_update_failed"));
                                    }
                                }
                            }
                        })
                .start();
    }

    private String getCurrentLanguageCode(Context ctx) {
        String saved = Hook.getSavedLanguage(ctx);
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

    public void showUpdateDialog(
            final Context ctx, final String version, final String updateLog, final String apkUrl) {
        final Activity act = Hook.getActivityFrom(ctx);
        if (act == null) return;

        final CharSequence log = (updateLog == null) ? "" : updateLog;
        SettingsUI.showUpdateDialog(
                act,
                version,
                log,
                new SettingsUI.UpdateDialogAction() {
                    @Override
                    public void onAction(Dialog dialog) {
                        if (dialog != null) dialog.dismiss();
                    }
                },
                new SettingsUI.UpdateDialogAction() {
                    @Override
                    public void onAction(final Dialog dialog) {
                        try {
                            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(apkUrl));
                            act.startActivity(intent);
                            if (dialog != null) dialog.dismiss();
                        } catch (Exception e) {
                            Hook.jiguroMessageWithContext(
                                    act,
                                    LocalizedStringProvider.getInstance()
                                            .get(ctx, "cannot_open_download_link"));
                        }
                    }
                });
    }
}
