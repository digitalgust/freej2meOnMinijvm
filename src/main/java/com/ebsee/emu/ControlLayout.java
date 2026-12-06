package com.ebsee.emu;

/** Geometry shared by the default controls and every skin. */
final class ControlLayout {
    final float scale, left, right, numberX, buttonW, buttonH, spacingX;
    final float directionSize, top, rowStep, actionY, leftSoftX, toolbarX, toolbarY;

    ControlLayout(float width, float height, float leftInset, float rightInset) {
        left = Math.max(0, leftInset) + (width > height ? 10 : 2);
        toolbarX = Math.max(left, width - Math.max(0, rightInset) - 40);
        float availableRight = Math.max(left, width - Math.max(0, rightInset));
        float preliminaryTop = height - 240;
        if (preliminaryTop < 145) availableRight = Math.max(left, toolbarX);
        right = availableRight;
        float half = Math.max(0, (right - left) * .5f);
        float baseSpacing = width > height ? 6 : 2;
        float widthScale = half / (3 * 57.6f + 2 * baseSpacing);
        float heightScale = Math.max(.05f, (height - 115) / (4 * 41f + 35));
        scale = Math.min(1f, Math.min(widthScale, heightScale));
        buttonW = 57.6f * scale;
        buttonH = 35 * scale;
        spacingX = baseSpacing * scale;
        rowStep = 41 * scale;
        float keypadWidth = 3 * buttonW + 2 * spacingX;
        numberX = right - keypadWidth;
        directionSize = Math.min(144 * scale, half);
        float start = Math.max(0, height - 240 * scale);
        float maxTop = Math.max(0, height - (4 * rowStep + buttonH));
        if (start < 145) start = Math.max(start, Math.min(145, maxTop));
        top = start;
        actionY = top + 4 * rowStep;
        leftSoftX = Math.min(left + directionSize + spacingX, numberX - buttonW - spacingX);
        toolbarY = top < 145 ? Math.max(0, top - 115) : 30;
    }
}
