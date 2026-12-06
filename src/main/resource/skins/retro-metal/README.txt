Retro metal control skin

All colors are RGBA in hexadecimal. The button surface and joystick are rendered
at the current control size, so the skin does not rely on a fixed screen frame.
The product identifier for the matching Passport purchase is retro_metal_skin.

style.class selects the GStyle implementation used for the whole emulator UI.
Its source is src/main/java/com/ebsee/emu/skins/retrometal/RetroMetalStyle.java.
Each skin can point to its own public GStyle subclass with a no-argument constructor.
xgui copies the style's values, so use the GStyle getters for the palette and font
sizes; custom draw-method overrides are not retained by GToolkit.setStyle().
