package io.github.gcjojo.liblib.client.gui.elements;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.gcjojo.liblib.bbcode.*;
import io.github.gcjojo.liblib.math.Color;
import lombok.AccessLevel;
import lombok.Getter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec2;

import java.util.ArrayList;
import java.util.List;

// Ok là j'avoue j'ai demandé de l'aide à ClaudeSlop
@Getter
public class GuiRichText extends GuiText {
    private static final float BASELINE = 7.0f;

    private float tick = 0.0f;
    private List<StyledChar> styledCharacters = new ArrayList<>();
    @Getter(AccessLevel.NONE)
    private List<Line> lines = new ArrayList<>();
    @Getter
    private float textWidth = 0.0f;

    // [start, end)
    private record Line(int start, int end, float width, float maxScale) {
        float topPadding() {
            return Math.max(0.0f, 3.0f * (maxScale - 1.0f));
        }

        float height() {
            return topPadding() + font.lineHeight * maxScale;
        }
    }

    public GuiRichText(Screen screen, Component text) {
        super(screen, text);
        this.text = text;
        refreshCharacters();
        resize();
    }

    public void setTextWidth(float newTextWidth) {
        this.textWidth = newTextWidth;
        resize();
    }

    public void refreshCharacters() {
        final String textString = text.getString();
        List<BBNode> nodes = BBCodeParser.parse(textString);
        styledCharacters = BBCodeParser.flatten(nodes);
    }

    public void setText(Component newText) {
        this.text = newText;
        refreshCharacters();
        resize();
    }

    public void appendLine(Component newLine) {
        if(text.getString().isEmpty())
        {
            setText(newLine);
            return;
        }
        setText(text.copy().append("\n").append(newLine));
    }

    private static Style toStyle(TextStyle style) {
        return Style.EMPTY
                .withBold(style.bold())
                .withItalic(style.italic())
                .withUnderlined(style.underline())
                .withStrikethrough(style.strikethrough())
                .withObfuscated(style.obfuscated());
    }

    private static float charWidth(StyledChar c) {
        return font.width(FormattedCharSequence.forward(String.valueOf(c.character()), toStyle(c.style()))) * c.style().scale();
    }

    private float wordWidth(int start) {
        float width = 0.0f;
        for(int i = start; i < styledCharacters.size(); i++) {
            StyledChar c = styledCharacters.get(i);
            if(c.character() == ' ' || c.character() == '\n') break;
            width += charWidth(c);
        }
        return width;
    }

    private List<Line> computeLines() {
        List<Line> result = new ArrayList<>();
        int start = 0;
        float width = 0.0f;
        float maxScale = 0.0f;

        for(int i = 0; i < styledCharacters.size(); i++) {
            StyledChar c = styledCharacters.get(i);
            float charWidth = c.character() == '\n' ? 0.0f : charWidth(c);

            boolean wrap = textWidth > 0.0f && c.character() == ' ' && i > start && width + charWidth + wordWidth( i + 1) > textWidth;

            if(c.character() == '\n' || wrap) {
                result.add(new Line(start, i, width, maxScale > 0.0f ? maxScale : 1.0f));
                start = i + 1;
                width = 0.0f;
                maxScale = 0.0f;
                continue;
            }

            width += charWidth;
            maxScale = Math.max(maxScale, c.style().scale());
        }

        result.add(new Line(start, styledCharacters.size(), width, maxScale > 0.0f ? maxScale : 1.0f));
        return result;
    }

    public float computeTextWidth() {
        float maxWidth = 0.0f;
        for(Line line : lines) maxWidth = Math.max(maxWidth, line.width());
        return maxWidth;
    }

    public float computeTextHeight() {
        float height = 0.0f;
        for(Line line : lines) height += line.height();
        return height;
    }

    public void resize() {
        lines = computeLines();
        setSize(new Vec2(computeTextWidth(), computeTextHeight()));
    }

    private static float multiplier(TextHorizontalAlignment alignment) {
        return switch (alignment) {
            case Left -> 0.0f;
            case Center -> 0.5f;
            case Right -> 1.0f;
        };
    }

    private static float verticalOffset(StyledChar c, float maxScale) {
        float diff = maxScale - c.style().scale();
        if (c.style().vAlign() == null) return BASELINE * diff;
        return switch (c.style().vAlign()) {
            case Top -> 0.0f;
            case Center -> font.lineHeight * diff * 0.5f;
            case Bottom -> font.lineHeight * diff;
        };
    }

    @Override
    public boolean supportsShaderColor() {
        return false;
    }

    @Override
    public char getLastDrawCharacter() {
        if (styledCharacters.isEmpty()) return '\0';
        if (drawnCharacters > -1 && drawnCharacters < styledCharacters.size())
            return styledCharacters.get(drawnCharacters).character();
        return styledCharacters.getLast().character();
    }

    @Override
    protected void drawContents(GuiGraphics graphics, double mouseX, double mouseY, float partialTick) {
        tick += partialTick;
        final float time = tick * 0.05f;
        final PoseStack poseStack = graphics.pose();

        final float horizontalMultiplier = switch (horizontalAlignment) {
            case Center -> 0.5f;
            case Right -> 1.0f;
            default -> 0.0f;
        };
        final float verticalMultiplier = switch (verticalAlignment) {
            case Center -> 0.5f;
            case Bottom -> 1.0f;
            default -> 0.0f;
        };

        float cursorY = -getHeight() * verticalMultiplier;

        for(Line line : lines) {
            cursorY += line.topPadding();
            // -line.width() -> alignment per line / -getWidth() -> alignment as a block
            TextHorizontalAlignment lineAlign = line.start() < line.end()
                    ? styledCharacters.get(line.start()).style().hAlign() : null;
            float lineMultiplier = lineAlign != null ? multiplier(lineAlign) : horizontalMultiplier;
            float blockWidth = Math.max(textWidth, getWidth());
            float cursorX = -blockWidth * horizontalMultiplier + (blockWidth - line.width()) * lineMultiplier;

            for(int i = line.start(); i < line.end(); i++) {
                if(drawnCharacters > -1 && i > drawnCharacters) return;

                StyledChar c = styledCharacters.get(i);
                float fontScale = c.style().scale();
                float baselineOffset = verticalOffset(c, line.maxScale());

                TextEffect.CharTransform transform = TextEffects.combine(c.effects(), i, time,
                        c.style().color() != null ? c.style().color() : Color.WHITE);

                poseStack.pushPose();
                poseStack.translate(cursorX + transform.offsetX(), cursorY + baselineOffset + transform.offsetY(), 0.0f);
                float scale = transform.scale() * fontScale;
                poseStack.scale(scale, scale, 1.0f);
                if(transform.rotationDegrees() != 0)
                    poseStack.rotateAround(Axis.ZP.rotationDegrees(transform.rotationDegrees()), 0, 0, 0);

                Color sectionColor = new Color(transform.color());
                sectionColor.alpha = (int)(sectionColor.alpha * (color.alpha / 255f));
                graphics.drawString(font, Component.literal(String.valueOf(c.character())).withStyle(toStyle(c.style())),
                        0, 0, sectionColor.getColorInt());

                poseStack.popPose();
                cursorX += charWidth(c);
            }
            cursorY += font.lineHeight * line.maxScale();
        }
    }
}
