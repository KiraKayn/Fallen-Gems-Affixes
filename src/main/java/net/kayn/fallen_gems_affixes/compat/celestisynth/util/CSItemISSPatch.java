package net.kayn.fallen_gems_affixes.compat.celestisynth.util;

import dev.shadowsoffire.apothic_attributes.modifiers.EntitySlotGroup;
import dev.shadowsoffire.apothic_attributes.modifiers.StackAttributeModifiersEvent;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.item.Item;

public abstract class CSItemISSPatch {
    public final Holder<Attribute> mainPower;
    public final EntitySlotGroup slot;
    public final ResourceLocation bonusId;

    public CSItemISSPatch(Holder<Attribute> patchedPower, EntitySlotGroup slot, ResourceLocation bonusId) {
        this.mainPower = patchedPower;
        this.slot = slot;
        this.bonusId = bonusId;
    }

    protected abstract void applyAttributeModifiers(StackAttributeModifiersEvent event);

    protected float modifyDamageBySpellPower(DamageSource source, LivingEntity attacker, float damage) {
        AttributeInstance instance = attacker.getAttribute(mainPower);
        if (instance == null) return damage;

        double value = instance.getValue();
        if (value <= 0) return damage;

        return damage + damage * (float) value;
    }

    protected abstract boolean test(Item item);

    enum Type {
        AQUA_FLORA,
        BREEZE_BREAKER,
        CRESCENTIA,
        FROSTBOUND,
        KERES,
        POLTERGEIST,
        SOLARIS
    }
}
