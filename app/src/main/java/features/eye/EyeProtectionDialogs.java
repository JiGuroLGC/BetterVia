package features.eye;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.text.*;
import android.util.DisplayMetrics;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;

import i18n.LocalizedStringProvider;

import utils.ColorUtils;
import utils.DimenUtils;
import utils.ViewUtils;

import xposed.Hook;

public final class EyeProtectionDialogs {

    private EyeProtectionDialogs() {}

    public static void showEyeProtectionConfigDialog(final Context ctx) {
        final Activity act = Hook.getActivityFrom(ctx);
        if (act == null) return;

        act.runOnUiThread(
                new Runnable() {
                    @Override
                    public void run() {
                        if (act.isFinishing() || act.isDestroyed()) return;

                        final int savedTemperature =
                                Hook.getPrefInt(ctx, Hook.KEY_EYE_TEMPERATURE, 50);
                        final int savedTexture = Hook.getPrefInt(ctx, Hook.KEY_EYE_TEXTURE, 0);

                        final int bgColor = ColorUtils.getBgColor(ctx);
                        final int textColor = ColorUtils.getTextColor(ctx);
                        final int hintColor = ColorUtils.getHintColor(ctx);
                        final int okBtnBgColor = ColorUtils.getOkBtnBgColor(ctx);
                        final int okBtnTextColor = ColorUtils.getOkBtnTextColor(ctx);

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
                                        .get(ctx, "eye_protection_config_dialog_title"));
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
                                        .get(ctx, "eye_protection_config_subtitle"));
                        subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        subtitle.setTextColor(hintColor);
                        subtitle.setGravity(Gravity.CENTER);

                        LinearLayout.LayoutParams subtitleLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        subtitleLp.bottomMargin = DimenUtils.dp(act, 16);
                        root.addView(subtitle, subtitleLp);

                        final SeekBar[] tempSeekBarRef = new SeekBar[1];
                        final SeekBar[] textureSeekBarRef = new SeekBar[1];
                        final View[] previewOverlayRef = new View[1];

                        LinearLayout previewContainer = new LinearLayout(act);
                        previewContainer.setOrientation(LinearLayout.VERTICAL);
                        previewContainer.setPadding(0, 0, 0, DimenUtils.dp(act, 16));
                        previewContainer.setBackgroundColor(bgColor);

                        TextView previewTitle = new TextView(act);
                        previewTitle.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "eye_protection_preview_title"));
                        previewTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        previewTitle.setTextColor(textColor);
                        previewTitle.setTypeface(null, Typeface.BOLD);
                        previewContainer.addView(previewTitle);

                        FrameLayout previewContent = new FrameLayout(act);
                        previewContent.setLayoutParams(
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        DimenUtils.dp(act, 80)));
                        previewContent.setBackgroundColor(Color.WHITE);
                        previewContent.setPadding(
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 12),
                                DimenUtils.dp(act, 12));

                        GradientDrawable previewBg = new GradientDrawable();
                        previewBg.setColor(ColorUtils.getBgColor(ctx));
                        previewBg.setStroke(DimenUtils.dp(act, 1), ColorUtils.getDividerColor(ctx));
                        previewBg.setCornerRadius(DimenUtils.dp(act, 8));
                        previewContent.setBackground(previewBg);

                        TextView sampleText = new TextView(act);
                        sampleText.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "eye_protection_sample_text"));
                        sampleText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
                        sampleText.setTextColor(ColorUtils.getTextColor(ctx));

                        FrameLayout.LayoutParams textLp =
                                new FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.WRAP_CONTENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        textLp.gravity = Gravity.CENTER;
                        previewContent.addView(sampleText, textLp);

                        final View previewOverlay =
                                new View(act) {
                                    @Override
                                    protected void onDraw(Canvas canvas) {
                                        super.onDraw(canvas);
                                        if (tempSeekBarRef[0] != null) {
                                            canvas.drawColor(
                                                    EyeProtectionManager.calculateTemperatureColor(
                                                            tempSeekBarRef[0].getProgress()));
                                        }
                                        if (textureSeekBarRef[0] != null
                                                && textureSeekBarRef[0].getProgress() > 0) {
                                            EyeProtectionManager.drawTexturePreview(
                                                    canvas,
                                                    textureSeekBarRef[0].getProgress(),
                                                    getWidth(),
                                                    getHeight());
                                        }
                                    }
                                };
                        previewOverlay.setClickable(false);
                        previewOverlay.setFocusable(false);

                        FrameLayout.LayoutParams overlayLp =
                                new FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT);
                        previewContent.addView(previewOverlay, overlayLp);
                        previewOverlayRef[0] = previewOverlay;

                        previewContainer.addView(previewContent);
                        root.addView(previewContainer);

                        LinearLayout tempContainer = new LinearLayout(act);
                        tempContainer.setOrientation(LinearLayout.VERTICAL);
                        tempContainer.setPadding(0, 0, 0, DimenUtils.dp(act, 16));

                        TextView tempTitle = new TextView(act);
                        tempTitle.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "eye_protection_temperature"));
                        tempTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        tempTitle.setTextColor(textColor);
                        tempTitle.setTypeface(null, Typeface.BOLD);
                        tempContainer.addView(tempTitle);

                        final SeekBar tempSeekBar = new SeekBar(act);
                        tempSeekBar.setMax(100);
                        tempSeekBar.setProgress(savedTemperature);
                        tempSeekBarRef[0] = tempSeekBar;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            tempSeekBar.setProgressTintList(ColorStateList.valueOf(okBtnBgColor));
                            tempSeekBar.setThumbTintList(ColorStateList.valueOf(okBtnBgColor));
                        }

                        tempContainer.addView(
                                tempSeekBar,
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT));

                        LinearLayout tempLabels = new LinearLayout(act);
                        tempLabels.setOrientation(LinearLayout.HORIZONTAL);

                        TextView coldLabel = new TextView(act);
                        coldLabel.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "eye_protection_cold"));
                        coldLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        coldLabel.setTextColor(hintColor);

                        LinearLayout.LayoutParams coldLp =
                                new LinearLayout.LayoutParams(
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                        tempLabels.addView(coldLabel, coldLp);

                        TextView warmLabel = new TextView(act);
                        warmLabel.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "eye_protection_warm"));
                        warmLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        warmLabel.setTextColor(hintColor);
                        warmLabel.setGravity(Gravity.END);

                        LinearLayout.LayoutParams warmLp =
                                new LinearLayout.LayoutParams(
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                        tempLabels.addView(warmLabel, warmLp);

                        tempContainer.addView(
                                tempLabels,
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT));

                        root.addView(tempContainer);

                        LinearLayout textureContainer = new LinearLayout(act);
                        textureContainer.setOrientation(LinearLayout.VERTICAL);
                        textureContainer.setPadding(0, 0, 0, DimenUtils.dp(act, 16));

                        TextView textureTitle = new TextView(act);
                        textureTitle.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "eye_protection_texture"));
                        textureTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        textureTitle.setTextColor(textColor);
                        textureTitle.setTypeface(null, Typeface.BOLD);
                        textureContainer.addView(textureTitle);

                        final SeekBar textureSeekBar = new SeekBar(act);
                        textureSeekBar.setMax(100);
                        textureSeekBar.setProgress(savedTexture);
                        textureSeekBarRef[0] = textureSeekBar;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            textureSeekBar.setProgressTintList(
                                    ColorStateList.valueOf(okBtnBgColor));
                            textureSeekBar.setThumbTintList(ColorStateList.valueOf(okBtnBgColor));
                        }
                        textureContainer.addView(
                                textureSeekBar,
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT));

                        LinearLayout textureLabels = new LinearLayout(act);
                        textureLabels.setOrientation(LinearLayout.HORIZONTAL);

                        TextView smoothLabel = new TextView(act);
                        smoothLabel.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "eye_protection_smooth"));
                        smoothLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        smoothLabel.setTextColor(hintColor);

                        LinearLayout.LayoutParams smoothLp =
                                new LinearLayout.LayoutParams(
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                        textureLabels.addView(smoothLabel, smoothLp);

                        TextView roughLabel = new TextView(act);
                        roughLabel.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "eye_protection_rough"));
                        roughLabel.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        roughLabel.setTextColor(hintColor);
                        roughLabel.setGravity(Gravity.END);

                        LinearLayout.LayoutParams roughLp =
                                new LinearLayout.LayoutParams(
                                        0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
                        textureLabels.addView(roughLabel, roughLp);

                        textureContainer.addView(
                                textureLabels,
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT));

                        root.addView(textureContainer);

                        TextView previewHint = new TextView(act);
                        previewHint.setText(
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "eye_protection_preview_hint"));
                        previewHint.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                        previewHint.setTextColor(hintColor);
                        previewHint.setGravity(Gravity.CENTER);
                        previewHint.setTypeface(null, Typeface.ITALIC);

                        LinearLayout.LayoutParams hintLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        hintLp.topMargin = DimenUtils.dp(act, 8);
                        hintLp.bottomMargin = DimenUtils.dp(act, 16);
                        root.addView(previewHint, hintLp);

                        Button ok = new Button(act);
                        ViewUtils.applyClickAnim(ok);
                        ok.setText(LocalizedStringProvider.getInstance().get(ctx, "dialog_ok"));
                        ok.setTextColor(okBtnTextColor);
                        ok.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
                        ok.setTypeface(null, Typeface.BOLD);

                        GradientDrawable btnBg = new GradientDrawable();
                        btnBg.setColor(okBtnBgColor);
                        btnBg.setCornerRadius(DimenUtils.dp(act, 12));
                        ok.setBackground(btnBg);

                        LinearLayout.LayoutParams okLp =
                                new LinearLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.WRAP_CONTENT);
                        okLp.topMargin = DimenUtils.dp(act, 8);
                        root.addView(ok, okLp);

                        scrollRoot.addView(root);

                        final AlertDialog dialog =
                                new AlertDialog.Builder(act).setView(scrollRoot).create();

                        Window win = dialog.getWindow();
                        if (win != null) {
                            win.setBackgroundDrawableResource(android.R.color.transparent);

                            GradientDrawable round = new GradientDrawable();
                            round.setColor(bgColor);
                            round.setCornerRadius(DimenUtils.dp(act, 24));
                            win.setBackgroundDrawable(round);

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

                        SeekBar.OnSeekBarChangeListener previewListener =
                                new SeekBar.OnSeekBarChangeListener() {
                                    @Override
                                    public void onProgressChanged(
                                            SeekBar seekBar, int progress, boolean fromUser) {
                                        if (fromUser && previewOverlayRef[0] != null) {
                                            previewOverlayRef[0].invalidate();
                                        }
                                    }

                                    @Override
                                    public void onStartTrackingTouch(SeekBar seekBar) {}

                                    @Override
                                    public void onStopTrackingTouch(SeekBar seekBar) {}
                                };

                        tempSeekBar.setOnSeekBarChangeListener(previewListener);
                        textureSeekBar.setOnSeekBarChangeListener(previewListener);

                        ok.setOnClickListener(
                                new View.OnClickListener() {
                                    @Override
                                    public void onClick(View v) {
                                        int newTemperature = tempSeekBar.getProgress();
                                        int newTexture = textureSeekBar.getProgress();

                                        EyeProtectionManager.applyConfig(
                                                ctx, newTemperature, newTexture);

                                        Hook.jiguroMessageWithContext(
                                                ctx,
                                                LocalizedStringProvider.getInstance()
                                                        .get(ctx, "eye_protection_config_saved"));
                                        dialog.dismiss();
                                    }
                                });

                        dialog.show();
                        ViewUtils.animateDialogEntrance(root, act);
                    }
                });
    }
}
