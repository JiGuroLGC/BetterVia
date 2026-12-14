package pages;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

import i18n.LocalizedStringProvider;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import ui.SettingsUI;

import utils.*;

import xposed.Hook;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

public final class RulePages {

    private final Hook host;

    public RulePages(Hook host) {
        this.host = host;
    }

    public void showAdBlockRulesDialog(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;

        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        if (act.isFinishing() || act.isDestroyed()) return;

                        final int bgColor = ColorUtils.getBgColor(ctx);
                        final int textColor = ColorUtils.getTextColor(ctx);
                        final int hintColor = ColorUtils.getHintColor(ctx);
                        final int okBtnBgColor = ColorUtils.getOkBtnBgColor(ctx);
                        final int okBtnTextColor = ColorUtils.getOkBtnTextColor(ctx);

                        final Dialog dialog = new Dialog(act);
                        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        dialog.setCancelable(true);
                        FrameLayout dialogContainer = new FrameLayout(act);
                        GradientDrawable containerBg = new GradientDrawable();
                        containerBg.setColor(bgColor);
                        containerBg.setCornerRadius(DimenUtils.dp(act, 24));
                        dialogContainer.setBackground(containerBg);

                        ScrollView scrollRoot = new ScrollView(act);
                        scrollRoot.setPadding(0, 0, 0, 0);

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
                                        .get(ctx, "ad_block_rules_dialog_title"));
                        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
                        title.setTextColor(textColor);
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
                                        .get(ctx, "ad_block_rules_subtitle"));
                        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        subtitle.setTextColor(hintColor);
                        subtitle.setGravity(Gravity.CENTER);
                        subtitle.setPadding(0, 0, 0, DimenUtils.dp(act, 24));
                        root.addView(subtitle);
                        final LinearLayout rulesContainer = new LinearLayout(act);
                        rulesContainer.setOrientation(LinearLayout.VERTICAL);
                        rulesContainer.setLayoutParams(
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT));
                        final LinearLayout emptyStateContainer = new LinearLayout(act);
                        emptyStateContainer.setOrientation(LinearLayout.VERTICAL);
                        emptyStateContainer.setGravity(Gravity.CENTER);
                        emptyStateContainer.setPadding(
                                0, DimenUtils.dp(act, 48), 0, DimenUtils.dp(act, 48));
                        emptyStateContainer.setVisibility(View.GONE);
                        final ImageView errorIcon = new ImageView(act);
                        errorIcon.setImageResource(android.R.drawable.ic_menu_report_image);
                        errorIcon.setColorFilter(hintColor);
                        errorIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                        LinearLayout.LayoutParams iconLp =
                                new LinearLayout.LayoutParams(
                                        DimenUtils.dp(act, 64), DimenUtils.dp(act, 64));
                        iconLp.gravity = Gravity.CENTER;
                        iconLp.bottomMargin = DimenUtils.dp(act, 16);
                        emptyStateContainer.addView(errorIcon, iconLp);
                        final TextView emptyStateText = new TextView(act);
                        emptyStateText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        emptyStateText.setTextColor(hintColor);
                        emptyStateText.setGravity(Gravity.CENTER);
                        emptyStateText.setPadding(
                                DimenUtils.dp(act, 32), 0, DimenUtils.dp(act, 32), 0);
                        emptyStateContainer.addView(emptyStateText);

                        root.addView(rulesContainer);
                        root.addView(emptyStateContainer);
                        Button ok = new Button(act);
                        ViewUtils.applyClickAnim(ok);
                        ok.setText(LocalizedStringProvider.getInstance().get(ctx, "dialog_ok"));
                        ok.setTextColor(okBtnTextColor);
                        ok.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        ok.setTypeface(null, Typeface.BOLD);
                        ok.setPadding(0, DimenUtils.dp(act, 14), 0, DimenUtils.dp(act, 14));
                        ok.setBackground(ViewUtils.getRoundBg(act, okBtnBgColor, 12));

                        LinearLayout.LayoutParams okLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        okLp.topMargin = DimenUtils.dp(act, 16);
                        root.addView(ok, okLp);

                        scrollRoot.addView(root);
                        dialogContainer.addView(scrollRoot);
                        dialog.setContentView(dialogContainer);
                        Window window = dialog.getWindow();
                        if (window != null) {
                            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                            DisplayMetrics metrics = new DisplayMetrics();
                            act.getWindowManager().getDefaultDisplay().getMetrics(metrics);
                            int width = (int) (metrics.widthPixels * 0.9);
                            WindowManager.LayoutParams layoutParams =
                                    new WindowManager.LayoutParams();
                            layoutParams.copyFrom(window.getAttributes());
                            layoutParams.width = width;
                            layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
                            layoutParams.gravity = Gravity.CENTER;
                            window.setAttributes(layoutParams);
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
                                window.setClipToOutline(true);
                            }
                        }

                        ok.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        dialog.dismiss();
                                    }
                                });
                        showRulesLoadingState(
                                act, ctx, rulesContainer, emptyStateContainer, emptyStateText);
                        loadRulesFromNetwork(
                                ctx,
                                new RulesLoadCallback() {
                                    @Override
                                    public void onRulesLoaded(final List<RuleInfo> rules) {
                                        if (act != null && !act.isFinishing()) {
                                            act.runOnUiThread(
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            refreshRulesList(
                                                                    act,
                                                                    ctx,
                                                                    rulesContainer,
                                                                    emptyStateContainer,
                                                                    emptyStateText,
                                                                    rules);
                                                        }
                                                    });
                                        }
                                    }

                                    @Override
                                    public void onLoadFailed(final String error) {
                                        if (act != null && !act.isFinishing()) {
                                            act.runOnUiThread(
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            showRulesErrorState(
                                                                    act,
                                                                    ctx,
                                                                    rulesContainer,
                                                                    emptyStateContainer,
                                                                    emptyStateText,
                                                                    error);
                                                        }
                                                    });
                                        }
                                    }
                                });

                        dialog.show();
                        ViewUtils.animateDialogEntrance(root, act);
                    }
                });
    }

    private void showRuleDetailDialog(final Context ctx, final RuleInfo rule) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;

        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        final AlertDialog[] detailDialogRef = new AlertDialog[1];
                        AlertDialog.Builder builder = new AlertDialog.Builder(act);
                        builder.setTitle(rule.getName(ctx));

                        ScrollView scrollView = new ScrollView(act);
                        scrollView.setPadding(
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16));
                        scrollView.setBackground(new ColorDrawable(Color.TRANSPARENT));

                        LinearLayout layout = new LinearLayout(act);
                        layout.setOrientation(LinearLayout.VERTICAL);
                        layout.setPadding(
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 24));

                        GradientDrawable bg = new GradientDrawable();
                        bg.setColor(ColorUtils.getBgColor(ctx));
                        bg.setCornerRadius(DimenUtils.dp(act, 24));
                        layout.setBackground(bg);

                        TextView detailText = new TextView(act);
                        detailText.setText(rule.getDetail(ctx));
                        detailText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        detailText.setTextColor(ColorUtils.getTextColor(ctx));
                        detailText.setLineSpacing(DimenUtils.dp(act, 4), 1.2f);
                        layout.addView(detailText);
                        if (rule.author != null && !rule.author.isEmpty()) {
                            TextView authorText = new TextView(act);
                            authorText.setText(
                                    LocalizedStringProvider.getInstance().get(ctx, "rule_author")
                                            + ": "
                                            + rule.author);
                            authorText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                            authorText.setTextColor(ColorUtils.getHintColor(ctx));
                            authorText.setPadding(0, DimenUtils.dp(act, 8), 0, 0);
                            layout.addView(authorText);
                        }
                        if (rule.homepage != null && !rule.homepage.isEmpty()) {
                            TextView homepageText = new TextView(act);
                            homepageText.setText(
                                    LocalizedStringProvider.getInstance().get(ctx, "rule_homepage")
                                            + ": "
                                            + rule.homepage);
                            homepageText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                            homepageText.setTextColor(ColorUtils.getTitleColor(ctx));
                            homepageText.setPadding(0, DimenUtils.dp(act, 8), 0, 0);
                            homepageText.setPaintFlags(
                                    homepageText.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);
                            homepageText.setOnClickListener(
                                    new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            try {
                                                Intent intent =
                                                        new Intent(
                                                                Intent.ACTION_VIEW,
                                                                Uri.parse(rule.homepage));
                                                act.startActivity(intent);
                                            } catch (Exception e) {
                                                ToastUtils.showToast(
                                                        act,
                                                        LocalizedStringProvider.getInstance()
                                                                .get(ctx, "cannot_open_homepage"));
                                            }
                                        }
                                    });
                            layout.addView(homepageText);
                        }
                        LinearLayout buttonContainer = new LinearLayout(act);
                        buttonContainer.setOrientation(LinearLayout.VERTICAL);
                        buttonContainer.setPadding(0, DimenUtils.dp(act, 16), 0, 0);
                        int channelIndex = 1;
                        for (final Map.Entry<String, String> entry : rule.downloadUrls.entrySet()) {
                            Button downloadBtn = new Button(act);
                            ViewUtils.applyClickAnim(downloadBtn);
                            downloadBtn.setText(
                                    LocalizedStringProvider.getInstance().get(ctx, "rule_channel")
                                            + " "
                                            + channelIndex
                                            + " - "
                                            + entry.getKey());
                            downloadBtn.setTextColor(ColorUtils.getOkBtnTextColor(ctx));
                            downloadBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                            downloadBtn.setPadding(
                                    DimenUtils.dp(act, 16),
                                    DimenUtils.dp(act, 12),
                                    DimenUtils.dp(act, 16),
                                    DimenUtils.dp(act, 12));
                            downloadBtn.setBackground(
                                    ViewUtils.getRoundBg(act, ColorUtils.getOkBtnBgColor(ctx), 8));

                            LinearLayout.LayoutParams btnLp =
                                    new LinearLayout.LayoutParams(
                                            ViewGroup.LayoutParams.MATCH_PARENT,
                                            ViewGroup.LayoutParams.WRAP_CONTENT);
                            btnLp.bottomMargin = DimenUtils.dp(act, 8);
                            buttonContainer.addView(downloadBtn, btnLp);

                            downloadBtn.setOnClickListener(
                                    new View.OnClickListener() {
                                        @Override
                                        public void onClick(View v) {
                                            host.copyToClipboard(act, entry.getValue());
                                            ToastUtils.showToast(
                                                    act,
                                                    LocalizedStringProvider.getInstance()
                                                            .get(ctx, "rule_link_copied"));
                                        }
                                    });

                            channelIndex++;
                        }

                        layout.addView(buttonContainer);
                        scrollView.addView(layout);
                        builder.setView(scrollView);

                        builder.setNegativeButton(
                                LocalizedStringProvider.getInstance().get(ctx, "dialog_cancel"),
                                null);
                        detailDialogRef[0] = builder.create();
                        detailDialogRef[0].show();
                        SettingsUI.applyAlertDialogTheme(act, ctx, detailDialogRef[0]);
                        ViewUtils.animateDialogEntrance(layout, act);
                    }
                });
    }

    private void loadRulesFromNetwork(final Context ctx, final RulesLoadCallback callback) {
        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String networkSource =
                                            PrefsUtils.getPrefString(
                                                    ctx,
                                                    PrefsUtils.KEY_NETWORK_SOURCE,
                                                    PrefsUtils.DEFAULT_NETWORK_SOURCE);
                                    String rulesUrl =
                                            networkSource.equals(PrefsUtils.NETWORK_SOURCE_VERCEL)
                                                    ? "https://raw.196104.xyz/adblock.json"
                                                    : "https://raw.githubusercontent.com/JiGuroLGC/CDN/main/adblock.json";

                                    URL url = new URL(rulesUrl);
                                    HttpURLConnection connection =
                                            (HttpURLConnection) url.openConnection();
                                    connection.setConnectTimeout(15000);
                                    connection.setReadTimeout(15000);
                                    connection.setRequestProperty(
                                            "User-Agent",
                                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"
                                                + " AppleWebKit/537.36");

                                    if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                                        InputStream inputStream = connection.getInputStream();
                                        BufferedReader reader =
                                                new BufferedReader(
                                                        new InputStreamReader(
                                                                inputStream, "UTF-8"));
                                        StringBuilder response = new StringBuilder();
                                        String line;
                                        while ((line = reader.readLine()) != null) {
                                            response.append(line);
                                        }
                                        reader.close();

                                        JSONObject json = new JSONObject(response.toString());
                                        JSONArray rulesArray = json.getJSONArray("rules");

                                        List<RuleInfo> rules = new ArrayList<>();
                                        for (int i = 0; i < rulesArray.length(); i++) {
                                            JSONObject ruleJson = rulesArray.getJSONObject(i);
                                            RuleInfo rule = RuleInfo.fromJSON(ruleJson);
                                            rules.add(rule);
                                        }

                                        callback.onRulesLoaded(rules);
                                    } else {
                                        callback.onLoadFailed(
                                                "HTTP " + connection.getResponseCode());
                                    }

                                    connection.disconnect();
                                } catch (Exception e) {
                                    callback.onLoadFailed(e.getMessage());
                                }
                            }
                        })
                .start();
    }

    private void refreshRulesList(
            final Activity act,
            final Context ctx,
            LinearLayout rulesContainer,
            LinearLayout emptyStateContainer,
            TextView emptyStateText,
            List<RuleInfo> rules) {
        rulesContainer.removeAllViews();

        if (rules == null || rules.isEmpty()) {
            showRulesErrorState(
                    act,
                    ctx,
                    rulesContainer,
                    emptyStateContainer,
                    emptyStateText,
                    "No rules available");
            return;
        }

        rulesContainer.setVisibility(View.VISIBLE);
        emptyStateContainer.setVisibility(View.GONE);
        Map<String, List<RuleInfo>> categorizedRules = new HashMap<>();
        for (RuleInfo rule : rules) {
            String category = rule.category;
            if (!categorizedRules.containsKey(category)) {
                categorizedRules.put(category, new ArrayList<RuleInfo>());
            }
            categorizedRules.get(category).add(rule);
        }
        for (Map.Entry<String, List<RuleInfo>> entry : categorizedRules.entrySet()) {
            String category = entry.getKey();
            List<RuleInfo> categoryRules = entry.getValue();
            TextView categoryTitle = new TextView(act);
            categoryTitle.setText(getCategoryDisplayName(ctx, category));
            categoryTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            categoryTitle.setTextColor(ColorUtils.getOkBtnBgColor(ctx));
            categoryTitle.setTypeface(null, Typeface.BOLD);
            categoryTitle.setPadding(0, DimenUtils.dp(act, 16), 0, DimenUtils.dp(act, 8));
            rulesContainer.addView(categoryTitle);
            for (final RuleInfo rule : categoryRules) {
                LinearLayout ruleCard = createRuleCard(act, ctx, rule);
                LinearLayout.LayoutParams cardLp =
                        new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT);
                cardLp.bottomMargin = DimenUtils.dp(ctx, 12);
                rulesContainer.addView(ruleCard, cardLp);
            }
        }
    }

    private void showRulesLoadingState(
            Activity act,
            Context ctx,
            LinearLayout rulesContainer,
            LinearLayout emptyStateContainer,
            TextView emptyStateText) {
        rulesContainer.removeAllViews();
        rulesContainer.setVisibility(View.GONE);

        emptyStateContainer.setVisibility(View.VISIBLE);
        emptyStateText.setText(LocalizedStringProvider.getInstance().get(ctx, "rules_loading"));
        for (int i = 0; i < emptyStateContainer.getChildCount(); i++) {
            View child = emptyStateContainer.getChildAt(i);
            if (child instanceof ImageView) {
                child.setVisibility(View.GONE);
            }
        }
        ProgressBar progressBar = new ProgressBar(act);
        progressBar.setIndeterminate(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            progressBar.setIndeterminateTintList(
                    ColorStateList.valueOf(ColorUtils.getOkBtnBgColor(ctx)));
        }
        LinearLayout.LayoutParams progressLp =
                new LinearLayout.LayoutParams(DimenUtils.dp(act, 48), DimenUtils.dp(act, 48));
        progressLp.gravity = Gravity.CENTER;
        progressLp.bottomMargin = DimenUtils.dp(act, 16);
        emptyStateContainer.addView(progressBar, 0, progressLp);
    }

    private void showRulesErrorState(
            Activity act,
            Context ctx,
            LinearLayout rulesContainer,
            LinearLayout emptyStateContainer,
            TextView emptyStateText,
            String error) {
        rulesContainer.removeAllViews();
        rulesContainer.setVisibility(View.GONE);

        emptyStateContainer.setVisibility(View.VISIBLE);
        emptyStateText.setText(
                LocalizedStringProvider.getInstance().get(ctx, "rules_load_failed")
                        + "\n"
                        + LocalizedStringProvider.getInstance().get(ctx, "check_network"));
        for (int i = 0; i < emptyStateContainer.getChildCount(); i++) {
            View child = emptyStateContainer.getChildAt(i);
            if (child instanceof ImageView) {
                child.setVisibility(View.VISIBLE);
            } else if (child instanceof ProgressBar) {
                emptyStateContainer.removeView(child);
            }
        }

        ToastUtils.showToast(
                ctx,
                LocalizedStringProvider.getInstance().get(ctx, "rules_load_failed") + ": " + error);
    }

    private LinearLayout createRuleCard(
            final Activity act, final Context ctx, final RuleInfo rule) {
        LinearLayout ruleCard = new LinearLayout(act);
        ruleCard.setOrientation(LinearLayout.VERTICAL);
        ruleCard.setPadding(
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16));

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(ColorUtils.getItemBgColor(ctx));
        cardBg.setStroke(DimenUtils.dp(act, 1), ColorUtils.getDividerColor(ctx));
        cardBg.setCornerRadius(DimenUtils.dp(act, 12));
        ruleCard.setBackground(cardBg);
        TextView ruleName = new TextView(act);
        ruleName.setText(rule.getName(ctx));
        ruleName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        ruleName.setTextColor(ColorUtils.getTextColor(ctx));
        ruleName.setTypeface(null, Typeface.BOLD);
        ruleCard.addView(ruleName);
        TextView ruleDescription = new TextView(act);
        ruleDescription.setText(rule.getDescription(ctx));
        ruleDescription.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        ruleDescription.setTextColor(ColorUtils.getHintColor(ctx));
        ruleDescription.setPadding(0, DimenUtils.dp(act, 8), 0, 0);
        ruleCard.addView(ruleDescription);
        ruleCard.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showRuleDetailDialog(ctx, rule);
                    }
                });

        return ruleCard;
    }

    private String getCategoryDisplayName(Context ctx, String category) {
        if ("small".equals(category)) {
            return LocalizedStringProvider.getInstance().get(ctx, "rules_category_small");
        } else if ("large".equals(category)) {
            return LocalizedStringProvider.getInstance().get(ctx, "rules_category_large");
        }
        return category;
    }

    private static class RuleInfo {

        String id;
        public Map<String, String> nameMap;
        Map<String, String> descriptionMap;
        Map<String, String> detailMap;
        Map<String, String> downloadUrls;
        String category;
        String author;
        String homepage;

        RuleInfo(
                String id,
                Map<String, String> nameMap,
                Map<String, String> descriptionMap,
                Map<String, String> detailMap,
                Map<String, String> downloadUrls,
                String category,
                String author,
                String homepage) {
            this.id = id;
            this.nameMap = nameMap;
            this.descriptionMap = descriptionMap;
            this.detailMap = detailMap;
            this.downloadUrls = downloadUrls;
            this.category = category;
            this.author = author;
            this.homepage = homepage;
        }

        public String getName(Context ctx) {
            String langCode = getLanguageCode(ctx);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                return nameMap.getOrDefault(langCode, nameMap.get("zh-CN"));
            }
            return langCode;
        }

        String getDescription(Context ctx) {
            String langCode = getLanguageCode(ctx);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                return descriptionMap.getOrDefault(langCode, descriptionMap.get("zh-CN"));
            }
            return langCode;
        }

        String getDetail(Context ctx) {
            String langCode = getLanguageCode(ctx);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                return detailMap.getOrDefault(langCode, detailMap.get("zh-CN"));
            }
            return langCode;
        }

        private String getLanguageCode(Context ctx) {
            String saved = PrefsUtils.getSavedLanguage(ctx);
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

        static RuleInfo fromJSON(JSONObject json) throws JSONException {
            String id = json.getString("id");
            Map<String, String> nameMap = new HashMap<>();
            JSONObject names = json.getJSONObject("names");
            Iterator<String> nameKeys = names.keys();
            while (nameKeys.hasNext()) {
                String lang = nameKeys.next();
                nameMap.put(lang, names.getString(lang));
            }
            Map<String, String> descriptionMap = new HashMap<>();
            JSONObject descriptions = json.getJSONObject("descriptions");
            Iterator<String> descKeys = descriptions.keys();
            while (descKeys.hasNext()) {
                String lang = descKeys.next();
                descriptionMap.put(lang, descriptions.getString(lang));
            }
            Map<String, String> detailMap = new HashMap<>();
            JSONObject details = json.getJSONObject("details");
            Iterator<String> detailKeys = details.keys();
            while (detailKeys.hasNext()) {
                String lang = detailKeys.next();
                detailMap.put(lang, details.getString(lang));
            }
            Map<String, String> downloadUrls = new HashMap<>();
            JSONObject downloads = json.getJSONObject("downloadUrls");
            Iterator<String> downloadKeys = downloads.keys();
            while (downloadKeys.hasNext()) {
                String channel = downloadKeys.next();
                downloadUrls.put(channel, downloads.getString(channel));
            }

            String category = json.getString("category");
            String author = json.optString("author", "");
            String homepage = json.optString("homepage", "");

            return new RuleInfo(
                    id,
                    nameMap,
                    descriptionMap,
                    detailMap,
                    downloadUrls,
                    category,
                    author,
                    homepage);
        }
    }

    private interface RulesLoadCallback {
        void onRulesLoaded(List<RuleInfo> rules);

        void onLoadFailed(String error);
    }
}
