package net.kayn.fallen_gems_affixes.adventure.set.bonus.def;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ICodecProvider;

import java.util.Comparator;
import java.util.List;

public abstract class SetBonus implements ICodecProvider<SetBonus> {
    protected final SetBonusBase data;
    public static final Codec<BoundHolder<SetBonus>> HOLDER_CODEC = Codec.lazyInitialized(() -> Fallen.FGARegistries.SET_BONUS_REGISTRY.getHolderCodec());

    protected SetBonus(SetBonusBase data) {
        this.data = data;
    }

    public SetBonusBase getBase() {
        return data;
    }

    public record SetBonusBase(List<PieceAndTier> byThreshold, List<PieceAndTier> byPriority) {
        public static final Codec<SetBonusBase> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        PieceAndTier.CODEC.listOf().fieldOf("thresholds").forGetter(a -> a.byThreshold)
                ).apply(inst, t -> {
                    Comparator<PieceAndTier> comparator = Comparator.comparing(a -> a.priority);
                    Comparator<PieceAndTier> comparator2 = Comparator.comparing(a -> a.count);
                    var byThreshold = t.stream().sorted(comparator2).toList();
                    var byPriority = t.stream().sorted(comparator.reversed()).toList();
                    return new SetBonusBase(byThreshold, byPriority);
                }));
    }

    public record PieceAndTier(BoundHolder<BonusPiece> piece, int count, int priority) {
        public static final Codec<PieceAndTier> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        BonusPiece.HOLDER_CODEC.fieldOf("piece").forGetter(a -> a.piece),
                        Codec.INT.fieldOf("threshold").forGetter(a -> a.count),
                        Codec.INT.optionalFieldOf("priority", 100).forGetter(a -> a.priority)
                ).apply(inst, PieceAndTier::new));
    }
}
