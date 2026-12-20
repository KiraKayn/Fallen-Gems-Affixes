package net.kayn.fallen_gems_affixes.adventure.set.set_affix;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

public record ItemSetAffixEntry(BoundHolder<SetAffix> affix, float level) {
    public static final ItemSetAffixEntry EMPTY = new ItemSetAffixEntry(Fallen.FGARegistries.SET_AFFIX_REGISTRY.emptyHolder(), 0f);

    public static final Codec<ItemSetAffixEntry> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffix.HOLDER_CODEC.fieldOf("set_affix").forGetter(a -> a.affix),
            Codec.FLOAT.fieldOf("level").forGetter(n -> n.level)
    ).apply(inst, ItemSetAffixEntry::new));

    public static final StreamCodec<? super RegistryFriendlyByteBuf, ItemSetAffixEntry> STREAM_CODEC = StreamCodec.composite(
            Fallen.FGARegistries.SET_AFFIX_REGISTRY.getHolderStreamCodec(),
            ItemSetAffixEntry::affix,
            ByteBufCodecs.FLOAT,
            ItemSetAffixEntry::level,
            ItemSetAffixEntry::new
    );


    public static ItemSetAffixEntry of(SetAffixInstance instance) {
        return new ItemSetAffixEntry(instance.token().getAffix(), instance.level());
    }

    public boolean isValid() {
        return this.affix.isValid() && level > 0f && level <= 2.0f;
    }
}
