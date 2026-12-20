package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece;

import com.mojang.serialization.Codec;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.minecraft.network.chat.Component;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ICodecProvider;

public abstract class BonusPiece implements ICodecProvider<BonusPiece> {

    public static final Codec<BoundHolder<BonusPiece>> HOLDER_CODEC = Codec.lazyInitialized(() -> Fallen.FGARegistries.BONUS_PIECE_REGISTRY.getHolderCodec());

    protected BonusPiece() {}

    public abstract void apply(ResourceInstance resInst);

    public Component getBonusDescription() {
        return Component.empty();
    }
}
