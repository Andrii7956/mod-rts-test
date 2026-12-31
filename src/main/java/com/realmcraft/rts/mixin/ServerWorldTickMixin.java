package com.realmcraft.rts.mixin;

import com.realmcraft.rts.RealmcraftRtsMod;
import com.realmcraft.rts.entity.RtsNpcEntity;
import net.minecraft.server.world.ServerWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;

@Mixin(ServerWorld.class)
public class ServerWorldTickMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void realmcraft$rebuildSpatialIndex(BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
        if (!RealmcraftRtsMod.SPATIAL_HASH_ENABLED) return;
        ServerWorld world = (ServerWorld) (Object) this;
        List<RtsNpcEntity> units = new ArrayList<>();
        for (var entity : world.iterateEntities()) {
            if (entity instanceof RtsNpcEntity npc && npc.isAlive()) {
                units.add(npc);
            }
        }
        RealmcraftRtsMod.SPATIAL_HASH.rebuild(units);
    }
}
