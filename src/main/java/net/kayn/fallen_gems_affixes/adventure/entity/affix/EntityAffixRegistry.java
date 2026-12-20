package net.kayn.fallen_gems_affixes.adventure.entity.affix;

import com.google.common.base.Predicates;
import com.mojang.serialization.Codec;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.affix.special.AdaptiveAffix;
import net.kayn.fallen_gems_affixes.adventure.affix.special.AfflictedAffix;
import net.kayn.fallen_gems_affixes.adventure.affix.special.BerserkerAffix;
import net.kayn.fallen_gems_affixes.adventure.affix.special.FortifyAffix;
import net.kayn.fallen_gems_affixes.adventure.entity.EntityAffixBehavior;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.special.*;
import net.kayn.fallen_gems_affixes.util.CodecUtil;
import net.rtxyd.fallen.lib.runtime.forgemod.network.DefaultPacketBoundRegistry;

public final class EntityAffixRegistry extends DefaultPacketBoundRegistry<EntityAffixBehavior> {

    public EntityAffixRegistry() {
        super(FallenGemsAffixes.LOGGER, "entity_affixes", "type", Predicates.alwaysTrue(), true, false);
    }

    @Override
    protected void registerBuiltinCodecs() {
        registerCodec(PackLeaderAffix.TYPE, PackLeaderAffix.CODEC);
        registerCodec(SoulDrainAffix.TYPE, SoulDrainAffix.CODEC);
        registerCodec(ShadowStepAffix.TYPE, ShadowStepAffix.CODEC);
        registerCodec(ArcaneShieldAffix.TYPE, ArcaneShieldAffix.CODEC);
        registerCodec(EnrageAffix.TYPE, EnrageAffix.CODEC);
        registerCodec(ThornsAffix.TYPE, ThornsAffix.CODEC);
        registerCodec(RegenerationAffix.TYPE, RegenerationAffix.CODEC);
        registerCodec(PhaseAffix.TYPE, PhaseAffix.CODEC);
        registerCodec(FearAuraAffix.TYPE, FearAuraAffix.CODEC);
        registerCodec(UndyingAffix.TYPE, UndyingAffix.CODEC);
        registerCodec(ExecutionerAffix.TYPE, ExecutionerAffix.CODEC);
        registerCodec(ColossusAffix.TYPE, ColossusAffix.CODEC);
        registerCodec(OverloadAffix.TYPE, OverloadAffix.CODEC);
        registerCodec(PredatorAffix.TYPE, PredatorAffix.CODEC);
        registerCodec(ApexAffix.TYPE, ApexAffix.CODEC);
        registerCodec(HunterAffix.TYPE, HunterAffix.CODEC);
        // special from affix
        registerCodec(AdaptiveAffix.TYPE, AdaptiveAffix.CODEC);
        registerCodec(AfflictedAffix.TYPE, AfflictedAffix.CODEC);
        registerCodec(BerserkerAffix.TYPE, BerserkerAffix.CODEC);
        registerCodec(FortifyAffix.TYPE, FortifyAffix.CODEC);
        // TODO: Remove the warning
        registerCodec(FallenGemsAffixes.id("con_affix_type"), (Codec<? extends EntityAffixBehavior>)(Object) CodecUtil.CONDITIONAL_AFFIX_TYPE_CODEC);
    }
}