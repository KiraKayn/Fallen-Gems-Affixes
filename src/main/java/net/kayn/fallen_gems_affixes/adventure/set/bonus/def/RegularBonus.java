package net.kayn.fallen_gems_affixes.adventure.set.bonus.def;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class RegularBonus extends SetBonus {
    public static final Codec<RegularBonus> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetBonus.SetBonusBase.CODEC.fieldOf("base").forGetter(a -> a.data)
    ).apply(inst, RegularBonus::new));

    protected RegularBonus(SetBonusBase data) {
        super(data);
    }

    @Override
    public Codec<? extends SetBonus> getCodec() {
        return CODEC;
    }
}
