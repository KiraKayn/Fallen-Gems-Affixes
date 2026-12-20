package net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus;

import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.Purity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;

public interface IDamageOrResistanceBonus {
    @NotNull
    BonusType getBonusType();

    @NotNull
    BonusName getBonusName();

    default float onHurt(GemInstance inst, DamageSource src, LivingEntity victim, float amount) {
        if (!(src.getEntity() instanceof LivingEntity attacker)) return amount;
        float multiplier = 1.0f;
        float divider = 1.0f;

        switch (this.getBonusType()) {
            case RESISTANCE -> {
                if (checkCondition(attacker, victim, src, IDamageOrResistanceBonus.BonusType.RESISTANCE)) {
                    divider *= this.getValue(IDamageOrResistanceBonus.BonusType.RESISTANCE, inst.purity(), 0f);
                }
            }
            case BOTH -> {
                if (checkCondition(attacker, victim, src, IDamageOrResistanceBonus.BonusType.DAMAGE)) {
                    multiplier *= this.getValue(IDamageOrResistanceBonus.BonusType.DAMAGE, inst.purity(), 0f);
                } else if (checkCondition(attacker, victim, src, IDamageOrResistanceBonus.BonusType.RESISTANCE)) {
                    divider *= this.getValue(IDamageOrResistanceBonus.BonusType.RESISTANCE, inst.purity(), 0f);
                }
            }
        }

        return amount * multiplier / divider;
    }

    float getValue(BonusType type, Purity purity, float level);

    boolean checkCondition(LivingEntity attacker, LivingEntity target, DamageSource damageSource, BonusType type);

    boolean supports(Purity purity);

    enum BonusType {
        DAMAGE,
        RESISTANCE,
        BOTH;
    }
    enum BonusName {
        BOSS,
        HYDRA,
        WET,
        DRAGON
    }
}
