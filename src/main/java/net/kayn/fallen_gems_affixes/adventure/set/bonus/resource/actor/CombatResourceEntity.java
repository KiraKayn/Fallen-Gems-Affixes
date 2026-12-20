package net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.actor;

import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public abstract class CombatResourceEntity extends PathfinderMob implements IResourceEntity {
    private UUID ownerUUID;
    private int ownerId;
    private ResourceInstance inst;
    private int removeId;
    private boolean dieOnHit = true;
    private boolean isPlayerOwned;

    protected CombatResourceEntity(EntityType<? extends PathfinderMob> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public int getRemoveId() {
        return removeId;
    }

    @Override
    public void init(@NotNull ResourceInstance inst) {
        if (this.inst != null) {
            throw new IllegalStateException("Shadow clone can only init on create");
        }
        this.inst = inst;
        this.isPlayerOwned = inst.getOwner() instanceof Player;
        this.ownerUUID = inst.getOwner().getUUID();
        this.ownerId = inst.getOwner().getId();
        inst.addEntity(this);
        this.removeId = inst.lastEntityIndex();
    }

    @Override
    public UUID getOwnerUUID() {
        return this.ownerUUID;
    }

    @Override
    public void setDieOnHit(boolean b) {
        this.dieOnHit = b;
    }

    @Override
    public boolean isPlayerOwned() {
        return isPlayerOwned;
    }

    @Override
    public ResourceInstance getResourceInst() {
        return inst;
    }

    @Override
    public void onConsumed(BonusResource.From from) {
        inst.consume(this, from);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
    }

    public int getOwnerId() {
        return ownerId;
    }

    public boolean isDieOnHit() {
        return dieOnHit;
    }
}
