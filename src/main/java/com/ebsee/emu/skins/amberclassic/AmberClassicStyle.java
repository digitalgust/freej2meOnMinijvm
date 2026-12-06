package com.ebsee.emu.skins.amberclassic;

import org.mini.gui.style.GStyle;

/** Warm walnut panels with amber highlights and cream markings. */
public final class AmberClassicStyle extends GStyle {
    private static float[] rgba(int r, int g, int b, int a) {
        return new float[]{r / 255f, g / 255f, b / 255f, a / 255f};
    }

    private final float[] background = rgba(59, 40, 29, 255);
    private final float[] listBackground = rgba(42, 27, 19, 235);
    private final float[] popBackground = rgba(53, 35, 24, 248);
    private final float[] disabledText = rgba(181, 160, 137, 190);
    private final float[] text = rgba(255, 241, 217, 255);
    private final float[] textShadow = rgba(28, 16, 10, 185);
    private final float[] hint = rgba(220, 196, 164, 225);
    private final float[] selected = rgba(201, 139, 75, 160);
    private final float[] unselected = rgba(191, 145, 95, 25);
    private final float[] editBackground = rgba(39, 25, 17, 255);
    private final float[] frameBackground = rgba(48, 31, 22, 255);
    private final float[] frameTitle = rgba(255, 220, 165, 255);
    private final float[] high = rgba(234, 190, 124, 225);
    private final float[] low = rgba(133, 87, 53, 220);

    public AmberClassicStyle() { }

    @Override public float getTextFontSize() { return 16f; }
    @Override public float getTitleFontSize() { return 18f; }
    @Override public float getIconFontWidth() { return 18f; }
    @Override public float getIconFontSize() { return 18f; }
    @Override public float[] getBackgroundColor() { return background; }
    @Override public float[] getListBackgroundColor() { return listBackground; }
    @Override public float[] getPopBackgroundColor() { return popBackground; }
    @Override public float[] getDisabledTextFontColor() { return disabledText; }
    @Override public float[] getTextFontColor() { return text; }
    @Override public float[] getTextShadowColor() { return textShadow; }
    @Override public float[] getHintFontColor() { return hint; }
    @Override public float[] getSelectedColor() { return selected; }
    @Override public float[] getUnselectedColor() { return unselected; }
    @Override public float[] getEditBackground() { return editBackground; }
    @Override public float[] getFrameBackground() { return frameBackground; }
    @Override public float[] getFrameTitleColor() { return frameTitle; }
    @Override public float[] getHighColor() { return high; }
    @Override public float[] getLowColor() { return low; }
}
