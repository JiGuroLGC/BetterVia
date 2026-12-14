package features.block;

import android.app.Activity;
import android.content.Context;
import android.content.DialogInterface;
import android.view.*;
import android.widget.*;

import i18n.LocalizedStringProvider;

import ui.SettingsUI;

import xposed.Hook;

import java.util.*;

public final class ComponentBlockDialogs {

    private ComponentBlockDialogs() {}

    public static void showComponentBlockSelectDialog(final Activity act, final Context ctx) {
        final String[] componentNameKeys = {
            "component_update",
            "component_telegram",
            "component_qq",
            "component_email",
            "component_wechat",
            "component_donate",
            "component_assist",
            "component_agreement",
            "component_privacy",
            "component_opensource",
            "component_icp"
        };
        boolean[] checked = new boolean[ComponentBlockHelper.KEYS.length];
        for (int i = 0; i < ComponentBlockHelper.KEYS.length; i++) {
            checked[i] = Hook.getPrefBoolean(ctx, ComponentBlockHelper.KEYS[i], false);
        }
        SettingsUI.showMultiSelectDialog(
                act,
                "component_block_dialog_title",
                componentNameKeys,
                checked,
                "dialog_ok",
                "dialog_cancel",
                null,
                new SettingsUI.OnMultiSelectListener() {
                    @Override
                    public void onResult(int which, boolean[] result) {
                        if (which == DialogInterface.BUTTON_POSITIVE) {
                            for (int i = 0; i < ComponentBlockHelper.KEYS.length; i++) {
                                Hook.putPrefBoolean(ctx, ComponentBlockHelper.KEYS[i], result[i]);
                            }
                            ComponentBlockHelper.refresh(ctx, act.getClassLoader());
                            Hook.jiguroMessageWithContext(
                                    ctx,
                                    LocalizedStringProvider.getInstance()
                                            .get(ctx, "component_block_saved"));
                        }
                    }
                });
    }
}
