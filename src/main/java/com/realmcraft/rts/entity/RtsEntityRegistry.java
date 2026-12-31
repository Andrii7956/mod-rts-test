package com.realmcraft.rts.entity;

import com.realmcraft.rts.RealmcraftRtsMod;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

import java.util.EnumMap;
import java.util.Map;

public final class RtsEntityRegistry {
    public static final Map<UnitClass, EntityType<RtsNpcEntity>> TYPES = new EnumMap<>(UnitClass.class);

    public static void registerAll() {
        for (UnitClass cls : UnitClass.values()) {
            EntityType<RtsNpcEntity> type = Registry.register(
                Registries.ENTITY_TYPE,
                RealmcraftRtsMod.id(cls.id),
                EntityType.Builder.create(RtsNpcEntity::new, SpawnGroup.CREATURE)
                    .dimensions(cls == UnitClass.KNIGHT ? 0.85f : 0.65f, cls == UnitClass.KNIGHT ? 2.15f : 1.9f)
                    .maxTrackingRange(4)
                    .trackingTickInterval(3)
                    .build()
            );
            TYPES.put(cls, type);
            FabricDefaultAttributeRegistry.register(type, RtsNpcEntity.createRtsAttributes(cls));
        }
    }
}
