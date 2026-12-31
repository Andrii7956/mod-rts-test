package com.realmcraft.rts.network;

import com.realmcraft.rts.RealmcraftRtsMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;

public record WorldMapSyncPayload(
    int activeUnits,
    float serverTps,
    boolean deltaCompressed,
    String regionsJson
) implements CustomPayload {
    public static final Id<WorldMapSyncPayload> ID = new Id<>(RealmcraftRtsMod.id("world_sync"));

    public static final PacketCodec<RegistryByteBuf, WorldMapSyncPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.VAR_INT, WorldMapSyncPayload::activeUnits,
        PacketCodecs.FLOAT, WorldMapSyncPayload::serverTps,
        PacketCodecs.BOOL, WorldMapSyncPayload::deltaCompressed,
        PacketCodecs.STRING, WorldMapSyncPayload::regionsJson,
        WorldMapSyncPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
