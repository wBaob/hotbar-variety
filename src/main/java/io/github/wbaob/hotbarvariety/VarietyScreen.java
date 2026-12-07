package io.github.wbaob.hotbarvariety;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

final class VarietyScreen extends Screen {
    private final Options options;

    VarietyScreen(Options options) {
        super(Component.translatable("screen.hotbar_variety.title"));
        this.options = options;
    }

    @Override
    protected void init() {
        int center = width / 2;
        int top = height / 2 - 62;
        addRenderableWidget(Button.builder(weightLabel(), button -> {
            options.weighted = !options.weighted;
            button.setMessage(weightLabel());
            options.save();
        }).bounds(center - 110, top, 108, 20).build());
        addRenderableWidget(Button.builder(soundLabel(), button -> {
            options.sound = !options.sound;
            button.setMessage(soundLabel());
            options.save();
        }).bounds(center + 2, top, 108, 20).build());
        for (int slot = 0; slot < options.locked.length; slot++) {
            int index = slot;
            addRenderableWidget(Button.builder(slotLabel(index), button -> {
                options.locked[index] = !options.locked[index];
                button.setMessage(slotLabel(index));
                options.save();
            }).bounds(center - 107 + slot * 24, top + 47, 22, 20).build());
        }
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(center - 55, top + 79, 110, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        int top = height / 2 - 62;
        graphics.centeredText(font, title, width / 2, top - 19, 0xFFFFFFFF);
        graphics.centeredText(font, Component.translatable("screen.hotbar_variety.slots"),
                width / 2, top + 32, 0xFFFFFFFF);
    }

    private Component weightLabel() {
        return Component.translatable(options.weighted
                ? "screen.hotbar_variety.weighted" : "screen.hotbar_variety.uniform");
    }

    private Component soundLabel() {
        return Component.translatable(options.sound
                ? "screen.hotbar_variety.sound_on" : "screen.hotbar_variety.sound_off");
    }

    private Component slotLabel(int slot) {
        return Component.literal(Integer.toString(slot + 1))
                .withColor(options.locked[slot] ? 0xFF8A80 : 0xFFFFFF)
                .append(options.locked[slot] ? "×" : "");
    }
}
