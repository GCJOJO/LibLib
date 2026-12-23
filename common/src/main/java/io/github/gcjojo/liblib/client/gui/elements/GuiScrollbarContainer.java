package io.github.gcjojo.liblib.client.gui.elements;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.phys.Vec2;

@Getter
@Setter
public class GuiScrollbarContainer extends GuiBoxContainer {
    private static final int SCROLLBAR_WIDTH = 6;
    protected GuiSlider scrollbar;
    protected boolean draggingContents = false;

    public GuiScrollbarContainer(Screen screen, int containerWidth, int containerHeight, BoxDirection direction) {
        super(screen, containerWidth, containerHeight, direction);
        int length = direction == BoxDirection.Vertical ? (int) getHeight() : (int) getWidth();
        length = (int) (length * 0.5f);

        this.scrollbar = new GuiSlider(screen, SCROLLBAR_WIDTH, length, 0, 1, 0.05f,
                direction == BoxDirection.Vertical ? GuiSlider.SliderDirection.Vertical : GuiSlider.SliderDirection.Horizontal,
                this::onSliderValueChanged);
    }

    public float getSliderValue() {
        return this.scrollbar.currentValue;
    }

    public void setSliderValue(float newValue) {
        this.scrollbar.setValue(newValue);
    }

    public float getContentsSize() {
        return direction == BoxDirection.Vertical ? getContentsHeight() : getContentsWidth();
    }

    public float getContainerSize() {
        return direction == BoxDirection.Vertical ? getHeight() : getWidth();
    }

    @Override
    public void onChildrenUpdate() {
        super.onChildrenUpdate();
        //scrollbar.setStep((float) 1 / getContentsSize());

        float length = direction == BoxDirection.Vertical ? this.getHeight() : this.getWidth();

        float visibleRatio = Math.min(1.0f, getContainerSize() / getContentsSize());
        scrollbar.setButtonLength(Math.max(SCROLLBAR_WIDTH, (int) (length * visibleRatio)));

        scrollbar.setLength((int) length - scrollbar.getButtonLength());
        scrollbar.refresh();

        switch (direction) {
            case Horizontal -> scrollbar.setPosition(new Vec2(0, this.getHeight()));
            case Vertical -> scrollbar.setPosition(new Vec2(this.getWidth(), 0));
        }
    }

    @Override
    protected void drawContents(GuiGraphics graphics, double mouseX, double mouseY, float partialTick) {
        scrollbar.setVisible(doesChildrenOverflow());
        super.drawContents(graphics, mouseX, mouseY, partialTick);

        scrollbar.draw(graphics, mouseX - this.position.x, mouseY - this.position.y, partialTick, this.position);
    }

    private float getScrollRange() {
        return getContentsSize() - getContainerSize() * 0.9f;
    }

    public void onSliderValueChanged(float newValue) {
        if(children.isEmpty() || !doesChildrenOverflow()) return;

        this.setChildrenOffset(-newValue * getScrollRange());
        recalculateChildrenPosition();
    }

    @Override
    public void tick() {
        super.tick();
        scrollbar.tick();
    }

    private double toLocalX(double mouseX) {
        return mouseX - position.x - drawOffset.x;
    }

    private double toLocalY(double mouseY) {
        return mouseY - position.y - drawOffset.y;
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return super.isMouseOver(mouseX, mouseY) ||
                doesChildrenOverflow() && scrollbar.isMouseOver(toLocalX(mouseX), toLocalY(mouseY));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean overflow = doesChildrenOverflow();
        if(overflow && scrollbar.mouseClicked(toLocalX(mouseX), toLocalY(mouseY), button)) return true;

        if(!super.isMouseOver(mouseX, mouseY)) return false;
        if(mouseClickedContent(mouseX, mouseY, button)) return true;

        if(overflow && button == 0)
        {
            draggingContents = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if(scrollbar.mouseDragged(toLocalX(mouseX), toLocalY(mouseY), button, deltaX, deltaY)) return true;

        if(draggingContents && button == 0) {
            double delta = direction == BoxDirection.Horizontal ? deltaX : deltaY;
            scrollbar.setValue(getSliderValue() - (float) delta / getScrollRange());
            return true;
        }

        return false;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if(scrollbar.mouseReleased(toLocalX(mouseX), toLocalY(mouseY), button)) return true;

        if(draggingContents && button == 0) {
            draggingContents = false;
            return true;
        }

        return super.mouseReleased(mouseX, mouseY, button);
    }
}
