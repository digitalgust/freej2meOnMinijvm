package com.ebsee.emu.skins.retrometal;

import org.mini.gui.style.GStyle;

/** Cool brushed metal surfaces and light markings for the complete emulator UI. */
public final class RetroMetalStyle extends GStyle {
    private static float[] rgba(int r, int g, int b, int a) {
        return new float[]{r / 255f, g / 255f, b / 255f, a / 255f};
    }

    private final float[] background = rgba(45, 60, 72, 255);
    private final float[] listBackground = rgba(30, 43, 53, 235);
    private final float[] popBackground = rgba(39, 54, 65, 248);
    private final float[] disabledText = rgba(153, 168, 177, 180);
    private final float[] text = rgba(240, 246, 249, 255);
    private final float[] textShadow = rgba(12, 20, 26, 180);
    private final float[] hint = rgba(181, 198, 208, 220);
    private final float[] selected = rgba(111, 161, 185, 150);
    private final float[] unselected = rgba(133, 159, 175, 25);
    private final float[] editBackground = rgba(25, 38, 48, 255);
    private final float[] frameBackground = rgba(35, 48, 59, 255);
    private final float[] frameTitle = rgba(210, 230, 240, 255);
    private final float[] high = rgba(170, 204, 218, 225);
    private final float[] low = rgba(75, 101, 117, 220);

    public RetroMetalStyle() { }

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
