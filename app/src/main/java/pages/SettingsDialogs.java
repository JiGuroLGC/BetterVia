package pages;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.ForegroundColorSpan;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.*;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.Animation;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.TranslateAnimation;
import android.widget.*;

import i18n.LocalizedStringProvider;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import ui.SettingsUI;

import utils.*;

import xposed.Hook;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public final class SettingsDialogs {

    private static final String VERCEL_SHISUI_JSON_URL = "https://raw.196104.xyz/shisui.json";
    private static final String GITHUB_SHISUI_JSON_URL =
            "https://raw.githubusercontent.com/JiGuroLGC/CDN/main/shisui.json";

    private static final int URL_SCHEME_DISPLAY_DURATION = 8000;

    private static final List<View> urlSchemeOverlays = new ArrayList<View>();
    private static final List<TextView> urlSchemeTextViews = new ArrayList<TextView>();
    private static final List<String> displayedUrlSchemes = new ArrayList<String>();
    private static final List<Handler> urlSchemeDismissHandlers = new ArrayList<Handler>();

    private SettingsDialogs() {}

    public static void showWithdrawAgreementDialog(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;

        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        if (act.isFinishing() || act.isDestroyed()) return;

                        SettingsUI.showMessageDialog(
                                act,
                                "withdraw_agreement_dialog_title",
                                "withdraw_agreement_dialog_message",
                                "dialog_ok",
                                "dialog_cancel",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_HAS_USER_AGREEMENT, false);
                                        LogUtils.log(
                                                "[BetterVia] 用户已撤回用户协议同意，等待SharedPreferences写入完成");
                                        new Handler()
                                                .postDelayed(
                                                        new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                LogUtils.log(
                                                                        "[BetterVia]"
                                                                            + " SharedPreferences写入完成，退出Via");
                                                                act.finish();
                                                                System.exit(0);
                                                            }
                                                        },
                                                        500);
                                    }
                                },
                                null);
                    }
                });
    }

    public static void showShisuiDialog(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;

        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        if (act.isFinishing() || act.isDestroyed()) return;

                        final Dialog dialog = new Dialog(act);
                        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        dialog.setCancelable(true);

                        LinearLayout dialogContainer = new LinearLayout(act);
                        dialogContainer.setOrientation(LinearLayout.VERTICAL);
                        GradientDrawable containerBg = new GradientDrawable();
                        containerBg.setColor(ColorUtils.getBgColor(ctx));
                        containerBg.setCornerRadius(DimenUtils.dp(act, 24));
                        dialogContainer.setBackground(containerBg);

                        ScrollView scrollRoot = new ScrollView(act);
                        scrollRoot.setPadding(
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16));

                        final LinearLayout root = new LinearLayout(act);
                        root.setOrientation(LinearLayout.VERTICAL);
                        root.setPadding(
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 28),
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 24));

                        TextView title = new TextView(act);
                        title.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "shisui_dialog_title"));
                        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
                        title.setTextColor(ColorUtils.getTitleColor(ctx));
                        title.setTypeface(null, Typeface.BOLD);
                        title.setGravity(Gravity.CENTER);
                        LinearLayout.LayoutParams titleLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        titleLp.bottomMargin = DimenUtils.dp(act, 8);
                        root.addView(title, titleLp);

                        TextView subtitle = new TextView(act);
                        subtitle.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "shisui_dialog_subtitle"));
                        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        subtitle.setTextColor(ColorUtils.getHintColor(ctx));
                        subtitle.setGravity(Gravity.CENTER);
                        subtitle.setPadding(0, 0, 0, DimenUtils.dp(act, 24));
                        root.addView(subtitle);

                        final TextView loadingText = new TextView(act);
                        loadingText.setText(
                                LocalizedStringProvider.getInstance().get(ctx, "shisui_loading"));
                        loadingText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        loadingText.setTextColor(ColorUtils.getHintColor(ctx));
                        loadingText.setGravity(Gravity.CENTER);
                        loadingText.setPadding(
                                0, DimenUtils.dp(act, 24), 0, DimenUtils.dp(act, 24));
                        root.addView(loadingText);

                        final LinearLayout contentContainer = new LinearLayout(act);
                        contentContainer.setOrientation(LinearLayout.VERTICAL);
                        root.addView(contentContainer);

                        String savedSource =
                                PrefsUtils.getPrefString(
                                        ctx,
                                        PrefsUtils.KEY_NETWORK_SOURCE,
                                        PrefsUtils.DEFAULT_NETWORK_SOURCE);
                        final String shisuiUrl =
                                savedSource.equals(PrefsUtils.NETWORK_SOURCE_VERCEL)
                                        ? VERCEL_SHISUI_JSON_URL
                                        : GITHUB_SHISUI_JSON_URL;

                        new Thread(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                try {
                                                    URL url = new URL(shisuiUrl);
                                                    HttpURLConnection conn =
                                                            (HttpURLConnection)
                                                                    url.openConnection();
                                                    conn.setRequestMethod("GET");
                                                    conn.setConnectTimeout(10000);
                                                    conn.setReadTimeout(15000);
                                                    conn.connect();

                                                    if (conn.getResponseCode()
                                                            == HttpURLConnection.HTTP_OK) {
                                                        InputStream is = conn.getInputStream();
                                                        BufferedReader reader =
                                                                new BufferedReader(
                                                                        new InputStreamReader(
                                                                                is, "UTF-8"));
                                                        StringBuilder sb = new StringBuilder();
                                                        String line;
                                                        while ((line = reader.readLine()) != null) {
                                                            sb.append(line);
                                                        }
                                                        reader.close();
                                                        is.close();
                                                        conn.disconnect();

                                                        final String jsonData = sb.toString();

                                                        act.runOnUiThread(
                                                                new Runnable() {
                                                                    @Override
                                                                    public void run() {
                                                                        try {
                                                                            root.removeView(
                                                                                    loadingText);

                                                                            JSONArray jsonArray =
                                                                                    new JSONArray(
                                                                                            jsonData);
                                                                            String lastYear = "";

                                                                            for (int i = 0;
                                                                                    i
                                                                                            < jsonArray
                                                                                                    .length();
                                                                                    i++) {
                                                                                JSONObject item =
                                                                                        jsonArray
                                                                                                .getJSONObject(
                                                                                                        i);
                                                                                final String year =
                                                                                        item
                                                                                                .getString(
                                                                                                        "year");
                                                                                final String
                                                                                        version =
                                                                                                item
                                                                                                        .getString(
                                                                                                                "version");
                                                                                final String
                                                                                        content =
                                                                                                item
                                                                                                        .getString(
                                                                                                                "content");

                                                                                if (!year.equals(
                                                                                        lastYear)) {
                                                                                    TextView
                                                                                            yearTitle =
                                                                                                    new TextView(
                                                                                                            act);
                                                                                    yearTitle
                                                                                            .setText(
                                                                                                    year);
                                                                                    yearTitle
                                                                                            .setTextSize(
                                                                                                    TypedValue
                                                                                                            .COMPLEX_UNIT_SP,
                                                                                                    18);
                                                                                    yearTitle
                                                                                            .setTextColor(
                                                                                                    ColorUtils
                                                                                                            .getTextColor(
                                                                                                                    ctx));
                                                                                    yearTitle
                                                                                            .setTypeface(
                                                                                                    null,
                                                                                                    Typeface
                                                                                                            .BOLD);
                                                                                    yearTitle
                                                                                            .setPadding(
                                                                                                    0,
                                                                                                    DimenUtils
                                                                                                            .dp(
                                                                                                                    act,
                                                                                                                    16),
                                                                                                    0,
                                                                                                    DimenUtils
                                                                                                            .dp(
                                                                                                                    act,
                                                                                                                    8));
                                                                                    contentContainer
                                                                                            .addView(
                                                                                                    yearTitle);
                                                                                    lastYear = year;
                                                                                }

                                                                                LinearLayout
                                                                                        versionContainer =
                                                                                                new LinearLayout(
                                                                                                        act);
                                                                                versionContainer
                                                                                        .setOrientation(
                                                                                                LinearLayout
                                                                                                        .HORIZONTAL);
                                                                                versionContainer
                                                                                        .setGravity(
                                                                                                Gravity
                                                                                                        .CENTER_VERTICAL);

                                                                                TextView
                                                                                        versionTitle =
                                                                                                new TextView(
                                                                                                        act);
                                                                                versionTitle
                                                                                        .setText(
                                                                                                version);
                                                                                versionTitle
                                                                                        .setTextSize(
                                                                                                TypedValue
                                                                                                        .COMPLEX_UNIT_SP,
                                                                                                14);
                                                                                versionTitle
                                                                                        .setTextColor(
                                                                                                ColorUtils
                                                                                                        .getTitleColor(
                                                                                                                ctx));
                                                                                versionTitle
                                                                                        .setTypeface(
                                                                                                null,
                                                                                                Typeface
                                                                                                        .BOLD);
                                                                                versionTitle
                                                                                        .setPadding(
                                                                                                0,
                                                                                                0,
                                                                                                DimenUtils
                                                                                                        .dp(
                                                                                                                act,
                                                                                                                8),
                                                                                                DimenUtils
                                                                                                        .dp(
                                                                                                                act,
                                                                                                                4));
                                                                                versionContainer
                                                                                        .addView(
                                                                                                versionTitle,
                                                                                                new LinearLayout
                                                                                                        .LayoutParams(
                                                                                                        0,
                                                                                                        ViewGroup
                                                                                                                .LayoutParams
                                                                                                                .WRAP_CONTENT,
                                                                                                        1));

                                                                                TextView copyBtn =
                                                                                        new TextView(
                                                                                                act);
                                                                                ViewUtils
                                                                                        .applyClickAnim(
                                                                                                copyBtn);
                                                                                copyBtn.setText(
                                                                                        LocalizedStringProvider
                                                                                                .getInstance()
                                                                                                .get(
                                                                                                        ctx,
                                                                                                        "shisui_copy"));
                                                                                copyBtn.setTextSize(
                                                                                        TypedValue
                                                                                                .COMPLEX_UNIT_SP,
                                                                                        12);
                                                                                copyBtn
                                                                                        .setTextColor(
                                                                                                ColorUtils
                                                                                                        .getBtnTextColor(
                                                                                                                ctx));
                                                                                copyBtn.setPadding(
                                                                                        DimenUtils
                                                                                                .dp(
                                                                                                        act,
                                                                                                        8),
                                                                                        DimenUtils
                                                                                                .dp(
                                                                                                        act,
                                                                                                        4),
                                                                                        DimenUtils
                                                                                                .dp(
                                                                                                        act,
                                                                                                        8),
                                                                                        DimenUtils
                                                                                                .dp(
                                                                                                        act,
                                                                                                        4));
                                                                                copyBtn
                                                                                        .setBackground(
                                                                                                ViewUtils
                                                                                                        .getRoundBg(
                                                                                                                act,
                                                                                                                ColorUtils
                                                                                                                        .getBtnBgColor(
                                                                                                                                ctx),
                                                                                                                12));
                                                                                copyBtn
                                                                                        .setOnClickListener(
                                                                                                new View
                                                                                                        .OnClickListener() {
                                                                                                    @Override
                                                                                                    public
                                                                                                    void
                                                                                                            onClick(
                                                                                                                    View
                                                                                                                            v) {
                                                                                                        StringBuilder
                                                                                                                copyContent =
                                                                                                                        new StringBuilder();
                                                                                                        copyContent
                                                                                                                .append(
                                                                                                                        version)
                                                                                                                .append(
                                                                                                                        "\n");
                                                                                                        copyContent
                                                                                                                .append(
                                                                                                                        content
                                                                                                                                .replace(
                                                                                                                                        "\\r"
                                                                                                                                            + "\\n",
                                                                                                                                        "\n"));

                                                                                                        ClipboardManager
                                                                                                                clipboard =
                                                                                                                        (ClipboardManager)
                                                                                                                                act
                                                                                                                                        .getSystemService(
                                                                                                                                                Context
                                                                                                                                                        .CLIPBOARD_SERVICE);
                                                                                                        ClipData
                                                                                                                clip =
                                                                                                                        ClipData
                                                                                                                                .newPlainText(
                                                                                                                                        "Via Shisui",
                                                                                                                                        copyContent
                                                                                                                                                .toString());
                                                                                                        clipboard
                                                                                                                .setPrimaryClip(
                                                                                                                        clip);

                                                                                                        ToastUtils
                                                                                                                .showToast(
                                                                                                                        act,
                                                                                                                        LocalizedStringProvider
                                                                                                                                .getInstance()
                                                                                                                                .get(
                                                                                                                                        ctx,
                                                                                                                                        "shisui_copied"));
                                                                                                    }
                                                                                                });
                                                                                versionContainer
                                                                                        .addView(
                                                                                                copyBtn);

                                                                                contentContainer
                                                                                        .addView(
                                                                                                versionContainer);

                                                                                String[] lines =
                                                                                        content
                                                                                                .split(
                                                                                                        "\\\\r"
                                                                                                            + "\\\\n");
                                                                                for (String line :
                                                                                        lines) {
                                                                                    TextView
                                                                                            contentText =
                                                                                                    new TextView(
                                                                                                            act);
                                                                                    contentText
                                                                                            .setText(
                                                                                                    line);
                                                                                    contentText
                                                                                            .setTextSize(
                                                                                                    TypedValue
                                                                                                            .COMPLEX_UNIT_SP,
                                                                                                    14);
                                                                                    contentText
                                                                                            .setTextColor(
                                                                                                    ColorUtils
                                                                                                            .getTextColor(
                                                                                                                    ctx));
                                                                                    contentText
                                                                                            .setPadding(
                                                                                                    DimenUtils
                                                                                                            .dp(
                                                                                                                    act,
                                                                                                                    8),
                                                                                                    DimenUtils
                                                                                                            .dp(
                                                                                                                    act,
                                                                                                                    4),
                                                                                                    DimenUtils
                                                                                                            .dp(
                                                                                                                    act,
                                                                                                                    8),
                                                                                                    DimenUtils
                                                                                                            .dp(
                                                                                                                    act,
                                                                                                                    4));
                                                                                    contentContainer
                                                                                            .addView(
                                                                                                    contentText);
                                                                                }

                                                                                if (i
                                                                                        < jsonArray
                                                                                                        .length()
                                                                                                - 1) {
                                                                                    View divider =
                                                                                            new View(
                                                                                                    act);
                                                                                    divider
                                                                                            .setLayoutParams(
                                                                                                    new LinearLayout
                                                                                                            .LayoutParams(
                                                                                                            ViewGroup
                                                                                                                    .LayoutParams
                                                                                                                    .MATCH_PARENT,
                                                                                                            DimenUtils
                                                                                                                    .dp(
                                                                                                                            act,
                                                                                                                            1)));
                                                                                    divider
                                                                                            .setBackgroundColor(
                                                                                                    ColorUtils
                                                                                                            .getDividerColor(
                                                                                                                    ctx));
                                                                                    LinearLayout
                                                                                                    .LayoutParams
                                                                                            dividerLp =
                                                                                                    new LinearLayout
                                                                                                            .LayoutParams(
                                                                                                            ViewGroup
                                                                                                                    .LayoutParams
                                                                                                                    .MATCH_PARENT,
                                                                                                            DimenUtils
                                                                                                                    .dp(
                                                                                                                            act,
                                                                                                                            1));
                                                                                    dividerLp
                                                                                            .setMargins(
                                                                                                    0,
                                                                                                    DimenUtils
                                                                                                            .dp(
                                                                                                                    act,
                                                                                                                    12),
                                                                                                    0,
                                                                                                    DimenUtils
                                                                                                            .dp(
                                                                                                                    act,
                                                                                                                    12));
                                                                                    divider
                                                                                            .setLayoutParams(
                                                                                                    dividerLp);
                                                                                    contentContainer
                                                                                            .addView(
                                                                                                    divider);
                                                                                }
                                                                            }

                                                                            View finalDivider =
                                                                                    new View(act);
                                                                            finalDivider
                                                                                    .setLayoutParams(
                                                                                            new LinearLayout
                                                                                                    .LayoutParams(
                                                                                                    ViewGroup
                                                                                                            .LayoutParams
                                                                                                            .MATCH_PARENT,
                                                                                                    DimenUtils
                                                                                                            .dp(
                                                                                                                    act,
                                                                                                                    1)));
                                                                            finalDivider
                                                                                    .setBackgroundColor(
                                                                                            ColorUtils
                                                                                                    .getDividerColor(
                                                                                                            ctx));
                                                                            LinearLayout
                                                                                            .LayoutParams
                                                                                    finalDividerLp =
                                                                                            new LinearLayout
                                                                                                    .LayoutParams(
                                                                                                    ViewGroup
                                                                                                            .LayoutParams
                                                                                                            .MATCH_PARENT,
                                                                                                    DimenUtils
                                                                                                            .dp(
                                                                                                                    act,
                                                                                                                    1));
                                                                            finalDividerLp
                                                                                    .setMargins(
                                                                                            0,
                                                                                            DimenUtils
                                                                                                    .dp(
                                                                                                            act,
                                                                                                            12),
                                                                                            0,
                                                                                            DimenUtils
                                                                                                    .dp(
                                                                                                            act,
                                                                                                            8));
                                                                            finalDivider
                                                                                    .setLayoutParams(
                                                                                            finalDividerLp);
                                                                            contentContainer
                                                                                    .addView(
                                                                                            finalDivider);

                                                                            TextView continuedText =
                                                                                    new TextView(
                                                                                            act);
                                                                            continuedText.setText(
                                                                                    LocalizedStringProvider
                                                                                            .getInstance()
                                                                                            .get(
                                                                                                    ctx,
                                                                                                    "to_be_continued"));
                                                                            continuedText
                                                                                    .setTextSize(
                                                                                            TypedValue
                                                                                                    .COMPLEX_UNIT_SP,
                                                                                            14);
                                                                            continuedText
                                                                                    .setTextColor(
                                                                                            ColorUtils
                                                                                                    .getHintColor(
                                                                                                            ctx));
                                                                            continuedText
                                                                                    .setTypeface(
                                                                                            null,
                                                                                            Typeface
                                                                                                    .ITALIC);
                                                                            continuedText
                                                                                    .setGravity(
                                                                                            Gravity
                                                                                                    .CENTER);
                                                                            continuedText
                                                                                    .setPadding(
                                                                                            0,
                                                                                            0,
                                                                                            0,
                                                                                            DimenUtils
                                                                                                    .dp(
                                                                                                            act,
                                                                                                            16));
                                                                            contentContainer
                                                                                    .addView(
                                                                                            continuedText);

                                                                            LinearLayout
                                                                                    bottomContainer =
                                                                                            new LinearLayout(
                                                                                                    act);
                                                                            bottomContainer
                                                                                    .setOrientation(
                                                                                            LinearLayout
                                                                                                    .HORIZONTAL);
                                                                            bottomContainer
                                                                                    .setGravity(
                                                                                            Gravity
                                                                                                    .CENTER);

                                                                            TextView bottomText =
                                                                                    new TextView(
                                                                                            act);
                                                                            bottomText.setText(
                                                                                    LocalizedStringProvider
                                                                                                    .getInstance()
                                                                                                    .get(
                                                                                                            ctx,
                                                                                                            "shisui_source_credit")
                                                                                            + " ");
                                                                            bottomText.setTextSize(
                                                                                    TypedValue
                                                                                            .COMPLEX_UNIT_SP,
                                                                                    12);
                                                                            bottomText.setTextColor(
                                                                                    ColorUtils
                                                                                            .getHintColor(
                                                                                                    ctx));
                                                                            bottomContainer.addView(
                                                                                    bottomText);
                                                                            SpannableString ss =
                                                                                    new SpannableString(
                                                                                            "sgfox");
                                                                            ClickableSpan
                                                                                    clickableSpan =
                                                                                            new ClickableSpan() {
                                                                                                @Override
                                                                                                public
                                                                                                void
                                                                                                        onClick(
                                                                                                                View
                                                                                                                        widget) {
                                                                                                    ViewUtils
                                                                                                            .openUrl(
                                                                                                                    act,
                                                                                                                    "https://www.sgfox.cc/archives/via-shisui.html");
                                                                                                    ToastUtils
                                                                                                            .showToast(
                                                                                                                    act,
                                                                                                                    LocalizedStringProvider
                                                                                                                            .getInstance()
                                                                                                                            .get(
                                                                                                                                    ctx,
                                                                                                                                    "url_opened"));
                                                                                                }
                                                                                            };

                                                                            ss.setSpan(
                                                                                    clickableSpan,
                                                                                    0,
                                                                                    ss.length(),
                                                                                    Spanned
                                                                                            .SPAN_EXCLUSIVE_EXCLUSIVE);
                                                                            ss.setSpan(
                                                                                    new ForegroundColorSpan(
                                                                                            ColorUtils
                                                                                                    .getTitleColor(
                                                                                                            ctx)),
                                                                                    0,
                                                                                    ss.length(),
                                                                                    Spanned
                                                                                            .SPAN_EXCLUSIVE_EXCLUSIVE);

                                                                            TextView sgfoxText =
                                                                                    new TextView(
                                                                                            act);
                                                                            sgfoxText.setText(ss);
                                                                            sgfoxText.setTextSize(
                                                                                    TypedValue
                                                                                            .COMPLEX_UNIT_SP,
                                                                                    12);
                                                                            sgfoxText
                                                                                    .setMovementMethod(
                                                                                            LinkMovementMethod
                                                                                                    .getInstance());
                                                                            bottomContainer.addView(
                                                                                    sgfoxText);

                                                                            LinearLayout
                                                                                            .LayoutParams
                                                                                    bottomLp =
                                                                                            new LinearLayout
                                                                                                    .LayoutParams(
                                                                                                    ViewGroup
                                                                                                            .LayoutParams
                                                                                                            .WRAP_CONTENT,
                                                                                                    ViewGroup
                                                                                                            .LayoutParams
                                                                                                            .WRAP_CONTENT);
                                                                            bottomLp.gravity =
                                                                                    Gravity.CENTER;
                                                                            bottomLp.topMargin =
                                                                                    DimenUtils.dp(
                                                                                            act, 8);
                                                                            contentContainer
                                                                                    .addView(
                                                                                            bottomContainer,
                                                                                            bottomLp);

                                                                        } catch (JSONException e) {
                                                                            loadingText.setText(
                                                                                    LocalizedStringProvider
                                                                                            .getInstance()
                                                                                            .get(
                                                                                                    ctx,
                                                                                                    "shisui_load_failed"));
                                                                        }
                                                                    }
                                                                });
                                                    } else {
                                                        act.runOnUiThread(
                                                                new Runnable() {
                                                                    @Override
                                                                    public void run() {
                                                                        loadingText.setText(
                                                                                LocalizedStringProvider
                                                                                        .getInstance()
                                                                                        .get(
                                                                                                ctx,
                                                                                                "shisui_load_failed"));
                                                                    }
                                                                });
                                                    }
                                                } catch (Exception e) {
                                                    act.runOnUiThread(
                                                            new Runnable() {
                                                                @Override
                                                                public void run() {
                                                                    loadingText.setText(
                                                                            LocalizedStringProvider
                                                                                    .getInstance()
                                                                                    .get(
                                                                                            ctx,
                                                                                            "shisui_load_failed"));
                                                                }
                                                            });
                                                }
                                            }
                                        })
                                .start();

                        scrollRoot.addView(root);
                        dialogContainer.addView(scrollRoot);

                        Window win = dialog.getWindow();
                        if (win != null) {
                            win.setBackgroundDrawableResource(android.R.color.transparent);
                            win.setGravity(Gravity.CENTER);
                            DisplayMetrics dialogMetrics = new DisplayMetrics();
                            act.getWindowManager().getDefaultDisplay().getMetrics(dialogMetrics);
                            int dialogWidth = (int) (dialogMetrics.widthPixels * 0.9);
                            WindowManager.LayoutParams dialogLp = new WindowManager.LayoutParams();
                            dialogLp.copyFrom(win.getAttributes());
                            dialogLp.width = dialogWidth;
                            dialogLp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
                            dialogLp.gravity = Gravity.CENTER;
                            win.setAttributes(dialogLp);
                        }

                        dialog.setContentView(dialogContainer);
                        dialog.show();
                        ViewUtils.animateDialogEntrance(root, act);

                        WindowManager.LayoutParams lp = new WindowManager.LayoutParams();
                        lp.copyFrom(dialog.getWindow().getAttributes());
                        lp.width = (int) (act.getResources().getDisplayMetrics().widthPixels * 0.9);
                        dialog.getWindow().setAttributes(lp);
                    }
                });
    }

    public static void showStorageManagerDialog(final Activity act) {
        if (act == null) return;

        final String packageName = act.getPackageName();

        final File internalDir = new File("/data/user/0/" + packageName + "/files/BetterVia/");
        final File externalDir =
                new File("/storage/emulated/0/Android/data/" + packageName + "/files/BetterVia/");

        final String sizeStr =
                FileUtils.formatSize(
                        FileUtils.getFolderSize(internalDir)
                                + FileUtils.getFolderSize(externalDir));

        SettingsUI.showStorageManagerDialog(
                act,
                sizeStr,
                new Runnable() {
                    @Override
                    public void run() {
                        FileUtils.deleteFolder(internalDir);
                        FileUtils.deleteFolder(externalDir);
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        performDeepClean(act, packageName, null);
                    }
                });
    }

    private static void performDeepClean(
            final Activity act, final String packageName, final Button triggerBtn) {

        if (triggerBtn != null) {
            triggerBtn.setEnabled(false);
            triggerBtn.setText(LocalizedStringProvider.getInstance().get(act, "storage_cleaning"));
        }

        final ProgressBar progressBar = new ProgressBar(act);
        progressBar.setIndeterminate(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            progressBar.setIndeterminateTintList(
                    ColorStateList.valueOf(ColorUtils.getOkBtnBgColor(act)));
        }

        final AlertDialog loadingDialog =
                new AlertDialog.Builder(act)
                        .setTitle(
                                LocalizedStringProvider.getInstance()
                                        .get(act, "storage_cleaning_title"))
                        .setView(progressBar)
                        .setCancelable(false)
                        .create();

        SettingsUI.applyAlertDialogTheme(act, act, loadingDialog);
        loadingDialog.show();

        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {

                                boolean success = true;

                                try {

                                    File internalDir =
                                            new File(
                                                    "/data/user/0/"
                                                            + packageName
                                                            + "/files/BetterVia/");
                                    File externalDir =
                                            new File(
                                                    "/storage/emulated/0/Android/data/"
                                                            + packageName
                                                            + "/files/BetterVia/");
                                    File prefFile =
                                            new File(
                                                    "/data/user/0/"
                                                            + packageName
                                                            + "/shared_prefs/BetterVia.xml");

                                    FileUtils.safeDelete(internalDir);
                                    FileUtils.safeDelete(externalDir);

                                    if (prefFile.exists()) {
                                        prefFile.delete();
                                    }

                                } catch (Throwable t) {
                                    success = false;
                                }

                                final boolean finalSuccess = success;

                                act.runOnUiThread(
                                        new Runnable() {
                                            @Override
                                            public void run() {

                                                loadingDialog.dismiss();

                                                if (finalSuccess) {

                                                    ToastUtils.showToast(
                                                            act,
                                                            LocalizedStringProvider.getInstance()
                                                                    .get(
                                                                            act,
                                                                            "storage_clean_success"));

                                                    act.getWindow()
                                                            .getDecorView()
                                                            .postDelayed(
                                                                    new Runnable() {
                                                                        @Override
                                                                        public void run() {
                                                                            Process.killProcess(
                                                                                    Process
                                                                                            .myPid());
                                                                            System.exit(0);
                                                                        }
                                                                    },
                                                                    800);

                                                } else {

                                                    if (triggerBtn != null) {
                                                        triggerBtn.setEnabled(true);
                                                        triggerBtn.setText(
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                act,
                                                                                "storage_confirm_delete"));
                                                    }

                                                    ToastUtils.showToast(
                                                            act,
                                                            LocalizedStringProvider.getInstance()
                                                                    .get(
                                                                            act,
                                                                            "storage_clean_failed"));
                                                }
                                            }
                                        });
                            }
                        })
                .start();
    }

    public static void showVersionErrorDialog(final Context ctx) {
        if (ctx == null) {
            return;
        }

        try {
            Activity activity = Hook.getCurrentActivity();
            if (activity == null) {
                activity = (Activity) Hook.getStaticContext();
            }

            if (activity == null) {
                return;
            }

            final Activity finalActivity = activity;
            finalActivity.runOnUiThread(
                    new Runnable() {
                        @Override
                        public void run() {
                            if (finalActivity.isFinishing() || finalActivity.isDestroyed()) {
                                return;
                            }

                            try {
                                final FrameLayout overlay = new FrameLayout(finalActivity);
                                overlay.setBackgroundColor(0xCC000000);

                                TextView titleView = new TextView(finalActivity);
                                titleView.setText(
                                        LocalizedStringProvider.getInstance()
                                                .get(ctx, "version_error_title"));
                                titleView.setTextColor(Color.WHITE);
                                titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                                titleView.setTypeface(null, Typeface.BOLD);
                                titleView.setPadding(
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 12),
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 8));

                                TextView hintView = new TextView(finalActivity);
                                hintView.setText(
                                        LocalizedStringProvider.getInstance()
                                                .get(ctx, "version_error_hint"));
                                hintView.setTextColor(Color.WHITE);
                                hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                                hintView.setMaxWidth(DimenUtils.dp(finalActivity, 320));
                                hintView.setEllipsize(TextUtils.TruncateAt.END);
                                hintView.setSingleLine(true);
                                hintView.setPadding(
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 8),
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 8));

                                final TextView cleaningView = new TextView(finalActivity);
                                cleaningView.setText(
                                        LocalizedStringProvider.getInstance()
                                                .get(ctx, "version_error_cleaning"));
                                cleaningView.setTextColor(Color.GREEN);
                                cleaningView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                                cleaningView.setPadding(
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 8),
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 12));
                                cleaningView.setVisibility(View.GONE);

                                GradientDrawable bg = new GradientDrawable();
                                bg.setColor(0xCC000000);
                                bg.setCornerRadius(DimenUtils.dp(finalActivity, 12));
                                overlay.setBackgroundDrawable(bg);

                                LinearLayout layout = new LinearLayout(finalActivity);
                                layout.setOrientation(LinearLayout.VERTICAL);
                                layout.addView(titleView);
                                layout.addView(hintView);
                                layout.addView(cleaningView);

                                overlay.setOnClickListener(
                                        new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                cleaningView.setVisibility(View.VISIBLE);

                                                overlay.setClickable(false);

                                                performVersionErrorClean(finalActivity);
                                            }
                                        });

                                overlay.addView(layout);

                                int marginTop = DimenUtils.dp(finalActivity, 16);

                                FrameLayout.LayoutParams params =
                                        new FrameLayout.LayoutParams(
                                                DimenUtils.dp(finalActivity, 320),
                                                ViewGroup.LayoutParams.WRAP_CONTENT);
                                params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                                params.setMargins(
                                        DimenUtils.dp(finalActivity, 16),
                                        marginTop,
                                        DimenUtils.dp(finalActivity, 16),
                                        0);

                                ViewGroup decorView =
                                        (ViewGroup) finalActivity.getWindow().getDecorView();
                                decorView.addView(overlay, params);

                                TranslateAnimation slideInAnimation =
                                        new TranslateAnimation(
                                                Animation.RELATIVE_TO_PARENT,
                                                -1.0f,
                                                Animation.RELATIVE_TO_PARENT,
                                                0.0f,
                                                Animation.RELATIVE_TO_PARENT,
                                                0.0f,
                                                Animation.RELATIVE_TO_PARENT,
                                                0.0f);
                                slideInAnimation.setDuration(300);
                                slideInAnimation.setInterpolator(new DecelerateInterpolator());
                                overlay.startAnimation(slideInAnimation);

                                final Handler dismissHandler = new Handler(Looper.getMainLooper());

                                dismissHandler.postDelayed(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                TranslateAnimation slideOutAnimation =
                                                        new TranslateAnimation(
                                                                Animation.RELATIVE_TO_PARENT,
                                                                0.0f,
                                                                Animation.RELATIVE_TO_PARENT,
                                                                1.0f,
                                                                Animation.RELATIVE_TO_PARENT,
                                                                0.0f,
                                                                Animation.RELATIVE_TO_PARENT,
                                                                0.0f);
                                                slideOutAnimation.setDuration(300);
                                                slideOutAnimation.setInterpolator(
                                                        new AccelerateInterpolator());
                                                slideOutAnimation.setAnimationListener(
                                                        new Animation.AnimationListener() {
                                                            @Override
                                                            public void onAnimationStart(
                                                                    Animation animation) {}

                                                            @Override
                                                            public void onAnimationEnd(
                                                                    Animation animation) {
                                                                ViewGroup parent =
                                                                        (ViewGroup)
                                                                                overlay.getParent();
                                                                if (parent != null) {
                                                                    parent.removeView(overlay);
                                                                }
                                                                LogUtils.log(
                                                                        "[BetterVia] 版本错误提示框已自动消失");
                                                            }

                                                            @Override
                                                            public void onAnimationRepeat(
                                                                    Animation animation) {}
                                                        });
                                                overlay.startAnimation(slideOutAnimation);
                                            }
                                        },
                                        URL_SCHEME_DISPLAY_DURATION);

                                LogUtils.log("[BetterVia] 已显示版本错误提示框");
                            } catch (Exception e) {
                                LogUtils.log("[BetterVia] 显示版本错误提示框失败: " + e);
                            }
                        }
                    });
        } catch (Exception e) {
            LogUtils.log("[BetterVia] 显示版本错误提示框失败: " + e);
        }
    }

    private static void performVersionErrorClean(final Activity act) {
        final String packageName = act.getPackageName();

        final ProgressBar progressBar = new ProgressBar(act);
        progressBar.setIndeterminate(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            progressBar.setIndeterminateTintList(ColorStateList.valueOf(0xFFFFFFFF));
        }

        final AlertDialog loadingDialog =
                new AlertDialog.Builder(act)
                        .setTitle(
                                LocalizedStringProvider.getInstance()
                                        .get(act, "version_error_cleaning"))
                        .setView(progressBar)
                        .setCancelable(false)
                        .create();

        Window window = loadingDialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new GradientDrawable());
            window.setBackgroundDrawableResource(android.R.color.transparent);
            GradientDrawable dialogBg = new GradientDrawable();
            dialogBg.setColor(0xCC000000);
            dialogBg.setCornerRadius(DimenUtils.dp(act, 12));
            window.setBackgroundDrawable(dialogBg);
        }

        loadingDialog.show();

        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                boolean success = true;

                                try {
                                    File internalDir =
                                            new File(
                                                    "/data/user/0/"
                                                            + packageName
                                                            + "/files/BetterVia/");
                                    File externalDir =
                                            new File(
                                                    "/storage/emulated/0/Android/data/"
                                                            + packageName
                                                            + "/files/BetterVia/");
                                    File prefFile =
                                            new File(
                                                    "/data/user/0/"
                                                            + packageName
                                                            + "/shared_prefs/BetterVia.xml");

                                    FileUtils.safeDelete(internalDir);
                                    FileUtils.safeDelete(externalDir);

                                    if (prefFile.exists()) {
                                        prefFile.delete();
                                    }

                                } catch (Throwable t) {
                                    success = false;
                                    LogUtils.log("[BetterVia] 清除数据失败: " + t);
                                }

                                final boolean finalSuccess = success;

                                act.runOnUiThread(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                loadingDialog.dismiss();

                                                if (finalSuccess) {
                                                    ToastUtils.showToast(
                                                            act,
                                                            LocalizedStringProvider.getInstance()
                                                                    .get(
                                                                            act,
                                                                            "storage_clean_success"));

                                                    act.getWindow()
                                                            .getDecorView()
                                                            .postDelayed(
                                                                    new Runnable() {
                                                                        @Override
                                                                        public void run() {
                                                                            Process.killProcess(
                                                                                    Process
                                                                                            .myPid());
                                                                            System.exit(0);
                                                                        }
                                                                    },
                                                                    800);
                                                } else {
                                                    ToastUtils.showToast(
                                                            act,
                                                            LocalizedStringProvider.getInstance()
                                                                    .get(
                                                                            act,
                                                                            "storage_clean_failed"));
                                                }
                                            }
                                        });
                            }
                        })
                .start();
    }

    public static void showUrlSchemeToast(final Context ctx, final String urlScheme) {
        if (ctx == null || urlScheme == null) {
            return;
        }

        try {
            synchronized (displayedUrlSchemes) {
                if (displayedUrlSchemes.contains(urlScheme)) {
                    return;
                }
                displayedUrlSchemes.add(urlScheme);
            }

            Activity activity = Hook.getCurrentActivity();
            if (activity == null) {
                activity = (Activity) Hook.getStaticContext();
            }

            if (activity == null) {
                return;
            }

            final Activity finalActivity = activity;
            finalActivity.runOnUiThread(
                    new Runnable() {
                        @Override
                        public void run() {
                            if (finalActivity.isFinishing() || finalActivity.isDestroyed()) {
                                return;
                            }

                            try {
                                final FrameLayout overlay = new FrameLayout(finalActivity);
                                overlay.setBackgroundColor(0xCC000000);

                                TextView titleView = new TextView(finalActivity);
                                titleView.setText(
                                        LocalizedStringProvider.getInstance()
                                                .get(ctx, "url_scheme_detected"));
                                titleView.setTextColor(Color.WHITE);
                                titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                                titleView.setTypeface(null, Typeface.BOLD);
                                titleView.setPadding(
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 12),
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 8));

                                final TextView textView = new TextView(finalActivity);
                                textView.setText(urlScheme);
                                textView.setTextColor(Color.WHITE);
                                textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                                textView.setPadding(
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 8),
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 8));
                                textView.setMaxWidth(DimenUtils.dp(finalActivity, 320));
                                textView.setEllipsize(TextUtils.TruncateAt.END);
                                textView.setSingleLine(true);

                                final TextView hintView = new TextView(finalActivity);
                                hintView.setText(
                                        LocalizedStringProvider.getInstance()
                                                .get(ctx, "url_scheme_copied"));
                                hintView.setTextColor(Color.GREEN);
                                hintView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
                                hintView.setPadding(
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 8),
                                        DimenUtils.dp(finalActivity, 16),
                                        DimenUtils.dp(finalActivity, 12));
                                hintView.setVisibility(View.GONE);

                                GradientDrawable bg = new GradientDrawable();
                                bg.setColor(0xCC000000);
                                bg.setCornerRadius(DimenUtils.dp(finalActivity, 12));
                                overlay.setBackgroundDrawable(bg);

                                LinearLayout layout = new LinearLayout(finalActivity);
                                layout.setOrientation(LinearLayout.VERTICAL);
                                layout.addView(titleView);
                                layout.addView(textView);
                                layout.addView(hintView);

                                overlay.setOnClickListener(
                                        new View.OnClickListener() {
                                            @Override
                                            public void onClick(View v) {
                                                try {
                                                    ClipboardManager clipboard =
                                                            (ClipboardManager)
                                                                    finalActivity.getSystemService(
                                                                            Context
                                                                                    .CLIPBOARD_SERVICE);
                                                    android.content.ClipData clip =
                                                            android.content.ClipData.newPlainText(
                                                                    "URL Scheme", urlScheme);
                                                    clipboard.setPrimaryClip(clip);

                                                    hintView.setVisibility(View.VISIBLE);

                                                    new Handler()
                                                            .postDelayed(
                                                                    new Runnable() {
                                                                        @Override
                                                                        public void run() {
                                                                            hintView.setVisibility(
                                                                                    View.GONE);
                                                                        }
                                                                    },
                                                                    2000);

                                                    LogUtils.log(
                                                            "[BetterVia] 已复制URL Scheme: "
                                                                    + urlScheme);
                                                } catch (Exception e) {
                                                    LogUtils.log(
                                                            "[BetterVia] 复制URL Scheme失败: " + e);
                                                }
                                            }
                                        });

                                overlay.addView(layout);

                                int overlayIndex;
                                synchronized (urlSchemeOverlays) {
                                    overlayIndex = urlSchemeOverlays.size();
                                    urlSchemeOverlays.add(overlay);
                                    urlSchemeTextViews.add(textView);
                                }

                                int marginTop =
                                        DimenUtils.dp(finalActivity, 16)
                                                + overlayIndex
                                                        * (DimenUtils.dp(finalActivity, 110));

                                FrameLayout.LayoutParams params =
                                        new FrameLayout.LayoutParams(
                                                DimenUtils.dp(finalActivity, 320),
                                                ViewGroup.LayoutParams.WRAP_CONTENT);
                                params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
                                params.setMargins(
                                        DimenUtils.dp(finalActivity, 16),
                                        marginTop,
                                        DimenUtils.dp(finalActivity, 16),
                                        0);

                                ViewGroup decorView =
                                        (ViewGroup) finalActivity.getWindow().getDecorView();
                                decorView.addView(overlay, params);

                                TranslateAnimation slideInAnimation =
                                        new TranslateAnimation(
                                                Animation.RELATIVE_TO_PARENT,
                                                -1.0f,
                                                Animation.RELATIVE_TO_PARENT,
                                                0.0f,
                                                Animation.RELATIVE_TO_PARENT,
                                                0.0f,
                                                Animation.RELATIVE_TO_PARENT,
                                                0.0f);
                                slideInAnimation.setDuration(300);
                                slideInAnimation.setInterpolator(new DecelerateInterpolator());
                                overlay.startAnimation(slideInAnimation);

                                final Handler dismissHandler = new Handler(Looper.getMainLooper());
                                synchronized (urlSchemeDismissHandlers) {
                                    urlSchemeDismissHandlers.add(dismissHandler);
                                }

                                dismissHandler.postDelayed(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                TranslateAnimation slideOutAnimation =
                                                        new TranslateAnimation(
                                                                Animation.RELATIVE_TO_PARENT, 0.0f,
                                                                Animation.RELATIVE_TO_PARENT, 1.0f,
                                                                Animation.RELATIVE_TO_PARENT, 0.0f,
                                                                Animation.RELATIVE_TO_PARENT, 0.0f);
                                                slideOutAnimation.setDuration(300);
                                                slideOutAnimation.setInterpolator(
                                                        new AccelerateInterpolator());
                                                slideOutAnimation.setAnimationListener(
                                                        new Animation.AnimationListener() {
                                                            @Override
                                                            public void onAnimationStart(
                                                                    Animation animation) {}

                                                            @Override
                                                            public void onAnimationEnd(
                                                                    Animation animation) {
                                                                ViewGroup parent =
                                                                        (ViewGroup)
                                                                                overlay.getParent();
                                                                if (parent != null) {
                                                                    parent.removeView(overlay);
                                                                }

                                                                synchronized (urlSchemeOverlays) {
                                                                    urlSchemeOverlays.remove(
                                                                            overlay);
                                                                    urlSchemeTextViews.remove(
                                                                            textView);
                                                                }
                                                                synchronized (
                                                                        urlSchemeDismissHandlers) {
                                                                    urlSchemeDismissHandlers.remove(
                                                                            dismissHandler);
                                                                }
                                                                synchronized (displayedUrlSchemes) {
                                                                    displayedUrlSchemes.remove(
                                                                            urlScheme);
                                                                }

                                                                LogUtils.log(
                                                                        "[BetterVia] URL"
                                                                            + " Scheme浮窗已自动消失: "
                                                                                + urlScheme);
                                                            }

                                                            @Override
                                                            public void onAnimationRepeat(
                                                                    Animation animation) {}
                                                        });
                                                overlay.startAnimation(slideOutAnimation);
                                            }
                                        },
                                        URL_SCHEME_DISPLAY_DURATION);

                                LogUtils.log(
                                        "[BetterVia] 已显示URL Scheme浮窗（第"
                                                + (overlayIndex + 1)
                                                + "个）: "
                                                + urlScheme);
                            } catch (Exception e) {
                                LogUtils.log("[BetterVia] 显示URL Scheme浮窗失败: " + e);
                            }
                        }
                    });
        } catch (Exception e) {
            LogUtils.log("[BetterVia] 显示URL Scheme失败: " + e);
        }
    }
}
