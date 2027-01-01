package i18n;

import android.content.Context;
import android.os.Build;

import utils.PrefsUtils;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class LocalizedStringProvider {

    private static LocalizedStringProvider instance;

    private Map<String, Map<String, String>> localizedStrings;

    private LocalizedStringProvider() {
        initializeLocalizedStrings();
    }

    public static LocalizedStringProvider getInstance() {
        if (instance == null) {
            instance = new LocalizedStringProvider();
        }
        return instance;
    }

    public static CharSequence buildSelectionSummary(Context ctx, String[] keys, boolean[] sel) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < keys.length; i++) {
            if (sel[i]) {
                if (sb.length() > 0) {
                    sb.append("、");
                }
                sb.append(getInstance().get(ctx, keys[i]));
            }
        }
        if (sb.length() == 0) {
            return getInstance().get(ctx, "random_ua_none_selected");
        }
        return sb.toString();
    }

    private void initializeLocalizedStrings() {
        localizedStrings = new HashMap<>();

        addLocalizedString("module_settings", "zh-CN", "模块");
        addLocalizedString("module_settings", "zh-TW", "模組");
        addLocalizedString("module_settings", "en", "Module");

        addLocalizedString("dialog_ok", "zh-CN", "确定");
        addLocalizedString("dialog_ok", "zh-TW", "确定");
        addLocalizedString("dialog_ok", "en", "OK");

        addLocalizedString("dialog_cancel", "zh-CN", "取消");
        addLocalizedString("dialog_cancel", "zh-TW", "取消");
        addLocalizedString("dialog_cancel", "en", "Cancel");

        addLocalizedString("dialog_back", "zh-CN", "返回");
        addLocalizedString("dialog_back", "zh-TW", "返回");
        addLocalizedString("dialog_back", "en", "Back");

        addLocalizedString("dialog_close", "zh-CN", "关闭");
        addLocalizedString("dialog_close", "zh-TW", "關閉");
        addLocalizedString("dialog_close", "en", "Close");

        addLocalizedString("category_basic", "zh-CN", "基础");
        addLocalizedString("category_basic", "zh-TW", "基礎");
        addLocalizedString("category_basic", "en", "Basic");

        addLocalizedString("category_appearance", "zh-CN", "外观");
        addLocalizedString("category_appearance", "zh-TW", "外觀");
        addLocalizedString("category_appearance", "en", "Appearance");

        addLocalizedString("category_privacy", "zh-CN", "隐私");
        addLocalizedString("category_privacy", "zh-TW", "隱私");
        addLocalizedString("category_privacy", "en", "Privacy");

        addLocalizedString("category_playback", "zh-CN", "播放");
        addLocalizedString("category_playback", "zh-TW", "播放");
        addLocalizedString("category_playback", "en", "Playback");

        addLocalizedString("category_repository", "zh-CN", "仓库");
        addLocalizedString("category_repository", "zh-TW", "倉庫");
        addLocalizedString("category_repository", "en", "Repository");

        addLocalizedString("category_other", "zh-CN", "其他");
        addLocalizedString("category_other", "zh-TW", "其他");
        addLocalizedString("category_other", "en", "Other");

        addLocalizedString("category_module", "zh-CN", "配置");
        addLocalizedString("category_module", "zh-TW", "配置");
        addLocalizedString("category_module", "en", "Config");

        addLocalizedString("category_placeholder_hint", "zh-CN", "该分类的设置项即将迁移到新界面");
        addLocalizedString("category_placeholder_hint", "zh-TW", "該分類的設置項即將遷移到新介面");
        addLocalizedString(
                "category_placeholder_hint",
                "en",
                "Settings in this category will be moved here soon");

        addLocalizedString("language_selection_dialog_title", "zh-CN", "语言选择");
        addLocalizedString("language_selection_dialog_title", "zh-TW", "語言選擇");
        addLocalizedString("language_selection_dialog_title", "en", "Language Selection");

        addLocalizedString("language_selection_subtitle", "zh-CN", "请选择您偏好的语言");
        addLocalizedString("language_selection_subtitle", "zh-TW", "請選擇您偏好的語言");
        addLocalizedString(
                "language_selection_subtitle", "en", "Please select your preferred language");

        addLocalizedString("language_selection_select", "zh-CN", "选择语言");
        addLocalizedString("language_selection_select", "zh-TW", "選擇語言");
        addLocalizedString("language_selection_select", "en", "Select Language");

        addLocalizedString("basic_settings_dialog_title", "zh-CN", "BetterVia 基础设置");
        addLocalizedString("basic_settings_dialog_title", "zh-TW", "BetterVia 基礎設置");
        addLocalizedString("basic_settings_dialog_title", "en", "BetterVia Basic Settings");

        addLocalizedString("basic_settings_subtitle", "zh-CN", "进行一些模块必要的基础设置");
        addLocalizedString("basic_settings_subtitle", "zh-TW", "進行一些模組必要的基礎設置");
        addLocalizedString(
                "basic_settings_subtitle",
                "en",
                "Make some necessary basic settings for the module");

        addLocalizedString("basic_settings_language_section", "zh-CN", "语言设置");
        addLocalizedString("basic_settings_language_section", "zh-TW", "語言設置");
        addLocalizedString("basic_settings_language_section", "en", "Language Settings");

        addLocalizedString("basic_settings_network_section", "zh-CN", "网络源设置");
        addLocalizedString("basic_settings_network_section", "zh-TW", "網路源設置");
        addLocalizedString("basic_settings_network_section", "en", "Network Source Settings");

        addLocalizedString("basic_settings_network_hint", "zh-CN", "选择用于下载配置文件的网络源");
        addLocalizedString("basic_settings_network_hint", "zh-TW", "選擇用於下載配置文件的網路源");
        addLocalizedString(
                "basic_settings_network_hint",
                "en",
                "Select the network source for downloading configuration files");

        addLocalizedString("user_agreement_dialog_title", "zh-CN", "BetterVia 用户协议");
        addLocalizedString("user_agreement_dialog_title", "zh-TW", "BetterVia 用戶協議");
        addLocalizedString("user_agreement_dialog_title", "en", "BetterVia User Agreement");

        addLocalizedString(
                "user_agreement_content",
                "zh-CN",
                "这是一份用户软件许可使用协议，在你使用 BetterVia"
                    + " 软件及其服务之前，请你务必认真阅读《用户协议》了解其详细信息。在确保您理解其内容含义后，再做出选择，一旦您选择了同意即代表您已经仔细阅读了用户协议并接受其内容条款。");
        addLocalizedString(
                "user_agreement_content",
                "zh-TW",
                "這是一份用戶軟件許可使用協議，在你使用 BetterVia"
                    + " 軟件及其服務之前，請你務必認真閱讀《用戶協議》了解其詳細信息。在確保您理解其內容含義後，再做出選擇，一旦您選擇了同意即代表您已經仔細閱讀了用戶協議並接受其內容條款。");
        addLocalizedString(
                "user_agreement_content",
                "en",
                "This is a user software license agreement. Before using BetterVia software and its"
                    + " services, please carefully read the 《User Agreement》 to understand its"
                    + " details. After ensuring you understand its meaning, make your choice. Once"
                    + " you choose to agree, it represents that you have carefully read and"
                    + " accepted the terms of the user agreement.");

        addLocalizedString("user_agreement_link_text", "zh-CN", "《用户协议》");
        addLocalizedString("user_agreement_link_text", "zh-TW", "《用戶協議》");
        addLocalizedString("user_agreement_link_text", "en", "《User Agreement》");

        addLocalizedString("user_agreement_reject", "zh-CN", "拒绝");
        addLocalizedString("user_agreement_reject", "zh-TW", "拒絕");
        addLocalizedString("user_agreement_reject", "en", "Reject");

        addLocalizedString("user_agreement_agree", "zh-CN", "同意");
        addLocalizedString("user_agreement_agree", "zh-TW", "同意");
        addLocalizedString("user_agreement_agree", "en", "Agree");

        addLocalizedString("user_agreement_reject_toast", "zh-CN", "模块已退出");
        addLocalizedString("user_agreement_reject_toast", "zh-TW", "模組已退出");
        addLocalizedString("user_agreement_reject_toast", "en", "The module has exited");

        addLocalizedString("user_agreement_checkbox", "zh-CN", "我已阅读并同意用户协议");
        addLocalizedString("user_agreement_checkbox", "zh-TW", "我已閱讀並同意用戶協議");
        addLocalizedString(
                "user_agreement_checkbox", "en", "I have read and agree to the User Agreement");

        addLocalizedString("user_agreement_loading", "zh-CN", "正在加载用户协议...");
        addLocalizedString("user_agreement_loading", "zh-TW", "正在加載用戶協議...");
        addLocalizedString("user_agreement_loading", "en", "Loading user agreement...");

        addLocalizedString("user_agreement_load_failed", "zh-CN", "加载用户协议失败，请检查网络连接");
        addLocalizedString("user_agreement_load_failed", "zh-TW", "加載用戶協議失敗，請檢查網路連接");
        addLocalizedString(
                "user_agreement_load_failed",
                "en",
                "Failed to load user agreement, please check network connection");

        addLocalizedString("risk_notice_title", "zh-CN", "风险提示与免责声明");
        addLocalizedString("risk_notice_title", "zh-TW", "風險提示與免責聲明");
        addLocalizedString("risk_notice_title", "en", "Risk Notice and Disclaimer");

        addLocalizedString(
                "risk_notice_content_builtin",
                "zh-CN",
                "BetterVia 检测到当前环境可能通过 LSPatch 等工具，以内置方式将本模块注入宿主应用。\n\n"
                    + "请注意：此类第三方打包版本并非我方官方发布或授权制作，其修改、分发及使用行为均与本模块开发者无关。此类版本可能存在未经授权的代码修改、隐私泄露、广告植入及其他安全风险，由此产生的一切后果须由使用者自行承担，本模块开发者不承担相关责任。\n\n"
                    + "本模块仅供个人学习与研究使用，禁止未经授权的修改、转载、分发及商业用途。同时，我们尊重宿主应用及其原作者的知识产权与合法权益，不认可或支持任何侵犯原作者权益的行为。\n\n"
                    + "继续使用即表示您已阅读、理解并同意上述声明。");
        addLocalizedString(
                "risk_notice_content_builtin",
                "zh-TW",
                "BetterVia 偵測到目前環境可能透過 LSPatch 等工具，以內建方式將本模組注入宿主應用。\n\n"
                    + "請注意：此類第三方打包版本並非我方官方發佈或授權製作，其修改、分發及使用行為均與本模組開發者無關。此類版本可能存在未經授權的程式碼修改、隱私洩露、廣告植入及其他安全風險，由此產生的一切後果須由使用者自行承擔，本模組開發者不承擔相關責任。\n\n"
                    + "本模組僅供個人學習與研究使用，禁止未經授權的修改、轉載、分發及商業用途。同時，我們尊重宿主應用及其原作者的智慧財產權與合法權益，不認可或支持任何侵犯原作者權益的行為。\n\n"
                    + "繼續使用即表示您已閱讀、理解並同意上述聲明。");
        addLocalizedString(
                "risk_notice_content_builtin",
                "en",
                "BetterVia detected that this environment may have injected this module into the"
                    + " host app in built-in mode through tools such as LSPatch.\n\n"
                    + "Please note: such third-party packaged builds are not officially released or"
                    + " authorized by us, and their modification, distribution and use are"
                    + " unrelated to the module developer. They may contain unauthorized code"
                    + " changes, privacy leaks, adware and other security risks; all consequences"
                    + " arising from them shall be borne by the user, and the module developer"
                    + " bears no liability.\n\n"
                    + "This module is for personal study and research only. Unauthorized"
                    + " modification, redistribution, repackaging and commercial use are"
                    + " prohibited. We respect the intellectual property and legitimate rights of"
                    + " the host app and its original authors, and do not endorse or support any"
                    + " behavior that infringes their rights.\n\n"
                    + "By continuing, you confirm that you have read, understood and agreed to the"
                    + " above.");

        addLocalizedString(
                "risk_notice_content_modified",
                "zh-CN",
                "BetterVia 检测到当前环境可能存在修改痕迹，并非官方版本宿主应用。\n\n"
                    + "请注意：此类第三方打包版本并非我方官方发布或授权制作，其修改、分发及使用行为均与本模块开发者无关。此类版本可能存在未经授权的代码修改、隐私泄露、广告植入及其他安全风险，由此产生的一切后果须由使用者自行承担，本模块开发者不承担相关责任。\n\n"
                    + "本模块仅供个人学习与研究使用，禁止未经授权的修改、转载、分发及商业用途。同时，我们尊重宿主应用及其原作者的知识产权与合法权益，不认可或支持任何侵犯原作者权益的行为。\n\n"
                    + "继续使用即表示您已阅读、理解并同意上述声明。");
        addLocalizedString(
                "risk_notice_content_modified",
                "zh-TW",
                "BetterVia 偵測到目前環境可能存在修改痕跡，並非官方版本宿主應用。\n\n"
                    + "請注意：此類第三方打包版本並非我方官方發佈或授權製作，其修改、分發及使用行為均與本模組開發者無關。此類版本可能存在未經授權的程式碼修改、隱私洩露、廣告植入及其他安全風險，由此產生的一切後果須由使用者自行承擔，本模組開發者不承擔相關責任。\n\n"
                    + "本模組僅供個人學習與研究使用，禁止未經授權的修改、轉載、分發及商業用途。同時，我們尊重宿主應用及其原作者的智慧財產權與合法權益，不認可或支持任何侵犯原作者權益的行為。\n\n"
                    + "繼續使用即表示您已閱讀、理解並同意上述聲明。");
        addLocalizedString(
                "risk_notice_content_modified",
                "en",
                "BetterVia detected possible modification traces in this environment; the host app"
                    + " does not appear to be an official build.\n\n"
                    + "Please note: such third-party packaged builds are not officially released or"
                    + " authorized by us, and their modification, distribution and use are"
                    + " unrelated to the module developer. They may contain unauthorized code"
                    + " changes, privacy leaks, adware and other security risks; all consequences"
                    + " arising from them shall be borne by the user, and the module developer"
                    + " bears no liability.\n\n"
                    + "This module is for personal study and research only. Unauthorized"
                    + " modification, redistribution, repackaging and commercial use are"
                    + " prohibited. We respect the intellectual property and legitimate rights of"
                    + " the host app and its original authors, and do not endorse or support any"
                    + " behavior that infringes their rights.\n\n"
                    + "By continuing, you confirm that you have read, understood and agreed to the"
                    + " above.");

        addLocalizedString("risk_notice_checkbox", "zh-CN", "我已阅读、理解并同意上述声明");
        addLocalizedString("risk_notice_checkbox", "zh-TW", "我已閱讀、理解並同意上述聲明");
        addLocalizedString(
                "risk_notice_checkbox", "en", "I have read, understood and agree to the above");

        addLocalizedString("language_title", "zh-CN", "语言设置");
        addLocalizedString("language_title", "zh-TW", "语言设置");
        addLocalizedString("language_title", "en", "Language");

        addLocalizedString("language_auto", "zh-CN", "自动选择语言");
        addLocalizedString("language_auto", "zh-TW", "自动选择语言");
        addLocalizedString("language_auto", "en", "Auto Select Language");

        addLocalizedString("language_zh_cn", "zh-CN", "简体中文");
        addLocalizedString("language_zh_cn", "zh-TW", "简体中文");
        addLocalizedString("language_zh_cn", "en", "Simplified Chinese");

        addLocalizedString("language_zh_tw", "zh-CN", "繁體中文");
        addLocalizedString("language_zh_tw", "zh-TW", "繁體中文");
        addLocalizedString("language_zh_tw", "en", "Traditional Chinese");

        addLocalizedString("language_en", "zh-CN", "English");
        addLocalizedString("language_en", "zh-TW", "English");
        addLocalizedString("language_en", "en", "English");

        addLocalizedString("toast_language_auto", "zh-CN", "已设置为自动选择语言");
        addLocalizedString("toast_language_auto", "zh-TW", "已设置为自动选择语言");
        addLocalizedString("toast_language_auto", "en", "Set to auto select language");

        addLocalizedString("toast_language_zh_cn", "zh-CN", "已设置为简体中文");
        addLocalizedString("toast_language_zh_cn", "zh-TW", "已设置为简体中文");
        addLocalizedString("toast_language_zh_cn", "en", "Set to Simplified Chinese");

        addLocalizedString("toast_language_zh_tw", "zh-CN", "已設置為繁體中文");
        addLocalizedString("toast_language_zh_tw", "zh-TW", "已設置為繁體中文");
        addLocalizedString("toast_language_zh_tw", "en", "Set to Traditional Chinese");

        addLocalizedString("toast_language_en", "zh-CN", "Set to English");
        addLocalizedString("toast_language_en", "zh-TW", "Set to English");
        addLocalizedString("toast_language_en", "en", "Set to English");

        addLocalizedString("whitelist_switch", "zh-CN", "解除白名单限制");
        addLocalizedString("whitelist_switch", "zh-TW", "解除白名單限制");
        addLocalizedString("whitelist_switch", "en", "Bypass Whitelist");

        addLocalizedString("whitelist_hint", "zh-CN", "解除某些网站的资源嗅探、广告拦截和脚本限制");
        addLocalizedString("whitelist_hint", "zh-TW", "解除某些網站的資源嗅探、廣告攔截和腳本限制");
        addLocalizedString(
                "whitelist_hint",
                "en",
                "Unblock resource sniffing, ad blocking and script restrictions for certain"
                    + " websites");

        addLocalizedString("whitelist_page_title", "zh-CN", "解除白名单限制");
        addLocalizedString("whitelist_page_title", "zh-TW", "解除白名單限制");
        addLocalizedString("whitelist_page_title", "en", "Bypass Whitelist");

        addLocalizedString("whitelist_config", "zh-CN", "白名单配置加载");
        addLocalizedString("whitelist_config", "zh-TW", "白名單設定載入");
        addLocalizedString("whitelist_config", "en", "Whitelist config loading");
        addLocalizedString("whitelist_config_hint", "zh-CN", "阻止 Via 解析白名单配置");
        addLocalizedString("whitelist_config_hint", "zh-TW", "阻止 Via 解析白名單設定");
        addLocalizedString(
                "whitelist_config_hint", "en", "Block Via from parsing whitelist config");

        addLocalizedString("whitelist_core", "zh-CN", "核心域名匹配");
        addLocalizedString("whitelist_core", "zh-TW", "核心網域比對");
        addLocalizedString("whitelist_core", "en", "Core domain matching");
        addLocalizedString("whitelist_core_hint", "zh-CN", "使域名匹配判定恒为不在白名单");
        addLocalizedString("whitelist_core_hint", "zh-TW", "使網域比對判定恆為不在白名單");
        addLocalizedString(
                "whitelist_core_hint", "en", "Always treat the domain as not whitelisted");

        addLocalizedString("whitelist_sniff", "zh-CN", "资源嗅探白名单");
        addLocalizedString("whitelist_sniff", "zh-TW", "資源嗅探白名單");
        addLocalizedString("whitelist_sniff", "en", "Resource sniffing whitelist");
        addLocalizedString("whitelist_sniff_hint", "zh-CN", "解除资源嗅探的白名单限制");
        addLocalizedString("whitelist_sniff_hint", "zh-TW", "解除資源嗅探的白名單限制");
        addLocalizedString("whitelist_sniff_hint", "en", "Bypass the resource sniffing whitelist");

        addLocalizedString("whitelist_download", "zh-CN", "下载功能白名单");
        addLocalizedString("whitelist_download", "zh-TW", "下載功能白名單");
        addLocalizedString("whitelist_download", "en", "Download whitelist");
        addLocalizedString("whitelist_download_hint", "zh-CN", "解除下载功能的白名单限制");
        addLocalizedString("whitelist_download_hint", "zh-TW", "解除下載功能的白名單限制");
        addLocalizedString("whitelist_download_hint", "en", "Bypass the download whitelist");

        addLocalizedString("whitelist_script", "zh-CN", "脚本白名单");
        addLocalizedString("whitelist_script", "zh-TW", "腳本白名單");
        addLocalizedString("whitelist_script", "en", "Script whitelist");
        addLocalizedString("whitelist_script_hint", "zh-CN", "解除脚本运行的白名单限制");
        addLocalizedString("whitelist_script_hint", "zh-TW", "解除腳本執行的白名單限制");
        addLocalizedString("whitelist_script_hint", "en", "Bypass the script whitelist");

        addLocalizedString("whitelist_ad", "zh-CN", "广告豁免白名单");
        addLocalizedString("whitelist_ad", "zh-TW", "廣告豁免白名單");
        addLocalizedString("whitelist_ad", "en", "Ad-exemption whitelist");
        addLocalizedString("whitelist_ad_hint", "zh-CN", "解除广告豁免的白名单限制");
        addLocalizedString("whitelist_ad_hint", "zh-TW", "解除廣告豁免的白名單限制");
        addLocalizedString("whitelist_ad_hint", "en", "Bypass the ad-exemption whitelist");

        addLocalizedString("hook_success_message", "zh-CN", "領域展開，りょういきてんかい !");
        addLocalizedString("hook_success_message", "zh-TW", "領域展開，りょういきてんかい !");
        addLocalizedString("hook_success_message", "en", "Field Expansion，りょういきてんかい !");

        addLocalizedString("component_block_title", "zh-CN", "屏蔽组件");
        addLocalizedString("component_block_title", "zh-TW", "屏蔽組件");
        addLocalizedString("component_block_title", "en", "Block Components");

        addLocalizedString("component_block_config", "zh-CN", "配置");
        addLocalizedString("component_block_config", "zh-TW", "配置");
        addLocalizedString("component_block_config", "en", "Configure");

        addLocalizedString("component_block_hint", "zh-CN", "点击配置要屏蔽的组件");
        addLocalizedString("component_block_hint", "zh-TW", "點擊配置要屏蔽的組件");
        addLocalizedString("component_block_hint", "en", "Click to configure components to block");

        addLocalizedString("component_block_dialog_title", "zh-CN", "选择要屏蔽的组件");
        addLocalizedString("component_block_dialog_title", "zh-TW", "選擇要屏蔽的組件");
        addLocalizedString("component_block_dialog_title", "en", "Select Components to Block");

        addLocalizedString("component_block_saved", "zh-CN", "设置已保存");
        addLocalizedString("component_block_saved", "zh-TW", "設置已保存");
        addLocalizedString("component_block_saved", "en", "Settings saved");

        addLocalizedString("component_update", "zh-CN", "检查更新");
        addLocalizedString("component_update", "zh-TW", "检查更新");
        addLocalizedString("component_update", "en", "检查更新");

        addLocalizedString("component_telegram", "zh-CN", "加入 Telegram 群组");
        addLocalizedString("component_telegram", "zh-TW", "加入 Telegram 群组");
        addLocalizedString("component_telegram", "en", "加入 Telegram 群组");

        addLocalizedString("component_qq", "zh-CN", "加入 QQ 群组");
        addLocalizedString("component_qq", "zh-TW", "加入 QQ 群组");
        addLocalizedString("component_qq", "en", "加入 QQ 群组");

        addLocalizedString("component_email", "zh-CN", "通过邮件联系我");
        addLocalizedString("component_email", "zh-TW", "通过邮件联系我");
        addLocalizedString("component_email", "en", "通过邮件联系我");

        addLocalizedString("component_wechat", "zh-CN", "微信公众号");
        addLocalizedString("component_wechat", "zh-TW", "微信公众号");
        addLocalizedString("component_wechat", "en", "微信公众号");

        addLocalizedString("component_donate", "zh-CN", "捐助我们");
        addLocalizedString("component_donate", "zh-TW", "捐助我们");
        addLocalizedString("component_donate", "en", "捐助我们");

        addLocalizedString("component_assist", "zh-CN", "协助翻译");
        addLocalizedString("component_assist", "zh-TW", "协助翻译");
        addLocalizedString("component_assist", "en", "协助翻译");

        addLocalizedString("component_agreement", "zh-CN", "使用协议");
        addLocalizedString("component_agreement", "zh-TW", "使用协议");
        addLocalizedString("component_agreement", "en", "使用协议");

        addLocalizedString("component_privacy", "zh-CN", "隐私政策");
        addLocalizedString("component_privacy", "zh-TW", "隐私政策");
        addLocalizedString("component_privacy", "en", "隐私政策");

        addLocalizedString("component_opensource", "zh-CN", "开源许可协议");
        addLocalizedString("component_opensource", "zh-TW", "开源许可协议");
        addLocalizedString("component_opensource", "en", "开源许可协议");

        addLocalizedString("component_icp", "zh-CN", "备案号");
        addLocalizedString("component_icp", "zh-TW", "备案号");
        addLocalizedString("component_icp", "en", "备案号");

        addLocalizedString("eye_protection_switch", "zh-CN", "护眼模式");
        addLocalizedString("eye_protection_switch", "zh-TW", "護眼模式");
        addLocalizedString("eye_protection_switch", "en", "Eye Protection Mode");

        addLocalizedString("modern_plan_title", "zh-CN", "现代悬浮 (实验)");
        addLocalizedString("modern_plan_title", "zh-TW", "現代懸浮 (實驗)");
        addLocalizedString("modern_plan_title", "en", "Modern Floating (Experimental)");
        addLocalizedString("modern_plan_hint", "zh-CN", "使主页各栏及窗口悬浮，引入现代风格");
        addLocalizedString("modern_plan_hint", "zh-TW", "使主頁各欄及視窗懸浮，引入現代風格");
        addLocalizedString(
                "modern_plan_hint",
                "en",
                "Make the columns and windows on the homepage float to give it a modern look");

        addLocalizedString("glass_enable", "zh-CN", "启用现代悬浮");
        addLocalizedString("glass_enable", "zh-TW", "啟用現代懸浮");
        addLocalizedString("glass_enable", "en", "Enable modern floating");
        addLocalizedString("glass_hint", "zh-CN", "工具条与搜索栏改为悬浮圆角卡片");
        addLocalizedString("glass_hint", "zh-TW", "工具列與搜尋列改為懸浮圓角卡片");
        addLocalizedString("glass_hint", "en", "Toolbar and search bar as floating rounded cards");
        addLocalizedString("glass_notes_title", "zh-CN", "注意事项");
        addLocalizedString("glass_notes_title", "zh-TW", "注意事項");
        addLocalizedString("glass_notes_title", "en", "Notes");
        addLocalizedString(
                "glass_notes_content",
                "zh-CN",
                "• 该功能还处于测试阶段，可能还不支持旧版本，同时出现很多适配性问题，敬请见谅\n"
                        + "• 修改完下方设置或者在 Via 中修改工具栏样式后，要立刻重启才能够生效\n"
                        + "• 感谢酷安大佬 @上班摸鱼下班炸鱼 提供部分代码和思路");
        addLocalizedString(
                "glass_notes_content",
                "zh-TW",
                "• 該功能還處於測試階段，可能還不支援舊版本，同時出現很多適配性問題，敬請見諒\n"
                        + "• 修改完下方設定或者在 Via 中修改工具列樣式後，要立刻重啟才能夠生效\n"
                        + "• 感謝酷安大佬 @上班摸鱼下班炸鱼 提供部分代碼和思路");
        addLocalizedString(
                "glass_notes_content",
                "en",
                "• This feature is still in the testing phase and may not yet support older"
                    + " versions; there may also be many compatibility issues. We appreciate your"
                    + " understanding.\n"
                    + "• After modifying the settings below or changing the toolbar style in Via,"
                    + " you must restart immediately for the changes to take effect.\n"
                    + "• Thanks to CoolAPK developer @上班摸鱼下班炸鱼 for providing some of the code and"
                    + " ideas.");
        addLocalizedString("glass_advanced", "zh-CN", "高级");
        addLocalizedString("glass_advanced", "zh-TW", "進階");
        addLocalizedString("glass_advanced", "en", "Advanced");

        addLocalizedString("glass_opacity", "zh-CN", "底色不透明度");
        addLocalizedString("glass_opacity", "zh-TW", "底色不透明度");
        addLocalizedString("glass_opacity", "en", "Tint opacity");
        addLocalizedString("glass_radius", "zh-CN", "圆角");
        addLocalizedString("glass_radius", "zh-TW", "圓角");
        addLocalizedString("glass_radius", "en", "Corner radius");
        addLocalizedString("glass_curve", "zh-CN", "G2 曲线形状");
        addLocalizedString("glass_curve", "zh-TW", "G2 曲線形狀");
        addLocalizedString("glass_curve", "en", "G2 corner curve");
        addLocalizedString("glass_side", "zh-CN", "左右留白");
        addLocalizedString("glass_side", "zh-TW", "左右留白");
        addLocalizedString("glass_side", "en", "Side margin");
        addLocalizedString("glass_top", "zh-CN", "上条上方间距");
        addLocalizedString("glass_top", "zh-TW", "上條上方間距");
        addLocalizedString("glass_top", "en", "Top bar offset");
        addLocalizedString("glass_gap", "zh-CN", "底部留白");
        addLocalizedString("glass_gap", "zh-TW", "底部留白");
        addLocalizedString("glass_gap", "en", "Bottom margin");
        addLocalizedString("glass_top_extra", "zh-CN", "上条额外高度");
        addLocalizedString("glass_top_extra", "zh-TW", "上條額外高度");
        addLocalizedString("glass_top_extra", "en", "Top bar extra height");
        addLocalizedString("glass_bottom_extra", "zh-CN", "下条额外高度");
        addLocalizedString("glass_bottom_extra", "zh-TW", "下條額外高度");
        addLocalizedString("glass_bottom_extra", "en", "Bottom bar extra height");
        addLocalizedString("glass_search_height", "zh-CN", "输入卡片高度");
        addLocalizedString("glass_search_height", "zh-TW", "輸入卡片高度");
        addLocalizedString("glass_search_height", "en", "Search card height");
        addLocalizedString("glass_shadow_top_size", "zh-CN", "上条阴影范围");
        addLocalizedString("glass_shadow_top_size", "zh-TW", "上條陰影範圍");
        addLocalizedString("glass_shadow_top_size", "en", "Top bar shadow spread");
        addLocalizedString("glass_shadow_bottom_size", "zh-CN", "下条阴影范围");
        addLocalizedString("glass_shadow_bottom_size", "zh-TW", "下條陰影範圍");
        addLocalizedString("glass_shadow_bottom_size", "en", "Bottom bar shadow spread");
        addLocalizedString("glass_reset", "zh-CN", "恢复默认外观");
        addLocalizedString("glass_reset", "zh-TW", "恢復預設外觀");
        addLocalizedString("glass_reset", "en", "Reset appearance");
        addLocalizedString("glass_reset_done", "zh-CN", "已恢复默认外观");
        addLocalizedString("glass_reset_done", "zh-TW", "已恢復預設外觀");
        addLocalizedString("glass_reset_done", "en", "Appearance reset");

        addLocalizedString("glass_warn_title", "zh-CN", "版本不兼容提示");
        addLocalizedString("glass_warn_title", "zh-TW", "版本不相容提示");
        addLocalizedString("glass_warn_title", "en", "Version Incompatibility Warning");
        addLocalizedString(
                "glass_warn_msg",
                "zh-CN",
                "当前 Via 版本低于 7.4.1。现代悬浮仍在测试中，暂不支持较低版本，请升级 Via 或切换映射版本后再试。");
        addLocalizedString(
                "glass_warn_msg",
                "zh-TW",
                "當前 Via 版本低於 7.4.1。現代懸浮仍在測試中，暫不支援較低版本，請升級 Via 或切換映射版本後再試。");
        addLocalizedString(
                "glass_warn_msg",
                "en",
                "The current Via version is below 7.4.1. Modern Floating is still in testing and"
                    + " does not support older versions yet. Update Via or switch the mapping"
                    + " version and try again.");
        addLocalizedString("glass_disclaimer_title", "zh-CN", "使用前请确认");
        addLocalizedString("glass_disclaimer_title", "zh-TW", "使用前請確認");
        addLocalizedString("glass_disclaimer_title", "en", "Before You Continue");
        addLocalizedString(
                "glass_disclaimer_msg",
                "zh-CN",
                "现代悬浮仍在测试阶段，开启后可能出现明显卡顿、掉帧或界面错位等异常，且不同 Via 版本表现可能不一致。确认开启？");
        addLocalizedString(
                "glass_disclaimer_msg",
                "zh-TW",
                "現代懸浮仍在測試階段，開啟後可能出現明顯卡頓、掉幀或介面錯位等異常，且不同 Via 版本表現可能不一致。確認開啟？");
        addLocalizedString(
                "glass_disclaimer_msg",
                "en",
                "Modern Floating is still in testing. Enabling it may cause noticeable lag, dropped"
                    + " frames or layout glitches, and behavior may differ between Via versions."
                    + " Enable it?");

        addLocalizedString("glass_auto", "zh-CN", "自动");
        addLocalizedString("glass_auto", "zh-TW", "自動");
        addLocalizedString("glass_auto", "en", "Auto");

        addLocalizedString("glass_section_material", "zh-CN", "材质");
        addLocalizedString("glass_section_material", "zh-TW", "材質");
        addLocalizedString("glass_section_material", "en", "Material");
        addLocalizedString("glass_section_shape", "zh-CN", "形状");
        addLocalizedString("glass_section_shape", "zh-TW", "形狀");
        addLocalizedString("glass_section_shape", "en", "Shape");
        addLocalizedString("glass_section_layout", "zh-CN", "布局");
        addLocalizedString("glass_section_layout", "zh-TW", "佈局");
        addLocalizedString("glass_section_layout", "en", "Layout");
        addLocalizedString("glass_section_depth", "zh-CN", "立体与阴影");
        addLocalizedString("glass_section_depth", "zh-TW", "立體與陰影");
        addLocalizedString("glass_section_depth", "en", "Depth and shadow");
        addLocalizedString("glass_section_menu", "zh-CN", "菜单卡片");
        addLocalizedString("glass_section_menu", "zh-TW", "選單卡片");
        addLocalizedString("glass_section_menu", "en", "Menu card");

        addLocalizedString("glass_section_link", "zh-CN", "外观联动");
        addLocalizedString("glass_section_link", "zh-TW", "外觀聯動");
        addLocalizedString("glass_section_link", "en", "Appearance link");

        addLocalizedString("glass_follow_transparent", "zh-CN", "统一卡片底色");
        addLocalizedString("glass_follow_transparent", "zh-TW", "統一卡片底色");
        addLocalizedString("glass_follow_transparent", "en", "Unify card background");

        addLocalizedString("glass_follow_transparent_hint", "zh-CN", "把 Via 弹出的标签卡片与模块卡片统一为同一底色");
        addLocalizedString("glass_follow_transparent_hint", "zh-TW", "把 Via 彈出的標籤卡片與模組卡片統一為同一底色");
        addLocalizedString(
                "glass_follow_transparent_hint",
                "en",
                "Use one background color for Via's tab cards and the module card");
        addLocalizedString("glass_section_anim", "zh-CN", "动画");
        addLocalizedString("glass_section_anim", "zh-TW", "動畫");
        addLocalizedString("glass_section_anim", "en", "Animation");

        addLocalizedString("glass_shadow_top_density", "zh-CN", "上条阴影浓度");
        addLocalizedString("glass_shadow_top_density", "zh-TW", "上條陰影濃度");
        addLocalizedString("glass_shadow_top_density", "en", "Top bar shadow density");
        addLocalizedString("glass_shadow_bottom_density", "zh-CN", "下条阴影浓度");
        addLocalizedString("glass_shadow_bottom_density", "zh-TW", "下條陰影濃度");
        addLocalizedString("glass_shadow_bottom_density", "en", "Bottom bar shadow density");
        addLocalizedString("glass_menu_width", "zh-CN", "菜单卡片宽度");
        addLocalizedString("glass_menu_width", "zh-TW", "選單卡片寬度");
        addLocalizedString("glass_menu_width", "en", "Menu card width");
        addLocalizedString("glass_menu_height", "zh-CN", "菜单卡片高度");
        addLocalizedString("glass_menu_height", "zh-TW", "選單卡片高度");
        addLocalizedString("glass_menu_height", "en", "Menu card height");

        addLocalizedString("glass_menu_anim_in", "zh-CN", "菜单弹出时长");
        addLocalizedString("glass_menu_anim_in", "zh-TW", "選單彈出時長");
        addLocalizedString("glass_menu_anim_in", "en", "Menu enter duration");
        addLocalizedString("glass_menu_anim_out", "zh-CN", "菜单收回时长");
        addLocalizedString("glass_menu_anim_out", "zh-TW", "選單收回時長");
        addLocalizedString("glass_menu_anim_out", "en", "Menu exit duration");
        addLocalizedString("glass_menu_anim_scale", "zh-CN", "菜单起始缩放");
        addLocalizedString("glass_menu_anim_scale", "zh-TW", "選單起始縮放");
        addLocalizedString("glass_menu_anim_scale", "en", "Menu start scale");
        addLocalizedString("glass_menu_anim_offset", "zh-CN", "菜单起始位移");
        addLocalizedString("glass_menu_anim_offset", "zh-TW", "選單起始位移");
        addLocalizedString("glass_menu_anim_offset", "en", "Menu start offset");
        addLocalizedString("glass_panel_anim_in", "zh-CN", "书签卡片弹出时长");
        addLocalizedString("glass_panel_anim_in", "zh-TW", "書籤卡片彈出時長");
        addLocalizedString("glass_panel_anim_in", "en", "Bookmark card enter duration");
        addLocalizedString("glass_panel_anim_out", "zh-CN", "书签卡片收回时长");
        addLocalizedString("glass_panel_anim_out", "zh-TW", "書籤卡片收回時長");
        addLocalizedString("glass_panel_anim_out", "en", "Bookmark card exit duration");
        addLocalizedString("glass_panel_anim_scale", "zh-CN", "书签卡片起始缩放");
        addLocalizedString("glass_panel_anim_scale", "zh-TW", "書籤卡片起始縮放");
        addLocalizedString("glass_panel_anim_scale", "en", "Bookmark card start scale");
        addLocalizedString("glass_panel_anim_offset", "zh-CN", "书签卡片起始位移");
        addLocalizedString("glass_panel_anim_offset", "zh-TW", "書籤卡片起始位移");
        addLocalizedString("glass_panel_anim_offset", "en", "Bookmark card start offset");
        addLocalizedString("glass_search_anim_in", "zh-CN", "搜索卡片弹出时长");
        addLocalizedString("glass_search_anim_in", "zh-TW", "搜尋卡片彈出時長");
        addLocalizedString("glass_search_anim_in", "en", "Search card enter duration");
        addLocalizedString("glass_search_anim_out", "zh-CN", "搜索卡片收回时长");
        addLocalizedString("glass_search_anim_out", "zh-TW", "搜尋卡片收起時長");
        addLocalizedString("glass_search_anim_out", "en", "Search card exit duration");
        addLocalizedString("glass_search_anim_scale", "zh-CN", "搜索卡片起始缩放");
        addLocalizedString("glass_search_anim_scale", "zh-TW", "搜尋卡片起始縮放");
        addLocalizedString("glass_search_anim_scale", "en", "Search card start scale");
        addLocalizedString("glass_search_anim_rise", "zh-CN", "搜索卡片升降幅度");
        addLocalizedString("glass_search_anim_rise", "zh-TW", "搜尋卡片升降幅度");
        addLocalizedString("glass_search_anim_rise", "en", "Search card rise");

        addLocalizedString("eye_protection_hint", "zh-CN", "屏幕偏暖，减少蓝光对眼睛的伤害");
        addLocalizedString("eye_protection_hint", "zh-TW", "屏幕偏暖，減少藍光對眼睛的傷害");
        addLocalizedString(
                "eye_protection_hint",
                "en",
                "The screen is warmer to reduce the damage of blue light to the eyes");

        addLocalizedString("eye_protection_config", "zh-CN", "护眼调节");
        addLocalizedString("eye_protection_config", "zh-TW", "護眼調節");
        addLocalizedString("eye_protection_config", "en", "Eye Protection Adjust");

        addLocalizedString("eye_protection_config_btn", "zh-CN", "配置");
        addLocalizedString("eye_protection_config_btn", "zh-TW", "配置");
        addLocalizedString("eye_protection_config_btn", "en", "Configure");

        addLocalizedString("eye_protection_config_hint", "zh-CN", "点击调节色温和纸质纹理");
        addLocalizedString("eye_protection_config_hint", "zh-TW", "點擊調節色溫和紙質紋理");
        addLocalizedString(
                "eye_protection_config_hint",
                "en",
                "Click to adjust temperature and paper texture");

        addLocalizedString("eye_protection_config_dialog_title", "zh-CN", "护眼调节");
        addLocalizedString("eye_protection_config_dialog_title", "zh-TW", "護眼調節");
        addLocalizedString("eye_protection_config_dialog_title", "en", "Eye Protection Adjust");

        addLocalizedString("eye_protection_config_subtitle", "zh-CN", "护眼模式设置");
        addLocalizedString("eye_protection_config_subtitle", "zh-TW", "護眼模式設置");
        addLocalizedString("eye_protection_config_subtitle", "en", "Eye Protection Settings");

        addLocalizedString("eye_protection_temperature", "zh-CN", "色温调节");
        addLocalizedString("eye_protection_temperature", "zh-TW", "色溫調節");
        addLocalizedString("eye_protection_temperature", "en", "Color Temperature");

        addLocalizedString("eye_protection_texture", "zh-CN", "纸质纹理");
        addLocalizedString("eye_protection_texture", "zh-TW", "紙質紋理");
        addLocalizedString("eye_protection_texture", "en", "Paper Texture");

        addLocalizedString("eye_protection_cold", "zh-CN", "偏冷");
        addLocalizedString("eye_protection_cold", "zh-TW", "偏冷");
        addLocalizedString("eye_protection_cold", "en", "Cool");

        addLocalizedString("eye_protection_warm", "zh-CN", "偏暖");
        addLocalizedString("eye_protection_warm", "zh-TW", "偏暖");
        addLocalizedString("eye_protection_warm", "en", "Warm");

        addLocalizedString("eye_protection_smooth", "zh-CN", "光滑");
        addLocalizedString("eye_protection_smooth", "zh-TW", "光滑");
        addLocalizedString("eye_protection_smooth", "en", "Smooth");

        addLocalizedString("eye_protection_rough", "zh-CN", "粗糙");
        addLocalizedString("eye_protection_rough", "zh-TW", "粗糙");
        addLocalizedString("eye_protection_rough", "en", "Rough");

        addLocalizedString("eye_protection_preview_title", "zh-CN", "效果预览");
        addLocalizedString("eye_protection_preview_title", "zh-TW", "效果預覽");
        addLocalizedString("eye_protection_preview_title", "en", "Preview");

        addLocalizedString("eye_protection_sample_text", "zh-CN", "乘风更驾飞帆去，要看夜潮生海门。");
        addLocalizedString("eye_protection_sample_text", "zh-TW", "乘風更駕飛帆去，要看夜潮生海門。");
        addLocalizedString("eye_protection_sample_text", "en", "This is sample text .");

        addLocalizedString("eye_protection_preview_hint", "zh-CN", "开启护眼模式后可实时预览效果");
        addLocalizedString("eye_protection_preview_hint", "zh-TW", "開啟護眼模式後可實時預覽效果");
        addLocalizedString(
                "eye_protection_preview_hint",
                "en",
                "Real-time preview available when eye protection is enabled");

        addLocalizedString("eye_protection_config_saved", "zh-CN", "护眼设置已保存");
        addLocalizedString("eye_protection_config_saved", "zh-TW", "護眼設置已保存");
        addLocalizedString("eye_protection_config_saved", "en", "Eye protection settings saved");

        addLocalizedString("block_google_switch", "zh-CN", "超级隐身");
        addLocalizedString("block_google_switch", "zh-TW", "超級隱身");
        addLocalizedString("block_google_switch", "en", "Super Stealth");

        addLocalizedString("block_google_hint", "zh-CN", "阻止收集用户隐私数据，增强安全性");
        addLocalizedString("block_google_hint", "zh-TW", "阻止收集用戶隱私數據，增強安全性");
        addLocalizedString(
                "block_google_hint",
                "en",
                "Prevent the collection of user private data and enhance security");

        addLocalizedString("block_startup_message_switch", "zh-CN", "屏蔽启动提示");
        addLocalizedString("block_startup_message_switch", "zh-TW", "屏蔽啟動提示");
        addLocalizedString("block_startup_message_switch", "en", "Block Startup Message");

        addLocalizedString("block_startup_message_hint", "zh-CN", "启动时不显示领域展开提示");
        addLocalizedString("block_startup_message_hint", "zh-TW", "啟動時不顯示領域展開提示");
        addLocalizedString(
                "block_startup_message_hint",
                "en",
                "Don't show the field expansion message on startup");

        addLocalizedString("screenshot_protection_switch", "zh-CN", "截屏防护");
        addLocalizedString("screenshot_protection_switch", "zh-TW", "截屏防護");
        addLocalizedString("screenshot_protection_switch", "en", "Screenshot Protection");

        addLocalizedString("screenshot_protection_hint", "zh-CN", "禁止第三方应用截屏或录屏，保护隐私");
        addLocalizedString("screenshot_protection_hint", "zh-TW", "禁止第三方應用截屏或錄屏，保護隱私");
        addLocalizedString(
                "screenshot_protection_hint",
                "en",
                "Prevent third-party apps from taking screenshots or recording screen to protect"
                    + " privacy");

        addLocalizedString("random_ua_title", "zh-CN", "随机标识");
        addLocalizedString("random_ua_title", "zh-TW", "隨機標識");
        addLocalizedString("random_ua_title", "en", "Random User-Agent");

        addLocalizedString("random_ua_config", "zh-CN", "配置");
        addLocalizedString("random_ua_config", "zh-TW", "配置");
        addLocalizedString("random_ua_config", "en", "Config");

        addLocalizedString("random_ua_hint", "zh-CN", "随机生成浏览器标识，防止追踪");
        addLocalizedString("random_ua_hint", "zh-TW", "隨機生成瀏覽器標識，以防止追蹤");
        addLocalizedString(
                "random_ua_hint", "en", "Generate random User-Agent to prevent tracking");

        addLocalizedString("random_ua_dialog_title", "zh-CN", "随机标识");
        addLocalizedString("random_ua_dialog_title", "zh-TW", "隨機標識");
        addLocalizedString("random_ua_dialog_title", "en", "Random User-Agent");

        addLocalizedString("random_ua_dialog_subtitle", "zh-CN", "自定义随机标识的生成范围");
        addLocalizedString("random_ua_dialog_subtitle", "zh-TW", "自訂隨機標識的生成範圍");
        addLocalizedString(
                "random_ua_dialog_subtitle",
                "en",
                "Customize the generation range of random User-Agent");

        addLocalizedString("random_ua_enable", "zh-CN", "启用随机标识");
        addLocalizedString("random_ua_enable", "zh-TW", "啟用隨機標識");
        addLocalizedString("random_ua_enable", "en", "Enable Random User-Agent");

        addLocalizedString("random_ua_enable_hint", "zh-CN", "开启后，每次进入浏览器随机生成新的标识");
        addLocalizedString("random_ua_enable_hint", "zh-TW", "啟用後，每次開啟瀏覽器時都會隨機產生新的標識");
        addLocalizedString(
                "random_ua_enable_hint",
                "en",
                "Once enabled, a new User-Agent is randomly generated each time you open the"
                    + " browser");

        addLocalizedString("random_ua_notes_title", "zh-CN", "注意事项");
        addLocalizedString("random_ua_notes_title", "zh-TW", "注意事項");
        addLocalizedString("random_ua_notes_title", "en", "Notes");

        addLocalizedString(
                "random_ua_notes_content",
                "zh-CN",
                "• 随机标识仅修改浏览器的 User-Agent 字符串，不影响其他隐私设置。\n"
                        + "• 部分网站可能因 User-Agent 异常而显示异常或拒绝访问，如遇问题请关闭此功能。\n"
                        + "• 建议保留至少一个平台和一个浏览器选项，以确保正常的浏览体验。\n"
                        + "• 随机标识仅在您指定的平台和浏览器范围内生成。\n"
                        + "• 高级设置中设备系统型号使用英文逗号分隔。");
        addLocalizedString(
                "random_ua_notes_content",
                "zh-TW",
                "• 隨機標識僅修改瀏覽器的 User-Agent 字符串，不影響其他隱私設置。\n"
                        + "• 部分網站可能因 User-Agent 異常而顯示異常或拒絕訪問，如遇問題請關閉此功能。\n"
                        + "• 建議保留至少一個平台和一個瀏覽器選項，以確保正常的瀏覽體驗。\n"
                        + "• 隨機標識僅在您指定的平台和瀏覽器範圍內生成。\n"
                        + "• 進階設定中，設備系統型號以英文逗號分隔。");
        addLocalizedString(
                "random_ua_notes_content",
                "en",
                "• Random User-Agent only modifies the browser's User-Agent string and does not"
                    + " affect other privacy settings.\n"
                    + "• Some websites may display abnormally or refuse access due to unusual"
                    + " User-Agent. Disable this feature if you encounter issues.\n"
                    + "• It is recommended to keep at least one platform and one browser option for"
                    + " a normal browsing experience.\n"
                    + "• Random User-Agent is generated only within your specified platform and"
                    + " browser range.\n"
                    + "• In Advanced Settings, device system models are separated by commas.");

        addLocalizedString("random_ua_config_section", "zh-CN", "参数配置");
        addLocalizedString("random_ua_config_section", "zh-TW", "參數配置");
        addLocalizedString("random_ua_config_section", "en", "Parameter Configuration");

        addLocalizedString("random_ua_range", "zh-CN", "范围");
        addLocalizedString("random_ua_range", "zh-TW", "範圍");
        addLocalizedString("random_ua_range", "en", "Range");

        addLocalizedString("random_ua_platform_label", "zh-CN", "目标平台");
        addLocalizedString("random_ua_platform_label", "zh-TW", "目標平台");
        addLocalizedString("random_ua_platform_label", "en", "Target Platform");

        addLocalizedString("random_ua_platform_android", "zh-CN", "Android");
        addLocalizedString("random_ua_platform_android", "zh-TW", "Android");
        addLocalizedString("random_ua_platform_android", "en", "Android");

        addLocalizedString("random_ua_platform_ios", "zh-CN", "iOS");
        addLocalizedString("random_ua_platform_ios", "zh-TW", "iOS");
        addLocalizedString("random_ua_platform_ios", "en", "iOS");

        addLocalizedString("random_ua_platform_windows", "zh-CN", "Windows");
        addLocalizedString("random_ua_platform_windows", "zh-TW", "Windows");
        addLocalizedString("random_ua_platform_windows", "en", "Windows");

        addLocalizedString("random_ua_platform_macos", "zh-CN", "macOS");
        addLocalizedString("random_ua_platform_macos", "zh-TW", "macOS");
        addLocalizedString("random_ua_platform_macos", "en", "macOS");

        addLocalizedString("random_ua_platform_linux", "zh-CN", "Linux");
        addLocalizedString("random_ua_platform_linux", "zh-TW", "Linux");
        addLocalizedString("random_ua_platform_linux", "en", "Linux");

        addLocalizedString("random_ua_browser_label", "zh-CN", "浏览器类型");
        addLocalizedString("random_ua_browser_label", "zh-TW", "瀏覽器類型");
        addLocalizedString("random_ua_browser_label", "en", "Browser Type");

        addLocalizedString("random_ua_browser_chrome", "zh-CN", "Chrome");
        addLocalizedString("random_ua_browser_chrome", "zh-TW", "Chrome");
        addLocalizedString("random_ua_browser_chrome", "en", "Chrome");

        addLocalizedString("random_ua_browser_safari", "zh-CN", "Safari");
        addLocalizedString("random_ua_browser_safari", "zh-TW", "Safari");
        addLocalizedString("random_ua_browser_safari", "en", "Safari");

        addLocalizedString("random_ua_browser_edge", "zh-CN", "Edge");
        addLocalizedString("random_ua_browser_edge", "zh-TW", "Edge");
        addLocalizedString("random_ua_browser_edge", "en", "Edge");

        addLocalizedString("random_ua_browser_firefox", "zh-CN", "Firefox");
        addLocalizedString("random_ua_browser_firefox", "zh-TW", "Firefox");
        addLocalizedString("random_ua_browser_firefox", "en", "Firefox");

        addLocalizedString("random_ua_saved", "zh-CN", "随机标识设置已保存");
        addLocalizedString("random_ua_saved", "zh-TW", "隨機標識設置已保存");
        addLocalizedString("random_ua_saved", "en", "Random User-Agent settings saved");

        addLocalizedString("random_ua_select_platform", "zh-CN", "请至少选择一个目标平台");
        addLocalizedString("random_ua_select_platform", "zh-TW", "請至少選擇一個目標平台");
        addLocalizedString(
                "random_ua_select_platform", "en", "Please select at least one target platform");

        addLocalizedString("random_ua_select_browser", "zh-CN", "请至少选择一个浏览器类型");
        addLocalizedString("random_ua_select_browser", "zh-TW", "請至少選擇一個瀏覽器類型");
        addLocalizedString(
                "random_ua_select_browser", "en", "Please select at least one browser type");

        addLocalizedString("random_ua_none_selected", "zh-CN", "（未选择）");
        addLocalizedString("random_ua_none_selected", "zh-TW", "（未選擇）");
        addLocalizedString("random_ua_none_selected", "en", "(Not selected)");

        addLocalizedString("random_ua_custom_label", "zh-CN", "高级参数（逗号分隔）");
        addLocalizedString("random_ua_custom_label", "zh-TW", "進階參數（逗號分隔）");
        addLocalizedString("random_ua_custom_label", "en", "Advanced Parameters (comma-separated)");

        addLocalizedString("random_ua_advanced", "zh-CN", "高级");
        addLocalizedString("random_ua_advanced", "zh-TW", "進階");
        addLocalizedString("random_ua_advanced", "en", "Advanced");

        addLocalizedString("random_ua_android_versions", "zh-CN", "Android 系统版本");
        addLocalizedString("random_ua_android_versions", "zh-TW", "Android 系統版本");
        addLocalizedString("random_ua_android_versions", "en", "Android OS Versions");

        addLocalizedString("random_ua_android_devices", "zh-CN", "安卓设备型号");
        addLocalizedString("random_ua_android_devices", "zh-TW", "安卓設備型號");
        addLocalizedString("random_ua_android_devices", "en", "Android Device Models");

        addLocalizedString("random_ua_ios_versions", "zh-CN", "iOS 系统版本");
        addLocalizedString("random_ua_ios_versions", "zh-TW", "iOS 系統版本");
        addLocalizedString("random_ua_ios_versions", "en", "iOS Versions");

        addLocalizedString("random_ua_windows_versions", "zh-CN", "Windows 系统标识");
        addLocalizedString("random_ua_windows_versions", "zh-TW", "Windows 系統標識");
        addLocalizedString("random_ua_windows_versions", "en", "Windows OS Token");

        addLocalizedString("random_ua_macos_versions", "zh-CN", "macOS 系统标识");
        addLocalizedString("random_ua_macos_versions", "zh-TW", "macOS 系統標識");
        addLocalizedString("random_ua_macos_versions", "en", "macOS Token");

        addLocalizedString("random_ua_linux_versions", "zh-CN", "Linux 系统标识");
        addLocalizedString("random_ua_linux_versions", "zh-TW", "Linux 系統標識");
        addLocalizedString("random_ua_linux_versions", "en", "Linux Token");

        addLocalizedString("boss_gesture_title", "zh-CN", "老板手势");
        addLocalizedString("boss_gesture_title", "zh-TW", "老闆手勢");
        addLocalizedString("boss_gesture_title", "en", "Boss Gesture");

        addLocalizedString("boss_gesture_config", "zh-CN", "配置");
        addLocalizedString("boss_gesture_config", "zh-TW", "配置");
        addLocalizedString("boss_gesture_config", "en", "Config");

        addLocalizedString("boss_gesture_hint", "zh-CN", "翻转手机应急避险，安心摸鱼");
        addLocalizedString("boss_gesture_hint", "zh-TW", "將手機翻轉以應急避險，安心偷懶");
        addLocalizedString(
                "boss_gesture_hint",
                "en",
                "Flip Your Phone to Stay Safe in an Emergency, and Feel Free to Slack Off");

        addLocalizedString("boss_gesture_dialog_title", "zh-CN", "老板手势");
        addLocalizedString("boss_gesture_dialog_title", "zh-TW", "老闆手勢");
        addLocalizedString("boss_gesture_dialog_title", "en", "Boss Gesture");

        addLocalizedString("boss_gesture_dialog_subtitle", "zh-CN", "翻转手机扣桌面时自动执行避险操作");
        addLocalizedString("boss_gesture_dialog_subtitle", "zh-TW", "翻轉手機扣桌面時自動執行避險操作");
        addLocalizedString(
                "boss_gesture_dialog_subtitle",
                "en",
                "Automatically execute emergency action when flipping phone face-down");

        addLocalizedString("boss_gesture_advanced", "zh-CN", "高级");
        addLocalizedString("boss_gesture_advanced", "zh-TW", "進階");
        addLocalizedString("boss_gesture_advanced", "en", "Advanced");

        addLocalizedString("boss_gesture_enable", "zh-CN", "启用老板手势");
        addLocalizedString("boss_gesture_enable", "zh-TW", "啟用老闆手勢");
        addLocalizedString("boss_gesture_enable", "en", "Enable Boss Gesture");

        addLocalizedString("boss_gesture_enable_hint", "zh-CN", "开启后，监控加速度传感器，检测翻转扣桌手势");
        addLocalizedString("boss_gesture_enable_hint", "zh-TW", "開啟後，監控加速度傳感器，檢測翻轉扣桌手勢");
        addLocalizedString(
                "boss_gesture_enable_hint",
                "en",
                "Once enabled, monitor accelerometer sensor for flip-to-face-down gesture");

        addLocalizedString("boss_gesture_notes_title", "zh-CN", "注意事项");
        addLocalizedString("boss_gesture_notes_title", "zh-TW", "注意事項");
        addLocalizedString("boss_gesture_notes_title", "en", "Notes");

        addLocalizedString(
                "boss_gesture_notes_content",
                "zh-CN",
                "• 手势触发条件为 前置朝上(2秒内) + 快速翻转(<3秒) + 扣桌静止(>0.4秒)\n"
                        + "• 持续监控传感器会略微增加耗电，请按需启用\n"
                        + "• 由于算法形式限制，可能有时存在误判情况，敬请见谅\n"
                        + "• 触发后执行的操作在下方「参数配置」中设置");
        addLocalizedString(
                "boss_gesture_notes_content",
                "zh-TW",
                "• 手勢觸發條件為 前置朝上(2秒內) + 快速翻轉(<3秒) + 扣桌靜止(>0.4秒)\n"
                        + "• 持續監控傳感器會略微增加耗電，請按需啟用\n"
                        + "• 由於算法形式的限制，有時可能會出現誤判的情況，敬請見諒\n"
                        + "• 觸發後執行的操作在下方「參數配置」中設定");
        addLocalizedString(
                "boss_gesture_notes_content",
                "en",
                "• Trigger conditions are Face-up (within 2s) + Quick flip (<3s) + Face-down"
                    + " stationary (>0.4s)\n"
                    + "• Continuous sensor monitoring slightly increases battery drain, enable as"
                    + " needed\n"
                    + "• Due to limitations in the algorithm, there may occasionally be"
                    + " misclassifications, we appreciate your understanding\n"
                    + "• The action executed on trigger is configured in 'Parameter Configuration'"
                    + " below");

        addLocalizedString("boss_gesture_config_section", "zh-CN", "参数配置");
        addLocalizedString("boss_gesture_config_section", "zh-TW", "參數配置");
        addLocalizedString("boss_gesture_config_section", "en", "Parameter Configuration");

        addLocalizedString("boss_gesture_action_label", "zh-CN", "触发动作");
        addLocalizedString("boss_gesture_action_label", "zh-TW", "觸發動作");
        addLocalizedString("boss_gesture_action_label", "en", "Trigger Action");

        addLocalizedString("boss_gesture_action_go_home", "zh-CN", "返回桌面");
        addLocalizedString("boss_gesture_action_go_home", "zh-TW", "返回桌面");
        addLocalizedString("boss_gesture_action_go_home", "en", "Go to Home Screen");

        addLocalizedString("boss_gesture_action_kill_process", "zh-CN", "强制杀死进程");
        addLocalizedString("boss_gesture_action_kill_process", "zh-TW", "強制殺死進程");
        addLocalizedString("boss_gesture_action_kill_process", "en", "Force Kill Process");

        addLocalizedString("boss_gesture_action_open_app", "zh-CN", "打开指定应用");
        addLocalizedString("boss_gesture_action_open_app", "zh-TW", "打開指定應用");
        addLocalizedString("boss_gesture_action_open_app", "en", "Open Specified App");

        addLocalizedString("boss_gesture_action_open_url", "zh-CN", "跳转网页");
        addLocalizedString("boss_gesture_action_open_url", "zh-TW", "跳轉網頁");
        addLocalizedString("boss_gesture_action_open_url", "en", "Open URL");

        addLocalizedString("boss_gesture_action_kill_and_open", "zh-CN", "杀死Via并打开指定应用");
        addLocalizedString("boss_gesture_action_kill_and_open", "zh-TW", "殺死Via並打開指定應用");
        addLocalizedString(
                "boss_gesture_action_kill_and_open", "en", "Kill Via and Open Specified App");

        addLocalizedString("boss_gesture_param_label", "zh-CN", "动作参数");
        addLocalizedString("boss_gesture_param_label", "zh-TW", "動作參數");
        addLocalizedString("boss_gesture_param_label", "en", "Action Parameter");

        addLocalizedString("boss_gesture_param_hint_none", "zh-CN", "当前动作无需参数");
        addLocalizedString("boss_gesture_param_hint_none", "zh-TW", "當前動作無需參數");
        addLocalizedString(
                "boss_gesture_param_hint_none", "en", "No parameter needed for current action");

        addLocalizedString("boss_gesture_param_hint_package", "zh-CN", "请输入应用包名，如 com.tencent.mm");
        addLocalizedString("boss_gesture_param_hint_package", "zh-TW", "請輸入應用包名，如 com.tencent.mm");
        addLocalizedString(
                "boss_gesture_param_hint_package",
                "en",
                "Enter app package name, e.g. com.tencent.mm");

        addLocalizedString("boss_gesture_param_hint_url", "zh-CN", "请输入网址，如 https://www.baidu.com");
        addLocalizedString("boss_gesture_param_hint_url", "zh-TW", "請輸入網址，如 https://www.baidu.com");
        addLocalizedString(
                "boss_gesture_param_hint_url", "en", "Enter URL, e.g. https://www.baidu.com");

        addLocalizedString("boss_gesture_saved", "zh-CN", "老板手势设置已保存");
        addLocalizedString("boss_gesture_saved", "zh-TW", "老闆手勢設置已保存");
        addLocalizedString("boss_gesture_saved", "en", "Boss Gesture settings saved");

        addLocalizedString("boss_gesture_param_required", "zh-CN", "当前动作需要填写参数");
        addLocalizedString("boss_gesture_param_required", "zh-TW", "當前動作需要填寫參數");
        addLocalizedString(
                "boss_gesture_param_required",
                "en",
                "Parameter is required for the selected action");

        addLocalizedString("perfect_exit_switch", "zh-CN", "完美退出");
        addLocalizedString("perfect_exit_switch", "zh-TW", "完美退出");
        addLocalizedString("perfect_exit_switch", "en", "Perfect Exit");

        addLocalizedString("perfect_exit_hint", "zh-CN", "关闭Via时彻底清除后台任务卡片");
        addLocalizedString("perfect_exit_hint", "zh-TW", "關閉Via時徹底清除後臺任務卡片");
        addLocalizedString(
                "perfect_exit_hint", "en", "Completely remove Via recent tasks card on exit");

        addLocalizedString("search_box_section", "zh-CN", "搜索框");
        addLocalizedString("search_box_section", "zh-TW", "搜尋框");
        addLocalizedString("search_box_section", "en", "Search Box");

        addLocalizedString("restore_old_search_box_switch", "zh-CN", "去他妈的聚焦地址栏");
        addLocalizedString("restore_old_search_box_switch", "zh-TW", "去他媽的聚焦地址欄");
        addLocalizedString(
                "restore_old_search_box_switch", "en", "Fuck the focus on the address bar");

        addLocalizedString("restore_old_search_box_hint", "zh-CN", "全局去除点击搜索框聚焦地址栏行为，恢复旧版直接搜索");
        addLocalizedString("restore_old_search_box_hint", "zh-TW", "全域移除點擊搜尋框聚焦地址欄行為，恢復舊版直接搜尋");
        addLocalizedString(
                "restore_old_search_box_hint",
                "en",
                "Globally disable the behavior where clicking the search box shifts focus to the"
                    + " address bar, and restore the old behavior of searching directly");

        addLocalizedString("restore_old_search_box_warn_title", "zh-CN", "版本不兼容提示");
        addLocalizedString("restore_old_search_box_warn_title", "zh-TW", "版本不相容提示");
        addLocalizedString(
                "restore_old_search_box_warn_title", "en", "Version Incompatibility Warning");

        addLocalizedString(
                "restore_old_search_box_warn_msg",
                "zh-CN",
                "当前 Via 版本低于 7.3.3，该版本并未引入新搜索框覆盖按钮，此功能可能不会生效，是否仍要开启？");
        addLocalizedString(
                "restore_old_search_box_warn_msg",
                "zh-TW",
                "當前 Via 版本低於 7.3.3，該版本並未引入新搜尋框覆蓋按鈕，此功能可能不會生效，是否仍要開啟？");
        addLocalizedString(
                "restore_old_search_box_warn_msg",
                "en",
                "The current Via version is below 7.3.3, which does not have the new search box"
                    + " overlay button. This feature may not take effect. Enable it anyway?");

        addLocalizedString("restore_old_search_box_applied", "zh-CN", "已应用，重启 Via 后生效");
        addLocalizedString("restore_old_search_box_applied", "zh-TW", "已套用，重啟 Via 後生效");
        addLocalizedString(
                "restore_old_search_box_applied",
                "en",
                "Applied, takes effect after restarting Via");

        addLocalizedString("keep_screen_on_switch", "zh-CN", "屏幕常亮");
        addLocalizedString("keep_screen_on_switch", "zh-TW", "屏幕常亮");
        addLocalizedString("keep_screen_on_switch", "en", "Keep Screen On");

        addLocalizedString("background_video_switch", "zh-CN", "后台听视频");
        addLocalizedString("background_video_switch", "zh-TW", "後台聽影片");
        addLocalizedString("background_video_switch", "en", "Background Video Audio");

        addLocalizedString("background_video_hint", "zh-CN", "在浏览器播放视频时置于后台，声音不会停止");
        addLocalizedString("background_video_hint", "zh-TW", "在瀏覽器播放影片時置於後台，聲音不會停止");
        addLocalizedString(
                "background_video_hint",
                "en",
                "Continue playing audio when video is in background");

        addLocalizedString("hide_status_bar_switch", "zh-CN", "隐藏状态栏");
        addLocalizedString("hide_status_bar_switch", "zh-TW", "隱藏狀態欄");
        addLocalizedString("hide_status_bar_switch", "en", "Hide Status Bar");

        addLocalizedString("block_swipe_back_switch", "zh-CN", "屏蔽右滑返回");
        addLocalizedString("block_swipe_back_switch", "zh-TW", "屏蔽右滑返回");
        addLocalizedString("block_swipe_back_switch", "en", "Block Swipe Back");

        addLocalizedString("block_swipe_back_hint", "zh-CN", "禁用右滑返回手势，防止误触返回，网页内容仍可滑动");
        addLocalizedString("block_swipe_back_hint", "zh-TW", "禁用右滑返回手勢，防止誤觸返回，網頁內容仍可滑動");
        addLocalizedString(
                "block_swipe_back_hint",
                "en",
                "Disable swipe back gesture to prevent accidental back, page content still"
                    + " scrollable");

        addLocalizedString("search_commands_title", "zh-CN", "搜索指令");
        addLocalizedString("search_commands_title", "zh-TW", "搜尋指令");
        addLocalizedString("search_commands_title", "en", "Search Commands");

        addLocalizedString("search_commands_config", "zh-CN", "查看");
        addLocalizedString("search_commands_config", "zh-TW", "查看");
        addLocalizedString("search_commands_config", "en", "View");

        addLocalizedString("search_commands_hint", "zh-CN", "查看所有Via搜索指令");
        addLocalizedString("search_commands_hint", "zh-TW", "查看所有Via搜尋指令");
        addLocalizedString("search_commands_hint", "en", "View all Via search commands");

        addLocalizedString("command_copied", "zh-CN", "已复制到剪贴板");
        addLocalizedString("command_copied", "zh-TW", "已複製到剪貼簿");
        addLocalizedString("command_copied", "en", "Copied to clipboard");

        addLocalizedString("command_bookmark", "zh-CN", "打开书签");
        addLocalizedString("command_bookmark", "zh-TW", "開啟書籤籤");
        addLocalizedString("command_bookmark", "en", "Open bookmarks");

        addLocalizedString("command_search", "zh-CN", "打开搜索框");
        addLocalizedString("command_search", "zh-TW", "開啟搜尋框");
        addLocalizedString("command_search", "en", "Open search box");

        addLocalizedString("command_unknown", "zh-CN", "功能未知");
        addLocalizedString("command_unknown", "zh-TW", "功能未知");
        addLocalizedString("command_unknown", "en", "Unknown function");

        addLocalizedString("command_print", "zh-CN", "打印当前网页");
        addLocalizedString("command_print", "zh-TW", "列印當前網頁");
        addLocalizedString("command_print", "en", "Print current page");

        addLocalizedString("command_adblock", "zh-CN", "拦截广告");
        addLocalizedString("command_adblock", "zh-TW", "攔截廣告");
        addLocalizedString("command_adblock", "en", "Block ads");

        addLocalizedString("command_log", "zh-CN", "打开日志");
        addLocalizedString("command_log", "zh-TW", "開啟日誌");
        addLocalizedString("command_log", "en", "Open logs");

        addLocalizedString("command_home", "zh-CN", "打开主页");
        addLocalizedString("command_home", "zh-TW", "開啟主頁");
        addLocalizedString("command_home", "en", "Open home page");

        addLocalizedString("command_skins", "zh-CN", "打开皮肤");
        addLocalizedString("command_skins", "zh-TW", "開啟皮膚");
        addLocalizedString("command_skins", "en", "Open skins");

        addLocalizedString("command_about", "zh-CN", "打开关于");
        addLocalizedString("command_about", "zh-TW", "開啟關於");
        addLocalizedString("command_about", "en", "Open about");

        addLocalizedString("command_search_page", "zh-CN", "打开搜索页面");
        addLocalizedString("command_search_page", "zh-TW", "開啟搜尋頁面");
        addLocalizedString("command_search_page", "en", "Open search page");

        addLocalizedString("command_offline", "zh-CN", "打开离线窗口");
        addLocalizedString("command_offline", "zh-TW", "開啟離線視窗");
        addLocalizedString("command_offline", "en", "Open offline window");

        addLocalizedString("command_history", "zh-CN", "打开历史");
        addLocalizedString("command_history", "zh-TW", "開啟歷史");
        addLocalizedString("command_history", "en", "Open history");

        addLocalizedString("command_scanner", "zh-CN", "扫二维码");
        addLocalizedString("command_scanner", "zh-TW", "掃描QR碼");
        addLocalizedString("command_scanner", "en", "Scan QR code");

        addLocalizedString("command_bookmarks_page", "zh-CN", "打开书签页面");
        addLocalizedString("command_bookmarks_page", "zh-TW", "開啟書籤籤頁面");
        addLocalizedString("command_bookmarks_page", "en", "Open bookmarks page");

        addLocalizedString("command_downloader", "zh-CN", "打开下载管理");
        addLocalizedString("command_downloader", "zh-TW", "開啟下載管理");
        addLocalizedString("command_downloader", "en", "Open download manager");

        addLocalizedString("command_readaloud", "zh-CN", "阅读控制器");
        addLocalizedString("command_readaloud", "zh-TW", "閱讀控制器");
        addLocalizedString("command_readaloud", "en", "Reading controller");

        addLocalizedString("command_translator", "zh-CN", "翻译文本");
        addLocalizedString("command_translator", "zh-TW", "翻譯文字");
        addLocalizedString("command_translator", "en", "Translate text");

        addLocalizedString("command_history_page", "zh-CN", "打开历史页面");
        addLocalizedString("command_history_page", "zh-TW", "開啟歷史頁面");
        addLocalizedString("command_history_page", "en", "Open history page");

        addLocalizedString("command_folder", "zh-CN", "打开书签文件夹");
        addLocalizedString("command_folder", "zh-TW", "開啟書籤籤資料夾");
        addLocalizedString("command_folder", "en", "Open bookmarks folder");

        addLocalizedString("homepage_theme_title", "zh-CN", "主页主题");
        addLocalizedString("homepage_theme_title", "zh-TW", "主頁主題");
        addLocalizedString("homepage_theme_title", "en", "Homepage Theme");

        addLocalizedString("homepage_theme_config", "zh-CN", "配置");
        addLocalizedString("homepage_theme_config", "zh-TW", "配置");
        addLocalizedString("homepage_theme_config", "en", "Configure");

        addLocalizedString("homepage_theme_dialog_title", "zh-CN", "主页主题");
        addLocalizedString("homepage_theme_dialog_title", "zh-TW", "主頁主題");
        addLocalizedString("homepage_theme_dialog_title", "en", "Homepage Themes");

        addLocalizedString("homepage_theme_subtitle", "zh-CN", "丰富的主题资源");
        addLocalizedString("homepage_theme_subtitle", "zh-TW", "豐富的主題資源");
        addLocalizedString("homepage_theme_subtitle", "en", "Rich theme resources");

        addLocalizedString("homepage_theme_by", "zh-CN", "作者：");
        addLocalizedString("homepage_theme_by", "zh-TW", "作者：");
        addLocalizedString("homepage_theme_by", "en", "By ");

        addLocalizedString("homepage_theme_developing", "zh-CN", "正在开发中...");
        addLocalizedString("homepage_theme_developing", "zh-TW", "正在開發中...");
        addLocalizedString("homepage_theme_developing", "en", "Developing...");

        addLocalizedString("homepage_theme_apply_title", "zh-CN", "应用主题");
        addLocalizedString("homepage_theme_apply_title", "zh-TW", "應用主題");
        addLocalizedString("homepage_theme_apply_title", "en", "Apply Theme");

        addLocalizedString("homepage_theme_apply_message", "zh-CN", "您是否要应用主题");
        addLocalizedString("homepage_theme_apply_message", "zh-TW", "您是否要應用主題");
        addLocalizedString("homepage_theme_apply_message", "en", "Do you want to apply the theme");

        addLocalizedString("homepage_theme_apply", "zh-CN", "应用");
        addLocalizedString("homepage_theme_apply", "zh-TW", "應用");
        addLocalizedString("homepage_theme_apply", "en", "Apply");

        addLocalizedString("homepage_theme_apply_success", "zh-CN", "主题应用成功，重启Via后生效");
        addLocalizedString("homepage_theme_apply_success", "zh-TW", "主題應用成功，重啟Via後生效");
        addLocalizedString(
                "homepage_theme_apply_success",
                "en",
                "Theme applied successfully, changes effective after restart Via");

        addLocalizedString("homepage_theme_apply_failed", "zh-CN", "主题应用失败，请检查网络连接");
        addLocalizedString("homepage_theme_apply_failed", "zh-TW", "主題應用失敗，請檢查網路連接");
        addLocalizedString(
                "homepage_theme_apply_failed",
                "en",
                "Theme application failed, please check network connection");

        addLocalizedString("homepage_theme_apply_error", "zh-CN", "应用主题时发生错误");
        addLocalizedString("homepage_theme_apply_error", "zh-TW", "應用主題時發生錯誤");
        addLocalizedString(
                "homepage_theme_apply_error", "en", "Error occurred while applying theme");

        addLocalizedString("homepage_theme_edit", "zh-CN", "编辑");
        addLocalizedString("homepage_theme_edit", "zh-TW", "編輯");
        addLocalizedString("homepage_theme_edit", "en", "Edit");

        addLocalizedString("homepage_theme_editor_title", "zh-CN", "主题编辑器");
        addLocalizedString("homepage_theme_editor_title", "zh-TW", "主題編輯器");
        addLocalizedString("homepage_theme_editor_title", "en", "Theme Editor");

        addLocalizedString("theme_editor_select_file", "zh-CN", "选择编辑的文件:");
        addLocalizedString("theme_editor_select_file", "zh-TW", "選擇編輯的文件:");
        addLocalizedString("theme_editor_select_file", "en", "Select file to edit:");

        addLocalizedString("theme_editor_edit_content", "zh-CN", "编辑内容:");
        addLocalizedString("theme_editor_edit_content", "zh-TW", "編輯內容:");
        addLocalizedString("theme_editor_edit_content", "en", "Edit content:");

        addLocalizedString("theme_editor_save_success", "zh-CN", "保存成功");
        addLocalizedString("theme_editor_save_success", "zh-TW", "保存成功");
        addLocalizedString("theme_editor_save_success", "en", "Save successful");

        addLocalizedString("homepage_theme_save", "zh-CN", "保存");
        addLocalizedString("homepage_theme_save", "zh-TW", "保存");
        addLocalizedString("homepage_theme_save", "en", "Save");

        addLocalizedString("homepage_theme_save_success", "zh-CN", "保存成功");
        addLocalizedString("homepage_theme_save_success", "zh-TW", "保存成功");
        addLocalizedString("homepage_theme_save_success", "en", "Save successful");

        addLocalizedString("homepage_theme_save_error", "zh-CN", "保存失败");
        addLocalizedString("homepage_theme_save_error", "zh-TW", "保存失敗");
        addLocalizedString("homepage_theme_save_error", "en", "Save failed");

        addLocalizedString("homepage_theme_file_not_found", "zh-CN", "文件不存在");
        addLocalizedString("homepage_theme_file_not_found", "zh-TW", "文件不存在");
        addLocalizedString("homepage_theme_file_not_found", "en", "File not found");

        addLocalizedString("homepage_theme_load_error", "zh-CN", "加载错误");
        addLocalizedString("homepage_theme_load_error", "zh-TW", "加載錯誤");
        addLocalizedString("homepage_theme_load_error", "en", "Load error");

        addLocalizedString("homepage_theme_edit_file", "zh-CN", "编辑文件:");
        addLocalizedString("homepage_theme_edit_file", "zh-TW", "编辑文件:");
        addLocalizedString("homepage_theme_edit_file", "en", "Edit file:");

        addLocalizedString("homepage_theme_edit_content", "zh-CN", "编辑内容:");
        addLocalizedString("homepage_theme_edit_content", "zh-TW", "编辑内容:");
        addLocalizedString("homepage_theme_edit_content", "en", "Edit content:");

        addLocalizedString("script_repository_title", "zh-CN", "脚本仓库");
        addLocalizedString("script_repository_title", "zh-TW", "腳本倉庫");
        addLocalizedString("script_repository_title", "en", "Script Repository");

        addLocalizedString("script_repository_config", "zh-CN", "配置");
        addLocalizedString("script_repository_config", "zh-TW", "配置");
        addLocalizedString("script_repository_config", "en", "Configure");

        addLocalizedString("script_repository_hint", "zh-CN", "下载浏览器脚本插件");
        addLocalizedString("script_repository_hint", "zh-TW", "下載瀏覽器腳本插件");
        addLocalizedString("script_repository_hint", "en", "Download browser script plugins");

        addLocalizedString("script_repository_dialog_title", "zh-CN", "脚本仓库");
        addLocalizedString("script_repository_dialog_title", "zh-TW", "腳本倉庫");
        addLocalizedString("script_repository_dialog_title", "en", "Script Repository");

        addLocalizedString("script_repository_subtitle", "zh-CN", "丰富的用户脚本资源，但不保证可用");
        addLocalizedString("script_repository_subtitle", "zh-TW", "豐富的用戶腳本資源，但不保證可用");
        addLocalizedString(
                "script_repository_subtitle",
                "en",
                "Rich user script resources, but availability is not guaranteed");

        addLocalizedString("scripts_loading", "zh-CN", "正在加载脚本...");
        addLocalizedString("scripts_loading", "zh-TW", "正在加載腳本...");
        addLocalizedString("scripts_loading", "en", "Loading scripts...");

        addLocalizedString("scripts_load_failed", "zh-CN", "脚本加载失败");
        addLocalizedString("scripts_load_failed", "zh-TW", "腳本加載失敗");
        addLocalizedString("scripts_load_failed", "en", "Failed to load scripts");

        addLocalizedString("script_opened_in_via", "zh-CN", "已打开脚本，现在您可以继续浏览，刷新网页即可批量安装");
        addLocalizedString("script_opened_in_via", "zh-TW", "已打開腳本，現在您可以繼續瀏覽，刷新網頁即可批量安裝");
        addLocalizedString(
                "script_opened_in_via", "en", "Script opened in Via, refresh the page to install");

        addLocalizedString("script_search_hint", "zh-CN", "搜索脚本名称或描述...");
        addLocalizedString("script_search_hint", "zh-TW", "搜尋腳本名稱或描述...");
        addLocalizedString("script_search_hint", "en", "Search script name or description...");

        addLocalizedString("script_search_button", "zh-CN", "搜索");
        addLocalizedString("script_search_button", "zh-TW", "搜索");
        addLocalizedString("script_search_button", "en", "Search");

        addLocalizedString("script_search_no_results", "zh-CN", "未找到包含\"%s\"的脚本");
        addLocalizedString("script_search_no_results", "zh-TW", "未找到包含\"%s\"的腳本");
        addLocalizedString("script_search_no_results", "en", "No scripts found containing \"%s\"");

        addLocalizedString("script_search_no_results_toast", "zh-CN", "未找到相关脚本");
        addLocalizedString("script_search_no_results_toast", "zh-TW", "未找到相關腳本");
        addLocalizedString("script_search_no_results_toast", "en", "No related scripts found");

        addLocalizedString("script_search_results", "zh-CN", "找到 %d 个脚本");
        addLocalizedString("script_search_results", "zh-TW", "找到 %d 個腳本");
        addLocalizedString("script_search_results", "en", "Found %d scripts");

        addLocalizedString("script_show_all", "zh-CN", "显示全部 %d 个脚本");
        addLocalizedString("script_show_all", "zh-TW", "顯示全部 %d 個腳本");
        addLocalizedString("script_show_all", "en", "Showing all %d scripts");

        addLocalizedString("no_scripts_available", "zh-CN", "没有可用的脚本");
        addLocalizedString("no_scripts_available", "zh-TW", "沒有可用的腳本");
        addLocalizedString("no_scripts_available", "en", "No scripts available");

        addLocalizedString("script_total_count", "zh-CN", "共收录 %d 个脚本");
        addLocalizedString("script_total_count", "zh-TW", "共收錄 %d 個腳本");
        addLocalizedString("script_total_count", "en", "Total %d scripts");

        addLocalizedString("script_filtered_count", "zh-CN", "筛选出 %d/%d 个脚本");
        addLocalizedString("script_filtered_count", "zh-TW", "篩選出 %d/%d 個腳本");
        addLocalizedString("script_filtered_count", "en", "Filtered %d/%d scripts");

        addLocalizedString("script_loading_count", "zh-CN", "正在加载脚本...");
        addLocalizedString("script_loading_count", "zh-TW", "正在加載腳本...");
        addLocalizedString("script_loading_count", "en", "Loading scripts...");

        addLocalizedString("script_load_failed_count", "zh-CN", "加载失败");
        addLocalizedString("script_load_failed_count", "zh-TW", "加載失敗");
        addLocalizedString("script_load_failed_count", "en", "Load failed");

        addLocalizedString("ad_block_rules_title", "zh-CN", "广告走开");
        addLocalizedString("ad_block_rules_title", "zh-TW", "廣告走開");
        addLocalizedString("ad_block_rules_title", "en", "Ad Block Rules");

        addLocalizedString("ad_block_rules_config", "zh-CN", "配置");
        addLocalizedString("ad_block_rules_config", "zh-TW", "配置");
        addLocalizedString("ad_block_rules_config", "en", "Configure");

        addLocalizedString("ad_block_rules_hint", "zh-CN", "点击配置广告拦截规则");
        addLocalizedString("ad_block_rules_hint", "zh-TW", "點擊配置廣告攔截規則");
        addLocalizedString("ad_block_rules_hint", "en", "Click to configure ad blocking rules");

        addLocalizedString("ad_block_rules_dialog_title", "zh-CN", "广告拦截规则");
        addLocalizedString("ad_block_rules_dialog_title", "zh-TW", "廣告攔截規則");
        addLocalizedString("ad_block_rules_dialog_title", "en", "Ad Block Rules");

        addLocalizedString("ad_block_rules_subtitle", "zh-CN", "选择适合的广告拦截规则");
        addLocalizedString("ad_block_rules_subtitle", "zh-TW", "選擇適合的廣告攔截規則");
        addLocalizedString("ad_block_rules_subtitle", "en", "Select suitable ad blocking rules");

        addLocalizedString("rules_loading", "zh-CN", "加载规则中...");
        addLocalizedString("rules_loading", "zh-TW", "加載規則中...");
        addLocalizedString("rules_loading", "en", "Loading rules...");

        addLocalizedString("rules_load_failed", "zh-CN", "规则加载失败");
        addLocalizedString("rules_load_failed", "zh-TW", "規則加載失敗");
        addLocalizedString("rules_load_failed", "en", "Failed to load rules");

        addLocalizedString("rules_category_small", "zh-CN", "小型规则");
        addLocalizedString("rules_category_small", "zh-TW", "小型規則");
        addLocalizedString("rules_category_small", "en", "Small Rules");

        addLocalizedString("rules_category_large", "zh-CN", "大型规则");
        addLocalizedString("rules_category_large", "zh-TW", "大型規則");
        addLocalizedString("rules_category_large", "en", "Large Rules");

        addLocalizedString("rule_author", "zh-CN", "作者");
        addLocalizedString("rule_author", "zh-TW", "作者");
        addLocalizedString("rule_author", "en", "Author");

        addLocalizedString("rule_homepage", "zh-CN", "主页");
        addLocalizedString("rule_homepage", "zh-TW", "主頁");
        addLocalizedString("rule_homepage", "en", "Homepage");

        addLocalizedString("rule_channel", "zh-CN", "渠道");
        addLocalizedString("rule_channel", "zh-TW", "渠道");
        addLocalizedString("rule_channel", "en", "Channel");

        addLocalizedString("rule_link_copied", "zh-CN", "链接已复制到剪贴板");
        addLocalizedString("rule_link_copied", "zh-TW", "連結已複製到剪貼板");
        addLocalizedString("rule_link_copied", "en", "Link copied to clipboard");

        addLocalizedString("cannot_open_homepage", "zh-CN", "无法打开主页链接");
        addLocalizedString("cannot_open_homepage", "zh-TW", "無法開啟主頁連結");
        addLocalizedString("cannot_open_homepage", "en", "Cannot open homepage link");

        addLocalizedString("homepage_bg_title", "zh-CN", "资源界面美化");
        addLocalizedString("homepage_bg_title", "zh-TW", "資源界面美化");
        addLocalizedString("homepage_bg_title", "en", "Resource UI Beauty");

        addLocalizedString("homepage_bg_config", "zh-CN", "配置");
        addLocalizedString("homepage_bg_config", "zh-TW", "配置");
        addLocalizedString("homepage_bg_config", "en", "Pick");

        addLocalizedString("homepage_bg_hint", "zh-CN", "为日志/资源页设置背景图");
        addLocalizedString("homepage_bg_hint", "zh-TW", "為日誌/資源頁設定背景圖");
        addLocalizedString("homepage_bg_hint", "en", "Set background for log/resource page");

        addLocalizedString("homepage_bg_dialog_title", "zh-CN", "资源界面美化");
        addLocalizedString("homepage_bg_dialog_title", "zh-TW", "資源界面美化");
        addLocalizedString("homepage_bg_dialog_title", "en", "Resource UI Beauty");

        addLocalizedString("homepage_bg_dialog_subtitle", "zh-CN", "调整背景图与遮罩，让文字更清晰");
        addLocalizedString("homepage_bg_dialog_subtitle", "zh-TW", "調整背景圖與遮罩，讓文字更清晰");
        addLocalizedString(
                "homepage_bg_dialog_subtitle", "en", "Adjust background & mask to keep text clear");

        addLocalizedString("homepage_bg_pick_btn", "zh-CN", "选择图片");
        addLocalizedString("homepage_bg_pick_btn", "zh-TW", "選擇圖片");
        addLocalizedString("homepage_bg_pick_btn", "en", "Select Image");

        addLocalizedString("homepage_bg_mask_alpha", "zh-CN", "遮罩透明度");
        addLocalizedString("homepage_bg_mask_alpha", "zh-TW", "遮罩透明度");
        addLocalizedString("homepage_bg_mask_alpha", "en", "Mask Opacity");

        addLocalizedString("homepage_bg_mask_color", "zh-CN", "遮罩色相");
        addLocalizedString("homepage_bg_mask_color", "zh-TW", "遮罩色相");
        addLocalizedString("homepage_bg_mask_color", "en", "Mask Hue");

        addLocalizedString("homepage_bg_mask_color_rgb", "zh-CN", "遮罩颜色（RGB）");
        addLocalizedString("homepage_bg_mask_color_rgb", "zh-TW", "遮罩顏色（RGB）");
        addLocalizedString("homepage_bg_mask_color_rgb", "en", "Mask Color (RGB)");

        addLocalizedString("homepage_bg_mask_color_confirm", "zh-CN", "确认");
        addLocalizedString("homepage_bg_mask_color_confirm", "zh-TW", "確認");
        addLocalizedString("homepage_bg_mask_color_confirm", "en", "Confirm");

        addLocalizedString("homepage_bg_mask_color_invalid", "zh-CN", "颜色格式无效，请使用#RRGGBB格式");
        addLocalizedString("homepage_bg_mask_color_invalid", "zh-TW", "顏色格式無效，請使用#RRGGBB格式");
        addLocalizedString(
                "homepage_bg_mask_color_invalid", "en", "Invalid color format, please use #RRGGBB");

        addLocalizedString("homepage_bg_mask_color_hint", "zh-CN", "输入RGB颜色代码（如#FFFFFF表示白色）");
        addLocalizedString("homepage_bg_mask_color_hint", "zh-TW", "輸入RGB顏色代碼（如#FFFFFF表示白色）");
        addLocalizedString(
                "homepage_bg_mask_color_hint",
                "en",
                "Enter RGB color code (e.g. #FFFFFF for white)");

        addLocalizedString("homepage_bg_set_ok", "zh-CN", "背景图已设置");
        addLocalizedString("homepage_bg_set_ok", "zh-TW", "背景圖已設定");
        addLocalizedString("homepage_bg_set_ok", "en", "Background image set");

        addLocalizedString("homepage_bg_set_fail", "zh-CN", "设置失败");
        addLocalizedString("homepage_bg_set_fail", "zh-TW", "設定失敗");
        addLocalizedString("homepage_bg_set_fail", "en", "Set failed");

        addLocalizedString("homepage_bg_saved", "zh-CN", "已成功保存");
        addLocalizedString("homepage_bg_saved", "zh-TW", "已成功保存");
        addLocalizedString("homepage_bg_saved", "en", "Saved successfully");

        addLocalizedString("block_menu_bar_title", "zh-CN", "屏蔽菜单栏");
        addLocalizedString("block_menu_bar_title", "zh-TW", "屏蔽菜單欄");
        addLocalizedString("block_menu_bar_title", "en", "Block Menu Bar");

        addLocalizedString("block_menu_bar_config", "zh-CN", "配置");
        addLocalizedString("block_menu_bar_config", "zh-TW", "配置");
        addLocalizedString("block_menu_bar_config", "en", "Configure");

        addLocalizedString("block_menu_bar_hint", "zh-CN", "屏蔽指定网址的长按菜单");
        addLocalizedString("block_menu_bar_hint", "zh-TW", "屏蔽指定網址的長按菜單");
        addLocalizedString("block_menu_bar_hint", "en", "Block long-press menu for specified URLs");

        addLocalizedString("block_menu_bar_dialog_title", "zh-CN", "屏蔽菜单栏");
        addLocalizedString("block_menu_bar_dialog_title", "zh-TW", "屏蔽菜單欄");
        addLocalizedString("block_menu_bar_dialog_title", "en", "Block Menu Bar");

        addLocalizedString("block_menu_bar_dialog_hint", "zh-CN", "输入要屏蔽菜单的网址，多个网址用逗号分隔");
        addLocalizedString("block_menu_bar_dialog_hint", "zh-TW", "輸入要屏蔽菜單的網址，多個網址用逗號分隔");
        addLocalizedString(
                "block_menu_bar_dialog_hint",
                "en",
                "Enter URLs to block menu, separate multiple URLs with commas");

        addLocalizedString("block_menu_bar_input_hint", "zh-CN", "例如：example.com,test.com");
        addLocalizedString("block_menu_bar_input_hint", "zh-TW", "例如：example.com,test.com");
        addLocalizedString("block_menu_bar_input_hint", "en", "E.g.: example.com,test.com");

        addLocalizedString("block_menu_bar_saved", "zh-CN", "设置已保存");
        addLocalizedString("block_menu_bar_saved", "zh-TW", "設置已保存");
        addLocalizedString("block_menu_bar_saved", "en", "Settings saved");

        addLocalizedString("cookie_management_title", "zh-CN", "Cookie管理");
        addLocalizedString("cookie_management_title", "zh-TW", "Cookie管理");
        addLocalizedString("cookie_management_title", "en", "Cookie Management");

        addLocalizedString("cookie_manager_loading", "zh-CN", "正在加载Cookie数据...");
        addLocalizedString("cookie_manager_loading", "zh-TW", "正在加載Cookie數據...");
        addLocalizedString("cookie_manager_loading", "en", "Loading cookie data...");

        addLocalizedString("cookie_manager_empty", "zh-CN", "没有找到Cookie数据");
        addLocalizedString("cookie_manager_empty", "zh-TW", "沒有找到Cookie數據");
        addLocalizedString("cookie_manager_empty", "en", "No cookie data found");

        addLocalizedString("cookie_management_refreshed", "zh-CN", "刷新成功");
        addLocalizedString("cookie_management_refreshed", "zh-TW", "刷新成功");
        addLocalizedString("cookie_management_refreshed", "en", "Refresh successful");

        addLocalizedString("cookie_detail_dialog_title", "zh-CN", "Cookie详情");
        addLocalizedString("cookie_detail_dialog_title", "zh-TW", "Cookie詳情");
        addLocalizedString("cookie_detail_dialog_title", "en", "Cookie Details");

        addLocalizedString("cookie_field_host_key", "zh-CN", "域名");
        addLocalizedString("cookie_field_host_key", "zh-TW", "網域");
        addLocalizedString("cookie_field_host_key", "en", "Host");

        addLocalizedString("cookie_field_name", "zh-CN", "名称");
        addLocalizedString("cookie_field_name", "zh-TW", "名稱");
        addLocalizedString("cookie_field_name", "en", "Name");

        addLocalizedString("cookie_field_value", "zh-CN", "值");
        addLocalizedString("cookie_field_value", "zh-TW", "值");
        addLocalizedString("cookie_field_value", "en", "Value");

        addLocalizedString("cookie_field_path", "zh-CN", "路径");
        addLocalizedString("cookie_field_path", "zh-TW", "路徑");
        addLocalizedString("cookie_field_path", "en", "Path");

        addLocalizedString("cookie_field_creation_time", "zh-CN", "创建时间");
        addLocalizedString("cookie_field_creation_time", "zh-TW", "建立時間");
        addLocalizedString("cookie_field_creation_time", "en", "Creation Time");

        addLocalizedString("cookie_field_last_access", "zh-CN", "最后访问");
        addLocalizedString("cookie_field_last_access", "zh-TW", "最後訪問");
        addLocalizedString("cookie_field_last_access", "en", "Last Access");

        addLocalizedString("cookie_field_expires", "zh-CN", "过期时间");
        addLocalizedString("cookie_field_expires", "zh-TW", "過期時間");
        addLocalizedString("cookie_field_expires", "en", "Expires");

        addLocalizedString("cookie_field_last_update", "zh-CN", "最后更新");
        addLocalizedString("cookie_field_last_update", "zh-TW", "最後更新");
        addLocalizedString("cookie_field_last_update", "en", "Last Update");

        addLocalizedString("cookie_field_secure", "zh-CN", "安全连接(HTTPS)");
        addLocalizedString("cookie_field_secure", "zh-TW", "安全連接(HTTPS)");
        addLocalizedString("cookie_field_secure", "en", "Secure (HTTPS)");

        addLocalizedString("cookie_field_httponly", "zh-CN", "HTTP Only");
        addLocalizedString("cookie_field_httponly", "zh-TW", "HTTP Only");
        addLocalizedString("cookie_field_httponly", "en", "HTTP Only");

        addLocalizedString("cookie_field_persistent", "zh-CN", "持久化");
        addLocalizedString("cookie_field_persistent", "zh-TW", "持久化");
        addLocalizedString("cookie_field_persistent", "en", "Persistent");

        addLocalizedString("cookie_field_has_expires", "zh-CN", "有过期时间");
        addLocalizedString("cookie_field_has_expires", "zh-TW", "有過期時間");
        addLocalizedString("cookie_field_has_expires", "en", "Has Expires");

        addLocalizedString("cookie_field_priority", "zh-CN", "优先级");
        addLocalizedString("cookie_field_priority", "zh-TW", "優先級");
        addLocalizedString("cookie_field_priority", "en", "Priority");

        addLocalizedString("cookie_field_samesite", "zh-CN", "SameSite");
        addLocalizedString("cookie_field_samesite", "zh-TW", "SameSite");
        addLocalizedString("cookie_field_samesite", "en", "SameSite");

        addLocalizedString("cookie_field_source_port", "zh-CN", "源端口");
        addLocalizedString("cookie_field_source_port", "zh-TW", "來源端口");
        addLocalizedString("cookie_field_source_port", "en", "Source Port");

        addLocalizedString("cookie_field_source_type", "zh-CN", "源类型");
        addLocalizedString("cookie_field_source_type", "zh-TW", "來源類型");
        addLocalizedString("cookie_field_source_type", "en", "Source Type");

        addLocalizedString("cookie_delete_confirm_title", "zh-CN", "确认删除");
        addLocalizedString("cookie_delete_confirm_title", "zh-TW", "確認刪除");
        addLocalizedString("cookie_delete_confirm_title", "en", "Confirm Delete");

        addLocalizedString("cookie_delete_confirm_msg", "zh-CN", "确定要删除选中的Cookie吗？此操作不可撤销。");
        addLocalizedString("cookie_delete_confirm_msg", "zh-TW", "確定要刪除選中的Cookie嗎？此操作不可撤銷。");
        addLocalizedString(
                "cookie_delete_confirm_msg",
                "en",
                "Are you sure you want to delete the selected cookies? This operation cannot be"
                    + " undone.");

        addLocalizedString("cookie_delete_error", "zh-CN", "删除Cookie时发生错误");
        addLocalizedString("cookie_delete_error", "zh-TW", "刪除Cookie時發生錯誤");
        addLocalizedString("cookie_delete_error", "en", "Error occurred while deleting cookies");

        addLocalizedString("cookie_detail_basic_info", "zh-CN", "基本信息");
        addLocalizedString("cookie_detail_basic_info", "zh-TW", "基本資訊");
        addLocalizedString("cookie_detail_basic_info", "en", "Basic Information");

        addLocalizedString("cookie_detail_time_info", "zh-CN", "时间信息");
        addLocalizedString("cookie_detail_time_info", "zh-TW", "時間資訊");
        addLocalizedString("cookie_detail_time_info", "en", "Time Information");

        addLocalizedString("cookie_detail_security_info", "zh-CN", "安全信息");
        addLocalizedString("cookie_detail_security_info", "zh-TW", "安全資訊");
        addLocalizedString("cookie_detail_security_info", "en", "Security Information");

        addLocalizedString("cookie_detail_advanced_info", "zh-CN", "高级信息");
        addLocalizedString("cookie_detail_advanced_info", "zh-TW", "進階資訊");
        addLocalizedString("cookie_detail_advanced_info", "en", "Advanced Information");

        addLocalizedString("cookie_field_unknown", "zh-CN", "未知");
        addLocalizedString("cookie_field_unknown", "zh-TW", "未知");
        addLocalizedString("cookie_field_unknown", "en", "Unknown");

        addLocalizedString("cookie_field_session", "zh-CN", "会话Cookie");
        addLocalizedString("cookie_field_session", "zh-TW", "工作階段Cookie");
        addLocalizedString("cookie_field_session", "en", "Session Cookie");

        addLocalizedString("cookie_field_default", "zh-CN", "默认");
        addLocalizedString("cookie_field_default", "zh-TW", "預設");
        addLocalizedString("cookie_field_default", "en", "Default");

        addLocalizedString("cookie_samesite_none", "zh-CN", "未设置");
        addLocalizedString("cookie_samesite_none", "zh-TW", "未設定");
        addLocalizedString("cookie_samesite_none", "en", "Not Set");

        addLocalizedString("cookie_samesite_lax", "zh-CN", "宽松模式");
        addLocalizedString("cookie_samesite_lax", "zh-TW", "寬鬆模式");
        addLocalizedString("cookie_samesite_lax", "en", "Lax Mode");

        addLocalizedString("cookie_samesite_strict", "zh-CN", "严格模式");
        addLocalizedString("cookie_samesite_strict", "zh-TW", "嚴格模式");
        addLocalizedString("cookie_samesite_strict", "en", "Strict Mode");

        addLocalizedString("cookie_samesite_unknown", "zh-CN", "未知 (%d)");
        addLocalizedString("cookie_samesite_unknown", "zh-TW", "未知 (%d)");
        addLocalizedString("cookie_samesite_unknown", "en", "Unknown (%d)");

        addLocalizedString("cookie_source_type_none", "zh-CN", "未设置");
        addLocalizedString("cookie_source_type_none", "zh-TW", "未設定");
        addLocalizedString("cookie_source_type_none", "en", "Not Set");

        addLocalizedString("cookie_source_type_http", "zh-CN", "HTTP");
        addLocalizedString("cookie_source_type_http", "zh-TW", "HTTP");
        addLocalizedString("cookie_source_type_http", "en", "HTTP");

        addLocalizedString("cookie_source_type_https", "zh-CN", "HTTPS");
        addLocalizedString("cookie_source_type_https", "zh-TW", "HTTPS");
        addLocalizedString("cookie_source_type_https", "en", "HTTPS");

        addLocalizedString("cookie_source_type_file", "zh-CN", "文件");
        addLocalizedString("cookie_source_type_file", "zh-TW", "檔案");
        addLocalizedString("cookie_source_type_file", "en", "File");

        addLocalizedString("cookie_source_type_unknown", "zh-CN", "未知 (%d)");
        addLocalizedString("cookie_source_type_unknown", "zh-TW", "未知 (%d)");
        addLocalizedString("cookie_source_type_unknown", "en", "Unknown (%d)");

        addLocalizedString("cookie_unknown_domain", "zh-CN", "未知域名");
        addLocalizedString("cookie_unknown_domain", "zh-TW", "未知網域");
        addLocalizedString("cookie_unknown_domain", "en", "Unknown Domain");

        addLocalizedString("cookie_manager_delete_btn", "zh-CN", "确定");
        addLocalizedString("cookie_manager_delete_btn", "zh-TW", "確定");
        addLocalizedString("cookie_manager_delete_btn", "en", "Delete");

        addLocalizedString("cookie_domain_count_label", "zh-CN", "%d 个Cookie");
        addLocalizedString("cookie_domain_count_label", "zh-TW", "%d 個Cookie");
        addLocalizedString("cookie_domain_count_label", "en", "%d cookies");

        addLocalizedString("cookie_delete_success", "zh-CN", "已删除选中的Cookie");
        addLocalizedString("cookie_delete_success", "zh-TW", "已刪除選中的Cookie");
        addLocalizedString("cookie_delete_success", "en", "Selected cookies deleted");

        addLocalizedString("cookie_delete_no_selected", "zh-CN", "没有选中要删除的Cookie");
        addLocalizedString("cookie_delete_no_selected", "zh-TW", "沒有選中要刪除的Cookie");
        addLocalizedString(
                "cookie_delete_no_selected", "en", "No cookies are selected for deletion");

        addLocalizedString(
                "cookie_domain_delete_selected_confirm_msg",
                "zh-CN",
                "确定要删除选中域名下的所有Cookie吗？此操作不可撤销。");
        addLocalizedString(
                "cookie_domain_delete_selected_confirm_msg",
                "zh-TW",
                "確定要刪除選中網域下的所有Cookie嗎？此操作不可撤銷。");
        addLocalizedString(
                "cookie_domain_delete_selected_confirm_msg",
                "en",
                "Are you sure you want to delete all cookies from the selected domains? This"
                    + " operation cannot be undone.");

        addLocalizedString(
                "cookie_domain_delete_selected_success", "zh-CN", "已删除 %d 个域名的共 %d 个Cookie");
        addLocalizedString(
                "cookie_domain_delete_selected_success", "zh-TW", "已刪除 %d 個網域的共 %d 個Cookie");
        addLocalizedString(
                "cookie_domain_delete_selected_success",
                "en",
                "Deleted %d cookies from %d domains");

        addLocalizedString("via_action_edit", "zh-CN", "编辑");
        addLocalizedString("via_action_edit", "zh-TW", "編輯");
        addLocalizedString("via_action_edit", "en", "Edit");

        addLocalizedString("via_action_done", "zh-CN", "完成");
        addLocalizedString("via_action_done", "zh-TW", "完成");
        addLocalizedString("via_action_done", "en", "Done");

        addLocalizedString("via_action_select_all", "zh-CN", "全选");
        addLocalizedString("via_action_select_all", "zh-TW", "全選");
        addLocalizedString("via_action_select_all", "en", "Select all");

        addLocalizedString("via_action_unselect_all", "zh-CN", "取消全选");
        addLocalizedString("via_action_unselect_all", "zh-TW", "取消全選");
        addLocalizedString("via_action_unselect_all", "en", "Cancel all");

        addLocalizedString("via_action_delete", "zh-CN", "删除");
        addLocalizedString("via_action_delete", "zh-TW", "刪除");
        addLocalizedString("via_action_delete", "en", "Delete");

        addLocalizedString("via_action_delete_count", "zh-CN", "删除 (%1$d)");
        addLocalizedString("via_action_delete_count", "zh-TW", "刪除 (%1$d)");
        addLocalizedString("via_action_delete_count", "en", "Delete (%1$d)");

        addLocalizedString("via_action_more", "zh-CN", "更多");
        addLocalizedString("via_action_more", "zh-TW", "更多");
        addLocalizedString("via_action_more", "en", "More");

        addLocalizedString("via_action_move", "zh-CN", "移动");
        addLocalizedString("via_action_move", "zh-TW", "移動");
        addLocalizedString("via_action_move", "en", "Move");

        addLocalizedString("via_action_open", "zh-CN", "打开");
        addLocalizedString("via_action_open", "zh-TW", "打開");
        addLocalizedString("via_action_open", "en", "Open");

        addLocalizedString("via_search_hint", "zh-CN", "搜索");
        addLocalizedString("via_search_hint", "zh-TW", "搜尋");
        addLocalizedString("via_search_hint", "en", "Search");

        addLocalizedString("via_item_sort", "zh-CN", "排序");
        addLocalizedString("via_item_sort", "zh-TW", "排序");
        addLocalizedString("via_item_sort", "en", "Sort");

        addLocalizedString("cookie_manager_refresh", "zh-CN", "刷新");
        addLocalizedString("cookie_manager_refresh", "zh-TW", "重新整理");
        addLocalizedString("cookie_manager_refresh", "en", "Refresh");

        addLocalizedString("cookie_domain_search_hint", "zh-CN", "搜索域名...");
        addLocalizedString("cookie_domain_search_hint", "zh-TW", "搜尋網域...");
        addLocalizedString("cookie_domain_search_hint", "en", "Search domains...");

        addLocalizedString("cookie_time_format_error", "zh-CN", "时间格式错误");
        addLocalizedString("cookie_time_format_error", "zh-TW", "時間格式錯誤");
        addLocalizedString("cookie_time_format_error", "en", "Time format error");

        addLocalizedString("cookie_value_copied", "zh-CN", "已复制到剪贴板");
        addLocalizedString("cookie_value_copied", "zh-TW", "已複製到剪貼簿");
        addLocalizedString("cookie_value_copied", "en", "Copied to clipboard");

        addLocalizedString("cookie_save_failed", "zh-CN", "保存失败");
        addLocalizedString("cookie_save_failed", "zh-TW", "儲存失敗");
        addLocalizedString("cookie_save_failed", "en", "Save failed");

        addLocalizedString("network_source_title", "zh-CN", "网络源");
        addLocalizedString("network_source_title", "zh-TW", "網路源");
        addLocalizedString("network_source_title", "en", "Network Source");

        addLocalizedString("network_source_hint", "zh-CN", "选择主题和脚本等资源的下载源");
        addLocalizedString("network_source_hint", "zh-TW", "選擇主題和腳本等資源的下載源");
        addLocalizedString(
                "network_source_hint",
                "en",
                "Select the download source for themes, scripts and other resources");

        addLocalizedString("network_source_changed", "zh-CN", "网络源已切换至");
        addLocalizedString("network_source_changed", "zh-TW", "網路源已切換至");
        addLocalizedString("network_source_changed", "en", "Network source changed to");

        addLocalizedString("network_source_vercel", "zh-CN", "Vercel");
        addLocalizedString("network_source_vercel", "zh-TW", "Vercel");
        addLocalizedString("network_source_vercel", "en", "Vercel");

        addLocalizedString("network_source_github", "zh-CN", "GitHub");
        addLocalizedString("network_source_github", "zh-TW", "GitHub");
        addLocalizedString("network_source_github", "en", "GitHub");

        addLocalizedString("mapping_sync_config_title", "zh-CN", "同步配置");
        addLocalizedString("mapping_sync_config_title", "zh-TW", "同步配置");
        addLocalizedString("mapping_sync_config_title", "en", "Sync Config");

        addLocalizedString("mapping_sync_config_hint", "zh-CN", "从网络同步最新版本的Via配置");
        addLocalizedString("mapping_sync_config_hint", "zh-TW", "從網路同步最新版本的Via配置");
        addLocalizedString(
                "mapping_sync_config_hint",
                "en",
                "Sync the latest version of Via configuration from network");

        addLocalizedString("mapping_sync_button", "zh-CN", "同步");
        addLocalizedString("mapping_sync_button", "zh-TW", "同步");
        addLocalizedString("mapping_sync_button", "en", "Sync");

        addLocalizedString("mapping_sync_title", "zh-CN", "同步网络配置");
        addLocalizedString("mapping_sync_title", "zh-TW", "同步網路配置");
        addLocalizedString("mapping_sync_title", "en", "Sync Network Config");

        addLocalizedString("mapping_sync_hint", "zh-CN", "从网络同步最新版本的Mapping配置");
        addLocalizedString("mapping_sync_hint", "zh-TW", "從網路同步最新版本的Mapping配置");
        addLocalizedString(
                "mapping_sync_hint",
                "en",
                "Sync the latest version of Mapping configuration from network");

        addLocalizedString("mapping_sync_success", "zh-CN", "同步成功，已添加%d个新版本支持");
        addLocalizedString("mapping_sync_success", "zh-TW", "同步成功，已添加%d個新版本支持");
        addLocalizedString(
                "mapping_sync_success", "en", "Sync successful, added %d new version supports");

        addLocalizedString("mapping_sync_failed", "zh-CN", "同步失败，请检查网络连接");
        addLocalizedString("mapping_sync_failed", "zh-TW", "同步失敗，請檢查網路連接");
        addLocalizedString(
                "mapping_sync_failed", "en", "Sync failed, please check network connection");

        addLocalizedString("mapping_sync_no_update", "zh-CN", "暂无新版本配置");
        addLocalizedString("mapping_sync_no_update", "zh-TW", "暫無新版本配置");
        addLocalizedString(
                "mapping_sync_no_update", "en", "No new version configuration available");

        addLocalizedString("mapping_sync_loading", "zh-CN", "正在同步...");
        addLocalizedString("mapping_sync_loading", "zh-TW", "正在同步...");
        addLocalizedString("mapping_sync_loading", "en", "Syncing...");

        addLocalizedString("module_theme_title", "zh-CN", "模块主题");
        addLocalizedString("module_theme_title", "zh-TW", "模組主題");
        addLocalizedString("module_theme_title", "en", "Module Theme");

        addLocalizedString("module_theme_auto", "zh-CN", "跟随系统");
        addLocalizedString("module_theme_auto", "zh-TW", "跟隨系統");
        addLocalizedString("module_theme_auto", "en", "Follow System");

        addLocalizedString("module_theme_light", "zh-CN", "重阳");
        addLocalizedString("module_theme_light", "zh-TW", "重陽");
        addLocalizedString("module_theme_light", "en", "Light Mode");

        addLocalizedString("module_theme_dark", "zh-CN", "九阴");
        addLocalizedString("module_theme_dark", "zh-TW", "九陰");
        addLocalizedString("module_theme_dark", "en", "Dark Mode");

        addLocalizedString("module_theme_qingxia", "zh-CN", "青夏");
        addLocalizedString("module_theme_qingxia", "zh-TW", "青夏");
        addLocalizedString("module_theme_qingxia", "en", "Qing Xia");

        addLocalizedString("module_theme_changed", "zh-CN", "主题已切换至");
        addLocalizedString("module_theme_changed", "zh-TW", "主題已切換至");
        addLocalizedString("module_theme_changed", "en", "Theme changed to");

        addLocalizedString("auto_update_switch", "zh-CN", "自动检查更新");
        addLocalizedString("auto_update_switch", "zh-TW", "自動檢查更新");
        addLocalizedString("auto_update_switch", "en", "Auto Check Updates");

        addLocalizedString("custom_toast_switch", "zh-CN", "美化提示");
        addLocalizedString("custom_toast_switch", "zh-TW", "美化提示");
        addLocalizedString("custom_toast_switch", "en", "Custom Toast");

        addLocalizedString("custom_toast_hint", "zh-CN", "使用Via风格的提示消息");
        addLocalizedString("custom_toast_hint", "zh-TW", "使用Via風格的提示消息");
        addLocalizedString("custom_toast_hint", "en", "Use Via style prompt messages");

        addLocalizedString("disable_page_ripple_switch", "zh-CN", "动画对齐");
        addLocalizedString("disable_page_ripple_switch", "zh-TW", "動畫對齊");
        addLocalizedString("disable_page_ripple_switch", "en", "Animation Alignment");

        addLocalizedString(
                "disable_page_ripple_hint", "zh-CN", "对齐 Via 7.3.3+ 的点击效果，打开标准页面不再显示按下涟漪");
        addLocalizedString(
                "disable_page_ripple_hint", "zh-TW", "對齊 Via 7.3.3+ 的點擊效果，開啟標準頁面不再顯示按下漣漪");
        addLocalizedString(
                "disable_page_ripple_hint",
                "en",
                "Aligned with the click effect in Via 7.3.3+, the press ripple no longer appears"
                    + " when opening a standard page");

        addLocalizedString("module_entry_icon_switch", "zh-CN", "入口图标");
        addLocalizedString("module_entry_icon_switch", "zh-TW", "入口圖標");
        addLocalizedString("module_entry_icon_switch", "en", "Entry Icon");

        addLocalizedString("module_entry_icon_hint", "zh-CN", "在 Via 设置列表中为模块入口显示图标");
        addLocalizedString("module_entry_icon_hint", "zh-TW", "在 Via 設定列表中為模組入口顯示圖標");
        addLocalizedString(
                "module_entry_icon_hint",
                "en",
                "Show an icon for the module entry in Via's settings list");

        addLocalizedString("settings_search_switch", "zh-CN", "设置项搜索");
        addLocalizedString("settings_search_switch", "zh-TW", "設定項搜尋");
        addLocalizedString("settings_search_switch", "en", "Settings Search");

        addLocalizedString("settings_search_hint", "zh-CN", "支持在 Via 设置顶部搜索框搜索模块设置项");
        addLocalizedString("settings_search_hint", "zh-TW", "支援在 Via 設定頂部搜尋框搜尋模組設定項");
        addLocalizedString(
                "settings_search_hint",
                "en",
                "Make module settings findable in Via's settings search");

        addLocalizedString("settings_search_warn_title", "zh-CN", "版本不兼容");
        addLocalizedString("settings_search_warn_title", "zh-TW", "版本不相容");
        addLocalizedString("settings_search_warn_title", "en", "Incompatible Version");

        addLocalizedString(
                "settings_search_warn_msg",
                "zh-CN",
                "当前 Via 版本低于 7.4.1，该版本并未引入设置页搜索，此功能可能不会生效，是否仍要开启？");
        addLocalizedString(
                "settings_search_warn_msg",
                "zh-TW",
                "當前 Via 版本低於 7.4.1，該版本並未引入設定頁搜尋，此功能可能不會生效，是否仍要開啟？");
        addLocalizedString(
                "settings_search_warn_msg",
                "en",
                "The current Via version is below 7.4.1, which does not include the search feature"
                    + " on the Settings page. This feature may not take effect. Enable it anyway?");

        addLocalizedString("developer_mode_switch", "zh-CN", "开发者模式");
        addLocalizedString("developer_mode_switch", "zh-TW", "開發者模式");
        addLocalizedString("developer_mode_switch", "en", "Developer Mode");

        addLocalizedString("developer_mode_hint", "zh-CN", "输出详细日志到文件，便于调试");
        addLocalizedString("developer_mode_hint", "zh-TW", "輸出詳細日誌到文件，便於調試");
        addLocalizedString(
                "developer_mode_hint", "en", "Output detailed logs to file for debugging");

        addLocalizedString("new_version_found", "zh-CN", "发现新版本 %s");
        addLocalizedString("new_version_found", "zh-TW", "發現新版本 %s");
        addLocalizedString("new_version_found", "en", "New Version %s Found");

        addLocalizedString("download_now", "zh-CN", "立即下载");
        addLocalizedString("download_now", "zh-TW", "立即下載");
        addLocalizedString("download_now", "en", "Download");

        addLocalizedString("later", "zh-CN", "以后再说");
        addLocalizedString("later", "zh-TW", "以後再說");
        addLocalizedString("later", "en", "Later");

        addLocalizedString("cannot_open_download_link", "zh-CN", "无法打开下载链接");
        addLocalizedString("cannot_open_download_link", "zh-TW", "無法開啟下載連結");
        addLocalizedString("cannot_open_download_link", "en", "Cannot open download link");

        addLocalizedString("update_log_title", "zh-CN", "更新内容");
        addLocalizedString("update_log_title", "zh-TW", "更新內容");
        addLocalizedString("update_log_title", "en", "Update Log");

        addLocalizedString("update_dialog_title", "zh-CN", "BetterVia 有新版本");
        addLocalizedString("update_dialog_title", "zh-TW", "BetterVia 有新版本");
        addLocalizedString("update_dialog_title", "en", "BetterVia Update Available");

        addLocalizedString("module_settings_subtitle", "zh-CN", "让Via变得更好");
        addLocalizedString("module_settings_subtitle", "zh-TW", "讓Via變得更好");
        addLocalizedString("module_settings_subtitle", "en", "Make Via Better");

        addLocalizedString("themes_loading", "zh-CN", "正在加载主题...");
        addLocalizedString("themes_loading", "zh-TW", "正在加載主題...");
        addLocalizedString("themes_loading", "en", "Loading themes...");

        addLocalizedString("themes_load_failed", "zh-CN", "主题加载失败");
        addLocalizedString("themes_load_failed", "zh-TW", "主題加載失敗");
        addLocalizedString("themes_load_failed", "en", "Failed to load themes");

        addLocalizedString("check_network", "zh-CN", "请检查网络连接后重试");
        addLocalizedString("check_network", "zh-TW", "請檢查網路連接後重試");
        addLocalizedString(
                "check_network", "en", "Please check your network connection and try again");

        addLocalizedString("user_agent_title", "zh-CN", "浏览器标识");
        addLocalizedString("user_agent_title", "zh-TW", "瀏覽器標識");
        addLocalizedString("user_agent_title", "en", "User Agent");

        addLocalizedString("user_agent_config", "zh-CN", "查看");
        addLocalizedString("user_agent_config", "zh-TW", "查看");
        addLocalizedString("user_agent_config", "en", "View");

        addLocalizedString("user_agent_hint", "zh-CN", "查看和复制各种浏览器的 User-Agent");
        addLocalizedString("user_agent_hint", "zh-TW", "查看和複製各種瀏覽器的 User-Agent");
        addLocalizedString(
                "user_agent_hint", "en", "View and copy User-Agents for various browsers");

        addLocalizedString("user_agent_copied", "zh-CN", "UA已复制到剪贴板");
        addLocalizedString("user_agent_copied", "zh-TW", "UA已複製到剪貼簿");
        addLocalizedString("user_agent_copied", "en", "UA copied to clipboard");

        addLocalizedString("ua_name_baidu", "zh-CN", "百度");
        addLocalizedString("ua_name_baidu", "zh-TW", "百度");
        addLocalizedString("ua_name_baidu", "en", "Baidu");

        addLocalizedString("ua_name_xiaomi", "zh-CN", "小米浏览器");
        addLocalizedString("ua_name_xiaomi", "zh-TW", "小米瀏覽器");
        addLocalizedString("ua_name_xiaomi", "en", "Xiaomi Browser");

        addLocalizedString("ua_name_huawei", "zh-CN", "华为浏览器");
        addLocalizedString("ua_name_huawei", "zh-TW", "華為瀏覽器");
        addLocalizedString("ua_name_huawei", "en", "Huawei Browser");

        addLocalizedString("ua_name_uc", "zh-CN", "UC浏览器");
        addLocalizedString("ua_name_uc", "zh-TW", "UC瀏覽器");
        addLocalizedString("ua_name_uc", "en", "UC Browser");

        addLocalizedString("ua_name_edge", "zh-CN", "Edge浏览器");
        addLocalizedString("ua_name_edge", "zh-TW", "Edge瀏覽器");
        addLocalizedString("ua_name_edge", "en", "Edge Browser");

        addLocalizedString("ua_name_qq", "zh-CN", "QQ浏览器");
        addLocalizedString("ua_name_qq", "zh-TW", "QQ瀏覽器");
        addLocalizedString("ua_name_qq", "en", "QQ Browser");

        addLocalizedString("ua_name_quark", "zh-CN", "夸克浏览器");
        addLocalizedString("ua_name_quark", "zh-TW", "夸克瀏覽器");
        addLocalizedString("ua_name_quark", "en", "Quark Browser");

        addLocalizedString("ua_name_360", "zh-CN", "360浏览器");
        addLocalizedString("ua_name_360", "zh-TW", "360瀏覽器");
        addLocalizedString("ua_name_360", "en", "360 Browser");

        addLocalizedString("ua_name_simple", "zh-CN", "简单搜索");
        addLocalizedString("ua_name_simple", "zh-TW", "簡單搜尋");
        addLocalizedString("ua_name_simple", "en", "Simple Search");

        addLocalizedString("ua_name_chrome", "zh-CN", "Chrome");
        addLocalizedString("ua_name_chrome", "zh-TW", "Chrome");
        addLocalizedString("ua_name_chrome", "en", "Chrome");

        addLocalizedString("ua_name_wechat", "zh-CN", "微信");
        addLocalizedString("ua_name_wechat", "zh-TW", "微信");
        addLocalizedString("ua_name_wechat", "en", "WeChat");

        addLocalizedString("ua_name_iphone", "zh-CN", "iPhone");
        addLocalizedString("ua_name_iphone", "zh-TW", "iPhone");
        addLocalizedString("ua_name_iphone", "en", "iPhone");

        addLocalizedString("ua_name_taobao", "zh-CN", "淘宝浏览器");
        addLocalizedString("ua_name_taobao", "zh-TW", "淘寶瀏覽器");
        addLocalizedString("ua_name_taobao", "en", "Taobao Browser");

        addLocalizedString("development_toast", "zh-CN", "正在开发中，敬请期待");
        addLocalizedString("development_toast", "zh-TW", "正在開發中，敬請期待");
        addLocalizedString("development_toast", "en", "Under development, stay tuned");

        addLocalizedString("just_trust_me_switch", "zh-CN", "SSL证书绕过");
        addLocalizedString("just_trust_me_switch", "zh-TW", "SSL證書繞過");
        addLocalizedString("just_trust_me_switch", "en", "SSL Certificate Bypass");

        addLocalizedString("just_trust_me_hint", "zh-CN", "绕过SSL证书验证，用于调试和抓包");
        addLocalizedString("just_trust_me_hint", "zh-TW", "繞過SSL證書驗證，用於調試和抓包");
        addLocalizedString(
                "just_trust_me_hint",
                "en",
                "Bypass SSL certificate verification for debugging and packet capture");

        addLocalizedString("about_title", "zh-CN", "关于");
        addLocalizedString("about_title", "zh-TW", "關於");
        addLocalizedString("about_title", "en", "About");

        addLocalizedString("about_view", "zh-CN", "查看");
        addLocalizedString("about_view", "zh-TW", "查看");
        addLocalizedString("about_view", "en", "View");

        addLocalizedString("about_subtitle", "zh-CN", "让 Via 变得更好");
        addLocalizedString("about_subtitle", "zh-TW", "讓 Via 變得更好");
        addLocalizedString("about_subtitle", "en", "Make Via Better");

        addLocalizedString("about_check_update", "zh-CN", "检查更新");
        addLocalizedString("about_check_update", "zh-TW", "檢查更新");
        addLocalizedString("about_check_update", "en", "Check Update");

        addLocalizedString("check_update_no_update", "zh-CN", "当前已是最新版本");
        addLocalizedString("check_update_no_update", "zh-TW", "目前已經是最新版本");
        addLocalizedString("check_update_no_update", "en", "Already up to date");

        addLocalizedString("check_update_failed", "zh-CN", "检查更新失败，请检查网络");
        addLocalizedString("check_update_failed", "zh-TW", "檢查更新失敗，請檢查網路");
        addLocalizedString(
                "check_update_failed", "en", "Update check failed, please check network");

        addLocalizedString("about_github_repo", "zh-CN", "GitHub 仓库");
        addLocalizedString("about_github_repo", "zh-TW", "GitHub 倉庫");
        addLocalizedString("about_github_repo", "en", "GitHub Repository");

        addLocalizedString("about_author_blog", "zh-CN", "作者博客");
        addLocalizedString("about_author_blog", "zh-TW", "作者部落格");
        addLocalizedString("about_author_blog", "en", "Author's Blog");

        addLocalizedString("about_email", "zh-CN", "作者邮箱");
        addLocalizedString("about_email", "zh-TW", "作者郵箱");
        addLocalizedString("about_email", "en", "Author's Email");

        addLocalizedString("about_telegram", "zh-CN", "Telegram 群组");
        addLocalizedString("about_telegram", "zh-TW", "Telegram 群組");
        addLocalizedString("about_telegram", "en", "Telegram Group");

        addLocalizedString("about_download", "zh-CN", "发行渠道");
        addLocalizedString("about_download", "zh-TW", "發行渠道");
        addLocalizedString("about_download", "en", "Download Channel");

        addLocalizedString("about_changelog", "zh-CN", "更新记录");
        addLocalizedString("about_changelog", "zh-TW", "更新記錄");
        addLocalizedString("about_changelog", "en", "Changelog");

        addLocalizedString("about_faq", "zh-CN", "常见问题");
        addLocalizedString("about_faq", "zh-TW", "常見問題");
        addLocalizedString("about_faq", "en", "FAQ");

        addLocalizedString("about_user_agreement", "zh-CN", "用户协议");
        addLocalizedString("about_user_agreement", "zh-TW", "用戶協議");
        addLocalizedString("about_user_agreement", "en", "User Agreement");

        addLocalizedString("about_credits", "zh-CN", "开源许可证");
        addLocalizedString("about_credits", "zh-TW", "開源許可證");
        addLocalizedString("about_credits", "en", "Open Source License");

        addLocalizedString("about_withdraw", "zh-CN", "撤回用户协议同意");
        addLocalizedString("about_withdraw", "zh-TW", "撤回用戶協議同意");
        addLocalizedString("about_withdraw", "en", "Withdraw Agreement");

        addLocalizedString("about_easter_egg", "zh-CN", "戳我干啥？૮₍ ˊᯅˋ₎ა");
        addLocalizedString("about_easter_egg", "zh-TW", "戳我幹嘛？૮₍ ˊᯅˋ₎ა");
        addLocalizedString("about_easter_egg", "en", "Why are you poking me? ૮₍ ˊᯅˋ₎ა");

        addLocalizedString("info_title", "zh-CN", "信息");
        addLocalizedString("info_title", "zh-TW", "資訊");
        addLocalizedString("info_title", "en", "Info");

        addLocalizedString("info_section_build", "zh-CN", "构建信息");
        addLocalizedString("info_section_build", "zh-TW", "構建資訊");
        addLocalizedString("info_section_build", "en", "Build Info");

        addLocalizedString("info_section_runtime", "zh-CN", "运行信息");
        addLocalizedString("info_section_runtime", "zh-TW", "執行資訊");
        addLocalizedString("info_section_runtime", "en", "Runtime Info");

        addLocalizedString("info_section_device", "zh-CN", "设备信息");
        addLocalizedString("info_section_device", "zh-TW", "裝置資訊");
        addLocalizedString("info_section_device", "en", "Device Info");

        addLocalizedString("info_status_title", "zh-CN", "BetterVia");
        addLocalizedString("info_status_title", "zh-TW", "BetterVia");
        addLocalizedString("info_status_title", "en", "BetterVia");

        addLocalizedString("info_status_working", "zh-CN", "正在工作");
        addLocalizedString("info_status_working", "zh-TW", "正在工作");
        addLocalizedString("info_status_working", "en", "Working");

        addLocalizedString("info_card_mode_portable", "zh-CN", "内置模式");
        addLocalizedString("info_card_mode_portable", "zh-TW", "內建模式");
        addLocalizedString("info_card_mode_portable", "en", "Built-in Mode");

        addLocalizedString("info_card_mode_inject", "zh-CN", "注入模式");
        addLocalizedString("info_card_mode_inject", "zh-TW", "注入模式");
        addLocalizedString("info_card_mode_inject", "en", "Inject Mode");

        addLocalizedString("info_mode_detecting", "zh-CN", "正在检测…");
        addLocalizedString("info_mode_detecting", "zh-TW", "正在檢測…");
        addLocalizedString("info_mode_detecting", "en", "Detecting…");

        addLocalizedString("info_build_version", "zh-CN", "模块版本");
        addLocalizedString("info_build_version", "zh-TW", "模組版本");
        addLocalizedString("info_build_version", "en", "Module Version");

        addLocalizedString("info_build_api", "zh-CN", "兼容接口");
        addLocalizedString("info_build_api", "zh-TW", "兼容介面");
        addLocalizedString("info_build_api", "en", "Compat API");

        addLocalizedString("info_build_time", "zh-CN", "构建时间");
        addLocalizedString("info_build_time", "zh-TW", "構建時間");
        addLocalizedString("info_build_time", "en", "Build Time");

        addLocalizedString("info_build_gradle", "zh-CN", "Gradle 版本");
        addLocalizedString("info_build_gradle", "zh-TW", "Gradle 版本");
        addLocalizedString("info_build_gradle", "en", "Gradle Version");

        addLocalizedString("info_build_scope", "zh-CN", "支持范围");
        addLocalizedString("info_build_scope", "zh-TW", "支援範圍");
        addLocalizedString("info_build_scope", "en", "Support Scope");

        addLocalizedString("info_build_effective", "zh-CN", "生效范围");
        addLocalizedString("info_build_effective", "zh-TW", "生效範圍");
        addLocalizedString("info_build_effective", "en", "Effective Scope");

        addLocalizedString("info_runtime_status", "zh-CN", "当前状态");
        addLocalizedString("info_runtime_status", "zh-TW", "當前狀態");
        addLocalizedString("info_runtime_status", "en", "Status");

        addLocalizedString("info_runtime_status_normal", "zh-CN", "正常");
        addLocalizedString("info_runtime_status_normal", "zh-TW", "正常");
        addLocalizedString("info_runtime_status_normal", "en", "Normal");

        addLocalizedString("info_runtime_status_inactive", "zh-CN", "未激活");
        addLocalizedString("info_runtime_status_inactive", "zh-TW", "未啟用");
        addLocalizedString("info_runtime_status_inactive", "en", "Inactive");

        addLocalizedString("info_runtime_status_uptime", "zh-CN", "正常运行%d时%d分%d秒");
        addLocalizedString("info_runtime_status_uptime", "zh-TW", "正常執行%d時%d分%d秒");
        addLocalizedString("info_runtime_status_uptime", "en", "Running for %dh %dm %ds");

        addLocalizedString("info_runtime_via", "zh-CN", "Via 版本");
        addLocalizedString("info_runtime_via", "zh-TW", "Via 版本");
        addLocalizedString("info_runtime_via", "en", "Via Version");

        addLocalizedString("info_runtime_package", "zh-CN", "宿主包名");
        addLocalizedString("info_runtime_package", "zh-TW", "宿主包名");
        addLocalizedString("info_runtime_package", "en", "Host Package");

        addLocalizedString("info_runtime_mapping", "zh-CN", "映射版本");
        addLocalizedString("info_runtime_mapping", "zh-TW", "對應版本");
        addLocalizedString("info_runtime_mapping", "en", "Mapping Version");

        addLocalizedString("info_runtime_mode", "zh-CN", "运行实现");
        addLocalizedString("info_runtime_mode", "zh-TW", "執行方式");
        addLocalizedString("info_runtime_mode", "en", "Runtime Mode");

        addLocalizedString("info_device_model", "zh-CN", "设备");
        addLocalizedString("info_device_model", "zh-TW", "裝置");
        addLocalizedString("info_device_model", "en", "Device");

        addLocalizedString("info_device_os", "zh-CN", "系统");
        addLocalizedString("info_device_os", "zh-TW", "系統");
        addLocalizedString("info_device_os", "en", "OS");

        addLocalizedString("info_device_arch", "zh-CN", "处理器架构");
        addLocalizedString("info_device_arch", "zh-TW", "處理器架構");
        addLocalizedString("info_device_arch", "en", "CPU Arch");

        addLocalizedString("info_device_kernel", "zh-CN", "内核版本");
        addLocalizedString("info_device_kernel", "zh-TW", "核心版本");
        addLocalizedString("info_device_kernel", "en", "Kernel Version");

        addLocalizedString("info_device_screen", "zh-CN", "屏幕");
        addLocalizedString("info_device_screen", "zh-TW", "螢幕");
        addLocalizedString("info_device_screen", "en", "Screen");

        addLocalizedString("info_device_security_patch", "zh-CN", "安全补丁");
        addLocalizedString("info_device_security_patch", "zh-TW", "安全性修補程式");
        addLocalizedString("info_device_security_patch", "en", "Security Patch");

        addLocalizedString("info_copied_toast", "zh-CN", "信息已复制");
        addLocalizedString("info_copied_toast", "zh-TW", "資訊已複製");
        addLocalizedString("info_copied_toast", "en", "Info copied");

        addLocalizedString("about_module_title", "zh-CN", "模块");
        addLocalizedString("about_module_title", "zh-TW", "模組");
        addLocalizedString("about_module_title", "en", "Module");

        addLocalizedString("about_version", "zh-CN", "版本");
        addLocalizedString("about_version", "zh-TW", "版本");
        addLocalizedString("about_version", "en", "Version");

        addLocalizedString("about_author", "zh-CN", "作者");
        addLocalizedString("about_author", "zh-TW", "作者");
        addLocalizedString("about_author", "en", "Author");

        addLocalizedString("about_github", "zh-CN", "GitHub");
        addLocalizedString("about_github", "zh-TW", "GitHub");
        addLocalizedString("about_github", "en", "GitHub");

        addLocalizedString("about_gitee", "zh-CN", "Gitee");
        addLocalizedString("about_gitee", "zh-TW", "Gitee");
        addLocalizedString("about_gitee", "en", "Gitee");

        addLocalizedString("about_xposed", "zh-CN", "Xposed Repo");
        addLocalizedString("about_xposed", "zh-TW", "Xposed Repo");
        addLocalizedString("about_xposed", "en", "Xposed Repo");

        addLocalizedString("about_xposed_repo", "zh-CN", "Xposed模块仓库");
        addLocalizedString("about_xposed_repo", "zh-TW", "Xposed模块仓库");
        addLocalizedString("about_xposed_repo", "en", "Xposed Module Repository");

        addLocalizedString("about_blog", "zh-CN", "Blog");
        addLocalizedString("about_blog", "zh-TW", "Blog");
        addLocalizedString("about_blog", "en", "Blog");

        addLocalizedString("about_blog_url", "zh-CN", "JiGuro的个人博客");
        addLocalizedString("about_blog_url", "zh-TW", "JiGuro的部落格");
        addLocalizedString("about_blog_url", "en", "JiGuro's Blog");

        addLocalizedString("start_url_message", "zh-CN", "链接已打开");
        addLocalizedString("start_url_message", "zh-TW", "鏈接已打開");
        addLocalizedString("start_url_message", "en", "Link is open");

        addLocalizedString("about_update_title", "zh-CN", "更新");
        addLocalizedString("about_update_title", "zh-TW", "更新");
        addLocalizedString("about_update_title", "en", "Update");

        addLocalizedString("about_update_log0", "zh-CN", "从 Via 1.2.0 版本切换到正式版 1.2.1");
        addLocalizedString("about_update_log0", "zh-TW", "從 Via 1.2.0 版本切換至正式版 1.2.1");
        addLocalizedString(
                "about_update_log0",
                "en",
                "Upgrade from Via version 1.2.0 to the official release 1.2.1");

        addLocalizedString("about_update_log1", "zh-CN", "新增老板手势功能，完美伪装，安心摸鱼");
        addLocalizedString("about_update_log1", "zh-TW", "新增老闆手勢功能，完美偽裝，安心偷懶");
        addLocalizedString(
                "about_update_log1",
                "en",
                "Added “Boss Gesture” feature for seamless camouflage, so you can slack off with"
                    + " peace of mind");

        addLocalizedString("about_update_log2", "zh-CN", "新增随机标识功能，防止追踪");
        addLocalizedString("about_update_log2", "zh-TW", "新增隨機標識功能，防止追蹤");
        addLocalizedString(
                "about_update_log2", "en", "Added random User-agent feature to prevent tracking");

        addLocalizedString("about_update_log3", "zh-CN", "优化网络源，提升远程维护性");
        addLocalizedString("about_update_log3", "zh-TW", "優化網路來源，提升遠端維護性");
        addLocalizedString(
                "about_update_log3",
                "en",
                "Optimized network sources to improve remote maintainability");

        addLocalizedString("about_update_log4", "zh-CN", "修复脚本仓库、用户沙箱的 Bug");
        addLocalizedString("about_update_log4", "zh-TW", "修復腳本儲存庫及使用者沙盒的錯誤");
        addLocalizedString(
                "about_update_log4", "en", "Fixed bugs in the script repository and user sandbox");

        addLocalizedString("about_update_log5", "zh-CN", "优化动画和 UI ，增强用户体验");
        addLocalizedString("about_update_log5", "zh-TW", "優化動畫與使用者介面，提升使用者體驗");
        addLocalizedString(
                "about_update_log5",
                "en",
                "Optimized animations and UI to enhance the user experience");

        addLocalizedString("about_thanks_title", "zh-CN", "鸣谢");
        addLocalizedString("about_thanks_title", "zh-TW", "鳴謝");
        addLocalizedString("about_thanks_title", "en", "Thanks");

        addLocalizedString(
                "about_thanks_content",
                "zh-CN",
                "Github，IntelliJ IDEA，AIDE+，AndroidIDE，AOSP，Xposed Framework"
                    + " API，Vercel，Cloudflare，apksig，MT管理器，NP管理器，DeepSeek，Kimi，ChatGPT，Google"
                    + " Gemini，CodeBuddy，Hitokoto，HTML2WEB，kkFileView，BaseMetas");
        addLocalizedString(
                "about_thanks_content",
                "zh-TW",
                "Github，IntelliJ IDEA，AIDE+，AndroidIDE，AOSP，Xposed Framework"
                    + " API，Vercel，Cloudflare，apksig，MT管理器，NP管理器，DeepSeek，Kimi，ChatGPT，Google"
                    + " Gemini，CodeBuddy，Hitokoto，HTML2WEB，kkFileView，BaseMetas");
        addLocalizedString(
                "about_thanks_content",
                "en",
                "Github，IntelliJ IDEA，AIDE+，AndroidIDE，AOSP，Xposed Framework"
                    + " API，Vercel，Cloudflare，apksig，MT Manager，NP"
                    + " Manager，DeepSeek，Kimi，ChatGPT，Google"
                    + " Gemini，CodeBuddy，Hitokoto，HTML2WEB，kkFileView，BaseMetas");

        addLocalizedString(
                "about_licence", "zh-CN", "BetterVia 为专有软件，未采用开源许可证，未经许可，不得引流、售卖、逆向及一切商业和修改");
        addLocalizedString(
                "about_licence", "zh-TW", "BetterVia 為專有軟體，未採用開源許可證，未經許可，不得引流、販賣、逆向及一切商業及修改");
        addLocalizedString(
                "about_licence",
                "en",
                "BetterVia is proprietary software and is not licensed under an open-source"
                    + " license. Redistribution, sale, reverse engineering, or any commercial use"
                    + " and modification are prohibited without permission");

        addLocalizedString(
                "about_licence_apksig",
                "zh-CN",
                "本软件使用了第三方开源组件 apksig - Android Open Source Project (AOSP) ，其采用许可证 Apache License"
                    + " 2.0 ，apksig 库的版权归属其原作者，受 Apache 2.0 许可证保护");
        addLocalizedString(
                "about_licence_apksig",
                "zh-TW",
                "本軟體使用了第三方開源元件 apksig - Android Open Source Project (AOSP) ，其採用授權 Apache License"
                    + " 2.0 ，apksig 庫的版權歸屬其原作者，受 Apache 2.0 授權保護");
        addLocalizedString(
                "about_licence_apksig",
                "en",
                "This software utilizes the third-party open-source component apksig - Android Open"
                    + " Source Project (AOSP), which is licensed under the Apache License 2.0. The"
                    + " copyright of the apksig library belongs to its original authors and is"
                    + " protected under the Apache 2.0 License");

        addLocalizedString("about_thanks_others", "zh-CN", "因人数过多，不一一列举，详见模块各版面详细作者");
        addLocalizedString("about_thanks_others", "zh-TW", "因人數過多，不一一列舉，詳見模塊各版面詳細作者");
        addLocalizedString(
                "about_thanks_others",
                "en",
                "Because there are too many people, we will not list them one by one. For details,"
                    + " please see the detailed authors in each section of the module");

        addLocalizedString("about_agreement_title", "zh-CN", "协议");
        addLocalizedString("about_agreement_title", "zh-TW", "協議");
        addLocalizedString("about_agreement_title", "en", "Agreement");

        addLocalizedString("about_withdraw_agreement", "zh-CN", "若您对《用户协议》存在任何异议，您可以随时撤回用户协议同意");
        addLocalizedString("about_withdraw_agreement", "zh-TW", "若您對《用戶協議》存在任何異議，您可以隨時撤回用戶協議同意");
        addLocalizedString(
                "about_withdraw_agreement",
                "en",
                "If you have any objection to the User Agreement, you can Withdraw Agreement at any"
                    + " time");

        addLocalizedString("withdraw_agreement_dialog_title", "zh-CN", "撤回用户协议同意");
        addLocalizedString("withdraw_agreement_dialog_title", "zh-TW", "撤回用戶協議同意");
        addLocalizedString("withdraw_agreement_dialog_title", "en", "Withdraw Agreement");

        addLocalizedString(
                "withdraw_agreement_dialog_message",
                "zh-CN",
                "您确定要撤回用户协议同意状态吗？这将重置模块，并退出Via。如果需要继续使用，您将需要重新同意《用户协议》。");
        addLocalizedString(
                "withdraw_agreement_dialog_message",
                "zh-TW",
                "您確定要撤回用戶協議同意狀態嗎？這將重置模塊，並退出Via。如果需要繼續使用，您將需要重新同意《用戶協議》。");
        addLocalizedString(
                "withdraw_agreement_dialog_message",
                "en",
                "Are you sure you want to withdraw your user agreement consent? This will reset the"
                    + " module and exit Via. If you need to continue using it, you will need to"
                    + " agree to the User Agreement again.");

        addLocalizedString("shisui_title", "zh-CN", "拾穗");
        addLocalizedString("shisui_title", "zh-TW", "拾穗");
        addLocalizedString("shisui_title", "en", "Shisui");

        addLocalizedString("shisui_hint", "zh-CN", "愿你喜爱的，从未缺席");
        addLocalizedString("shisui_hint", "zh-TW", "願你喜愛的，從未缺席");
        addLocalizedString("shisui_hint", "en", "May what you love never be absent");

        addLocalizedString("shisui_view", "zh-CN", "查看");
        addLocalizedString("shisui_view", "zh-TW", "查看");
        addLocalizedString("shisui_view", "en", "View");

        addLocalizedString("shisui_dialog_title", "zh-CN", "拾穗");
        addLocalizedString("shisui_dialog_title", "zh-TW", "拾穗");
        addLocalizedString("shisui_dialog_title", "en", "Shisui");

        addLocalizedString("shisui_dialog_subtitle", "zh-CN", "整理Via拾穗中的内容");
        addLocalizedString("shisui_dialog_subtitle", "zh-TW", "整理Via拾穗中的內容");
        addLocalizedString("shisui_dialog_subtitle", "en", "Organizing content from Via Shisui");

        addLocalizedString("shisui_loading", "zh-CN", "正在加载拾穗内容...");
        addLocalizedString("shisui_loading", "zh-TW", "正在載入拾穗內容...");
        addLocalizedString("shisui_loading", "en", "Loading Shisui content...");

        addLocalizedString("shisui_load_failed", "zh-CN", "加载失败，请检查网络连接");
        addLocalizedString("shisui_load_failed", "zh-TW", "載入失敗，請檢查網路連接");
        addLocalizedString(
                "shisui_load_failed", "en", "Failed to load, please check your network connection");

        addLocalizedString("shisui_copy", "zh-CN", "复制");
        addLocalizedString("shisui_copy", "zh-TW", "複製");
        addLocalizedString("shisui_copy", "en", "Copy");

        addLocalizedString("shisui_copied", "zh-CN", "已复制到剪贴板");
        addLocalizedString("shisui_copied", "zh-TW", "已複製到剪貼板");
        addLocalizedString("shisui_copied", "en", "Copied to clipboard");

        addLocalizedString("shisui_source_credit", "zh-CN", "拾穗整理来自");
        addLocalizedString("shisui_source_credit", "zh-TW", "拾穗整理來自");
        addLocalizedString("shisui_source_credit", "en", "Shisui compiled by");

        addLocalizedString("url_opened", "zh-CN", "链接已打开");
        addLocalizedString("url_opened", "zh-TW", "連結已開啟");
        addLocalizedString("url_opened", "en", "Link opened");

        addLocalizedString("to_be_continued", "zh-CN", "未完待续...");
        addLocalizedString("to_be_continued", "zh-TW", "未完待續...");
        addLocalizedString("to_be_continued", "en", "To be continued...");

        addLocalizedString("cannot_open_url", "zh-CN", "无法打开链接");
        addLocalizedString("cannot_open_url", "zh-TW", "無法開啟連結");
        addLocalizedString("cannot_open_url", "en", "Cannot open link");

        addLocalizedString("download_dialog_share", "zh-CN", "分享");
        addLocalizedString("download_dialog_share", "zh-TW", "分享");
        addLocalizedString("download_dialog_share", "en", "Share");

        addLocalizedString("share_started", "zh-CN", "已启动分享");
        addLocalizedString("share_started", "zh-TW", "已啟動分享");
        addLocalizedString("share_started", "en", "Share started");

        addLocalizedString("share_failed", "zh-CN", "分享失败");
        addLocalizedString("share_failed", "zh-TW", "分享失敗");
        addLocalizedString("share_failed", "en", "Share failed");

        addLocalizedString("download_dialog_share_switch", "zh-CN", "下载分享");
        addLocalizedString("download_dialog_share_switch", "zh-TW", "下載分享");
        addLocalizedString("download_dialog_share_switch", "en", "Download Share");

        addLocalizedString("download_dialog_share_hint", "zh-CN", "在下载对话框中添加分享按钮，便于分享到其他应用");
        addLocalizedString("download_dialog_share_hint", "zh-TW", "在下載對話框中添加分享按鈕，便於分享到其他应用");
        addLocalizedString(
                "download_dialog_share_hint",
                "en",
                "Add a share button in the download dialog box to facilitate sharing to other"
                    + " applications");

        addLocalizedString("download_dialog_share_enabled", "zh-CN", "下载分享功能已启用");
        addLocalizedString("download_dialog_share_enabled", "zh-TW", "下載分享功能已啟用");
        addLocalizedString("download_dialog_share_enabled", "en", "Download share feature enabled");

        addLocalizedString("download_dialog_share_disabled", "zh-CN", "下载分享功能已禁用");
        addLocalizedString("download_dialog_share_disabled", "zh-TW", "下載分享功能已禁用");
        addLocalizedString(
                "download_dialog_share_disabled", "en", "Download share feature disabled");

        addLocalizedString("show_url_scheme_switch", "zh-CN", "抓取URL方案");
        addLocalizedString("show_url_scheme_switch", "zh-TW", "抓取URL方案");
        addLocalizedString("show_url_scheme_switch", "en", "Grab URL Scheme");

        addLocalizedString("show_url_scheme_hint", "zh-CN", "在网页拉起应用时，显示可复制的 URL Scheme");
        addLocalizedString("show_url_scheme_hint", "zh-TW", "在網頁拉起應用時，顯示可複製的 URL Scheme");
        addLocalizedString(
                "show_url_scheme_hint",
                "en",
                "When pulling up the application on the web page, display the copyable URL Scheme");

        addLocalizedString("show_url_scheme_enabled", "zh-CN", "URL Scheme显示功能已启用");
        addLocalizedString("show_url_scheme_enabled", "zh-TW", "URL Scheme顯示功能已啟用");
        addLocalizedString("show_url_scheme_enabled", "en", "URL Scheme display feature enabled");

        addLocalizedString("long_press_speed_switch", "zh-CN", "长按倍速");
        addLocalizedString("long_press_speed_switch", "zh-TW", "長按倍速");
        addLocalizedString("long_press_speed_switch", "en", "Long Press Speed");

        addLocalizedString("long_press_speed_hint", "zh-CN", "长按屏幕以倍速播放视频");
        addLocalizedString("long_press_speed_hint", "zh-TW", "長按螢幕以倍速播放視頻");
        addLocalizedString(
                "long_press_speed_hint",
                "en",
                "Long press the screen to play video at double speed");

        addLocalizedString("speed_boosting", "zh-CN", "倍速中...");
        addLocalizedString("speed_boosting", "zh-TW", "倍速中...");
        addLocalizedString("speed_boosting", "en", "Speed Boosting...");

        addLocalizedString("free_zoom_switch", "zh-CN", "自由缩放 (实验)");
        addLocalizedString("free_zoom_switch", "zh-TW", "自由縮放 (實驗)");
        addLocalizedString("free_zoom_switch", "en", "Free Zoom (Experimental)");

        addLocalizedString("free_zoom_hint", "zh-CN", "双指缩放移动视频画面");
        addLocalizedString("free_zoom_hint", "zh-TW", "雙指縮放移動視訊畫面");
        addLocalizedString("free_zoom_hint", "en", "Zoom video with two fingers");

        addLocalizedString("reset_zoom", "zh-CN", "还原");
        addLocalizedString("reset_zoom", "zh-TW", "還原");
        addLocalizedString("reset_zoom", "en", "Reset");

        addLocalizedString("show_url_scheme_disabled", "zh-CN", "URL Scheme显示功能已禁用");
        addLocalizedString("show_url_scheme_disabled", "zh-TW", "URL Scheme顯示功能已禁用");
        addLocalizedString("show_url_scheme_disabled", "en", "URL Scheme display feature disabled");

        addLocalizedString("url_scheme_copied", "zh-CN", "已复制URL Scheme");
        addLocalizedString("url_scheme_copied", "zh-TW", "已複製URL Scheme");
        addLocalizedString("url_scheme_copied", "en", "URL Scheme copied");

        addLocalizedString("url_scheme_detected", "zh-CN", "检测到 URL Scheme：");
        addLocalizedString("url_scheme_detected", "zh-TW", "檢測到 URL Scheme：");
        addLocalizedString("url_scheme_detected", "en", "URL Scheme Detected:");

        addLocalizedString("monet_title", "zh-CN", "莫奈时刻");
        addLocalizedString("monet_title", "zh-TW", "莫奈時刻");
        addLocalizedString("monet_title", "en", "Monet Moment");

        addLocalizedString("monet_config", "zh-CN", "配置");
        addLocalizedString("monet_config", "zh-TW", "配置");
        addLocalizedString("monet_config", "en", "Config");

        addLocalizedString("monet_hint", "zh-CN", "通过定制化修改安装包的方法实现莫奈取色");
        addLocalizedString("monet_hint", "zh-TW", "通過定制化修改安裝包的方法實現莫奈取色");
        addLocalizedString(
                "monet_hint",
                "en",
                "Implementing Monet color sampling by customizing the installation package");

        addLocalizedString("monet_dialog_title", "zh-CN", "莫奈时刻");
        addLocalizedString("monet_dialog_title", "zh-TW", "莫奈時刻");
        addLocalizedString("monet_dialog_title", "en", "Monet Moment");

        addLocalizedString("monet_principle_title", "zh-CN", "实现原理");
        addLocalizedString("monet_principle_title", "zh-TW", "實現原理");
        addLocalizedString("monet_principle_title", "en", "Principle");

        addLocalizedString(
                "monet_principle_content",
                "zh-CN",
                "「莫奈取色」又称动态颜色，是 Android 12"
                    + " 中引入的一项功能。它通过从您设置的壁纸中提取颜色，自动生成多个主题色，并允许用户选择其中一个作为系统的主要配色方案。这种功能使得系统界面能够与用户的个性化壁纸相匹配，提升了视觉体验。\n"
                    + "由于 Xposed 模块的特殊性，直接对 View 布局操作较为复杂，我们目前只考虑使用修改安装包的方式实现莫奈取色。我们会替换 Via 原版安装包内的"
                    + " resources.arsc 和一些 xml 文件，同时对 dex 中的图片资源也进行替换，以达到莫奈取色和更换桌面图标的效果。\n"
                    + "模块会使用 AOSP 开源的 Android 调试签名证书 (test)，对修改完的安装包进行签名，该证书与 MT 管理器"
                    + " 的默认签名证书一致。您可以在下方自定义签名方案，也可以随时使用开源的相同证书无缝回退到原版Via，同时也便于下版本的莫奈更新。有必要时，您可以从"
                    + " AOSP 开源仓库或本模块的开源仓库下载签名文件。\n"
                    + "所有的资源文件均从 Vercel 源或 Github 源线上下载，并通过 Json"
                    + " 文件的形式同步远程配置。处理过程中，模块会显示进度条以展示处理过程中的瞬时信息。\n"
                    + "当处理完成后，APK 文件的路径理论为您在 「参数配置」中所配置的路径，文件名默认为 Via_Moneted.apk"
                    + " ，此时，模块会主动调用系统文件管理器，使您自定义输出位置，并进行安装。");
        addLocalizedString(
                "monet_principle_content",
                "zh-TW",
                "「莫奈取色」又稱動態顏色，是 Android 12"
                    + " 中引入的一項功能。它透過從您設定的桌布中提取顏色，自動生成多個主題色，並允許用戶選擇其中一種作為系統的主要配色方案。此功能使系統介面能與用戶的個性化桌布相匹配，提升視覺體驗。\n"
                    + "由於 Xposed 模組的特殊性， 直接操作 View 佈局較為複雜，目前僅考慮透過修改安裝包實現莫奈取色。我們將替換 Via 原版安裝包內的"
                    + " resources.arsc 及部分 xml 檔案，同時替換 dex 中的圖片資源，以達成莫奈取色與更換桌面圖標的效果。\n"
                    + "本模組將採用 AOSP 開源的 Android 調試簽名證書（test）對修改後的安裝包進行簽署，該證書與 MT 管理器"
                    + " 的預設簽名證書完全一致。您可於下方自訂簽名方案，亦可隨時使用開源的相同證書無縫回退至原版 Via，同時便於後續版本的莫奈更新。必要時，您可從 AOSP"
                    + " 開源倉庫或本模組的開源倉庫下載簽名檔案。\n"
                    + "所有資源檔案均從 Github 線上來源下載，並透過Json檔案形式同步遠端設定。處理過程中，模組將顯示進度條以呈現即時處理狀態。\n"
                    + "處理完成後， APK 檔案的路徑理論上為您在「參數配置」中設定的路徑，檔案名稱預設為"
                    + " Via_Moneted.apk，此時模組會主動調用系統檔案管理器，讓您自定義輸出位置並進行安裝。");
        addLocalizedString(
                "monet_principle_content",
                "en",
                " 「Monet Color Extraction」also known as Dynamic Colors, is a feature introduced in"
                    + " Android 12. It automatically generates multiple theme colors by extracting"
                    + " hues from your set wallpaper, allowing users to select one as the primary"
                    + " system color scheme. This functionality enables the system interface to"
                    + " harmonize with personalized wallpapers, enhancing the visual experience. \n"
                    + "Due to the unique nature of Xposed modules, directly manipulating View"
                    + " layouts is complex. We currently only consider implementing Monet Color"
                    + " Extraction by modifying the installation package. We will replaces"
                    + " resources.arsc and certain XML files within the original Via installation"
                    + " package, while also substituting image resources within the dex files. This"
                    + " achieves both Monet Color Extraction and the ability to change desktop"
                    + " icons. \n"
                    + "The module utilizes the open-source Android debug signing certificate (test)"
                    + " from AOSP to sign modified installation packages. This certificate matches"
                    + " the default signing certificate used by MT Manager. You may customize the"
                    + " signing scheme below or seamlessly revert to the original Via version at"
                    + " any time using the same open-source certificate. This also facilitates"
                    + " future updates to the Monet version. When necessary, you can download the"
                    + " signing file from the AOSP open-source repository or this module's"
                    + " open-source repository.\n"
                    + "All resource files are downloaded live from GitHub sources and synchronized"
                    + " via JSON configuration files. During processing, the module displays a"
                    + " progress bar showing real-time status updates. \n"
                    + "Upon completion, the APK file path defaults to the location specified in"
                    + " 「Configuration」with the filename set as Via_Moneted.apk. The module will"
                    + " then automatically launch the system file manager, allowing you to"
                    + " customize the output location and proceed with installation.");

        addLocalizedString("monet_notes_title", "zh-CN", "注意事项");
        addLocalizedString("monet_notes_title", "zh-TW", "注意事項");
        addLocalizedString("monet_notes_title", "en", "Notes");

        addLocalizedString(
                "monet_notes_content",
                "zh-CN",
                "•「莫奈取色」仅在 Android 12 及以上设备上才能够生效，运行美化版软件的设备必须满足需求\n"
                    + "• 强烈建议在运行该功能之前进行数据备份，特别是没有 Root 的用户，由于签名不同，会需要删除原版 Via\n"
                    + "• 修改包名和版本可能会导致某些未知问题，由于技术不够成熟，若确实需要修改，请您在安装后使用第三方修改器进行修改\n"
                    + "• 应选择合适的网络源和网络环境，保证资源下载过程不被中断\n"
                    + "• Via 安装包国内版来自 Via 官网，国外版来自 Google Play Store ，均通过正规途径获得\n"
                    + "• 修改版 Via 仅替换关于颜色和外观的资源，不进行任何其他修改\n"
                    + "• 该功能还在研发中，在某些设备上可能不够稳定，导致 Via 闪退，模块也可能因为权限问题，不能正确处理文件\n"
                    + "• 由于资源文件存储在云端，为了避免资源浪费，我们不会保留旧版资源，故如果您使用旧版本的 BetterVia 或 Via"
                    + " ，「莫奈时刻」功能中所输出的安装包也应是最新版本的 Via");
        addLocalizedString(
                "monet_notes_content",
                "zh-TW",
                "•「莫奈取色」功能僅適用於 Android 12 及以上裝置，運行美化版軟體的設備必須滿足此需求\n"
                    + "• 強烈建議啟用此功能前進行資料備份，特別是未取得 Root 權限的用戶，因簽名差異需刪除原版 Via\n"
                    + "• 修改套件名稱與版本可能引發未知問題，因技術尚未成熟，若確需修改，建議安裝後使用第三方修改工具進行調整\n"
                    + "• 請選擇合適的網路來源與連線環境，確保資源下載過程不中斷\n"
                    + "• Via 安裝包國內版取自 Via 官網，國際版取自 Google Play Store ，均透過正規管道取得\n"
                    + "• 修改版 Via 僅替換關於顏色和外觀的資源，不進行任何其他修改\n"
                    + "• 此功能仍在研發階段，部分裝置可能出現不穩定狀況導致 Via 閃退，模組亦可能因權限問題無法正確處理檔案\n"
                    + "• 由於資源檔案儲存在雲端，為避免資源浪費，我們不會保留舊版資源。因此，若您使用舊版本的 BetterVia 或 Via"
                    + " ，在「莫奈時刻」功能中輸出的安裝包也應為最新版本的 Via");
        addLocalizedString(
                "monet_notes_content",
                "en",
                "• 「Monet Color Selection」 is only functional on Android 12+ devices; devices"
                    + " running the enhanced version must meet these requirements\n"
                    + "• Strongly recommend backing up data before enabling this feature,"
                    + " especially for non-rooted users. Due to differing signatures, the original"
                    + " Via app must be uninstalled\n"
                    + "• Modifying package names or versions may cause unknown issues. As the"
                    + " technology is not yet mature, if modification is necessary, use a"
                    + " third-party modifier after installation\n"
                    + "• Select appropriate network sources and environments to ensure"
                    + " uninterrupted resource downloads\n"
                    + "• The domestic version of Via's installation package originates from the"
                    + " official Via website, while the international version comes from the Google"
                    + " Play Store—both obtained through legitimate channels\n"
                    + "• The modified version of Via only replaces resources regarding color and"
                    + " appearance without any other modifications\n"
                    + "• This feature remains under development and may exhibit instability on"
                    + " certain devices, potentially causing Via crashes. Modules may also fail to"
                    + " process files correctly due to permission issues\n"
                    + "• Since resource files are stored in the cloud, we do not retain older"
                    + " versions to avoid resource wastage. Therefore, if you are using an older"
                    + " version of BetterVia or Via, the installation package generated by the"
                    + " 「Monet Moment」 feature should also be the latest version of Via");

        addLocalizedString("monet_config_section", "zh-CN", "参数配置");
        addLocalizedString("monet_config_section", "zh-TW", "參數配置");
        addLocalizedString("monet_config_section", "en", "Configuration");

        addLocalizedString("monet_base_ver", "zh-CN", "基础版本");
        addLocalizedString("monet_base_ver", "zh-TW", "基礎版本");
        addLocalizedString("monet_base_ver", "en", "Base Version");

        addLocalizedString("monet_base_cn", "zh-CN", "Via 国内版");
        addLocalizedString("monet_base_cn", "zh-TW", "Via 國內版");
        addLocalizedString("monet_base_cn", "en", "Via CN");

        addLocalizedString("monet_base_global", "zh-CN", "Via 国际版");
        addLocalizedString("monet_base_global", "zh-TW", "Via 國際版");
        addLocalizedString("monet_base_global", "en", "Via Global");

        addLocalizedString("monet_pkg_name", "zh-CN", "包名");
        addLocalizedString("monet_pkg_name", "zh-TW", "套件名稱");
        addLocalizedString("monet_pkg_name", "en", "Package Name");

        addLocalizedString("monet_ver_name", "zh-CN", "版本名");
        addLocalizedString("monet_ver_name", "zh-TW", "版本名");
        addLocalizedString("monet_ver_name", "en", "Version Name");

        addLocalizedString("monet_ver_code", "zh-CN", "版本号");
        addLocalizedString("monet_ver_code", "zh-TW", "版本號");
        addLocalizedString("monet_ver_code", "en", "Version Code");

        addLocalizedString("monet_sign_scheme", "zh-CN", "签名方案");
        addLocalizedString("monet_sign_scheme", "zh-TW", "簽名方案");
        addLocalizedString("monet_sign_scheme", "en", "Signature Scheme");

        addLocalizedString("monet_sign_v1v2v3", "zh-CN", "V1+V2+V3");
        addLocalizedString("monet_sign_v1v2v3", "zh-TW", "V1+V2+V3");
        addLocalizedString("monet_sign_v1v2v3", "en", "V1+V2+V3");

        addLocalizedString("monet_sign_v1v2", "zh-CN", "V1+V2");
        addLocalizedString("monet_sign_v1v2", "zh-TW", "V1+V2");
        addLocalizedString("monet_sign_v1v2", "en", "V1+V2");

        addLocalizedString("monet_sign_v1v3", "zh-CN", "V1+V3");
        addLocalizedString("monet_sign_v1v3", "zh-TW", "V1+V3");
        addLocalizedString("monet_sign_v1v3", "en", "V1+V3");

        addLocalizedString("monet_sign_v1", "zh-CN", "V1");
        addLocalizedString("monet_sign_v1", "zh-TW", "V1");
        addLocalizedString("monet_sign_v1", "en", "V1");

        addLocalizedString("monet_sign_v2v3", "zh-CN", "V2+V3 (Android 7.0+)");
        addLocalizedString("monet_sign_v2v3", "zh-TW", "V2+V3 (Android 7.0+)");
        addLocalizedString("monet_sign_v2v3", "en", "V2+V3 (Android 7.0+)");

        addLocalizedString("monet_sign_v2", "zh-CN", "V2 (Android 7.0+)");
        addLocalizedString("monet_sign_v2", "zh-TW", "V2 (Android 7.0+)");
        addLocalizedString("monet_sign_v2", "en", "V2 (Android 7.0+)");

        addLocalizedString("monet_sign_v3", "zh-CN", "V3 (Android 9.0+)");
        addLocalizedString("monet_sign_v3", "zh-TW", "V3 (Android 9.0+)");
        addLocalizedString("monet_sign_v3", "en", "V3 (Android 9.0+)");

        addLocalizedString("monet_use_icon", "zh-CN", "使用莫奈图标");
        addLocalizedString("monet_use_icon", "zh-TW", "使用莫奈圖標");
        addLocalizedString("monet_use_icon", "en", "Use Monet Icon");

        addLocalizedString("monet_make_lite", "zh-CN", "制作精简包");
        addLocalizedString("monet_make_lite", "zh-TW", "製作精簡包");
        addLocalizedString("monet_make_lite", "en", "Make Lite Package");

        addLocalizedString("monet_agreement_title", "zh-CN", "用户协议");
        addLocalizedString("monet_agreement_title", "zh-TW", "使用者協議");
        addLocalizedString("monet_agreement_title", "en", "User Agreement");

        addLocalizedString(
                "monet_agreement_content",
                "zh-CN",
                "本功能旨在学习交流，不得用于非法及商业用途。模块不会添加任何恶意代码，一切修改均基于官方原始安装包。数据无价，谨慎使用。我们尊重开发者的劳动成果，并只进行必要的美化。使用本功能所造成的一切后果由使用者自行承担。");
        addLocalizedString(
                "monet_agreement_content",
                "zh-TW",
                "本功能旨在學習交流，不得用於非法及商業用途。模組不會添加任何惡意程式碼，所有修改均基於官方原始安裝包。數據無價，請謹慎使用。我們尊重開發者的勞動成果，僅進行必要的優化美化。使用本功能所造成的一切後果，使用者須自行承擔。");
        addLocalizedString(
                "monet_agreement_content",
                "en",
                "This feature is intended for learning and exchange purposes only and must not be"
                    + " used for illegal or commercial activities. The module does not inject any"
                    + " malicious code; all modifications are based on the official original"
                    + " installation package. Data is invaluable—use with caution. We respect the"
                    + " developer's work and only perform necessary enhancements. Users assume full"
                    + " responsibility for any consequences arising from the use of this feature.");

        addLocalizedString("monet_i_agree", "zh-CN", "我同意");
        addLocalizedString("monet_i_agree", "zh-TW", "我同意");
        addLocalizedString("monet_i_agree", "en", "I Agree");

        addLocalizedString("monet_continue", "zh-CN", "继续");
        addLocalizedString("monet_continue", "zh-TW", "繼續");
        addLocalizedString("monet_continue", "en", "Continue");

        addLocalizedString("monet_version_warning", "zh-CN", "检测到您的设备安卓版本可能低于 Android 12 ，不适用于此功能");
        addLocalizedString("monet_version_warning", "zh-TW", "檢測到您的設備安卓版本可能低於Android 12，不適用於此功能");
        addLocalizedString(
                "monet_version_warning",
                "en",
                "It has been detected that your device's Android version may be lower than Android"
                    + " 12 and is not suitable for this feature");

        addLocalizedString("thank_user_toast", "zh-CN", "一路走来，感谢有你");
        addLocalizedString("thank_user_toast", "zh-TW", "一路走來，感謝有你");
        addLocalizedString("thank_user_toast", "en", "Along the way, thank you for being there");

        addLocalizedString("monet_progress_title", "zh-CN", "处理中...");
        addLocalizedString("monet_progress_title", "zh-TW", "處理中...");
        addLocalizedString("monet_progress_title", "en", "Processing...");

        addLocalizedString("monet_progress_cancel", "zh-CN", "取消");
        addLocalizedString("monet_progress_cancel", "zh-TW", "取消");
        addLocalizedString("monet_progress_cancel", "en", "Cancel");

        addLocalizedString("monet_status_cleaning", "zh-CN", "正在清空临时文件夹...");
        addLocalizedString("monet_status_cleaning", "zh-TW", "正在清空臨時資料夾...");
        addLocalizedString("monet_status_cleaning", "en", "Cleaning temporary folder...");

        addLocalizedString("monet_status_loading_config", "zh-CN", "正在加载配置文件...");
        addLocalizedString("monet_status_loading_config", "zh-TW", "正在載入設定檔...");
        addLocalizedString("monet_status_loading_config", "en", "Loading configuration file...");

        addLocalizedString("monet_status_downloading_apk", "zh-CN", "正在下载资源文件 (%s/%s MB)...");
        addLocalizedString("monet_status_downloading_apk", "zh-TW", "正在下載資源文件 (%s/%s MB)...");
        addLocalizedString(
                "monet_status_downloading_apk", "en", "Downloading resource files (%s/%s MB)...");

        addLocalizedString("monet_status_downloading_resources", "zh-CN", "正在下载资源文件...");
        addLocalizedString("monet_status_downloading_resources", "zh-TW", "正在下載資源檔案...");
        addLocalizedString(
                "monet_status_downloading_resources", "en", "Downloading resources file...");

        addLocalizedString("monet_status_downloading_keys", "zh-CN", "正在下载签名文件...");
        addLocalizedString("monet_status_downloading_keys", "zh-TW", "正在下載簽名檔案...");
        addLocalizedString("monet_status_downloading_keys", "en", "Downloading signing files...");

        addLocalizedString("monet_status_downloading_icons", "zh-CN", "正在下载图标文件 (%s/%s)...");
        addLocalizedString("monet_status_downloading_icons", "zh-TW", "正在下載圖標檔案 (%s/%s)...");
        addLocalizedString(
                "monet_status_downloading_icons", "en", "Downloading icon files (%s/%s)...");

        addLocalizedString("monet_status_extracting", "zh-CN", "正在解压安装包...");
        addLocalizedString("monet_status_extracting", "zh-TW", "正在解壓安裝包...");
        addLocalizedString("monet_status_extracting", "en", "Extracting APK...");

        addLocalizedString("monet_status_replacing_resources", "zh-CN", "正在替换资源文件...");
        addLocalizedString("monet_status_replacing_resources", "zh-TW", "正在替換資源檔案...");
        addLocalizedString("monet_status_replacing_resources", "en", "Replacing resources file...");

        addLocalizedString("monet_status_replacing_files", "zh-CN", "正在替换文件 (%s/%s)...");
        addLocalizedString("monet_status_replacing_files", "zh-TW", "正在替換檔案 (%s/%s)...");
        addLocalizedString("monet_status_replacing_files", "en", "Replacing files (%s/%s)...");

        addLocalizedString("monet_status_modifying_dex", "zh-CN", "正在修改dex文件...");
        addLocalizedString("monet_status_modifying_dex", "zh-TW", "正在修改dex檔案...");
        addLocalizedString("monet_status_modifying_dex", "en", "Modifying dex file...");

        addLocalizedString("monet_status_modifying_manifest", "zh-CN", "正在修改版本信息...");
        addLocalizedString("monet_status_modifying_manifest", "zh-TW", "正在修改版本資訊...");
        addLocalizedString(
                "monet_status_modifying_manifest", "en", "Modifying version information...");

        addLocalizedString("monet_status_packing", "zh-CN", "正在打包APK...");
        addLocalizedString("monet_status_packing", "zh-TW", "正在打包APK...");
        addLocalizedString("monet_status_packing", "en", "Packing APK...");

        addLocalizedString("monet_status_signing", "zh-CN", "正在签名APK...");
        addLocalizedString("monet_status_signing", "zh-TW", "正在簽名APK...");
        addLocalizedString("monet_status_signing", "en", "Signing APK...");

        addLocalizedString("monet_status_finishing", "zh-CN", "正在完成最后的处理...");
        addLocalizedString("monet_status_finishing", "zh-TW", "正在完成最後的處理...");
        addLocalizedString("monet_status_finishing", "en", "Finishing up...");

        addLocalizedString("monet_status_completed", "zh-CN", "处理完成！");
        addLocalizedString("monet_status_completed", "zh-TW", "處理完成！");
        addLocalizedString("monet_status_completed", "en", "Processing completed!");

        addLocalizedString("monet_error_load_config", "zh-CN", "加载配置文件失败");
        addLocalizedString("monet_error_load_config", "zh-TW", "載入設定檔失敗");
        addLocalizedString("monet_error_load_config", "en", "Failed to load configuration file");

        addLocalizedString("monet_error_download", "zh-CN", "下载文件失败: %s");
        addLocalizedString("monet_error_download", "zh-TW", "下載檔案失敗: %s");
        addLocalizedString("monet_error_download", "en", "Failed to download file: %s");

        addLocalizedString("monet_error_extract", "zh-CN", "解压APK失败");
        addLocalizedString("monet_error_extract", "zh-TW", "解壓APK失敗");
        addLocalizedString("monet_error_extract", "en", "Failed to extract APK");

        addLocalizedString("monet_error_replace", "zh-CN", "替换文件失败: %s");
        addLocalizedString("monet_error_replace", "zh-TW", "替換檔案失敗: %s");
        addLocalizedString("monet_error_replace", "en", "Failed to replace file: %s");

        addLocalizedString("monet_error_modify_dex", "zh-CN", "修改dex文件失败");
        addLocalizedString("monet_error_modify_dex", "zh-TW", "修改dex檔案失敗");
        addLocalizedString("monet_error_modify_dex", "en", "Failed to modify dex file");

        addLocalizedString("monet_error_modify_manifest", "zh-CN", "修改版本信息失败");
        addLocalizedString("monet_error_modify_manifest", "zh-TW", "修改版本資訊失敗");
        addLocalizedString(
                "monet_error_modify_manifest", "en", "Failed to modify version information");

        addLocalizedString("monet_error_pack", "zh-CN", "打包APK失败");
        addLocalizedString("monet_error_pack", "zh-TW", "打包APK失敗");
        addLocalizedString("monet_error_pack", "en", "Failed to pack APK");

        addLocalizedString("monet_error_sign", "zh-CN", "签名APK失败");
        addLocalizedString("monet_error_sign", "zh-TW", "簽名APK失敗");
        addLocalizedString("monet_error_sign", "en", "Failed to sign APK");

        addLocalizedString("monet_error_permission", "zh-CN", "权限不足，无法访问存储");
        addLocalizedString("monet_error_permission", "zh-TW", "權限不足，無法存取儲存空間");
        addLocalizedString(
                "monet_error_permission", "en", "Permission denied, cannot access storage");

        addLocalizedString("monet_error_unknown", "zh-CN", "未知错误: %s");
        addLocalizedString("monet_error_unknown", "zh-TW", "未知錯誤: %s");
        addLocalizedString("monet_error_unknown", "en", "Unknown error: %s");

        addLocalizedString("monet_error_network", "zh-CN", "网络连接失败，请检查网络设置");
        addLocalizedString("monet_error_network", "zh-TW", "網路連線失敗，請檢查網路設定");
        addLocalizedString(
                "monet_error_network",
                "en",
                "Network connection failed, please check network settings");

        addLocalizedString("monet_error_file_not_found", "zh-CN", "文件不存在: %s");
        addLocalizedString("monet_error_file_not_found", "zh-TW", "檔案不存在: %s");
        addLocalizedString("monet_error_file_not_found", "en", "File not found: %s");

        addLocalizedString("monet_error_invalid_json", "zh-CN", "配置文件格式错误");
        addLocalizedString("monet_error_invalid_json", "zh-TW", "設定檔格式錯誤");
        addLocalizedString("monet_error_invalid_json", "en", "Invalid configuration file format");

        addLocalizedString("monet_error_cancelled", "zh-CN", "操作已取消");
        addLocalizedString("monet_error_cancelled", "zh-TW", "操作已取消");
        addLocalizedString("monet_error_cancelled", "en", "Operation cancelled");

        addLocalizedString("monet_error_insufficient_space", "zh-CN", "存储空间不足");
        addLocalizedString("monet_error_insufficient_space", "zh-TW", "儲存空間不足");
        addLocalizedString("monet_error_insufficient_space", "en", "Insufficient storage space");

        addLocalizedString("monet_status_downloading_sign_zip", "zh-CN", "正在下载签名文件...");
        addLocalizedString("monet_status_downloading_sign_zip", "zh-TW", "正在下載簽名檔案...");
        addLocalizedString(
                "monet_status_downloading_sign_zip", "en", "Downloading signing files...");

        addLocalizedString("monet_status_extracting_sign", "zh-CN", "正在解压签名文件...");
        addLocalizedString("monet_status_extracting_sign", "zh-TW", "正在解壓簽名檔案...");
        addLocalizedString("monet_status_extracting_sign", "en", "Extracting signing files...");

        addLocalizedString("monet_status_renaming_apk", "zh-CN", "正在重命名安装包...");
        addLocalizedString("monet_status_renaming_apk", "zh-TW", "正在重新命名安裝包...");
        addLocalizedString("monet_status_renaming_apk", "en", "Renaming APK...");

        addLocalizedString("monet_status_cleaning_temp", "zh-CN", "正在清理临时文件...");
        addLocalizedString("monet_status_cleaning_temp", "zh-TW", "正在清理臨時檔案...");
        addLocalizedString("monet_status_cleaning_temp", "en", "Cleaning temporary files...");

        addLocalizedString("monet_status_opening_apk", "zh-CN", "正在打开安装包...");
        addLocalizedString("monet_status_opening_apk", "zh-TW", "正在開啟安裝包...");
        addLocalizedString("monet_status_opening_apk", "en", "Opening APK...");

        addLocalizedString("monet_error_select_apk", "zh-CN", "无法选择合适的APK文件");
        addLocalizedString("monet_error_select_apk", "zh-TW", "無法選擇合適的APK檔案");
        addLocalizedString("monet_error_select_apk", "en", "Cannot select appropriate APK file");

        addLocalizedString("monet_error_rename", "zh-CN", "重命名文件失败");
        addLocalizedString("monet_error_rename", "zh-TW", "重新命名檔案失敗");
        addLocalizedString("monet_error_rename", "en", "Failed to rename file");

        addLocalizedString("monet_error_open_apk", "zh-CN", "无法打开安装包");
        addLocalizedString("monet_error_open_apk", "zh-TW", "無法開啟安裝包");
        addLocalizedString("monet_error_open_apk", "en", "Cannot open APK");

        addLocalizedString("monet_error_processing", "zh-CN", "正在处理中，请稍候...");
        addLocalizedString("monet_error_processing", "zh-TW", "正在處理中，請稍候...");
        addLocalizedString(
                "monet_error_processing", "en", "Processing in progress, please wait...");

        addLocalizedString("monet_output_location", "zh-CN", "输出位置");
        addLocalizedString("monet_output_location", "zh-TW", "輸出位置");
        addLocalizedString("monet_output_location", "en", "Output Location");

        addLocalizedString("monet_output_external", "zh-CN", "应用外部目录");
        addLocalizedString("monet_output_external", "zh-TW", "應用外部目錄");
        addLocalizedString("monet_output_external", "en", "App External Directory");

        addLocalizedString("monet_output_internal", "zh-CN", "应用内部目录");
        addLocalizedString("monet_output_internal", "zh-TW", "應用內部目錄");
        addLocalizedString("monet_output_internal", "en", "App Internal Directory");

        addLocalizedString(
                "monet_output_external_desc",
                "zh-CN",
                "/storage/emulated/0/Android/data/包名/files/BetterVia/temp/");
        addLocalizedString(
                "monet_output_external_desc",
                "zh-TW",
                "/storage/emulated/0/Android/data/套件名稱/files/BetterVia/temp/");
        addLocalizedString(
                "monet_output_external_desc",
                "en",
                "/storage/emulated/0/Android/data/package name/files/BetterVia/temp/");

        addLocalizedString(
                "monet_output_internal_desc", "zh-CN", "/data/user/0/包名/files/BetterVia/temp/");
        addLocalizedString(
                "monet_output_internal_desc", "zh-TW", "/data/user/0/套件名稱/files/BetterVia/temp/");
        addLocalizedString(
                "monet_output_internal_desc",
                "en",
                "/data/user/0/package name/files/BetterVia/temp/");

        addLocalizedString("monet_save_apk", "zh-CN", "保存APK文件");
        addLocalizedString("monet_save_apk", "zh-TW", "保存APK檔案");
        addLocalizedString("monet_save_apk", "en", "Save APK File");

        addLocalizedString("storage_title", "zh-CN", "存储管理");
        addLocalizedString("storage_title", "zh-TW", "儲存管理");
        addLocalizedString("storage_title", "en", "Storage Manager");

        addLocalizedString("storage_item_title", "zh-CN", "存储");
        addLocalizedString("storage_item_title", "zh-TW", "儲存");
        addLocalizedString("storage_item_title", "en", "Storage");

        addLocalizedString("storage_manage", "zh-CN", "管理");
        addLocalizedString("storage_manage", "zh-TW", "管理");
        addLocalizedString("storage_manage", "en", "Manage");

        addLocalizedString("storage_cache_title", "zh-CN", "模块缓存");
        addLocalizedString("storage_cache_title", "zh-TW", "模組快取");
        addLocalizedString("storage_cache_title", "en", "Module Cache");

        addLocalizedString("storage_clear_data_title", "zh-CN", "清除数据");
        addLocalizedString("storage_clear_data_title", "zh-TW", "清除資料");
        addLocalizedString("storage_clear_data_title", "en", "Clear Data");

        addLocalizedString("storage_clear", "zh-CN", "清除");
        addLocalizedString("storage_clear", "zh-TW", "清除");
        addLocalizedString("storage_clear", "en", "Clear");

        addLocalizedString("storage_confirm_title", "zh-CN", "确认清除");
        addLocalizedString("storage_confirm_title", "zh-TW", "確認清除");
        addLocalizedString("storage_confirm_title", "en", "Confirm Deletion");

        addLocalizedString(
                "storage_confirm_message", "zh-CN", "此操作将删除所有模块缓存与配置文件，并立即退出Via。此操作不可恢复，是否继续？");
        addLocalizedString(
                "storage_confirm_message", "zh-TW", "此操作將刪除所有模組快取與設定檔，並立即退出 Via。此操作無法復原，是否繼續？");
        addLocalizedString(
                "storage_confirm_message",
                "en",
                "This will delete all module cache and configuration files and immediately exit"
                    + " Via. This action cannot be undone. Continue?");

        addLocalizedString("storage_confirm_delete", "zh-CN", "立即清除");
        addLocalizedString("storage_confirm_delete", "zh-TW", "立即清除");
        addLocalizedString("storage_confirm_delete", "en", "Delete Now");

        addLocalizedString("storage_cleaning", "zh-CN", "清理中…");
        addLocalizedString("storage_cleaning", "zh-TW", "清理中…");
        addLocalizedString("storage_cleaning", "en", "Cleaning…");

        addLocalizedString("storage_cleaning_title", "zh-CN", "正在清理");
        addLocalizedString("storage_cleaning_title", "zh-TW", "正在清理");
        addLocalizedString("storage_cleaning_title", "en", "Cleaning in Progress");

        addLocalizedString("storage_clean_success", "zh-CN", "清理完成，即将退出");
        addLocalizedString("storage_clean_success", "zh-TW", "清理完成，即將退出");
        addLocalizedString("storage_clean_success", "en", "Cleaning complete. Exiting…");

        addLocalizedString("storage_clean_failed", "zh-CN", "清理失败，请检查权限");
        addLocalizedString("storage_clean_failed", "zh-TW", "清理失敗，請檢查權限");
        addLocalizedString(
                "storage_clean_failed", "en", "Cleaning failed. Please check permissions.");

        addLocalizedString("version_error_title", "zh-CN", "检测到您可能选择了错误的版本");
        addLocalizedString("version_error_title", "zh-TW", "檢測到您可能選擇了錯誤的版本");
        addLocalizedString("version_error_title", "en", "You may have selected the wrong version");

        addLocalizedString("version_error_hint", "zh-CN", "单击提示框以清空模块全部数据并重新选择版本");
        addLocalizedString("version_error_hint", "zh-TW", "單擊提示框以清空模組全部資料並重新選擇版本");
        addLocalizedString(
                "version_error_hint",
                "en",
                "Tap the prompt to clear all module data and reselect version");

        addLocalizedString("version_error_cleaning", "zh-CN", "正在清除...");
        addLocalizedString("version_error_cleaning", "zh-TW", "正在清除...");
        addLocalizedString("version_error_cleaning", "en", "Cleaning...");

        addLocalizedString("dialog_cancel", "zh-CN", "取消");
        addLocalizedString("dialog_cancel", "zh-TW", "取消");
        addLocalizedString("dialog_cancel", "en", "Cancel");

        addLocalizedString("dialog_close", "zh-CN", "关闭");
        addLocalizedString("dialog_close", "zh-TW", "關閉");
        addLocalizedString("dialog_close", "en", "Close");

        addLocalizedString("storage_hint", "zh-CN", "管理模块缓存与数据");
        addLocalizedString("storage_hint", "zh-TW", "管理模組快取與資料");
        addLocalizedString("storage_hint", "en", "Manage module cache and data");

        addLocalizedString("privacy_lock_title", "zh-CN", "隐私锁");
        addLocalizedString("privacy_lock_title", "zh-TW", "隱私鎖");
        addLocalizedString("privacy_lock_title", "en", "Privacy Lock");

        addLocalizedString("privacy_lock_hint", "zh-CN", "一些隐私内容需要解锁才能查看");
        addLocalizedString("privacy_lock_hint", "zh-TW", "一些隱私內容需要解鎖才能查看");
        addLocalizedString(
                "privacy_lock_hint", "en", "Some private content requires unlocking to view");

        addLocalizedString("privacy_lock_config", "zh-CN", "配置");
        addLocalizedString("privacy_lock_config", "zh-TW", "配置");
        addLocalizedString("privacy_lock_config", "en", "Configure");

        addLocalizedString("privacy_lock_dialog_title", "zh-CN", "隐私锁");
        addLocalizedString("privacy_lock_dialog_title", "zh-TW", "隱私鎖");
        addLocalizedString("privacy_lock_dialog_title", "en", "Privacy Lock");

        addLocalizedString("privacy_lock_enable", "zh-CN", "启用隐私锁");
        addLocalizedString("privacy_lock_enable", "zh-TW", "啟用隱私鎖");
        addLocalizedString("privacy_lock_enable", "en", "Enable Privacy Lock");

        addLocalizedString("privacy_lock_enable_hint", "zh-CN", "开启后，指定的隐私内容将需要密码才能访问");
        addLocalizedString("privacy_lock_enable_hint", "zh-TW", "開啟後，指定的隱私內容將需要密碼才能存取");
        addLocalizedString(
                "privacy_lock_enable_hint",
                "en",
                "After enabling, specified private content will require password to access");

        addLocalizedString("privacy_lock_not_set_password", "zh-CN", "请先设置密码");
        addLocalizedString("privacy_lock_not_set_password", "zh-TW", "請先設定密碼");
        addLocalizedString("privacy_lock_not_set_password", "en", "Please set password first");

        addLocalizedString("privacy_lock_notes_title", "zh-CN", "注意事项");
        addLocalizedString("privacy_lock_notes_title", "zh-TW", "注意事項");
        addLocalizedString("privacy_lock_notes_title", "en", "Important Notes");

        addLocalizedString(
                "privacy_lock_notes_content",
                "zh-CN",
                "• 请牢记您的密码，忘记密码将无法找回\n"
                    + "• 隐私锁功能不会加密您的 Via 数据，仅在打开页面时进行遮罩防护\n"
                    + "• 密码和配置以加密形式存储，不能轻易被删除或修改\n"
                    + "• 由于工作形式本身的限制，我们无法百分之百保证您的信息安全\n"
                    + "• 打开隐私锁后，所有相关配置修改都需要输入密码验证\n"
                    + "• 我们会自动监测密码和相关信息，若有修改痕迹将会及时提醒您\n"
                    + "• 建议您每隔一段时间修改密码");
        addLocalizedString(
                "privacy_lock_notes_content",
                "zh-TW",
                "• 請牢記您的密碼，忘記密碼將無法找回\n"
                    + "• 隱私鎖功能不會加密您的 Via 資料，僅在打開頁面時進行遮罩防護\n"
                    + "• 密碼和配置以加密形式儲存，不能輕易被刪除或修改\n"
                    + "• 由於工作形式本身的限制，我們無法百分之百保證您的資訊安全\n"
                    + "• 打開隱私鎖後，所有相關配置修改都需要輸入密碼驗證\n"
                    + "• 我們會自動監測密碼和相關資訊，若有修改痕跡將會及時提醒您\n"
                    + "• 建議您每隔一段時間修改密碼");
        addLocalizedString(
                "privacy_lock_notes_content",
                "en",
                "• Remember your password carefully; forgotten passwords cannot be recovered\n"
                    + "• The Privacy Lock feature does not encrypt your Via data, only providing"
                    + " masking protection when the page is open\n"
                    + "• Passwords and configurations are stored in encrypted form and cannot be"
                    + " easily deleted or modified\n"
                    + "• Due to inherent limitations in our operational model, we cannot guarantee"
                    + " 100% security for your information\n"
                    + "• After enabling Privacy Lock, all related configuration changes require"
                    + " password verification\n"
                    + "• We automatically monitor passwords and related information, alerting you"
                    + " promptly if modification attempts are detected\n"
                    + "• We recommend changing your password periodically");

        addLocalizedString("privacy_lock_apply_startup", "zh-CN", "应用到启动");
        addLocalizedString("privacy_lock_apply_startup", "zh-TW", "應用到啟動");
        addLocalizedString("privacy_lock_apply_startup", "en", "Apply to Startup");

        addLocalizedString("privacy_lock_apply_startup_hint", "zh-CN", "当Via启动后，需打开密码锁才能继续使用");
        addLocalizedString("privacy_lock_apply_startup_hint", "zh-TW", "當 Via 啟動後，需開啟密碼鎖才能繼續使用");
        addLocalizedString(
                "privacy_lock_apply_startup_hint",
                "en",
                "When Via starts, password lock must be opened to continue using");

        addLocalizedString("privacy_lock_apply_history", "zh-CN", "应用到历史");
        addLocalizedString("privacy_lock_apply_history", "zh-TW", "應用到歷史");
        addLocalizedString("privacy_lock_apply_history", "en", "Apply to History");

        addLocalizedString("privacy_lock_apply_history_hint", "zh-CN", "当查看历史记录时，需打开密码锁才能继续查看");
        addLocalizedString("privacy_lock_apply_history_hint", "zh-TW", "當查看歷史記錄時，需開啟密碼鎖才能繼續查看");
        addLocalizedString(
                "privacy_lock_apply_history_hint",
                "en",
                "When viewing history, password lock must be opened to continue viewing");

        addLocalizedString("privacy_lock_apply_bookmarks", "zh-CN", "应用到书签");
        addLocalizedString("privacy_lock_apply_bookmarks", "zh-TW", "應用到書籤");
        addLocalizedString("privacy_lock_apply_bookmarks", "en", "Apply to Bookmarks");

        addLocalizedString("privacy_lock_apply_bookmarks_hint", "zh-CN", "当查看保存书签时，需打开密码锁才能继续查看");
        addLocalizedString("privacy_lock_apply_bookmarks_hint", "zh-TW", "當查看儲存書籤時，需開啟密碼鎖才能繼續查看");
        addLocalizedString(
                "privacy_lock_apply_bookmarks_hint",
                "en",
                "When viewing saved bookmarks, password lock must be opened to continue viewing");

        addLocalizedString("privacy_lock_apply_offline", "zh-CN", "应用到离线页面");
        addLocalizedString("privacy_lock_apply_offline", "zh-TW", "應用到離線頁面");
        addLocalizedString("privacy_lock_apply_offline", "en", "Apply to Offline Pages");

        addLocalizedString("privacy_lock_apply_offline_hint", "zh-CN", "当查看离线页面时，需打开密码锁才能继续查看");
        addLocalizedString("privacy_lock_apply_offline_hint", "zh-TW", "當查看離線頁面時，需開啟密碼鎖才能繼續查看");
        addLocalizedString(
                "privacy_lock_apply_offline_hint",
                "en",
                "When viewing offline pages, password lock must be opened to continue viewing");

        addLocalizedString("privacy_lock_apply_comprehensive", "zh-CN", "应用到综合界面");
        addLocalizedString("privacy_lock_apply_comprehensive", "zh-TW", "應用到綜合介面");
        addLocalizedString(
                "privacy_lock_apply_comprehensive", "en", "Apply to Comprehensive Interface");

        addLocalizedString(
                "privacy_lock_apply_comprehensive_hint",
                "zh-CN",
                "当查看书签、历史、离线页面综合界面时，需打开密码锁才能继续查看");
        addLocalizedString(
                "privacy_lock_apply_comprehensive_hint",
                "zh-TW",
                "當查看書籤、歷史、離線頁面綜合介面時，需開啟密碼鎖才能繼續查看");
        addLocalizedString(
                "privacy_lock_apply_comprehensive_hint",
                "en",
                "When viewing the comprehensive interface of bookmarks, history, and offline pages,"
                    + " password lock must be opened to continue viewing");

        addLocalizedString("privacy_lock_password_type", "zh-CN", "密码类型");
        addLocalizedString("privacy_lock_password_type", "zh-TW", "密碼類型");
        addLocalizedString("privacy_lock_password_type", "en", "Password Type");

        addLocalizedString("privacy_lock_password_type_pattern", "zh-CN", "图案密码");
        addLocalizedString("privacy_lock_password_type_pattern", "zh-TW", "圖案密碼");
        addLocalizedString("privacy_lock_password_type_pattern", "en", "Pattern Password");

        addLocalizedString("privacy_lock_password_type_numeric", "zh-CN", "数字密码");
        addLocalizedString("privacy_lock_password_type_numeric", "zh-TW", "數字密碼");
        addLocalizedString("privacy_lock_password_type_numeric", "en", "Numeric Password");

        addLocalizedString("privacy_lock_set_password", "zh-CN", "设置密码");
        addLocalizedString("privacy_lock_set_password", "zh-TW", "設定密碼");
        addLocalizedString("privacy_lock_set_password", "en", "Set Password");

        addLocalizedString("privacy_lock_reset_password", "zh-CN", "重置密码");
        addLocalizedString("privacy_lock_reset_password", "zh-TW", "重設密碼");
        addLocalizedString("privacy_lock_reset_password", "en", "Reset Password");

        addLocalizedString("privacy_lock_saved", "zh-CN", "隐私锁设置已保存");
        addLocalizedString("privacy_lock_saved", "zh-TW", "隱私鎖設定已儲存");
        addLocalizedString("privacy_lock_saved", "en", "Privacy lock settings saved");

        addLocalizedString("privacy_lock_advanced", "zh-CN", "高级");
        addLocalizedString("privacy_lock_advanced", "zh-TW", "進階");
        addLocalizedString("privacy_lock_advanced", "en", "Advanced");

        addLocalizedString("privacy_lock_apply_scope", "zh-CN", "应用范围");
        addLocalizedString("privacy_lock_apply_scope", "zh-TW", "應用範圍");
        addLocalizedString("privacy_lock_apply_scope", "en", "Application Scope");

        addLocalizedString("privacy_lock_password_set", "zh-CN", "已设置密码");
        addLocalizedString("privacy_lock_password_set", "zh-TW", "已設定密碼");
        addLocalizedString("privacy_lock_password_set", "en", "Password set");

        addLocalizedString("privacy_lock_password_not_set", "zh-CN", "未设置密码");
        addLocalizedString("privacy_lock_password_not_set", "zh-TW", "未設定密碼");
        addLocalizedString("privacy_lock_password_not_set", "en", "Password not set");

        addLocalizedString("user_sandbox_title", "zh-CN", "用户沙箱");
        addLocalizedString("user_sandbox_title", "zh-TW", "使用者沙箱");
        addLocalizedString("user_sandbox_title", "en", "User Sandbox");

        addLocalizedString("user_sandbox_hint", "zh-CN", "创建不同的浏览环境");
        addLocalizedString("user_sandbox_hint", "zh-TW", "建立不同的瀏覽環境");
        addLocalizedString("user_sandbox_hint", "en", "Create different browsing environments");

        addLocalizedString("user_sandbox_config", "zh-CN", "配置");
        addLocalizedString("user_sandbox_config", "zh-TW", "配置");
        addLocalizedString("user_sandbox_config", "en", "Configure");

        addLocalizedString("user_sandbox_coming", "zh-CN", "正在开发，敬请期待");
        addLocalizedString("user_sandbox_coming", "zh-TW", "正在開發，敬請期待");
        addLocalizedString("user_sandbox_coming", "en", "Under development, stay tuned");

        addLocalizedString("user_sandbox_dialog_title", "zh-CN", "用户沙箱");
        addLocalizedString("user_sandbox_dialog_title", "zh-TW", "使用者沙箱");
        addLocalizedString("user_sandbox_dialog_title", "en", "User Sandbox");

        addLocalizedString("user_sandbox_enable", "zh-CN", "启用用户沙箱");
        addLocalizedString("user_sandbox_enable", "zh-TW", "啟用使用者沙箱");
        addLocalizedString("user_sandbox_enable", "en", "Enable User Sandbox");

        addLocalizedString("user_sandbox_enable_hint", "zh-CN", "开启后，指定的浏览数据将使用沙箱隔离");
        addLocalizedString("user_sandbox_enable_hint", "zh-TW", "開啟後，指定的瀏覽資料將使用沙箱隔離");
        addLocalizedString(
                "user_sandbox_enable_hint",
                "en",
                "After enabling, specified browsing data will be isolated in sandbox");

        addLocalizedString("user_sandbox_notes_title", "zh-CN", "注意事项");
        addLocalizedString("user_sandbox_notes_title", "zh-TW", "注意事項");
        addLocalizedString("user_sandbox_notes_title", "en", "Important Notes");

        addLocalizedString(
                "user_sandbox_notes_content",
                "zh-CN",
                "• 沙箱数据与主空间数据完全隔离，相当于创建一个全新的浏览用户\n"
                    + "• 下载记录隐身即隐藏下载文件记录，网页缓存隐身即隐藏网页缓存、Cookie 等文件\n"
                    + "• 数据保存在本地，无任何安全隐患\n"
                    + "• 沙箱仅保护指定的数据类型，其他数据不受影响\n"
                    + "• 关闭该功能数据会自动恢复，如果出现任何问题，可以尝试使用强制恢复功能\n"
                    + "• 建议和 Via 隐身模式、模块超级隐身等功能同时使用");
        addLocalizedString(
                "user_sandbox_notes_content",
                "zh-TW",
                "• 沙箱資料與主空間資料完全隔離，相當於建立一個全新的瀏覽使用者\n"
                    + "• 下載記錄隱身即隱藏下載檔案記錄，網頁快取隱身即隱藏網頁快取、Cookie 等檔案\n"
                    + "• 資料儲存於本地端，無任何安全隱患\n"
                    + "• 沙箱僅保護指定的資料類型，其他資料不受影響\n"
                    + "• 關閉此功能後，資料將自動恢復；若出現任何問題，可嘗試使用強制恢復功能\n"
                    + "• 建議與 Via 隱身模式、模組超級隱身等功能同時使用");
        addLocalizedString(
                "user_sandbox_notes_content",
                "en",
                "• Data in the sandbox is completely isolated from data in the main space,"
                    + " effectively creating a brand-new browsing user\n"
                    + "• Download history incognito hides download records, while web cache"
                    + " incognito hides web cache, cookies, and other files\n"
                    + "• Data is stored locally, posing no security risks\n"
                    + "• The sandbox protects only specified data types; other data remains"
                    + " unaffected\n"
                    + "• Data is automatically restored when this feature is disabled. If any"
                    + " issues arise, you can try using the forced restore feature\n"
                    + "• Recommended for use in conjunction with features such as Via Incognito"
                    + " Mode and Module Super Stealth");

        addLocalizedString("user_sandbox_advanced", "zh-CN", "高级");
        addLocalizedString("user_sandbox_advanced", "zh-TW", "進階");
        addLocalizedString("user_sandbox_advanced", "en", "Advanced");

        addLocalizedString("user_sandbox_incognito_scope", "zh-CN", "隐身范围");
        addLocalizedString("user_sandbox_incognito_scope", "zh-TW", "隱身範圍");
        addLocalizedString("user_sandbox_incognito_scope", "en", "Incognito Scope");

        addLocalizedString("user_sandbox_hide_download", "zh-CN", "下载记录隐身");
        addLocalizedString("user_sandbox_hide_download", "zh-TW", "下載記錄隱身");
        addLocalizedString("user_sandbox_hide_download", "en", "Hide Download Records");

        addLocalizedString("user_sandbox_hide_download_hint", "zh-CN", "隐藏下载文件的历史记录");
        addLocalizedString("user_sandbox_hide_download_hint", "zh-TW", "隱藏下載檔案的歷史記錄");
        addLocalizedString("user_sandbox_hide_download_hint", "en", "Hide download file history");

        addLocalizedString("user_sandbox_hide_cache", "zh-CN", "网页缓存隐身");
        addLocalizedString("user_sandbox_hide_cache", "zh-TW", "網頁快取隱身");
        addLocalizedString("user_sandbox_hide_cache", "en", "Hide Web Cache");

        addLocalizedString("user_sandbox_hide_cache_hint", "zh-CN", "隐藏网页缓存文件");
        addLocalizedString("user_sandbox_hide_cache_hint", "zh-TW", "隱藏網頁快取檔案");
        addLocalizedString("user_sandbox_hide_cache_hint", "en", "Hide web cache files");

        addLocalizedString("user_sandbox_saved", "zh-CN", "用户沙箱设置已保存");
        addLocalizedString("user_sandbox_saved", "zh-TW", "使用者沙箱設定已儲存");
        addLocalizedString("user_sandbox_saved", "en", "User Sandbox settings saved");

        addLocalizedString("user_sandbox_backup_title", "zh-CN", "正在备份...");
        addLocalizedString("user_sandbox_backup_title", "zh-TW", "正在備份...");
        addLocalizedString("user_sandbox_backup_title", "en", "Backing up...");

        addLocalizedString("user_sandbox_restore_title", "zh-CN", "正在恢复...");
        addLocalizedString("user_sandbox_restore_title", "zh-TW", "正在恢復...");
        addLocalizedString("user_sandbox_restore_title", "en", "Restoring...");

        addLocalizedString("user_sandbox_backup_status", "zh-CN", "正在压缩文件...");
        addLocalizedString("user_sandbox_backup_status", "zh-TW", "正在壓縮檔案...");
        addLocalizedString("user_sandbox_backup_status", "en", "Compressing files...");

        addLocalizedString("user_sandbox_restore_status", "zh-CN", "正在解压文件...");
        addLocalizedString("user_sandbox_restore_status", "zh-TW", "正在解壓縮檔案...");
        addLocalizedString("user_sandbox_restore_status", "en", "Extracting files...");

        addLocalizedString("user_sandbox_delete_status", "zh-CN", "正在删除原文件...");
        addLocalizedString("user_sandbox_delete_status", "zh-TW", "正在刪除原檔案...");
        addLocalizedString("user_sandbox_delete_status", "en", "Deleting original files...");

        addLocalizedString("user_sandbox_complete", "zh-CN", "操作完成");
        addLocalizedString("user_sandbox_complete", "zh-TW", "操作完成");
        addLocalizedString("user_sandbox_complete", "en", "Operation complete");

        addLocalizedString("user_sandbox_error_no_backup", "zh-CN", "备份文件不存在，无法恢复");
        addLocalizedString("user_sandbox_error_no_backup", "zh-TW", "備份檔案不存在，無法恢復");
        addLocalizedString(
                "user_sandbox_error_no_backup", "en", "Backup file not found, cannot restore");

        addLocalizedString("user_sandbox_error_backup_failed", "zh-CN", "备份失败");
        addLocalizedString("user_sandbox_error_backup_failed", "zh-TW", "備份失敗");
        addLocalizedString("user_sandbox_error_backup_failed", "en", "Backup failed");

        addLocalizedString("user_sandbox_error_restore_failed", "zh-CN", "恢复失败");
        addLocalizedString("user_sandbox_error_restore_failed", "zh-TW", "恢復失敗");
        addLocalizedString("user_sandbox_error_restore_failed", "en", "Restore failed");

        addLocalizedString("user_sandbox_force_restore", "zh-CN", "强制恢复");
        addLocalizedString("user_sandbox_force_restore", "zh-TW", "強制恢復");
        addLocalizedString("user_sandbox_force_restore", "en", "Force Restore");

        addLocalizedString("user_sandbox_force_restore_hint", "zh-CN", "强制从备份恢复数据");
        addLocalizedString("user_sandbox_force_restore_hint", "zh-TW", "強制從備份恢復資料");
        addLocalizedString(
                "user_sandbox_force_restore_hint", "en", "Force restore data from backup");

        addLocalizedString("user_sandbox_confirm_enable", "zh-CN", "确定开启用户沙箱");
        addLocalizedString("user_sandbox_confirm_enable", "zh-TW", "確定開啟使用者沙箱");
        addLocalizedString("user_sandbox_confirm_enable", "en", "Confirm to enable User Sandbox");

        addLocalizedString("user_sandbox_confirm_disable", "zh-CN", "确定关闭用户沙箱");
        addLocalizedString("user_sandbox_confirm_disable", "zh-TW", "確定關閉使用者沙箱");
        addLocalizedString("user_sandbox_confirm_disable", "en", "Confirm to disable User Sandbox");

        addLocalizedString("user_sandbox_confirm_message", "zh-CN", "开启后将自动备份并隐藏勾选的文件，退出Via以应用设置");
        addLocalizedString("user_sandbox_confirm_message", "zh-TW", "開啟後將自動備份並隱藏勾選的檔案，退出Via以應用設定");
        addLocalizedString(
                "user_sandbox_confirm_message",
                "en",
                "After enabling, selected files will be backed up and hidden automatically");

        addLocalizedString("user_sandbox_confirm_disable_message", "zh-CN", "关闭后将自动恢复备份的文件");
        addLocalizedString("user_sandbox_confirm_disable_message", "zh-TW", "關閉後將自動恢復備份的檔案");
        addLocalizedString(
                "user_sandbox_confirm_disable_message",
                "en",
                "After disabling, backup files will be restored automatically");

        addLocalizedString("user_sandbox_exiting_via", "zh-CN", "正在退出Via...");
        addLocalizedString("user_sandbox_exiting_via", "zh-TW", "正在退出Via...");
        addLocalizedString("user_sandbox_exiting_via", "en", "Exiting Via...");

        addLocalizedString("user_sandbox_select_one", "zh-CN", "请至少选择一个选项");
        addLocalizedString("user_sandbox_select_one", "zh-TW", "請至少選擇一個選項");
        addLocalizedString("user_sandbox_select_one", "en", "Please select at least one option");

        addLocalizedString("user_sandbox_no_package", "zh-CN", "无法获取应用包名");
        addLocalizedString("user_sandbox_no_package", "zh-TW", "無法獲取應用包名");
        addLocalizedString("user_sandbox_no_package", "en", "Cannot get application package name");

        addLocalizedString("user_sandbox_empty_backup", "zh-CN", "备份文件为空");
        addLocalizedString("user_sandbox_empty_backup", "zh-TW", "備份檔案為空");
        addLocalizedString("user_sandbox_empty_backup", "en", "Backup file is empty");

        addLocalizedString("user_sandbox_invalid_format", "zh-CN", "备份文件格式错误");
        addLocalizedString("user_sandbox_invalid_format", "zh-TW", "備份檔案格式錯誤");
        addLocalizedString("user_sandbox_invalid_format", "en", "Invalid backup file format");

        addLocalizedString("online_preview_title", "zh-CN", "在线预览");
        addLocalizedString("online_preview_title", "zh-TW", "線上預覽");
        addLocalizedString("online_preview_title", "en", "Online Preview");

        addLocalizedString("online_preview_hint", "zh-CN", "通过云端服务在线预览文件");
        addLocalizedString("online_preview_hint", "zh-TW", "通過雲端服務線上預覽文件");
        addLocalizedString("online_preview_hint", "en", "Preview files online via cloud service");

        addLocalizedString("online_preview_config", "zh-CN", "配置");
        addLocalizedString("online_preview_config", "zh-TW", "配置");
        addLocalizedString("online_preview_config", "en", "Configure");

        addLocalizedString("online_preview_dialog_title", "zh-CN", "在线预览");
        addLocalizedString("online_preview_dialog_title", "zh-TW", "線上預覽");
        addLocalizedString("online_preview_dialog_title", "en", "Online Preview");

        addLocalizedString("online_preview_enable", "zh-CN", "启用在线预览");
        addLocalizedString("online_preview_enable", "zh-TW", "啟用線上預覽");
        addLocalizedString("online_preview_enable", "en", "Enable Online Preview");

        addLocalizedString("online_preview_enable_hint", "zh-CN", "开启后可在浏览器中在线预览文件");
        addLocalizedString("online_preview_enable_hint", "zh-TW", "開啟後可在瀏覽器中線上預覽文件");
        addLocalizedString(
                "online_preview_enable_hint",
                "en",
                "After enabling, files can be previewed online in the browser");

        addLocalizedString("online_preview_notes_title", "zh-CN", "注意事项");
        addLocalizedString("online_preview_notes_title", "zh-TW", "注意事項");
        addLocalizedString("online_preview_notes_title", "en", "Important Notes");

        addLocalizedString(
                "online_preview_notes_content",
                "zh-CN",
                "• 在线预览服务由第三方云端服务提供，无法保障可靠性，如果您的文件涉及隐私、保密等安全性级别较高的信息，请勿使用此服务，使用此服务所产生的风险需您自行承担\n"
                    + "• 在线预览支持 kkFileView、BaseMetas 双预览源，若存在不稳定，请换源使用\n"
                    + "• 由于线上预览局限性，可能有某些文件无法成功预览，敬请谅解");
        addLocalizedString(
                "online_preview_notes_content",
                "zh-TW",
                "• 線上預覽服務由第三方雲端服務提供，無法保證其可靠性；若您的檔案涉及隱私、機密等安全性等級較高的資訊，請勿使用此服務，使用此服務所產生的風險需由您自行承擔\n"
                    + "• 線上預覽支援 kkFileView、BaseMetas 雙預覽來源，若遇運作不穩定情況，請切換來源使用\n"
                    + "• 由於線上預覽的限制，部分檔案可能無法成功預覽，敬請見諒");
        addLocalizedString(
                "online_preview_notes_content",
                "en",
                "• The online preview service is provided by a third-party cloud service, and its"
                    + " reliability cannot be guaranteed. If your files contain sensitive"
                    + " information such as private or confidential data, please do not use this"
                    + " service. You assume all risks associated with using this service.\n"
                    + "• Online preview supports two sources: kkFileView and BaseMetas. If you"
                    + " experience instability, please switch to the other source.\n"
                    + "• Due to the limitations of online preview, some files may not preview"
                    + " successfully. we appreciate your understanding.");

        addLocalizedString("online_preview_advanced", "zh-CN", "高级");
        addLocalizedString("online_preview_advanced", "zh-TW", "進階");
        addLocalizedString("online_preview_advanced", "en", "Advanced");

        addLocalizedString("online_preview_format", "zh-CN", "预览格式");
        addLocalizedString("online_preview_format", "zh-TW", "預覽格式");
        addLocalizedString("online_preview_format", "en", "Preview Format");

        addLocalizedString("online_preview_word", "zh-CN", "Word 文档");
        addLocalizedString("online_preview_word", "zh-TW", "Word 文件");
        addLocalizedString("online_preview_word", "en", "Word Document");

        addLocalizedString("online_preview_word_hint", "zh-CN", "支持 .doc / .docx 格式");
        addLocalizedString("online_preview_word_hint", "zh-TW", "支援 .doc / .docx 格式");
        addLocalizedString("online_preview_word_hint", "en", "Supports .doc / .docx formats");

        addLocalizedString("online_preview_ppt", "zh-CN", "PPT 演示");
        addLocalizedString("online_preview_ppt", "zh-TW", "PPT 簡報");
        addLocalizedString("online_preview_ppt", "en", "PPT Presentation");

        addLocalizedString("online_preview_ppt_hint", "zh-CN", "支持 .ppt / .pptx 格式");
        addLocalizedString("online_preview_ppt_hint", "zh-TW", "支援 .ppt / .pptx 格式");
        addLocalizedString("online_preview_ppt_hint", "en", "Supports .ppt / .pptx formats");

        addLocalizedString("online_preview_excel", "zh-CN", "Excel 表格");
        addLocalizedString("online_preview_excel", "zh-TW", "Excel 試算表");
        addLocalizedString("online_preview_excel", "en", "Excel Spreadsheet");

        addLocalizedString("online_preview_excel_hint", "zh-CN", "支持 .xls / .xlsx 格式");
        addLocalizedString("online_preview_excel_hint", "zh-TW", "支援 .xls / .xlsx 格式");
        addLocalizedString("online_preview_excel_hint", "en", "Supports .xls / .xlsx formats");

        addLocalizedString("online_preview_pdf", "zh-CN", "PDF");
        addLocalizedString("online_preview_pdf", "zh-TW", "PDF");
        addLocalizedString("online_preview_pdf", "en", "PDF");

        addLocalizedString("online_preview_pdf_hint", "zh-CN", "支持 .pdf 格式");
        addLocalizedString("online_preview_pdf_hint", "zh-TW", "支援 .pdf 格式");
        addLocalizedString("online_preview_pdf_hint", "en", "Supports .pdf format");

        addLocalizedString("online_preview_enable_warning_title", "zh-CN", "启用在线预览警告");
        addLocalizedString("online_preview_enable_warning_title", "zh-TW", "啟用線上預覽警告");
        addLocalizedString(
                "online_preview_enable_warning_title", "en", "Online Preview Enable Warning");

        addLocalizedString(
                "online_preview_enable_warning_message",
                "zh-CN",
                "请务必注意，如果您的文件涉及隐私、保密等安全性级别较高的信息，请勿使用在线预览服务。在线预览服务由第三方云端服务提供，无法保障可靠性。同意此协议，将进入预览服务，并且由此带来的风险您需要自行承担。我方不承担文件保护义务。");
        addLocalizedString(
                "online_preview_enable_warning_message",
                "zh-TW",
                "請務必注意，如果您的文件涉及隱私、保密等安全性級別較高的資訊，請勿使用線上預覽服務。線上預覽服務由第三方雲端服務提供，無法保障可靠性。同意此協議，將進入預覽服務，並且由此帶來的風險您需要自行承擔。我方不承擔文件保護義務。");
        addLocalizedString(
                "online_preview_enable_warning_message",
                "en",
                "Please note: If your files contain high-security-level information such as private"
                    + " or confidential data, do not use the online preview service. The online"
                    + " preview service is provided by third-party cloud services and its"
                    + " reliability cannot be guaranteed. By agreeing to this agreement, you will"
                    + " enter the preview service and assume all risks arising therefrom. We do not"
                    + " assume any obligation of file protection.");

        addLocalizedString("online_preview_enable_warning_checkbox", "zh-CN", "我已知悉在线预览服务的相关风险");
        addLocalizedString("online_preview_enable_warning_checkbox", "zh-TW", "我已知悉線上預覽服務的相關風險");
        addLocalizedString(
                "online_preview_enable_warning_checkbox",
                "en",
                "I understand the risks of the online preview service");

        addLocalizedString("online_preview_saved", "zh-CN", "在线预览设置已保存");
        addLocalizedString("online_preview_saved", "zh-TW", "線上預覽設定已儲存");
        addLocalizedString("online_preview_saved", "en", "Online Preview settings saved");

        addLocalizedString("long_press_menu_page_title", "zh-CN", "长按菜单");
        addLocalizedString("long_press_menu_page_title", "zh-TW", "長按選單");
        addLocalizedString("long_press_menu_page_title", "en", "Long-press Menu");

        addLocalizedString("long_press_menu_page_hint", "zh-CN", "菜单栏显示与菜单展开方式");
        addLocalizedString("long_press_menu_page_hint", "zh-TW", "選單列顯示與選單展開方式");
        addLocalizedString(
                "long_press_menu_page_hint", "en", "Menu bar visibility and menu expansion");

        addLocalizedString("long_press_menu_title", "zh-CN", "始终向下");
        addLocalizedString("long_press_menu_title", "zh-TW", "始終向下");
        addLocalizedString("long_press_menu_title", "en", "Always Downward");

        addLocalizedString("long_press_menu_hint", "zh-CN", "始终使长按菜单从手指下方展开");
        addLocalizedString("long_press_menu_hint", "zh-TW", "始終使長按選單從手指下方展開");
        addLocalizedString(
                "long_press_menu_hint",
                "en",
                "Always expand the long-press menu below your finger");

        addLocalizedString("auto_refresh_switch", "zh-CN", "定时刷新");
        addLocalizedString("auto_refresh_switch", "zh-TW", "定時刷新");
        addLocalizedString("auto_refresh_switch", "en", "Timed Refresh");

        addLocalizedString("auto_refresh_jitter_switch", "zh-CN", "刷新随机抖动");
        addLocalizedString("auto_refresh_jitter_switch", "zh-TW", "重新整理隨機抖動");
        addLocalizedString("auto_refresh_jitter_switch", "en", "Random Refresh Jitter");

        addLocalizedString("auto_refresh_advanced", "zh-CN", "高级");
        addLocalizedString("auto_refresh_advanced", "zh-TW", "進階");
        addLocalizedString("auto_refresh_advanced", "en", "Advanced");

        addLocalizedString("auto_refresh_switch_hint", "zh-CN", "每隔一段时间自动刷新当前网页，长按刷新按钮详细设置");
        addLocalizedString("auto_refresh_switch_hint", "zh-TW", "每隔一段時間自動刷新當前網頁，長按刷新按鈕詳細設定");
        addLocalizedString(
                "auto_refresh_switch_hint",
                "en",
                "Auto-refresh the current page at intervals; long-press the reload button to"
                    + " configure");

        addLocalizedString("auto_refresh_title", "zh-CN", "定时刷新");
        addLocalizedString("auto_refresh_title", "zh-TW", "定時刷新");
        addLocalizedString("auto_refresh_title", "en", "Timed Refresh");

        addLocalizedString("auto_refresh_off", "zh-CN", "关闭定时刷新");
        addLocalizedString("auto_refresh_off", "zh-TW", "關閉定時刷新");
        addLocalizedString("auto_refresh_off", "en", "Stop timed refresh");

        addLocalizedString("auto_refresh_5s", "zh-CN", "5 秒");
        addLocalizedString("auto_refresh_5s", "zh-TW", "5 秒");
        addLocalizedString("auto_refresh_5s", "en", "5 seconds");

        addLocalizedString("auto_refresh_10s", "zh-CN", "10 秒");
        addLocalizedString("auto_refresh_10s", "zh-TW", "10 秒");
        addLocalizedString("auto_refresh_10s", "en", "10 seconds");

        addLocalizedString("auto_refresh_30s", "zh-CN", "30 秒");
        addLocalizedString("auto_refresh_30s", "zh-TW", "30 秒");
        addLocalizedString("auto_refresh_30s", "en", "30 seconds");

        addLocalizedString("auto_refresh_1m", "zh-CN", "1 分钟");
        addLocalizedString("auto_refresh_1m", "zh-TW", "1 分鐘");
        addLocalizedString("auto_refresh_1m", "en", "1 minute");

        addLocalizedString("auto_refresh_2m", "zh-CN", "2 分钟");
        addLocalizedString("auto_refresh_2m", "zh-TW", "2 分鐘");
        addLocalizedString("auto_refresh_2m", "en", "2 minutes");

        addLocalizedString("auto_refresh_5m", "zh-CN", "5 分钟");
        addLocalizedString("auto_refresh_5m", "zh-TW", "5 分鐘");
        addLocalizedString("auto_refresh_5m", "en", "5 minutes");

        addLocalizedString("auto_refresh_10m", "zh-CN", "10 分钟");
        addLocalizedString("auto_refresh_10m", "zh-TW", "10 分鐘");
        addLocalizedString("auto_refresh_10m", "en", "10 minutes");

        addLocalizedString("auto_refresh_custom", "zh-CN", "自定义…");
        addLocalizedString("auto_refresh_custom", "zh-TW", "自訂…");
        addLocalizedString("auto_refresh_custom", "en", "Custom…");

        addLocalizedString("auto_refresh_custom_title", "zh-CN", "自定义刷新间隔");
        addLocalizedString("auto_refresh_custom_title", "zh-TW", "自訂刷新間隔");
        addLocalizedString("auto_refresh_custom_title", "en", "Custom interval");

        addLocalizedString("auto_refresh_custom_message", "zh-CN", "请输入刷新间隔，单位为秒（1–86400）");
        addLocalizedString("auto_refresh_custom_message", "zh-TW", "請輸入刷新間隔，單位為秒（1–86400）");
        addLocalizedString(
                "auto_refresh_custom_message", "en", "Enter the interval in seconds (1–86400)");

        addLocalizedString("auto_refresh_custom_hint", "zh-CN", "秒数");
        addLocalizedString("auto_refresh_custom_hint", "zh-TW", "秒數");
        addLocalizedString("auto_refresh_custom_hint", "en", "Seconds");

        addLocalizedString("auto_refresh_started", "zh-CN", "已开启定时刷新：每 %d 秒刷新一次");
        addLocalizedString("auto_refresh_started", "zh-TW", "已開啟定時刷新：每 %d 秒刷新一次");
        addLocalizedString("auto_refresh_started", "en", "Timed refresh on: every %d s");

        addLocalizedString("auto_refresh_stopped", "zh-CN", "已关闭定时刷新");
        addLocalizedString("auto_refresh_stopped", "zh-TW", "已關閉定時刷新");
        addLocalizedString("auto_refresh_stopped", "en", "Timed refresh stopped");

        addLocalizedString("auto_refresh_invalid", "zh-CN", "请输入 1–86400 之间的秒数");
        addLocalizedString("auto_refresh_invalid", "zh-TW", "請輸入 1–86400 之間的秒數");
        addLocalizedString(
                "auto_refresh_invalid", "en", "Enter a number of seconds between 1 and 86400");

        addLocalizedString("list_search_page_title", "zh-CN", "列表搜索");
        addLocalizedString("list_search_page_title", "zh-TW", "列表搜尋");
        addLocalizedString("list_search_page_title", "en", "List Search");

        addLocalizedString("list_search_page_hint", "zh-CN", "为广告规则订阅页与脚本页注入搜索按钮");
        addLocalizedString("list_search_page_hint", "zh-TW", "為廣告規則訂閱頁與腳本頁注入搜尋按鈕");
        addLocalizedString(
                "list_search_page_hint",
                "en",
                "Inject a search button into rule subscription and script pages");

        addLocalizedString("list_search_rule_page", "zh-CN", "广告规则订阅页");
        addLocalizedString("list_search_rule_page", "zh-TW", "廣告規則訂閱頁");
        addLocalizedString("list_search_rule_page", "en", "Ad-block Rule Subscriptions");

        addLocalizedString("list_search_rule_page_hint", "zh-CN", "在广告规则订阅页注入搜索按钮");
        addLocalizedString("list_search_rule_page_hint", "zh-TW", "在廣告規則訂閱頁注入搜尋按鈕");
        addLocalizedString(
                "list_search_rule_page_hint",
                "en",
                "Inject a search button into the rule subscription page");

        addLocalizedString("list_search_script_page", "zh-CN", "脚本页");
        addLocalizedString("list_search_script_page", "zh-TW", "腳本頁");
        addLocalizedString("list_search_script_page", "en", "Scripts");

        addLocalizedString("list_search_script_page_hint", "zh-CN", "在脚本页注入搜索按钮");
        addLocalizedString("list_search_script_page_hint", "zh-TW", "在腳本頁注入搜尋按鈕");
        addLocalizedString(
                "list_search_script_page_hint",
                "en",
                "Inject a search button into the scripts page");

        addLocalizedString("list_search_filter_title", "zh-CN", "筛选");
        addLocalizedString("list_search_filter_title", "zh-TW", "篩選");
        addLocalizedString("list_search_filter_title", "en", "Filter");

        addLocalizedString("list_search_filter_message", "zh-CN", "按名称筛选，留空显示全部");
        addLocalizedString("list_search_filter_message", "zh-TW", "按名稱篩選，留空顯示全部");
        addLocalizedString(
                "list_search_filter_message", "en", "Filter by name; leave empty to show all");

        addLocalizedString("list_search_filter_hint", "zh-CN", "名称关键词");
        addLocalizedString("list_search_filter_hint", "zh-TW", "名稱關鍵詞");
        addLocalizedString("list_search_filter_hint", "en", "Name keyword");

        addLocalizedString("list_search_button_label", "zh-CN", "搜索");
        addLocalizedString("list_search_button_label", "zh-TW", "搜尋");
        addLocalizedString("list_search_button_label", "en", "Search");

        addLocalizedString("list_search_clear", "zh-CN", "清空");
        addLocalizedString("list_search_clear", "zh-TW", "清除");
        addLocalizedString("list_search_clear", "en", "Clear");

        addLocalizedString("url_correction_title", "zh-CN", "网址纠错增强");
        addLocalizedString("url_correction_title", "zh-TW", "網址糾錯增強");
        addLocalizedString("url_correction_title", "en", "URL Correction");

        addLocalizedString("url_correction_config", "zh-CN", "配置");
        addLocalizedString("url_correction_config", "zh-TW", "配置");
        addLocalizedString("url_correction_config", "en", "Configure");

        addLocalizedString("url_correction_hint", "zh-CN", "自动纠错搜索中的网址错误");
        addLocalizedString("url_correction_hint", "zh-TW", "自動糾錯搜索中的網址錯誤");
        addLocalizedString("url_correction_hint", "en", "Auto-correct URL typos in searches");

        addLocalizedString("url_correction_dialog_title", "zh-CN", "网址纠错增强");
        addLocalizedString("url_correction_dialog_title", "zh-TW", "網址糾錯增強");
        addLocalizedString("url_correction_dialog_title", "en", "URL Correction");

        addLocalizedString("url_correction_enable", "zh-CN", "启用网址纠错增强");
        addLocalizedString("url_correction_enable", "zh-TW", "啟用網址糾錯增強");
        addLocalizedString("url_correction_enable", "en", "Enable URL Correction");

        addLocalizedString("url_correction_enable_hint", "zh-CN", "开启后，将自动分析每次搜索的关键词");
        addLocalizedString("url_correction_enable_hint", "zh-TW", "開啟後，將自動分析每次搜索的關鍵詞");
        addLocalizedString(
                "url_correction_enable_hint",
                "en",
                "After enabling, each search keyword will be analyzed automatically");

        addLocalizedString("url_correction_notes_title", "zh-CN", "注意事项");
        addLocalizedString("url_correction_notes_title", "zh-TW", "注意事項");
        addLocalizedString("url_correction_notes_title", "en", "Notes");

        addLocalizedString(
                "url_correction_notes_content",
                "zh-CN",
                "• 本功能仅对搜索框内输入的网址类关键词生效\n"
                        + "• 检测到疑似错误时，屏幕顶部会弹出提示框\n"
                        + "• 点击提示框将在新页面打开纠错后的网址\n"
                        + "• Via 自带的中文句号替换功能不在此范围内");
        addLocalizedString(
                "url_correction_notes_content",
                "zh-TW",
                "• 本功能僅對搜索框內輸入的網址類關鍵詞生效\n"
                        + "• 檢測到疑似錯誤時，螢幕頂部會彈出提示框\n"
                        + "• 點擊提示框將在新頁面開啟糾錯後的網址\n"
                        + "• Via 自帶的中文句號替換功能不在此範圍內");
        addLocalizedString(
                "url_correction_notes_content",
                "en",
                "• Only works for URL-like keywords typed in the search box\n"
                        + "• When a suspected error is detected, a toast appears at the top\n"
                        + "• Tap the toast to open the corrected URL in a new page\n"
                        + "• Via's built-in Chinese period replacement is out of scope");

        addLocalizedString("url_correction_advanced", "zh-CN", "高级");
        addLocalizedString("url_correction_advanced", "zh-TW", "進階");
        addLocalizedString("url_correction_advanced", "en", "Advanced");

        addLocalizedString("url_correction_schemes", "zh-CN", "纠错方案");
        addLocalizedString("url_correction_schemes", "zh-TW", "糾錯方案");
        addLocalizedString("url_correction_schemes", "en", "Correction Schemes");

        addLocalizedString("url_correction_scheme_fullwidth", "zh-CN", "全角字符转半角");
        addLocalizedString("url_correction_scheme_fullwidth", "zh-TW", "全形字元轉半形");
        addLocalizedString("url_correction_scheme_fullwidth", "en", "Full-width to half-width");

        addLocalizedString("url_correction_scheme_space", "zh-CN", "去除网址中的空格");
        addLocalizedString("url_correction_scheme_space", "zh-TW", "去除網址中的空格");
        addLocalizedString("url_correction_scheme_space", "en", "Remove spaces in URL");

        addLocalizedString("url_correction_scheme_misspell", "zh-CN", "常见域名拼写纠错");
        addLocalizedString("url_correction_scheme_misspell", "zh-TW", "常見域名拼寫糾錯");
        addLocalizedString(
                "url_correction_scheme_misspell", "en", "Fix common domain misspellings");

        addLocalizedString("url_correction_scheme_dot", "zh-CN", "补全域名点号");
        addLocalizedString("url_correction_scheme_dot", "zh-TW", "補全域名點號");
        addLocalizedString("url_correction_scheme_dot", "en", "Add missing domain dots");

        addLocalizedString("url_correction_scheme_protocol", "zh-CN", "协议纠错");
        addLocalizedString("url_correction_scheme_protocol", "zh-TW", "協議糾錯");
        addLocalizedString("url_correction_scheme_protocol", "en", "Fix protocol errors");

        addLocalizedString("url_correction_scheme_tld", "zh-CN", "顶级域名修正补全");
        addLocalizedString("url_correction_scheme_tld", "zh-TW", "頂級域名修正補全");
        addLocalizedString("url_correction_scheme_tld", "en", "Fix and complete top-level domain");

        addLocalizedString("url_correction_toast_title", "zh-CN", "网址纠错");
        addLocalizedString("url_correction_toast_title", "zh-TW", "網址糾錯");
        addLocalizedString("url_correction_toast_title", "en", "URL Correction");

        addLocalizedString("url_correction_toast_hint", "zh-CN", "点击在新页面打开");
        addLocalizedString("url_correction_toast_hint", "zh-TW", "點擊在新頁面打開");
        addLocalizedString("url_correction_toast_hint", "en", "Tap to open in a new page");

        addLocalizedString("url_correction_saved", "zh-CN", "网址纠错增强设置已保存");
        addLocalizedString("url_correction_saved", "zh-TW", "網址糾錯增強設置已儲存");
        addLocalizedString("url_correction_saved", "en", "URL Correction settings saved");

        addLocalizedString("online_preview_source", "zh-CN", "预览源");
        addLocalizedString("online_preview_source", "zh-TW", "預覽源");
        addLocalizedString("online_preview_source", "en", "Preview Source");

        addLocalizedString("online_preview_source_hint", "zh-CN", "选择用于在线预览文件的服务源");
        addLocalizedString("online_preview_source_hint", "zh-TW", "選擇用於線上預覽文件的服務源");
        addLocalizedString(
                "online_preview_source_hint",
                "en",
                "Select the service source for online file preview");

        addLocalizedString("online_preview_source_kkfileview", "zh-CN", "kkFileView");
        addLocalizedString("online_preview_source_kkfileview", "zh-TW", "kkFileView");
        addLocalizedString("online_preview_source_kkfileview", "en", "kkFileView");

        addLocalizedString("online_preview_source_basemetas", "zh-CN", "BaseMetas");
        addLocalizedString("online_preview_source_basemetas", "zh-TW", "BaseMetas");
        addLocalizedString("online_preview_source_basemetas", "en", "BaseMetas");

        addLocalizedString("online_preview_detected", "zh-CN", "检测到可预览文件");
        addLocalizedString("online_preview_detected", "zh-TW", "檢測到可預覽文件");
        addLocalizedString("online_preview_detected", "en", "Previewable file detected");

        addLocalizedString("online_preview_loading", "zh-CN", "正在加载...");
        addLocalizedString("online_preview_loading", "zh-TW", "正在載入...");
        addLocalizedString("online_preview_loading", "en", "Loading...");

        addLocalizedString("online_preview_word_title", "zh-CN", "Word文档在线预览");
        addLocalizedString("online_preview_word_title", "zh-TW", "Word文件線上預覽");
        addLocalizedString("online_preview_word_title", "en", "Word Document Preview");

        addLocalizedString("online_preview_ppt_title", "zh-CN", "PPT演示在线预览");
        addLocalizedString("online_preview_ppt_title", "zh-TW", "PPT簡報線上預覽");
        addLocalizedString("online_preview_ppt_title", "en", "PPT Presentation Preview");

        addLocalizedString("online_preview_excel_title", "zh-CN", "Excel表格在线预览");
        addLocalizedString("online_preview_excel_title", "zh-TW", "Excel試算表線上預覽");
        addLocalizedString("online_preview_excel_title", "en", "Excel Spreadsheet Preview");

        addLocalizedString("online_preview_pdf_title", "zh-CN", "PDF在线预览");
        addLocalizedString("online_preview_pdf_title", "zh-TW", "PDF線上預覽");
        addLocalizedString("online_preview_pdf_title", "en", "PDF Preview");

        addLocalizedString("online_preview_too_large", "zh-CN", "文件大小超过50MB，无法在线预览");
        addLocalizedString("online_preview_too_large", "zh-TW", "文件大小超過50MB，無法線上預覽");
        addLocalizedString(
                "online_preview_too_large", "en", "File size exceeds 50MB, cannot preview online");

        addLocalizedString("online_preview_preparing", "zh-CN", "正在准备...");
        addLocalizedString("online_preview_preparing", "zh-TW", "正在準備...");
        addLocalizedString("online_preview_preparing", "en", "Preparing...");

        addLocalizedString("online_preview_refresh", "zh-CN", "刷新");
        addLocalizedString("online_preview_refresh", "zh-TW", "重新整理");
        addLocalizedString("online_preview_refresh", "en", "Refresh");

        addLocalizedString("online_preview_error_download", "zh-CN", "文件下载失败，请重试");
        addLocalizedString("online_preview_error_download", "zh-TW", "文件下載失敗，請重試");
        addLocalizedString(
                "online_preview_error_download", "en", "File download failed, please retry");

        addLocalizedString("online_preview_error_upload", "zh-CN", "文件上传失败，请重试");
        addLocalizedString("online_preview_error_upload", "zh-TW", "文件上傳失敗，請重試");
        addLocalizedString("online_preview_error_upload", "en", "File upload failed, please retry");

        addLocalizedString("online_preview_error_parse", "zh-CN", "获取预览链接失败");
        addLocalizedString("online_preview_error_parse", "zh-TW", "獲取預覽鏈接失敗");
        addLocalizedString("online_preview_error_parse", "en", "Failed to obtain preview link");

        addLocalizedString("online_preview_error_network", "zh-CN", "网络连接失败，请检查网络");
        addLocalizedString("online_preview_error_network", "zh-TW", "網絡連接失敗，請檢查網絡");
        addLocalizedString(
                "online_preview_error_network",
                "en",
                "Network connection failed, please check network");

        addLocalizedString("pattern_lock_dialog_title", "zh-CN", "设置图案密码");
        addLocalizedString("pattern_lock_dialog_title", "zh-TW", "設定圖案密碼");
        addLocalizedString("pattern_lock_dialog_title", "en", "Set Pattern Password");

        addLocalizedString("pattern_lock_subtitle", "zh-CN", "绘制解锁图案");
        addLocalizedString("pattern_lock_subtitle", "zh-TW", "繪製解鎖圖案");
        addLocalizedString("pattern_lock_subtitle", "en", "Draw unlock pattern");

        addLocalizedString("pattern_lock_hint", "zh-CN", "请至少连接4个点");
        addLocalizedString("pattern_lock_hint", "zh-TW", "请至少連接4個點");
        addLocalizedString("pattern_lock_hint", "en", "Connect at least 4 dots please");

        addLocalizedString("pattern_lock_confirm_title", "zh-CN", "再次绘制图案");
        addLocalizedString("pattern_lock_confirm_title", "zh-TW", "再次繪製圖案");
        addLocalizedString("pattern_lock_confirm_title", "en", "Draw pattern again");

        addLocalizedString("pattern_lock_confirm_hint", "zh-CN", "请再次绘制确认");
        addLocalizedString("pattern_lock_confirm_hint", "zh-TW", "請再次繪製確認");
        addLocalizedString("pattern_lock_confirm_hint", "en", "Draw again to confirm");

        addLocalizedString("pattern_lock_too_short", "zh-CN", "图案太短，至少连接4个点");
        addLocalizedString("pattern_lock_too_short", "zh-TW", "圖案太短，至少連接4個點");
        addLocalizedString(
                "pattern_lock_too_short", "en", "Pattern too short, connect at least 4 dots");

        addLocalizedString("pattern_lock_mismatch", "zh-CN", "两次绘制的图案不一致");
        addLocalizedString("pattern_lock_mismatch", "zh-TW", "兩次繪製的圖案不一致");
        addLocalizedString("pattern_lock_mismatch", "en", "Patterns do not match");

        addLocalizedString("pattern_lock_set_success", "zh-CN", "图案密码设置成功");
        addLocalizedString("pattern_lock_set_success", "zh-TW", "圖案密碼設定成功");
        addLocalizedString("pattern_lock_set_success", "en", "Pattern password set successfully");

        addLocalizedString("pattern_lock_reset_success", "zh-CN", "图案密码重置成功");
        addLocalizedString("pattern_lock_reset_success", "zh-TW", "圖案密碼重設成功");
        addLocalizedString(
                "pattern_lock_reset_success", "en", "Pattern password reset successfully");

        addLocalizedString("pattern_lock_redraw", "zh-CN", "重新绘制");
        addLocalizedString("pattern_lock_redraw", "zh-TW", "重新繪製");
        addLocalizedString("pattern_lock_redraw", "en", "Redraw");

        addLocalizedString("pattern_lock_verify_dialog_title", "zh-CN", "验证密码");
        addLocalizedString("pattern_lock_verify_dialog_title", "zh-TW", "驗證密碼");
        addLocalizedString("pattern_lock_verify_dialog_title", "en", "Verify Password");

        addLocalizedString("pattern_lock_verify_subtitle", "zh-CN", "请绘制当前图案密码");
        addLocalizedString("pattern_lock_verify_subtitle", "zh-TW", "請繪製當前圖案密碼");
        addLocalizedString("pattern_lock_verify_subtitle", "en", "Draw current pattern password");

        addLocalizedString("pattern_lock_verify_hint", "zh-CN", "验证通过后可重置密码");
        addLocalizedString("pattern_lock_verify_hint", "zh-TW", "驗證通過後可重設密碼");
        addLocalizedString("pattern_lock_verify_hint", "en", "Reset password after verification");

        addLocalizedString("pattern_lock_verify_success", "zh-CN", "密码验证成功");
        addLocalizedString("pattern_lock_verify_success", "zh-TW", "密碼驗證成功");
        addLocalizedString("pattern_lock_verify_success", "en", "Password verified successfully");

        addLocalizedString("pattern_lock_verify_failed", "zh-CN", "密码验证失败");
        addLocalizedString("pattern_lock_verify_failed", "zh-TW", "密碼驗證失敗");
        addLocalizedString("pattern_lock_verify_failed", "en", "Password verification failed");

        addLocalizedString("pattern_lock_attempts_left", "zh-CN", "密码错误，还可尝试%d次");
        addLocalizedString("pattern_lock_attempts_left", "zh-TW", "密碼錯誤，還可嘗試%d次");
        addLocalizedString(
                "pattern_lock_attempts_left",
                "en",
                "Incorrect password. You have %d more attempts.");

        addLocalizedString("pattern_lock_wait_seconds", "zh-CN", "验证失败次数过多，请等待%d秒后再试");
        addLocalizedString("pattern_lock_wait_seconds", "zh-TW", "驗證失敗次數過多，請等待%d秒後再試");
        addLocalizedString(
                "pattern_lock_wait_seconds",
                "en",
                "Too many failed verification attempts. Please wait %d seconds before trying"
                    + " again.");

        addLocalizedString("security_warning_text", "zh-CN", "检测到密码存储有修改痕迹，您处于风险环境下！");
        addLocalizedString("security_warning_text", "zh-TW", "檢測到密碼儲存有修改痕跡，您處於風險環境下！");
        addLocalizedString(
                "security_warning_text",
                "en",
                "Evidence of password storage tampering has been detected. You are at risk!");

        addLocalizedString("privacy_lock_clear_password", "zh-CN", "清除密码");
        addLocalizedString("privacy_lock_clear_password", "zh-TW", "清除密碼");
        addLocalizedString("privacy_lock_clear_password", "en", "Clear Password");

        addLocalizedString("privacy_lock_password_cleared", "zh-CN", "密码已清除");
        addLocalizedString("privacy_lock_password_cleared", "zh-TW", "密碼已清除");
        addLocalizedString("privacy_lock_password_cleared", "en", "Password cleared");

        addLocalizedString("pattern_lock_verify_for_disable", "zh-CN", "验证通过后将关闭隐私锁");
        addLocalizedString("pattern_lock_verify_for_disable", "zh-TW", "驗證通過後將關閉隱私鎖");
        addLocalizedString(
                "pattern_lock_verify_for_disable", "en", "Verify to disable privacy lock");

        addLocalizedString("pin_lock_verify_for_disable", "zh-CN", "验证通过后将关闭隐私锁");
        addLocalizedString("pin_lock_verify_for_disable", "zh-TW", "驗證通過後將關閉隱私鎖");
        addLocalizedString("pin_lock_verify_for_disable", "en", "Verify to disable privacy lock");

        addLocalizedString("pattern_lock_verify_for_config", "zh-CN", "验证通过后将修改隐私锁配置");
        addLocalizedString("pattern_lock_verify_for_config", "zh-TW", "驗證通過後將修改隱私鎖配置");
        addLocalizedString(
                "pattern_lock_verify_for_config", "en", "Verify to modify privacy lock settings");

        addLocalizedString("pin_lock_verify_for_config", "zh-CN", "验证通过后将修改隐私锁配置");
        addLocalizedString("pin_lock_verify_for_config", "zh-TW", "驗證通過後將修改隱私鎖配置");
        addLocalizedString(
                "pin_lock_verify_for_config", "en", "Verify to modify privacy lock settings");

        addLocalizedString("privacy_lock_disabled", "zh-CN", "隐私锁已关闭");
        addLocalizedString("privacy_lock_disabled", "zh-TW", "隱私鎖已關閉");
        addLocalizedString("privacy_lock_disabled", "en", "Privacy lock disabled");

        addLocalizedString("pin_lock_dialog_title", "zh-CN", "设置数字密码");
        addLocalizedString("pin_lock_dialog_title", "zh-TW", "設定數字密碼");
        addLocalizedString("pin_lock_dialog_title", "en", "Set PIN Password");

        addLocalizedString("pin_lock_subtitle", "zh-CN", "输入4-16位数字密码");
        addLocalizedString("pin_lock_subtitle", "zh-TW", "輸入4-16位數字密碼");
        addLocalizedString("pin_lock_subtitle", "en", "Enter 4-16 digit PIN");

        addLocalizedString("pin_lock_hint", "zh-CN", "请输入密码");
        addLocalizedString("pin_lock_hint", "zh-TW", "請輸入密碼");
        addLocalizedString("pin_lock_hint", "en", "Enter password");

        addLocalizedString("pin_lock_confirm_title", "zh-CN", "再次输入密码");
        addLocalizedString("pin_lock_confirm_title", "zh-TW", "再次輸入密碼");
        addLocalizedString("pin_lock_confirm_title", "en", "Enter password again");

        addLocalizedString("pin_lock_confirm_hint", "zh-CN", "请再次输入以确认");
        addLocalizedString("pin_lock_confirm_hint", "zh-TW", "請再次輸入以確認");
        addLocalizedString("pin_lock_confirm_hint", "en", "Enter again to confirm");

        addLocalizedString("pin_lock_too_short", "zh-CN", "密码长度应为4-16位");
        addLocalizedString("pin_lock_too_short", "zh-TW", "密碼長度應為4-16位");
        addLocalizedString("pin_lock_too_short", "en", "Password length should be 4-16 digits");

        addLocalizedString("pin_lock_too_long", "zh-CN", "密码长度不应超过16位");
        addLocalizedString("pin_lock_too_long", "zh-TW", "密碼長度不應超過16位");
        addLocalizedString(
                "pin_lock_too_long", "en", "Password length should not exceed 16 digits");

        addLocalizedString("pin_lock_invalid", "zh-CN", "密码只能包含数字");
        addLocalizedString("pin_lock_invalid", "zh-TW", "密碼只能包含數字");
        addLocalizedString("pin_lock_invalid", "en", "Password can only contain digits");

        addLocalizedString("pin_lock_mismatch", "zh-CN", "两次输入的密码不一致");
        addLocalizedString("pin_lock_mismatch", "zh-TW", "兩次輸入的密碼不一致");
        addLocalizedString("pin_lock_mismatch", "en", "Passwords do not match");

        addLocalizedString("pin_lock_set_success", "zh-CN", "数字密码设置成功");
        addLocalizedString("pin_lock_set_success", "zh-TW", "數字密碼設定成功");
        addLocalizedString("pin_lock_set_success", "en", "PIN password set successfully");

        addLocalizedString("pin_lock_verify_dialog_title", "zh-CN", "验证密码");
        addLocalizedString("pin_lock_verify_dialog_title", "zh-TW", "驗證密碼");
        addLocalizedString("pin_lock_verify_dialog_title", "en", "Verify Password");

        addLocalizedString("pin_lock_verify_subtitle", "zh-CN", "请输入数字密码");
        addLocalizedString("pin_lock_verify_subtitle", "zh-TW", "請輸入數字密碼");
        addLocalizedString("pin_lock_verify_subtitle", "en", "Enter PIN password");

        addLocalizedString("pin_lock_verify_hint", "zh-CN", "验证通过后可重置密码");
        addLocalizedString("pin_lock_verify_hint", "zh-TW", "驗證通過後可重設密碼");
        addLocalizedString("pin_lock_verify_hint", "en", "Reset password after verification");

        addLocalizedString("pin_lock_verify_success", "zh-CN", "密码验证成功");
        addLocalizedString("pin_lock_verify_success", "zh-TW", "密碼驗證成功");
        addLocalizedString("pin_lock_verify_success", "en", "Password verified successfully");

        addLocalizedString("pin_lock_verify_failed", "zh-CN", "密码验证失败");
        addLocalizedString("pin_lock_verify_failed", "zh-TW", "密碼驗證失敗");
        addLocalizedString("pin_lock_verify_failed", "en", "Password verification failed");

        addLocalizedString("pin_lock_attempts_left", "zh-CN", "密码错误，还可尝试%d次");
        addLocalizedString("pin_lock_attempts_left", "zh-TW", "密碼錯誤，還可嘗試%d次");
        addLocalizedString(
                "pin_lock_attempts_left", "en", "Incorrect password. You have %d more attempts.");

        addLocalizedString("pin_lock_wait_seconds", "zh-CN", "验证失败次数过多，请等待%d秒后再试");
        addLocalizedString("pin_lock_wait_seconds", "zh-TW", "驗證失敗次數過多，請等待%d秒後再試");
        addLocalizedString(
                "pin_lock_wait_seconds",
                "en",
                "Too many failed verification attempts. Please wait %d seconds before trying"
                    + " again.");

        addLocalizedString("pin_lock_verify_for_clear", "zh-CN", "验证通过后即可清除密码");
        addLocalizedString("pin_lock_verify_for_clear", "zh-TW", "驗證通過後即可清除密碼");
        addLocalizedString("pin_lock_verify_for_clear", "en", "Clear password after verification");

        addLocalizedString("pattern_lock_verify_for_clear", "zh-CN", "验证通过后即可清除密码");
        addLocalizedString("pattern_lock_verify_for_clear", "zh-TW", "驗證通過後即可清除密碼");
        addLocalizedString(
                "pattern_lock_verify_for_clear", "en", "Clear password after verification");

        addLocalizedString("privacy_lock_enable_warning_title", "zh-CN", "启用隐私锁警告");
        addLocalizedString("privacy_lock_enable_warning_title", "zh-TW", "啟用隱私鎖警告");
        addLocalizedString(
                "privacy_lock_enable_warning_title", "en", "Privacy Lock Enable Warning");

        addLocalizedString(
                "privacy_lock_enable_warning_message", "zh-CN", "启用隐私锁后，关闭功能或调整配置都需要输入密码。确定要启用吗？");
        addLocalizedString(
                "privacy_lock_enable_warning_message", "zh-TW", "啟用隱私鎖後，關閉功能或調整配置都需要輸入密碼。確定要啟用嗎？");
        addLocalizedString(
                "privacy_lock_enable_warning_message",
                "en",
                "After enabling Privacy Lock, disabling the feature or changing settings will"
                    + " require password verification. Are you sure you want to enable it?");

        addLocalizedString("privacy_lock_enable_warning_hint", "zh-CN", "请记住您的密码，遗忘后无法恢复");
        addLocalizedString("privacy_lock_enable_warning_hint", "zh-TW", "請記住您的密碼，遺忘後無法恢復");
        addLocalizedString(
                "privacy_lock_enable_warning_hint",
                "en",
                "Please remember your password, it cannot be recovered if forgotten");

        addLocalizedString("privacy_lock_enable_warning_checkbox", "zh-CN", "我已知悉密码遗忘后将无法恢复");
        addLocalizedString("privacy_lock_enable_warning_checkbox", "zh-TW", "我已知悉密碼遺忘後將無法恢復");
        addLocalizedString(
                "privacy_lock_enable_warning_checkbox",
                "en",
                "I understand the password cannot be recovered if forgotten");

        addLocalizedString("privacy_lock_startup_verify_title", "zh-CN", "验证密码以启动Via");
        addLocalizedString("privacy_lock_startup_verify_title", "zh-TW", "驗證密碼以啟動Via");
        addLocalizedString(
                "privacy_lock_startup_verify_title", "en", "Verify Password to Start Via");

        addLocalizedString("privacy_lock_startup_verify_hint", "zh-CN", "请输入密码以继续使用Via");
        addLocalizedString("privacy_lock_startup_verify_hint", "zh-TW", "請輸入密碼以繼續使用Via");
        addLocalizedString(
                "privacy_lock_startup_verify_hint", "en", "Enter password to continue using Via");

        addLocalizedString("privacy_lock_startup_verify_cancel", "zh-CN", "取消将关闭Via");
        addLocalizedString("privacy_lock_startup_verify_cancel", "zh-TW", "取消將關閉Via");
        addLocalizedString("privacy_lock_startup_verify_cancel", "en", "Cancel will close Via");

        addLocalizedString("startup_execution_title", "zh-CN", "启动执行");
        addLocalizedString("startup_execution_title", "zh-TW", "啟動執行");
        addLocalizedString("startup_execution_title", "en", "Startup Execution");

        addLocalizedString("startup_execution_config", "zh-CN", "配置");
        addLocalizedString("startup_execution_config", "zh-TW", "配置");
        addLocalizedString("startup_execution_config", "en", "Configure");

        addLocalizedString("startup_execution_dialog_title", "zh-CN", "启动执行");
        addLocalizedString("startup_execution_dialog_title", "zh-TW", "啟動執行");
        addLocalizedString("startup_execution_dialog_title", "en", "Startup Execution");

        addLocalizedString("startup_execution_dialog_subtitle", "zh-CN", "自定义启动体验");
        addLocalizedString("startup_execution_dialog_subtitle", "zh-TW", "自定義啟動體驗");
        addLocalizedString(
                "startup_execution_dialog_subtitle", "en", "Customize Startup Experience");

        addLocalizedString("startup_execution_enable", "zh-CN", "启用启动执行");
        addLocalizedString("startup_execution_enable", "zh-TW", "啟用啟動執行");
        addLocalizedString("startup_execution_enable", "en", "Enable Startup Execution");

        addLocalizedString("startup_execution_enable_hint", "zh-CN", "启动执行总开关");
        addLocalizedString("startup_execution_enable_hint", "zh-TW", "啟動執行總開關");
        addLocalizedString("startup_execution_enable_hint", "en", "Start Execution master switch");

        addLocalizedString("startup_image_title", "zh-CN", "启动图");
        addLocalizedString("startup_image_title", "zh-TW", "啟動圖");
        addLocalizedString("startup_image_title", "en", "Startup Image");

        addLocalizedString("startup_image_hint", "zh-CN", "在启动时显示自定义图片");
        addLocalizedString("startup_image_hint", "zh-TW", "在啟動時顯示自定義圖片");
        addLocalizedString("startup_image_hint", "en", "Show custom image on startup");

        addLocalizedString("startup_image_preview", "zh-CN", "预览");
        addLocalizedString("startup_image_preview", "zh-TW", "預覽");
        addLocalizedString("startup_image_preview", "en", "Preview");

        addLocalizedString("startup_image_duration", "zh-CN", "显示时长");
        addLocalizedString("startup_image_duration", "zh-TW", "顯示時長");
        addLocalizedString("startup_image_duration", "en", "Display Duration");

        addLocalizedString("startup_image_duration_hint", "zh-CN", "%d 秒");
        addLocalizedString("startup_image_duration_hint", "zh-TW", "%d 秒");
        addLocalizedString("startup_image_duration_hint", "en", "%d seconds");

        addLocalizedString("startup_image_pick_btn", "zh-CN", "选择图片");
        addLocalizedString("startup_image_pick_btn", "zh-TW", "選擇圖片");
        addLocalizedString("startup_image_pick_btn", "en", "Select Image");

        addLocalizedString("startup_image_pick_title", "zh-CN", "选择启动图");
        addLocalizedString("startup_image_pick_title", "zh-TW", "選擇啟動圖");
        addLocalizedString("startup_image_pick_title", "en", "Select Startup Image");

        addLocalizedString("startup_image_set_ok", "zh-CN", "启动图设置成功");
        addLocalizedString("startup_image_set_ok", "zh-TW", "啟動圖設置成功");
        addLocalizedString("startup_image_set_ok", "en", "Startup image set successfully");

        addLocalizedString("startup_image_border_color", "zh-CN", "外框颜色");
        addLocalizedString("startup_image_border_color", "zh-TW", "外框顏色");
        addLocalizedString("startup_image_border_color", "en", "Border Color");

        addLocalizedString("startup_image_border_color_hint", "zh-CN", "输入RGB颜色代码（如#000000表示黑色）");
        addLocalizedString("startup_image_border_color_hint", "zh-TW", "輸入RGB顏色代碼（如#000000表示黑色）");
        addLocalizedString(
                "startup_image_border_color_hint",
                "en",
                "Enter RGB color code (e.g. #000000 for black)");

        addLocalizedString("startup_image_force_stretch", "zh-CN", "强制拉伸");
        addLocalizedString("startup_image_force_stretch", "zh-TW", "強制拉伸");
        addLocalizedString("startup_image_force_stretch", "en", "Force Stretch");

        addLocalizedString("startup_image_force_stretch_hint", "zh-CN", "将图片拉伸为全屏显示");
        addLocalizedString("startup_image_force_stretch_hint", "zh-TW", "將圖片拉伸為全屏顯示");
        addLocalizedString(
                "startup_image_force_stretch_hint", "en", "Stretch image to full screen");

        addLocalizedString("startup_music_title", "zh-CN", "启动音乐");
        addLocalizedString("startup_music_title", "zh-TW", "啟動音樂");
        addLocalizedString("startup_music_title", "en", "Startup Music");

        addLocalizedString("startup_music_hint", "zh-CN", "在启动时播放自定义音乐");
        addLocalizedString("startup_music_hint", "zh-TW", "在啟動時播放自定義音樂");
        addLocalizedString("startup_music_hint", "en", "Play custom music on startup");

        addLocalizedString("startup_music_preview", "zh-CN", "点击预览播放");
        addLocalizedString("startup_music_preview", "zh-TW", "點擊預覽播放");
        addLocalizedString("startup_music_preview", "en", "Click to preview");

        addLocalizedString("startup_music_pick_btn", "zh-CN", "选择音乐");
        addLocalizedString("startup_music_pick_btn", "zh-TW", "選擇音樂");
        addLocalizedString("startup_music_pick_btn", "en", "Select Music");

        addLocalizedString("startup_music_pick_title", "zh-CN", "选择启动音乐");
        addLocalizedString("startup_music_pick_title", "zh-TW", "選擇啟動音樂");
        addLocalizedString("startup_music_pick_title", "en", "Select Startup Music");

        addLocalizedString("startup_music_set_ok", "zh-CN", "启动音乐设置成功");
        addLocalizedString("startup_music_set_ok", "zh-TW", "啟動音樂設置成功");
        addLocalizedString("startup_music_set_ok", "en", "Startup music set successfully");

        addLocalizedString("startup_hint_title", "zh-CN", "启动提示");
        addLocalizedString("startup_hint_title", "zh-TW", "啟動提示");
        addLocalizedString("startup_hint_title", "en", "Startup Hint");

        addLocalizedString("startup_hint_hint", "zh-CN", "在启动时显示文字提示");
        addLocalizedString("startup_hint_hint", "zh-TW", "在啟動時顯示文字提示");
        addLocalizedString("startup_hint_hint", "en", "Display text hint on startup");

        addLocalizedString("startup_hint_type", "zh-CN", "提示内容");
        addLocalizedString("startup_hint_type", "zh-TW", "提示內容");
        addLocalizedString("startup_hint_type", "en", "Hint Content");

        addLocalizedString("startup_hint_type_custom", "zh-CN", "自定义");
        addLocalizedString("startup_hint_type_custom", "zh-TW", "自定義");
        addLocalizedString("startup_hint_type_custom", "en", "Custom");

        addLocalizedString("startup_hint_type_hitokoto", "zh-CN", "一言");
        addLocalizedString("startup_hint_type_hitokoto", "zh-TW", "一言");
        addLocalizedString("startup_hint_type_hitokoto", "en", "Hitokoto");

        addLocalizedString("startup_hint_custom_text", "zh-CN", "自定义文字");
        addLocalizedString("startup_hint_custom_text", "zh-TW", "自定義文字");
        addLocalizedString("startup_hint_custom_text", "en", "Custom Text");

        addLocalizedString("startup_hint_custom_text_hint", "zh-CN", "请输入想要显示的文字");
        addLocalizedString("startup_hint_custom_text_hint", "zh-TW", "請輸入想要顯示的文字");
        addLocalizedString("startup_hint_custom_text_hint", "en", "Enter text to be displayed");

        addLocalizedString("startup_hint_hitokoto_api", "zh-CN", "一言API地址");
        addLocalizedString("startup_hint_hitokoto_api", "zh-TW", "一言API地址");
        addLocalizedString("startup_hint_hitokoto_api", "en", "Hitokoto API URL");

        addLocalizedString("startup_hint_hitokoto_api_hint", "zh-CN", "请输入一言API地址");
        addLocalizedString("startup_hint_hitokoto_api_hint", "zh-TW", "請輸入一言API地址");
        addLocalizedString("startup_hint_hitokoto_api_hint", "en", "Enter Hitokoto API URL");

        addLocalizedString("startup_hint_hitokoto_type", "zh-CN", "一言类型");
        addLocalizedString("startup_hint_hitokoto_type", "zh-TW", "一言類型");
        addLocalizedString("startup_hint_hitokoto_type", "en", "Hitokoto Type");

        addLocalizedString("startup_hint_hitokoto_type_anime", "zh-CN", "动画");
        addLocalizedString("startup_hint_hitokoto_type_anime", "zh-TW", "動畫");
        addLocalizedString("startup_hint_hitokoto_type_anime", "en", "Anime");

        addLocalizedString("startup_hint_hitokoto_type_comic", "zh-CN", "漫画");
        addLocalizedString("startup_hint_hitokoto_type_comic", "zh-TW", "漫畫");
        addLocalizedString("startup_hint_hitokoto_type_comic", "en", "Comic");

        addLocalizedString("startup_hint_hitokoto_type_game", "zh-CN", "游戏");
        addLocalizedString("startup_hint_hitokoto_type_game", "zh-TW", "遊戲");
        addLocalizedString("startup_hint_hitokoto_type_game", "en", "Game");

        addLocalizedString("startup_hint_hitokoto_type_literature", "zh-CN", "文学");
        addLocalizedString("startup_hint_hitokoto_type_literature", "zh-TW", "文學");
        addLocalizedString("startup_hint_hitokoto_type_literature", "en", "Literature");

        addLocalizedString("startup_hint_hitokoto_type_original", "zh-CN", "原创");
        addLocalizedString("startup_hint_hitokoto_type_original", "zh-TW", "原創");
        addLocalizedString("startup_hint_hitokoto_type_original", "en", "Original");

        addLocalizedString("startup_hint_hitokoto_type_internet", "zh-CN", "网络");
        addLocalizedString("startup_hint_hitokoto_type_internet", "zh-TW", "網絡");
        addLocalizedString("startup_hint_hitokoto_type_internet", "en", "Internet");

        addLocalizedString("startup_hint_hitokoto_type_other", "zh-CN", "其他");
        addLocalizedString("startup_hint_hitokoto_type_other", "zh-TW", "其他");
        addLocalizedString("startup_hint_hitokoto_type_other", "en", "Other");

        addLocalizedString("startup_hint_hitokoto_type_movie", "zh-CN", "影视");
        addLocalizedString("startup_hint_hitokoto_type_movie", "zh-TW", "影視");
        addLocalizedString("startup_hint_hitokoto_type_movie", "en", "Movie");

        addLocalizedString("startup_hint_hitokoto_type_poetry", "zh-CN", "诗词");
        addLocalizedString("startup_hint_hitokoto_type_poetry", "zh-TW", "詩詞");
        addLocalizedString("startup_hint_hitokoto_type_poetry", "en", "Poetry");

        addLocalizedString("startup_hint_hitokoto_type_philosophy", "zh-CN", "哲学");
        addLocalizedString("startup_hint_hitokoto_type_philosophy", "zh-TW", "哲學");
        addLocalizedString("startup_hint_hitokoto_type_philosophy", "en", "Philosophy");

        addLocalizedString("startup_hint_hitokoto_length_title", "zh-CN", "句子长度设置");
        addLocalizedString("startup_hint_hitokoto_length_title", "zh-TW", "句子長度設置");
        addLocalizedString("startup_hint_hitokoto_length_title", "en", "Sentence Length Settings");

        addLocalizedString("startup_hint_hitokoto_min_length", "zh-CN", "最小长度");
        addLocalizedString("startup_hint_hitokoto_min_length", "zh-TW", "最小長度");
        addLocalizedString("startup_hint_hitokoto_min_length", "en", "Minimum Length");

        addLocalizedString("startup_hint_hitokoto_max_length", "zh-CN", "最大长度");
        addLocalizedString("startup_hint_hitokoto_max_length", "zh-TW", "最大長度");
        addLocalizedString("startup_hint_hitokoto_max_length", "en", "Maximum Length");

        addLocalizedString("startup_hint_hitokoto_length_hint", "zh-CN", "设置返回句子的字符长度范围");
        addLocalizedString("startup_hint_hitokoto_length_hint", "zh-TW", "設置返回句子的字符長度範圍");
        addLocalizedString(
                "startup_hint_hitokoto_length_hint",
                "en",
                "Set the character length range of returned sentences");

        addLocalizedString("startup_hint_hitokoto_select_hint", "zh-CN", "可多选，选择喜欢的句子类型");
        addLocalizedString("startup_hint_hitokoto_select_hint", "zh-TW", "可多選，選擇喜歡的句子類型");
        addLocalizedString(
                "startup_hint_hitokoto_select_hint",
                "en",
                "Multiple selections allowed, choose favorite sentence types");

        addLocalizedString("version_selector_title", "zh-CN", "选择Via版本");
        addLocalizedString("version_selector_title", "zh-TW", "選擇Via版本");
        addLocalizedString("version_selector_title", "en", "Select Via Version");

        addLocalizedString("version_selector_subtitle", "zh-CN", "选择您正在使用的Via版本");
        addLocalizedString("version_selector_subtitle", "zh-TW", "選擇您正在使用的Via版本");
        addLocalizedString(
                "version_selector_subtitle", "en", "Select the version of Via you are using");

        addLocalizedString("version_selector_current", "zh-CN", "当前版本：%s");
        addLocalizedString("version_selector_current", "zh-TW", "當前版本：%s");
        addLocalizedString("version_selector_current", "en", "Current Version: %s");

        addLocalizedString("version_selector_recommended", "zh-CN", "推荐版本");
        addLocalizedString("version_selector_recommended", "zh-TW", "推薦版本");
        addLocalizedString("version_selector_recommended", "en", "Recommended Version");

        addLocalizedString("version_selector_select", "zh-CN", "选择版本");
        addLocalizedString("version_selector_select", "zh-TW", "選擇版本");
        addLocalizedString("version_selector_select", "en", "Select Version");

        addLocalizedString("version_selector_hint", "zh-CN", "选择模块要使用的Via版本");
        addLocalizedString("version_selector_hint", "zh-TW", "選擇模組要使用的Via版本");
        addLocalizedString(
                "version_selector_hint", "en", "Select the Via version for the module to use");

        addLocalizedString("version_selector_dialog_title", "zh-CN", "Via版本选择");
        addLocalizedString("version_selector_dialog_title", "zh-TW", "Via版本選擇");
        addLocalizedString("version_selector_dialog_title", "en", "Via Version Selection");

        addLocalizedString(
                "version_selector_dialog_message", "zh-CN", "当前Via版本：%s\n\n请选择模块要使用的版本：");
        addLocalizedString(
                "version_selector_dialog_message", "zh-TW", "當前Via版本：%s\n\n請選擇模組要使用的版本：");
        addLocalizedString(
                "version_selector_dialog_message",
                "en",
                "Current Via version: %s\n\nPlease select the version for the module to use:");

        addLocalizedString("version_selector_version_702000", "zh-CN", "Via 7.2.1");
        addLocalizedString("version_selector_version_702000", "zh-TW", "Via 7.2.1");
        addLocalizedString("version_selector_version_702000", "en", "Via 7.2.1");

        addLocalizedString("version_selector_version_701000", "zh-CN", "Via 7.1.0");
        addLocalizedString("version_selector_version_701000", "zh-TW", "Via 7.1.0");
        addLocalizedString("version_selector_version_701000", "en", "Via 7.1.0");

        addLocalizedString("version_selector_version_700000", "zh-CN", "Via 7.0.0");
        addLocalizedString("version_selector_version_700000", "zh-TW", "Via 7.0.0");
        addLocalizedString("version_selector_version_700000", "en", "Via 7.0.0");

        addLocalizedString("version_selector_version_609000", "zh-CN", "Via 6.9.0");
        addLocalizedString("version_selector_version_609000", "zh-TW", "Via 6.9.0");
        addLocalizedString("version_selector_version_609000", "en", "Via 6.9.0");

        addLocalizedString("version_selector_version_608000", "zh-CN", "Via 6.8.0");
        addLocalizedString("version_selector_version_608000", "zh-TW", "Via 6.8.0");
        addLocalizedString("version_selector_version_608000", "en", "Via 6.8.0");

        addLocalizedString("version_selector_version_607000", "zh-CN", "Via 6.7.1");
        addLocalizedString("version_selector_version_607000", "zh-TW", "Via 6.7.1");
        addLocalizedString("version_selector_version_607000", "en", "Via 6.7.1");

        addLocalizedString("version_selector_version_606000", "zh-CN", "Via 6.6.0");
        addLocalizedString("version_selector_version_606000", "zh-TW", "Via 6.6.0");
        addLocalizedString("version_selector_version_606000", "en", "Via 6.6.0");

        addLocalizedString("version_selector_cancel_hint", "zh-CN", "只有选择正确的Via版本，模块才能继续运行");
        addLocalizedString("version_selector_cancel_hint", "zh-TW", "只有選擇正確的Via版本，模組才能繼續運行");
        addLocalizedString(
                "version_selector_cancel_hint",
                "en",
                "Only by selecting the correct Via version can the module continue to run");

        addLocalizedString("version_dialog_title", "zh-CN", "BetterVia 作用版本选择");
        addLocalizedString("version_dialog_title", "zh-TW", "BetterVia 作用版本選擇");
        addLocalizedString("version_dialog_title", "en", "BetterVia Target Version Selection");

        addLocalizedString(
                "version_dialog_body",
                "zh-CN",
                "请选择您正在使用的 Via 版本\n注意，如果模块作用版本选择错误，模块可能不能正常运行\n当前检测到您的 Via 版本为：%s");
        addLocalizedString(
                "version_dialog_body",
                "zh-TW",
                "請選擇您正在使用的 Via 版本\n注意，如果模組作用版本選擇錯誤，模組可能不能正常運行\n當前檢測到您的 Via 版本為：%s");
        addLocalizedString(
                "version_dialog_body",
                "en",
                "Please select the Via version you are using\n"
                    + "Note: if the module's target version is incorrectly selected, the module may"
                    + " not work properly\n"
                    + "Currently detected Via version: %s");

        addLocalizedString("version_dialog_choose", "zh-CN", "选择");
        addLocalizedString("version_dialog_choose", "zh-TW", "選擇");
        addLocalizedString("version_dialog_choose", "en", "Choose");

        addLocalizedString("version_confirm_title", "zh-CN", "确认选择");
        addLocalizedString("version_confirm_title", "zh-TW", "確認選擇");
        addLocalizedString("version_confirm_title", "en", "Confirm Selection");

        addLocalizedString("version_confirm_message", "zh-CN", "确定将模块作用版本设置为 %s 吗？");
        addLocalizedString("version_confirm_message", "zh-TW", "確定將模組作用版本設定為 %s 嗎？");
        addLocalizedString(
                "version_confirm_message", "en", "Set the module's target version to %s?");

        addLocalizedString(
                "version_confirm_warning", "zh-CN", "警告：所选版本与当前检测到的 Via 版本不一致，模块可能无法正常运行。");
        addLocalizedString(
                "version_confirm_warning", "zh-TW", "警告：所選版本與當前檢測到的 Via 版本不一致，模組可能無法正常運行。");
        addLocalizedString(
                "version_confirm_warning",
                "en",
                "Warning: the selected version does not match the currently detected Via version;"
                    + " the module may not work properly.");

        addLocalizedString("cancel", "zh-CN", "取消");
        addLocalizedString("cancel", "zh-TW", "取消");
        addLocalizedString("cancel", "en", "Cancel");

        addLocalizedString("version_via_updated", "zh-CN", "Via已更新");
        addLocalizedString("version_via_updated", "zh-TW", "Via已更新");
        addLocalizedString("version_via_updated", "en", "Via Updated");

        addLocalizedString("version_selector_update_hint", "zh-CN", "检测到Via已更新，请重新选择模块版本以保持兼容性");
        addLocalizedString("version_selector_update_hint", "zh-TW", "檢測到Via已更新，請重新選擇模組版本以保持兼容性");
        addLocalizedString(
                "version_selector_update_hint",
                "en",
                "Via has been updated, please reselect the module version for compatibility");

        addLocalizedString("startup_restart_hint", "zh-CN", "设置已保存，即将重启Via以生效");
        addLocalizedString("startup_restart_hint", "zh-TW", "設置已保存，即將重啟Via以生效");
        addLocalizedString(
                "startup_restart_hint", "en", "Settings saved, restarting Via to apply changes");

        addLocalizedString("version_unsupported_warning_title", "zh-CN", "版本兼容性警告");
        addLocalizedString("version_unsupported_warning_title", "zh-TW", "版本相容性警告");
        addLocalizedString(
                "version_unsupported_warning_title", "en", "Version Compatibility Warning");

        addLocalizedString(
                "version_unsupported_warning_message",
                "zh-CN",
                "您所使用的Via版本疑似不在模块支持范围内，建议您切换Via版本至模块支持版本。错误版本可能会导致Via闪退和模块失效，请谨慎选择。");
        addLocalizedString(
                "version_unsupported_warning_message",
                "zh-TW",
                "您所使用的Via版本疑似不在模組支持範圍內，建議您切換Via版本至模組支持版本。錯誤版本可能會導致Via閃退和模組失效，請謹慎選擇。");
        addLocalizedString(
                "version_unsupported_warning_message",
                "en",
                "The Via version you are using appears to be outside the module's supported range."
                    + " It is recommended to switch to a supported Via version. Incorrect versions"
                    + " may cause Via crashes and module failures. Please choose carefully.");

        addLocalizedString("version_unsupported_warning_icon", "zh-CN", "⚠");
        addLocalizedString("version_unsupported_warning_icon", "zh-TW", "⚠");
        addLocalizedString("version_unsupported_warning_icon", "en", "⚠");

        addLocalizedString("announcement_dialog_default_positive", "zh-CN", "确定");
        addLocalizedString("announcement_dialog_default_positive", "zh-TW", "確定");
        addLocalizedString("announcement_dialog_default_positive", "en", "OK");

        addLocalizedString("announcement_dialog_default_negative", "zh-CN", "取消");
        addLocalizedString("announcement_dialog_default_negative", "zh-TW", "取消");
        addLocalizedString("announcement_dialog_default_negative", "en", "Cancel");

        addLocalizedString("announcement_checkbox_default_text", "zh-CN", "不再显示此公告");
        addLocalizedString("announcement_checkbox_default_text", "zh-TW", "不再顯示此公告");
        addLocalizedString(
                "announcement_checkbox_default_text", "en", "Don't show this announcement again");

        addLocalizedString("announcement_share", "zh-CN", "分享");
        addLocalizedString("announcement_share", "zh-TW", "分享");
        addLocalizedString("announcement_share", "en", "Share");

        addLocalizedString("announcement_open_via", "zh-CN", "打开主页");
        addLocalizedString("announcement_open_via", "zh-TW", "打開主頁");
        addLocalizedString("announcement_open_via", "en", "Open Home");

        addLocalizedString("announcement_exit_via", "zh-CN", "退出");
        addLocalizedString("announcement_exit_via", "zh-TW", "退出");
        addLocalizedString("announcement_exit_via", "en", "Exit");

        addLocalizedString("announcement_open_link", "zh-CN", "打开链接");
        addLocalizedString("announcement_open_link", "zh-TW", "打開鏈接");
        addLocalizedString("announcement_open_link", "en", "Open Link");

        addLocalizedString("celebration_stars_label", "zh-CN", "GitHub Stars");
        addLocalizedString("celebration_stars_label", "zh-TW", "GitHub Stars");
        addLocalizedString("celebration_stars_label", "en", "GitHub Stars");

        addLocalizedString("online_preview_error_title", "zh-CN", "加载失败");
        addLocalizedString("online_preview_error_title", "zh-TW", "加載失敗");
        addLocalizedString("online_preview_error_title", "en", "Load Failed");
        addLocalizedString("online_preview_retry_hint", "zh-CN", "点击右上角刷新按钮重新加载");
        addLocalizedString("online_preview_retry_hint", "zh-TW", "點擊右上角刷新按鈕重新加載");
        addLocalizedString("online_preview_retry_hint", "en", "Tap the refresh button to retry");

        addLocalizedString("homepage_bg_pick_title", "zh-CN", "选择背景图");
        addLocalizedString("homepage_bg_pick_title", "zh-TW", "選擇背景圖");
        addLocalizedString("homepage_bg_pick_title", "en", "Choose background image");

        addLocalizedString("error_load_failed", "zh-CN", "加载失败");
        addLocalizedString("error_load_failed", "zh-TW", "加載失敗");
        addLocalizedString("error_load_failed", "en", "Load failed");

        addLocalizedString("share_no_download_link", "zh-CN", "无法获取下载链接");
        addLocalizedString("share_no_download_link", "zh-TW", "無法取得下載連結");
        addLocalizedString("share_no_download_link", "en", "Download link unavailable");

        addLocalizedString("share_downloading", "zh-CN", "正在分享下载链接");
        addLocalizedString("share_downloading", "zh-TW", "正在分享下載連結");
        addLocalizedString("share_downloading", "en", "Sharing download link");

        addLocalizedString("share_chooser_title", "zh-CN", "分享下载链接");
        addLocalizedString("share_chooser_title", "zh-TW", "分享下載連結");
        addLocalizedString("share_chooser_title", "en", "Share download link");

        addLocalizedString("play_failed", "zh-CN", "播放失败");
        addLocalizedString("play_failed", "zh-TW", "播放失敗");
        addLocalizedString("play_failed", "en", "Playback failed");

        addLocalizedString("save_failed", "zh-CN", "保存失败");
        addLocalizedString("save_failed", "zh-TW", "儲存失敗");
        addLocalizedString("save_failed", "en", "Save failed");

        addLocalizedString("announcement_default_title", "zh-CN", "公告内容");
        addLocalizedString("announcement_default_title", "zh-TW", "公告內容");
        addLocalizedString("announcement_default_title", "en", "Announcement");

        addLocalizedString("online_preview_remote_file", "zh-CN", "远程文件");
        addLocalizedString("online_preview_remote_file", "zh-TW", "遠端檔案");
        addLocalizedString("online_preview_remote_file", "en", "Remote file");
    }

    private void addLocalizedString(String key, String locale, String value) {
        Map<String, String> localeMap = localizedStrings.get(key);
        if (localeMap == null) {
            localeMap = new HashMap<String, String>();
            localizedStrings.put(key, localeMap);
        }
        localeMap.put(locale, value);
    }

    public String get(Context ctx, String key) {
        String locale = getLocaleCode(ctx);

        Map<String, String> localeMap = localizedStrings.get(key);
        if (localeMap == null) {
            return "";
        }

        String result = localeMap.get(locale);
        if (result == null) {
            result = localeMap.get("zh-CN");
            if (result == null) {
                for (String value : localeMap.values()) {
                    if (value != null) {
                        return value;
                    }
                }
                return "";
            }
        }

        return result;
    }

    private String getLocaleCode(Context ctx) {
        Locale loc = getUserLocale(ctx);
        String lang = loc.getLanguage();
        String country = loc.getCountry();

        if ("zh".equals(lang)) {
            return "CN".equals(country) ? "zh-CN" : "zh-TW";
        }
        return "en";
    }

    private Locale getUserLocale(Context ctx) {
        try {
            String saved = PrefsUtils.getSavedLanguage(ctx);
            if ("auto".equals(saved)) {
                Locale locale;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    locale = ctx.getResources().getConfiguration().getLocales().get(0);
                } else {
                    locale = ctx.getResources().getConfiguration().locale;
                }
                return locale;
            } else if ("zh-CN".equals(saved)) {
                return Locale.SIMPLIFIED_CHINESE;
            } else if ("zh-TW".equals(saved)) {
                return Locale.TRADITIONAL_CHINESE;
            } else if ("en".equals(saved)) {
                return Locale.ENGLISH;
            }
            return Locale.getDefault();
        } catch (Exception e) {
            return Locale.getDefault();
        }
    }
}
