package com.daycounter;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

public class DayCounterColorScreen extends Screen {
    private final Screen parent;

    public DayCounterColorScreen(Screen parent) {
        super(Component.translatable("daycounter.menu.colors.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int centerY = height / 2;
        addRenderableWidget(Button.builder(fullAccentLabel(), button -> {
            DayCounterSettings.cycleFullAccent();
            button.setMessage(fullAccentLabel());
            DayCounterSettings.save();
        }).bounds(centerX - 100, centerY - 56, 200, 20).build());
        addRenderableWidget(Button.builder(dayAccentLabel(), button -> {
            DayCounterSettings.cycleDayAccent();
            button.setMessage(dayAccentLabel());
            DayCounterSettings.save();
        }).bounds(centerX - 100, centerY - 4, 200, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("daycounter.menu.back"), button -> onClose()).bounds(centerX - 100, centerY + 40, 200, 20).build());
        addRenderableWidget(Button.builder(Component.literal("X"), button -> minecraft.gui.setScreen(null)).bounds(width - 26, 6, 20, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        int centerX = width / 2;
        int centerY = height / 2;
        graphics.centeredText(font, title, centerX, centerY - 100, 0xFFFFFF);
        graphics.centeredText(font, DayCounterClient.buildText(DayCounterSettings.Mode.FULL, 0, 64, 0, 1L, 6, 0), centerX, centerY - 76, 0xFFFFFF);
        graphics.centeredText(font, DayCounterClient.buildText(DayCounterSettings.Mode.DAY, 0, 64, 0, 1L, 6, 0), centerX, centerY - 24, 0xFFFFFF);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (DayCounterClient.isMenuKey(event)) {
            minecraft.gui.setScreen(null);
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    private static Component fullAccentLabel() {
        Component value = Component.translatable("daycounter.color." + DayCounterSettings.COLOR_KEYS[DayCounterSettings.fullAccentIndex()]);
        return Component.translatable("daycounter.menu.color.full", value);
    }

    private static Component dayAccentLabel() {
        Component value = Component.translatable("daycounter.color." + DayCounterSettings.COLOR_KEYS[DayCounterSettings.dayAccentIndex()]);
        return Component.translatable("daycounter.menu.color.day", value);
    }
}
