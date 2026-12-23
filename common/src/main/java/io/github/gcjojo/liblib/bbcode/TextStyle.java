package io.github.gcjojo.liblib.bbcode;

import io.github.gcjojo.liblib.client.gui.elements.GuiText;
import io.github.gcjojo.liblib.math.Color;

public record TextStyle(boolean bold, boolean italic, boolean underline, boolean strikethrough, boolean obfuscated, Color color, float scale,
                GuiText.TextHorizontalAlignment hAlign, GuiText.TextVerticalAlignment vAlign) {
    public static final TextStyle DEFAULT = new TextStyle(false, false, false, false, false, null, 1.0f, null, null);

    public TextStyle withBold(boolean value) {
        return new TextStyle(value, italic, underline, strikethrough, obfuscated, color, scale, hAlign, vAlign);
    }

    public TextStyle withItalic(boolean value) {
        return new TextStyle(bold, value, underline, strikethrough, obfuscated, color, scale, hAlign, vAlign);
    }

    public TextStyle withUnderline(boolean value) {
        return new TextStyle(bold, italic, value, strikethrough, obfuscated, color, scale, hAlign, vAlign);
    }

    public TextStyle withStrikethrough(boolean value) {
        return new TextStyle(bold, italic, underline, value, obfuscated, color, scale, hAlign, vAlign);
    }

    public TextStyle withObfuscation(boolean value) {
        return new TextStyle(bold, italic, underline, strikethrough, value, color, scale, hAlign, vAlign);
    }

    public TextStyle withColor(Color value) {
        return new TextStyle(bold, italic, underline, strikethrough, obfuscated, value, scale, hAlign, vAlign);
    }

    public TextStyle withScale(float value) {
        return new TextStyle(bold, italic, underline, strikethrough, obfuscated, color, value, hAlign, vAlign);
    }

    public TextStyle withHorizontalAlignment(GuiText.TextHorizontalAlignment value) {
        return new TextStyle(bold, italic, underline, strikethrough, obfuscated, color, scale, value, vAlign);
    }

    public TextStyle withVerticalAlignment(GuiText.TextVerticalAlignment value) {
        return new TextStyle(bold, italic, underline, strikethrough, obfuscated, color, scale, hAlign, value);
    }
}
