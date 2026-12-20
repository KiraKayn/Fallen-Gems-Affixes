package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import com.google.common.base.Predicates;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.colossus_piece.ColossusTier1;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.colossus_piece.ColossusTier2;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.colossus_piece.ColossusTier3;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.colossus_piece.ColossusTier4;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.deadeye_piece.DeadeyeTier1;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.deadeye_piece.DeadeyeTier2;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.deadeye_piece.DeadeyeTier3;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.deadeye_piece.DeadeyeTier4;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.trickster_piece.TricksterTier1;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.trickster_piece.TricksterTier2;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.trickster_piece.TricksterTier3;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.trickster_piece.TricksterTier4;
import net.rtxyd.fallen.lib.runtime.forgemod.network.DefaultPacketBoundRegistry;

public class BonusPieceRegistry extends DefaultPacketBoundRegistry<BonusPiece> {
    public BonusPieceRegistry() {
        super(FallenGemsAffixes.LOGGER, "set_features/bonus_pieces", "type", Predicates.alwaysTrue(), true, false);
    }

    @Override
    protected void registerBuiltinCodecs() {
        registerCodec(FallenGemsAffixes.id("colossus_tier1"), ColossusTier1.CODEC);
        registerCodec(FallenGemsAffixes.id("colossus_tier2"), ColossusTier2.CODEC);
        registerCodec(FallenGemsAffixes.id("colossus_tier3"), ColossusTier3.CODEC);
        registerCodec(FallenGemsAffixes.id("colossus_tier4"), ColossusTier4.CODEC);

        registerCodec(FallenGemsAffixes.id("deadeye_tier1"), DeadeyeTier1.CODEC);
        registerCodec(FallenGemsAffixes.id("deadeye_tier2"), DeadeyeTier2.CODEC);
        registerCodec(FallenGemsAffixes.id("deadeye_tier3"), DeadeyeTier3.CODEC);
        registerCodec(FallenGemsAffixes.id("deadeye_tier4"), DeadeyeTier4.CODEC);

        registerCodec(FallenGemsAffixes.id("trickster_tier1"), TricksterTier1.CODEC);
        registerCodec(FallenGemsAffixes.id("trickster_tier2"), TricksterTier2.CODEC);
        registerCodec(FallenGemsAffixes.id("trickster_tier3"), TricksterTier3.CODEC);
        registerCodec(FallenGemsAffixes.id("trickster_tier4"), TricksterTier4.CODEC);
    }
}
