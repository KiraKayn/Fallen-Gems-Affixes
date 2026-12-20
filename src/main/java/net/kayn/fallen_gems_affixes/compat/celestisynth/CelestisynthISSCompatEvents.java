package net.kayn.fallen_gems_affixes.compat.celestisynth;

import dev.shadowsoffire.apothic_attributes.modifiers.StackAttributeModifiersEvent;
import net.kayn.fallen_gems_affixes.compat.celestisynth.util.CSItemISSFactory;
import net.kayn.fallen_gems_affixes.config.ModConfig;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import org.thecelestialworkshop.celestisynth.common.registry.CSTags;

public class CelestisynthISSCompatEvents {
    @SubscribeEvent
    public void modifyDamageBySpellPower(LivingIncomingDamageEvent event) {
        if (!ModConfig.ENABLE_SPELL_POWER_PATCH.get()) return;
        DamageSource source = event.getSource();
        if (!source.is(CSTags.DamageTypes.IS_CELESTIAL_ATTACK)) return;
        if (!(source.getEntity() instanceof LivingEntity living)) return;
        Item item = living.getMainHandItem().getItem();
        CSItemISSFactory factory = CSItemISSFactory.of(item);
        event.setAmount(factory.modifyDamage(source, living,  event.getAmount()));
    }

    @SubscribeEvent
    public void applyISSModifiers(StackAttributeModifiersEvent event) {
        if (!ModConfig.ENABLE_CELESTISYNTH_ATTRIBUTES.get()) return;
        ItemStack stack = event.getItemStack();
        CSItemISSFactory factory = CSItemISSFactory.of(stack.getItem());
        factory.applyAttributeModifiers(event);
    }
}
