package net.kayn.fallen_gems_affixes.adventure.set.set_affix;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.SetBonus;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

public record SetAffixBase(BoundHolder<SetBonus> setBonus, BoundHolder<BonusResource> resource) {
    public static final Codec<SetAffixBase> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetBonus.HOLDER_CODEC.fieldOf("set_bonus").forGetter(a -> a.setBonus),
            BonusResource.HOLDER_CODEC.fieldOf("resource").forGetter(a -> a.resource)
    ).apply(inst, SetAffixBase::new));
}
