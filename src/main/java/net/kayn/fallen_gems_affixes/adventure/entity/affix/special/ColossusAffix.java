package net.kayn.fallen_gems_affixes.adventure.entity.affix.special;

import com.mojang.serialization.Codec;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixHelper;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixInstance;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.EntityAffix;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;

public class ColossusAffix extends EntityAffix {

    public static final ResourceLocation TYPE =
            ResourceLocation.fromNamespaceAndPath("fallen_gems_affixes", "colossus");

    public static final Codec<ColossusAffix> CODEC = Codec.unit(ColossusAffix::new);


    @Override
    public float onHurtE(EntityAffixInstance inst, DamageSource src, float amount) {
        return super.onHurtE(inst, src, amount);
    }

    @Override
    public boolean onApothCritStartE(LivingEntity target, LivingEntity attacker, DamageSource source, boolean hasVanillaCrit) {
        return false;
    }

    public static void blockVanillaCrit(CriticalHitEvent e) {
        if (!(e.getTarget() instanceof LivingEntity target)) return;
        if (!hasColossus(target)) return;

        e.setCriticalHit(false);
        e.setDamageMultiplier(1.0F);
    }

    public static boolean hasColossus(LivingEntity entity) {
        return EntityAffixHelper.getAffixes(entity).values().stream()
                .anyMatch(r -> r.afx() instanceof ColossusAffix);
    }

    @Override public ResourceLocation getType()               { return TYPE; }
    @Override public Codec<? extends EntityAffix> getCodec()  { return CODEC; }
}