package features.enhance;

import android.app.Activity;
import android.content.Context;
import android.view.*;
import android.widget.*;

import ui.SettingsList;
import ui.SettingsUI;

import xposed.Hook;

import java.util.*;

public final class ListSearchDialogs {

    private ListSearchDialogs() {}

    public static void showListSearchPage(final Context ctx) {
        final Activity act = Hook.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "list_search_page_title",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        SettingsList list = new SettingsList(act);

                        list.addCheckItem(
                                "list_search_rule_page",
                                "list_search_rule_page_hint",
                                Hook.getPrefBoolean(ctx, ListSearchHelper.KEY_ENABLE_RULE, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        Hook.putPrefBoolean(
                                                ctx, ListSearchHelper.KEY_ENABLE_RULE, isChecked);
                                        ListSearchHelper.reinjectEnabledPages(ctx);
                                    }
                                });
                        list.addCheckItem(
                                "list_search_script_page",
                                "list_search_script_page_hint",
                                Hook.getPrefBoolean(ctx, ListSearchHelper.KEY_ENABLE_SCRIPT, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        Hook.putPrefBoolean(
                                                ctx, ListSearchHelper.KEY_ENABLE_SCRIPT, isChecked);
                                        ListSearchHelper.reinjectEnabledPages(ctx);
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
}
