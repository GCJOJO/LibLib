package io.github.gcjojo.liblib.client.gui.elements;

import io.github.gcjojo.liblib.utils.MathUtils;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.world.phys.Vec2;

@Getter
@Setter
public class GuiSlider extends GuiElement {
    public enum SliderDirection {
        Horizontal,
        Vertical
    }

    public interface SliderValueUpdated {
        void onSliderValueUpdated(float currentValue);
    }

    protected int thickness;
    protected int length;
    protected int buttonLength;
    protected float grabOffset = 0.0f;
    protected float startValue;
    protected float endValue;
    protected float step;
    protected SliderDirection direction;

    protected float currentValue;
    protected boolean scrolling = false;
    protected SliderValueUpdated sliderValueUpdated = null;
    GuiNineSliced sliderButton;
    GuiNineSliced sliderBackground;

    public GuiSlider(Screen screen, int thickness, int length, float startValue, float endValue, float step, SliderDirection direction) {
        super(screen);
        setup(thickness, length, startValue, endValue, step, direction);
    }

    public GuiSlider(Screen screen, int thickness, int length, float startValue, float endValue, float step, SliderDirection direction, SliderValueUpdated sliderValueUpdated) {
        super(screen);
        setup(thickness, length, startValue, endValue, step, direction);
        this.sliderValueUpdated = sliderValueUpdated;
    }

    @Override
    public Rect2i getBoundingBox() {
        return new Rect2i(0, 0, (int) (getContentsWidth() * 0.5f), (int) (getContentsHeight() * 0.5f));
    }

    private void setup(int thickness, int length, float startValue, float endValue, float step, SliderDirection direction) {
        this.thickness = thickness;
        this.length = length;
        this.startValue = startValue;
        this.endValue = endValue;
        this.step = MathUtils.clamp(step, 0, Math.abs(endValue - startValue));
        this.direction = direction;

        this.currentValue = startValue;
        buttonLength = thickness;
        refresh();
    }

    public void refresh() {
        if (this.endValue == this.startValue)
            this.endValue += this.step;

        this.currentValue = MathUtils.clamp(this.currentValue, this.startValue, this.endValue);

        switch (direction) {
            case Vertical ->
                    sliderButton = new GuiNineSliced(this.screen, GuiProgressBar.BarColor.White.getSpriteLocation(), 0, 0, thickness, buttonLength);
            case Horizontal ->
                    sliderButton = new GuiNineSliced(this.screen, GuiProgressBar.BarColor.White.getSpriteLocation(), 0, 0, buttonLength, thickness);
        }

        sliderBackground = new GuiNineSliced(this.screen, GuiProgressBar.BarColor.Gray.getSpriteLocation(), 0, 0, length + buttonLength, thickness);

        if (direction == SliderDirection.Vertical) {
            sliderBackground.setAngle(90.0f);
            sliderBackground.setRotationPivot(new Vec2(0.5f, 0.5f));
            sliderBackground.setDrawOffset(new Vec2(thickness, 0));
        }

        updateButtonPosition();
    }

    public float getContentsWidth() {
        if (direction == SliderDirection.Horizontal)
            return this.length;
        return this.thickness;
    }

    public float getContentsHeight() {
        if (direction == SliderDirection.Vertical)
            return this.length;
        return this.thickness;
    }

    protected void updateButtonPosition() {
        float offset = getButtonOffset();
        sliderButton.setPosition(direction == SliderDirection.Vertical ? new Vec2(0, offset) : new Vec2(offset, 0));
    }

    public void setValue(float newValue) {
        currentValue = Math.clamp(newValue, startValue, endValue);
        updateButtonPosition();
        if(sliderValueUpdated != null)
            sliderValueUpdated.onSliderValueUpdated(currentValue);
    }

    private float getButtonOffset() {
        return (currentValue - startValue) / Math.abs(endValue - startValue) * length;
    }

    private float mouseAlongBar(double mouseX, double mouseY) {
        return (float) (direction == SliderDirection.Vertical
                ? mouseY - position.y - drawOffset.y
                : mouseX - position.x - drawOffset.x);
    }

    private void moveButtonTo(float mouseAlong) {
        if(length <= 0) return;
        setValue(startValue + (mouseAlong - grabOffset) / length * Math.abs(endValue - startValue));
    }

    @Override
    protected void setSizeInternal(Vec2 newSize) {

    }

    @Override
    public boolean supportsShaderColor() {
        return false;
    }

    @Override
    protected void drawContents(GuiGraphics graphics, double mouseX, double mouseY, float partialTick) {
        sliderBackground.draw(graphics, mouseX, mouseY, partialTick, Vec2.ZERO);
        sliderButton.draw(graphics, mouseX, mouseY, partialTick, Vec2.ZERO);
    }

    @Override
    public void tick() {
        updateButtonPosition();
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        double localX = mouseX - position.x - drawOffset.x;
        double localY = mouseY - position.y - drawOffset.y;
        int barWidth = direction == SliderDirection.Horizontal ? length + buttonLength : thickness;
        int barHeight = direction == SliderDirection.Vertical ? length + buttonLength : thickness;
        return localX >= 0 && localX < barWidth && localY >= 0 && localY < barHeight;
    }

    @Override
    protected boolean mouseClickedContent(double mouseX, double mouseY, int button) {
        if(button != 0) return false;

        float along = mouseAlongBar(mouseX, mouseY);
        float buttonOffset = getButtonOffset();
        if(along >= buttonOffset && along <= buttonOffset + buttonLength)
            grabOffset = along - buttonOffset;
        else {
            grabOffset = buttonLength * 0.5f;
            moveButtonTo(along);
        }
        scrolling = true;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if(!scrolling || button != 0) return false;
        moveButtonTo(mouseAlongBar(mouseX, mouseY));
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if(!scrolling || button != 0) return false;
        scrolling = false;
        return true;
    }


    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        setValue(currentValue - (float) delta * step);
        return true;
    }
}
