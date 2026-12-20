package net.kayn.fallen_gems_affixes.attachment.augment;

import com.google.common.base.Predicates;
import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.ImmutableBiMap;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.types.augment.IAugment;
import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.runtime.forgemod.network.AbstractPacketBoundRegistry;

public class AugmentRegistry extends AbstractPacketBoundRegistry<AugmentMeta> {
    private final BiMap<ResourceLocation, IAugment> augments = HashBiMap.create();
    private BiMap<ResourceLocation, IAugment> augments_view;

    public AugmentRegistry() {
        super(FallenGemsAffixes.LOGGER, "augments", "augment", Predicates.alwaysTrue(), true, false);
    }

    @Override
    public void beginReload(ReloadType type) {
        super.beginReload(type);
    }

    @Override
    public void onReload(ReloadType type) {
        FallenGemsAffixes.LOGGER.info("Loading augments...");
        super.onReload(type);
        FallenGemsAffixes.LOGGER.info("Finalize loading...");
        FallenGemsAffixes.LOGGER.info("Loading complete with {} entries", this.registry.size());
    }

    @Override
    protected void registerBuiltinCodecs() {
    }

    @Override
    public void validateItem(ResourceLocation loc, AugmentMeta item) {

    }

    // Register an augment
    public IAugment registerAug(IAugment augment) {
       augments.put(augment.getId(), augment);
       return augment;
    }
    // Get an augment by ID
    public IAugment getAug(ResourceLocation id) {
        return augments.get(id);
    }
    public IAugment getAug(String id) {
        return this.getAug(ResourceLocation.tryParse(id));
    }
    public ResourceLocation getId(IAugment augment) {
        return augments.inverse().get(augment);
    }
    public BiMap<ResourceLocation, IAugment> augmentsView() {
        if (augments_view == null) {
            augments_view = ImmutableBiMap.copyOf(augments);
        }
        return augments_view;
    }
}