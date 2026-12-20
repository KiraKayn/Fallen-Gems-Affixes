package net.kayn.fallen_gems_affixes.compat.celestisynth.handlers.iss;

import dev.shadowsoffire.apothic_attributes.modifiers.EntitySlotGroup;
import dev.shadowsoffire.apothic_attributes.modifiers.StackAttributeModifiersEvent;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.kayn.fallen_gems_affixes.compat.celestisynth.util.CSItemISSPatch;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import org.thecelestialworkshop.celestisynth.common.item.weapons.PoltergeistItem;

public class PoltergeistSpellPowerPatch extends CSItemISSPatch {

    public PoltergeistSpellPowerPatch(Holder<Attribute> patchedPower, EntitySlotGroup slot, ResourceLocation bonusId) {
        super(patchedPower, slot, bonusId);
    }

    @Override
    protected void applyAttributeModifiers(StackAttributeModifiersEvent event) {
        event.addModifier(AttributeRegistry.ENDER_SPELL_POWER, new AttributeModifier(bonusId, -0.15, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), slot);
        event.addModifier(AttributeRegistry.ENDER_MAGIC_RESIST, new AttributeModifier(bonusId, -0.15, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), slot);
        event.addModifier(AttributeRegistry.ELDRITCH_SPELL_POWER, new AttributeModifier(bonusId, 0.20, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), slot);
        event.addModifier(AttributeRegistry.ELDRITCH_MAGIC_RESIST, new AttributeModifier(bonusId, 0.20, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), slot);
    }

    @Override
    public boolean test(Item item) {
        return item instanceof PoltergeistItem;
    }
}
