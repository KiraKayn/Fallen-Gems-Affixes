package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.SetBonus;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.extra_data.DeadeyeData;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffix;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixInstance;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixRegistry;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.util.DamageUtil;
import net.rtxyd.fallen.lib.runtime.forgemod.util.EntityCakyHandler;
import net.rtxyd.fallen.lib.runtime.forgemod.util.Fingerprints;
import net.rtxyd.fallen.lib.util.IObjectCaky;
import net.rtxyd.fallen.lib.util.LongBitty;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class SetBonusHelper {
    public static final IObjectCaky.CakyReviewer<Entity> HASHER = Fingerprints.attachments(Fallen.AttachmentTypes.ENTITY_SET_HASH);

    public static EntitySetBonusFullData getEntitySetBonuses(LivingEntity entity) {
        if (!entity.hasData(Fallen.AttachmentTypes.ENTITY_SET_HASH)) return EntitySetBonusFullData.EMPTY;
        return EntityCakyHandler.resolve(entity, Fallen.CakyKeys.ENTITY_SET_AFFIXES, SetBonusHelper::getEntitySetBonusesImpl, HASHER);
    }

    public static boolean isActive(LivingEntity entity, SetAffixInstance affixInstance) {
        EntitySetData data = SetBonusHelper.getEntitySetData(entity);
        return affixInstance.token().getBitty().contains(data.peekBitty());
    }

    public static Map<BoundHolder<BonusResource>, ResourceInstance> getResources(LivingEntity entity) {
        if (!entity.hasData(Fallen.AttachmentTypes.ENTITY_SET_HASH)) return Collections.emptyMap();
        return EntityCakyHandler.resolve(entity, Fallen.CakyKeys.ENTITY_BONUS_RESOURCES, a -> new HashMap<>(), a -> 0);
    }

    public static Optional<ResourceInstance> getResource(LivingEntity entity, BoundHolder<BonusResource> resource) {
        Map<BoundHolder<BonusResource>, ResourceInstance> resourceInstanceMap = getResources(entity);
        if (!resource.isValid()) return Optional.empty();
        return Optional.of(getOrCreateResourceInst(entity, resource, resourceInstanceMap));
    }

    private static ResourceInstance getOrCreateResourceInst(LivingEntity entity, BoundHolder resource, Map<BoundHolder<BonusResource>, ResourceInstance> resourceMap) {
        return resourceMap.computeIfAbsent(resource, a -> new ResourceInstance(entity, a, a.get().getLeast()));
    }

    public static EntitySetData getEntitySetData(Entity entity) {
        return EntityCakyHandler.resolve(entity, Fallen.CakyKeys.ENTITY_SET_DATA, a -> new EntitySetData(LongBitty.EMPTY.toBuilder(), new HashMap<>()), a -> 0);
    }

    public static EntitySetBonusFullData getEntitySetBonusesImpl(Entity entity) {
        EntitySetData setData = getEntitySetData(entity);
        Map<BoundHolder<SetBonus>, SetBonusInstance> bonuses = new HashMap<>();
        Map<SetAffixRegistry.SetAffixToken, SetAffixInstance> setAffixes = setData.peekAffixes();
        LongBitty bitty = setData.peekBitty();
        Map<BoundHolder<BonusResource>, ResourceInstance> resources = getResources((LivingEntity) entity);
        // reset other dirty data
        resources.values().removeIf(r -> {
            r.resetExtraEffects();
            return !r.resource().isValid();
        });
        for (Map.Entry<SetAffixRegistry.SetAffixToken, SetAffixInstance> entry : setAffixes.entrySet()) {
            SetAffixRegistry.SetAffixToken token = entry.getKey();
            BoundHolder<SetAffix> afx = token.getAffix();
            if (!afx.isValid()) {
                setData.removeSetAffix(token);
                continue;
            }
            SetAffix affix = afx.get();
            BoundHolder<BonusResource> resource = affix.getBase().resource();
            if (!resource.isValid()) {
                setData.removeSetAffix(token);
                continue;
            }
            ResourceInstance resInst = getOrCreateResourceInst((LivingEntity) entity, resource, resources);
            BoundHolder<SetBonus> bonus = affix.getBonus();
            if (!bonus.isValid()) continue;
            SetBonusInstance bonusInstance = bonuses.computeIfAbsent(bonus, b -> {
                LongBitty full = Fallen.FGARegistries.SET_BONUS_REGISTRY.getBittyBySetBonus(b);
                int count = full.intersection(bitty).bitCount();
                int upperTier = 0;
                List<BoundHolder<BonusPiece>> pieces = new ArrayList<>();
                for (SetBonus.PieceAndTier pat : bonus.get().getBase().byThreshold()) {
                    if (!pat.piece().isValid()) continue;
                    int tier = pat.count();
                    if (tier <= count) {
                        pieces.add(pat.piece());
                        upperTier = tier;
                        BonusPiece piece = pat.piece().get();
                        piece.apply(resInst);
                    }
                }
                return new SetBonusInstance(b, pieces, count, upperTier);
            });
            entry.getValue().doPostApplyResourceCallback(bonusInstance, resInst);
        }
        return new EntitySetBonusFullData(
                new EntitySetBonuses(bonuses),
                new EntityResources(resources),
                new EntitySetData(bitty.toBuilder(), setAffixes));
    }

    public static int getValidSetAffixCountForBonus(LivingEntity entity, BoundHolder<SetBonus> setBonus) {
        LongBitty bitty = Fallen.FGARegistries.SET_BONUS_REGISTRY.getBittyBySetBonus(setBonus);
        if (bitty.isEmpty()) return 0;
        SetBonusHelper.validateData(entity);
        return entity.getData(Fallen.AttachmentTypes.ENTITY_SET_HASH).intersection(bitty).bitCount();
    }

    public static void validateData(LivingEntity entity) {
        EntitySetData setData = getEntitySetData(entity);
        setData.validate();
        entity.setData(Fallen.AttachmentTypes.ENTITY_SET_HASH, setData.peekBitty());
    }

    public static void updateSetHash(LivingEntity entity, EntitySetData data) {
        LongBitty newHash = data.peekBitty();
        if (newHash.equals(LongBitty.EMPTY)) {
            entity.removeData(Fallen.AttachmentTypes.ENTITY_SET_HASH);
        } else {
            entity.setData(Fallen.AttachmentTypes.ENTITY_SET_HASH, newHash);
        }
    }

    public static boolean isUnstoppable(LivingEntity entity) {
        if (!entity.hasData(Fallen.AttachmentTypes.IS_UNSTOPPABLE)) return false;
        return entity.getData(Fallen.AttachmentTypes.IS_UNSTOPPABLE);
    }

    public static void setUnstoppable(LivingEntity entity, boolean flag) {
        if (!flag) entity.removeData(Fallen.AttachmentTypes.IS_UNSTOPPABLE);
        entity.setData(Fallen.AttachmentTypes.IS_UNSTOPPABLE, flag);
    }

    public static boolean isExecuteDamage(DamageSource source) {
        return source.is(Fallen.Tags.EXECUTE_DAMAGE);
    }

    public static void setExecuteDamage(DamageSource source) {
        DamageUtil.addDamageType(source, Fallen.Tags.EXECUTE_DAMAGE);
    }

    public static @Nullable DeadeyeData getDeadeyeData(Entity entity) {
        return getDeadeyeData(entity, false);
    }

    public static DeadeyeData getDeadeyeData(Entity entity, boolean shouldCreate) {
        if (!shouldCreate && !entity.hasData(Fallen.AttachmentTypes.DEADEYE_DATA)) return null;
        return entity.getData(Fallen.AttachmentTypes.DEADEYE_DATA);
    }

    public static boolean hasDeadeyeData(Entity entity) {
        return entity.hasData(Fallen.AttachmentTypes.DEADEYE_DATA);
    }

    public static void applyMark(LivingEntity owner, Entity target, long markDuration) {
        target.setData(Fallen.AttachmentTypes.MARKED_DATA, new DeadeyeData.MarkData(owner.getUUID(), owner.level().getGameTime() + markDuration));
    }

    public static boolean isMarkedBy(LivingEntity owner, Entity target) {
        if (!target.hasData(Fallen.AttachmentTypes.MARKED_DATA)) return false;
        DeadeyeData.MarkData data = target.getData(Fallen.AttachmentTypes.MARKED_DATA);
        if (data.endTime() > owner.level().getGameTime()) {
            return true;
        }
        target.removeData(Fallen.AttachmentTypes.MARKED_DATA);
        return false;
    }

    public static LongBitty peekEntitySetHash(LivingEntity entity) {
        if (!entity.hasData(Fallen.AttachmentTypes.ENTITY_SET_HASH)) return LongBitty.EMPTY;
        return entity.getData(Fallen.AttachmentTypes.ENTITY_SET_HASH);
    }
}
