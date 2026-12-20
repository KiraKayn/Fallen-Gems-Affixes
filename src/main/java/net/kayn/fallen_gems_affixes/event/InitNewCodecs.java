package net.kayn.fallen_gems_affixes.event;

import dev.shadowsoffire.apotheosis.affix.AffixRegistry;
import dev.shadowsoffire.apotheosis.loot.LootRule;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.affix.*;
import net.kayn.fallen_gems_affixes.adventure.affix.special.AdaptiveAffix;
import net.kayn.fallen_gems_affixes.adventure.affix.special.AfflictedAffix;
import net.kayn.fallen_gems_affixes.adventure.affix.special.BerserkerAffix;
import net.kayn.fallen_gems_affixes.adventure.affix.special.FortifyAffix;
import net.kayn.fallen_gems_affixes.adventure.socket.gem.bonus.*;
import net.kayn.fallen_gems_affixes.loot.SetAffixLootRule;
import net.kayn.fallen_gems_affixes.util.CodecUtil;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

public class InitNewCodecs {
    @SubscribeEvent
    public static void init(FMLCommonSetupEvent e) {
        e.enqueueWork(() -> {

            LootRule.CODEC.register(FallenGemsAffixes.id("set_affix"), SetAffixLootRule.CODEC);
            //Gem Bonus
            GemBonus.CODEC.register(FallenGemsAffixes.id("multi_effect"), MultiEffectBonus.CODEC);
            GemBonus.CODEC.register(FallenGemsAffixes.id("attribute_effect"), AttributeEffectBonus.CODEC);
            GemBonus.CODEC.register(FallenGemsAffixes.id("permanent_effect"), PermanentEffectBonus.CODEC);
            GemBonus.CODEC.register(FallenGemsAffixes.id("boss_slayer"), BossSlayerBonus.CODEC);
            GemBonus.CODEC.register(FallenGemsAffixes.id("boss_resistance"), BossResistanceBonus.CODEC);
            GemBonus.CODEC.register(FallenGemsAffixes.id("dragon_resistance"), DragonResistanceBonus.CODEC);
            GemBonus.CODEC.register(FallenGemsAffixes.id("dragon_slayer"), DragonSlayerBonus.CODEC);
            GemBonus.CODEC.register(FallenGemsAffixes.id("hydra"), HydraBonus.CODEC);
            GemBonus.CODEC.register(FallenGemsAffixes.id("wet_damage"), WetDamageBonus.CODEC);
            GemBonus.CODEC.register(FallenGemsAffixes.id("wet_resistance"), WetResistanceBonus.CODEC);
            GemBonus.CODEC.register(FallenGemsAffixes.id("echoing_strike"), EchoingStrikeBonus.CODEC);
            GemBonus.CODEC.register(FallenGemsAffixes.id("con_cat_bonus"), CodecUtil.CONDITIONAL_CAT_CODEC);

            //Affixes
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("con_affix_type"), CodecUtil.CONDITIONAL_AFFIX_TYPE_CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("adaptive"), AdaptiveAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("afflicted"), AfflictedAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("berserker"), BerserkerAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("chain_shot"), ChainShotAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("homing"), HomingAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("momentum"), MomentumAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("multi_shot"), MultiShotAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("piercing_arrow"), PiercingArrowAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("true_shot"), TrueShotAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("feast"), FeastAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("prospector"), ProspectorAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("shield_guard"), ShieldGuardAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("socket_bonus"), SocketBonusAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("soulbound"), SoulboundAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("enchant_boost"), EnchantBoostAffix.CODEC);
            AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("fortify"), FortifyAffix.CODEC);

            //ISS
            if (ModList.get().isLoaded("irons_spellbooks")) {
                GemBonus.CODEC.register(FallenGemsAffixes.id("spell_effect"), SpellEffectBonus.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("adaptive_spell_power"), AdaptiveSpellPowerAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("spell_effect"), SpellEffectAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("spell_cast"), SpellCastAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("cooldown_reset"), CooldownResetAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("chain_cast"), ChainCastAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("mana_cost"), ManaCostAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("mana_block"), ManaBlockAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("mana_damage"), ManaDamageAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("mana_leech"), ManaLeechAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("mana_return"), ManaReturnAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("mana_shield"), ManaShieldAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("spell_focus"), SpellFocusAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("spellblade"), SpellbladeAffix.CODEC);
                AffixRegistry.INSTANCE.registerCodec(FallenGemsAffixes.id("concentration"), ConcentrationAffix.CODEC);

                GemBonus.CODEC.register(ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "void_hunter"), VoidHunterBonus.CODEC);
                GemBonus.CODEC.register(ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "spell_echo"), SpellEchoBonus.CODEC);
                GemBonus.CODEC.register(ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "arrow_tele_slash"), ArrowTeleSlashBonus.CODEC);
                GemBonus.CODEC.register(ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "blood_eruption"), BloodEruptionBonus.CODEC);
                GemBonus.CODEC.register(ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "holy_wrath"), HolyWrathBonus.CODEC);
                GemBonus.CODEC.register(ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "holy_mark"), HolyMarkBonus.CODEC);
                GemBonus.CODEC.register(ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "blood_nova"), BloodNovaBonus.CODEC);
            }
        });
    }
}