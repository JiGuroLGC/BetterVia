package pages;

import android.app.Activity;
import android.content.Context;
import android.view.*;
import android.widget.*;

import i18n.LocalizedStringProvider;

import ui.SettingsList;
import ui.SettingsUI;

import xposed.Hook;

public final class SearchCommandsPage {

    private SearchCommandsPage() {}

    public static void showSearchCommandsDialog(final Context ctx, Hook host) {
        final Activity act = Hook.getActivityFrom(ctx);
        if (act == null) return;
        SettingsUI.showPage(
                act,
                "search_commands_title",
                new SettingsUI.PageContentBuilder() {
                    @Override
                    public void build(ViewGroup content, final Activity act) {
                        SettingsList list = new SettingsList(act);
                        final String[][] commands = {
                            {"javascript:via.cmd(257);", "command_bookmark"},
                            {"javascript:via.cmd(514);", "command_search"},
                            {"javascript:via.cmd(515);", "command_unknown"},
                            {"javascript:via.cmd(516);", "command_print"},
                            {"javascript:via.cmd(517);", "command_adblock"},
                            {"v://log", "command_log"},
                            {"v://home", "command_home"},
                            {"v://skins", "command_skins"},
                            {"v://about", "command_about"},
                            {"v://search", "command_search_page"},
                            {"v://offline", "command_offline"},
                            {"v://history", "command_history"},
                            {"v://scanner", "command_scanner"},
                            {"v://bookmarks", "command_bookmarks_page"},
                            {"v://downloader", "command_downloader"},
                            {"v://readaloud", "command_readaloud"},
                            {"v://translator/translate?text=", "command_translator"},
                            {"history://", "command_history_page"},
                            {"folder://", "command_folder"}
                        };
                        for (int i = 0; i < commands.length; i++) {
                            final String command = commands[i][0];
                            list.addItemKeepRipple(
                                    commands[i][1],
                                    new Runnable() {
                                        @Override
                                        public void run() {
                                            host.copyToClipboard(act, command);
                                            Hook.jiguroMessageWithContext(
                                                    act,
                                                    LocalizedStringProvider.getInstance()
                                                            .get(act, "command_copied"));
                                        }
                                    });
                            list.updateItemText(list.getItemCount() - 1, command, true);
                        }
                        content.addView(
                                list,
                                new FrameLayout.LayoutParams(
                                        ViewGroup.LayoutParams.MATCH_PARENT,
                                        ViewGroup.LayoutParams.MATCH_PARENT));
                    }
                });
    }
}
