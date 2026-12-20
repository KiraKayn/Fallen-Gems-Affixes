package net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.actor;

import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.rtxyd.fallen.lib.runtime.forgemod.util.GameLifecycleHelper;
import net.rtxyd.fallen.lib.util.EvictingSlotArray;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public final class ResourceEntities {
    public static final int MAX_CAPACITY = 10;
    private EvictingSlotArray<EntityReference> refs;
    private final ResourceInstance resourceInstance;
    private List<Consumer<IResourceEntity>> addCallbacks = new ArrayList<>(5);
    private List<Consumer<IResourceEntity>> removeCallbacks = new ArrayList<>(5);
    private boolean dirty = true;

    public ResourceEntities(EvictingSlotArray<EntityReference> refs, ResourceInstance resourceInstance) {
        this.refs = refs;
        this.resourceInstance = resourceInstance;
    }

    public boolean isDirty() {
        return dirty;
    }

    void unsetDirty() {
        this.dirty = false;
    }

    public void remove(int index) {
        refs.remove(index);
    }

    public EntityReference get(int index) {
        return refs.get(index);
    }

    public <T> List<T> getValidEntities(Level level, Class<T> tClass) {
        List<T> entities = new ArrayList<>();
        for (int i = refs.getLastIndex(); i != EvictingSlotArray.NONE; ) {
            int previous = refs.getPreviousIndex(i);
            EntityReference ref = refs.get(i);
            Entity entity = level.getEntity(ref.id);

            if (entity == null || !ref.uuid.equals(entity.getUUID())) {
                remove(i);
                continue;
            }

            if (tClass.isInstance(entity)) {
                entities.add(tClass.cast(entity));
            }
            i = previous;
        }

        return entities;
    }

    public List<Entity> getValidEntities(Level level) {
        List<Entity> entities = new ArrayList<>();
        for (int i = refs.getLastIndex(); i != EvictingSlotArray.NONE; ) {
            int previous = refs.getPreviousIndex(i);
            EntityReference ref = refs.get(i);
            Entity entity = level.getEntity(ref.id);

            if (entity == null || !ref.uuid.equals(entity.getUUID())) {
                refs.remove(i);
                continue;
            }

            entities.add(entity);
            i = previous;
        }
        return entities;
    }

    public void forEach(Level level, Consumer<Entity> consumer) {
        for (int i = refs.size() - 1; i >= 0; i--) {
            EntityReference ref = refs.get(i);
            Entity entity = level.getEntity(ref.id);

            if (entity == null) continue;
            if (ref.uuid.equals(entity.getUUID())) {
                consumer.accept(entity);
            }
        }
    }

    public void add(IResourceEntity entity) {
        if (!(entity.level() instanceof ServerLevel)) return;
        this.dirty = true;
        refs.add(new EntityReference(entity.getId(), entity.getUUID()), a -> {
            removeOnServer(a.uuid);
        });
        for (Consumer<IResourceEntity> callback : addCallbacks) {
            callback.accept(entity);
        }
    }

    public void remove(IResourceEntity entity) {
        int removeId = entity.getRemoveId();
        if (removeId >= refs.capacity()) {
            entity.discard();
            return;
        }
        EntityReference ref = refs.get(removeId);
        if (ref.uuid == entity.getUUID()) {
            refs.remove(removeId);
            for (Consumer<IResourceEntity> callback : removeCallbacks) {
                callback.accept(entity);
            }
        }
        entity.discard();
    }

    public int removeRandom(Level level, int value, BonusResource.From from) {
        int j = 0;
        for (int i = refs.getLastIndex(); i != EvictingSlotArray.NONE && j < value; ) {
            int previous = refs.getPreviousIndex(i);
            EntityReference ref = refs.get(i);
            Entity entity = level.getEntity(ref.id);

            if (entity != null && ref.uuid.equals(entity.getUUID())) {
                ((IResourceEntity) entity).onConsumed(from);
                entity.discard();
                j++;
            }
            i = previous;
        }
        return j;
    }

    public void validateEntities(Level level) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        if (!isDirty()) return;
        unsetDirty();
        UUID ownerUUID = resourceInstance.getOwner().getUUID();
        for (int i = refs.getLastIndex(); i != EvictingSlotArray.NONE; ) {
            int previous = refs.getPreviousIndex(i);
            EntityReference ref = refs.get(i);
            Entity entity = serverLevel.getEntity(ref.id);

            if (!(entity instanceof IResourceEntity resourceEntity)
                    || !ownerUUID.equals(resourceEntity.getOwnerUUID())) {
                refs.remove(i);
            }
            i = previous;
        }
    }

    private void removeOnServer(UUID uuid) {
        GameLifecycleHelper.removeEntityOnServer(uuid, entity ->
                entity instanceof IResourceEntity re
                        && re.getOwnerUUID().equals(resourceInstance.getOwner().getUUID()));
    }

    public void expand(int extraMax) {
        int newCapa = extraMax + refs.capacity();
        refs.expand(Math.min(MAX_CAPACITY, newCapa));
    }

    public int getLastIndex() {
        return refs.getLastIndex();
    }

    public record EntityReference(int id, UUID uuid) {

    }

    public int size() {
        return refs.size();
    }

    public void clearCallback() {
        removeCallbacks = new ArrayList<>(5);
        addCallbacks = new ArrayList<>(5);
    }

    public void addRecoverCallback(Consumer<IResourceEntity> consumer) {
        this.addCallbacks.add(consumer);
    }
    public void addConsumeCallback(Consumer<IResourceEntity> consumer) {
        this.removeCallbacks.add(consumer);
    }
}
