package com.realmcraft.rts.entity;

public enum UnitClass {
    WORKER(
        "worker", "WorkerNpcEntity", 70f, 5f, 0f,
        1.3f, 0.35f, 35, 0, 0, 10,
        1, false, false, "none", 1.0f
    ),
    SPEARMAN(
        "spearman", "SpearmanNpcEntity", 125f, 14f, 3f,
        1.8f, 0.31f, 40, 0, 20, 0,
        1, false, false, "knight", 1.6f
    ),
    ARCHER(
        "archer", "ArcherNpcEntity", 78f, 16f, 1f,
        11.7f, 0.34f, 55, 0, 10, 15,
        1, true, false, "spearman", 1.25f
    ),
    KNIGHT(
        "knight", "KnightNpcEntity", 240f, 28f, 7f,
        2.0f, 0.44f, 20, 0, 55, 45,
        2, false, false, "archer", 1.5f
    ),
    MAGE(
        "mage", "RuneMageNpcEntity", 95f, 26f, 2f,
        10.8f, 0.30f, 30, 0, 15, 70,
        2, true, true, "none", 1.0f
    ),
    ENGINEER(
        "engineer", "RedstoneEngineerNpcEntity", 115f, 34f, 4f,
        13.6f, 0.28f, 45, 35, 45, 35,
        2, true, true, "building", 2.25f
    );

    public final String id;
    public final String javaClass;
    public final float maxHp;
    public final float damage;
    public final float armor;
    public final float attackRange;
    public final float moveSpeed;
    public final int woodCost;
    public final int stoneCost;
    public final int ironCost;
    public final int goldCost;
    public final int popCost;
    public final boolean ranged;
    public final boolean areaOfEffect;
    public final String bonusTarget;
    public final float bonusMultiplier;

    UnitClass(
        String id, String javaClass, float maxHp, float damage, float armor,
        float attackRange, float moveSpeed, int woodCost, int stoneCost,
        int ironCost, int goldCost, int popCost, boolean ranged, boolean areaOfEffect,
        String bonusTarget, float bonusMultiplier
    ) {
        this.id = id;
        this.javaClass = javaClass;
        this.maxHp = maxHp;
        this.damage = damage;
        this.armor = armor;
        this.attackRange = attackRange;
        this.moveSpeed = moveSpeed;
        this.woodCost = woodCost;
        this.stoneCost = stoneCost;
        this.ironCost = ironCost;
        this.goldCost = goldCost;
        this.popCost = popCost;
        this.ranged = ranged;
        this.areaOfEffect = areaOfEffect;
        this.bonusTarget = bonusTarget;
        this.bonusMultiplier = bonusMultiplier;
    }

    public float computeEffectiveDamage(String targetType, float targetArmor, float techMult) {
        float dmg = this.damage * techMult;
        if (this.bonusTarget.equals(targetType)) {
            dmg *= this.bonusMultiplier;
        }
        return Math.max(2.0f, dmg - targetArmor * 0.65f);
    }
}
