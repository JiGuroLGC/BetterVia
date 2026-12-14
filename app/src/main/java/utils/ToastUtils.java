package utils;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public final class ToastUtils {

    private ToastUtils() {}

    public static void showToast(Context ctx, String msg) {
        if (ctx == null) {
            LogUtils.log("[BetterVia] Context为null，无法显示Toast: " + msg);
            return;
        }
        try {
            boolean useCustomToast =
                    PrefsUtils.getPrefBoolean(ctx, PrefsUtils.KEY_CUSTOM_TOAST, true);
            showToastSafely(ctx, msg, useCustomToast);
        } catch (Exception e) {
            LogUtils.log("[BetterVia] Toast显示异常: " + e);
        }
    }

    private static void showToastSafely(
            final Context context, final String msg, final boolean useCustomToast) {
        if (context == null) {
            LogUtils.log("[BetterVia] Context为null，无法显示Toast: " + msg);
            return;
        }
        if (msg == null || msg.isEmpty()) {
            return;
        }

        final Runnable toastTask =
                new Runnable() {
                    @Override
                    public void run() {
                        try {
                            Context appContext = context.getApplicationContext();
                            if (appContext == null) {
                                LogUtils.log("[BetterVia] Application Context为null: " + msg);
                                return;
                            }

                            int duration =
                                    msg.length() > 20 ? Toast.LENGTH_LONG : Toast.LENGTH_SHORT;
                            boolean shown = false;

                            if (useCustomToast) {
                                try {
                                    Toast customToast =
                                            createCustomToast(appContext, msg, duration);
                                    if (customToast != null) {
                                        customToast.show();
                                        shown = true;
                                    }
                                } catch (Exception customEx) {
                                    LogUtils.log(
                                            "[BetterVia] 自定义Toast显示失败，尝试降级: "
                                                    + customEx.getMessage());
                                }
                            }

                            if (!shown) {
                                Toast.makeText(appContext, msg, duration).show();
                            }

                        } catch (Exception innerException) {
                            LogUtils.log("[BetterVia] 主线程Toast异常: " + innerException);
                            LogUtils.log("[BetterVia] Toast消息: " + msg);
                        }
                    }
                };

        if (Looper.myLooper() == Looper.getMainLooper()) {
            toastTask.run();
        } else {
            try {
                Handler mainHandler = new Handler(Looper.getMainLooper());
                mainHandler.post(toastTask);
            } catch (Exception outerException) {
                LogUtils.log("[BetterVia] 安全显示Toast失败: " + outerException);
            }
        }
    }

    private static Toast createCustomToast(
            final Context context, final String msg, final int duration) {
        if (context == null || msg == null) {
            return null;
        }

        try {
            final Context appContext = context.getApplicationContext();
            if (appContext == null) {
                return null;
            }

            LinearLayout container = new LinearLayout(appContext);
            container.setOrientation(LinearLayout.HORIZONTAL);
            container.setGravity(Gravity.CENTER);

            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xCC1E1E1E);
            bg.setCornerRadius(DimenUtils.dp(appContext, 22));
            container.setBackgroundDrawable(bg);

            int padding = DimenUtils.dp(appContext, 18);
            int verticalPadding = DimenUtils.dp(appContext, 14);
            container.setPadding(padding, verticalPadding, padding, verticalPadding);

            TextView textView = new TextView(appContext);
            textView.setText(msg);
            textView.setTextColor(Color.WHITE);
            textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
            textView.setGravity(Gravity.CENTER);
            textView.setMaxWidth(DimenUtils.dp(appContext, 280));

            container.addView(textView);

            Toast toast = new Toast(appContext);
            toast.setView(container);
            toast.setDuration(duration);
            toast.setGravity(Gravity.BOTTOM, 0, DimenUtils.dp(appContext, 122));

            return toast;
        } catch (Exception e) {
            LogUtils.log("[BetterVia] 创建自定义Toast失败: " + e);
            return null;
        }
    }
}
