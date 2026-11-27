package com.daycounter;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

public class DayCounterClient implements ClientModInitializer {
    private static KeyMapping openMenuKey;

    @Override
    public void onInitializeClient() {
        DayCounterSettings.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("daycounter", "main"));
        openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.daycounter.menu", InputConstants.KEY_K, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.consumeClick()) {
                if (client.player != null && client.gui.screen() == null) {
                    client.gui.setScreen(new DayCounterScreen());
                }
            }
        });
        HudElementRegistry.attachElementBefore(
            VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath("daycounter", "hud"),
            DayCounterClient::renderHud
        );
    }

    static boolean isMenuKey(KeyEvent event) {
        return openMenuKey != null && openMenuKey.matches(event);
    }

    private static void renderHud(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.gui.screen() != null) {
            return;
        }
        int x = (int) Math.floor(mc.player.getX());
        int y = (int) Math.floor(mc.player.getY());
        int z = (int) Math.floor(mc.player.getZ());
        long clock = mc.level.getOverworldClockTime();
        long day = Math.max(1L, Math.floorDiv(clock, 24000L) + 1L);
        int totalMinutes = (int) (Math.floorMod(clock, 24000L) * 3L / 50L);
        int hours = (totalMinutes / 60 + 6) % 24;
        int minutes = totalMinutes % 60;
        Component text = buildText(x, y, z, day, hours, minutes);
        Window window = mc.getWindow();
        Font font = mc.font;
        int posX = (window.getGuiScaledWidth() - font.width(text)) / 2;
        int posY = window.getGuiScaledHeight() - 58;
        graphics.text(font, text, posX, posY, -1, true);
    }

    static Component buildText(int x, int y, int z, long day, int hours, int minutes) {
        return buildText(DayCounterSettings.mode(), x, y, z, day, hours, minutes);
    }

    static Component buildText(DayCounterSettings.Mode mode, int x, int y, int z, long day, int hours, int minutes) {
        if (mode == DayCounterSettings.Mode.DAY) {
            MutableComponent text = Component.empty();
            text.append(Component.literal("DAY ").withColor(DayCounterSettings.dayAccent()));
            text.append(Component.literal(Long.toString(day)).withColor(0xFFFFFF));
            return text;
        }
        int accent = DayCounterSettings.fullAccent();
        MutableComponent text = Component.empty();
        text.append(Component.literal("XYZ ").withColor(accent));
        text.append(Component.literal(x + " " + y + " " + z).withColor(0xFFFFFF));
        text.append(Component.literal(" | ").withColor(accent));
        text.append(Component.literal("DAY ").withColor(0xFFFFFF));
        text.append(Component.literal(Long.toString(day)).withColor(0xFFFFFF));
        text.append(Component.literal(" [").withColor(accent));
        text.append(Component.literal(pad(hours) + ":" + pad(minutes)).withColor(0xFFFFFF));
        text.append(Component.literal("]").withColor(accent));
        return text;
    }

    private static String pad(int n) {
        return n < 10 ? "0" + n : String.valueOf(n);
    }
}
