package net.kayn.fallen_gems_affixes.adventure.entity;

import dev.shadowsoffire.apotheosis.loot.LootRarity;
import net.kayn.fallen_gems_affixes.event.ModEvents;
import net.minecraft.core.Holder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ICodecProvider;

import javax.annotation.Nullable;
import java.util.function.BiConsumer;

/**
 * Optional interface for {@link dev.shadowsoffire.apotheosis.affix.Affix} subclasses
 * that need per-tick logic or add one-time attribute modifiers when applied as entity affixes (e.g. speed/armor buffs
 * based on entity state).
 * <p>Standard Affix methods ({@code onHurtE}, {@code doPostAttackE}, {@code doPostHurtE},
 * {@code getDamageBonusE}) are called automatically by {@link ModEvents.EntityAffixEventHandler}
 * for all entity affixes — this interface is needed for tick-level effects or one-time attribute modifiers.</p>
 */
public interface EntityAffixBehavior extends ICodecProvider<EntityAffixBehavior> {

    /**
     * Tick interval between calls. Defaults to every 5 ticks (4×/second).
     */
    default int getTickInterval() {
        return 5;
    }

    default void onTickE(EntityAffixInstance inst) {
    }

    default float onHurtE(EntityAffixInstance inst, DamageSource src, float amount) {
        return amount;
    }


    default boolean onApothCritStartE(LivingEntity target, LivingEntity attacker, DamageSource source, boolean hasVanillaCrit) {
        return true;
    }

    default float onHitE(EntityAffixInstance inst, Entity target, float damage) {
        return damage;
    }

    default void doPostHurtE(EntityAffixInstance inst, @Nullable DamageSource attacker) {
    }

    default void onDeathE(EntityAffixInstance inst, DamageSource src) {
    }

    default void addModifiers(ItemStack empty, LootRarity lootRarity, float level, EquipmentSlot slot, BiConsumer<Holder<Attribute>, AttributeModifier> o) {};
}