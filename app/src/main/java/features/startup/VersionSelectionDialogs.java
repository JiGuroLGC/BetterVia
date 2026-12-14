package features.startup;

import android.app.Activity;
import android.content.Context;

import i18n.LocalizedStringProvider;

import mapping.ViaVersionDetector;

import pages.SettingsPages;

import ui.SettingsUI;

import xposed.Hook;

public final class VersionSelectionDialogs {

    private VersionSelectionDialogs() {}

    public static void showVersionSelectionDialog(
            final Context ctx,
            final String currentVersion,
            final int savedVersionCode,
            final boolean isViaUpdated,
            final int currentVersionCode,
            final long currentUpdateTime,
            Hook host) {
        final Activity act = Hook.getActivityFrom(ctx);
        if (act == null) return;

        if (isViaUpdated) {
            Hook.putPrefBoolean(ctx, Hook.KEY_NEED_CLEAR_NETWORK_MAPPINGS, true);
            Hook.putPrefBoolean(ctx, Hook.KEY_SKIP_CLEAR_NETWORK_MAPPINGS, false);
            Hook.bvLog("[BetterVia] Via已更新，设置需要清理网络映射的标记");
        }

        final String detectedName =
                (currentVersion != null && !currentVersion.isEmpty())
                        ? currentVersion
                        : ViaVersionDetector.getVersionName(currentVersionCode);

        String body =
                String.format(
                        LocalizedStringProvider.getInstance().get(ctx, "version_dialog_body"),
                        detectedName);
        if (isViaUpdated) {
            body +=
                    "\n\n"
                            + LocalizedStringProvider.getInstance()
                                    .get(ctx, "version_selector_update_hint");
        }

        SettingsUI.showMessageDialog(
                act,
                "version_dialog_title",
                (CharSequence) body,
                null,
                false,
                "version_dialog_choose",
                "cancel",
                new Runnable() {
                    @Override
                    public void run() {
                        new SettingsPages(host).showViaVersionPage(ctx, true);
                    }
                },
                new Runnable() {
                    @Override
                    public void run() {
                        Hook.jiguroMessageWithContext(
                                ctx,
                                LocalizedStringProvider.getInstance()
                                        .get(ctx, "version_selector_cancel_hint"));
                    }
                },
                null,
                false,
                false);

        Hook.hasShownStartupDialog = true;
    }
}
