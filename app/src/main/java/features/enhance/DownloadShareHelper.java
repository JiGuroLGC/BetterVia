package features.enhance;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;

import i18n.LocalizedStringProvider;

import mapping.ViaClassMapping;

import utils.DimenUtils;
import utils.ViewUtils;

import xposed.Hook;

import java.util.ArrayList;
import java.util.List;

public final class DownloadShareHelper {

    private XC_MethodHook.Unhook downloadDialogShareHook = null;
    private XC_MethodHook.Unhook downloadDialogCreateHook = null;
    private boolean downloadDialogShareEnabled = false;

    public void set(Context ctx, ClassLoader cl, boolean on) {
        if (on) {
            if (downloadDialogShareHook == null) {
                addShareButtonToDownloadDialog(ctx, cl);
                downloadDialogShareEnabled = true;
                Hook.bvLog("[BetterVia] 下载对话框分享按钮已启用");
            }
        } else {
            if (downloadDialogShareHook != null) {
                downloadDialogShareHook.unhook();
                downloadDialogShareHook = null;
            }
            if (downloadDialogCreateHook != null) {
                downloadDialogCreateHook.unhook();
                downloadDialogCreateHook = null;
                Hook.bvLog("[BetterVia] 下载对话框分享按钮已停用");
            }
            downloadDialogShareEnabled = false;
        }
        Hook.putPrefBoolean(ctx, Hook.KEY_DOWNLOAD_DIALOG_SHARE, on);
    }

    private void addShareButtonToDownloadDialog(final Context ctx, ClassLoader cl) {
        try {
            downloadDialogShareHook =
                    XposedHelpers.findAndHookMethod(
                            Dialog.class,
                            "show",
                            new XC_MethodHook() {
                                @Override
                                protected void afterHookedMethod(MethodHookParam param)
                                        throws Throwable {
                                    try {
                                        final Dialog dialog = (Dialog) param.thisObject;
                                        if (!downloadDialogShareEnabled) {
                                            return;
                                        }
                                        if (isViaDownloadDialog(dialog)) {
                                            new Handler(Looper.getMainLooper())
                                                    .postDelayed(
                                                            new Runnable() {
                                                                @Override
                                                                public void run() {
                                                                    try {
                                                                        addShareButtonToDialog(
                                                                                dialog, ctx);
                                                                    } catch (Exception e) {
                                                                        Hook.bvLog(
                                                                                "[BetterVia]"
                                                                                    + " 添加分享按钮异常: "
                                                                                        + e);
                                                                    }
                                                                }
                                                            },
                                                            100);
                                        }
                                    } catch (Exception e) {
                                        Hook.bvLog("[BetterVia] Hook Dialog.show失败: " + e);
                                    }
                                }
                            });
            downloadDialogCreateHook =
                    XposedHelpers.findAndHookMethod(
                            AlertDialog.Builder.class,
                            "create",
                            new XC_MethodHook() {
                                @Override
                                protected void afterHookedMethod(MethodHookParam param)
                                        throws Throwable {
                                    try {
                                        final AlertDialog dialog = (AlertDialog) param.getResult();
                                        if (dialog == null) return;
                                        if (!downloadDialogShareEnabled) {
                                            return;
                                        }
                                        dialog.setOnShowListener(
                                                new DialogInterface.OnShowListener() {
                                                    @Override
                                                    public void onShow(
                                                            DialogInterface dialogInterface) {
                                                        try {
                                                            if (isViaDownloadDialog(dialog)) {
                                                                addShareButtonToDialog(dialog, ctx);
                                                            }
                                                        } catch (Exception e) {
                                                            Hook.bvLog(
                                                                    "[BetterVia] AlertDialog显示监听异常:"
                                                                        + " "
                                                                            + e);
                                                        }
                                                    }
                                                });
                                    } catch (Exception e) {
                                        Hook.bvLog("[BetterVia] Hook AlertDialog.create失败: " + e);
                                    }
                                }
                            });

            Hook.bvLog("[BetterVia] 下载对话框分享按钮Hook已启用");
        } catch (Throwable t) {
            Hook.bvLog("[BetterVia] Hook下载对话框失败: " + t);
        }
    }

    private boolean isViaDownloadDialog(Dialog dialog) {
        try {
            Context ctx = dialog.getContext();
            int copyLinkId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_COPY_LINK_BUTTON, ctx);
            int cancelId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_CANCEL_BUTTON, ctx);
            int okId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_OK_BUTTON, ctx);

            @SuppressLint("ResourceType")
            View copyLinkButton = dialog.findViewById(copyLinkId);
            View cancelButton = dialog.findViewById(cancelId);
            View okButton = dialog.findViewById(okId);

            return copyLinkButton != null && cancelButton != null && okButton != null;
        } catch (Exception e) {
            return false;
        }
    }

    private ViewGroup findButtonContainerRecursive(View view) {
        if (!(view instanceof ViewGroup)) return null;

        ViewGroup group = (ViewGroup) view;
        int buttonCount = 0;
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof Button) {
                buttonCount++;
            }
        }
        if (buttonCount >= 2) {
            return group;
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            if (child instanceof ViewGroup) {
                ViewGroup result = findButtonContainerRecursive(child);
                if (result != null) {
                    return result;
                }
            }
        }

        return null;
    }

    private void setupShareButtonClick(
            TextView shareButton, final Dialog dialog, final Context ctx) {
        shareButton.setOnClickListener(
                new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        try {
                            Hook.bvLog("[BetterVia] 分享按钮被点击");
                            String[] downloadInfo = extractDownloadInfoFromDialog(dialog, ctx);
                            String fileName = downloadInfo[0];
                            String fileUrl = downloadInfo[1];
                            String fileSize = downloadInfo[2];

                            Hook.bvLog(
                                    "[BetterVia] 提取到的下载信息 - 文件名: "
                                            + fileName
                                            + ", 大小: "
                                            + fileSize
                                            + ", URL: "
                                            + (fileUrl.isEmpty() ? "空" : "已获取"));
                            if (fileUrl.isEmpty()) {
                                Hook.jiguroMessageWithContext(
                                        ctx,
                                        LocalizedStringProvider.getInstance()
                                                .get(ctx, "share_no_download_link"));
                                return;
                            }
                            String shareText = createShareText(fileName, fileSize, fileUrl, ctx);
                            Intent shareIntent = new Intent(Intent.ACTION_SEND);
                            shareIntent.setType("text/plain");
                            shareIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                            Intent chooser =
                                    Intent.createChooser(
                                            shareIntent,
                                            LocalizedStringProvider.getInstance()
                                                    .get(ctx, "share_chooser_title"));
                            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);

                            ctx.startActivity(chooser);
                            Hook.jiguroMessageWithContext(
                                    ctx,
                                    LocalizedStringProvider.getInstance()
                                            .get(ctx, "share_downloading"));
                        } catch (Exception e) {
                            Hook.bvLog("[BetterVia] 分享失败: " + e);
                            Hook.jiguroMessageWithContext(
                                    ctx,
                                    LocalizedStringProvider.getInstance().get(ctx, "share_failed"));
                        }
                    }
                });
    }

    private void insertShareButtonToContainer(
            ViewGroup container, TextView shareButton, Dialog dialog) {
        try {
            Context ctx = dialog.getContext();
            int copyLinkId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_COPY_LINK_BUTTON, ctx);
            int cancelId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_CANCEL_BUTTON, ctx);
            int okId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_OK_BUTTON, ctx);

            View copyLinkButton = dialog.findViewById(copyLinkId);
            if (copyLinkButton == null) {
                Hook.bvLog("[BetterVia] 未找到复制链接按钮，无法确定插入位置");
                return;
            }
            View okButton = dialog.findViewById(okId);
            View cancelButton = dialog.findViewById(cancelId);
            int referenceMargin = DimenUtils.dp(dialog.getContext(), 8);
            if (okButton != null && cancelButton != null) {
                if (okButton.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams okParams =
                            (ViewGroup.MarginLayoutParams) okButton.getLayoutParams();
                    referenceMargin = okParams.rightMargin;
                    Hook.bvLog("[BetterVia] 获取到确定按钮的右边距: " + referenceMargin + "px");
                }
            }
            int copyLinkIndex = -1;
            for (int i = 0; i < container.getChildCount(); i++) {
                if (container.getChildAt(i) == copyLinkButton) {
                    copyLinkIndex = i;
                    break;
                }
            }

            if (copyLinkIndex == -1) {
                Hook.bvLog("[BetterVia] 复制链接按钮不在容器中");
                return;
            }
            if (container instanceof RelativeLayout) {
                Hook.bvLog(
                        "[BetterVia] 检测到RelativeLayout容器，设置分享按钮在复制链接按钮右侧，间距: "
                                + referenceMargin
                                + "px");
                RelativeLayout.LayoutParams params =
                        new RelativeLayout.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT);
                params.addRule(RelativeLayout.ALIGN_TOP, copyLinkButton.getId());
                params.addRule(RelativeLayout.ALIGN_BOTTOM, copyLinkButton.getId());
                params.addRule(RelativeLayout.RIGHT_OF, copyLinkButton.getId());
                if (copyLinkButton.getLayoutParams() instanceof ViewGroup.MarginLayoutParams) {
                    ViewGroup.MarginLayoutParams refParams =
                            (ViewGroup.MarginLayoutParams) copyLinkButton.getLayoutParams();
                    params.setMargins(
                            referenceMargin,
                            refParams.topMargin,
                            refParams.rightMargin,
                            refParams.bottomMargin);
                    params.height = refParams.height;
                } else {
                    params.setMargins(referenceMargin, 0, 0, 0);
                }

                shareButton.setLayoutParams(params);
            } else if (container instanceof LinearLayout) {
                LinearLayout.LayoutParams refParams =
                        (LinearLayout.LayoutParams) copyLinkButton.getLayoutParams();
                LinearLayout.LayoutParams newParams =
                        new LinearLayout.LayoutParams(
                                refParams.width, refParams.height, refParams.weight);
                newParams.setMargins(
                        refParams.leftMargin,
                        refParams.topMargin,
                        refParams.rightMargin,
                        refParams.bottomMargin);
                newParams.gravity = refParams.gravity;
                shareButton.setLayoutParams(newParams);
            } else {
                ViewGroup.LayoutParams refParams = copyLinkButton.getLayoutParams();
                ViewGroup.LayoutParams newParams =
                        new ViewGroup.LayoutParams(refParams.width, refParams.height);
                shareButton.setLayoutParams(newParams);
            }
            container.addView(shareButton, copyLinkIndex + 1);
            Hook.bvLog("[BetterVia] 分享按钮已插入到位置: " + (copyLinkIndex + 1));
            container.requestLayout();
        } catch (Exception e) {
            Hook.bvLog("[BetterVia] 插入分享按钮失败: " + e);
            try {
                ViewGroup.LayoutParams simpleParams =
                        new ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.WRAP_CONTENT,
                                ViewGroup.LayoutParams.WRAP_CONTENT);
                shareButton.setLayoutParams(simpleParams);
                container.addView(shareButton);
            } catch (Exception e2) {
                Hook.bvLog("[BetterVia] 备用方案也失败: " + e2);
            }
        }
    }

    private TextView createShareButton(Context ctx, Dialog dialog) {
        try {
            int copyLinkId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_COPY_LINK_BUTTON, ctx);
            int shareButtonId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_SHARE_BUTTON, ctx);

            View copyLinkButton = dialog.findViewById(copyLinkId);
            if (copyLinkButton == null) {
                Hook.bvLog("[BetterVia] 未找到复制链接按钮，无法获取样式");
                return null;
            }
            TextView shareButton = new TextView(ctx);
            shareButton.setId(shareButtonId);
            shareButton.setClickable(true);
            shareButton.setFocusable(true);
            shareButton.setText(
                    LocalizedStringProvider.getInstance().get(ctx, "download_dialog_share"));
            shareButton.setTextSize(14);
            shareButton.setGravity(Gravity.CENTER);
            if (copyLinkButton instanceof TextView) {
                TextView refTextView = (TextView) copyLinkButton;
                shareButton.setTextColor(refTextView.getTextColors());
                shareButton.setTextSize(TypedValue.COMPLEX_UNIT_PX, refTextView.getTextSize());
            } else {
                shareButton.setTextColor(0xFF6200EE);
            }
            Drawable refBackground = copyLinkButton.getBackground();
            if (refBackground != null) {
                try {
                    Drawable backgroundCopy =
                            refBackground.getConstantState().newDrawable().mutate();
                    shareButton.setBackground(backgroundCopy);
                    Hook.bvLog("[BetterVia] 已创建独立的背景Drawable");
                } catch (Exception e) {
                    Hook.bvLog("[BetterVia] 创建独立Drawable失败，使用原始背景: " + e);
                    shareButton.setBackground(refBackground);
                }
            }
            shareButton.setPadding(
                    copyLinkButton.getPaddingLeft(),
                    copyLinkButton.getPaddingTop(),
                    copyLinkButton.getPaddingRight(),
                    copyLinkButton.getPaddingBottom());

            return shareButton;
        } catch (Exception e) {
            Hook.bvLog("[BetterVia] 创建分享按钮失败: " + e);
            return null;
        }
    }

    private void fixCopyLinkButtonBackground(Dialog dialog) {
        try {
            Context ctx = dialog.getContext();
            int copyLinkId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_COPY_LINK_BUTTON, ctx);

            View copyLinkButton = dialog.findViewById(copyLinkId);
            if (copyLinkButton == null) return;
            Drawable background = copyLinkButton.getBackground();
            if (background != null) {
                Drawable independentBackground =
                        background.getConstantState().newDrawable().mutate();
                copyLinkButton.setBackground(independentBackground);
                Hook.bvLog("[BetterVia] 已修复复制链接按钮的背景状态");
            }
        } catch (Exception e) {
            Hook.bvLog("[BetterVia] 修复复制链接按钮背景失败: " + e);
        }
    }

    private void addShareButtonToDialog(final Dialog dialog, final Context ctx) {
        try {
            int shareButtonId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_SHARE_BUTTON, ctx);

            if (dialog.findViewById(shareButtonId) != null) {
                Hook.bvLog("[BetterVia] 分享按钮已存在，跳过添加");
                return;
            }
            fixCopyLinkButtonBackground(dialog);
            ViewGroup buttonContainer = findButtonContainer(dialog);
            if (buttonContainer == null) {
                Hook.bvLog("[BetterVia] 未找到按钮容器");
                return;
            }

            Hook.bvLog(
                    "[BetterVia] 找到按钮容器，类型: "
                            + buttonContainer.getClass().getSimpleName()
                            + ", 子视图数量: "
                            + buttonContainer.getChildCount());
            logButtonInfo(buttonContainer, "添加分享按钮前");
            TextView shareButton = createShareButton(ctx, dialog);
            if (shareButton == null) {
                Hook.bvLog("[BetterVia] 创建分享按钮失败");
                return;
            }
            insertShareButtonToContainer(buttonContainer, shareButton, dialog);
            setupShareButtonClick(shareButton, dialog, ctx);

            Hook.bvLog("[BetterVia] 成功添加TextView分享按钮到下载对话框");
            logButtonInfo(buttonContainer, "添加分享按钮后");
        } catch (Exception e) {
            Hook.bvLog("[BetterVia] 添加分享按钮到对话框失败: " + e);
        }
    }

    private ViewGroup findButtonContainer(Dialog dialog) {
        try {
            Context ctx = dialog.getContext();
            int copyLinkId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_COPY_LINK_BUTTON, ctx);
            int cancelId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_CANCEL_BUTTON, ctx);
            int okId =
                    ViaClassMapping.getResourceId(
                            ViaClassMapping.ResourceKey.DOWNLOAD_DIALOG_OK_BUTTON, ctx);

            View copyLinkButton = dialog.findViewById(copyLinkId);
            View cancelButton = dialog.findViewById(cancelId);
            View okButton = dialog.findViewById(okId);

            if (copyLinkButton != null) {
                ViewGroup parent = (ViewGroup) copyLinkButton.getParent();
                while (parent != null) {
                    boolean hasCopyLink = parent.indexOfChild(copyLinkButton) >= 0;
                    boolean hasCancel = parent.indexOfChild(cancelButton) >= 0;
                    boolean hasOk = parent.indexOfChild(okButton) >= 0;

                    if (hasCopyLink && hasCancel && hasOk) {
                        Hook.bvLog("[BetterVia] 找到包含所有按钮的容器: " + parent.getClass().getSimpleName());
                        return parent;
                    }
                    if (parent.getParent() instanceof ViewGroup) {
                        parent = (ViewGroup) parent.getParent();
                    } else {
                        break;
                    }
                }
            }
            View decorView = dialog.getWindow().getDecorView();
            return findHorizontalButtonContainer(decorView);
        } catch (Exception e) {
            Hook.bvLog("[BetterVia] 查找按钮容器失败: " + e);
            return null;
        }
    }

    private ViewGroup findHorizontalButtonContainer(View view) {
        if (!(view instanceof ViewGroup)) return null;

        ViewGroup group = (ViewGroup) view;
        if (group instanceof LinearLayout) {
            LinearLayout layout = (LinearLayout) group;
            if (layout.getOrientation() == LinearLayout.HORIZONTAL) {
                int buttonCount = 0;
                for (int i = 0; i < layout.getChildCount(); i++) {
                    View child = layout.getChildAt(i);
                    if (child instanceof TextView && child.isClickable()) {
                        buttonCount++;
                    }
                }
                if (buttonCount >= 2) {
                    Hook.bvLog("[BetterVia] 找到水平按钮容器，按钮数量: " + buttonCount);
                    return layout;
                }
            }
        }
        for (int i = 0; i < group.getChildCount(); i++) {
            View child = group.getChildAt(i);
            ViewGroup result = findHorizontalButtonContainer(child);
            if (result != null) {
                return result;
            }
        }

        return null;
    }

    private void logButtonInfo(ViewGroup container, String stage) {
        try {
            Hook.bvLog(
                    "[BetterVia] "
                            + stage
                            + " - 容器类型: "
                            + container.getClass().getSimpleName()
                            + ", 子视图数量: "
                            + container.getChildCount());

            for (int i = 0; i < container.getChildCount(); i++) {
                View child = container.getChildAt(i);
                String info = "子视图 " + i + ": " + child.getClass().getSimpleName();

                if (child instanceof TextView) {
                    TextView textView = (TextView) child;
                    info += " 文本: \"" + textView.getText() + "\"";
                    info += " ID: " + Integer.toHexString(child.getId());
                    info += " 可点击: " + child.isClickable();
                    ViewGroup.LayoutParams params = child.getLayoutParams();
                    if (params instanceof LinearLayout.LayoutParams) {
                        LinearLayout.LayoutParams llParams = (LinearLayout.LayoutParams) params;
                        info += " 权重: " + llParams.weight;
                        info += " 宽度: " + llParams.width;
                    }
                }

                info += " 可见: " + (child.getVisibility() == View.VISIBLE);
                Hook.bvLog("[BetterVia] " + info);
            }
        } catch (Exception e) {
            Hook.bvLog("[BetterVia] 记录按钮信息失败: " + e);
        }
    }

    private String[] extractDownloadInfoFromDialog(Dialog dialog, Context ctx) {
        String[] info = {"未知文件", "", "未知大小"};

        try {
            View decorView = dialog.getWindow().getDecorView();
            List<TextView> textViews = findAllTextViews(decorView);

            for (TextView textView : textViews) {
                String text = textView.getText().toString().trim();
                if (TextUtils.isEmpty(text) || isButtonText(text)) {
                    continue;
                }
                if (text.contains(".") && text.length() > 3) {
                    info[0] = text;
                } else if (text.contains("MB")
                        || text.contains("KB")
                        || text.contains("GB")
                        || text.contains("字节")
                        || text.contains("B")
                        || text.matches(".*\\d+.*")) {
                    info[2] = text;
                }
            }
            info[1] = extractUrlFromDialog(dialog);
        } catch (Exception e) {
            Hook.bvLog("[BetterVia] 提取下载信息失败: " + e);
        }

        return info;
    }

    private List<TextView> findAllTextViews(View view) {
        List<TextView> textViews = new ArrayList<>();

        if (view instanceof TextView) {
            textViews.add((TextView) view);
        } else if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                textViews.addAll(findAllTextViews(group.getChildAt(i)));
            }
        }

        return textViews;
    }

    private boolean isButtonText(String text) {
        String[] buttonTexts = {"确定", "取消", "复制链接", "OK", "Cancel", "Copy Link", "分享", "Share"};
        for (String buttonText : buttonTexts) {
            if (text.equals(buttonText)) {
                return true;
            }
        }
        return false;
    }

    private String extractUrlFromDialog(Dialog dialog) {
        try {
            if (Hook.getStaticContext() != null && Hook.getStaticContext() instanceof Activity) {
                Activity activity = (Activity) Hook.getStaticContext();

                try {
                    Intent intent = activity.getIntent();
                    if (intent != null) {
                        Uri data = intent.getData();
                        if (data != null) {
                            String scheme = data.getScheme();
                            if ("http".equalsIgnoreCase(scheme)
                                    || "https".equalsIgnoreCase(scheme)) {
                                Hook.bvLog("[BetterVia] 通过Intent获取到URL: " + data.toString());
                                return data.toString();
                            }
                        }
                        String extraText = intent.getStringExtra(Intent.EXTRA_TEXT);
                        if (extraText != null
                                && (extraText.startsWith("http") || extraText.startsWith("ftp"))) {
                            Hook.bvLog("[BetterVia] 通过Intent Extra获取到URL: " + extraText);
                            return extraText;
                        }
                    }
                } catch (Throwable t) {
                    Hook.bvLog("[BetterVia] 尝试解析Intent失败: " + t.getMessage());
                }

                try {
                    Object webView = XposedHelpers.getObjectField(activity, "u");
                    if (webView instanceof WebView) {
                        String url = ((WebView) webView).getUrl();
                        if (url != null && !url.isEmpty()) {
                            Hook.bvLog("[BetterVia] 通过WebView(u)获取到URL: " + url);
                            return url;
                        }
                    }
                } catch (Throwable e1) {
                    Hook.bvLog("[BetterVia] 字段 'u' 不存在或无法访问 (非Shell Activity): " + e1.getMessage());

                    try {
                        Object webView = XposedHelpers.getObjectField(activity, "webView");
                        if (webView instanceof WebView) {
                            String url = ((WebView) webView).getUrl();
                            if (url != null && !url.isEmpty()) {
                                Hook.bvLog("[BetterVia] 通过WebView(webView)获取到URL: " + url);
                                return url;
                            }
                        }
                    } catch (Throwable e2) {
                    }
                }

                try {
                    View currentFocus = activity.getCurrentFocus();
                    if (currentFocus instanceof WebView) {
                        String url = ((WebView) currentFocus).getUrl();
                        if (url != null && !url.isEmpty()) {
                            Hook.bvLog("[BetterVia] 通过当前焦点WebView获取到URL: " + url);
                            return url;
                        }
                    }

                    ViewGroup decorView = (ViewGroup) activity.getWindow().getDecorView();
                    WebView webView = ViewUtils.findWebViewRecursive(decorView);
                    if (webView != null) {
                        String url = webView.getUrl();
                        if (url != null && !url.isEmpty()) {
                            Hook.bvLog("[BetterVia] 通过遍历View获取到URL: " + url);
                            return url;
                        }
                    }
                } catch (Throwable t) {
                    Hook.bvLog("[BetterVia] UI查找WebView失败: " + t.getMessage());
                }
            }
        } catch (Throwable e) {
            Hook.bvLog("[BetterVia] 提取URL发生严重错误: " + e.getMessage());
        }

        return "";
    }

    private String createShareText(String fileName, String fileSize, String fileUrl, Context ctx) {
        if (!fileUrl.isEmpty()) {
            return fileUrl;
        } else {
            return "";
        }
    }
}
