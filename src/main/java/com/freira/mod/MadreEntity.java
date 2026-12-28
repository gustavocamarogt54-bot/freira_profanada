package com.freira.mod;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Versao mais forte, invocada pelo ritual. */
public class MadreEntity extends FreiraEntity {
    public MadreEntity(EntityType<? extends Monster> tipo, Level level) {
        super(tipo, level);
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(120.0);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(12.0);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.37);
        setHealth(getMaxHealth());
    }

    @Override
    public float escala() {
        return 1.3F;
    }
}
