package net.kayn.fallen_gems_affixes.adventure.socket.type;

import com.google.common.base.Predicates;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.config.ModConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.rtxyd.fallen.lib.runtime.forgemod.network.DefaultPacketBoundRegistry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public final class SocketTierManager extends DefaultPacketBoundRegistry<ISocketDefinition> {

    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(FallenGemsAffixes.MOD_ID, "tiered_socket");

    private List<SocketTierDefinition> definitions = new ArrayList<>();
    private boolean needsResolution = true;

    public SocketTierManager() {
        super(FallenGemsAffixes.LOGGER, "socket_tiers", "type", Predicates.alwaysTrue(), true, false);
    }

    @Override
    public void beginReload(ReloadType type) {
        super.beginReload(type);
        definitions = new ArrayList<>();
    }

    @Override
    public void onReload(ReloadType type) {
        super.onReload(type);
        CatalystSocketConfig config = null;
        for (ISocketDefinition value : this.registry.values()) {
            if (value instanceof CatalystSocketConfig c) {
                config = c;
            } else if (value instanceof SocketTierDefinition tierDefinition){
                definitions.add(tierDefinition);
            }
        }
        if (config != null) {
            CatalystSocketConfig.INSTANCE.apply(config);
        }
    }

    private void ensureResolved() {
        if (!needsResolution) return;
        Iterator<SocketTierDefinition> it = definitions.iterator();
        while (it.hasNext()) {
            SocketTierDefinition def = it.next();
            DynamicHolder<LootRarity> holder = RarityRegistry.INSTANCE.holder(def.rarityId());

            if (holder.isBound()) {
                def.setResolvedOrdinal(holder.get().sortIndex());
            } else {
                FallenGemsAffixes.LOGGER.warn("[FGA] Removing tier: Rarity '{}'", def.rarityId());
                it.remove();
            }
        }
        definitions.sort(Comparator.comparingInt(SocketTierDefinition::ordinal).reversed());
        needsResolution = false;
        FallenGemsAffixes.LOGGER.info("[FGA] Successfully resolved and sorted {} socket tiers.", definitions.size());
    }

    public int rollSocketTier(RandomSource rand) {
        ensureResolved();

        for (SocketTierDefinition def : definitions) {
            if (rand.nextFloat() < def.chance()) {
                return def.enabled() ? def.ordinal() : TieredSocketHelper.REGULAR_SOCKET;
            }
        }

        if (!definitions.isEmpty()) {
            SocketTierDefinition last = definitions.getLast();
            return last.enabled() ? last.ordinal() : TieredSocketHelper.REGULAR_SOCKET;
        }

        return TieredSocketHelper.REGULAR_SOCKET;
    }

    public int getMaxOrdinal() {
        ensureResolved();
        if (definitions.isEmpty()) return -1;
        return definitions.getFirst().ordinal();
    }

    public SocketTierDefinition getByOrdinal(int ordinal) {
        ensureResolved();
        for (SocketTierDefinition def : definitions) {
            if (def.ordinal() == ordinal) return def;
        }
        return null;
    }

    public boolean isEnabled() {
        return !definitions.isEmpty() && ModConfig.TIERED_SOCKET_MODE.get() != TieredSocketMode.OFF;
    }

    @Override
    protected void registerBuiltinCodecs() {
        this.registerCodec(ID, SocketTierDefinition.CODEC);
        this.registerCodec(CatalystSocketConfig.ID, CatalystSocketConfig.CODEC);
    }
}