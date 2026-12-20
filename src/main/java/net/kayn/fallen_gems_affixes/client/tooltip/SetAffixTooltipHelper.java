package net.kayn.fallen_gems_affixes.client.tooltip;

import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.SetBonus;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffix;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import java.util.List;

public class SetAffixTooltipHelper {

    public static Component resolveSetBonusDescription(BoundHolder<BonusPiece> piece, int threshold, String setKey) {
        if (!piece.isValid()) return Component.translatable("set_bonus." + setKey + "." + threshold);
        else return piece.get().getBonusDescription();
    }

    public static Component forceStyle(Component comp, ChatFormatting format) {
        MutableComponent copy = comp.copy().withStyle(format);
        List<Component> siblings = copy.getSiblings();
        for (int i = 0; i < siblings.size(); i++) {
            siblings.set(i, forceStyle(siblings.get(i), format));
        }
        return copy;
    }
}
