package utils;

import android.app.Activity;
import android.content.Context;
import android.content.ContextWrapper;

import xposed.Hook;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public final class ActivityUtils {

    private ActivityUtils() {}

    public static Activity getActivityFrom(Context ctx) {
        try {
            if (ctx instanceof Activity) {
                return (Activity) ctx;
            }
            Activity current = Hook.getCurrentActivity();
            if (current != null) {
                if (!current.isFinishing() && !current.isDestroyed()) {
                    return current;
                }
                LogUtils.log("[BetterVia] getActivityFrom: currentActivity 已销毁，尝试其他方式");
            }
            Context global = Hook.getStaticContext();
            if (global != null && global instanceof Activity) {
                Activity ctxActivity = (Activity) global;
                if (!ctxActivity.isFinishing() && !ctxActivity.isDestroyed()) {
                    return ctxActivity;
                }
                LogUtils.log("[BetterVia] getActivityFrom: 全局Context已销毁，尝试反射获取Activity");
            }
            try {
                Class<?> activityThreadClass = Class.forName("android.app.ActivityThread");
                Method currentActivityThreadMethod =
                        activityThreadClass.getDeclaredMethod("currentActivityThread");
                currentActivityThreadMethod.setAccessible(true);
                Object activityThread = currentActivityThreadMethod.invoke(null);
                Field activitiesField = activityThreadClass.getDeclaredField("mActivities");
                activitiesField.setAccessible(true);
                Object activities = activitiesField.get(activityThread);
                if (activities instanceof android.util.ArrayMap) {
                    android.util.ArrayMap<?, ?> map = (android.util.ArrayMap<?, ?>) activities;
                    for (int i = map.size() - 1; i >= 0; i--) {
                        Object record = map.valueAt(i);
                        Field pausedField = record.getClass().getDeclaredField("paused");
                        pausedField.setAccessible(true);
                        boolean paused = pausedField.getBoolean(record);
                        if (!paused) {
                            Field activityField = record.getClass().getDeclaredField("activity");
                            activityField.setAccessible(true);
                            Activity resumedActivity = (Activity) activityField.get(record);
                            if (resumedActivity != null
                                    && !resumedActivity.isFinishing()
                                    && !resumedActivity.isDestroyed()) {
                                LogUtils.log(
                                        "[BetterVia] getActivityFrom: 通过ActivityThread找到resumed"
                                            + " Activity");
                                return resumedActivity;
                            }
                        }
                    }
                }
            } catch (Throwable t) {
                LogUtils.log("[BetterVia] getActivityFrom: ActivityThread反射失败: " + t.getMessage());
            }
        } catch (Throwable ignored) {
        }
        LogUtils.log("[BetterVia] getActivityFrom: 所有方式均未找到有效的Activity");
        return null;
    }

    public static Activity findActivity(Context ctx) {
        Context cur = ctx;
        while (cur != null) {
            if (cur instanceof Activity) return (Activity) cur;
            if (cur instanceof ContextWrapper) cur = ((ContextWrapper) cur).getBaseContext();
            else return null;
        }
        return null;
    }

    public static Activity peekCurrentActivity() {
        Activity act = Hook.getCurrentActivity();
        if (act != null && !act.isFinishing() && !act.isDestroyed()) {
            return act;
        }
        return null;
    }
}
