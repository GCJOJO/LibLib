package io.github.gcjojo.liblib.client.gui.elements;

import com.mojang.blaze3d.vertex.PoseStack;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec2;

@Getter
@Setter
public class GuiItemIcon extends GuiElement {
    public static final int ITEM_SIZE = 16;

    protected ItemStack itemStack;
    protected boolean showCount = true;
    protected boolean showTooltip = true;

    public GuiItemIcon(Screen screen, ItemStack stack) {
        this(screen, stack, ITEM_SIZE);
    }

    public GuiItemIcon(Screen screen, ItemStack stack, int iconSize) {
        super(screen);
        itemStack = stack;
        setSize(new Vec2(iconSize, iconSize));
    }

    @Override
    public Rect2i getBoundingBox() {
        int halfWidth = (int)(getWidth() * 0.5f);
        int halfHeight = (int)(getHeight() * 0.5f);
        return new Rect2i(halfWidth, halfHeight, halfWidth, halfHeight);
    }

    @Override
    protected void drawContents(GuiGraphics graphics, double mouseX, double mouseY, float partialTick) {
        if(itemStack.isEmpty()) return;

        graphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);

        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.scale(getWidth() / ITEM_SIZE, getHeight() / ITEM_SIZE, 1.0f);
        graphics.renderItem(itemStack, 0, 0);
        if(showCount)
            graphics.renderItemDecorations(Minecraft.getInstance().font, itemStack, 0, 0);
        pose.popPose();

        if(showTooltip && isMouseOver(mouseX, mouseY))
            screen.setTooltipForNextRenderPass(
                    Screen.getTooltipFromItem(Minecraft.getInstance(), itemStack)
                        .stream()
                        .map(Component::getVisualOrderText)
                        .toList());
    }

    @Override
    protected void setSizeInternal(Vec2 newSize) {

    }

    @Override
    public boolean supportsShaderColor() {
        return false;
    }

    @Override
    public void tick() {

    }
}
