package io.github.gcjojo.liblib.client;

import com.mojang.blaze3d.systems.RenderSystem;
import io.github.gcjojo.liblib.client.gui.elements.GuiText;
import io.github.gcjojo.liblib.tween.Easing;
import io.github.gcjojo.liblib.tween.Interpolator;
import io.github.gcjojo.liblib.tween.TweenManager;
import io.github.gcjojo.liblib.tween.TweenSequence;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.phys.Vec2;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class TextRenderer {
    private static TreeMap<Integer, TextState> textStates = new TreeMap<>();
    private static final Set<GuiText> frameTexts = new LinkedHashSet<>();

    public static class TextState {
        private final GuiText text;
        private final float inTime;
        private final float holdTime;
        private final float outTime;

        private final TweenSequence sequence;

        public TextState(GuiText text, float inTime, float holdTime, float outTime) {
            this.text = text;
            this.inTime = inTime;
            this.holdTime = holdTime;
            this.outTime = outTime;

            this.text.setAlpha(0);

            sequence = TweenManager.createTweenSequence(TweenManager.TweenSide.CLIENT);
            sequence.setParallel(false);
            sequence.tweenProperty(() -> text.getColor().alpha, text::setAlpha, Interpolator.INTEGER)
                    .duration(inTime)
                    .values(0, 255)
                    .easing(Easing.Cubic.EASE_IN_OUT);

            sequence.tweenWait(holdTime);

            sequence.tweenProperty(() -> text.getColor().alpha, text::setAlpha, Interpolator.INTEGER)
                    .duration(outTime)
                    .values(255, 0)
                    .easing(Easing.Cubic.EASE_IN_OUT);

            sequence.play();
        }

        public void render(GuiGraphics graphics, double mouseX, double mouseY, float partialTick) {
            text.draw(graphics, mouseX, mouseY, partialTick, Vec2.ZERO);
        }

        public void stop()
        {
            if(sequence != null && !sequence.isFinished())
                sequence.stop();
        }
    }

    public static void text(int layer, GuiText text, float inTime, float holdTime, float outTime) {
        Minecraft.getInstance().execute(() -> textStates.put(layer, new TextState(text, inTime, holdTime, outTime)));
    }

    public static void drawThisFrame(GuiText text) {
        frameTexts.add(text);
    }

    public static void renderTexts(GuiGraphics graphics, float partialTick) {
        if(textStates.isEmpty() && frameTexts.isEmpty()) return;

        graphics.flush();

        RenderSystem.disableDepthTest();
        RenderSystem.enableBlend();

        MouseHandler mouse = Minecraft.getInstance().mouseHandler;
        double mouseX = mouse.xpos();
        double mouseY = mouse.ypos();

        for (Map.Entry<Integer, TextState> entry : textStates.entrySet()) {
            TextState state = entry.getValue();
            state.render(graphics, mouseX, mouseY, partialTick);
        }

        for(GuiText text : frameTexts)
            text.draw(graphics, mouseX, mouseY, partialTick, Vec2.ZERO);
        frameTexts.clear();

        graphics.flush();

        RenderSystem.disableBlend();
        RenderSystem.enableDepthTest();
    }

    public static void clearText(int layer) {
        Minecraft.getInstance().execute(() -> {
            if(!textStates.containsKey(layer))
                return;

            textStates.get(layer).stop();
            textStates.remove(layer);
        });
    }

    public static void clearAllText() {
        Minecraft.getInstance().execute(() -> {
            textStates.forEach((layer, textState) -> textState.stop());
            textStates.clear();
        });
    }
}
