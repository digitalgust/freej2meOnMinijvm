package com.ebsee.emu;

import java.io.InputStream;
import java.util.Properties;
import org.mini.gui.style.GStyle;

/** A skin is entirely described by a resource directory. Missing skins use the default controls. */
final class ControlSkin {
    static final String SELECTION_KEY = "controls.skin";
    final String productId;
    final String nameKey;
    final GStyle style;
    final int buttonTop, buttonBottom, text, icon, joystickOuter, joystickInner;
    final float radius;

    private ControlSkin(Properties properties) throws Exception {
        productId = properties.getProperty("product.id", "").trim();
        if (productId.length() == 0) throw new IllegalArgumentException("Missing skin product ID");
        nameKey = properties.getProperty("name.key", "").trim();
        if (nameKey.length() == 0) throw new IllegalArgumentException("Missing skin name key");
        String className = properties.getProperty("style.class", "").trim();
        if (className.length() == 0) throw new IllegalArgumentException("Missing skin style class");
        Class<?> styleClass = Class.forName(className, true, ControlSkin.class.getClassLoader());
        if (!GStyle.class.isAssignableFrom(styleClass)) throw new IllegalArgumentException("Invalid skin style class");
        style = (GStyle) styleClass.newInstance();
        buttonTop = color(properties, "button.top.color");
        buttonBottom = color(properties, "button.bottom.color");
        text = color(properties, "text.color");
        icon = color(properties, "icon.color");
        joystickOuter = color(properties, "joystick.outer.color");
        joystickInner = color(properties, "joystick.inner.color");
        radius = Float.parseFloat(properties.getProperty("button.radius", "6"));
    }

    private static int color(Properties properties, String key) {
        return (int) Long.parseLong(properties.getProperty(key), 16);
    }

    static ControlSkin selected(J2meEmu app) {
        String id = app.getProperty(SELECTION_KEY);
        String owner = app.getProperty(ownerKey(id));
        if (id.length() == 0 || owner.length() == 0
                || !owner.equals(app.getProperty("unino")) || app.getProperty("token").length() == 0) return null;
        return load(id);
    }

    static String ownerKey(String id) {
        return "controls.skin.owner." + id;
    }

    static ControlSkin load(String id) {
        if (id == null || !id.matches("[a-z0-9_-]+")) return null;
        try (InputStream input = ControlSkin.class.getResourceAsStream("/skins/" + id + "/skin.properties")) {
            if (input == null) return null;
            Properties properties = new Properties();
            properties.load(input);
            return new ControlSkin(properties);
        } catch (Exception e) {
            System.err.println("Unable to load control skin: " + id);
            return null;
        }
    }
}
