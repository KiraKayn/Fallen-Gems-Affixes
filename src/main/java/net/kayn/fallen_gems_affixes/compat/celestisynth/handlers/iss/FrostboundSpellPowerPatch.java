package net.kayn.fallen_gems_affixes.compat.celestisynth.handlers.iss;

import dev.shadowsoffire.apothic_attributes.modifiers.EntitySlotGroup;
import dev.shadowsoffire.apothic_attributes.modifiers.StackAttributeModifiersEvent;
import net.kayn.fallen_gems_affixes.compat.celestisynth.util.CSItemISSPatch;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import org.thecelestialworkshop.celestisynth.common.item.weapons.FrostboundItem;

public class FrostboundSpellPowerPatch extends CSItemISSPatch {

    public FrostboundSpellPowerPatch(Holder<Attribute> patchedPower, EntitySlotGroup slot, ResourceLocation bonusId) {
        super(patchedPower, slot, bonusId);
    }

    @Override
    protected void applyAttributeModifiers(StackAttributeModifiersEvent event) {
    }

    @Override
    public boolean test(Item item) {
        return item instanceof FrostboundItem;
    }
}
