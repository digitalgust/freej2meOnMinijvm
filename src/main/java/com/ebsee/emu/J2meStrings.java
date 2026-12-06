package com.ebsee.emu;

import org.mini.apploader.AppLoader;
import org.mini.gui.GLanguage;
import org.mini.layout.loader.UITemplate;

import java.util.HashMap;
import java.util.Map;

/** Text owned by the emulator; all other miniJVM languages fall back to English. */
final class J2meStrings {
    private static final Map<String, String[]> TEXT = new HashMap<String, String[]>();
    static {
        add("app_title", "J2ME app selection", "J2ME 应用选择", "J2ME 應用選擇");
        add("previous", "◀ Previous", "◀ 上一页", "◀ 上一頁");
        add("next", "Next ▶", "下一页 ▶", "下一頁 ▶");
        add("delete_app_button", "Delete app", "删除应用", "刪除應用");
        add("refresh", "Refresh", "刷新", "重新整理");
        add("select_app_first", "Select an app to delete first.", "请先选择要删除的应用。", "請先選擇要刪除的應用程式。");
        add("update_found", "A new version is available: ", "发现新版本 ", "發現新版本 ");
        add("update_current", " (current: ", "（当前 ", "（目前 ");
        add("update_confirm", "). Download and install it?", "），是否下载并安装？", "），是否下載並安裝？");
        add("update_installed", "Update installed. Close and restart the app.", "新版本已安装，请关闭并重新启动应用。", "新版本已安裝，請關閉並重新啟動應用程式。");
        add("update_failed", "Download or installation failed: ", "下载或安装失败：", "下載或安裝失敗：");
        add("user_title", "Account", "用户中心", "使用者中心");
        add("user_opening", "Opening account page…", "正在打开账号页面……", "正在開啟帳號頁面……");
        add("retry", "Retry", "重试", "重試");
        add("user_no_policy", "Account service is not configured. Check the MiniPack channel settings.", "未配置账号服务地址，请检查 MiniPack 渠道配置。", "尚未設定帳號服務位址，請檢查 MiniPack 渠道設定。");
        add("user_loading", "Getting account service address. Tap Retry if the connection fails.", "正在获取账号服务地址；如果连接失败，请点击重试。", "正在取得帳號服務位址；如果連線失敗，請點選重試。");
        add("user_policy_failed", "Could not get account service address: ", "获取账号服务地址失败：", "取得帳號服務位址失敗：");
        add("user_incomplete", "Account service returned incomplete addresses. Please retry.", "账号服务返回的地址不完整，请重试。", "帳號服務傳回的位址不完整，請重試。");
        add("user_init_failed", "Could not initialize the account page. Reopen the app.", "账号页面初始化失败，请重新打开应用。", "帳號頁面初始化失敗，請重新開啟應用程式。");
        add("user_load_failed", "Could not open the account page.", "账号页面加载失败。", "帳號頁面載入失敗。");
        add("skin_title", "Control appearance", "按键外观", "按鍵外觀");
        add("skin_intro", "Buy each skin separately in the account shop.", "各款外观需在用户中心的商店分别购买。", "各款外觀需在使用者中心的商店分別購買。");
        add("skin_default_button", "Use default appearance", "使用默认外观", "使用預設外觀");
        add("skin_name_retro", "Retro Metal", "复古金属", "復古金屬");
        add("skin_name_amber", "Amber Classic", "琥珀经典", "琥珀經典");
        add("skin_name_jade", "Jade Arcade", "翡翠街机", "翡翠街機");
        add("skin_account_button", "Account / Shop", "用户中心 / 商店", "使用者中心 / 商店");
        add("skin_init_failed", "Could not open appearance settings. Reopen the app.", "无法打开外观设置，请重新打开应用。", "無法開啟外觀設定，請重新開啟應用程式。");
        add("skin_load_failed", "Could not open appearance settings.", "无法打开外观设置。", "無法開啟外觀設定。");
        add("skin_default_active", "Default appearance applied.", "已使用默认外观。", "已使用預設外觀。");
        add("skin_resource_missing", "Skin resources are unavailable. Reinstall the app.", "皮肤资源不可用，请重新安装应用。", "外觀資源無法使用，請重新安裝應用程式。");
        add("skin_login_first", "Sign in and purchase this skin in the account shop first.", "请先在用户中心登录并购买这款外观。", "請先在使用者中心登入並購買這款外觀。");
        add("skin_service_not_ready", "Account service is not ready. Open the account page first.", "账号服务尚未就绪，请先打开用户中心。", "帳號服務尚未就緒，請先開啟使用者中心。");
        add("skin_not_purchased", "Not purchased yet. Buy this skin in the account shop.", "尚未购买，请到用户中心的商店购买这款外观。", "尚未購買，請至使用者中心的商店購買這款外觀。");
        add("skin_verify_failed", "Could not check purchases. Check your connection or sign in again.", "购买记录查询失败，请检查网络或重新登录后重试。", "購買紀錄查詢失敗，請檢查網路或重新登入後重試。");
        add("skin_checking", "Checking purchases…", "正在查询购买记录……", "正在查詢購買紀錄……");
        add("skin_retry", "Could not check purchases. Please retry later.", "购买记录查询失败，请稍后重试。", "購買紀錄查詢失敗，請稍後重試。");
        add("skin_active", "Appearance applied: ", "已使用外观：", "已使用外觀：");
        add("shared_title", "Import shared MIDlets", "导入共享游戏", "匯入共享遊戲");
        add("import", "Import", "导入", "匯入");
        add("imported", "Imported: ", "已导入：", "已匯入：");
        add("import_failed", "Import failed: ", "导入失败：", "匯入失敗：");
        add("shared_missing", "Shared MIDlet is no longer available: ", "共享文件已不可用：", "共享檔案已不可用：");
        add("delete_failed", "Delete failed: ", "删除失败：", "刪除失敗：");
        add("delete_shared_confirm", "Delete shared file?", "删除共享文件？", "刪除共享檔案？");
        add("delete", "Delete", "删除", "刪除");
        add("cancel", "Cancel", "取消", "取消");
        add("input_text", "Input text:", "输入文字：", "輸入文字：");
        add("input_ok", "OK (F1)", "确定 (F1)", "確定 (F1)");
        add("input_cancel", "Cancel (F2)", "取消 (F2)", "取消 (F2)");
        add("choose_jar", "Select J2ME JAR", "选择 J2ME JAR", "選擇 J2ME JAR");
        add("file_changed", "The app file changed. Refresh the list and try again.", "应用文件已改变，请刷新列表后重试。", "應用程式檔案已變更，請重新整理列表後重試。");
        add("rms_outside", "The RMS path is outside the app directory. Deletion stopped.", "RMS 路径超出应用目录，已停止删除。", "RMS 路徑超出應用程式目錄，已停止刪除。");
        add("delete_confirm_start", "Delete ", "确定删除 ", "確定刪除 ");
        add("delete_confirm_end", "?\nAll RMS saves will also be deleted permanently.\nRMS: ", "？\n将同时删除全部 RMS 存档，无法恢复。\nRMS：", "？\n將同時刪除全部 RMS 存檔，無法還原。\nRMS：");
        add("delete_title", "Delete app", "删除应用", "刪除應用程式");
        add("close_app_first", "Close this app in the emulator before deleting it.", "请先关闭这个应用的模拟器窗口，再删除。", "請先關閉此應用程式的模擬器視窗，再進行刪除。");
        add("delete_jar_failed", "Could not delete the JAR file.", "无法删除 JAR 文件。", "無法刪除 JAR 檔案。");
        add("delete_incomplete_suffix", "\nDeletion may be incomplete. Check and retry.", "\n删除可能尚未完成，请检查后重试。", "\n刪除可能尚未完成，請檢查後重試。");
        add("delete_incomplete", "Deletion incomplete", "删除未完成", "刪除未完成");
        add("rms_link", "The RMS path contains an external link. Deletion stopped.", "RMS 路径包含外部链接，已停止删除。", "RMS 路徑包含外部連結，已停止刪除。");
        add("rms_unreadable", "Could not read the RMS directory.", "无法读取 RMS 目录。", "無法讀取 RMS 目錄。");
        add("rms_delete_failed", "Could not delete RMS: ", "无法删除 RMS：", "無法刪除 RMS：");
    }

    private static void add(String key, String en, String zh, String tw) {
        TEXT.put(key, new String[]{en, zh, tw});
    }

    static int normalize(int language) {
        return language == GLanguage.ID_CHN || language == GLanguage.ID_CHT ? language : GLanguage.ID_ENG;
    }

    static int language() { return normalize(AppLoader.getDefaultLang()); }
    static String languageCode() { return GLanguage.getLangCode(language()); }

    static String text(String key) { return text(key, language()); }

    static String text(String key, int language) {
        String[] values = TEXT.get(key);
        return values == null ? key : values[normalize(language)];
    }

    static String xml(String source) {
        UITemplate template = new UITemplate(source);
        int language = language();
        for (String key : template.getVariable()) template.setVar(key, text(key, language));
        return template.parse();
    }
}
