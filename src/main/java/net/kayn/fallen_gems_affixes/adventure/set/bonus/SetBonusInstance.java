package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.SetBonus;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import java.util.List;

public record SetBonusInstance(BoundHolder<SetBonus> bonus,
                               List<BoundHolder<BonusPiece>> pieces,
                               int count,
                               int tier) {
}
