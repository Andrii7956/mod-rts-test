package com.realmcraft.rts.client;

import com.realmcraft.rts.network.WorldMapSyncPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class RealmcraftRtsClient implements ClientModInitializer {
    public static KeyBinding OPEN_WORLD_MAP;
    public static KeyBinding OPEN_TECH_TREE;
    public static KeyBinding OPEN_QUESTS;

    @Override
    public void onInitializeClient() {
        OPEN_WORLD_MAP = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.realmcraft_rts.world_map", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_M, "key.categories.realmcraft_rts"
        ));
        OPEN_TECH_TREE = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.realmcraft_rts.tech_tree", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_T, "key.categories.realmcraft_rts"
        ));
        OPEN_QUESTS = KeyBindingHelper.registerKeyBinding(new KeyBinding(
            "key.realmcraft_rts.quests", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_Q, "key.categories.realmcraft_rts"
        ));

        ClientPlayNetworking.registerGlobalReceiver(WorldMapSyncPayload.ID, (payload, ctx) -> {
            ctx.client().execute(() -> RtsHudRenderer.updateSnapshot(payload.activeUnits(), payload.serverTps()));
        });

        HudRenderCallback.EVENT.register(new RtsHudRenderer());
    }
}
