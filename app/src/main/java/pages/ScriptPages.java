package pages;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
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

public final class ScriptPages {

    private final Hook host;

    public ScriptPages(Hook host) {
        this.host = host;
    }

    public void showScriptRepositoryDialog(final Context ctx) {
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
                        final int editBgColor = ColorUtils.getEditBgColor(ctx);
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
                                        .get(ctx, "script_repository_dialog_title"));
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
                                        .get(ctx, "script_repository_subtitle"));
                        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        subtitle.setTextColor(hintColor);
                        subtitle.setGravity(Gravity.CENTER);
                        subtitle.setPadding(0, 0, 0, DimenUtils.dp(act, 16));
                        root.addView(subtitle);
                        LinearLayout searchContainer = new LinearLayout(act);
                        searchContainer.setOrientation(LinearLayout.VERTICAL);
                        searchContainer.setPadding(0, 0, 0, DimenUtils.dp(act, 16));

                        LinearLayout searchRow = new LinearLayout(act);
                        searchRow.setOrientation(LinearLayout.HORIZONTAL);
                        searchRow.setGravity(Gravity.CENTER_VERTICAL);

                        final EditText searchEdit = new EditText(act);
                        searchEdit.setHint(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "script_search_hint"));
                        searchEdit.setTextColor(textColor);
                        searchEdit.setHintTextColor(hintColor);
                        searchEdit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        searchEdit.setBackground(ViewUtils.getRoundBg(act, editBgColor, 8));
                        searchEdit.setPadding(
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 8),
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 8));
                        LinearLayout.LayoutParams searchLp =
                                new LinearLayout.LayoutParams(
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                        searchLp.rightMargin = DimenUtils.dp(act, 8);
                        searchRow.addView(searchEdit, searchLp);

                        Button searchButton = new Button(act);
                        ViewUtils.applyClickAnim(searchButton);
                        searchButton.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "script_search_button"));
                        searchButton.setTextColor(okBtnTextColor);
                        searchButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        searchButton.setBackground(ViewUtils.getRoundBg(act, okBtnBgColor, 8));
                        searchButton.setPadding(
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 8),
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 8));
                        searchRow.addView(searchButton);

                        searchContainer.addView(searchRow);
                        final TextView scriptCountText = new TextView(act);
                        scriptCountText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        scriptCountText.setTextColor(hintColor);
                        scriptCountText.setPadding(
                                DimenUtils.dp(act, 4), DimenUtils.dp(act, 4), 0, 0);
                        searchContainer.addView(scriptCountText);

                        root.addView(searchContainer);
                        final LinearLayout scriptsContainer = new LinearLayout(act);
                        scriptsContainer.setOrientation(LinearLayout.VERTICAL);
                        scriptsContainer.setLayoutParams(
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
                        emptyStateText.setText(
                                LocalizedStringProvider.getInstance().get(ctx, "scripts_loading"));
                        emptyStateContainer.addView(emptyStateText);

                        root.addView(scriptsContainer);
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
                        final List<ScriptInfo>[] allScripts =
                                new List[] {new ArrayList<ScriptInfo>()};
                        final Runnable updateScriptCount =
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        if (allScripts[0] != null && !allScripts[0].isEmpty()) {
                                            String countText =
                                                    String.format(
                                                            LocalizedStringProvider.getInstance()
                                                                    .get(ctx, "script_total_count"),
                                                            allScripts[0].size());
                                            scriptCountText.setText(countText);
                                        } else {
                                            scriptCountText.setText(
                                                    LocalizedStringProvider.getInstance()
                                                            .get(ctx, "script_loading_count"));
                                        }
                                    }
                                };
                        searchButton.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        String query =
                                                searchEdit
                                                        .getText()
                                                        .toString()
                                                        .trim()
                                                        .toLowerCase();
                                        filterScripts(
                                                act,
                                                ctx,
                                                scriptsContainer,
                                                emptyStateContainer,
                                                emptyStateText,
                                                allScripts[0],
                                                query,
                                                true);
                                    }
                                });
                        searchEdit.addTextChangedListener(
                                new TextWatcher() {
                                    @Override
                                    public void beforeTextChanged(
                                            CharSequence s, int start, int count, int after) {}

                                    @Override
                                    public void onTextChanged(
                                            CharSequence s, int start, int before, int count) {
                                        String query = s.toString().trim().toLowerCase();
                                        filterScripts(
                                                act,
                                                ctx,
                                                scriptsContainer,
                                                emptyStateContainer,
                                                emptyStateText,
                                                allScripts[0],
                                                query,
                                                false);
                                        if (allScripts[0] != null && !allScripts[0].isEmpty()) {
                                            List<ScriptInfo> filteredScripts = new ArrayList<>();
                                            for (ScriptInfo script : allScripts[0]) {
                                                String name = script.getName(ctx).toLowerCase();
                                                String description =
                                                        script.getDescription(ctx).toLowerCase();
                                                String category = script.category.toLowerCase();

                                                if (name.contains(query)
                                                        || description.contains(query)
                                                        || category.contains(query)) {
                                                    filteredScripts.add(script);
                                                }
                                            }
                                            String countText;
                                            if (query.isEmpty()) {
                                                countText =
                                                        String.format(
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                "script_total_count"),
                                                                allScripts[0].size());
                                            } else {
                                                countText =
                                                        String.format(
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                "script_filtered_count"),
                                                                filteredScripts.size(),
                                                                allScripts[0].size());
                                            }
                                            scriptCountText.setText(countText);
                                        }
                                    }

                                    @Override
                                    public void afterTextChanged(Editable s) {}
                                });
                        showScriptsLoadingState(
                                act, ctx, scriptsContainer, emptyStateContainer, emptyStateText);
                        loadScriptsFromNetwork(
                                ctx,
                                new ScriptsLoadCallback() {
                                    @Override
                                    public void onScriptsLoaded(final List<ScriptInfo> scripts) {
                                        allScripts[0] = scripts;
                                        if (act != null && !act.isFinishing()) {
                                            act.runOnUiThread(
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            refreshScriptsList(
                                                                    act,
                                                                    ctx,
                                                                    scriptsContainer,
                                                                    emptyStateContainer,
                                                                    emptyStateText,
                                                                    scripts);
                                                            updateScriptCount.run();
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
                                                            showScriptsErrorState(
                                                                    act,
                                                                    ctx,
                                                                    scriptsContainer,
                                                                    emptyStateContainer,
                                                                    emptyStateText,
                                                                    error);
                                                            scriptCountText.setText(
                                                                    LocalizedStringProvider
                                                                            .getInstance()
                                                                            .get(
                                                                                    ctx,
                                                                                    "script_load_failed_count"));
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

    private void showScriptDetailDialog(final Context ctx, final ScriptInfo script) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;

        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        final AlertDialog[] detailDialogRef = new AlertDialog[1];
                        AlertDialog.Builder builder = new AlertDialog.Builder(act);
                        builder.setTitle(script.getName(ctx));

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
                        detailText.setText(script.getDetail(ctx));
                        detailText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        detailText.setTextColor(ColorUtils.getTextColor(ctx));
                        detailText.setLineSpacing(DimenUtils.dp(act, 4), 1.2f);
                        layout.addView(detailText);
                        LinearLayout buttonContainer = new LinearLayout(act);
                        buttonContainer.setOrientation(LinearLayout.VERTICAL);
                        buttonContainer.setPadding(0, DimenUtils.dp(act, 16), 0, 0);
                        for (final Map.Entry<String, String> entry :
                                script.downloadUrls.entrySet()) {
                            Button downloadBtn = new Button(act);
                            ViewUtils.applyClickAnim(downloadBtn);
                            downloadBtn.setText(entry.getKey());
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
                                            try {
                                                if (detailDialogRef[0] != null) {
                                                    detailDialogRef[0].dismiss();
                                                }
                                                new Handler(Looper.getMainLooper())
                                                        .postDelayed(
                                                                new Runnable() {
                                                                    @Override
                                                                    public void run() {
                                                                        try {
                                                                            ToastUtils.showToast(
                                                                                    act,
                                                                                    LocalizedStringProvider
                                                                                            .getInstance()
                                                                                            .get(
                                                                                                    ctx,
                                                                                                    "script_opened_in_via"));
                                                                            new Handler(
                                                                                            Looper
                                                                                                    .getMainLooper())
                                                                                    .postDelayed(
                                                                                            new Runnable() {
                                                                                                @Override
                                                                                                public
                                                                                                void
                                                                                                        run() {
                                                                                                    try {
                                                                                                        Intent
                                                                                                                intent =
                                                                                                                        new Intent(
                                                                                                                                Intent
                                                                                                                                        .ACTION_VIEW,
                                                                                                                                Uri
                                                                                                                                        .parse(
                                                                                                                                                entry
                                                                                                                                                        .getValue()));
                                                                                                        act
                                                                                                                .startActivity(
                                                                                                                        intent);
                                                                                                    } catch (
                                                                                                            Exception
                                                                                                                    e) {
                                                                                                        ToastUtils
                                                                                                                .showToast(
                                                                                                                        act,
                                                                                                                        LocalizedStringProvider
                                                                                                                                .getInstance()
                                                                                                                                .get(
                                                                                                                                        ctx,
                                                                                                                                        "cannot_open_download_link"));
                                                                                                    }
                                                                                                }
                                                                                            },
                                                                                            300);
                                                                        } catch (Exception e) {
                                                                            ToastUtils.showToast(
                                                                                    act,
                                                                                    LocalizedStringProvider
                                                                                            .getInstance()
                                                                                            .get(
                                                                                                    ctx,
                                                                                                    "cannot_open_download_link"));
                                                                        }
                                                                    }
                                                                },
                                                                100);
                                            } catch (Exception e) {
                                                ToastUtils.showToast(
                                                        act,
                                                        LocalizedStringProvider.getInstance()
                                                                .get(
                                                                        ctx,
                                                                        "cannot_open_download_link"));
                                            }
                                        }
                                    });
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

    private void loadScriptsFromNetwork(final Context ctx, final ScriptsLoadCallback callback) {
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
                                    String scriptsUrl;

                                    if (networkSource.equals(PrefsUtils.NETWORK_SOURCE_VERCEL)) {
                                        String configUrl =
                                                "https://raw.196104.xyz/scripts_config.json";
                                        URL configUrlObj = new URL(configUrl);
                                        HttpURLConnection configConn =
                                                (HttpURLConnection) configUrlObj.openConnection();
                                        configConn.setConnectTimeout(15000);
                                        configConn.setReadTimeout(15000);
                                        configConn.setRequestProperty(
                                                "User-Agent",
                                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"
                                                    + " AppleWebKit/537.36");

                                        if (configConn.getResponseCode()
                                                == HttpURLConnection.HTTP_OK) {
                                            InputStream configIs = configConn.getInputStream();
                                            BufferedReader configReader =
                                                    new BufferedReader(
                                                            new InputStreamReader(
                                                                    configIs, "UTF-8"));
                                            StringBuilder configResponse = new StringBuilder();
                                            String configLine;
                                            while ((configLine = configReader.readLine()) != null) {
                                                configResponse.append(configLine);
                                            }
                                            configReader.close();

                                            JSONObject configJson =
                                                    new JSONObject(configResponse.toString());
                                            scriptsUrl =
                                                    configJson.optString(
                                                            "vercel_scripts_url",
                                                            "https://cdn.jsdelivr.net/gh/JiGuroLGC/CDN/scripts.json");
                                        } else {
                                            callback.onLoadFailed(
                                                    "Config HTTP " + configConn.getResponseCode());
                                            configConn.disconnect();
                                            return;
                                        }
                                        configConn.disconnect();
                                    } else {
                                        scriptsUrl =
                                                "https://raw.githubusercontent.com/JiGuroLGC/CDN/main/scripts.json";
                                    }

                                    URL url = new URL(scriptsUrl);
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
                                        JSONArray scriptsArray = json.getJSONArray("scripts");

                                        List<ScriptInfo> scripts = new ArrayList<>();
                                        for (int i = 0; i < scriptsArray.length(); i++) {
                                            JSONObject scriptJson = scriptsArray.getJSONObject(i);
                                            ScriptInfo script = ScriptInfo.fromJSON(scriptJson);
                                            scripts.add(script);
                                        }

                                        callback.onScriptsLoaded(scripts);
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

    private void refreshScriptsList(
            final Activity act,
            final Context ctx,
            LinearLayout scriptsContainer,
            LinearLayout emptyStateContainer,
            TextView emptyStateText,
            List<ScriptInfo> scripts) {
        scriptsContainer.removeAllViews();

        if (scripts == null || scripts.isEmpty()) {
            showScriptsErrorState(
                    act,
                    ctx,
                    scriptsContainer,
                    emptyStateContainer,
                    emptyStateText,
                    "No scripts available");
            return;
        }

        scriptsContainer.setVisibility(View.VISIBLE);
        emptyStateContainer.setVisibility(View.GONE);
        Map<String, List<ScriptInfo>> categorizedScripts = new HashMap<>();
        for (ScriptInfo script : scripts) {
            String category = script.category;
            if (!categorizedScripts.containsKey(category)) {
                categorizedScripts.put(category, new ArrayList<ScriptInfo>());
            }
            categorizedScripts.get(category).add(script);
        }
        for (Map.Entry<String, List<ScriptInfo>> entry : categorizedScripts.entrySet()) {
            String category = entry.getKey();
            List<ScriptInfo> categoryScripts = entry.getValue();
            TextView categoryTitle = new TextView(act);
            categoryTitle.setText(category);
            categoryTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            categoryTitle.setTextColor(ColorUtils.getOkBtnBgColor(ctx));
            categoryTitle.setTypeface(null, Typeface.BOLD);
            categoryTitle.setPadding(0, DimenUtils.dp(act, 16), 0, DimenUtils.dp(act, 8));
            scriptsContainer.addView(categoryTitle);
            for (final ScriptInfo script : categoryScripts) {
                LinearLayout scriptCard = createScriptCard(act, ctx, script);
                LinearLayout.LayoutParams cardLp =
                        new LinearLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT);
                cardLp.bottomMargin = DimenUtils.dp(ctx, 12);
                scriptsContainer.addView(scriptCard, cardLp);
            }
        }
    }

    private void showScriptsLoadingState(
            Activity act,
            Context ctx,
            LinearLayout scriptsContainer,
            LinearLayout emptyStateContainer,
            TextView emptyStateText) {
        scriptsContainer.removeAllViews();
        scriptsContainer.setVisibility(View.GONE);

        emptyStateContainer.setVisibility(View.VISIBLE);
        emptyStateText.setText(LocalizedStringProvider.getInstance().get(ctx, "scripts_loading"));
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

    private void showScriptsErrorState(
            Activity act,
            Context ctx,
            LinearLayout scriptsContainer,
            LinearLayout emptyStateContainer,
            TextView emptyStateText,
            String error) {
        scriptsContainer.removeAllViews();
        scriptsContainer.setVisibility(View.GONE);

        emptyStateContainer.setVisibility(View.VISIBLE);
        emptyStateText.setText(
                LocalizedStringProvider.getInstance().get(ctx, "scripts_load_failed")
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
                LocalizedStringProvider.getInstance().get(ctx, "scripts_load_failed")
                        + ": "
                        + error);
    }

    private void filterScripts(
            Activity act,
            Context ctx,
            LinearLayout scriptsContainer,
            LinearLayout emptyStateContainer,
            TextView emptyStateText,
            List<ScriptInfo> allScripts,
            String query,
            boolean showToast) {
        if (allScripts == null || allScripts.isEmpty()) {
            showScriptsErrorState(
                    act,
                    ctx,
                    scriptsContainer,
                    emptyStateContainer,
                    emptyStateText,
                    LocalizedStringProvider.getInstance().get(ctx, "no_scripts_available"));
            return;
        }

        if (query.isEmpty()) {
            refreshScriptsList(
                    act, ctx, scriptsContainer, emptyStateContainer, emptyStateText, allScripts);
            if (showToast) {
                ToastUtils.showToast(
                        act,
                        String.format(
                                LocalizedStringProvider.getInstance().get(ctx, "script_show_all"),
                                allScripts.size()));
            }
            return;
        }
        List<ScriptInfo> filteredScripts = new ArrayList<>();
        for (ScriptInfo script : allScripts) {
            String name = script.getName(ctx).toLowerCase();
            String description = script.getDescription(ctx).toLowerCase();
            String category = script.category.toLowerCase();

            if (name.contains(query) || description.contains(query) || category.contains(query)) {
                filteredScripts.add(script);
            }
        }

        if (filteredScripts.isEmpty()) {
            scriptsContainer.removeAllViews();
            scriptsContainer.setVisibility(View.GONE);

            emptyStateContainer.setVisibility(View.VISIBLE);
            emptyStateText.setText(
                    String.format(
                            LocalizedStringProvider.getInstance()
                                    .get(ctx, "script_search_no_results"),
                            query));
            for (int i = 0; i < emptyStateContainer.getChildCount(); i++) {
                View child = emptyStateContainer.getChildAt(i);
                if (child instanceof ImageView) {
                    child.setVisibility(View.VISIBLE);
                    ((ImageView) child)
                            .setImageResource(android.R.drawable.ic_search_category_default);
                } else if (child instanceof ProgressBar) {
                    emptyStateContainer.removeView(child);
                }
            }

            if (showToast) {
                ToastUtils.showToast(
                        act,
                        LocalizedStringProvider.getInstance()
                                .get(ctx, "script_search_no_results_toast"));
            }
        } else {
            refreshScriptsList(
                    act,
                    ctx,
                    scriptsContainer,
                    emptyStateContainer,
                    emptyStateText,
                    filteredScripts);
            if (showToast) {
                ToastUtils.showToast(
                        act,
                        String.format(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "script_search_results"),
                                filteredScripts.size()));
            }
        }
    }

    private LinearLayout createScriptCard(
            final Activity act, final Context ctx, final ScriptInfo script) {
        LinearLayout scriptCard = new LinearLayout(act);
        scriptCard.setOrientation(LinearLayout.VERTICAL);
        scriptCard.setPadding(
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16));

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(ColorUtils.getItemBgColor(ctx));
        cardBg.setStroke(DimenUtils.dp(act, 1), ColorUtils.getDividerColor(ctx));
        cardBg.setCornerRadius(DimenUtils.dp(act, 12));
        scriptCard.setBackground(cardBg);
        TextView scriptName = new TextView(act);
        scriptName.setText(script.getName(ctx));
        scriptName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        scriptName.setTextColor(ColorUtils.getTextColor(ctx));
        scriptName.setTypeface(null, Typeface.BOLD);
        scriptCard.addView(scriptName);
        TextView scriptDescription = new TextView(act);
        scriptDescription.setText(script.getDescription(ctx));
        scriptDescription.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        scriptDescription.setTextColor(ColorUtils.getHintColor(ctx));
        scriptDescription.setPadding(0, DimenUtils.dp(act, 8), 0, 0);
        scriptCard.addView(scriptDescription);
        scriptCard.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showScriptDetailDialog(ctx, script);
                    }
                });

        return scriptCard;
    }

    private static class ScriptInfo {

        String id;
        public Map<String, String> nameMap;
        Map<String, String> descriptionMap;
        Map<String, String> detailMap;
        Map<String, String> downloadUrls;
        String category;

        ScriptInfo(
                String id,
                Map<String, String> nameMap,
                Map<String, String> descriptionMap,
                Map<String, String> detailMap,
                Map<String, String> downloadUrls,
                String category) {
            this.id = id;
            this.nameMap = nameMap;
            this.descriptionMap = descriptionMap;
            this.detailMap = detailMap;
            this.downloadUrls = downloadUrls;
            this.category = category;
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

        static ScriptInfo fromJSON(JSONObject json) throws JSONException {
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

            return new ScriptInfo(id, nameMap, descriptionMap, detailMap, downloadUrls, category);
        }
    }

    private interface ScriptsLoadCallback {
        void onScriptsLoaded(List<ScriptInfo> scripts);

        void onLoadFailed(String error);
    }
}
