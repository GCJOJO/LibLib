package io.github.gcjojo.liblib.math;

import io.github.gcjojo.liblib.utils.MathUtils;
import net.minecraft.util.FastColor;

public class Color {
    public static Color WHITE = new Color(255, 255, 255, 255);
    public static Color BLACK = new Color(0, 0, 0, 255);
    public static Color TRANSPARENT = new Color(0, 0, 0, 0);
    public static Color RED = new Color(255, 0, 0, 255);
    public static Color GREEN = new Color(0, 255, 0, 255);
    public static Color BLUE = new Color(0, 0, 255, 255);
    // TODO Add More Colors

    public int red;
    public int green;
    public int blue;
    public int alpha;

    public Color(Color other) {
        this.red = other.red;
        this.blue = other.blue;
        this.green = other.green;
        this.alpha = other.alpha;
    }

    public Color(int r, int g, int b, int a) {
        this.red = MathUtils.clamp(r, 0, 255);
        this.green = MathUtils.clamp(g, 0, 255);
        this.blue = MathUtils.clamp(b, 0, 255);
        this.alpha = MathUtils.clamp(a, 0, 255);
    }

    public Color(int color) {
        int r = FastColor.ARGB32.red(color);
        int g = FastColor.ARGB32.green(color);
        int b = FastColor.ARGB32.blue(color);
        int a = FastColor.ARGB32.alpha(color);

        this.red = MathUtils.clamp(r, 0, 255);
        this.green = MathUtils.clamp(g, 0, 255);
        this.blue = MathUtils.clamp(b, 0, 255);
        this.alpha = MathUtils.clamp(a, 0, 255);
    }

    public static Color fromString(String string) {
        try {
            if (string.startsWith("#")) {
                String hex = string.substring(1);

                if (hex.length() == 8) {
                    // Sloppy Claude Slop Math
                    int colorInt = Integer.parseUnsignedInt(hex, 16);
                    return new Color(colorInt >>> 24, (colorInt >>> 16) & 0xFF, (colorInt >>> 8) & 0xFF, colorInt & 0xFF);
                }
                else if(hex.length() == 6)
                    return new Color(0xFF000000 | Integer.parseUnsignedInt(hex, 16));
                return null;
            }

            return switch (string.toLowerCase()) {
                case "white" -> WHITE;
                case "black" -> BLACK;
                case "transparent" -> TRANSPARENT;
                case "red" -> RED;
                case "green" -> GREEN;
                case "blue" -> BLUE;
                default -> null;
            };
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static Color fromString(String string, Color other) {
        Color color = Color.fromString(string);
        return color != null ? color : other;
    }

    public int getColorInt() {
        return FastColor.ARGB32.color(alpha, red, green, blue);
    }

    public static Color copy(Color color) {
        return new Color(color);
    }

    public Color copy() {
        return new Color(this);
    }
}
