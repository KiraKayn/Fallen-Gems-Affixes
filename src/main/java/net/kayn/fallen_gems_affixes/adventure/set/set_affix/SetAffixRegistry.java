package net.kayn.fallen_gems_affixes.adventure.set.set_affix;

import com.google.common.base.Predicates;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.SetBonus;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.colossus.*;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.deadeye.*;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.trickster.*;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.network.DefaultPacketBoundRegistry;
import net.rtxyd.fallen.lib.util.LongBitty;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class SetAffixRegistry extends DefaultPacketBoundRegistry<SetAffix> {

    private final BiMap<BoundHolder<SetAffix>, SetAffixToken> tokenMapped = HashBiMap.create();
//    private final Map<BoundHolder<SetAffix>, SetAffixToken> tokens = new HashMap<>();
    private final Map<LongBitty, BoundHolder<SetAffix>> bittyMapped = new HashMap<>();
    private final List<LongBitty> availableBitties = LongBitty.FULL.split();

    private int nextIndex;
    public SetAffixRegistry() {
        super(FallenGemsAffixes.LOGGER, "set_features/set_affixes", "type", Predicates.alwaysTrue(), true, false);
    }

    @Override
    protected void registerBuiltinCodecs() {
        this.registerCodec(FallenGemsAffixes.id("trickster_helmet"),     TricksterHelmetAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("trickster_chestplate"), TricksterChestplateAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("trickster_leggings"),   TricksterLeggingsAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("trickster_boots"),      TricksterBootsAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("trickster_weapon"),     TricksterWeaponAffix.CODEC);

        this.registerCodec(FallenGemsAffixes.id("colossus_helmet"),      ColossusHelmetAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("colossus_chestplate"),  ColossusChestplateAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("colossus_leggings"),    ColossusLeggingsAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("colossus_boots"),       ColossusBootsAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("colossus_shield"),      ColossusShieldAffix.CODEC);

        this.registerCodec(FallenGemsAffixes.id("deadeye_helmet"),     DeadeyeHelmetAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("deadeye_chestplate"), DeadeyeChestplateAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("deadeye_leggings"),   DeadeyeLeggingsAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("deadeye_boots"),      DeadeyeBootsAffix.CODEC);
        this.registerCodec(FallenGemsAffixes.id("deadeye_bow"),     DeadeyeBowAffix.CODEC);
    }

    @Override
    public void beginReload(ReloadType type) {
        super.beginReload(type);
    }

    @Override
    public void onReload(ReloadType type) {
        FallenGemsAffixes.LOGGER.info("Loading set affixes...");
        super.onReload(type);
        Map<BoundHolder<SetBonus>, Set<BoundHolder<SetAffix>>> setMap = new HashMap<>();

        for (BoundHolder<SetAffix> holder : holders.values()) {
            if (!holder.isValid()) continue;

            getToken(holder);
            BoundHolder<SetBonus> bonus = holder.get().getBonus();
            setMap.computeIfAbsent(bonus, a -> new HashSet<>()).add(holder);
        }

        Fallen.FGARegistries.SET_BONUS_REGISTRY.buildMap(tokenMapped, setMap);
        FallenGemsAffixes.LOGGER.info("Loading complete with {} set affixes", registry.size());
    }

    private SetAffixToken getToken(BoundHolder<SetAffix> holder) {
        return tokenMapped.computeIfAbsent(holder, h -> {
            if (nextIndex >= availableBitties.size()) {
                throw new IndexOutOfBoundsException("Too many set affixes!");
            }
            LongBitty bitty = availableBitties.get(nextIndex++);
            bittyMapped.put(bitty, h);
            return new SetAffixToken(bitty, h);
        });
    }

    public LongBitty getBittyByAffix(BoundHolder<SetAffix> setAffix) {
        SetAffixToken pair = tokenMapped.get(setAffix);
        if (pair == null) return LongBitty.EMPTY;
        return pair.bitty;
    }

    public @Nullable SetAffixToken getTokenByAffix(BoundHolder<SetAffix> setAffix) {
        return tokenMapped.get(setAffix);
    }

    public static final class SetAffixToken {
        private final LongBitty bitty;
        private final BoundHolder<SetAffix> affix;

        private SetAffixToken(LongBitty bitty, BoundHolder<SetAffix> affix) {
            this.bitty = bitty;
            this.affix = affix;
        }

        public LongBitty getBitty() {
            return this.bitty;
        }
        public BoundHolder<SetAffix> getAffix() {
            return this.affix;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == this) return true;
            if (obj == null || obj.getClass() != this.getClass()) return false;
            var that = (SetAffixToken) obj;
            return Objects.equals(this.bitty, that.bitty) &&
                    Objects.equals(this.affix, that.affix);
        }

        @Override
        public int hashCode() {
            return Objects.hash(bitty, affix);
        }

        @Override
        public String toString() {
            return "SetAffixToken[" +
                    "bitty=" + bitty + ", " +
                    "affix=" + affix + ']';
        }
    }
}