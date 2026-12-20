package net.kayn.fallen_gems_affixes.compat.celestisynth.util;

import dev.shadowsoffire.apothic_attributes.api.ALObjects;
import dev.shadowsoffire.apothic_attributes.modifiers.StackAttributeModifiersEvent;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.compat.celestisynth.handlers.iss.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public class CSItemISSFactory {
    Item item;
    @Nullable CSItemISSPatch patch = null;
    public static final ResourceLocation CRESCENTIA_BONUS = FallenGemsAffixes.id( "crescentia_bonus");
    public static final ResourceLocation SOLARIS_BONUS = FallenGemsAffixes.id( "solaris_bonus");
    public static final ResourceLocation POLTERGEIST_BONUS = FallenGemsAffixes.id( "poltergeist_bonus");
    public static final ResourceLocation RAINFALL_BONUS = FallenGemsAffixes.id( "rainfall_bonus");
    public static final ResourceLocation KERES_BONUS = FallenGemsAffixes.id( "keres_bonus");
    public static final ResourceLocation AQUAFLORA_BONUS = FallenGemsAffixes.id("aquaflora_bonus");
    public static final ResourceLocation BREEZEBREAKER_BONUS = FallenGemsAffixes.id( "breezebreaker_bonus");
    public static final ResourceLocation FROSTBOUND_BONUS = FallenGemsAffixes.id( "frostbound_bonus");

    public static final Set<CSItemISSPatch> ALL_PATCHES = Set.of(
            new AquafloraSpellPowerPatch(
                    AttributeRegistry.NATURE_SPELL_POWER,
                    ALObjects.EquipmentSlotGroups.MAINHAND,
                    AQUAFLORA_BONUS
            ),
            new BreezebreakerSpellPowerPatch(
                    AttributeRegistry.EVOCATION_SPELL_POWER,
                    ALObjects.EquipmentSlotGroups.MAINHAND,
                    BREEZEBREAKER_BONUS
            ),
            new CrescentiaSpellPowerPatch(
                    AttributeRegistry.ENDER_SPELL_POWER,
                    ALObjects.EquipmentSlotGroups.MAINHAND,
                    CRESCENTIA_BONUS
            ),
            new FrostboundSpellPowerPatch(
                    AttributeRegistry.ICE_SPELL_POWER,
                    ALObjects.EquipmentSlotGroups.MAINHAND,
                    FROSTBOUND_BONUS
            ),
            new KeresSpellPowerPatch(
                    AttributeRegistry.BLOOD_SPELL_POWER,
                    ALObjects.EquipmentSlotGroups.MAINHAND,
                    KERES_BONUS
            ),
            new PoltergeistSpellPowerPatch(
                    AttributeRegistry.ELDRITCH_SPELL_POWER,
                    ALObjects.EquipmentSlotGroups.MAINHAND,
                    POLTERGEIST_BONUS
            ),
            new RainfallSpellPowerPatch(
                    AttributeRegistry.LIGHTNING_SPELL_POWER,
                    ALObjects.EquipmentSlotGroups.MAINHAND,
                    RAINFALL_BONUS
            ),
            new SolarisSpellPowerPatch(
                    AttributeRegistry.FIRE_SPELL_POWER,
                    ALObjects.EquipmentSlotGroups.MAINHAND,
                    SOLARIS_BONUS
            )
    );

    private CSItemISSFactory(Item item) {
        this.item = item;
        this.init();
    }

    private void init() {
        for (CSItemISSPatch patch : ALL_PATCHES) {
            if (patch.test(item)) {
                this.patch = patch;
                return;
            }
        }
    }

    public static CSItemISSFactory of(Item item) {
        return new CSItemISSFactory(item);
    }

    public float modifyDamage(DamageSource source, LivingEntity attacker, float damage) {
        if (this.patch == null) return damage;
        return this.patch.modifyDamageBySpellPower(source, attacker, damage);
    }
    public void applyAttributeModifiers(StackAttributeModifiersEvent event) {
        if (this.patch == null) return;
        this.patch.applyAttributeModifiers(event);
    }
}
