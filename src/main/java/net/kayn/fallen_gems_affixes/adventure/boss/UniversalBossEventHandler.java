package net.kayn.fallen_gems_affixes.adventure.boss;

import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.apotheosis.mobs.types.Invader;
import dev.shadowsoffire.apotheosis.mobs.util.BossStats;
import dev.shadowsoffire.placebo.json.ChancedEffectInstance;
import dev.shadowsoffire.placebo.json.RandomAttributeModifier;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.entity.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import java.util.*;

public class UniversalBossEventHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onEntityJoin(MobSpawnEvent event) {
        if (event.getLevel().isClientSide()) return;
        if (!(event.getEntity() instanceof Monster mob)) return;

        CompoundTag data = mob.getPersistentData();
        if (data.contains(UniversalBossConfig.BOSS_KEY)) return;
        if (data.contains(Invader.BOSS_KEY)) return;

        UniversalBossConfig config = UniversalBossConfig.config;
        if (config == null) return;

        var entityId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (config.isBlacklisted(mob.getType(), entityId)) return;

        ResourceLocation dimensionId = event.getLevel().getLevel().dimension().location();
        List<DynamicHolder<LootRarity>> allowed = config.getRaritiesForDimension(dimensionId);
        if (allowed != null && allowed.isEmpty()) return;

        Set<DynamicHolder<LootRarity>> allowedSet = allowed != null ? new HashSet<>(allowed) : null;

        Map<DynamicHolder<LootRarity>, Float> gearBonuses = Collections.emptyMap();
        if (!config.gearBonus().isEmpty()) {
            Player nearestPlayer = event.getLevel().getLevel()
                    .getNearestPlayer(event.getX(), event.getY(), event.getZ(), 64, false);
            if (nearestPlayer != null) {
                gearBonuses = new HashMap<>();
                for (EquipmentSlot slot : EquipmentSlot.values()) {
                    ItemStack item = nearestPlayer.getItemBySlot(slot);
                    if (item.isEmpty()) continue;
                    DynamicHolder<LootRarity> rarityHolder = AffixHelper.getRarity(item);
                    if (!rarityHolder.isBound()) continue;
                    Float bonus = config.gearBonus().get(rarityHolder);
                    if (bonus != null && bonus > 0f) {
                        gearBonuses.merge(rarityHolder, bonus, Float::sum);
                    }
                }
            }
        }

        DynamicHolder<LootRarity> rarity = config.rollRarity(mob.getRandom(), allowedSet, gearBonuses);
        if (rarity == null || !rarity.isBound()) return;

        BossStats stats = config.stats().get(rarity);
        if (stats == null) {
            FallenGemsAffixes.LOGGER.warn("[FGA] No BossStats for rarity '{}'", config.getRarityKey(rarity));
            return;
        }

        applyBoss(mob, stats, rarity, config);

        data.putBoolean(UniversalBossConfig.BOSS_KEY, true);
        data.putString(UniversalBossConfig.BOSS_RARITY_KEY, config.getRarityKey(rarity));
        data.putBoolean(Invader.BOSS_KEY, true);
        String rarityIdStr = rarity.getId().toString();
        data.putString(Invader.RARITY_KEY, rarityIdStr);
    }

    private static void applyBoss(Mob mob, BossStats stats, DynamicHolder<LootRarity> rarity, UniversalBossConfig config) {
        int duration = mob instanceof Creeper ? 6000 : Integer.MAX_VALUE;

        for (ChancedEffectInstance inst : stats.effects()) {
            if (mob.getRandom().nextFloat() <= inst.chance()) {
                mob.addEffect(inst.create(mob.getRandom(), duration));
            }
        }

        float statChance = config.getStatChance(rarity);
        for (RandomAttributeModifier modif : stats.modifiers()) {
            float num = mob.getRandom().nextFloat();
            if (num < statChance) {
                modif.apply(FallenGemsAffixes.id(UniversalBossConfig.BOSS_MODIFIER_PREFIX + modif.attribute().hashCode() + num), mob.getRandom(), mob);
            }
        }

        mob.setHealth(mob.getMaxHealth());

        String rarityKey = config.getRarityKey(rarity);
        List<EntityAffixEntry> affixEntries = config.getAffixesForRarity(rarity);
        for (EntityAffixEntry entry : affixEntries) {
            if (mob.getRandom().nextFloat() < entry.chance()) {
                EntityAffixHelper.addAffix(mob, new EntityAffixInstance(mob, entry.affix(), rarity, entry.level()));
            }
        }

        if (!affixEntries.isEmpty()) {
            Map<BoundHolder<EntityAffixBehavior>, EntityAffixInstance> resolved = EntityAffixHelper.getAffixes(mob);
            resolved.forEach((a, b) -> b.addAttributeModifiers());
        }

        for (EntityAffixEntry entry : config.getMobAffixesForRarity(rarity)) {
            if (mob.getRandom().nextFloat() < entry.chance()) {
                EntityAffixHelper.addAffix(mob, new EntityAffixInstance(mob, entry.affix(), rarity, entry.level()));
            }
        }
        String rarityPath = rarity.getId().getPath();
        String rarityTitle = rarityPath.substring(0, 1).toUpperCase() + rarityPath.substring(1);
        Component mobName = mob.hasCustomName() ? mob.getCustomName() : mob.getName();
        assert mobName != null;
        MutableComponent name;

        if (net.kayn.fallen_gems_affixes.config.ModConfig.SHOW_BOSS_RARITY_NAME.get()) {
            name = Component.literal(rarityTitle + " ")
                    .withStyle(Style.EMPTY.withColor(rarity.get().color()))
                    .append(mobName.copy().withStyle(Style.EMPTY.withColor(rarity.get().color())));
        } else {
            name = mobName.copy().withStyle(Style.EMPTY.withColor(rarity.get().color()));
        }
        mob.setCustomName(name);
        mob.setCustomNameVisible(false);
    }
}