package pages;


import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.Log;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

import i18n.LocalizedStringProvider;

import ui.SettingsList;
import ui.SettingsUI;

import utils.*;

import xposed.Hook;

import java.io.*;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import java.util.zip.ZipOutputStream;

public final class AppearancePages {

    private final Hook host;

    public AppearancePages(Hook host) {
        this.host = host;
    }

    public void showHomepageBeautyDialog(final Context ctx) {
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
                        final int cancelBtnBgColor = ColorUtils.getBtnBgColor(ctx);
                        final int cancelBtnTextColor = ColorUtils.getBtnTextColor(ctx);

                        Hook.homepageBgPath =
                                PrefsUtils.getPrefString(ctx, Hook.KEY_HOMEPAGE_BG, "");
                        Hook.homepageMaskAlpha =
                                PrefsUtils.getPrefInt(ctx, Hook.KEY_HOMEPAGE_MASK_A, 120);
                        int savedRgb =
                                PrefsUtils.getPrefInt(ctx, Hook.KEY_HOMEPAGE_MASK_C, 0x000000);

                        final Dialog dialog = new Dialog(act);
                        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        dialog.setCancelable(true);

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
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 24));
                        GradientDrawable bg = new GradientDrawable();
                        bg.setColor(bgColor);
                        bg.setCornerRadius(DimenUtils.dp(act, 24));
                        root.setBackground(bg);

                        TextView title = new TextView(act);
                        title.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "homepage_bg_dialog_title"));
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
                                        .get(ctx, "homepage_bg_dialog_subtitle"));
                        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        subtitle.setTextColor(hintColor);
                        subtitle.setGravity(Gravity.CENTER);
                        subtitle.setPadding(0, 0, 0, DimenUtils.dp(act, 16));
                        root.addView(subtitle);

                        final FrameLayout previewContainer = new FrameLayout(act);
                        LinearLayout.LayoutParams preLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        DimenUtils.dp(act, 150));
                        preLp.bottomMargin = DimenUtils.dp(act, 16);
                        previewContainer.setLayoutParams(preLp);
                        GradientDrawable preBg = new GradientDrawable();
                        preBg.setColor(0xFFF5F5F5);
                        preBg.setStroke(DimenUtils.dp(act, 1), ColorUtils.getDividerColor(ctx));
                        preBg.setCornerRadius(DimenUtils.dp(act, 12));
                        previewContainer.setBackground(preBg);
                        final ImageView imageView = new ImageView(act);
                        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
                        final View maskView = new View(act);
                        maskView.setClickable(false);
                        previewContainer.addView(
                                imageView,
                                new FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT));
                        previewContainer.addView(
                                maskView,
                                new FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT));

                        root.addView(previewContainer);

                        refreshPreview(ctx, imageView, maskView, Hook.homepageMaskAlpha, savedRgb);

                        Button pickBtn = new Button(act);
                        ViewUtils.applyClickAnim(pickBtn);
                        pickBtn.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "homepage_bg_pick_btn"));
                        pickBtn.setTextColor(okBtnTextColor);
                        pickBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        pickBtn.setTypeface(null, Typeface.BOLD);
                        pickBtn.setBackground(ViewUtils.getRoundBg(act, okBtnBgColor, 12));
                        root.addView(pickBtn);

                        TextView alphaTitle = new TextView(act);
                        alphaTitle.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "homepage_bg_mask_alpha"));
                        alphaTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        alphaTitle.setTextColor(textColor);
                        alphaTitle.setTypeface(null, Typeface.BOLD);
                        alphaTitle.setPadding(0, DimenUtils.dp(act, 16), 0, 0);
                        root.addView(alphaTitle);

                        final SeekBar alphaSeek = new SeekBar(act);
                        alphaSeek.setMax(255);
                        alphaSeek.setProgress(Hook.homepageMaskAlpha);
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            alphaSeek.setProgressTintList(ColorStateList.valueOf(okBtnBgColor));
                            alphaSeek.setThumbTintList(ColorStateList.valueOf(okBtnBgColor));
                        }
                        root.addView(alphaSeek);

                        TextView colorTitle = new TextView(act);
                        colorTitle.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "homepage_bg_mask_color_rgb"));
                        colorTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        colorTitle.setTextColor(textColor);
                        colorTitle.setTypeface(null, Typeface.BOLD);
                        colorTitle.setPadding(0, DimenUtils.dp(act, 12), 0, 0);
                        root.addView(colorTitle);
                        LinearLayout rgbContainer = new LinearLayout(act);
                        rgbContainer.setOrientation(LinearLayout.VERTICAL);

                        final EditText rgbEdit = new EditText(act);
                        rgbEdit.setHint("#RRGGBB");
                        rgbEdit.setText(ColorUtils.colorToRgbString(savedRgb));
                        rgbEdit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        rgbEdit.setTextColor(textColor);
                        rgbEdit.setHintTextColor(hintColor);
                        rgbEdit.setBackground(ViewUtils.getRoundBg(act, editBgColor, 4));
                        rgbEdit.setPadding(
                                DimenUtils.dp(act, 8),
                                DimenUtils.dp(act, 8),
                                DimenUtils.dp(act, 8),
                                DimenUtils.dp(act, 8));
                        LinearLayout.LayoutParams editLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        rgbContainer.addView(rgbEdit, editLp);
                        TextView rgbHint = new TextView(act);
                        rgbHint.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "homepage_bg_mask_color_hint"));
                        rgbHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        rgbHint.setTextColor(hintColor);
                        rgbHint.setPadding(DimenUtils.dp(act, 4), DimenUtils.dp(act, 4), 0, 0);
                        rgbContainer.addView(rgbHint);

                        root.addView(rgbContainer);

                        SeekBar.OnSeekBarChangeListener alphaListener =
                                new SeekBar.OnSeekBarChangeListener() {
                                    @Override
                                    public void onProgressChanged(
                                            SeekBar seekBar, int progress, boolean fromUser) {
                                        if (fromUser) {
                                            Hook.homepageMaskAlpha = progress;
                                            String rgbStr = rgbEdit.getText().toString();
                                            int rgbColor = parseRgbColor(rgbStr, 0);
                                            refreshPreview(
                                                    ctx,
                                                    imageView,
                                                    maskView,
                                                    Hook.homepageMaskAlpha,
                                                    rgbColor);
                                        }
                                    }

                                    @Override
                                    public void onStartTrackingTouch(SeekBar seekBar) {}

                                    @Override
                                    public void onStopTrackingTouch(SeekBar seekBar) {}
                                };
                        alphaSeek.setOnSeekBarChangeListener(alphaListener);
                        rgbEdit.addTextChangedListener(
                                new TextWatcher() {
                                    @Override
                                    public void beforeTextChanged(
                                            CharSequence s, int start, int count, int after) {}

                                    @Override
                                    public void onTextChanged(
                                            CharSequence s, int start, int before, int count) {}

                                    @Override
                                    public void afterTextChanged(Editable s) {
                                        String rgbStr = s.toString();
                                        int rgbColor = parseRgbColor(rgbStr, 0);
                                        refreshPreview(
                                                ctx,
                                                imageView,
                                                maskView,
                                                Hook.homepageMaskAlpha,
                                                rgbColor);
                                    }
                                });

                        LinearLayout btnRow = new LinearLayout(act);
                        btnRow.setOrientation(LinearLayout.HORIZONTAL);
                        btnRow.setGravity(Gravity.CENTER);
                        btnRow.setPadding(0, DimenUtils.dp(act, 24), 0, 0);

                        Button cancel = new Button(act);
                        ViewUtils.applyClickAnim(cancel);
                        cancel.setText(
                                LocalizedStringProvider.getInstance().get(ctx, "dialog_cancel"));
                        cancel.setTextColor(cancelBtnTextColor);
                        cancel.setBackground(ViewUtils.getRoundBg(act, cancelBtnBgColor, 12));
                        Button ok = new Button(act);
                        ViewUtils.applyClickAnim(ok);
                        ok.setText(LocalizedStringProvider.getInstance().get(ctx, "dialog_ok"));
                        ok.setTextColor(okBtnTextColor);
                        ok.setBackground(ViewUtils.getRoundBg(act, okBtnBgColor, 12));

                        LinearLayout.LayoutParams btnLp =
                                new LinearLayout.LayoutParams(
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                        btnLp.rightMargin = DimenUtils.dp(act, 8);
                        btnRow.addView(cancel, btnLp);
                        btnLp.leftMargin = DimenUtils.dp(act, 8);
                        btnRow.addView(ok, btnLp);

                        root.addView(btnRow);
                        scrollRoot.addView(root);
                        dialog.setContentView(scrollRoot);

                        Window win = dialog.getWindow();
                        if (win != null) {
                            win.setBackgroundDrawableResource(android.R.color.transparent);
                            GradientDrawable round = new GradientDrawable();
                            round.setColor(bgColor);
                            round.setCornerRadius(DimenUtils.dp(act, 24));
                            win.setBackgroundDrawable(round);
                            win.setGravity(Gravity.CENTER);
                            DisplayMetrics metrics = new DisplayMetrics();
                            act.getWindowManager().getDefaultDisplay().getMetrics(metrics);
                            int width = (int) (metrics.widthPixels * 0.9);
                            WindowManager.LayoutParams layoutParams =
                                    new WindowManager.LayoutParams();
                            layoutParams.copyFrom(win.getAttributes());
                            layoutParams.width = width;
                            layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
                            layoutParams.gravity = Gravity.CENTER;
                            win.setAttributes(layoutParams);
                        }

                        cancel.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        dialog.dismiss();
                                    }
                                });

                        ok.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        String rgbStr = rgbEdit.getText().toString();
                                        int rgbColor = parseRgbColor(rgbStr, 0);
                                        if (rgbStr.trim().length() > 0
                                                && !isValidRgbColor(rgbStr)) {
                                            ToastUtils.showToast(
                                                    ctx,
                                                    LocalizedStringProvider.getInstance()
                                                            .get(
                                                                    ctx,
                                                                    "homepage_bg_mask_color_invalid"));
                                            return;
                                        }
                                        PrefsUtils.putPrefInt(
                                                ctx,
                                                Hook.KEY_HOMEPAGE_MASK_A,
                                                Hook.homepageMaskAlpha);
                                        PrefsUtils.putPrefInt(
                                                ctx, Hook.KEY_HOMEPAGE_MASK_C, rgbColor);

                                        ToastUtils.showToast(
                                                ctx,
                                                LocalizedStringProvider.getInstance()
                                                        .get(ctx, "homepage_bg_saved"));
                                        dialog.dismiss();
                                    }
                                });

                        pickBtn.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                                        i.setType("image/*");
                                        i.addCategory(Intent.CATEGORY_OPENABLE);
                                        act.startActivityForResult(
                                                Intent.createChooser(
                                                        i,
                                                        LocalizedStringProvider.getInstance()
                                                                .get(
                                                                        ctx,
                                                                        "homepage_bg_pick_title")),
                                                0x1002);
                                    }
                                });

                        dialog.show();
                        ViewUtils.animateDialogEntrance(root, act);
                    }
                });
    }

    public void showBlockMenuBarDialog(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;

        final String current = PrefsUtils.getPrefString(ctx, Hook.KEY_BLOCK_MENU_BAR, "");
        SettingsUI.showInputDialog(
                act,
                "block_menu_bar_dialog_title",
                "block_menu_bar_dialog_hint",
                "block_menu_bar_input_hint",
                current,
                3,
                "dialog_ok",
                null,
                new SettingsUI.OnInputListener() {
                    @Override
                    public void onConfirm(String input) {
                        String urls = input.trim();
                        PrefsUtils.putPrefString(ctx, Hook.KEY_BLOCK_MENU_BAR, urls);
                        ToastUtils.showToast(
                                ctx,
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "block_menu_bar_saved"));
                    }

                    @Override
                    public void onCancel() {}
                },
                true);
    }

    public void showUserAgentDialog(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "user_agent_title",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        SettingsList list = new SettingsList(act);
                        List<UserAgentInfo> uaList = getPersonalizedUserAgents(act);
                        for (final UserAgentInfo uaInfo : uaList) {
                            final String userAgent = uaInfo.userAgent;
                            list.addItemKeepRipple(
                                    uaInfo.browserNameKey,
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            host.copyToClipboard(act, userAgent);
                                            ToastUtils.showToast(
                                                    act,
                                                    LocalizedStringProvider.getInstance()
                                                            .get(act, "user_agent_copied"));
                                        }
                                    });
                            list.updateItemText(list.getItemCount() - 1, userAgent, true);
                        }
                        content.addView(
                                list,
                                new FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT));
                    }
                });
    }

    public void showUserSandboxDialog(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) {
            return;
        }

        final boolean[] currentEnable =
                new boolean[] {PrefsUtils.getPrefBoolean(ctx, Hook.KEY_USER_SANDBOX_ENABLE, false)};
        final boolean[] scopeSel =
                new boolean[] {
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_USER_SANDBOX_HIDE_DOWNLOAD, false),
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_USER_SANDBOX_HIDE_CACHE, false)
                };

        final String[] SCOPE_KEYS =
                new String[] {"user_sandbox_hide_download", "user_sandbox_hide_cache"};

        final Runnable persistScope =
                new Runnable() {
                    @Override
                    public void run() {
                        PrefsUtils.putPrefBoolean(
                                ctx, Hook.KEY_USER_SANDBOX_HIDE_DOWNLOAD, scopeSel[0]);
                        PrefsUtils.putPrefBoolean(
                                ctx, Hook.KEY_USER_SANDBOX_HIDE_CACHE, scopeSel[1]);
                    }
                };

        SettingsUI.showPage(
                act,
                "user_sandbox_dialog_title",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        final SettingsList list = new SettingsList(act);

                        final int[] scopeRowRef = new int[1];
                        final int[] enableRowRef = new int[1];

                        final CompoundButton.OnCheckedChangeListener switchListener =
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        currentEnable[0] = isChecked;
                                        list.updateItemText(
                                                scopeRowRef[0],
                                                LocalizedStringProvider.buildSelectionSummary(
                                                        ctx, SCOPE_KEYS, scopeSel),
                                                !isChecked);
                                        if (isChecked) {
                                            if (!(scopeSel[0] || scopeSel[1])) {
                                                ToastUtils.showToast(
                                                        ctx,
                                                        LocalizedStringProvider.getInstance()
                                                                .get(
                                                                        ctx,
                                                                        "user_sandbox_select_one"));
                                                list.updateSwitch(enableRowRef[0], false);
                                                currentEnable[0] = false;
                                                list.updateItemText(
                                                        scopeRowRef[0],
                                                        LocalizedStringProvider
                                                                .buildSelectionSummary(
                                                                        ctx, SCOPE_KEYS, scopeSel),
                                                        true);
                                                return;
                                            }
                                        }
                                        PrefsUtils.putPrefBoolean(
                                                ctx,
                                                Hook.KEY_USER_SANDBOX_ENABLE,
                                                currentEnable[0]);
                                        persistScope.run();
                                        performSandboxOperation(ctx, currentEnable[0], false);
                                    }
                                };
                        enableRowRef[0] = list.getItemCount();
                        list.addSwitchItem(
                                "user_sandbox_enable",
                                "user_sandbox_enable_hint",
                                currentEnable[0],
                                switchListener);

                        final Runnable notesRunnable =
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        SettingsUI.showMessageDialog(
                                                act,
                                                "user_sandbox_notes_title",
                                                "user_sandbox_notes_content");
                                    }
                                };
                        list.addItemKeepRipple("user_sandbox_notes_title", notesRunnable);

                        list.addSectionHeader("user_sandbox_advanced");

                        scopeRowRef[0] = list.getItemCount();
                        final Runnable scopeRunnable =
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        SettingsUI.showMultiSelectDialog(
                                                act,
                                                "user_sandbox_incognito_scope",
                                                SCOPE_KEYS,
                                                scopeSel.clone(),
                                                "dialog_ok",
                                                "dialog_cancel",
                                                null,
                                                new SettingsUI.OnMultiSelectListener() {
                                                    @Override
                                                    public void onResult(
                                                            int which, boolean[] checked) {
                                                        if (which
                                                                != android.content.DialogInterface
                                                                        .BUTTON_POSITIVE) {
                                                            return;
                                                        }
                                                        System.arraycopy(
                                                                checked,
                                                                0,
                                                                scopeSel,
                                                                0,
                                                                scopeSel.length);
                                                        list.updateItemText(
                                                                scopeRowRef[0],
                                                                LocalizedStringProvider
                                                                        .buildSelectionSummary(
                                                                                ctx,
                                                                                SCOPE_KEYS,
                                                                                scopeSel),
                                                                !currentEnable[0]);
                                                        persistScope.run();
                                                    }
                                                });
                                    }
                                };
                        list.addItemKeepRipple("user_sandbox_incognito_scope", scopeRunnable);
                        list.updateItemText(
                                scopeRowRef[0],
                                LocalizedStringProvider.buildSelectionSummary(
                                        ctx, SCOPE_KEYS, scopeSel),
                                !currentEnable[0]);

                        final Runnable forceRestoreRunnable =
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_USER_SANDBOX_ENABLE, false);
                                        SettingsUI.dismissCurrentPage(act);
                                        performSandboxOperation(ctx, false, true);
                                    }
                                };
                        list.addItemKeepRipple(
                                "user_sandbox_force_restore",
                                "user_sandbox_force_restore_hint",
                                forceRestoreRunnable);

                        content.addView(list);
                    }
                });
    }

    public void showOnlinePreviewDialog(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) {
            return;
        }

        final boolean[] currentEnable =
                new boolean[] {
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_ONLINE_PREVIEW_ENABLE, false)
                };
        final boolean[] formatSel =
                new boolean[] {
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_ONLINE_PREVIEW_WORD, true),
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_ONLINE_PREVIEW_PPT, true),
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_ONLINE_PREVIEW_EXCEL, true),
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_ONLINE_PREVIEW_PDF, true)
                };
        final int[] source =
                new int[] {PrefsUtils.getPrefInt(ctx, Hook.KEY_ONLINE_PREVIEW_SOURCE, 0)};

        final String[] SOURCE_KEYS =
                new String[] {
                    "online_preview_source_kkfileview", "online_preview_source_basemetas"
                };
        final String[] FORMAT_KEYS =
                new String[] {
                    "online_preview_word",
                    "online_preview_ppt",
                    "online_preview_excel",
                    "online_preview_pdf"
                };

        final Runnable persist =
                new Runnable() {
                    @Override
                    public void run() {
                        PrefsUtils.putPrefBoolean(
                                ctx, Hook.KEY_ONLINE_PREVIEW_ENABLE, currentEnable[0]);
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_ONLINE_PREVIEW_WORD, formatSel[0]);
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_ONLINE_PREVIEW_PPT, formatSel[1]);
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_ONLINE_PREVIEW_EXCEL, formatSel[2]);
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_ONLINE_PREVIEW_PDF, formatSel[3]);
                        PrefsUtils.putPrefInt(ctx, Hook.KEY_ONLINE_PREVIEW_SOURCE, source[0]);
                    }
                };

        SettingsUI.showPage(
                act,
                "online_preview_dialog_title",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        final SettingsList list = new SettingsList(act);

                        final int[] enableRowRef = new int[1];

                        final CompoundButton.OnCheckedChangeListener switchListener =
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        if (isChecked) {
                                            showOnlinePreviewEnableWarningDialog(
                                                    act,
                                                    ctx,
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            currentEnable[0] = true;
                                                            persist.run();
                                                        }
                                                    },
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            list.updateSwitch(
                                                                    enableRowRef[0], false);
                                                        }
                                                    });
                                        } else {
                                            currentEnable[0] = false;
                                            persist.run();
                                        }
                                    }
                                };
                        enableRowRef[0] = list.getItemCount();
                        list.addSwitchItem(
                                "online_preview_enable",
                                "online_preview_enable_hint",
                                currentEnable[0],
                                switchListener);

                        final Runnable notesRunnable =
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        SettingsUI.showMessageDialog(
                                                act,
                                                "online_preview_notes_title",
                                                "online_preview_notes_content");
                                    }
                                };
                        list.addItemKeepRipple("online_preview_notes_title", notesRunnable);

                        list.addSectionHeader("online_preview_advanced");

                        final int sourceRow = list.getItemCount();
                        final Runnable sourceRunnable =
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        SettingsUI.showSelectDialog(
                                                act,
                                                "online_preview_source",
                                                SOURCE_KEYS,
                                                source[0],
                                                new SettingsUI.OnSelectListener() {
                                                    @Override
                                                    public void onSelect(int index) {
                                                        source[0] = index;
                                                        list.updateItemText(
                                                                sourceRow,
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                SOURCE_KEYS[index]),
                                                                true);
                                                        persist.run();
                                                    }
                                                });
                                    }
                                };
                        list.addItemKeepRipple("online_preview_source", sourceRunnable);
                        list.updateItemText(
                                sourceRow,
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, SOURCE_KEYS[source[0]]),
                                true);

                        final int formatRow = list.getItemCount();
                        final Runnable formatRunnable =
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        SettingsUI.showMultiSelectDialog(
                                                act,
                                                "online_preview_format",
                                                FORMAT_KEYS,
                                                formatSel.clone(),
                                                "dialog_ok",
                                                "dialog_cancel",
                                                null,
                                                new SettingsUI.OnMultiSelectListener() {
                                                    @Override
                                                    public void onResult(
                                                            int which, boolean[] checked) {
                                                        if (which
                                                                != android.content.DialogInterface
                                                                        .BUTTON_POSITIVE) {
                                                            return;
                                                        }
                                                        System.arraycopy(
                                                                checked,
                                                                0,
                                                                formatSel,
                                                                0,
                                                                formatSel.length);
                                                        list.updateItemText(
                                                                formatRow,
                                                                LocalizedStringProvider
                                                                        .buildSelectionSummary(
                                                                                ctx,
                                                                                FORMAT_KEYS,
                                                                                formatSel),
                                                                true);
                                                        persist.run();
                                                    }
                                                });
                                    }
                                };
                        list.addItemKeepRipple("online_preview_format", formatRunnable);
                        list.updateItemText(
                                formatRow,
                                LocalizedStringProvider.buildSelectionSummary(
                                        ctx, FORMAT_KEYS, formatSel),
                                true);

                        content.addView(list);
                    }
                });
    }

    public void showRandomUaDialog(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) {
            return;
        }

        final boolean[] currentEnable =
                new boolean[] {PrefsUtils.getPrefBoolean(ctx, Hook.KEY_RANDOM_UA, false)};
        final boolean[] platformSel =
                new boolean[] {
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_UA_PLATFORM_ANDROID, true),
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_UA_PLATFORM_IOS, true),
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_UA_PLATFORM_WINDOWS, false),
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_UA_PLATFORM_MACOS, false),
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_UA_PLATFORM_LINUX, false)
                };
        final boolean[] browserSel =
                new boolean[] {
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_UA_BROWSER_CHROME, true),
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_UA_BROWSER_SAFARI, true),
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_UA_BROWSER_EDGE, false),
                    PrefsUtils.getPrefBoolean(ctx, Hook.KEY_UA_BROWSER_FIREFOX, false)
                };
        final String[] customVals =
                new String[] {
                    PrefsUtils.getPrefString(
                            ctx, Hook.KEY_UA_ANDROID_VERSIONS, Hook.uaAndroidVersions),
                    PrefsUtils.getPrefString(
                            ctx, Hook.KEY_UA_ANDROID_DEVICES, Hook.uaAndroidDevices),
                    PrefsUtils.getPrefString(ctx, Hook.KEY_UA_IOS_VERSIONS, Hook.uaIosVersions),
                    PrefsUtils.getPrefString(ctx, Hook.KEY_UA_WINDOWS_TOKENS, Hook.uaWindowsTokens),
                    PrefsUtils.getPrefString(ctx, Hook.KEY_UA_MACOS_TOKENS, Hook.uaMacosTokens),
                    PrefsUtils.getPrefString(ctx, Hook.KEY_UA_LINUX_TOKENS, Hook.uaLinuxTokens)
                };

        final String[] PLATFORM_KEYS =
                new String[] {
                    "random_ua_platform_android",
                    "random_ua_platform_ios",
                    "random_ua_platform_windows",
                    "random_ua_platform_macos",
                    "random_ua_platform_linux"
                };
        final String[] BROWSER_KEYS =
                new String[] {
                    "random_ua_browser_chrome",
                    "random_ua_browser_safari",
                    "random_ua_browser_edge",
                    "random_ua_browser_firefox"
                };
        final String[] CUSTOM_KEYS =
                new String[] {
                    "random_ua_android_versions",
                    "random_ua_android_devices",
                    "random_ua_ios_versions",
                    "random_ua_windows_versions",
                    "random_ua_macos_versions",
                    "random_ua_linux_versions"
                };

        final Runnable persist =
                new Runnable() {
                    @Override
                    public void run() {
                        boolean enable = currentEnable[0];
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_RANDOM_UA, enable);
                        PrefsUtils.putPrefBoolean(
                                ctx, Hook.KEY_UA_PLATFORM_ANDROID, platformSel[0]);
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_UA_PLATFORM_IOS, platformSel[1]);
                        PrefsUtils.putPrefBoolean(
                                ctx, Hook.KEY_UA_PLATFORM_WINDOWS, platformSel[2]);
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_UA_PLATFORM_MACOS, platformSel[3]);
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_UA_PLATFORM_LINUX, platformSel[4]);
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_UA_BROWSER_CHROME, browserSel[0]);
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_UA_BROWSER_SAFARI, browserSel[1]);
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_UA_BROWSER_EDGE, browserSel[2]);
                        PrefsUtils.putPrefBoolean(ctx, Hook.KEY_UA_BROWSER_FIREFOX, browserSel[3]);
                        Hook.uaAndroid = platformSel[0];
                        Hook.uaIos = platformSel[1];
                        Hook.uaWindows = platformSel[2];
                        Hook.uaMacos = platformSel[3];
                        Hook.uaLinux = platformSel[4];
                        Hook.uaChrome = browserSel[0];
                        Hook.uaSafari = browserSel[1];
                        Hook.uaEdge = browserSel[2];
                        Hook.uaFirefox = browserSel[3];
                        Hook.uaAndroidVersions = customVals[0].trim();
                        Hook.uaAndroidDevices = customVals[1].trim();
                        Hook.uaIosVersions = customVals[2].trim();
                        Hook.uaWindowsTokens = customVals[3].trim();
                        Hook.uaMacosTokens = customVals[4].trim();
                        Hook.uaLinuxTokens = customVals[5].trim();
                        PrefsUtils.putPrefString(
                                ctx, Hook.KEY_UA_ANDROID_VERSIONS, Hook.uaAndroidVersions);
                        PrefsUtils.putPrefString(
                                ctx, Hook.KEY_UA_ANDROID_DEVICES, Hook.uaAndroidDevices);
                        PrefsUtils.putPrefString(ctx, Hook.KEY_UA_IOS_VERSIONS, Hook.uaIosVersions);
                        PrefsUtils.putPrefString(
                                ctx, Hook.KEY_UA_WINDOWS_TOKENS, Hook.uaWindowsTokens);
                        PrefsUtils.putPrefString(ctx, Hook.KEY_UA_MACOS_TOKENS, Hook.uaMacosTokens);
                        PrefsUtils.putPrefString(ctx, Hook.KEY_UA_LINUX_TOKENS, Hook.uaLinuxTokens);

                        host.setRandomUa(ctx, act.getClassLoader(), enable);
                    }
                };

        SettingsUI.showPage(
                act,
                "random_ua_dialog_title",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        final SettingsList list = new SettingsList(act);

                        final int[] enableRowRef = new int[1];
                        final CompoundButton.OnCheckedChangeListener switchListener =
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        currentEnable[0] = isChecked;
                                        if (isChecked) {
                                            boolean anyPlatform =
                                                    platformSel[0]
                                                            || platformSel[1]
                                                            || platformSel[2]
                                                            || platformSel[3]
                                                            || platformSel[4];
                                            boolean anyBrowser =
                                                    browserSel[0]
                                                            || browserSel[1]
                                                            || browserSel[2]
                                                            || browserSel[3];
                                            if (!anyPlatform) {
                                                ToastUtils.showToast(
                                                        ctx,
                                                        LocalizedStringProvider.getInstance()
                                                                .get(
                                                                        ctx,
                                                                        "random_ua_select_platform"));
                                                list.updateSwitch(enableRowRef[0], false);
                                                currentEnable[0] = false;
                                                return;
                                            }
                                            if (!anyBrowser) {
                                                ToastUtils.showToast(
                                                        ctx,
                                                        LocalizedStringProvider.getInstance()
                                                                .get(
                                                                        ctx,
                                                                        "random_ua_select_browser"));
                                                list.updateSwitch(enableRowRef[0], false);
                                                currentEnable[0] = false;
                                                return;
                                            }
                                        }
                                        persist.run();
                                    }
                                };
                        enableRowRef[0] = list.getItemCount();
                        list.addSwitchItem(
                                "random_ua_enable",
                                "random_ua_enable_hint",
                                currentEnable[0],
                                switchListener);

                        final Runnable notesRunnable =
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        SettingsUI.showMessageDialog(
                                                act,
                                                "random_ua_notes_title",
                                                "random_ua_notes_content");
                                    }
                                };
                        list.addItemKeepRipple("random_ua_notes_title", notesRunnable);

                        list.addSectionHeader("random_ua_range");

                        final int platformRow = list.getItemCount();
                        final Runnable platformRunnable =
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        SettingsUI.showMultiSelectDialog(
                                                act,
                                                "random_ua_platform_label",
                                                PLATFORM_KEYS,
                                                platformSel.clone(),
                                                "dialog_ok",
                                                "dialog_cancel",
                                                null,
                                                new SettingsUI.OnMultiSelectListener() {
                                                    @Override
                                                    public void onResult(
                                                            int which, boolean[] checked) {
                                                        if (which
                                                                != android.content.DialogInterface
                                                                        .BUTTON_POSITIVE) {
                                                            return;
                                                        }
                                                        boolean anyPlat =
                                                                checked[0]
                                                                        || checked[1]
                                                                        || checked[2]
                                                                        || checked[3]
                                                                        || checked[4];
                                                        boolean anyBr =
                                                                browserSel[0]
                                                                        || browserSel[1]
                                                                        || browserSel[2]
                                                                        || browserSel[3];
                                                        if (currentEnable[0] && !anyPlat) {
                                                            ToastUtils.showToast(
                                                                    ctx,
                                                                    LocalizedStringProvider
                                                                            .getInstance()
                                                                            .get(
                                                                                    ctx,
                                                                                    "random_ua_select_platform"));
                                                            return;
                                                        }
                                                        if (currentEnable[0] && !anyBr) {
                                                            ToastUtils.showToast(
                                                                    ctx,
                                                                    LocalizedStringProvider
                                                                            .getInstance()
                                                                            .get(
                                                                                    ctx,
                                                                                    "random_ua_select_browser"));
                                                            return;
                                                        }
                                                        System.arraycopy(
                                                                checked,
                                                                0,
                                                                platformSel,
                                                                0,
                                                                platformSel.length);
                                                        list.updateItemText(
                                                                platformRow,
                                                                LocalizedStringProvider
                                                                        .buildSelectionSummary(
                                                                                ctx,
                                                                                PLATFORM_KEYS,
                                                                                platformSel),
                                                                true);
                                                        persist.run();
                                                    }
                                                });
                                    }
                                };
                        list.addItemKeepRipple("random_ua_platform_label", platformRunnable);
                        list.updateItemText(
                                platformRow,
                                LocalizedStringProvider.buildSelectionSummary(
                                        ctx, PLATFORM_KEYS, platformSel),
                                true);

                        final int browserRow = list.getItemCount();
                        final Runnable browserRunnable =
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        SettingsUI.showMultiSelectDialog(
                                                act,
                                                "random_ua_browser_label",
                                                BROWSER_KEYS,
                                                browserSel.clone(),
                                                "dialog_ok",
                                                "dialog_cancel",
                                                null,
                                                new SettingsUI.OnMultiSelectListener() {
                                                    @Override
                                                    public void onResult(
                                                            int which, boolean[] checked) {
                                                        if (which
                                                                != android.content.DialogInterface
                                                                        .BUTTON_POSITIVE) {
                                                            return;
                                                        }
                                                        boolean anyPlat =
                                                                platformSel[0]
                                                                        || platformSel[1]
                                                                        || platformSel[2]
                                                                        || platformSel[3]
                                                                        || platformSel[4];
                                                        boolean anyBr =
                                                                checked[0]
                                                                        || checked[1]
                                                                        || checked[2]
                                                                        || checked[3];
                                                        if (currentEnable[0] && !anyPlat) {
                                                            ToastUtils.showToast(
                                                                    ctx,
                                                                    LocalizedStringProvider
                                                                            .getInstance()
                                                                            .get(
                                                                                    ctx,
                                                                                    "random_ua_select_platform"));
                                                            return;
                                                        }
                                                        if (currentEnable[0] && !anyBr) {
                                                            ToastUtils.showToast(
                                                                    ctx,
                                                                    LocalizedStringProvider
                                                                            .getInstance()
                                                                            .get(
                                                                                    ctx,
                                                                                    "random_ua_select_browser"));
                                                            return;
                                                        }
                                                        System.arraycopy(
                                                                checked,
                                                                0,
                                                                browserSel,
                                                                0,
                                                                browserSel.length);
                                                        list.updateItemText(
                                                                browserRow,
                                                                LocalizedStringProvider
                                                                        .buildSelectionSummary(
                                                                                ctx,
                                                                                BROWSER_KEYS,
                                                                                browserSel),
                                                                true);
                                                        persist.run();
                                                    }
                                                });
                                    }
                                };
                        list.addItemKeepRipple("random_ua_browser_label", browserRunnable);
                        list.updateItemText(
                                browserRow,
                                LocalizedStringProvider.buildSelectionSummary(
                                        ctx, BROWSER_KEYS, browserSel),
                                true);

                        list.addSectionHeader("random_ua_advanced");

                        final int[] customRows = new int[CUSTOM_KEYS.length];
                        for (int i = 0; i < CUSTOM_KEYS.length; i++) {
                            final int idx = i;
                            customRows[idx] = list.getItemCount();
                            final Runnable customRunnable =
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            SettingsUI.showInputDialog(
                                                    act,
                                                    CUSTOM_KEYS[idx],
                                                    (String) null,
                                                    (String) null,
                                                    customVals[idx],
                                                    4,
                                                    "dialog_ok",
                                                    "dialog_cancel",
                                                    new SettingsUI.OnInputListener() {
                                                        @Override
                                                        public void onConfirm(String input) {
                                                            customVals[idx] = input.trim();
                                                            list.updateItemText(
                                                                    customRows[idx],
                                                                    customVals[idx],
                                                                    true);
                                                            persist.run();
                                                        }

                                                        @Override
                                                        public void onCancel() {}
                                                    });
                                        }
                                    };
                            list.addItemKeepRipple(CUSTOM_KEYS[idx], customRunnable);
                            list.updateItemText(customRows[idx], customVals[idx], true);
                        }

                        content.addView(list);
                    }
                });
    }

    private int parseRgbColor(String rgbStr, int defaultAlpha) {
        if (rgbStr == null || rgbStr.trim().isEmpty()) {
            return 0xFFFFFF;
        }

        String colorStr = rgbStr.trim();
        if (!colorStr.startsWith("#")) {
            colorStr = "#" + colorStr;
        }

        try {
            if (colorStr.length() == 7) {
                return Color.parseColor(colorStr) & 0x00FFFFFF;
            }
        } catch (Exception e) {
        }
        return 0xFFFFFF;
    }

    private boolean isValidRgbColor(String rgbStr) {
        if (rgbStr == null || rgbStr.trim().isEmpty()) {
            return true;
        }

        String colorStr = rgbStr.trim();
        if (!colorStr.startsWith("#")) {
            colorStr = "#" + colorStr;
        }
        return colorStr.matches("^#([A-Fa-f0-9]{6}|[A-Fa-f0-9]{3})$");
    }

    private void refreshPreview(Context ctx, ImageView iv, View mask, int alpha, int rgbColor) {
        if (Hook.homepageBgPath != null && new File(Hook.homepageBgPath).exists()) {
            Bitmap bmp = BitmapFactory.decodeFile(Hook.homepageBgPath);
            if (bmp != null) {
                iv.setImageBitmap(bmp);
            } else {
                iv.setBackgroundColor(0xFFD0D0D0);
                iv.setImageBitmap(null);
            }
        } else {
            iv.setBackgroundColor(0xFFD0D0D0);
            iv.setImageBitmap(null);
        }
        int finalColor = (alpha << 24) | (rgbColor & 0x00FFFFFF);
        mask.setBackgroundColor(finalColor);
    }

    private void performSandboxOperation(
            final Context ctx, final boolean enable, final boolean forceRestore) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) {
            return;
        }

        final String packageName = Hook.currentPackageName;
        if (packageName == null || packageName.isEmpty()) {
            ToastUtils.showToast(
                    ctx, LocalizedStringProvider.getInstance().get(ctx, "user_sandbox_no_package"));
            return;
        }

        final boolean hideDownload =
                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_USER_SANDBOX_HIDE_DOWNLOAD, false);
        final boolean hideCache =
                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_USER_SANDBOX_HIDE_CACHE, false);

        final Dialog progressDialog = new Dialog(act);
        progressDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        progressDialog.setCancelable(false);

        FrameLayout dialogContainer = new FrameLayout(act);
        GradientDrawable containerBg = new GradientDrawable();
        containerBg.setColor(ColorUtils.getBgColor(ctx));
        containerBg.setCornerRadius(DimenUtils.dp(act, 24));
        dialogContainer.setBackground(containerBg);

        LinearLayout root = new LinearLayout(act);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(
                DimenUtils.dp(act, 24),
                DimenUtils.dp(act, 32),
                DimenUtils.dp(act, 24),
                DimenUtils.dp(act, 24));
        root.setGravity(Gravity.CENTER_HORIZONTAL);

        final TextView title = new TextView(act);
        title.setText(LocalizedStringProvider.getInstance().get(ctx, "user_sandbox_backup_title"));
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        title.setTextColor(ColorUtils.getTitleColor(ctx));
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        LinearLayout progressContainer = new LinearLayout(act);
        progressContainer.setOrientation(LinearLayout.VERTICAL);
        progressContainer.setGravity(Gravity.CENTER_HORIZONTAL);

        final ProgressBar progressBar =
                new ProgressBar(act, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(100);
        progressBar.setProgress(0);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            progressBar.setProgressTintList(
                    ColorStateList.valueOf(ColorUtils.getOkBtnBgColor(ctx)));
        }
        LinearLayout.LayoutParams progressLp =
                new LinearLayout.LayoutParams(
                        DimenUtils.dp(act, 200), ViewGroup.LayoutParams.WRAP_CONTENT);
        progressContainer.addView(progressBar, progressLp);

        final TextView statusText = new TextView(act);
        statusText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        statusText.setTextColor(ColorUtils.getHintColor(ctx));
        statusText.setGravity(Gravity.CENTER);
        statusText.setPadding(0, DimenUtils.dp(act, 8), 0, 0);
        progressContainer.addView(statusText);

        LinearLayout.LayoutParams progressContainerLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        progressContainerLp.topMargin = DimenUtils.dp(act, 16);
        root.addView(progressContainer, progressContainerLp);

        dialogContainer.addView(root);
        progressDialog.setContentView(dialogContainer);

        Window win = progressDialog.getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            DisplayMetrics metrics = new DisplayMetrics();
            act.getWindowManager().getDefaultDisplay().getMetrics(metrics);
            int width = (int) (metrics.widthPixels * 0.85);
            WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
            layoutParams.copyFrom(win.getAttributes());
            layoutParams.width = width;
            layoutParams.height = WindowManager.LayoutParams.WRAP_CONTENT;
            layoutParams.gravity = Gravity.CENTER;
            win.setAttributes(layoutParams);
        }

        final boolean[] operationSuccess = {false};
        final boolean[] operationFailed = {false};
        final String[] errorMessage = {""};

        final Runnable updateProgress =
                new Runnable() {
                    @Override
                    public void run() {
                        if (enable) {
                            title.setText(
                                    LocalizedStringProvider.getInstance()
                                            .get(ctx, "user_sandbox_backup_title"));
                            statusText.setText(
                                    LocalizedStringProvider.getInstance()
                                            .get(ctx, "user_sandbox_backup_status"));
                        } else {
                            title.setText(
                                    LocalizedStringProvider.getInstance()
                                            .get(ctx, "user_sandbox_restore_title"));
                            statusText.setText(
                                    LocalizedStringProvider.getInstance()
                                            .get(ctx, "user_sandbox_restore_status"));
                        }
                    }
                };

        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        updateProgress.run();
                        progressDialog.show();
                    }
                });

        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String dataDir = "/data/user/0/" + packageName;
                                    String sandboxDir = dataDir + "/files/BetterVia/Sandbox";
                                    String backupZipPath = sandboxDir + "/sandbox_recovery.zip";

                                    File sandboxDirFile = new File(sandboxDir);
                                    if (!sandboxDirFile.exists()) {
                                        sandboxDirFile.mkdirs();
                                    }

                                    File backupZipFile = new File(backupZipPath);

                                    if (enable) {
                                        act.runOnUiThread(
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        progressBar.setProgress(10);
                                                        statusText.setText(
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                "user_sandbox_backup_status"));
                                                    }
                                                });

                                        ArrayList<File> filesToBackup = new ArrayList<File>();
                                        ArrayList<String> folderNames = new ArrayList<String>();
                                        if (hideDownload) {
                                            File downloadDir =
                                                    new File(dataDir + "/databases/downloader");
                                            if (downloadDir.exists()) {
                                                filesToBackup.add(downloadDir);
                                                folderNames.add("downloader");
                                            }
                                        }
                                        if (hideCache) {
                                            File cacheDir = new File(dataDir + "/app_webview");
                                            if (cacheDir.exists()) {
                                                filesToBackup.add(cacheDir);
                                                folderNames.add("app_webview");
                                            }
                                        }

                                        if (filesToBackup.isEmpty()) {
                                            act.runOnUiThread(
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            progressDialog.dismiss();
                                                        }
                                                    });
                                            return;
                                        }

                                        if (backupZipFile.exists()) {
                                            backupZipFile.delete();
                                        }

                                        act.runOnUiThread(
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        progressBar.setProgress(30);
                                                    }
                                                });

                                        ZipOutputStream zos =
                                                new ZipOutputStream(
                                                        new FileOutputStream(backupZipFile));
                                        byte[] buffer = new byte[8192];

                                        int totalFiles = filesToBackup.size();
                                        int currentFile = 0;

                                        for (int i = 0; i < filesToBackup.size(); i++) {
                                            File sourceFile = filesToBackup.get(i);
                                            if (sourceFile.exists()) {
                                                String baseName = folderNames.get(i);
                                                addFilesToZip(zos, sourceFile, baseName, buffer);
                                            }
                                            currentFile++;
                                            final int progress =
                                                    30 + (currentFile * 30 / totalFiles);
                                            final int finalProgress = progress;
                                            act.runOnUiThread(
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            progressBar.setProgress(finalProgress);
                                                        }
                                                    });
                                        }

                                        zos.flush();
                                        zos.close();

                                        act.runOnUiThread(
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        progressBar.setProgress(70);
                                                        statusText.setText(
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                "user_sandbox_delete_status"));
                                                    }
                                                });

                                        for (File sourceFile : filesToBackup) {
                                            if (sourceFile.exists()) {
                                                deleteRecursive(sourceFile);
                                            }
                                        }

                                        operationSuccess[0] = true;

                                        act.runOnUiThread(
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        progressBar.setProgress(100);
                                                        statusText.setText(
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                "user_sandbox_complete"));
                                                    }
                                                });

                                        Thread.sleep(500);

                                        act.runOnUiThread(
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        progressDialog.dismiss();
                                                        ToastUtils.showToast(
                                                                ctx,
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                "user_sandbox_complete"));
                                                        exitViaAndApply(ctx);
                                                    }
                                                });

                                    } else {
                                        if (!backupZipFile.exists()) {
                                            final String errMsg =
                                                    LocalizedStringProvider.getInstance()
                                                            .get(
                                                                    ctx,
                                                                    "user_sandbox_error_no_backup");
                                            operationFailed[0] = true;
                                            errorMessage[0] = errMsg;

                                            act.runOnUiThread(
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            progressDialog.dismiss();
                                                            ToastUtils.showToast(ctx, errMsg);
                                                        }
                                                    });

                                            PrefsUtils.putPrefBoolean(
                                                    ctx, Hook.KEY_USER_SANDBOX_ENABLE, false);
                                            return;
                                        }

                                        act.runOnUiThread(
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        progressBar.setProgress(20);
                                                        statusText.setText(
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                "user_sandbox_restore_status"));
                                                    }
                                                });

                                        File extractDir = new File(dataDir);
                                        ZipFile zipFile = new ZipFile(backupZipFile);
                                        Enumeration<? extends ZipEntry> entriesEnum =
                                                zipFile.entries();
                                        ArrayList<ZipEntry> entryList = new ArrayList<ZipEntry>();
                                        while (entriesEnum.hasMoreElements()) {
                                            entryList.add(entriesEnum.nextElement());
                                        }

                                        if (entryList.isEmpty()) {
                                            zipFile.close();
                                            act.runOnUiThread(
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            progressDialog.dismiss();
                                                            ToastUtils.showToast(
                                                                    ctx,
                                                                    LocalizedStringProvider
                                                                            .getInstance()
                                                                            .get(
                                                                                    ctx,
                                                                                    "user_sandbox_empty_backup"));
                                                        }
                                                    });
                                            return;
                                        }

                                        boolean hasDownloader = false;
                                        boolean hasAppWebview = false;
                                        for (ZipEntry entry : entryList) {
                                            String name = entry.getName();
                                            if (name.equals("downloader")
                                                    || name.startsWith("downloader/")) {
                                                hasDownloader = true;
                                            }
                                            if (name.equals("app_webview")
                                                    || name.startsWith("app_webview/")) {
                                                hasAppWebview = true;
                                            }
                                        }

                                        if (!hasDownloader && !hasAppWebview) {
                                            zipFile.close();
                                            act.runOnUiThread(
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            progressDialog.dismiss();
                                                            ToastUtils.showToast(
                                                                    ctx,
                                                                    LocalizedStringProvider
                                                                            .getInstance()
                                                                            .get(
                                                                                    ctx,
                                                                                    "user_sandbox_invalid_format"));
                                                        }
                                                    });
                                            return;
                                        }

                                        if (hasDownloader) {
                                            File oldDownloader =
                                                    new File(dataDir + "/databases/downloader");
                                            if (oldDownloader.exists()) {
                                                oldDownloader.delete();
                                            }
                                        }
                                        if (hasAppWebview) {
                                            File oldCache = new File(dataDir + "/app_webview");
                                            if (oldCache.exists()) {
                                                deleteRecursive(oldCache);
                                            }
                                        }

                                        int totalEntries = entryList.size();
                                        int processedEntries = 0;

                                        for (ZipEntry entry : entryList) {
                                            String entryName = entry.getName();

                                            String restorePath = null;
                                            boolean isDownloaderFile =
                                                    entryName.equals("downloader");
                                            boolean isDownloaderDir =
                                                    entryName.startsWith("downloader/");
                                            boolean isAppWebviewFile =
                                                    entryName.equals("app_webview");
                                            boolean isAppWebviewDir =
                                                    entryName.startsWith("app_webview/");

                                            if (isDownloaderFile || isDownloaderDir) {
                                                restorePath = "databases/" + entryName;
                                            } else if (isAppWebviewFile || isAppWebviewDir) {
                                                restorePath = entryName;
                                            } else {
                                                restorePath = entryName;
                                            }

                                            File destFile = new File(extractDir, restorePath);

                                            if (entry.isDirectory()) {
                                                destFile.mkdirs();
                                            } else {
                                                File parent = destFile.getParentFile();
                                                if (parent != null && !parent.exists()) {
                                                    parent.mkdirs();
                                                }

                                                InputStream is = zipFile.getInputStream(entry);
                                                FileOutputStream fos =
                                                        new FileOutputStream(destFile);
                                                byte[] buffer = new byte[8192];
                                                int len;
                                                while ((len = is.read(buffer)) > 0) {
                                                    fos.write(buffer, 0, len);
                                                }
                                                fos.close();
                                                is.close();
                                            }

                                            processedEntries++;
                                            final int progress =
                                                    20 + (processedEntries * 70 / totalEntries);
                                            if (progress <= 90) {
                                                final int finalProgress = progress;
                                                act.runOnUiThread(
                                                        new Runnable() {
                                                            @Override
                                                            public void run() {
                                                                progressBar.setProgress(
                                                                        finalProgress);
                                                            }
                                                        });
                                            }
                                        }

                                        zipFile.close();

                                        operationSuccess[0] = true;

                                        act.runOnUiThread(
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        progressBar.setProgress(100);
                                                        statusText.setText(
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                "user_sandbox_complete"));
                                                    }
                                                });

                                        Thread.sleep(500);

                                        act.runOnUiThread(
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        progressDialog.dismiss();
                                                        ToastUtils.showToast(
                                                                ctx,
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                "user_sandbox_complete"));
                                                        exitViaAndApply(ctx);
                                                    }
                                                });
                                    }

                                } catch (final Exception e) {
                                    LogUtils.log(
                                            "[BetterVia] 用户沙箱操作异常: " + Log.getStackTraceString(e));
                                    operationFailed[0] = true;
                                    errorMessage[0] = e.getMessage();

                                    act.runOnUiThread(
                                            new Runnable() {
                                                @Override
                                                public void run() {
                                                    progressDialog.dismiss();
                                                    if (enable) {
                                                        ToastUtils.showToast(
                                                                ctx,
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                "user_sandbox_error_backup_failed"));
                                                    } else {
                                                        ToastUtils.showToast(
                                                                ctx,
                                                                LocalizedStringProvider
                                                                        .getInstance()
                                                                        .get(
                                                                                ctx,
                                                                                "user_sandbox_error_restore_failed"));
                                                    }
                                                }
                                            });
                                }
                            }
                        })
                .start();
    }

    private List<UserAgentInfo> getPersonalizedUserAgents(Context ctx) {
        List<UserAgentInfo> uaList = new ArrayList<>();
        String deviceModel = Build.MODEL;
        String androidVersion = "Android " + Build.VERSION.RELEASE;
        String buildVersion = Build.DISPLAY;
        if (buildVersion == null || buildVersion.isEmpty()) {
            buildVersion = "PKQ1.181007.001";
        }
        String[][] uaTemplates = {
            {
                "ua_name_baidu",
                "Mozilla/5.0 (Linux; {android_version}; {device_model} Build/{build_version}; wv)"
                    + " AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/97.0.4692.98"
                    + " Mobile Safari/537.36 T7/13.59 SP-engine/2.98.0 baiduboxapp/13.59.0.10"
                    + " (Baidu; P1 12) NABar/1.0"
            },
            {
                "ua_name_xiaomi",
                "Mozilla/5.0 (Linux; U; {android_version}; zh_CN; {device_model}"
                    + " Build/{build_version}) AppleWebKit/537.36 (KHTML, like Gecko)"
                    + " Chrome/122.0.6261.119 Mobile Safari/537.36 XiaoMi/MiuiBrowser/19.2.820324"
            },
            {
                "ua_name_huawei",
                "Mozilla/5.0 (Linux; {android_version}; HarmonyOS; {device_model}; HMSCore"
                    + " 5.3.0.312) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/88.0.4324.93"
                    + " HuaweiBrowser/11.1.1.310 Mobile Safari/537.36"
            },
            {
                "ua_name_uc",
                "Mozilla/5.0 (Linux; U; {android_version}; zh_CN; {device_model}"
                    + " Build/{build_version}) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0"
                    + " Chrome/100.0.4896.58 UCBrowser/17.5.0.1381 Mobile Safari/537.36"
            },
            {
                "ua_name_edge",
                "Mozilla/5.0 (Linux; {android_version}; K) AppleWebKit/537.36 (KHTML, like Gecko)"
                    + " Chrome/134.0.0.0 Mobile Safari/537.36 EdgA/134.0.0.0"
            },
            {
                "ua_name_qq",
                "Mozilla/5.0 (Linux; U; {android_version}; zh_CN; {device_model}"
                    + " Build/{build_version}) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0"
                    + " Chrome/109.0.5414.86 MQQBrowser/16.1 Mobile Safari/537.36 COVC/046915"
            },
            {
                "ua_name_quark",
                "Mozilla/5.0 (Linux; U; {android_version}; zh_CN; {device_model}"
                    + " Build/{build_version}) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0"
                    + " Chrome/100.0.4896.58 Quark/7.9.6.781 Mobile Safari/537.36"
            },
            {
                "ua_name_360",
                "Mozilla/5.0 (Linux; {android_version}; {device_model} Build/{build_version}; wv)"
                    + " AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/62.0.3202.97"
                    + " Mobile Safari/537.36"
            },
            {
                "ua_name_simple",
                "Mozilla/5.0 (Linux; {android_version}; {device_model} Build/{build_version}; wv)"
                    + " AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 danSearchCraft"
                    + " Chrome/76.0.3809.89 Mobile Safari/537.36"
            },
            {
                "ua_name_chrome",
                "Mozilla/5.0 (Linux; {android_version}; {device_model}) AppleWebKit/537.36 (KHTML,"
                    + " like Gecko) Chrome/76.0.3809.111 Mobile Safari/537.36"
            },
            {
                "ua_name_wechat",
                "Mozilla/5.0 (Linux; {android_version}; {device_model} Build/{build_version}; wv)"
                    + " AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/78.0.3904.62"
                    + " XWEB/2893 MMWEBSDK/20210601 Mobile Safari/537.36 MMWEBID/9453"
                    + " MicroMessenger/8.0.9.1940(0x28000951) Process/toolsmp WeChat/arm64 Weixin"
                    + " NetType/4G Language/zh_CN ABI/arm64"
            },
            {
                "ua_name_iphone",
                "Mozilla/5.0 (iPhone; CPU iPhone OS 18_4_1 like Mac OS X) AppleWebKit/605.1.15"
                    + " (KHTML, like Gecko) Version/18.4 Mobile/15E148 Safari/604.1"
            },
            {
                "ua_name_taobao",
                "Mozilla/5.0 (Windows NT 6.1; WOW64) AppleWebKit/536.11 (KHTML, like Gecko)"
                    + " Chrome/20.0.1132.11 TaoBrowser/2.0 Safari/536.11"
            }
        };

        for (String[] template : uaTemplates) {
            String personalizedUA =
                    template[1]
                            .replace("{android_version}", androidVersion)
                            .replace("{device_model}", deviceModel)
                            .replace("{build_version}", buildVersion);

            uaList.add(new UserAgentInfo(template[0], personalizedUA));
        }

        return uaList;
    }

    private void showOnlinePreviewEnableWarningDialog(
            final Activity act,
            final Context ctx,
            final Runnable onSave,
            final Runnable onCancelRevert) {
        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        if (act.isFinishing() || act.isDestroyed()) return;

                        SettingsUI.showMessageDialog(
                                act,
                                "online_preview_enable_warning_title",
                                "online_preview_enable_warning_message",
                                "online_preview_enable_warning_checkbox",
                                false,
                                "dialog_ok",
                                "dialog_cancel",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        if (onSave != null) {
                                            onSave.run();
                                        }
                                    }
                                },
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        if (onCancelRevert != null) {
                                            onCancelRevert.run();
                                        }
                                    }
                                },
                                null,
                                true);
                    }
                });
    }

    private static class UserAgentInfo {

        String browserNameKey;
        String userAgent;

        UserAgentInfo(String browserNameKey, String userAgent) {
            this.browserNameKey = browserNameKey;
            this.userAgent = userAgent;
        }
    }

    private void addFilesToZip(ZipOutputStream zos, File sourceFile, String baseName, byte[] buffer)
            throws IOException {
        if (sourceFile.isDirectory()) {
            File[] files = sourceFile.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory()) {
                        ZipEntry dirEntry = new ZipEntry(baseName + "/" + file.getName() + "/");
                        zos.putNextEntry(dirEntry);
                        zos.closeEntry();
                        addFilesToZip(zos, file, baseName + "/" + file.getName(), buffer);
                    } else {
                        ZipEntry entry = new ZipEntry(baseName + "/" + file.getName());
                        zos.putNextEntry(entry);
                        FileInputStream fis = new FileInputStream(file);
                        int len;
                        while ((len = fis.read(buffer)) > 0) {
                            zos.write(buffer, 0, len);
                        }
                        fis.close();
                        zos.closeEntry();
                    }
                }
            }
        } else {
            ZipEntry zipEntry = new ZipEntry(baseName);
            zos.putNextEntry(zipEntry);
            FileInputStream fis = new FileInputStream(sourceFile);
            int len;
            while ((len = fis.read(buffer)) > 0) {
                zos.write(buffer, 0, len);
            }
            fis.close();
            zos.closeEntry();
        }
    }

    private void deleteRecursive(File fileOrDirectory) {
        if (fileOrDirectory.isDirectory()) {
            File[] children = fileOrDirectory.listFiles();
            if (children != null) {
                for (File child : children) {
                    deleteRecursive(child);
                }
            }
        }
        fileOrDirectory.delete();
    }

    private void exitViaAndApply(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) {
            return;
        }

        ToastUtils.showToast(
                ctx, LocalizedStringProvider.getInstance().get(ctx, "user_sandbox_exiting_via"));

        new Handler()
                .postDelayed(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    act.finishAffinity();
                                    System.exit(0);
                                } catch (Exception e) {
                                    try {
                                        act.finish();
                                    } catch (Exception e2) {
                                        LogUtils.log("[BetterVia] 退出Via失败: " + e2);
                                    }
                                }
                            }
                        },
                        500);
    }
}
