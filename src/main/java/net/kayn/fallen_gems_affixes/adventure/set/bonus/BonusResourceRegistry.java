package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import com.google.common.base.Predicates;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.def.BastionOrb;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.def.Focus;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.def.KarmaFire;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.def.ShadowClone;
import net.rtxyd.fallen.lib.runtime.forgemod.network.DefaultPacketBoundRegistry;

public class BonusResourceRegistry extends DefaultPacketBoundRegistry<BonusResource> {
    public BonusResourceRegistry() {
        super(FallenGemsAffixes.LOGGER, "set_features/bonus_resources", "type", Predicates.alwaysTrue(), true, false);
    }

    @Override
    protected void registerBuiltinCodecs() {
        this.registerCodec(FallenGemsAffixes.id("bastion_orb"), BastionOrb.CODEC);
        this.registerCodec(FallenGemsAffixes.id("focus"), Focus.CODEC);
        this.registerCodec(FallenGemsAffixes.id("shadow_clone"), ShadowClone.CODEC);
        this.registerCodec(FallenGemsAffixes.id("karma_fire"), KarmaFire.CODEC);
    }
}
