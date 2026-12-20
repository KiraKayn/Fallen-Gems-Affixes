package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import com.google.common.base.Predicates;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.RegularBonus;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.SetBonus;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffix;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixRegistry;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.network.DefaultPacketBoundRegistry;
import net.rtxyd.fallen.lib.util.LongBitty;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class SetBonusRegistry extends DefaultPacketBoundRegistry<SetBonus> {

    private Map<BoundHolder<SetBonus>, LongBitty> bonusDefs = new HashMap<>();
    private boolean initialized;
    public SetBonusRegistry() {
        super(FallenGemsAffixes.LOGGER, "set_features/bonus_defs", "type", Predicates.alwaysTrue(), true, false);
    }

    @Override
    protected void registerBuiltinCodecs() {
        registerCodec(FallenGemsAffixes.id("set_bonus"), RegularBonus.CODEC);
    }

    @Override
    public void beginReload(ReloadType type) {
        super.beginReload(type);
    }

    public void buildMap(Map<BoundHolder<SetAffix>, SetAffixRegistry.SetAffixToken> mappedConst, Map<BoundHolder<SetBonus>, Set<BoundHolder<SetAffix>>> setMap) {
        bonusDefs = new HashMap<>();
        FallenGemsAffixes.LOGGER.info("Building set bonus map...");
        for (Map.Entry<BoundHolder<SetBonus>, Set<BoundHolder<SetAffix>>> entry : setMap.entrySet()) {
            LongBitty.LongBittyBuilder bitty = LongBitty.EMPTY.toBuilder();
            for (BoundHolder<SetAffix> holder : entry.getValue()) {
                bitty.apply(mappedConst.get(holder).getBitty());
            }
            bonusDefs.put(entry.getKey(), bitty.build());
        }
        bonusDefs = Map.copyOf(bonusDefs);
        FallenGemsAffixes.LOGGER.info("Building complete with {} bonus defs", bonusDefs.size());
    }
    public LongBitty getBittyBySetBonus(BoundHolder<SetBonus> setBonus) {
        LongBitty bitty = bonusDefs.get(setBonus);
        if (bitty == null) return LongBitty.EMPTY;
        return bitty;
    }
}
