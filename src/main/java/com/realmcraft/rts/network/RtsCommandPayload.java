package com.realmcraft.rts.network;

import com.realmcraft.rts.RealmcraftRtsMod;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.math.BlockPos;

import java.util.ArrayList;
import java.util.List;

public record RtsCommandPayload(
    String action,
    BlockPos target,
    List<Integer> unitIds,
    String extra
) implements CustomPayload {
    public static final Id<RtsCommandPayload> ID = new Id<>(RealmcraftRtsMod.id("rts_command"));

    public static final PacketCodec<RegistryByteBuf, RtsCommandPayload> CODEC = PacketCodec.tuple(
        PacketCodecs.STRING, RtsCommandPayload::action,
        BlockPos.PACKET_CODEC, RtsCommandPayload::target,
        PacketCodecs.collection(ArrayList::new, PacketCodecs.VAR_INT), RtsCommandPayload::unitIds,
        PacketCodecs.STRING, RtsCommandPayload::extra,
        RtsCommandPayload::new
    );

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
