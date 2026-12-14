package pages;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

import features.theme.ThemeApplier;

import i18n.LocalizedStringProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import ui.SettingsUI;

import utils.*;

import xposed.Hook;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;

public final class ThemePages {

    private final Hook host;

    public ThemePages(Hook host) {
        this.host = host;
    }

    private static final String VERCEL_THEMES_JSON_URL = "https://raw.196104.xyz/themes_new.json";
    private static final String GITHUB_THEMES_JSON_URL =
            "https://raw.githubusercontent.com/JiGuroLGC/CDN/main/themes_new.json";

    private static final Map<String, EditorState> editorStateCache = new HashMap<>();

    private static class EditorState {

        String content;
        int scrollY;
        long timestamp;

        EditorState(String content, int scrollY) {
            this.content = content;
            this.scrollY = scrollY;
            this.timestamp = System.currentTimeMillis();
        }
    }

    public void showHomepageThemeDialog(final Context ctx) {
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
                                        .get(ctx, "homepage_theme_dialog_title"));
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
                                        .get(ctx, "homepage_theme_subtitle"));
                        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        subtitle.setTextColor(hintColor);
                        subtitle.setGravity(Gravity.CENTER);
                        subtitle.setPadding(0, 0, 0, DimenUtils.dp(act, 24));
                        root.addView(subtitle);
                        final LinearLayout themesContainer = new LinearLayout(act);
                        themesContainer.setOrientation(LinearLayout.VERTICAL);
                        themesContainer.setLayoutParams(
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

                        root.addView(themesContainer);
                        root.addView(emptyStateContainer);
                        LinearLayout buttonContainer = new LinearLayout(act);
                        buttonContainer.setOrientation(LinearLayout.HORIZONTAL);
                        buttonContainer.setGravity(Gravity.CENTER);
                        buttonContainer.setPadding(
                                0, DimenUtils.dp(act, 16), 0, DimenUtils.dp(act, 8));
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
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                        okLp.rightMargin = DimenUtils.dp(act, 8);
                        buttonContainer.addView(ok, okLp);
                        Button edit = new Button(act);
                        ViewUtils.applyClickAnim(edit);
                        edit.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "homepage_theme_edit"));
                        edit.setTextColor(okBtnTextColor);
                        edit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        edit.setTypeface(null, Typeface.BOLD);
                        edit.setPadding(0, DimenUtils.dp(act, 14), 0, DimenUtils.dp(act, 14));
                        edit.setBackground(ViewUtils.getRoundBg(act, okBtnBgColor, 12));

                        LinearLayout.LayoutParams editLp =
                                new LinearLayout.LayoutParams(
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                        editLp.leftMargin = DimenUtils.dp(act, 8);
                        buttonContainer.addView(edit, editLp);

                        root.addView(
                                buttonContainer,
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT));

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
                        edit.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        dialog.dismiss();
                                        showThemeEditorDialog(ctx);
                                    }
                                });
                        showLoadingState(
                                act, ctx, themesContainer, emptyStateContainer, emptyStateText);
                        if (!Hook.isThemesLoaded() && !Hook.isThemesLoading()) {
                            loadThemesFromNetwork(
                                    ctx,
                                    new ThemesLoadCallback() {
                                        @Override
                                        public void onThemesLoaded(List<Hook.ThemeInfo> themes) {
                                            Hook.setLoadedThemes(themes);
                                            Hook.setThemesLoaded(true);
                                            Hook.setThemesLoading(false);
                                            if (act != null && !act.isFinishing()) {
                                                act.runOnUiThread(
                                                        new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                refreshThemesList(
                                                                        act,
                                                                        ctx,
                                                                        themesContainer,
                                                                        emptyStateContainer,
                                                                        emptyStateText);
                                                            }
                                                        });
                                            }
                                        }

                                        @Override
                                        public void onLoadFailed(final String error) {
                                            Hook.setThemesLoading(false);
                                            Hook.setThemesLoaded(true);
                                            Hook.setLoadedThemes(new ArrayList<Hook.ThemeInfo>());

                                            if (act != null && !act.isFinishing()) {
                                                act.runOnUiThread(
                                                        new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                showErrorState(
                                                                        act,
                                                                        ctx,
                                                                        themesContainer,
                                                                        emptyStateContainer,
                                                                        emptyStateText,
                                                                        error);
                                                            }
                                                        });
                                            }
                                        }
                                    });
                        } else {
                            refreshThemesList(
                                    act, ctx, themesContainer, emptyStateContainer, emptyStateText);
                        }

                        dialog.show();
                        ViewUtils.animateDialogEntrance(root, act);
                    }
                });
    }

    private void loadThemesFromNetwork(final Context ctx, final ThemesLoadCallback callback) {
        Hook.setThemesLoading(true);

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
                                    String jsonUrl =
                                            networkSource.equals(PrefsUtils.NETWORK_SOURCE_VERCEL)
                                                    ? VERCEL_THEMES_JSON_URL
                                                    : GITHUB_THEMES_JSON_URL;

                                    URL url = new URL(jsonUrl);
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
                                        JSONArray themesArray = json.getJSONArray("themes");

                                        List<Hook.ThemeInfo> themes = new ArrayList<>();
                                        for (int i = 0; i < themesArray.length(); i++) {
                                            JSONObject themeJson = themesArray.getJSONObject(i);
                                            Hook.ThemeInfo theme =
                                                    Hook.ThemeInfo.fromJSON(themeJson);
                                            themes.add(theme);
                                        }

                                        callback.onThemesLoaded(themes);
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

    private void refreshThemesList(
            final Activity act,
            final Context ctx,
            LinearLayout themesContainer,
            LinearLayout emptyStateContainer,
            TextView emptyStateText) {
        themesContainer.removeAllViews();

        if (Hook.isThemesLoading()) {
            showLoadingState(act, ctx, themesContainer, emptyStateContainer, emptyStateText);
            return;
        }

        if (Hook.getLoadedThemes() == null || Hook.getLoadedThemes().isEmpty()) {
            showErrorState(
                    act,
                    ctx,
                    themesContainer,
                    emptyStateContainer,
                    emptyStateText,
                    "No themes available");
            return;
        }

        themesContainer.setVisibility(View.VISIBLE);
        emptyStateContainer.setVisibility(View.GONE);

        for (final Hook.ThemeInfo theme : Hook.getLoadedThemes()) {
            LinearLayout themeCard = createThemeCard(act, ctx, theme);
            LinearLayout.LayoutParams cardLp =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
            cardLp.bottomMargin = DimenUtils.dp(ctx, 12);
            themesContainer.addView(themeCard, cardLp);
        }
    }

    private void showLoadingState(
            Activity act,
            Context ctx,
            LinearLayout themesContainer,
            LinearLayout emptyStateContainer,
            TextView emptyStateText) {
        themesContainer.removeAllViews();
        themesContainer.setVisibility(View.GONE);

        emptyStateContainer.setVisibility(View.VISIBLE);
        emptyStateText.setText(LocalizedStringProvider.getInstance().get(ctx, "themes_loading"));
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

    private void showErrorState(
            Activity act,
            Context ctx,
            LinearLayout themesContainer,
            LinearLayout emptyStateContainer,
            TextView emptyStateText,
            String error) {
        themesContainer.removeAllViews();
        themesContainer.setVisibility(View.GONE);

        emptyStateContainer.setVisibility(View.VISIBLE);
        emptyStateText.setText(
                LocalizedStringProvider.getInstance().get(ctx, "themes_load_failed")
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
                LocalizedStringProvider.getInstance().get(ctx, "themes_load_failed")
                        + ": "
                        + error);
    }

    private LinearLayout createThemeCard(
            final Activity act, final Context ctx, final Hook.ThemeInfo theme) {
        LinearLayout themeCard = new LinearLayout(act);
        themeCard.setOrientation(LinearLayout.VERTICAL);
        themeCard.setPadding(
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16));

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(ColorUtils.getItemBgColor(ctx));
        cardBg.setStroke(DimenUtils.dp(act, 1), ColorUtils.getDividerColor(ctx));
        cardBg.setCornerRadius(DimenUtils.dp(act, 12));
        themeCard.setBackground(cardBg);
        FrameLayout imageContainer = new FrameLayout(act);
        imageContainer.setLayoutParams(
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, DimenUtils.dp(act, 150)));
        imageContainer.setBackground(ViewUtils.getRoundBg(act, ColorUtils.getEditBgColor(ctx), 8));
        final ProgressBar loadingSpinner = new ProgressBar(act);
        loadingSpinner.setIndeterminate(true);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            loadingSpinner.setIndeterminateTintList(
                    ColorStateList.valueOf(ColorUtils.getOkBtnBgColor(ctx)));
        }
        FrameLayout.LayoutParams spinnerParams =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spinnerParams.gravity = Gravity.CENTER;
        imageContainer.addView(loadingSpinner, spinnerParams);
        final ImageView previewImage = new ImageView(act);
        previewImage.setLayoutParams(
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        previewImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
        previewImage.setVisibility(View.GONE);
        imageContainer.addView(previewImage);

        themeCard.addView(imageContainer);
        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    URL url = new URL(theme.previewUrl);
                                    HttpURLConnection connection =
                                            (HttpURLConnection) url.openConnection();
                                    connection.setDoInput(true);
                                    connection.setConnectTimeout(10000);
                                    connection.setReadTimeout(10000);
                                    connection.setRequestProperty(
                                            "User-Agent",
                                            "Mozilla/5.0 (Windows NT 10.0; Win64; x64)"
                                                + " AppleWebKit/537.36");

                                    if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                                        InputStream input = connection.getInputStream();
                                        final Bitmap bitmap = BitmapFactory.decodeStream(input);
                                        input.close();

                                        if (bitmap != null) {
                                            act.runOnUiThread(
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            previewImage.setImageBitmap(bitmap);
                                                            previewImage.setVisibility(
                                                                    View.VISIBLE);
                                                            loadingSpinner.setVisibility(View.GONE);
                                                        }
                                                    });
                                        }
                                    }
                                    connection.disconnect();
                                } catch (Exception e) {
                                    act.runOnUiThread(
                                            new Runnable() {
                                                @Override
                                                public void run() {
                                                    int iconSize = DimenUtils.dp(act, 48);
                                                    Bitmap errorBitmap =
                                                            Bitmap.createBitmap(
                                                                    iconSize,
                                                                    iconSize,
                                                                    Bitmap.Config.ARGB_8888);
                                                    Canvas canvas = new Canvas(errorBitmap);
                                                    Paint backgroundPaint = new Paint();
                                                    backgroundPaint.setColor(
                                                            ColorUtils.getEditBgColor(ctx));
                                                    canvas.drawCircle(
                                                            iconSize / 2,
                                                            iconSize / 2,
                                                            iconSize / 2,
                                                            backgroundPaint);
                                                    Drawable errorIcon =
                                                            act.getResources()
                                                                    .getDrawable(
                                                                            android.R.drawable
                                                                                    .ic_menu_gallery);
                                                    errorIcon.setBounds(
                                                            iconSize / 4,
                                                            iconSize / 4,
                                                            (iconSize * 3) / 4,
                                                            (iconSize * 3) / 4);
                                                    errorIcon.draw(canvas);

                                                    previewImage.setImageBitmap(errorBitmap);
                                                    previewImage.setScaleType(
                                                            ImageView.ScaleType.CENTER);
                                                    previewImage.setColorFilter(
                                                            ColorUtils.getHintColor(ctx));
                                                    previewImage.setVisibility(View.VISIBLE);
                                                    loadingSpinner.setVisibility(View.GONE);
                                                }
                                            });
                                }
                            }
                        })
                .start();
        LinearLayout infoLayout = new LinearLayout(act);
        infoLayout.setOrientation(LinearLayout.VERTICAL);
        infoLayout.setPadding(0, DimenUtils.dp(act, 8), 0, 0);
        TextView themeName = new TextView(act);
        themeName.setText(theme.getName(ctx));
        themeName.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        themeName.setTextColor(ColorUtils.getTextColor(ctx));
        themeName.setTypeface(null, Typeface.BOLD);
        infoLayout.addView(themeName);
        TextView themeAuthor = new TextView(act);
        themeAuthor.setText(
                LocalizedStringProvider.getInstance().get(ctx, "homepage_theme_by")
                        + " "
                        + theme.getAuthor(ctx));
        themeAuthor.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        themeAuthor.setTextColor(ColorUtils.getHintColor(ctx));
        infoLayout.addView(themeAuthor);

        themeCard.addView(infoLayout);
        themeCard.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        showThemeApplyDialog(ctx, theme);
                    }
                });

        return themeCard;
    }

    private void showThemeApplyDialog(final Context ctx, final Hook.ThemeInfo theme) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;

        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        AlertDialog.Builder builder = new AlertDialog.Builder(act);
                        builder.setTitle(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "homepage_theme_apply_title"));
                        builder.setMessage(
                                LocalizedStringProvider.getInstance()
                                                .get(ctx, "homepage_theme_apply_message")
                                        + " \""
                                        + theme.getName(ctx)
                                        + "\"?");

                        builder.setPositiveButton(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "homepage_theme_apply"),
                                new DialogInterface.OnClickListener() {
                                    @Override
                                    public void onClick(DialogInterface dialog, int which) {
                                        applyHomepageTheme(ctx, theme);
                                    }
                                });

                        builder.setNegativeButton(
                                LocalizedStringProvider.getInstance().get(ctx, "dialog_cancel"),
                                null);

                        AlertDialog dialog = builder.create();
                        SettingsUI.applyAlertDialogTheme(act, ctx, dialog);
                        dialog.show();
                    }
                });
    }

    private void applyHomepageTheme(final Context ctx, final Hook.ThemeInfo theme) {
        ThemeApplier applier = new ThemeApplier(ctx, theme);
        applier.applyTheme(
                new ThemeApplier.ThemeApplyCallback() {
                    @Override
                    public void onSuccess() {
                        ToastUtils.showToast(
                                ctx,
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "homepage_theme_apply_success"));
                        new Handler(Looper.getMainLooper())
                                .postDelayed(
                                        new Runnable() {
                                            @Override
                                            public void run() {
                                                host.restartVia(ctx);
                                            }
                                        },
                                        Hook.RESTART_VIA_DELAY_MS);
                    }

                    @Override
                    public void onError(String message) {
                        ToastUtils.showToast(ctx, message);
                    }
                });
    }

    private interface ThemesLoadCallback {
        void onThemesLoaded(List<Hook.ThemeInfo> themes);

        void onLoadFailed(String error);
    }

    public void showThemeEditorDialog(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;
        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        if (act.isFinishing() || act.isDestroyed()) return;
                        final Dialog dialog =
                                new Dialog(act, android.R.style.Theme_NoTitleBar_Fullscreen);
                        dialog.setCancelable(true);
                        LinearLayout rootLayout = new LinearLayout(act);
                        rootLayout.setOrientation(LinearLayout.VERTICAL);
                        rootLayout.setBackgroundColor(ColorUtils.getBgColor(ctx));
                        RelativeLayout titleBar = new RelativeLayout(act);
                        titleBar.setBackgroundColor(ColorUtils.getItemBgColor(ctx));
                        titleBar.setPadding(
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 12));
                        titleBar.setLayoutParams(
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT));
                        ImageButton backButton = new ImageButton(act);
                        backButton.setImageResource(android.R.drawable.ic_menu_revert);
                        backButton.setBackgroundResource(android.R.color.transparent);
                        backButton.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
                        backButton.setPadding(
                                DimenUtils.dp(act, 8),
                                DimenUtils.dp(act, 8),
                                DimenUtils.dp(act, 8),
                                DimenUtils.dp(act, 8));
                        backButton.setColorFilter(ColorUtils.getTextColor(ctx));
                        RelativeLayout.LayoutParams backButtonLp =
                                new RelativeLayout.LayoutParams(
                                        DimenUtils.dp(act, 48), DimenUtils.dp(act, 48));
                        backButtonLp.addRule(RelativeLayout.ALIGN_PARENT_LEFT);
                        backButtonLp.addRule(RelativeLayout.CENTER_VERTICAL);
                        titleBar.addView(backButton, backButtonLp);
                        TextView title = new TextView(act);
                        title.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "homepage_theme_editor_title"));
                        title.setTextColor(ColorUtils.getTextColor(ctx));
                        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                        title.setTypeface(null, Typeface.BOLD);
                        RelativeLayout.LayoutParams titleLp =
                                new RelativeLayout.LayoutParams(
                                        ViewGroup.LayoutParams.WRAP_CONTENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        titleLp.addRule(RelativeLayout.CENTER_IN_PARENT);
                        titleBar.addView(title, titleLp);
                        rootLayout.addView(titleBar);
                        LinearLayout contentLayout = new LinearLayout(act);
                        contentLayout.setOrientation(LinearLayout.VERTICAL);
                        contentLayout.setLayoutParams(
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT));
                        contentLayout.setPadding(
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16));
                        TextView fileLabel = new TextView(act);
                        fileLabel.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "theme_editor_select_file"));
                        fileLabel.setTextColor(ColorUtils.getTextColor(ctx));
                        fileLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        fileLabel.setPadding(0, 0, 0, DimenUtils.dp(act, 8));
                        contentLayout.addView(fileLabel);
                        LinearLayout fileButtonGroup = new LinearLayout(act);
                        fileButtonGroup.setOrientation(LinearLayout.HORIZONTAL);
                        fileButtonGroup.setLayoutParams(
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT));
                        final Button htmlButton = new Button(act);
                        ViewUtils.applyClickAnim(htmlButton);
                        htmlButton.setText("homepage2.html");
                        htmlButton.setTextColor(ColorUtils.getOkBtnTextColor(ctx));
                        htmlButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        htmlButton.setBackground(
                                ViewUtils.getRoundBg(act, ColorUtils.getOkBtnBgColor(ctx), 6));
                        htmlButton.setPadding(
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 6),
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 6));
                        LinearLayout.LayoutParams htmlLp =
                                new LinearLayout.LayoutParams(
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                        htmlLp.rightMargin = DimenUtils.dp(act, 8);
                        fileButtonGroup.addView(htmlButton, htmlLp);
                        final Button cssButton = new Button(act);
                        ViewUtils.applyClickAnim(cssButton);
                        cssButton.setText("homepage.css");
                        cssButton.setTextColor(ColorUtils.getHintColor(ctx));
                        cssButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        cssButton.setBackground(
                                ViewUtils.getRoundBg(act, ColorUtils.getBtnBgColor(ctx), 6));
                        cssButton.setPadding(
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 6),
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 6));
                        LinearLayout.LayoutParams cssLp =
                                new LinearLayout.LayoutParams(
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                        fileButtonGroup.addView(cssButton, cssLp);
                        contentLayout.addView(fileButtonGroup);
                        TextView editorLabel = new TextView(act);
                        editorLabel.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "theme_editor_edit_content"));
                        editorLabel.setTextColor(ColorUtils.getTextColor(ctx));
                        editorLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        editorLabel.setPadding(0, DimenUtils.dp(act, 16), 0, DimenUtils.dp(act, 8));
                        contentLayout.addView(editorLabel);
                        final ScrollView editorScroll = new ScrollView(act);
                        editorScroll.setLayoutParams(
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));
                        final EditText codeEditor = new EditText(act);
                        codeEditor.setLayoutParams(
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT));
                        codeEditor.setTypeface(Typeface.MONOSPACE);
                        codeEditor.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        codeEditor.setTextColor(ColorUtils.getTextColor(ctx));
                        codeEditor.setBackground(
                                ViewUtils.getRoundBg(act, ColorUtils.getEditBgColor(ctx), 8));
                        codeEditor.setPadding(
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 12));
                        codeEditor.setSingleLine(false);
                        codeEditor.setGravity(Gravity.TOP);
                        codeEditor.setMinLines(20);
                        editorScroll.addView(codeEditor);
                        contentLayout.addView(editorScroll);
                        LinearLayout buttonBar = new LinearLayout(act);
                        buttonBar.setOrientation(LinearLayout.HORIZONTAL);
                        buttonBar.setLayoutParams(
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT));
                        buttonBar.setPadding(0, DimenUtils.dp(act, 16), 0, 0);
                        Button cancelButton = new Button(act);
                        ViewUtils.applyClickAnim(cancelButton);
                        cancelButton.setText(
                                LocalizedStringProvider.getInstance().get(ctx, "dialog_cancel"));
                        cancelButton.setTextColor(ColorUtils.getBtnTextColor(ctx));
                        cancelButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        cancelButton.setBackground(
                                ViewUtils.getRoundBg(act, ColorUtils.getBtnBgColor(ctx), 8));
                        cancelButton.setPadding(
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 12));
                        LinearLayout.LayoutParams cancelLp =
                                new LinearLayout.LayoutParams(
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                        cancelLp.rightMargin = DimenUtils.dp(act, 8);
                        buttonBar.addView(cancelButton, cancelLp);
                        Button saveButton = new Button(act);
                        ViewUtils.applyClickAnim(saveButton);
                        saveButton.setText(
                                LocalizedStringProvider.getInstance().get(ctx, "dialog_ok"));
                        saveButton.setTextColor(ColorUtils.getOkBtnTextColor(ctx));
                        saveButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        saveButton.setBackground(
                                ViewUtils.getRoundBg(act, ColorUtils.getOkBtnBgColor(ctx), 8));
                        saveButton.setPadding(
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 12));
                        LinearLayout.LayoutParams saveLp =
                                new LinearLayout.LayoutParams(
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
                        buttonBar.addView(saveButton, saveLp);
                        contentLayout.addView(buttonBar);
                        rootLayout.addView(contentLayout);
                        dialog.setContentView(rootLayout);
                        final String[] currentFile = {"homepage2.html"};
                        loadFileContent(act, "homepage2.html", codeEditor, editorScroll, true);
                        htmlButton.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        saveCurrentEditorState(
                                                currentFile[0], codeEditor, editorScroll);

                                        currentFile[0] = "homepage2.html";
                                        htmlButton.setTextColor(ColorUtils.getOkBtnTextColor(ctx));
                                        htmlButton.setBackground(
                                                ViewUtils.getRoundBg(
                                                        act, ColorUtils.getOkBtnBgColor(ctx), 6));
                                        cssButton.setTextColor(ColorUtils.getHintColor(ctx));
                                        cssButton.setBackground(
                                                ViewUtils.getRoundBg(
                                                        act, ColorUtils.getBtnBgColor(ctx), 6));
                                        loadFileContent(
                                                act,
                                                "homepage2.html",
                                                codeEditor,
                                                editorScroll,
                                                true);
                                    }
                                });
                        cssButton.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        saveCurrentEditorState(
                                                currentFile[0], codeEditor, editorScroll);

                                        currentFile[0] = "homepage.css";
                                        cssButton.setTextColor(ColorUtils.getOkBtnTextColor(ctx));
                                        cssButton.setBackground(
                                                ViewUtils.getRoundBg(
                                                        act, ColorUtils.getOkBtnBgColor(ctx), 6));
                                        htmlButton.setTextColor(ColorUtils.getHintColor(ctx));
                                        htmlButton.setBackground(
                                                ViewUtils.getRoundBg(
                                                        act, ColorUtils.getBtnBgColor(ctx), 6));
                                        loadFileContent(
                                                act,
                                                "homepage.css",
                                                codeEditor,
                                                editorScroll,
                                                true);
                                    }
                                });

                        editorScroll
                                .getViewTreeObserver()
                                .addOnScrollChangedListener(
                                        new ViewTreeObserver.OnScrollChangedListener() {
                                            @Override
                                            public void onScrollChanged() {
                                                if (currentFile[0] != null
                                                        && editorStateCache.containsKey(
                                                                currentFile[0])) {
                                                    EditorState oldState =
                                                            editorStateCache.get(currentFile[0]);
                                                    editorStateCache.put(
                                                            currentFile[0],
                                                            new EditorState(
                                                                    oldState.content,
                                                                    editorScroll.getScrollY()));
                                                }
                                            }
                                        });

                        dialog.setOnDismissListener(
                                new DialogInterface.OnDismissListener() {
                                    @Override
                                    public void onDismiss(DialogInterface dialog) {
                                        long currentTime = System.currentTimeMillis();
                                        Iterator<Map.Entry<String, EditorState>> it =
                                                editorStateCache.entrySet().iterator();
                                        while (it.hasNext()) {
                                            Map.Entry<String, EditorState> entry = it.next();
                                            if (currentTime - entry.getValue().timestamp
                                                    > 10 * 60 * 1000) {
                                                it.remove();
                                            }
                                        }
                                    }
                                });
                        backButton.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        dialog.dismiss();
                                    }
                                });
                        cancelButton.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        dialog.dismiss();
                                    }
                                });
                        saveButton.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        saveFileContent(
                                                act,
                                                currentFile[0],
                                                codeEditor.getText().toString());
                                        if (editorScroll != null) {
                                            int scrollY = editorScroll.getScrollY();
                                            editorStateCache.put(
                                                    currentFile[0],
                                                    new EditorState(
                                                            codeEditor.getText().toString(),
                                                            scrollY));
                                        }

                                        ToastUtils.showToast(
                                                act,
                                                LocalizedStringProvider.getInstance()
                                                        .get(ctx, "theme_editor_save_success"));
                                        dialog.dismiss();
                                    }
                                });
                        dialog.show();
                        ViewUtils.animateDialogEntrance(rootLayout, act);
                    }
                });
    }

    private void loadFileContent(
            final Context ctx,
            final String fileName,
            final EditText editor,
            final ScrollView scrollView,
            final boolean fromCache) {
        if (fromCache && editorStateCache.containsKey(fileName)) {
            final EditorState state = editorStateCache.get(fileName);
            editor.setText(state.content);
            editor.post(
                    new Runnable() {
                        @Override
                        public void run() {
                            if (scrollView != null) {
                                scrollView.scrollTo(0, state.scrollY);
                            }
                        }
                    });
            return;
        }
        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String filePath =
                                            "/data/user/0/"
                                                    + ctx.getPackageName()
                                                    + "/files/"
                                                    + fileName;
                                    File file = new File(filePath);
                                    final StringBuilder content = new StringBuilder();

                                    if (file.exists()) {
                                        BufferedReader reader =
                                                new BufferedReader(new FileReader(file));
                                        String line;
                                        while ((line = reader.readLine()) != null) {
                                            content.append(line).append("\n");
                                        }
                                        reader.close();
                                    } else {
                                        content.append("// 文件不存在，将创建新文件\n");
                                    }

                                    ((Activity) ctx)
                                            .runOnUiThread(
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            editor.setText(content.toString());
                                                            editorStateCache.put(
                                                                    fileName,
                                                                    new EditorState(
                                                                            content.toString(), 0));
                                                        }
                                                    });
                                } catch (final Exception e) {
                                    ((Activity) ctx)
                                            .runOnUiThread(
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            editor.setText(
                                                                    LocalizedStringProvider
                                                                                    .getInstance()
                                                                                    .get(
                                                                                            ctx,
                                                                                            "error_load_failed")
                                                                            + ": "
                                                                            + e.getMessage());
                                                        }
                                                    });
                                }
                            }
                        })
                .start();
    }

    private void saveCurrentEditorState(String fileName, EditText editor, ScrollView scrollView) {
        if (editor != null && scrollView != null) {
            String content = editor.getText().toString();
            int scrollY = scrollView.getScrollY();
            editorStateCache.put(fileName, new EditorState(content, scrollY));
        }
    }

    private void saveFileContent(final Context ctx, final String fileName, final String content) {
        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String filePath =
                                            "/data/user/0/"
                                                    + ctx.getPackageName()
                                                    + "/files/"
                                                    + fileName;
                                    File file = new File(filePath);

                                    FileWriter writer = new FileWriter(file);
                                    writer.write(content);
                                    writer.close();
                                } catch (Exception e) {
                                    LogUtils.log("[BetterVia] 保存文件失败: " + e);
                                }
                            }
                        })
                .start();
    }
}
