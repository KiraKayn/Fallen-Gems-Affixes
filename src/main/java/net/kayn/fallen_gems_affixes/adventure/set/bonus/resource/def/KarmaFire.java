package net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.def;

import com.mojang.serialization.Codec;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;

public class KarmaFire extends BonusResource {

    public static final Codec<KarmaFire> CODEC = BonusResource.ResourceBase.CODEC.xmap(
            KarmaFire::new,
            KarmaFire::getBase
    );
    protected KarmaFire(ResourceBase base) {
        super(base);
    }

    @Override
    public Codec<? extends BonusResource> getCodec() {
        return CODEC;
    }
}
