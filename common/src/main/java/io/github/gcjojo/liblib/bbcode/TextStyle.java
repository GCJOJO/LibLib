package io.github.gcjojo.liblib.bbcode;

import io.github.gcjojo.liblib.math.Color;

public record TextStyle(boolean bold, boolean italic, boolean underline, boolean strikethrough, boolean obfuscated, Color color, float scale) {
    public static final TextStyle DEFAULT = new TextStyle(false, false, false, false, false, null, 1.0f);

    public TextStyle withBold(boolean value) {
        return new TextStyle(value, italic, underline, strikethrough, obfuscated, color, scale);
    }

    public TextStyle withItalic(boolean value) {
        return new TextStyle(bold, value, underline, strikethrough, obfuscated, color, scale);
    }

    public TextStyle withUnderline(boolean value) {
        return new TextStyle(bold, italic, value, strikethrough, obfuscated, color, scale);
    }

    public TextStyle withStrikethrough(boolean value) {
        return new TextStyle(bold, italic, underline, value, obfuscated, color, scale);
    }

    public TextStyle withObfuscation(boolean value) {
        return new TextStyle(bold, italic, underline, strikethrough, value, color, scale);
    }

    public TextStyle withColor(Color value) {
        return new TextStyle(bold, italic, underline, strikethrough, obfuscated, value, scale);
    }

    public TextStyle withScale(float value) {
        return new TextStyle(bold, italic, underline, strikethrough, obfuscated, color, value);
    }

}
