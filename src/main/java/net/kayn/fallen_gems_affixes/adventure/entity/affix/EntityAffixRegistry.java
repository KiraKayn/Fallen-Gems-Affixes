package net.kayn.fallen_gems_affixes.adventure.entity.affix;

import com.google.common.base.Predicates;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.entity.affix.special.*;
import net.rtxyd.fallen.lib.runtime.forgemod.network.DefaultPacketBoundRegistry;

public final class EntityAffixRegistry extends DefaultPacketBoundRegistry<EntityAffix> {

    public EntityAffixRegistry() {
        super(FallenGemsAffixes.LOGGER, "entity_affixes", "type", Predicates.alwaysTrue(), true, true);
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
    }

    @Override
    public void beginReload() {

    }
}