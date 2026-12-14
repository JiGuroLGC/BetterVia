package pages;

import android.app.Activity;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.FrameLayout;

import features.block.WhitelistHelper;
import features.enhance.AutoRefreshHelper;
import features.eye.EyeProtectionManager;
import features.playback.VideoPlayerHook;
import features.privacy.PrivacyLockManager;
import features.url.UrlCorrectionHelper;
import features.url.UrlSchemeHelper;

import i18n.LocalizedStringProvider;

import mapping.MappingSyncHelper;
import mapping.ViaClassMapping;
import mapping.ViaVersionDetector;

import pages.cookie.CookieManagerPage;

import ui.SettingsList;
import ui.SettingsUI;

import utils.*;

import xposed.Hook;

public final class SettingsPages {

    private final Hook host;

    public SettingsPages(Hook host) {
        this.host = host;
    }

    public void showSettingsPage(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) {
            LogUtils.log("[BetterVia] showSettingsPage: 找不到有效的 Activity");
            return;
        }
        SettingsUI.showPage(
                act,
                "module_settings",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, Activity act) {
                        SettingsList list = new SettingsList(act);

                        list.addItem(
                                "category_basic",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        showBasicPage(ctx);
                                    }
                                });
                        list.addItem(
                                "category_appearance",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        showAppearancePage(ctx);
                                    }
                                });
                        list.addItem(
                                "category_privacy",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        showPrivacyPage(ctx);
                                    }
                                });
                        list.addItem(
                                "category_playback",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        showPlaybackPage(ctx);
                                    }
                                });
                        list.addItem(
                                "category_repository",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        showRepositoryPage(ctx);
                                    }
                                });
                        list.addItem(
                                "category_other",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        showOtherPage(ctx);
                                    }
                                });
                        list.addItem(
                                "category_module",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        showModulePage(ctx);
                                    }
                                });
                        list.addItem(
                                "info_title",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        InfoPage.show(host, ctx);
                                    }
                                });
                        list.addItem(
                                "about_title",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        AboutPage.show(host, ctx);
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

    public void showBasicPage(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "category_basic",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        SettingsList list = new SettingsList(act);

                        list.addItem(
                                "whitelist_switch",
                                "whitelist_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        WhitelistHelper.showPage(act, ctx);
                                    }
                                });
                        list.addSwitchItem(
                                "keep_screen_on_switch",
                                null,
                                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_KEEP_SCREEN_ON, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_KEEP_SCREEN_ON, isChecked);
                                        host.setKeepScreenOn(
                                                ctx,
                                                act.getClassLoader(),
                                                PrefsUtils.getPrefBoolean(
                                                        ctx, Hook.KEY_KEEP_SCREEN_ON, false));
                                    }
                                });
                        list.addSwitchItem(
                                "download_dialog_share_switch",
                                "download_dialog_share_hint",
                                PrefsUtils.getPrefBoolean(
                                        ctx, Hook.KEY_DOWNLOAD_DIALOG_SHARE, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_DOWNLOAD_DIALOG_SHARE, isChecked);
                                        host.setDownloadDialogShareHook(
                                                ctx,
                                                act.getClassLoader(),
                                                PrefsUtils.getPrefBoolean(
                                                        ctx,
                                                        Hook.KEY_DOWNLOAD_DIALOG_SHARE,
                                                        false));
                                    }
                                });
                        list.addSwitchItem(
                                "show_url_scheme_switch",
                                "show_url_scheme_hint",
                                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_SHOW_URL_SCHEME, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_SHOW_URL_SCHEME, isChecked);
                                        UrlSchemeHelper.install(
                                                ctx, act.getClassLoader(), isChecked);
                                    }
                                });
                        list.addSwitchItem(
                                "hide_status_bar_switch",
                                null,
                                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_HIDE_STATUS_BAR, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_HIDE_STATUS_BAR, isChecked);
                                        host.setHideStatusBar(
                                                ctx,
                                                act.getClassLoader(),
                                                PrefsUtils.getPrefBoolean(
                                                        ctx, Hook.KEY_HIDE_STATUS_BAR, false));
                                    }
                                });
                        list.addSwitchItem(
                                "perfect_exit_switch",
                                "perfect_exit_hint",
                                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_PERFECT_EXIT, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_PERFECT_EXIT, isChecked);
                                        host.setPerfectExitHook(
                                                ctx,
                                                act.getClassLoader(),
                                                PrefsUtils.getPrefBoolean(
                                                        ctx, Hook.KEY_PERFECT_EXIT, false));
                                    }
                                });
                        list.addSwitchItem(
                                "auto_refresh_switch",
                                "auto_refresh_switch_hint",
                                PrefsUtils.getPrefBoolean(ctx, AutoRefreshHelper.KEY_ENABLE, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, AutoRefreshHelper.KEY_ENABLE, isChecked);
                                    }
                                });

                        final boolean[] suppressSwitch = {false};
                        final boolean[] committed = {false};
                        list.addSwitchItem(
                                "restore_old_search_box_switch",
                                "restore_old_search_box_hint",
                                PrefsUtils.getPrefBoolean(
                                        ctx, Hook.KEY_RESTORE_OLD_SEARCH_BOX, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            final CompoundButton buttonView, boolean isChecked) {
                                        if (suppressSwitch[0] || committed[0]) return;
                                        if (isChecked && !Hook.isViaVersionAtLeast(20260823)) {
                                            SettingsUI.showMessageDialog(
                                                    act,
                                                    "restore_old_search_box_warn_title",
                                                    "restore_old_search_box_warn_msg",
                                                    "dialog_ok",
                                                    "dialog_cancel",
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            committed[0] = true;
                                                            buttonView.setEnabled(false);
                                                            host.commitSearchBoxRestore(ctx, true);
                                                        }
                                                    },
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            suppressSwitch[0] = true;
                                                            buttonView.setChecked(false);
                                                            suppressSwitch[0] = false;
                                                        }
                                                    });
                                        } else {
                                            committed[0] = true;
                                            buttonView.setEnabled(false);
                                            host.commitSearchBoxRestore(ctx, isChecked);
                                        }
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

    public void showModulePage(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "category_module",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        final SettingsList list = new SettingsList(act);

                        list.addItem(
                                "version_selector_title",
                                "version_selector_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        showViaVersionPage(ctx, false);
                                    }
                                });
                        list.addItemKeepRipple(
                                "language_title",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        showLanguageSelectDialog(act, ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "network_source_title",
                                "network_source_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        showNetworkSourceSelectDialog(act, ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "module_theme_title",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        showModuleThemeSelectDialog(act, ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "storage_item_title",
                                "storage_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        SettingsDialogs.showStorageManagerDialog(act);
                                    }
                                });

                        list.addSwitchItem(
                                "auto_update_switch",
                                null,
                                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_AUTO_UPDATE, true),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        Hook.setAutoUpdateEnabled(isChecked);
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_AUTO_UPDATE, isChecked);
                                    }
                                });
                        list.addSwitchItem(
                                "block_startup_message_switch",
                                "block_startup_message_hint",
                                PrefsUtils.getPrefBoolean(
                                        ctx, Hook.KEY_BLOCK_STARTUP_MESSAGE, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        Hook.setBlockStartupMessageEnabled(isChecked);
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_BLOCK_STARTUP_MESSAGE, isChecked);
                                    }
                                });
                        list.addSwitchItem(
                                "custom_toast_switch",
                                "custom_toast_hint",
                                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_CUSTOM_TOAST, true),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_CUSTOM_TOAST, isChecked);
                                    }
                                });
                        final boolean defaultSettingsSearch = Hook.isViaVersionAtLeast(20261113);
                        final boolean[] searchSuppress = {false};
                        list.addSwitchItem(
                                "settings_search_switch",
                                "settings_search_hint",
                                PrefsUtils.getPrefBoolean(
                                        ctx, Hook.KEY_SETTINGS_SEARCH, defaultSettingsSearch),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            final CompoundButton buttonView, boolean isChecked) {
                                        if (searchSuppress[0]) {
                                            return;
                                        }
                                        if (isChecked && !Hook.isViaVersionAtLeast(20261113)) {
                                            SettingsUI.showMessageDialog(
                                                    act,
                                                    "settings_search_warn_title",
                                                    "settings_search_warn_msg",
                                                    "dialog_ok",
                                                    "dialog_cancel",
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            host.applySettingsSearch(
                                                                    ctx, list, true);
                                                        }
                                                    },
                                                    new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            searchSuppress[0] = true;
                                                            buttonView.setChecked(false);
                                                            searchSuppress[0] = false;
                                                        }
                                                    });
                                            return;
                                        }
                                        host.applySettingsSearch(ctx, list, isChecked);
                                    }
                                });
                        final boolean defaultDisablePageRipple = Hook.isViaVersionAtLeast(20260823);
                        list.addSwitchItem(
                                "disable_page_ripple_switch",
                                "disable_page_ripple_hint",
                                PrefsUtils.getPrefBoolean(
                                        ctx,
                                        Hook.KEY_DISABLE_PAGE_RIPPLE,
                                        defaultDisablePageRipple),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_DISABLE_PAGE_RIPPLE, isChecked);
                                        list.setSwitchChecked(
                                                "disable_page_ripple_switch", isChecked);
                                        list.setDisablePageRipple(isChecked);
                                    }
                                });
                        final boolean defaultEntryIcon = Hook.isViaVersionAtLeast(20261210);
                        list.addSwitchItem(
                                "module_entry_icon_switch",
                                "module_entry_icon_hint",
                                PrefsUtils.getPrefBoolean(
                                        ctx, Hook.KEY_MODULE_ENTRY_ICON, defaultEntryIcon),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_MODULE_ENTRY_ICON, isChecked);
                                        list.setSwitchChecked(
                                                "module_entry_icon_switch", isChecked);
                                    }
                                });
                        list.addSwitchItem(
                                "developer_mode_switch",
                                "developer_mode_hint",
                                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_DEVELOPER_MODE, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        Hook.setDeveloperMode(isChecked);
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_DEVELOPER_MODE, isChecked);
                                        if (isChecked) {
                                            LogUtils.init();
                                        } else {
                                            LogUtils.close();
                                        }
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

    public void showPrivacyPage(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "category_privacy",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        SettingsList list = new SettingsList(act);

                        list.addSwitchItem(
                                "block_google_switch",
                                "block_google_hint",
                                PrefsUtils.getPrefBoolean(
                                        ctx, Hook.KEY_BLOCK_GOOGLE_SERVICES, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_BLOCK_GOOGLE_SERVICES, isChecked);
                                        host.setGoogleServicesInterceptHook(
                                                ctx,
                                                act.getClassLoader(),
                                                PrefsUtils.getPrefBoolean(
                                                        ctx,
                                                        Hook.KEY_BLOCK_GOOGLE_SERVICES,
                                                        false));
                                    }
                                });
                        list.addSwitchItem(
                                "screenshot_protection_switch",
                                "screenshot_protection_hint",
                                PrefsUtils.getPrefBoolean(
                                        ctx, Hook.KEY_SCREENSHOT_PROTECTION, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_SCREENSHOT_PROTECTION, isChecked);
                                        host.setScreenshotProtection(
                                                ctx,
                                                act.getClassLoader(),
                                                PrefsUtils.getPrefBoolean(
                                                        ctx,
                                                        Hook.KEY_SCREENSHOT_PROTECTION,
                                                        false));
                                    }
                                });
                        list.addItemKeepRipple(
                                "boss_gesture_title",
                                "boss_gesture_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        host.showBossGestureDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "random_ua_title",
                                "random_ua_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        new AppearancePages(host).showRandomUaDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "privacy_lock_title",
                                "privacy_lock_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        PrivacyLockManager.showPrivacyLockDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "user_sandbox_title",
                                "user_sandbox_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        new AppearancePages(host).showUserSandboxDialog(ctx);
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

    public void showPlaybackPage(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "category_playback",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        SettingsList list = new SettingsList(act);

                        list.addSwitchItem(
                                "long_press_speed_switch",
                                "long_press_speed_hint",
                                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_LONG_PRESS_SPEED, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_LONG_PRESS_SPEED, isChecked);
                                        VideoPlayerHook.initVideoPlayerHook(
                                                ctx, act.getClassLoader());
                                    }
                                });
                        list.addSwitchItem(
                                "free_zoom_switch",
                                "free_zoom_hint",
                                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_FREE_ZOOM, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        PrefsUtils.putPrefBoolean(
                                                ctx, Hook.KEY_FREE_ZOOM, isChecked);
                                        VideoPlayerHook.initVideoPlayerHook(
                                                ctx, act.getClassLoader());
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

    public void showRepositoryPage(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "category_repository",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        SettingsList list = new SettingsList(act);

                        list.addItemKeepRipple(
                                "script_repository_title",
                                "script_repository_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        new ScriptPages(host).showScriptRepositoryDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "ad_block_rules_title",
                                "ad_block_rules_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        new RulePages(host).showAdBlockRulesDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "search_commands_title",
                                "search_commands_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        host.showSearchCommandsDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "user_agent_title",
                                "user_agent_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        new AppearancePages(host).showUserAgentDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "shisui_title",
                                "shisui_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        SettingsDialogs.showShisuiDialog(ctx);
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

    public void showOtherPage(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "category_other",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        SettingsList list = new SettingsList(act);

                        list.addItem(
                                "cookie_management_title",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        CookieManagerPage.show(act);
                                    }
                                });
                        list.addItemKeepRipple(
                                "startup_execution_title",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        new StartupPages(host).showDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "online_preview_title",
                                "online_preview_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        new AppearancePages(host).showOnlinePreviewDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "url_correction_title",
                                "url_correction_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        UrlCorrectionHelper.showDialog(ctx, host);
                                    }
                                });
                        list.addItem(
                                "long_press_menu_page_title",
                                "long_press_menu_page_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        host.showLongPressMenuPage(ctx);
                                    }
                                });
                        list.addItem(
                                "list_search_page_title",
                                "list_search_page_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        host.showListSearchPage(ctx);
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

    public void showAppearancePage(final Context ctx) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "category_appearance",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        SettingsList list = new SettingsList(act);

                        list.addItem(
                                "modern_plan_title",
                                "modern_plan_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        host.showModernPlanPage(ctx);
                                    }
                                });
                        list.addSwitchItem(
                                "eye_protection_switch",
                                "eye_protection_hint",
                                PrefsUtils.getPrefBoolean(ctx, Hook.KEY_EYE_PROTECTION, false),
                                new CompoundButton.OnCheckedChangeListener() {
                                    @Override
                                    public void onCheckedChanged(
                                            CompoundButton buttonView, boolean isChecked) {
                                        EyeProtectionManager.setEnabled(act, isChecked);
                                    }
                                });
                        list.addItemKeepRipple(
                                "eye_protection_config",
                                "eye_protection_config_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        host.showEyeProtectionConfigDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "monet_title",
                                "monet_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        host.showMonetDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "component_block_title",
                                "component_block_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        host.showComponentBlockSelectDialog(act, ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "homepage_theme_title",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        new ThemePages(host).showHomepageThemeDialog(ctx);
                                    }
                                });
                        list.addItemKeepRipple(
                                "homepage_bg_title",
                                "homepage_bg_hint",
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        new AppearancePages(host).showHomepageBeautyDialog(ctx);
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

    public void showLanguageSelectDialog(final Activity act, final Context ctx) {
        final String[] langValues = {"auto", "zh-CN", "zh-TW", "en"};
        final String[] langKeys = {
            "language_auto", "language_zh_cn", "language_zh_tw", "language_en"
        };
        String savedLang = PrefsUtils.getSavedLanguage(ctx);
        int langIdx = 0;
        for (int i = 0; i < langValues.length; i++)
            if (langValues[i].equals(savedLang)) {
                langIdx = i;
                break;
            }
        SettingsUI.showSelectDialog(
                act,
                "language_title",
                langKeys,
                langIdx,
                new SettingsUI.OnSelectListener() {
                    @Override
                    public void onSelect(int index) {
                        PrefsUtils.saveLanguageSetting(ctx, langValues[index]);
                        host.showLanguageChangeToast(ctx, index);
                        host.refreshModuleButtonText(ctx);
                    }
                });
    }

    public void showNetworkSourceSelectDialog(final Activity act, final Context ctx) {
        final String[] sourceValues = {
            PrefsUtils.NETWORK_SOURCE_VERCEL, PrefsUtils.NETWORK_SOURCE_GITHUB
        };
        final String[] sourceKeys = {"network_source_vercel", "network_source_github"};
        String savedSource =
                PrefsUtils.getPrefString(
                        ctx, Hook.KEY_NETWORK_SOURCE, PrefsUtils.DEFAULT_NETWORK_SOURCE);
        int sourceIdx = savedSource.equals(PrefsUtils.NETWORK_SOURCE_VERCEL) ? 0 : 1;
        SettingsUI.showSelectDialog(
                act,
                "network_source_title",
                sourceKeys,
                sourceIdx,
                new SettingsUI.OnSelectListener() {
                    @Override
                    public void onSelect(int index) {
                        PrefsUtils.putPrefString(ctx, Hook.KEY_NETWORK_SOURCE, sourceValues[index]);
                        host.invalidateThemeCache();
                        ToastUtils.showToast(
                                ctx,
                                LocalizedStringProvider.getInstance()
                                                .get(ctx, "network_source_changed")
                                        + " "
                                        + LocalizedStringProvider.getInstance()
                                                .get(ctx, sourceKeys[index]));
                    }
                });
    }

    public void showModuleThemeSelectDialog(final Activity act, final Context ctx) {
        final String[] themeValues = {
            ColorUtils.THEME_AUTO, ColorUtils.THEME_LIGHT, ColorUtils.THEME_DARK,
        };
        final String[] themeKeys = {
            "module_theme_auto", "module_theme_light", "module_theme_dark",
        };
        String savedTheme = host.getModuleTheme(ctx);
        int themeIdx = 0;
        for (int i = 0; i < themeValues.length; i++) {
            if (themeValues[i].equals(savedTheme)) {
                themeIdx = i;
                break;
            }
        }
        SettingsUI.showSelectDialog(
                act,
                "module_theme_title",
                themeKeys,
                themeIdx,
                new SettingsUI.OnSelectListener() {
                    @Override
                    public void onSelect(int index) {
                        PrefsUtils.putPrefString(ctx, Hook.KEY_MODULE_THEME, themeValues[index]);
                        SettingsUI.notifyThemeChanged(ctx);
                        ToastUtils.showToast(
                                ctx,
                                LocalizedStringProvider.getInstance()
                                                .get(ctx, "module_theme_changed")
                                        + " "
                                        + LocalizedStringProvider.getInstance()
                                                .get(ctx, themeKeys[index]));
                    }
                });
    }

    public void showViaVersionPage(final Context ctx, final boolean recommendOnly) {
        final Activity act = ActivityUtils.getActivityFrom(ctx);
        if (act == null) return;
        ViaVersionDetector.VersionInfo info = ViaVersionDetector.detectViaVersion(ctx);
        final int detectedVersionCode = (info != null) ? info.versionCode : -1;
        final int defaultVersionCode =
                findExactSupportedVersionCode(
                        ViaVersionDetector.getVersionName(detectedVersionCode));
        final ViewGroup[] contentRef = new ViewGroup[1];
        SettingsUI.showPage(
                act,
                "version_selector_title",
                "mapping_sync_config_title",
                new Runnable() {
                    @Override
                    public void run() {
                        performMappingSync(
                                ctx,
                                new Runnable() {
                                    @Override
                                    public void run() {
                                        if (contentRef[0] != null) {
                                            buildViaVersionList(
                                                    ctx,
                                                    contentRef[0],
                                                    act,
                                                    defaultVersionCode,
                                                    detectedVersionCode,
                                                    recommendOnly);
                                        }
                                    }
                                });
                    }
                },
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        contentRef[0] = content;
                        buildViaVersionList(
                                ctx,
                                content,
                                act,
                                defaultVersionCode,
                                detectedVersionCode,
                                recommendOnly);
                    }
                },
                recommendOnly);
    }

    private static int findExactSupportedVersionCode(String versionName) {
        if (versionName == null || versionName.isEmpty()) {
            return -1;
        }
        String[] names = ViaVersionDetector.getSupportedVersionNames();
        int[] codes = ViaVersionDetector.getSupportedVersionCodes();
        for (int i = 0; i < names.length && i < codes.length; i++) {
            if (versionName.equals(names[i])) {
                return codes[i];
            }
        }
        return -1;
    }

    public void buildViaVersionList(
            final Context ctx,
            final ViewGroup content,
            final Activity act,
            final int defaultVersionCode,
            final int detectedVersionCode,
            final boolean recommendOnly) {
        content.removeAllViews();
        SettingsList list = new SettingsList(act);

        final int[] versionCodes = ViaVersionDetector.getSupportedVersionCodes();
        final String[] versionNames = ViaVersionDetector.getSupportedVersionNames();
        final int count = Math.min(versionCodes.length, versionNames.length);

        for (int i = 0; i < count; i++) {
            final int code = versionCodes[i];
            final String name = versionNames[i];
            final boolean isRecommendedVersion =
                    (code == detectedVersionCode) || (code == defaultVersionCode);
            final boolean checked = !recommendOnly && isRecommendedVersion;
            final boolean recommend = recommendOnly && isRecommendedVersion;
            list.addRadioItem(
                    name,
                    checked,
                    recommend,
                    new Runnable() {
                        @Override
                        public void run() {
                            showViaVersionConfirmDialog(
                                    ctx,
                                    act,
                                    content,
                                    code,
                                    name,
                                    defaultVersionCode,
                                    detectedVersionCode,
                                    recommendOnly);
                        }
                    });
        }

        LogUtils.log(
                "[BetterVia] 版本页构建: detected="
                        + detectedVersionCode
                        + " default="
                        + defaultVersionCode
                        + " recommendOnly="
                        + recommendOnly
                        + " 行数="
                        + count);
        content.addView(
                list,
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    public void showViaVersionConfirmDialog(
            final Context ctx,
            final Activity act,
            final ViewGroup content,
            final int code,
            final String name,
            final int defaultVersionCode,
            final int detectedVersionCode,
            final boolean recommendOnly) {
        String msg =
                String.format(
                        LocalizedStringProvider.getInstance().get(ctx, "version_confirm_message"),
                        name);
        if (code != detectedVersionCode) {
            msg +=
                    "\n\n"
                            + LocalizedStringProvider.getInstance()
                                    .get(ctx, "version_confirm_warning");
        }
        SettingsUI.showMessageDialog(
                act,
                "version_confirm_title",
                (CharSequence) msg,
                null,
                false,
                "dialog_ok",
                "cancel",
                new Runnable() {
                    @Override
                    public void run() {
                        applyViaVersionSelection(ctx, code, name);
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        buildViaVersionList(
                                ctx,
                                content,
                                act,
                                defaultVersionCode,
                                detectedVersionCode,
                                recommendOnly);
                    }
                },
                null,
                false);
    }

    public void applyViaVersionSelection(final Context ctx, final int code, final String name) {
        Hook.selectedViaVersionCode = code;
        ViaClassMapping.setUserSelectedVersionCode(code);
        ViaClassMapping.clearCache();
        try {
            android.content.SharedPreferences.Editor ed = PrefsUtils.prefs(ctx).edit();
            ed.putInt(Hook.KEY_SELECTED_VIA_VERSION, code);
            ed.putBoolean("has_version_selection", true);
            ed.commit();
        } catch (Throwable t) {
            LogUtils.log("[BetterVia] 保存版本选择失败: " + t);
        }
        try {
            android.content.pm.PackageManager pm = ctx.getPackageManager();
            android.content.pm.PackageInfo pi = pm.getPackageInfo(ctx.getPackageName(), 0);
            ViaVersionDetector.VersionInfo vi = ViaVersionDetector.detectViaVersion(ctx);

            android.content.SharedPreferences.Editor ed = PrefsUtils.prefs(ctx).edit();
            if (vi != null) {
                ed.putInt(Hook.KEY_LAST_VIA_VERSION_CODE, vi.versionCode);
                ed.putString(Hook.KEY_LAST_VIA_VERSION_NAME, vi.versionName);
            }
            ed.putLong(Hook.KEY_LAST_VIA_UPDATE_TIME_V2, pi.lastUpdateTime);
            ed.commit();
        } catch (Throwable t) {
            LogUtils.log("[BetterVia] 保存Via版本信息失败: " + t);
        }
        ToastUtils.showToast(
                ctx, LocalizedStringProvider.getInstance().get(ctx, "startup_restart_hint"));
        LogUtils.log("[BetterVia] 用户在设置中选择的Via版本: " + name + " (code: " + code + ")");

        new Handler(Looper.getMainLooper())
                .postDelayed(
                        new Runnable() {
                            @Override
                            public void run() {
                                System.exit(0);
                            }
                        },
                        Hook.RESTART_VIA_DELAY_MS);
    }

    public void performMappingSync(final Context ctx) {
        performMappingSync(ctx, null);
    }

    public void performMappingSync(final Context ctx, final Runnable onSuccess) {
        MappingSyncHelper.syncMappingFromNetwork(
                ctx,
                new MappingSyncHelper.SyncCallback() {
                    @Override
                    public void onSuccess(int addedVersions) {
                        ToastUtils.showToast(
                                ctx,
                                String.format(
                                        LocalizedStringProvider.getInstance()
                                                .get(ctx, "mapping_sync_success"),
                                        addedVersions));
                        if (onSuccess != null) {
                            new Handler(Looper.getMainLooper()).post(onSuccess);
                        }
                    }

                    @Override
                    public void onFailed(String errorMessage) {
                        ToastUtils.showToast(
                                ctx,
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "mapping_sync_failed"));
                    }

                    @Override
                    public void onNoUpdate() {
                        ToastUtils.showToast(
                                ctx,
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "mapping_sync_no_update"));
                    }
                });
    }
}
