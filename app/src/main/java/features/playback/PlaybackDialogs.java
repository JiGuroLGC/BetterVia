package features.playback;

import android.app.Activity;
import android.content.Context;
import android.view.*;
import android.widget.*;

import pages.AppearancePages;

import ui.SettingsList;
import ui.SettingsUI;

import xposed.Hook;

import java.util.*;

public final class PlaybackDialogs {

    private PlaybackDialogs() {}

    public static void showLongPressMenuPage(final Context ctx, Hook host) {
        final Activity act = Hook.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "long_press_menu_page_title",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        SettingsList list = new SettingsList(act);

                        list.addItemKeepRipple(
                                "block_menu_bar_title",
                                "block_menu_bar_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        new AppearancePages(host).showBlockMenuBarDialog(ctx);
                                    }
                                });
                        list.addSwitchItem(
                                "long_press_menu_title",
                                "long_press_menu_hint",
                                Hook.getPrefBoolean(ctx, LongPressMenuHelper.KEY_ENABLE, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        Hook.putPrefBoolean(
                                                ctx, LongPressMenuHelper.KEY_ENABLE, isChecked);
                                    }
                                });

                        content.addView(
                                list,
                                new FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT));
                    }
                });
    }

    public static void showBossGestureDialog(Context ctx, BossGestureHelper bossGestureHelper) {
        if (bossGestureHelper != null) bossGestureHelper.showDialog(ctx);
    }
}
