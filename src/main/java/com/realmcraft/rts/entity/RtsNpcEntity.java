package com.realmcraft.rts.entity;

import com.realmcraft.rts.RealmcraftRtsMod;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.UUID;

public class RtsNpcEntity extends PathAwareEntity {
    private UnitClass unitClass = UnitClass.SPEARMAN;
    private UUID commanderId;
    private int squadId = -1;
    private int factionId = 0; // 0 = Alliance, 1 = Dominion
    private BlockPos orderTarget;
    private boolean attackMoveOrder = false;
    private int aiTickCounter = 0;

    public RtsNpcEntity(EntityType<? extends PathAwareEntity> type, World world) {
        super(type, world);
    }

    public static DefaultAttributeContainer.Builder createRtsAttributes(UnitClass cls) {
        return PathAwareEntity.createMobAttributes()
            .add(EntityAttributes.GENERIC_MAX_HEALTH, cls.maxHp)
            .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, cls.moveSpeed)
            .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, cls.damage)
            .add(EntityAttributes.GENERIC_ARMOR, cls.armor)
            .add(EntityAttributes.GENERIC_FOLLOW_RANGE, Math.max(24.0, cls.attackRange + 8.0));
    }

    public void configure(UnitClass cls, UUID owner, int faction, int squad) {
        this.unitClass = cls;
        this.commanderId = owner;
        this.factionId = faction;
        this.squadId = squad;
        var maxHpAttr = this.getAttributeInstance(EntityAttributes.GENERIC_MAX_HEALTH);
        if (maxHpAttr != null) {
            maxHpAttr.setBaseValue(cls.maxHp);
            this.setHealth(cls.maxHp);
        }
    }

    public void issueMoveOrder(BlockPos target, boolean attackMove) {
        this.orderTarget = target;
        this.attackMoveOrder = attackMove;
        this.getNavigation().startMovingTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.05);
    }

    @Override
    public void tickMovement() {
        super.tickMovement();
        if (this.getWorld().isClient) return;

        // Offscreen AI culling + TickBudget throttle for massive battles
        aiTickCounter++;
        if (true && this.getWorld().getClosestPlayer(this, 64.0) == null) {
            if (aiTickCounter % (4 * 2) != 0) return;
        } else if (aiTickCounter % 4 != 0) {
            return;
        }

        if (RealmcraftRtsMod.SPATIAL_HASH_ENABLED) {
            var nearest = RealmcraftRtsMod.SPATIAL_HASH.findNearestEnemy(this, unitClass.attackRange + 6.0);
            if (nearest != null && (attackMoveOrder || orderTarget == null)) {
                this.setTarget(nearest);
            }
        }
    }

    public UnitClass getUnitClass() { return unitClass; }
    public int getFactionId() { return factionId; }
    public int getSquadId() { return squadId; }
    public UUID getCommanderId() { return commanderId; }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putString("UnitClass", unitClass.id);
        nbt.putInt("FactionId", factionId);
        nbt.putInt("SquadId", squadId);
        if (commanderId != null) nbt.putUuid("CommanderId", commanderId);
        if (orderTarget != null) nbt.putLong("OrderTarget", orderTarget.asLong());
        nbt.putBoolean("AttackMove", attackMoveOrder);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        String clsId = nbt.getString("UnitClass");
        for (UnitClass c : UnitClass.values()) {
            if (c.id.equals(clsId)) this.unitClass = c;
        }
        this.factionId = nbt.getInt("FactionId");
        this.squadId = nbt.getInt("SquadId");
        if (nbt.containsUuid("CommanderId")) this.commanderId = nbt.getUuid("CommanderId");
        if (nbt.contains("OrderTarget")) this.orderTarget = BlockPos.fromLong(nbt.getLong("OrderTarget"));
        this.attackMoveOrder = nbt.getBoolean("AttackMove");
    }
}
