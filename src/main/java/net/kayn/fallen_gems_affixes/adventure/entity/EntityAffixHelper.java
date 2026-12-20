package net.kayn.fallen_gems_affixes.adventure.entity;

import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.apotheosis.mobs.types.Invader;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.util.EntityCakyHandler;
import net.rtxyd.fallen.lib.runtime.forgemod.util.Fingerprints;
import net.rtxyd.fallen.lib.util.IObjectCaky;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Stores and retrieves entity-level affixes from an entity's {@link CompoundTag}
 * persistent data.
 */
public final class EntityAffixHelper {


    public static final IObjectCaky.CakyReviewer<Entity> HASHER = Fingerprints.attachments(Fallen.AttachmentTypes.ENTITY_AFFIXES);

    private EntityAffixHelper() {
    }

    //write
    public static void addAffix(LivingEntity entity, EntityAffixInstance instance) {
        EntityAffixes.Builder affixes = entity.getData(Fallen.AttachmentTypes.ENTITY_AFFIXES).toBuilder();
        affixes.affixes.put(instance.affix(), instance.level());
        entity.setData(Fallen.AttachmentTypes.ENTITY_AFFIXES, affixes.build());
    }

    public static Map<BoundHolder<EntityAffixBehavior>, EntityAffixInstance> getAffixes(LivingEntity entity) {
        if (Fallen.FGARegistries.ENTITY_AFFIX_REGISTRY.getValues().isEmpty()) return Collections.emptyMap();
        return EntityCakyHandler.resolve(entity, Fallen.CakyKeys.ENTITY_AFFIXES, EntityAffixHelper::getAffixesInner, HASHER);
    }

    // read
    public static Map<BoundHolder<EntityAffixBehavior>, EntityAffixInstance> getAffixesInner(Entity entity) {
        if (!(entity instanceof LivingEntity e)) return Collections.emptyMap();

        String rarityKey = e.getPersistentData().getString(Invader.RARITY_KEY);
        if (rarityKey.isEmpty()) return Collections.emptyMap();
        DynamicHolder<LootRarity> rarity = RarityRegistry.INSTANCE.holder(ResourceLocation.parse(rarityKey));
        if (!rarity.isBound()) {
            rarity = RarityRegistry.INSTANCE.holder(RarityRegistry.getSortedRarities().getFirst());
        }
        Map<BoundHolder<EntityAffixBehavior>, EntityAffixInstance> result = new HashMap<>();
        EntityAffixes affixes = e.getData(Fallen.AttachmentTypes.ENTITY_AFFIXES);
        if (!affixes.isEmpty()) {
            for (BoundHolder<EntityAffixBehavior> affix : affixes.keySet()) {
                if (!affix.isValid()) {
                    continue;
                }
                float lvl = affixes.getLevel(affix);
                result.put(affix, new EntityAffixInstance(e, affix, rarity, lvl));
            }
        }
        return result;
    }

    public static boolean hasAffixes(LivingEntity entity) {
        return entity.hasData(Fallen.AttachmentTypes.ENTITY_AFFIXES)
                && !entity.getData(Fallen.AttachmentTypes.ENTITY_AFFIXES).isEmpty();
    }
}