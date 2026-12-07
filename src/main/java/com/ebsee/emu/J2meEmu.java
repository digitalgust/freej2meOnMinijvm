package com.ebsee.emu;

import org.mini.apploader.GApplication;
import org.mini.apploader.AppLoader;
import org.mini.glfm.Glfm;
import org.mini.gui.*;
import org.mini.gui.style.GStyle;
import org.mini.gui.callback.GCallBack;
import org.mini.gui.callback.GDesktop;
import org.mini.gui.event.GSizeChangeListener;
import org.mini.layout.XContainer;
import org.mini.layout.XEventHandler;
import org.mini.layout.XObject;
import org.mini.layout.loader.XuiAppHolder;
import org.mini.layout.loader.XuiLoader;
import org.mini.layout.loader.XmlExtAssist;
import org.mini.layout.guilib.HttpRequestReply;
import org.mini.http.MiniHttpClient;
import org.mini.json.JsonParser;
import org.recompile.freej2me.FreeJ2ME;
import org.recompile.mobile.Mobile;
import org.recompile.mobile.MobilePlatform;
import org.minijvm.md2xmlui.MdConfig;
import org.minijvm.md2xmlui.browser.MdBrowser;
import org.minijvm.md2xmlui.browser.MdBrowserListener;
import org.minijvm.md2xmlui.browser.DownloadTask;
import org.minijvm.md2xmlui.browser.DownloadManager;
import javax.sound.midi.MidiSystem;

import java.io.File;
import java.io.FileFilter;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URLEncoder;
import java.util.Properties;
import java.util.ArrayList;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class J2meEmu extends GApplication implements XuiAppHolder {


    static J2meEmu mainApp;
    EmuForm gform;
    XuiLoader xuiLoader;
    private MdBrowser browser;
    private GFrame browserFrame;
    private GFrame userFrame;
    private GFrame sharedMidletsFrame;
    private int skinRequestSequence;
    private GStyle defaultStyle;
    private int uiLanguage = -1;
    private float browserScreenWidth, browserScreenHeight;
    private static final String BROWSER_HOME = "https://p.ysbit.cn/static/webj2me.html";
    static String[] midlets = {"pipes-game.jar"};

    public static J2meEmu getInstance() {
        return mainApp;
    }

    public J2meEmu() {
        mainApp = this;
    }

    @Override
    public void onInit() {
        defaultStyle = GToolkit.getStyle();
        ControlSkin selectedSkin = ControlSkin.selected(this);
        if (selectedSkin != null) GToolkit.setStyle(selectedSkin.style);
        uiLanguage = J2meStrings.language();
        GLanguage.setCurLang(uiLanguage);
        MobilePlatform.setInputTextProvider(J2meStrings::text);
        Glfm.glfmSetSupportedInterfaceOrientation(GCallBack.getInstance().getDisplay(), Glfm.GLFMInterfaceOrientationPortrait);
        Glfm.glfmSetDisplayChrome(GCallBack.getInstance().getDisplay(), Glfm.GLFMUserInterfaceChromeFullscreen);
        gform = new EmuForm(this);
        gform.setActiveListener(focused -> {
            if (focused) {
                GDesktop.addCmd(() -> showSharedMidlets());
                GForm.flush();
            }
        });
        gform.addButtons();
        checkMidletHome();//检测midlet home目录在不在，不在就创建一个
        copyFiles();
        openAppSelectFrame();
        gform.setSizeChangeListener(new GSizeChangeListener() {
            @Override
            public void onSizeChange(int i, int i1) {
                gform.removeAllButtons();
                gform.addButtons();
                GObject frame = gform.getCurFrame();
                if (frame != null && frame != browserFrame) {
                    float top = "J2ME_APP_SELECT_FRAME".equals(frame.getName())
                            ? gform.appSelectTop(frame.getH()) : 30;
                    frame.setLocation((gform.getW() - frame.getW()) * .5f, top);
                }
                resizeBrowser(gform.getW(), gform.getH());
                resizeUserPage();
                resizeSkinSettings();
            }
        });
        gform.addChildrenListener(gform);
        openBrowser();
        GDesktop.addCmd(() -> showSharedMidlets());
        GForm.flush();
    }

    void openBrowser() {
        if (browserFrame != null && browserFrame.getParent() != null) {
            resizeBrowser(gform.getW(), gform.getH());
            GToolkit.showFrame(browserFrame, browserFrame.getLocationLeft(), browserFrame.getLocationTop());
            gform.flushNow();
            return;
        }
        MdConfig config = MdConfig.fromApplication(this);
        config.setThreeLanguageFallback(true);
        config.setDownloadDirectory(new File(getMidlletHome()));
        if (config.getApiKey().length() == 0) {
            File keyFile = new File(getSaveRoot(), "webclaw.key");
            if (keyFile.isFile()) {
                Properties settings = new Properties();
                try (FileInputStream input = new FileInputStream(keyFile)) {
                    settings.load(input);
                    config.setApiKey(settings.getProperty("webclaw.key", ""));
                } catch (IOException e) {
                    System.err.println("Unable to read local Reader key configuration.");
                }
            }
        }
        if (config.getApiKey().length() == 0) {
            try (InputStream input = getClass().getResourceAsStream("/reader-auth.properties")) {
                if (input != null) {
                    Properties settings = new Properties();
                    settings.load(input);
                    config.setApiKey(settings.getProperty("webclaw.key", ""));
                }
            } catch (IOException e) {
                System.err.println("Unable to read bundled Reader key configuration.");
            }
        }
        float browserSize = Math.min(gform.getW(), gform.getH()) * .90f;
        browserFrame = MdBrowser.createFrame(this, config, browserSize, browserSize);
        browserScreenWidth = gform.getW();
        browserScreenHeight = gform.getH();
        // MdBrowserFrame.close() 会销毁浏览器；使用隐藏按钮保留当前页面和下载。
        browserFrame.setClosable(false);
        GButton hideBrowser = new GButton(gform, "✖", browserFrame.getW() - 35, 2, 30, 26) {
            @Override
            public boolean paint(long vg) {
                setLocation(browserFrame.getW() - getW() - 5, 2);
                return super.paint(vg);
            }
        };
        hideBrowser.setActionListener(gobj -> {
            browserFrame.setVisible(false);
            gform.resetVirtualInput();
            gform.setCurrent(null);
            for (int i = gform.getElements().size() - 1; i >= 0; i--) {
                GObject child = gform.getElements().get(i);
                if (child instanceof GFrame && child.isVisible()) {
                    gform.setCurrent(child);
                    break;
                }
            }
            gform.flushNow();
        });
        browserFrame.getTitlePanel().add(hideBrowser);
        browser = MdBrowser.getBrowser(browserFrame);
        browser.setListener(new MdBrowserListener() {
            @Override
            public void onDownloadCompleted(MdBrowser browser, DownloadTask task) {
                File file = task.targetFile;
                if (file != null && file.isFile() && file.getName().toLowerCase().endsWith(".jar")) {
                    refreshAppSelect();
                    GObject appSelectFrame = GToolkit.getComponent(gform, "J2ME_APP_SELECT_FRAME");
                    if (appSelectFrame != null) {
                        GToolkit.showFrame(appSelectFrame,
                                appSelectFrame.getLocationLeft(), appSelectFrame.getLocationTop());
                        gform.flushNow();
                    }
                }
            }
        });
        GToolkit.showFrame(browserFrame);
        String home = getJarConfig("webclaw.home");
        browser.open(home == null || home.trim().isEmpty() ? BROWSER_HOME : home.trim());
    }

    private void resizeBrowser(float screenWidth, float screenHeight) {
        if (browserFrame == null || screenWidth <= 0 || screenHeight <= 0) return;
        // 窗口为屏幕短边 90% 的正方形；setSize 会重新布局现有页面。
        float width = Math.min(screenWidth, screenHeight) * .90f;
        float height = width;
        if (browserScreenWidth == screenWidth && browserScreenHeight == screenHeight
                && browserFrame.getW() == width && browserFrame.getH() == height) return;
        browserScreenWidth = screenWidth;
        browserScreenHeight = screenHeight;
        if (browserFrame.getW() != width || browserFrame.getH() != height) {
            browserFrame.setSize(width, height);
        }
        browserFrame.setLocation((screenWidth - width) * .5f, (screenHeight - height) * .5f);
        gform.flushNow();
    }

    void copyFiles() {
        //复制res中的jars到midlethome中
        for (int i = 0; i < midlets.length; i++) {
            if ("true".equals(getProperty("midlet.deleted." + midlets[i], ""))) continue;
            File f = new File(getMidlletHome() + "/" + midlets[i]);
            //每次复制
            //if (!f.exists()) {
            try {
                byte[] data = GToolkit.readFileFromJar("/" + midlets[i]);
                if (data != null) {
                    FileOutputStream fos = new FileOutputStream(f);
                    fos.write(data);
                    fos.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            //}
        }
    }

    public String getRmsRoot() {
        return getSaveRoot() + "/rms";
    }

    public String getMidlletHome() {
        return getSaveRoot() + "/midletapp";
    }

    private void checkMidletHome() {
        String midletHome = getMidlletHome();
        File dir = new File(midletHome);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * 打开 xml 描述的应用选择器（/ui/appselect.xml + J2meScriptLib 脚本函数库），
     * 替代启动时的文件选取框；解析失败回退旧文件选取框
     */
    public void openAppSelectFrame() {
        try {
            XEventHandler eventHandler = new XEventHandler();
            xuiLoader = new XuiLoader(this, eventHandler, new J2meScriptLib());
            xuiLoader.putSetting("appid", "minipack");
            xuiLoader.putSetting("appzone", "0");
            xuiLoader.putSetting("lang", J2meStrings.languageCode());
            XmlExtAssist assist = xuiLoader.getXmlExtAssist();
            // doAction 的守卫要求 actionListener 非 null 才执行 onClinkScript，
            // XML onclick 组件经 XObject 创建时会挂 assist.getEventHandler()，
            // 必须提供非 null 的默认 handler，否则所有 onclick 都不触发
            assist.setEventHandler(eventHandler);
            String xmlStr = GToolkit.readFileFromJarAsString("/ui/appselect.xml", "utf-8");
            XObject xobj = XContainer.parseXml(J2meStrings.xml(xmlStr), assist);
            if (xobj instanceof XContainer) {
                ((XContainer) xobj).build((int) gform.getW(), (int) gform.getH(), null);
            }
            GObject frame = xobj.getGui();
            GToolkit.showFrame(frame, (gform.getW() - frame.getW()) * .5f, gform.appSelectTop(frame.getH()));
            // oninit 在 build 过程中触发，此时 frame 尚未挂到 form，
            // GuiScriptLib 的 setText/setEnable 等找不到组件，挂上后补一次首屏填充
            refreshAppSelect();
        } catch (Exception e) {
            e.printStackTrace();
            openFileChooser();
        }
    }

    /** 账号页面使用 XMLUI 浏览器，和 Markdown 浏览器分别维护页面状态。 */
    void openUserPage() {
        if (xuiLoader != null) xuiLoader.putSetting("lang", J2meStrings.languageCode());
        if (userFrame != null && userFrame.getParent() != null) {
            resizeUserPage();
            GToolkit.showFrame(userFrame, userFrame.getLocationLeft(), userFrame.getLocationTop());
            return;
        }
        if (xuiLoader == null) {
            GForm.addMessage(J2meStrings.text("user_init_failed"));
            return;
        }
        try {
            String xml = GToolkit.readFileFromJarAsString("/ui/user.xml", "utf-8");
            XObject root = XContainer.parseXml(J2meStrings.xml(xml), xuiLoader.getXmlExtAssist());
            if (!(root instanceof XContainer)) throw new IllegalStateException("Invalid user page");
            ((XContainer) root).build((int) gform.getW(), (int) gform.getH(), xuiLoader.getEventHandler());
            userFrame = (GFrame) root.getGui();
            resizeUserPage();
            GToolkit.showFrame(userFrame, userFrame.getLocationLeft(), userFrame.getLocationTop());
            GObject panel = GToolkit.getComponent(gform, "J2ME_USER_PANEL");
            if (panel != null && panel.getInterpreter() != null) {
                panel.getInterpreter().callSub("getPolicy()");
            }
            gform.flushNow();
        } catch (Exception e) {
            e.printStackTrace();
            GForm.addMessage(J2meStrings.text("user_load_failed"));
        }
    }

    private void resizeUserPage() {
        if (userFrame == null || gform.getW() <= 0 || gform.getH() <= 0) return;
        float width = gform.getW() * .9f;
        float height = gform.getH() * .9f;
        if (userFrame.getW() != width || userFrame.getH() != height) userFrame.setSize(width, height);
        userFrame.setLocation((gform.getW() - width) * .5f, (gform.getH() - height) * .5f);
    }

    void openSkinSettings() {
        GObject existing = GToolkit.getComponent(gform, "J2ME_SKIN_FRAME");
        if (existing != null) {
            resizeSkinSettings();
            GToolkit.showFrame(existing, existing.getLocationLeft(), existing.getLocationTop());
            return;
        }
        if (xuiLoader == null) {
            GForm.addMessage(J2meStrings.text("skin_init_failed"));
            return;
        }
        try {
            String xml = GToolkit.readFileFromJarAsString("/ui/skins.xml", "utf-8");
            XObject root = XContainer.parseXml(J2meStrings.xml(xml), xuiLoader.getXmlExtAssist());
            if (!(root instanceof XContainer)) throw new IllegalStateException("Invalid skin settings");
            ((XContainer) root).build((int) gform.getW(), (int) gform.getH(), xuiLoader.getEventHandler());
            GToolkit.showFrame(root.getGui());
        } catch (Exception e) {
            e.printStackTrace();
            GForm.addMessage(J2meStrings.text("skin_load_failed"));
        }
    }

    private void resizeSkinSettings() {
        if (gform == null || gform.getW() <= 0 || gform.getH() <= 0) return;
        GObject frame = GToolkit.getComponent(gform, "J2ME_SKIN_FRAME");
        if (frame == null) return;
        if (frame.getLayout() instanceof XContainer) {
            ((XContainer) frame.getLayout()).reSize((int) gform.getW(), (int) gform.getH());
        }
        frame.setLocation((gform.getW() - frame.getW()) * .5f, (gform.getH() - frame.getH()) * .5f);
    }

    void useDefaultControlSkin() {
        skinRequestSequence++;
        setProperty(ControlSkin.SELECTION_KEY, "");
        GToolkit.setStyle(defaultStyle);
        gform.addButtons();
        GForm.addMessage(J2meStrings.text("skin_default_active"));
    }

    void useControlSkin(final String skinId) {
        // Selecting any skin invalidates an earlier in-flight purchase check.
        final int request = ++skinRequestSequence;
        final ControlSkin skin = ControlSkin.load(skinId);
        if (skin == null) {
            GForm.addMessage(J2meStrings.text("skin_resource_missing"));
            return;
        }
        final String token = getProperty("token");
        final String owner = getProperty("unino");
        if (token.length() == 0 || owner.length() == 0) {
            GForm.addMessage(J2meStrings.text("skin_login_first"));
            return;
        }
        if (owner.equals(getProperty(ControlSkin.ownerKey(skinId)))) {
            applyControlSkin(skinId, owner, skin);
            return;
        }
        String base = getProperty("account_base_url");
        if (base.endsWith("/")) base = base.substring(0, base.length() - 1);
        int slash = base.lastIndexOf('/');
        if (slash <= base.indexOf("://") + 2) {
            GForm.addMessage(J2meStrings.text("skin_service_not_ready"));
            return;
        }
        final String url = base.substring(0, slash) + "/consume/itembuyhis";
        try {
            String post = "appid=minipack&appzone=0&productid=" + URLEncoder.encode(skin.productId, "UTF-8")
                    + "&token=" + URLEncoder.encode(token, "UTF-8");
            MiniHttpClient client = new MiniHttpClient(url, null, new MiniHttpClient.DownloadCompletedHandle() {
                @Override
                public void onCompleted(MiniHttpClient ignored, String requestUrl, byte[] data) {
                    boolean purchased = false;
                    boolean validResponse = false;
                    if (data != null) {
                        try {
                            HttpRequestReply reply = new JsonParser<HttpRequestReply>()
                                    .deserial(new String(data, "UTF-8"), HttpRequestReply.class);
                            if (reply != null && reply.getCode() == 0) {
                                purchased = Integer.parseInt(reply.getReply().trim()) > 0;
                                validResponse = true;
                            }
                        } catch (Exception ignoredError) { }
                    }
                    final boolean hasPurchase = purchased, responseOk = validResponse;
                    GDesktop.addCmd(() -> {
                        if (getState() != AppState.STATE_RUNNING || request != skinRequestSequence || !token.equals(getProperty("token"))
                                || !owner.equals(getProperty("unino"))
                                || GToolkit.getComponent(gform, "J2ME_SKIN_FRAME") == null) return;
                        if (hasPurchase) applyControlSkin(skinId, owner, skin);
                        else if (responseOk) GForm.addMessage(J2meStrings.text("skin_not_purchased"));
                        else GForm.addMessage(J2meStrings.text("skin_verify_failed"));
                    });
                    GForm.flush();
                }
            });
            client.setPostData(post);
            client.setHeader("Content-Type", "application/x-www-form-urlencoded");
            client.start();
            GForm.addMessage(J2meStrings.text("skin_checking"));
        } catch (Exception e) {
            GForm.addMessage(J2meStrings.text("skin_retry"));
        }
    }

    private void applyControlSkin(String skinId, String owner, ControlSkin skin) {
        setProperty(ControlSkin.ownerKey(skinId), owner);
        setProperty(ControlSkin.SELECTION_KEY, skinId);
        GToolkit.setStyle(skin.style);
        gform.addButtons();
        GForm.addMessage(J2meStrings.text("skin_active") + J2meStrings.text(skin.nameKey));
    }

    void refreshAppSelect() {
        GObject tableGui = GToolkit.getComponent(gform, "PAN_APP_SELECT");
        if (tableGui != null && tableGui.getInterpreter() != null) {
            tableGui.getInterpreter().callSub("refreshlist()");
            gform.flushNow();
        }
    }

    static boolean isSharedMidlet(File file) {
        if (!file.isFile() || !file.getName().toLowerCase().endsWith(".jar")) return false;
        try (ZipFile zip = new ZipFile(file)) {
            ZipEntry manifest = zip.getEntry("META-INF/MANIFEST.MF");
            if (manifest == null) return false;
            byte[] data = J2meScriptLib.readEntry(zip, manifest);
            if (data == null) return false;
            Map<String, String> attrs = J2meScriptLib.parseManifestAttrs(new String(data, "UTF-8"));
            String midlet = attrs.get("MIDlet-1");
            if (midlet == null) return false;
            String[] parts = midlet.split(",");
            if (parts.length < 3 || parts[2].trim().length() == 0) return false;
            return zip.getEntry(parts[2].trim().replace('.', '/') + ".class") != null;
        } catch (Exception e) {
            return false;
        }
    }

    static File importSharedMidlet(File source, File directory) throws IOException {
        File target = DownloadManager.uniqueFile(directory, source.getName());
        boolean created = false;
        try {
            if (!target.createNewFile()) throw new IOException("File already exists: " + target);
            created = true;
            try (InputStream in = new FileInputStream(source); FileOutputStream out = new FileOutputStream(target)) {
                byte[] buffer = new byte[8192];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            }
            return target;
        } catch (IOException e) {
            if (created) target.delete();
            throw e;
        }
    }

    void checkSharedMidlets() {
        GDesktop.addCmd(() -> showSharedMidlets());
        GForm.flush();
    }

    private void showSharedMidlets() {
        if (gform == null || (sharedMidletsFrame != null && sharedMidletsFrame.getParent() != null)) return;
        File[] files = new File(AppLoader.getShareDirPath()).listFiles();
        if (files == null) return;
        ArrayList<File> midlets = new ArrayList<File>();
        for (File file : files) if (isSharedMidlet(file)) midlets.add(file);
        if (midlets.isEmpty()) return;
        float width = GCallBack.getInstance().getDeviceWidth() * .8f;
        float height = GCallBack.getInstance().getDeviceHeight() * .6f;
        final GFrame frame = new GFrame(gform, J2meStrings.text("shared_title"), 0, 0, width, height);
        sharedMidletsFrame = frame;
        for (int i = 0; i < midlets.size(); i++) {
            final File source = midlets.get(i);
            float y = i * 50f;
            GLabel label = new GLabel(gform, source.getName(), 8, y + 8, width - 150, 36);
            frame.add(label);
            GButton importButton = new GButton(gform, J2meStrings.text("import"), width - 140, y + 7, 65, 35);
            importButton.setActionListener(button -> {
                if (!isSharedMidlet(source)) {
                    GForm.addMessage(J2meStrings.text("shared_missing") + source.getName());
                    return;
                }
                try {
                    File target = importSharedMidlet(source, new File(getMidlletHome()));
                    refreshAppSelect();
                    GForm.addMessage(J2meStrings.text("imported") + target.getName());
                } catch (IOException e) {
                    GForm.addMessage(J2meStrings.text("import_failed") + source.getName());
                    e.printStackTrace();
                }
            });
            frame.add(importButton);
            GButton delete = new GButton(gform, J2meStrings.text("delete"), width - 70, y + 7, 60, 35);
            delete.setActionListener(button -> {
                GFrame confirm = GToolkit.getConfirmFrame(gform, J2meStrings.text("shared_title"), J2meStrings.text("delete_shared_confirm") + " " + source.getName(),
                        J2meStrings.text("delete"), obj -> {
                            obj.getFrame().close();
                            if (!source.delete()) GForm.addMessage(J2meStrings.text("delete_failed") + source.getName());
                            frame.close();
                            sharedMidletsFrame = null;
                            showSharedMidlets();
                        }, J2meStrings.text("cancel"), null);
                GToolkit.showFrame(confirm);
            });
            frame.add(delete);
        }
        GToolkit.showFrame(frame);
    }

    public void openFileChooser() {

        GFrame chooser = GToolkit.getFileChooser(gform, J2meStrings.text("choose_jar"), getMidlletHome(),
                new FileFilter() {
                    @Override
                    public boolean accept(File file) {
                        return file.getName().endsWith(".jar") || file.isDirectory();
                    }
                },
                GCallBack.getInstance().getDeviceWidth() * .8f, GCallBack.getInstance().getDeviceHeight() * .8f,
                (gobj) -> {
                    String[] args = new String[2];
                    File f = gobj.getAttachment();
                    args[0] = "file:" + f.getAbsolutePath();
                    args[1] = getRmsRoot();
                    main(args);
                    gobj.flushNow();
                },
                gobj -> {
                    //closeApp();
                });
        chooser.setStateChangeListener(frame -> {
            if (frame.isDestroyed()) refreshAppSelect();
        });
        GToolkit.showFrame(chooser);
    }

    @Override
    public void onClose() {
        MobilePlatform.setInputTextProvider(null);
        FreeJ2ME.shutdownAllInstances();
        MidiSystem.shutdownAll();
        if (browser != null) browser.close();
        if (gform != null) gform.resetVirtualInput();
    }

    @Override
    public void onResume() {
        int language = J2meStrings.language();
        boolean languageChanged = uiLanguage != -1 && uiLanguage != language;
        uiLanguage = language;
        GLanguage.setCurLang(language);
        if (xuiLoader != null) xuiLoader.putSetting("lang", J2meStrings.languageCode());
        GDesktop.addCmd(() -> {
            if (languageChanged && gform != null) {
                GObject selector = GToolkit.getComponent(gform, "J2ME_APP_SELECT_FRAME");
                GObject skin = GToolkit.getComponent(gform, "J2ME_SKIN_FRAME");
                if (skin instanceof GFrame) ((GFrame) skin).close();
                if (userFrame != null) { userFrame.close(); userFrame = null; }
                if (sharedMidletsFrame != null) { sharedMidletsFrame.close(); sharedMidletsFrame = null; }
                if (selector instanceof GFrame) { ((GFrame) selector).close(); openAppSelectFrame(); }
                if (browser != null) browser.refreshLanguageOnOpen();
            }
            showSharedMidlets();
        });
        GForm.flush();
    }

    @Override
    public void onPause() {
        if (gform != null) gform.resetVirtualInput();
    }

    public static void main(String args[]) {
        MidiSystem.beginApplication();
        String[] launchArgs = args == null ? new String[0] : args.clone();
        FreeJ2ME.openOrFocus(launchArgs);
    }

    @Override
    public GApplication getApp() {
        return this;
    }

    @Override
    public GContainer getWebView() {
        return userFrame == null ? null : userFrame.getView();
    }
}


