package features.announce;


import android.app.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.*;
import android.text.*;
import android.text.method.*;
import android.text.style.*;
import android.util.*;
import android.view.*;
import android.view.animation.*;
import android.widget.*;

import base.TimeProvider;

import de.robv.android.xposed.*;

import i18n.LocalizedStringProvider;

import org.json.*;

import ui.SettingsUI;

import utils.ColorUtils;
import utils.DimenUtils;
import utils.LogUtils;
import utils.PrefsUtils;

import xposed.Hook;

import java.io.*;
import java.net.*;
import java.text.*;
import java.util.*;

public class AnnouncementManager {

    private static final String KEY_ANNOUNCEMENT_DISMISSED_PREFIX = "announcement_dismissed_";

    private static final String VERCEL_ANNOUNCEMENT_URL =
            "https://raw.196104.xyz/announcement.json";
    private static final String GITHUB_ANNOUNCEMENT_URL =
            "https://raw.githubusercontent.com/JiGuroLGC/CDN/main/announcement.json";

    private Context context;
    private Activity activity;

    private AnnouncementData announcementData;

    public AnnouncementManager(Context ctx) {
        this.context = ctx;
        if (ctx instanceof Activity) {
            this.activity = (Activity) ctx;
        }
    }

    public void checkAndShowAnnouncement() {
        new Thread(
                        new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String networkSource = PrefsUtils.getNetworkSource(context);
                                    String announcementUrl =
                                            networkSource.equals(Hook.NETWORK_SOURCE_VERCEL)
                                                    ? VERCEL_ANNOUNCEMENT_URL
                                                    : GITHUB_ANNOUNCEMENT_URL;

                                    String jsonContent = downloadAnnouncementJson(announcementUrl);
                                    if (jsonContent == null || jsonContent.isEmpty()) {
                                        return;
                                    }

                                    JSONObject json = new JSONObject(jsonContent);
                                    announcementData = AnnouncementData.fromJSON(json);

                                    if (!announcementData.isValid()) {
                                        return;
                                    }

                                    if (isAnnouncementDismissed(context, announcementData.id)) {
                                        return;
                                    }

                                    if (activity != null
                                            && !activity.isFinishing()
                                            && !activity.isDestroyed()) {
                                        activity.runOnUiThread(
                                                new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        showAnnouncement();
                                                    }
                                                });
                                    }
                                } catch (Exception e) {
                                    Log.e("AnnouncementManager", "加载公告失败: " + e.getMessage());
                                }
                            }
                        })
                .start();
    }

    private String downloadAnnouncementJson(String urlString) {
        HttpURLConnection connection = null;
        InputStream inputStream = null;

        try {
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setRequestMethod("GET");

            if (connection.getResponseCode() == HttpURLConnection.HTTP_OK) {
                inputStream = connection.getInputStream();
                BufferedReader reader =
                        new BufferedReader(new InputStreamReader(inputStream, "UTF-8"));
                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();
                return result.toString();
            }
        } catch (Exception e) {
            Log.e("AnnouncementManager", "下载公告JSON失败: " + e.getMessage());
        } finally {
            try {
                if (inputStream != null) inputStream.close();
                if (connection != null) connection.disconnect();
            } catch (Exception e) {
                Log.e("AnnouncementManager", "关闭连接失败: " + e.getMessage());
            }
        }
        return null;
    }

    private void showAnnouncement() {
        if (announcementData == null
                || activity == null
                || activity.isFinishing()
                || activity.isDestroyed()) {
            return;
        }

        switch (announcementData.displayMode) {
            case AnnouncementData.MODE_DIALOG_ONLY:
                showAnnouncementDialog();
                break;
            case AnnouncementData.MODE_TOAST_ONLY:
                showAnnouncementToast();
                break;
            case AnnouncementData.MODE_DIALOG_AND_TOAST:
                showAnnouncementDialog();
                showAnnouncementToast();
                break;
            case AnnouncementData.MODE_CELEBRATION:
                CelebrationDialog.show(activity, context, announcementData);
                break;
        }
    }

    private void showAnnouncementDialog() {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        ScrollView scrollRoot = new ScrollView(activity);
        scrollRoot.setPadding(
                DimenUtils.dp(activity, 16),
                DimenUtils.dp(activity, 16),
                DimenUtils.dp(activity, 16),
                DimenUtils.dp(activity, 16));
        SettingsUI.applyViaScrollStyle(scrollRoot);

        final LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(
                DimenUtils.dp(activity, 24),
                DimenUtils.dp(activity, 24),
                DimenUtils.dp(activity, 24),
                DimenUtils.dp(activity, 24));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(ColorUtils.getBgColor(context));
        bg.setCornerRadius(DimenUtils.dp(activity, 24));
        root.setBackground(bg);

        TextView title = new TextView(activity);
        title.setText("BetterVia");
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        title.setTextColor(ColorUtils.getTitleColor(context));
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.START);
        LinearLayout.LayoutParams titleLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleLp.bottomMargin = DimenUtils.dp(activity, 8);
        root.addView(title, titleLp);

        String dialogTitle = announcementData.getLocalizedDialogTitle(context);
        if (dialogTitle != null && !dialogTitle.isEmpty()) {
            TextView subtitle = new TextView(activity);
            subtitle.setText(dialogTitle);
            subtitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
            subtitle.setTextColor(ColorUtils.getTextColor(context));
            subtitle.setTypeface(null, Typeface.BOLD);
            subtitle.setGravity(Gravity.START);
            LinearLayout.LayoutParams subtitleLp =
                    new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT);
            subtitleLp.bottomMargin = DimenUtils.dp(activity, 16);
            root.addView(subtitle, subtitleLp);
        }

        String dialogSubtitle = announcementData.getLocalizedDialogSubtitle(context);
        TextView contentTitle = new TextView(activity);
        contentTitle.setText(
                dialogSubtitle != null && !dialogSubtitle.isEmpty()
                        ? dialogSubtitle
                        : LocalizedStringProvider.getInstance()
                                .get(context, "announcement_default_title"));
        contentTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        contentTitle.setTextColor(ColorUtils.getHintColor(context));
        contentTitle.setTypeface(null, Typeface.BOLD);
        contentTitle.setGravity(Gravity.START);
        LinearLayout.LayoutParams contentTitleLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        contentTitleLp.bottomMargin = DimenUtils.dp(activity, 8);
        root.addView(contentTitle, contentTitleLp);

        LinearLayout contentContainer = new LinearLayout(activity);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        contentContainer.setPadding(
                DimenUtils.dp(activity, 16),
                DimenUtils.dp(activity, 16),
                DimenUtils.dp(activity, 16),
                DimenUtils.dp(activity, 16));
        GradientDrawable contentBg = new GradientDrawable();
        contentBg.setColor(ColorUtils.getItemBgColor(context));
        contentBg.setCornerRadius(DimenUtils.dp(activity, 12));
        contentContainer.setBackground(contentBg);

        LinearLayout.LayoutParams containerLp =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        containerLp.bottomMargin = DimenUtils.dp(activity, 20);
        root.addView(contentContainer, containerLp);

        String content = announcementData.getLocalizedDialogContent(context);
        if (content != null && !content.isEmpty()) {
            TextView contentTv = new TextView(activity);
            contentTv.setText(formatContentWithLinks(content));
            contentTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            contentTv.setTextColor(ColorUtils.getHintColor(context));
            contentTv.setLineSpacing(DimenUtils.dp(activity, 4), 1.2f);
            contentTv.setGravity(Gravity.START);
            contentTv.setMovementMethod(LinkMovementMethod.getInstance());
            contentContainer.addView(contentTv);
        }

        if (announcementData.hasCheckbox) {
            LinearLayout checkboxLayout = new LinearLayout(activity);
            checkboxLayout.setOrientation(LinearLayout.HORIZONTAL);
            checkboxLayout.setGravity(Gravity.CENTER_VERTICAL);
            checkboxLayout.setPadding(0, 0, 0, DimenUtils.dp(activity, 16));

            final CheckBox checkbox = new CheckBox(activity);
            checkboxLayout.addView(checkbox);

            TextView checkboxText = new TextView(activity);
            checkboxText.setText(announcementData.getLocalizedCheckboxText(context));
            checkboxText.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            checkboxText.setTextColor(ColorUtils.getTextColor(context));
            checkboxText.setPadding(DimenUtils.dp(activity, 8), 0, 0, 0);
            checkboxLayout.addView(checkboxText);

            root.addView(checkboxLayout);
        }

        LinearLayout buttonLayout = new LinearLayout(activity);
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(Gravity.CENTER);

        final AlertDialog[] dialogRef = new AlertDialog[1];

        if (announcementData.hasNegativeButton) {
            Button negativeButton = new Button(activity);
            applyClickAnim(negativeButton);
            negativeButton.setText(announcementData.getLocalizedNegativeButton(context));
            negativeButton.setTextColor(ColorUtils.getTitleColor(context));
            negativeButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            negativeButton.setTypeface(null, Typeface.BOLD);
            GradientDrawable negativeBg = new GradientDrawable();
            negativeBg.setColor(ColorUtils.getBtnBgColor(context));
            negativeBg.setCornerRadius(DimenUtils.dp(activity, 12));
            negativeButton.setBackground(negativeBg);
            negativeButton.setPadding(
                    DimenUtils.dp(activity, 24),
                    DimenUtils.dp(activity, 12),
                    DimenUtils.dp(activity, 24),
                    DimenUtils.dp(activity, 12));

            LinearLayout.LayoutParams negativeLp =
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            negativeLp.rightMargin = DimenUtils.dp(activity, 8);
            buttonLayout.addView(negativeButton, negativeLp);

            negativeButton.setOnClickListener(
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            handleCheckboxIfPresent(root);
                            executeButtonAction(
                                    announcementData.negativeButtonAction,
                                    announcementData.negativeButtonUrl);
                            if (dialogRef[0] != null) {
                                dialogRef[0].dismiss();
                            }
                        }
                    });
        }

        if (announcementData.hasPositiveButton) {
            Button positiveButton = new Button(activity);
            applyClickAnim(positiveButton);
            positiveButton.setText(announcementData.getLocalizedPositiveButton(context));
            positiveButton.setTextColor(ColorUtils.getOkBtnTextColor(context));
            positiveButton.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
            positiveButton.setTypeface(null, Typeface.BOLD);
            GradientDrawable positiveBg = new GradientDrawable();
            positiveBg.setColor(ColorUtils.getOkBtnBgColor(context));
            positiveBg.setCornerRadius(DimenUtils.dp(activity, 12));
            positiveButton.setBackground(positiveBg);
            positiveButton.setPadding(
                    DimenUtils.dp(activity, 24),
                    DimenUtils.dp(activity, 12),
                    DimenUtils.dp(activity, 24),
                    DimenUtils.dp(activity, 12));

            LinearLayout.LayoutParams positiveLp =
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            if (announcementData.hasNegativeButton) {
                positiveLp.leftMargin = DimenUtils.dp(activity, 8);
            }
            buttonLayout.addView(positiveButton, positiveLp);

            positiveButton.setOnClickListener(
                    new View.OnClickListener() {
                        @Override
                        public void onClick(View v) {
                            handleCheckboxIfPresent(root);
                            executeButtonAction(
                                    announcementData.positiveButtonAction,
                                    announcementData.positiveButtonUrl);
                            if (dialogRef[0] != null) {
                                dialogRef[0].dismiss();
                            }
                        }
                    });
        }

        root.addView(buttonLayout);
        scrollRoot.addView(root);

        dialogRef[0] =
                new AlertDialog.Builder(activity).setView(scrollRoot).setCancelable(false).create();
        Window win = dialogRef[0].getWindow();
        if (win != null) {
            win.setBackgroundDrawableResource(android.R.color.transparent);
            GradientDrawable round = new GradientDrawable();
            round.setColor(ColorUtils.getBgColor(context));
            round.setCornerRadius(DimenUtils.dp(activity, 24));
            win.setBackgroundDrawable(round);
            win.setGravity(Gravity.CENTER);
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        dialogRef[0].show();
        animateDialogEntrance(root, activity);
    }

    private void showAnnouncementToast() {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        String toastText = announcementData.getLocalizedToastText(context);
        if (toastText == null || toastText.isEmpty()) {
            return;
        }

        boolean useCustomToast = PrefsUtils.getPrefBoolean(context, "custom_toast", true);

        boolean isLongText = toastText.length() > 20;
        int duration = isLongText ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT;

        if (useCustomToast) {
            Toast customToast = createCustomToast(activity, toastText, duration);
            if (customToast != null) {
                customToast.show();
            }
        } else {
            Toast.makeText(activity, toastText, duration).show();
        }
    }

    private Toast createCustomToast(Context ctx, String msg, int duration) {
        if (ctx == null || msg == null) {
            return null;
        }

        LinearLayout container = new LinearLayout(ctx);
        container.setOrientation(LinearLayout.HORIZONTAL);
        container.setGravity(Gravity.CENTER);

        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xCC1E1E1E);
        bg.setCornerRadius(DimenUtils.dp(ctx, 22));
        container.setBackgroundDrawable(bg);

        int padding = DimenUtils.dp(ctx, 18);
        int verticalPadding = DimenUtils.dp(ctx, 14);
        container.setPadding(padding, verticalPadding, padding, verticalPadding);

        TextView textView = new TextView(ctx);
        textView.setText(msg);
        textView.setTextColor(Color.WHITE);
        textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        textView.setGravity(Gravity.CENTER);
        textView.setMaxWidth(DimenUtils.dp(ctx, 280));

        container.addView(textView);

        Toast toast = new Toast(ctx);
        toast.setView(container);
        toast.setDuration(duration);
        toast.setGravity(Gravity.BOTTOM, 0, DimenUtils.dp(ctx, 122));

        return toast;
    }

    private void handleCheckboxIfPresent(ViewGroup parent) {
        if (!announcementData.hasCheckbox) {
            return;
        }

        for (int i = 0; i < parent.getChildCount(); i++) {
            View child = parent.getChildAt(i);
            if (child instanceof LinearLayout) {
                LinearLayout layout = (LinearLayout) child;
                for (int j = 0; j < layout.getChildCount(); j++) {
                    View subChild = layout.getChildAt(j);
                    if (subChild instanceof CheckBox) {
                        CheckBox checkbox = (CheckBox) subChild;
                        if (checkbox.isChecked()) {
                            markAnnouncementAsDismissed(context, announcementData.id);
                        }
                        return;
                    }
                }
            }
        }
    }

    private void executeButtonAction(int action, String url) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        switch (action) {
            case AnnouncementData.ACTION_NONE:
                break;
            case AnnouncementData.ACTION_OPEN_VIA:
                try {
                    Intent intent = new Intent();
                    intent.setAction(Intent.ACTION_VIEW);
                    intent.setData(Uri.parse("via://"));
                    activity.startActivity(intent);
                } catch (Exception e) {
                    Log.e("AnnouncementManager", "打开Via失败: " + e.getMessage());
                }
                break;
            case AnnouncementData.ACTION_EXIT_VIA:
                activity.finish();
                System.exit(0);
                break;
            case AnnouncementData.ACTION_SHARE:
                try {
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(
                            Intent.EXTRA_TEXT,
                            announcementData.getLocalizedDialogSubtitle(context));
                    activity.startActivity(
                            Intent.createChooser(
                                    shareIntent,
                                    LocalizedStringProvider.getInstance().get(context, "share")));
                } catch (Exception e) {
                    Log.e("AnnouncementManager", "分享失败: " + e.getMessage());
                }
                break;
            case AnnouncementData.ACTION_OPEN_URL:
                if (url != null && !url.isEmpty()) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        activity.startActivity(intent);
                    } catch (Exception e) {
                        Log.e("AnnouncementManager", "打开链接失败: " + e.getMessage());
                    }
                }
                break;
            case AnnouncementData.ACTION_DISMISS:
            default:
                break;
        }
    }

    private SpannableString formatContentWithLinks(String content) {
        SpannableString spannable = new SpannableString(content);

        String urlPattern = "https?://[\\w\\-]+(\\.[\\w\\-]+)+[/#?]?.*";
        java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(urlPattern);
        java.util.regex.Matcher matcher = pattern.matcher(content);

        while (matcher.find()) {
            final String url = matcher.group();
            int start = matcher.start();
            int end = matcher.end();

            spannable.setSpan(
                    new ClickableSpan() {
                        @Override
                        public void onClick(View widget) {
                            try {
                                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                                activity.startActivity(intent);
                            } catch (Exception e) {
                                Log.e("AnnouncementManager", "打开链接失败: " + e.getMessage());
                            }
                        }

                        @Override
                        public void updateDrawState(TextPaint ds) {
                            super.updateDrawState(ds);
                            ds.setColor(ColorUtils.getTitleColor(context));
                            ds.setUnderlineText(true);
                        }
                    },
                    start,
                    end,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }

        return spannable;
    }

    public static void markAnnouncementAsDismissed(Context ctx, String announcementId) {
        if (announcementId == null || announcementId.isEmpty()) {
            return;
        }

        try {
            PrefsUtils.prefs(ctx)
                    .edit()
                    .putBoolean(KEY_ANNOUNCEMENT_DISMISSED_PREFIX + announcementId, true)
                    .apply();
        } catch (Throwable e) {
            Log.e("AnnouncementManager", "标记公告为已关闭失败: " + e.getMessage());
        }
    }

    public static boolean isAnnouncementDismissed(Context ctx, String announcementId) {
        if (announcementId == null || announcementId.isEmpty()) {
            return false;
        }

        try {
            return PrefsUtils.prefs(ctx)
                    .getBoolean(KEY_ANNOUNCEMENT_DISMISSED_PREFIX + announcementId, false);
        } catch (Throwable e) {
            Log.e("AnnouncementManager", "检查公告是否已关闭失败: " + e.getMessage());
            return false;
        }
    }

    private void applyClickAnim(final View v) {
        if (v == null) return;

        v.animate().cancel();

        v.setClickable(true);
        v.setOnTouchListener(
                new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View view, MotionEvent event) {
                        switch (event.getAction()) {
                            case MotionEvent.ACTION_DOWN:
                                v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).start();
                                return false;
                            case MotionEvent.ACTION_UP:
                            case MotionEvent.ACTION_CANCEL:
                                v.animate().scaleX(1f).scaleY(1f).setDuration(80).start();
                                return false;
                        }
                        return false;
                    }
                });
    }

    private void animateDialogEntrance(final ViewGroup root, final Activity act) {
        if (root == null || act == null) return;

        final int childCount = root.getChildCount();
        final int baseDelay = 60;
        int delay = 0;

        if (childCount > 0) {
            final View maybeTitle = root.getChildAt(0);
            maybeTitle.setAlpha(0f);
            maybeTitle.setTranslationY(DimenUtils.dp(act, 6));
            maybeTitle.setScaleX(0.98f);
            maybeTitle.setScaleY(0.98f);
            maybeTitle
                    .animate()
                    .alpha(1f)
                    .translationY(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setStartDelay(delay)
                    .setDuration(320)
                    .setInterpolator(new OvershootInterpolator(1.0f))
                    .start();
            delay += baseDelay;
        }

        for (int i = 1; i < childCount; i++) {
            final View v = root.getChildAt(i);
            if (v == null) continue;
            v.setAlpha(0f);
            v.setTranslationY(DimenUtils.dp(act, 10));
            v.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .setStartDelay(delay)
                    .setDuration(220)
                    .setInterpolator(new DecelerateInterpolator())
                    .start();
            delay += baseDelay;
        }
    }

    private static final String KEY_LAST_ANNOUNCEMENT_CHECK_DATE = "last_announcement_check_date";

    public static void showIfReady(final Context ctx) {
        boolean hasLanguageSelection =
                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_HAS_LANGUAGE_SELECTION, false);
        String savedNetworkSource = PrefsUtils.getPrefString(ctx, Hook.KEY_NETWORK_SOURCE, "");
        boolean hasValidNetworkSource = PrefsUtils.isValidNetworkSource(savedNetworkSource);
        boolean hasUserAgreement =
                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_HAS_USER_AGREEMENT, false);
        boolean hasVersionSelection =
                PrefsUtils.getPrefBoolean(ctx, "has_version_selection", false);

        if (hasLanguageSelection
                && hasValidNetworkSource
                && hasUserAgreement
                && hasVersionSelection) {
            if (!isAnnouncementCheckDueToday(ctx)) {
                return;
            }
            Activity activity =
                    Hook.getStaticContext() != null
                            ? (Activity) Hook.getStaticContext()
                            : Hook.getCurrentActivity();
            if (activity != null && !activity.isFinishing() && !activity.isDestroyed()) {
                AnnouncementManager announcementManager = new AnnouncementManager(activity);
                announcementManager.checkAndShowAnnouncement();
            }
        } else {
            LogUtils.log("[BetterVia] 用户未完成初始设置，暂不显示公告");
        }
    }

    static boolean isAnnouncementCheckDueToday(final Context ctx) {
        try {
            String today =
                    new SimpleDateFormat("yyyyMMdd", Locale.US)
                            .format(new Date(TimeProvider.now()));
            String lastCheckDate =
                    PrefsUtils.getPrefString(ctx, KEY_LAST_ANNOUNCEMENT_CHECK_DATE, "");
            if (today.equals(lastCheckDate)) {
                return false;
            }
            PrefsUtils.putPrefString(ctx, KEY_LAST_ANNOUNCEMENT_CHECK_DATE, today);
            return true;
        } catch (Exception e) {
            return true;
        }
    }
}
