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
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

import features.startup.StartupExecutionHelper;

import i18n.LocalizedStringProvider;

import ui.SettingsUI;

import utils.*;

import xposed.Hook;

public final class StartupPages {

    private final Hook host;

    public StartupPages(Hook host) {
        this.host = host;
    }

    public void showDialog(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;

        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        if (act.isFinishing() || act.isDestroyed()) return;

                        final int bgColor = ColorUtils.getBgColor(ctx);
                        final int titleColor = ColorUtils.getTitleColor(ctx);
                        final int textColor = ColorUtils.getTextColor(ctx);
                        final int hintColor = ColorUtils.getHintColor(ctx);
                        final int btnBgColor = ColorUtils.getBtnBgColor(ctx);
                        final int btnTextColor = ColorUtils.getBtnTextColor(ctx);
                        final int okBtnBgColor = ColorUtils.getOkBtnBgColor(ctx);
                        final int okBtnTextColor = ColorUtils.getOkBtnTextColor(ctx);
                        final int itemBgColor = ColorUtils.getItemBgColor(ctx);
                        final int editBgColor = ColorUtils.getEditBgColor(ctx);
                        final int dividerColor = ColorUtils.getDividerColor(ctx);
                        final int switchOnColor = ColorUtils.getSwitchOnColor(ctx);
                        final int switchOffColor = ColorUtils.getSwitchOffColor(ctx);

                        final Dialog dialog = new Dialog(act);
                        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
                        dialog.setCancelable(true);

                        FrameLayout dialogContainer = new FrameLayout(act);
                        GradientDrawable containerBg = new GradientDrawable();
                        containerBg.setColor(bgColor);
                        containerBg.setCornerRadius(DimenUtils.dp(act, 24));
                        dialogContainer.setBackground(containerBg);

                        ScrollView scrollRoot = new ScrollView(act);
                        scrollRoot.setOverScrollMode(View.OVER_SCROLL_NEVER);
                        SettingsUI.applyViaScrollStyle(scrollRoot);

                        final LinearLayout root = new LinearLayout(act);
                        root.setOrientation(LinearLayout.VERTICAL);
                        root.setPadding(
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 40),
                                DimenUtils.dp(act, 24),
                                DimenUtils.dp(act, 24));

                        TextView title = new TextView(act);
                        title.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "startup_execution_dialog_title"));
                        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
                        title.setTextColor(titleColor);
                        title.setTypeface(null, Typeface.BOLD);
                        title.setGravity(Gravity.CENTER);
                        LinearLayout.LayoutParams titleLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        titleLp.bottomMargin = DimenUtils.dp(act, 6);
                        root.addView(title, titleLp);

                        TextView subtitle = new TextView(act);
                        subtitle.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "startup_execution_dialog_subtitle"));
                        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
                        subtitle.setTextColor(hintColor);
                        subtitle.setGravity(Gravity.CENTER);
                        subtitle.setPadding(0, 0, 0, DimenUtils.dp(act, 24));
                        root.addView(subtitle);

                        LinearLayout enableContainer = new LinearLayout(act);
                        enableContainer.setOrientation(LinearLayout.VERTICAL);
                        enableContainer.setPadding(
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16),
                                DimenUtils.dp(act, 16));
                        GradientDrawable enableBg = new GradientDrawable();
                        enableBg.setColor(itemBgColor);
                        enableBg.setCornerRadius(DimenUtils.dp(act, 12));
                        enableBg.setStroke(DimenUtils.dp(act, 1), dividerColor);
                        enableContainer.setBackground(enableBg);

                        final Switch executionSwitch = new Switch(act);
                        executionSwitch.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "startup_execution_enable"));
                        executionSwitch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
                        executionSwitch.setTextColor(textColor);
                        executionSwitch.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                        executionSwitch.setChecked(
                                StartupExecutionHelper.getStartupExecutionEnable(ctx));
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            int[][] states =
                                    new int[][] {
                                        new int[] {android.R.attr.state_checked},
                                        new int[] {-android.R.attr.state_checked}
                                    };
                            int[] colors = new int[] {switchOnColor, switchOffColor};
                            ColorStateList colorStateList = new ColorStateList(states, colors);
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                executionSwitch.setThumbTintList(colorStateList);
                            }
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                executionSwitch.setTrackTintList(colorStateList);
                            }
                        }
                        LinearLayout.LayoutParams switchLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        switchLp.bottomMargin = DimenUtils.dp(act, 8);
                        enableContainer.addView(executionSwitch, switchLp);

                        TextView switchHint = new TextView(act);
                        switchHint.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "startup_execution_enable_hint"));
                        switchHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        switchHint.setTextColor(hintColor);
                        switchHint.setGravity(Gravity.START);
                        enableContainer.addView(switchHint);

                        executionSwitch.setOnCheckedChangeListener(
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        StartupExecutionHelper.setStartupExecutionEnable(
                                                ctx, isChecked);
                                    }
                                });

                        LinearLayout.LayoutParams enableLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        enableLp.bottomMargin = DimenUtils.dp(act, 16);
                        root.addView(enableContainer, enableLp);

                        LinearLayout imageContainer =
                                createStartupImageCard(
                                        host,
                                        act,
                                        ctx,
                                        bgColor,
                                        textColor,
                                        hintColor,
                                        itemBgColor,
                                        editBgColor,
                                        dividerColor,
                                        switchOnColor,
                                        switchOffColor,
                                        okBtnBgColor,
                                        okBtnTextColor);
                        LinearLayout.LayoutParams imageLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        imageLp.bottomMargin = DimenUtils.dp(act, 16);
                        root.addView(imageContainer, imageLp);

                        LinearLayout musicContainer =
                                createStartupMusicCard(
                                        host,
                                        act,
                                        ctx,
                                        bgColor,
                                        textColor,
                                        hintColor,
                                        itemBgColor,
                                        editBgColor,
                                        dividerColor,
                                        switchOnColor,
                                        switchOffColor,
                                        okBtnBgColor,
                                        okBtnTextColor);
                        LinearLayout.LayoutParams musicLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        musicLp.bottomMargin = DimenUtils.dp(act, 16);
                        root.addView(musicContainer, musicLp);

                        LinearLayout hintContainer =
                                createStartupHintCard(
                                        host,
                                        act,
                                        ctx,
                                        bgColor,
                                        textColor,
                                        hintColor,
                                        itemBgColor,
                                        editBgColor,
                                        dividerColor,
                                        switchOnColor,
                                        switchOffColor);
                        LinearLayout.LayoutParams hintLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        hintLp.bottomMargin = DimenUtils.dp(act, 16);
                        root.addView(hintContainer, hintLp);

                        LinearLayout btnRow = new LinearLayout(act);
                        btnRow.setOrientation(LinearLayout.HORIZONTAL);
                        btnRow.setGravity(Gravity.CENTER);
                        btnRow.setPadding(0, DimenUtils.dp(act, 24), 0, 0);

                        Button cancel = new Button(act);
                        ViewUtils.applyClickAnim(cancel);
                        cancel.setText(
                                LocalizedStringProvider.getInstance().get(ctx, "dialog_cancel"));
                        cancel.setTextColor(btnTextColor);
                        cancel.setBackground(ViewUtils.getRoundBg(act, btnBgColor, 12));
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
                                        dialog.dismiss();
                                    }
                                });

                        dialog.show();
                        ViewUtils.animateDialogEntrance(root, act);
                    }
                });
    }

    private static LinearLayout createStartupImageCard(
            final Hook hook,
            final Activity act,
            final Context ctx,
            int bgColor,
            int textColor,
            int hintColor,
            int itemBgColor,
            int editBgColor,
            int dividerColor,
            int switchOnColor,
            int switchOffColor,
            final int okBtnBgColor,
            final int okBtnTextColor) {
        LinearLayout card = new LinearLayout(act);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16));

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(itemBgColor);
        cardBg.setCornerRadius(DimenUtils.dp(act, 12));
        cardBg.setStroke(DimenUtils.dp(act, 1), dividerColor);
        card.setBackground(cardBg);

        TextView cardTitle = new TextView(act);
        cardTitle.setText(LocalizedStringProvider.getInstance().get(ctx, "startup_image_title"));
        cardTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        cardTitle.setTypeface(null, Typeface.BOLD);
        cardTitle.setTextColor(textColor);
        LinearLayout.LayoutParams cardTitleLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardTitleLp.bottomMargin = DimenUtils.dp(act, 8);
        card.addView(cardTitle, cardTitleLp);

        final Switch imageSwitch = new Switch(act);
        imageSwitch.setText(LocalizedStringProvider.getInstance().get(ctx, "startup_image_hint"));
        imageSwitch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        imageSwitch.setTextColor(textColor);
        imageSwitch.setChecked(StartupExecutionHelper.getStartupImageEnable(ctx));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            int[][] states =
                    new int[][] {
                        new int[] {android.R.attr.state_checked},
                        new int[] {-android.R.attr.state_checked}
                    };
            int[] colors = new int[] {switchOnColor, switchOffColor};
            ColorStateList colorStateList = new ColorStateList(states, colors);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                imageSwitch.setThumbTintList(colorStateList);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                imageSwitch.setTrackTintList(colorStateList);
            }
        }
        LinearLayout.LayoutParams switchLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchLp.bottomMargin = DimenUtils.dp(act, 12);
        card.addView(imageSwitch, switchLp);

        final LinearLayout previewContainer = new LinearLayout(act);
        previewContainer.setOrientation(LinearLayout.HORIZONTAL);
        previewContainer.setGravity(Gravity.CENTER);
        previewContainer.setPadding(0, 0, 0, DimenUtils.dp(act, 8));
        previewContainer.setBackground(
                ViewUtils.getRoundBgWithStroke(
                        act, editBgColor, ColorUtils.getDividerColor(ctx), 8, 1));
        previewContainer.setVisibility(
                StartupExecutionHelper.getStartupImageEnable(ctx) ? View.VISIBLE : View.GONE);

        ImageView previewImg = new ImageView(act);
        previewImg.setScaleType(ImageView.ScaleType.FIT_CENTER);
        previewImg.setLayoutParams(
                new LinearLayout.LayoutParams(DimenUtils.dp(act, 80), DimenUtils.dp(act, 80)));
        previewContainer.addView(previewImg);

        String imagePath = StartupExecutionHelper.getStartupImagePath(ctx);
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
                if (bitmap != null) {
                    previewImg.setImageBitmap(bitmap);
                }
            } catch (Exception e) {
            }
        } else {
            previewImg.setBackgroundColor(editBgColor);
        }

        card.addView(previewContainer);

        final TextView durationTitle = new TextView(act);
        durationTitle.setText(
                LocalizedStringProvider.getInstance().get(ctx, "startup_image_duration"));
        durationTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        durationTitle.setTextColor(textColor);
        durationTitle.setVisibility(
                StartupExecutionHelper.getStartupImageEnable(ctx) ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams durationTitleLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        durationTitleLp.topMargin = DimenUtils.dp(act, 8);
        durationTitleLp.bottomMargin = DimenUtils.dp(act, 4);
        card.addView(durationTitle, durationTitleLp);

        final SeekBar durationSeek = new SeekBar(act);
        durationSeek.setMax(10);
        durationSeek.setProgress(StartupExecutionHelper.getStartupImageDuration(ctx));
        durationSeek.setVisibility(
                StartupExecutionHelper.getStartupImageEnable(ctx) ? View.VISIBLE : View.GONE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            durationSeek.setProgressTintList(ColorStateList.valueOf(okBtnBgColor));
            durationSeek.setThumbTintList(ColorStateList.valueOf(okBtnBgColor));
        }
        card.addView(durationSeek);

        final TextView durationHint = new TextView(act);
        durationHint.setText(
                String.format(
                        LocalizedStringProvider.getInstance()
                                .get(ctx, "startup_image_duration_hint"),
                        StartupExecutionHelper.getStartupImageDuration(ctx)));
        durationHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        durationHint.setTextColor(hintColor);
        durationHint.setGravity(Gravity.CENTER);
        durationHint.setVisibility(
                StartupExecutionHelper.getStartupImageEnable(ctx) ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams durationHintLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        durationHintLp.topMargin = DimenUtils.dp(act, 4);
        durationHintLp.bottomMargin = DimenUtils.dp(act, 12);
        card.addView(durationHint, durationHintLp);

        final TextView borderColorTitle = new TextView(act);
        borderColorTitle.setText(
                LocalizedStringProvider.getInstance().get(ctx, "startup_image_border_color"));
        borderColorTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        borderColorTitle.setTextColor(textColor);
        borderColorTitle.setVisibility(
                StartupExecutionHelper.getStartupImageEnable(ctx) ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams borderColorTitleLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        borderColorTitleLp.topMargin = DimenUtils.dp(act, 8);
        borderColorTitleLp.bottomMargin = DimenUtils.dp(act, 4);
        card.addView(borderColorTitle, borderColorTitleLp);

        final EditText borderColorEdit = new EditText(act);
        borderColorEdit.setHint("#RRGGBB");
        borderColorEdit.setText(
                ColorUtils.colorToRgbString(
                        StartupExecutionHelper.getStartupImageBorderColor(ctx)));
        borderColorEdit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        borderColorEdit.setTextColor(textColor);
        borderColorEdit.setHintTextColor(hintColor);
        borderColorEdit.setBackground(
                ViewUtils.getRoundBgWithStroke(
                        act, editBgColor, ColorUtils.getDividerColor(ctx), 4, 1));
        borderColorEdit.setPadding(
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8));
        borderColorEdit.setVisibility(
                StartupExecutionHelper.getStartupImageEnable(ctx) ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams borderColorEditLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        borderColorEditLp.bottomMargin = DimenUtils.dp(act, 4);
        card.addView(borderColorEdit, borderColorEditLp);

        final TextView borderColorHint = new TextView(act);
        borderColorHint.setText(
                LocalizedStringProvider.getInstance().get(ctx, "startup_image_border_color_hint"));
        borderColorHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        borderColorHint.setTextColor(hintColor);
        borderColorHint.setVisibility(
                StartupExecutionHelper.getStartupImageEnable(ctx) ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams borderColorHintLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        borderColorHintLp.topMargin = DimenUtils.dp(act, 4);
        borderColorHintLp.bottomMargin = DimenUtils.dp(act, 8);
        card.addView(borderColorHint, borderColorHintLp);

        final LinearLayout forceStretchContainer = new LinearLayout(act);
        forceStretchContainer.setOrientation(LinearLayout.HORIZONTAL);
        forceStretchContainer.setGravity(Gravity.CENTER_VERTICAL);
        forceStretchContainer.setVisibility(
                StartupExecutionHelper.getStartupImageEnable(ctx) ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams forceStretchContainerLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        forceStretchContainerLp.topMargin = DimenUtils.dp(act, 4);
        forceStretchContainerLp.bottomMargin = DimenUtils.dp(act, 12);
        card.addView(forceStretchContainer, forceStretchContainerLp);

        final Switch forceStretchSwitch = new Switch(act);
        forceStretchSwitch.setText(
                LocalizedStringProvider.getInstance().get(ctx, "startup_image_force_stretch"));
        forceStretchSwitch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        forceStretchSwitch.setTextColor(textColor);
        forceStretchSwitch.setChecked(StartupExecutionHelper.getStartupImageForceStretch(ctx));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            int[][] states =
                    new int[][] {
                        new int[] {android.R.attr.state_checked},
                        new int[] {-android.R.attr.state_checked}
                    };
            int[] colors = new int[] {switchOnColor, switchOffColor};
            ColorStateList colorStateList = new ColorStateList(states, colors);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                forceStretchSwitch.setThumbTintList(colorStateList);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                forceStretchSwitch.setTrackTintList(colorStateList);
            }
        }
        forceStretchContainer.addView(forceStretchSwitch);

        TextView forceStretchHint = new TextView(act);
        forceStretchHint.setText(
                LocalizedStringProvider.getInstance().get(ctx, "startup_image_force_stretch_hint"));
        forceStretchHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        forceStretchHint.setTextColor(hintColor);
        forceStretchHint.setPadding(DimenUtils.dp(act, 8), 0, 0, 0);
        forceStretchContainer.addView(forceStretchHint);

        final Button pickBtn = new Button(act);
        ViewUtils.applyClickAnim(pickBtn);
        pickBtn.setText(LocalizedStringProvider.getInstance().get(ctx, "startup_image_pick_btn"));
        pickBtn.setTextColor(okBtnTextColor);
        pickBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        pickBtn.setBackground(ViewUtils.getRoundBg(act, okBtnBgColor, 8));
        pickBtn.setVisibility(
                StartupExecutionHelper.getStartupImageEnable(ctx) ? View.VISIBLE : View.GONE);
        card.addView(pickBtn);

        imageSwitch.setOnCheckedChangeListener(
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        StartupExecutionHelper.setStartupImageEnable(ctx, isChecked);
                        int visibility = isChecked ? View.VISIBLE : View.GONE;
                        previewContainer.setVisibility(visibility);
                        durationTitle.setVisibility(visibility);
                        durationSeek.setVisibility(visibility);
                        durationHint.setVisibility(visibility);
                        borderColorTitle.setVisibility(visibility);
                        borderColorEdit.setVisibility(visibility);
                        borderColorHint.setVisibility(visibility);
                        forceStretchContainer.setVisibility(visibility);
                        pickBtn.setVisibility(visibility);
                    }
                });

        durationSeek.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        if (fromUser) {
                            if (progress < 1) progress = 1;
                            StartupExecutionHelper.setStartupImageDuration(ctx, progress);
                            durationHint.setText(
                                    String.format(
                                            LocalizedStringProvider.getInstance()
                                                    .get(ctx, "startup_image_duration_hint"),
                                            progress));
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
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
                                                .get(ctx, "startup_image_pick_title")),
                                0x3001);
                    }
                });

        borderColorEdit.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable s) {
                        String rgbStr = s.toString();
                        int rgbColor = parseBorderColor(rgbStr);
                        StartupExecutionHelper.setStartupImageBorderColor(ctx, rgbColor);
                    }
                });

        forceStretchSwitch.setOnCheckedChangeListener(
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        StartupExecutionHelper.setStartupImageForceStretch(ctx, isChecked);
                    }
                });

        return card;
    }

    private static LinearLayout createStartupMusicCard(
            final Hook hook,
            final Activity act,
            final Context ctx,
            int bgColor,
            int textColor,
            int hintColor,
            int itemBgColor,
            int editBgColor,
            int dividerColor,
            int switchOnColor,
            int switchOffColor,
            final int okBtnBgColor,
            final int okBtnTextColor) {
        LinearLayout card = new LinearLayout(act);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16));

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(itemBgColor);
        cardBg.setCornerRadius(DimenUtils.dp(act, 12));
        cardBg.setStroke(DimenUtils.dp(act, 1), dividerColor);
        card.setBackground(cardBg);

        TextView cardTitle = new TextView(act);
        cardTitle.setText(LocalizedStringProvider.getInstance().get(ctx, "startup_music_title"));
        cardTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        cardTitle.setTypeface(null, Typeface.BOLD);
        cardTitle.setTextColor(textColor);
        LinearLayout.LayoutParams cardTitleLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardTitleLp.bottomMargin = DimenUtils.dp(act, 8);
        card.addView(cardTitle, cardTitleLp);

        final Switch musicSwitch = new Switch(act);
        musicSwitch.setText(LocalizedStringProvider.getInstance().get(ctx, "startup_music_hint"));
        musicSwitch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        musicSwitch.setTextColor(textColor);
        musicSwitch.setChecked(StartupExecutionHelper.getStartupMusicEnable(ctx));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            int[][] states =
                    new int[][] {
                        new int[] {android.R.attr.state_checked},
                        new int[] {-android.R.attr.state_checked}
                    };
            int[] colors = new int[] {switchOnColor, switchOffColor};
            ColorStateList colorStateList = new ColorStateList(states, colors);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                musicSwitch.setThumbTintList(colorStateList);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                musicSwitch.setTrackTintList(colorStateList);
            }
        }
        LinearLayout.LayoutParams switchLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchLp.bottomMargin = DimenUtils.dp(act, 12);
        card.addView(musicSwitch, switchLp);

        final LinearLayout previewContainer = new LinearLayout(act);
        previewContainer.setOrientation(LinearLayout.HORIZONTAL);
        previewContainer.setGravity(Gravity.CENTER);
        previewContainer.setPadding(
                DimenUtils.dp(act, 12),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 12),
                DimenUtils.dp(act, 8));
        previewContainer.setBackground(
                ViewUtils.getRoundBgWithStroke(
                        act, editBgColor, ColorUtils.getDividerColor(ctx), 8, 1));
        previewContainer.setVisibility(
                StartupExecutionHelper.getStartupMusicEnable(ctx) ? View.VISIBLE : View.GONE);

        TextView previewText = new TextView(act);
        previewText.setText(
                LocalizedStringProvider.getInstance().get(ctx, "startup_music_preview"));
        previewText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        previewText.setTextColor(hintColor);
        previewContainer.addView(previewText);

        LinearLayout.LayoutParams previewLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        previewLp.bottomMargin = DimenUtils.dp(act, 12);
        card.addView(previewContainer, previewLp);

        final Button pickBtn = new Button(act);
        ViewUtils.applyClickAnim(pickBtn);
        pickBtn.setText(LocalizedStringProvider.getInstance().get(ctx, "startup_music_pick_btn"));
        pickBtn.setTextColor(okBtnTextColor);
        pickBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        pickBtn.setBackground(ViewUtils.getRoundBg(act, okBtnBgColor, 8));
        pickBtn.setVisibility(
                StartupExecutionHelper.getStartupMusicEnable(ctx) ? View.VISIBLE : View.GONE);
        card.addView(pickBtn);

        musicSwitch.setOnCheckedChangeListener(
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        StartupExecutionHelper.setStartupMusicEnable(ctx, isChecked);
                        int visibility = isChecked ? View.VISIBLE : View.GONE;
                        previewContainer.setVisibility(visibility);
                        pickBtn.setVisibility(visibility);
                    }
                });

        previewContainer.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        String musicPath = StartupExecutionHelper.getStartupMusicPath(ctx);
                        if (musicPath != null && !musicPath.isEmpty()) {
                            try {
                                final MediaPlayer previewPlayer = new MediaPlayer();
                                previewPlayer.setDataSource(musicPath);
                                previewPlayer.setAudioStreamType(AudioManager.STREAM_MUSIC);
                                previewPlayer.prepare();
                                previewPlayer.start();
                                previewPlayer.setOnCompletionListener(
                                        new MediaPlayer.OnCompletionListener() {
                                            @Override
                                            public void onCompletion(MediaPlayer mp) {
                                                previewPlayer.release();
                                            }
                                        });
                            } catch (Exception e) {
                                ToastUtils.showToast(
                                        ctx,
                                        LocalizedStringProvider.getInstance()
                                                .get(ctx, "play_failed"));
                            }
                        }
                    }
                });

        pickBtn.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        Intent i = new Intent(Intent.ACTION_GET_CONTENT);
                        i.setType("audio/*");
                        i.addCategory(Intent.CATEGORY_OPENABLE);
                        act.startActivityForResult(
                                Intent.createChooser(
                                        i,
                                        LocalizedStringProvider.getInstance()
                                                .get(ctx, "startup_music_pick_title")),
                                0x3002);
                    }
                });

        return card;
    }

    private static LinearLayout createStartupHintCard(
            final Hook hook,
            final Activity act,
            final Context ctx,
            int bgColor,
            int textColor,
            int hintColor,
            int itemBgColor,
            int editBgColor,
            int dividerColor,
            int switchOnColor,
            int switchOffColor) {
        LinearLayout card = new LinearLayout(act);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16),
                DimenUtils.dp(act, 16));

        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(itemBgColor);
        cardBg.setCornerRadius(DimenUtils.dp(act, 12));
        cardBg.setStroke(DimenUtils.dp(act, 1), dividerColor);
        card.setBackground(cardBg);

        TextView cardTitle = new TextView(act);
        cardTitle.setText(LocalizedStringProvider.getInstance().get(ctx, "startup_hint_title"));
        cardTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        cardTitle.setTypeface(null, Typeface.BOLD);
        cardTitle.setTextColor(textColor);
        LinearLayout.LayoutParams cardTitleLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardTitleLp.bottomMargin = DimenUtils.dp(act, 8);
        card.addView(cardTitle, cardTitleLp);

        final Switch hintSwitch = new Switch(act);
        hintSwitch.setText(LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hint"));
        hintSwitch.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        hintSwitch.setTextColor(textColor);
        hintSwitch.setChecked(StartupExecutionHelper.getStartupHintEnable(ctx));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            int[][] states =
                    new int[][] {
                        new int[] {android.R.attr.state_checked},
                        new int[] {-android.R.attr.state_checked}
                    };
            int[] colors = new int[] {switchOnColor, switchOffColor};
            ColorStateList colorStateList = new ColorStateList(states, colors);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                hintSwitch.setThumbTintList(colorStateList);
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                hintSwitch.setTrackTintList(colorStateList);
            }
        }
        LinearLayout.LayoutParams switchLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        switchLp.bottomMargin = DimenUtils.dp(act, 12);
        card.addView(hintSwitch, switchLp);

        final TextView typeLabel = new TextView(act);
        typeLabel.setText(LocalizedStringProvider.getInstance().get(ctx, "startup_hint_type"));
        typeLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        typeLabel.setTextColor(textColor);
        typeLabel.setVisibility(
                StartupExecutionHelper.getStartupHintEnable(ctx) ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams typeLabelLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        typeLabelLp.bottomMargin = DimenUtils.dp(act, 4);
        card.addView(typeLabel, typeLabelLp);

        final TextView typeSelector = new TextView(act);
        final int savedType = StartupExecutionHelper.getStartupHintType(ctx);
        final String[] typeItems = {
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_type_custom"),
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_type_hitokoto")
        };
        typeSelector.setText(typeItems[savedType]);
        typeSelector.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        typeSelector.setPadding(
                DimenUtils.dp(act, 12),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 12),
                DimenUtils.dp(act, 8));
        GradientDrawable selectorBg = new GradientDrawable();
        selectorBg.setColor(editBgColor);
        selectorBg.setCornerRadius(DimenUtils.dp(act, 8));
        selectorBg.setStroke(DimenUtils.dp(act, 1), dividerColor);
        typeSelector.setBackground(selectorBg);
        typeSelector.setTextColor(textColor);
        typeSelector.setVisibility(
                StartupExecutionHelper.getStartupHintEnable(ctx) ? View.VISIBLE : View.GONE);
        LinearLayout.LayoutParams typeLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        typeLp.bottomMargin = DimenUtils.dp(act, 12);
        card.addView(typeSelector, typeLp);

        final LinearLayout customTextContainer = new LinearLayout(act);
        customTextContainer.setOrientation(LinearLayout.VERTICAL);
        customTextContainer.setVisibility(savedType == 0 ? View.VISIBLE : View.GONE);

        TextView customTextLabel = new TextView(act);
        customTextLabel.setText(
                LocalizedStringProvider.getInstance().get(ctx, "startup_hint_custom_text"));
        customTextLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        customTextLabel.setTextColor(textColor);
        LinearLayout.LayoutParams customTextLabelLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        customTextLabelLp.bottomMargin = DimenUtils.dp(act, 4);
        customTextContainer.addView(customTextLabel, customTextLabelLp);

        EditText customTextEdit = new EditText(act);
        customTextEdit.setHint(
                LocalizedStringProvider.getInstance().get(ctx, "startup_hint_custom_text_hint"));
        customTextEdit.setText(StartupExecutionHelper.getStartupHintCustomText(ctx));
        customTextEdit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        customTextEdit.setTextColor(textColor);
        customTextEdit.setHintTextColor(hintColor);
        customTextEdit.setBackground(
                ViewUtils.getRoundBgWithStroke(
                        act, editBgColor, ColorUtils.getDividerColor(ctx), 4, 1));
        customTextEdit.setPadding(
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8));
        LinearLayout.LayoutParams customEditLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        customEditLp.bottomMargin = DimenUtils.dp(act, 12);
        customTextContainer.addView(customTextEdit, customEditLp);

        card.addView(customTextContainer);

        final LinearLayout hitokotoContainer = new LinearLayout(act);
        hitokotoContainer.setOrientation(LinearLayout.VERTICAL);
        hitokotoContainer.setVisibility(savedType == 1 ? View.VISIBLE : View.GONE);

        TextView apiLabel = new TextView(act);
        apiLabel.setText(
                LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_api"));
        apiLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        apiLabel.setTextColor(textColor);
        LinearLayout.LayoutParams apiLabelLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        apiLabelLp.bottomMargin = DimenUtils.dp(act, 4);
        hitokotoContainer.addView(apiLabel, apiLabelLp);

        EditText apiEdit = new EditText(act);
        apiEdit.setHint(
                LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_api_hint"));
        apiEdit.setText(StartupExecutionHelper.getStartupHintHitokotoApi(ctx));
        apiEdit.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        apiEdit.setTextColor(textColor);
        apiEdit.setHintTextColor(hintColor);
        apiEdit.setBackground(
                ViewUtils.getRoundBgWithStroke(
                        act, editBgColor, ColorUtils.getDividerColor(ctx), 4, 1));
        apiEdit.setPadding(
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8));
        LinearLayout.LayoutParams apiEditLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        apiEditLp.bottomMargin = DimenUtils.dp(act, 12);
        hitokotoContainer.addView(apiEdit, apiEditLp);

        TextView hitokotoTypeLabel = new TextView(act);
        hitokotoTypeLabel.setText(
                LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_type"));
        hitokotoTypeLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        hitokotoTypeLabel.setTextColor(textColor);
        LinearLayout.LayoutParams hitokotoTypeLabelLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hitokotoTypeLabelLp.bottomMargin = DimenUtils.dp(act, 4);
        hitokotoContainer.addView(hitokotoTypeLabel, hitokotoTypeLabelLp);

        TextView hitokotoTypeHint = new TextView(act);
        hitokotoTypeHint.setText(
                LocalizedStringProvider.getInstance()
                        .get(ctx, "startup_hint_hitokoto_select_hint"));
        hitokotoTypeHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        hitokotoTypeHint.setTextColor(hintColor);
        LinearLayout.LayoutParams hitokotoTypeHintLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hitokotoTypeHintLp.bottomMargin = DimenUtils.dp(act, 8);
        hitokotoContainer.addView(hitokotoTypeHint, hitokotoTypeHintLp);

        LinearLayout checkboxContainer = new LinearLayout(act);
        checkboxContainer.setOrientation(LinearLayout.VERTICAL);
        checkboxContainer.setPadding(
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 8));
        GradientDrawable checkboxBg = new GradientDrawable();
        checkboxBg.setColor(editBgColor);
        checkboxBg.setCornerRadius(DimenUtils.dp(act, 8));
        checkboxContainer.setBackground(checkboxBg);
        hitokotoContainer.addView(checkboxContainer);

        final String[] hitokotoTypeItems = {
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_type_anime"),
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_type_comic"),
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_type_game"),
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_type_literature"),
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_type_original"),
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_type_internet"),
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_type_other"),
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_type_movie"),
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_type_poetry"),
            LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_type_philosophy")
        };
        final String[] hitokotoTypeValues = {"a", "b", "c", "d", "e", "f", "g", "h", "i", "k"};

        String savedTypes = StartupExecutionHelper.getStartupHintHitokotoTypes(ctx);
        final boolean[] typeChecked = new boolean[hitokotoTypeValues.length];
        if (savedTypes != null && !savedTypes.isEmpty()) {
            String[] savedTypeArray = savedTypes.split(",");
            for (String typeStr : savedTypeArray) {
                for (int i = 0; i < hitokotoTypeValues.length; i++) {
                    if (hitokotoTypeValues[i].equals(typeStr.trim())) {
                        typeChecked[i] = true;
                        break;
                    }
                }
            }
        } else {
            typeChecked[0] = true;
        }

        for (int i = 0; i < hitokotoTypeValues.length; i++) {
            final int index = i;
            CheckBox cb = new CheckBox(act);
            cb.setText(hitokotoTypeItems[i]);
            cb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
            cb.setTextColor(textColor);
            cb.setChecked(typeChecked[i]);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                int[][] states =
                        new int[][] {
                            new int[] {android.R.attr.state_checked},
                            new int[] {-android.R.attr.state_checked}
                        };
                int[] colors = new int[] {switchOnColor, switchOffColor};
                ColorStateList colorStateList = new ColorStateList(states, colors);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    cb.setButtonTintList(colorStateList);
                }
            }
            cb.setOnCheckedChangeListener(
                    new CompoundButton.OnCheckedChangeListener() {
                        @Override
                        public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                            typeChecked[index] = isChecked;
                            StringBuilder selectedTypes = new StringBuilder();
                            for (int j = 0; j < hitokotoTypeValues.length; j++) {
                                if (typeChecked[j]) {
                                    if (selectedTypes.length() > 0) {
                                        selectedTypes.append(",");
                                    }
                                    selectedTypes.append(hitokotoTypeValues[j]);
                                }
                            }
                            StartupExecutionHelper.setStartupHintHitokotoTypes(
                                    ctx, selectedTypes.toString());
                        }
                    });
            checkboxContainer.addView(cb);
        }

        TextView lengthTitle = new TextView(act);
        lengthTitle.setText(
                LocalizedStringProvider.getInstance()
                        .get(ctx, "startup_hint_hitokoto_length_title"));
        lengthTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        lengthTitle.setTextColor(textColor);
        lengthTitle.setTypeface(null, Typeface.BOLD);
        lengthTitle.setPadding(0, DimenUtils.dp(act, 12), 0, 0);
        hitokotoContainer.addView(lengthTitle);

        TextView minLengthLabel = new TextView(act);
        minLengthLabel.setText(
                LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_min_length"));
        minLengthLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        minLengthLabel.setTextColor(textColor);
        LinearLayout.LayoutParams minLengthLabelLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        minLengthLabelLp.bottomMargin = DimenUtils.dp(act, 4);
        hitokotoContainer.addView(minLengthLabel, minLengthLabelLp);

        final TextView minLengthValue = new TextView(act);
        minLengthValue.setText(String.valueOf(StartupExecutionHelper.getStartupHintMinLength(ctx)));
        minLengthValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        minLengthValue.setTextColor(textColor);
        minLengthValue.setPadding(
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 4),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 4));
        GradientDrawable minLengthBg = new GradientDrawable();
        minLengthBg.setColor(editBgColor);
        minLengthBg.setCornerRadius(DimenUtils.dp(act, 6));
        minLengthValue.setBackground(minLengthBg);
        hitokotoContainer.addView(minLengthValue);

        SeekBar minLengthSeek = new SeekBar(act);
        minLengthSeek.setMax(50);
        minLengthSeek.setProgress(StartupExecutionHelper.getStartupHintMinLength(ctx));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            minLengthSeek.setProgressTintList(ColorStateList.valueOf(switchOnColor));
            minLengthSeek.setThumbTintList(ColorStateList.valueOf(switchOnColor));
        }
        hitokotoContainer.addView(minLengthSeek);

        LinearLayout.LayoutParams minLengthSeekLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        minLengthSeekLp.bottomMargin = DimenUtils.dp(act, 12);
        minLengthSeek.setLayoutParams(minLengthSeekLp);

        TextView maxLengthLabel = new TextView(act);
        maxLengthLabel.setText(
                LocalizedStringProvider.getInstance().get(ctx, "startup_hint_hitokoto_max_length"));
        maxLengthLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        maxLengthLabel.setTextColor(textColor);
        LinearLayout.LayoutParams maxLengthLabelLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        maxLengthLabelLp.bottomMargin = DimenUtils.dp(act, 4);
        hitokotoContainer.addView(maxLengthLabel, maxLengthLabelLp);

        final TextView maxLengthValue = new TextView(act);
        maxLengthValue.setText(String.valueOf(StartupExecutionHelper.getStartupHintMaxLength(ctx)));
        maxLengthValue.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        maxLengthValue.setTextColor(textColor);
        maxLengthValue.setPadding(
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 4),
                DimenUtils.dp(act, 8),
                DimenUtils.dp(act, 4));
        GradientDrawable maxLengthBg = new GradientDrawable();
        maxLengthBg.setColor(editBgColor);
        maxLengthBg.setCornerRadius(DimenUtils.dp(act, 6));
        maxLengthValue.setBackground(maxLengthBg);
        hitokotoContainer.addView(maxLengthValue);

        SeekBar maxLengthSeek = new SeekBar(act);
        maxLengthSeek.setMax(100);
        maxLengthSeek.setProgress(StartupExecutionHelper.getStartupHintMaxLength(ctx));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            maxLengthSeek.setProgressTintList(ColorStateList.valueOf(switchOnColor));
            maxLengthSeek.setThumbTintList(ColorStateList.valueOf(switchOnColor));
        }
        hitokotoContainer.addView(maxLengthSeek);

        minLengthSeek.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        if (fromUser) {
                            minLengthValue.setText(String.valueOf(progress));
                            StartupExecutionHelper.setStartupHintMinLength(ctx, progress);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                });

        maxLengthSeek.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                        if (fromUser) {
                            maxLengthValue.setText(String.valueOf(progress));
                            StartupExecutionHelper.setStartupHintMaxLength(ctx, progress);
                        }
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                });

        card.addView(hitokotoContainer);

        hintSwitch.setOnCheckedChangeListener(
                new CompoundButton.OnCheckedChangeListener() {
                    @Override
                    public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                        StartupExecutionHelper.setStartupHintEnable(ctx, isChecked);
                        int visibility = isChecked ? View.VISIBLE : View.GONE;
                        typeLabel.setVisibility(visibility);
                        typeSelector.setVisibility(visibility);
                        customTextContainer.setVisibility(savedType == 0 ? visibility : View.GONE);
                        hitokotoContainer.setVisibility(savedType == 1 ? visibility : View.GONE);
                    }
                });

        typeSelector.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        hook.showMonetBasePopup(
                                ctx,
                                typeSelector,
                                typeItems,
                                new Hook.SourceSelectedCallback() {
                                    @Override
                                    public void onSelected(int pos) {
                                        typeSelector.setText(typeItems[pos]);
                                        StartupExecutionHelper.setStartupHintType(ctx, pos);
                                        if (pos == 0) {
                                            customTextContainer.setVisibility(View.VISIBLE);
                                            hitokotoContainer.setVisibility(View.GONE);
                                        } else {
                                            customTextContainer.setVisibility(View.GONE);
                                            hitokotoContainer.setVisibility(View.VISIBLE);
                                        }
                                    }
                                });
                    }
                });

        customTextEdit.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable s) {
                        StartupExecutionHelper.setStartupHintCustomText(ctx, s.toString());
                    }
                });

        apiEdit.addTextChangedListener(
                new TextWatcher() {
                    @Override
                    public void beforeTextChanged(
                            CharSequence s, int start, int count, int after) {}

                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {}

                    @Override
                    public void afterTextChanged(Editable s) {
                        StartupExecutionHelper.setStartupHintHitokotoApi(ctx, s.toString());
                    }
                });

        return card;
    }

    private static int parseBorderColor(String rgbStr) {
        if (rgbStr == null || rgbStr.trim().isEmpty()) {
            return 0xFF000000;
        }

        String colorStr = rgbStr.trim();
        if (!colorStr.startsWith("#")) {
            colorStr = "#" + colorStr;
        }

        try {
            if (colorStr.length() == 7) {
                int color = Color.parseColor(colorStr);
                return color | 0xFF000000;
            }
        } catch (Exception e) {
        }
        return 0xFF000000;
    }
}
