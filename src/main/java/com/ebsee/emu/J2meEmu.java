package com.ebsee.emu;

import org.mini.apploader.GApplication;
import org.mini.apploader.AppLoader;
import org.mini.glfm.Glfm;
import org.mini.gui.*;
import org.mini.gui.callback.GCallBack;
import org.mini.gui.callback.GDesktop;
import org.mini.gui.event.GSizeChangeListener;
import org.mini.layout.XContainer;
import org.mini.layout.XEventHandler;
import org.mini.layout.XObject;
import org.mini.layout.loader.XuiAppHolder;
import org.mini.layout.loader.XuiLoader;
import org.mini.layout.loader.XmlExtAssist;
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
    private GFrame sharedMidletsFrame;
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
        regString("Import shared MIDlets", new String[]{"Import shared MIDlets", "导入共享游戏", "匯入共享遊戲"});
        regString("Import", new String[]{"Import", "导入", "匯入"});
        regString("Imported: ", new String[]{"Imported: ", "已导入：", "已匯入："});
        regString("Import failed: ", new String[]{"Import failed: ", "导入失败：", "匯入失敗："});
        regString("Shared MIDlet is no longer available: ", new String[]{"Shared MIDlet is no longer available: ", "共享文件已不可用：", "共享檔案已不可用："});
        regString("Delete failed: ", new String[]{"Delete failed: ", "删除失败：", "刪除失敗："});
        regString("Delete shared file?", new String[]{"Delete shared file?", "删除共享文件？", "刪除共享檔案？"});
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
                    frame.setLocation((gform.getW() - frame.getW()) * .5f, 30);
                }
                resizeBrowser(gform.getW(), gform.getH());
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
        browser.open(BROWSER_HOME);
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
            XmlExtAssist assist = xuiLoader.getXmlExtAssist();
            // doAction 的守卫要求 actionListener 非 null 才执行 onClinkScript，
            // XML onclick 组件经 XObject 创建时会挂 assist.getEventHandler()，
            // 必须提供非 null 的默认 handler，否则所有 onclick 都不触发
            assist.setEventHandler(eventHandler);
            String xmlStr = GToolkit.readFileFromJarAsString("/ui/appselect.xml", "utf-8");
            XObject xobj = XContainer.parseXml(xmlStr, assist);
            if (xobj instanceof XContainer) {
                ((XContainer) xobj).build((int) gform.getW(), (int) gform.getH(), null);
            }
            GToolkit.showFrame(xobj.getGui(),(gform.getW()-xobj.getGui().getW())/2,10);
            // oninit 在 build 过程中触发，此时 frame 尚未挂到 form，
            // GuiScriptLib 的 setText/setEnable 等找不到组件，挂上后补一次首屏填充
            refreshAppSelect();
        } catch (Exception e) {
            e.printStackTrace();
            openFileChooser();
        }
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

    private void showSharedMidlets() {
        if (gform == null || (sharedMidletsFrame != null && sharedMidletsFrame.getParent() != null)) return;
        File[] files = new File(AppLoader.getShareDirPath()).listFiles();
        if (files == null) return;
        ArrayList<File> midlets = new ArrayList<File>();
        for (File file : files) if (isSharedMidlet(file)) midlets.add(file);
        if (midlets.isEmpty()) return;
        float width = GCallBack.getInstance().getDeviceWidth() * .8f;
        float height = GCallBack.getInstance().getDeviceHeight() * .6f;
        final GFrame frame = new GFrame(gform, getString("Import shared MIDlets"), 0, 0, width, height);
        sharedMidletsFrame = frame;
        for (int i = 0; i < midlets.size(); i++) {
            final File source = midlets.get(i);
            float y = i * 50f;
            GLabel label = new GLabel(gform, source.getName(), 8, y + 8, width - 150, 36);
            frame.add(label);
            GButton importButton = new GButton(gform, getString("Import"), width - 140, y + 7, 65, 35);
            importButton.setActionListener(button -> {
                if (!isSharedMidlet(source)) {
                    GForm.addMessage(getString("Shared MIDlet is no longer available: ") + source.getName());
                    return;
                }
                try {
                    File target = importSharedMidlet(source, new File(getMidlletHome()));
                    refreshAppSelect();
                    GForm.addMessage(getString("Imported: ") + target.getName());
                } catch (IOException e) {
                    GForm.addMessage(getString("Import failed: ") + source.getName());
                    e.printStackTrace();
                }
            });
            frame.add(importButton);
            GButton delete = new GButton(gform, getString("Delete"), width - 70, y + 7, 60, 35);
            delete.setActionListener(button -> {
                GFrame confirm = GToolkit.getConfirmFrame(gform, getString("Import shared MIDlets"), getString("Delete shared file?") + " " + source.getName(),
                        getString("Delete"), obj -> {
                            obj.getFrame().close();
                            if (!source.delete()) GForm.addMessage(getString("Delete failed: ") + source.getName());
                            frame.close();
                            sharedMidletsFrame = null;
                            showSharedMidlets();
                        }, getString("Cancel"), null);
                GToolkit.showFrame(confirm);
            });
            frame.add(delete);
        }
        GToolkit.showFrame(frame);
    }

    public void openFileChooser() {

        GFrame chooser = GToolkit.getFileChooser(gform, "J2ME JAR SELECT", getMidlletHome(),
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
        GToolkit.showFrame(chooser);
    }

    @Override
    public void onClose() {
        FreeJ2ME.shutdownAllInstances();
        MidiSystem.shutdownAll();
        if (browser != null) browser.close();
        if (gform != null) gform.resetVirtualInput();
    }

    @Override
    public void onResume() {
        GDesktop.addCmd(() -> showSharedMidlets());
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
        return browser == null ? null : browser.getWebView();
    }
}


