package com.ebsee.emu.skins.jadearcade;

import org.mini.gui.style.GStyle;

/** Deep jade surfaces with mint highlights and light markings. */
public final class JadeArcadeStyle extends GStyle {
    private static float[] rgba(int r, int g, int b, int a) {
        return new float[]{r / 255f, g / 255f, b / 255f, a / 255f};
    }

    private final float[] background = rgba(28, 58, 51, 255);
    private final float[] listBackground = rgba(17, 42, 37, 235);
    private final float[] popBackground = rgba(23, 50, 44, 248);
    private final float[] disabledText = rgba(151, 182, 169, 190);
    private final float[] text = rgba(231, 250, 239, 255);
    private final float[] textShadow = rgba(8, 28, 23, 185);
    private final float[] hint = rgba(177, 216, 197, 225);
    private final float[] selected = rgba(102, 184, 145, 155);
    private final float[] unselected = rgba(110, 174, 145, 25);
    private final float[] editBackground = rgba(14, 37, 31, 255);
    private final float[] frameBackground = rgba(22, 47, 40, 255);
    private final float[] frameTitle = rgba(188, 244, 211, 255);
    private final float[] high = rgba(151, 225, 186, 225);
    private final float[] low = rgba(56, 123, 96, 220);

    public JadeArcadeStyle() { }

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
