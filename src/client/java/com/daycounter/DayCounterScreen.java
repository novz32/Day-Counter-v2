package com.daycounter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class DayCounterScreen extends Screen {
    private Button modeButton;

    public DayCounterScreen() {
        super(Component.translatable("daycounter.menu.title"));
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int centerY = height / 2;
        modeButton = addRenderableWidget(Button.builder(modeLabel(), button -> {
            DayCounterSettings.toggleMode();
            button.setMessage(modeLabel());
            DayCounterSettings.save();
        }).bounds(centerX - 100, centerY - 40, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("daycounter.menu.colors"), button -> minecraft.gui.setScreen(new DayCounterColorScreen(this))).bounds(centerX - 100, centerY + 4, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("daycounter.menu.reset"), button -> {
            DayCounterSettings.reset();
            modeButton.setMessage(modeLabel());
            DayCounterSettings.save();
        }).bounds(centerX - 100, centerY + 40, 98, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("daycounter.menu.done"), button -> onClose()).bounds(centerX + 2, centerY + 40, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("X"), button -> onClose()).bounds(width - 26, 6, 20, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int centerX = width / 2;
        int centerY = height / 2;
        graphics.centeredText(font, title, centerX, centerY - 100, 0xFFFFFF);
        graphics.centeredText(font, DayCounterClient.buildText(0, 64, 0, 1L, 6, 0), centerX, centerY - 80, 0xFFFFFF);
        graphics.centeredText(font, Component.translatable("daycounter.menu.section.display"), centerX, centerY - 56, 0xA0A0A0);
        graphics.centeredText(font, Component.translatable("daycounter.menu.section.colors"), centerX, centerY - 12, 0xA0A0A0);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (DayCounterClient.isMenuKey(event)) {
            minecraft.gui.setScreen(null);
            return true;
        }
        return super.keyPressed(event);
    }

    private static Component modeLabel() {
        Component value = Component.translatable(DayCounterSettings.mode() == DayCounterSettings.Mode.DAY ? "daycounter.menu.mode.day" : "daycounter.menu.mode.full");
        return Component.translatable("daycounter.menu.mode", value);
    }
}
