package com.realmcraft.rts.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;

public class RtsHudRenderer implements HudRenderCallback {
    private static int activeUnits = 0;
    private static float serverTps = 20.0f;

    public static void updateSnapshot(int units, float tps) {
        activeUnits = units;
        serverTps = tps;
    }

    @Override
    public void onHudRender(DrawContext ctx, RenderTickCounter tickCounter) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.options.hudHidden) return;
        String label = String.format("Realmcraft RTS · Юніти: %d · TPS: %.1f", activeUnits, serverTps);
        ctx.drawTextWithShadow(client.textRenderer, label, 10, 10, 0xFFE6B34D);
    }
}
