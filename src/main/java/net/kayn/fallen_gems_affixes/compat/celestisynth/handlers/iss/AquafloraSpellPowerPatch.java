package net.kayn.fallen_gems_affixes.compat.celestisynth.handlers.iss;

import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import dev.shadowsoffire.apothic_attributes.modifiers.EntitySlotGroup;
import dev.shadowsoffire.apothic_attributes.modifiers.StackAttributeModifiersEvent;
import net.kayn.fallen_gems_affixes.compat.celestisynth.util.CSItemISSPatch;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import org.thecelestialworkshop.celestisynth.common.item.weapons.AquafloraItem;

public class AquafloraSpellPowerPatch extends CSItemISSPatch {

    public AquafloraSpellPowerPatch(Holder<Attribute> patchedPower, EntitySlotGroup slot, ResourceLocation bonusId) {
        super(patchedPower, slot, bonusId);
    }

    @Override
    public void applyAttributeModifiers(StackAttributeModifiersEvent event) {
        event.addModifier(mainPower, new AttributeModifier(bonusId, 0.10, AttributeModifier.Operation.ADD_MULTIPLIED_BASE), ALObjects.EquipmentSlotGroups.MAINHAND);
    }

    @Override
    public boolean test(Item item) {
        return item instanceof AquafloraItem;
    }
}
