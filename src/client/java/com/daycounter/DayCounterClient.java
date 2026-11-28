package com.daycounter;

import com.mojang.blaze3d.platform.Window;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;

public class DayCounterClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudElementRegistry.attachElementBefore(
            VanillaHudElements.CHAT,
            Identifier.fromNamespaceAndPath("daycounter", "hud"),
            DayCounterClient::renderHud
        );
    }

    private static void renderHud(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        if (mc.gui.screen() != null) {
            return;
        }
        int x = (int) Math.floor(mc.player.getX());
        int y = (int) Math.floor(mc.player.getY());
        int z = (int) Math.floor(mc.player.getZ());
        long dayTime = mc.level.getOverworldClockTime();
        long day = dayTime / 24000L + 1L;
        if (day < 1L) {
            day = 1L;
        }
        long daytimeTicks = dayTime % 24000L;
        if (daytimeTicks < 0L) {
            daytimeTicks += 24000L;
        }
        int totalMinutes = (int) (daytimeTicks * 1440L / 24000L);
        int hours = (totalMinutes / 60 + 6) % 24;
        int minutes = totalMinutes % 60;
        String textStr = "§6XYZ §f" + x + " " + y + " " + z + " §6| §fDAY " + day + " §6[§f" + pad(hours) + ":" + pad(minutes) + "§6]";
        MutableComponent text = Component.literal(textStr);
        Window window = mc.getWindow();
        int sw = window.getGuiScaledWidth();
        int sh = window.getGuiScaledHeight();
        Font font = mc.font;
        int textW = font.width(text);
        int posX = (sw - textW) / 2;
        int posY = sh - 58;
        graphics.text(font, text, posX, posY, -1, true);
    }

    private static String pad(int n) {
        if (n < 10) {
            return "0" + n;
        }
        return String.valueOf(n);
    }
}
