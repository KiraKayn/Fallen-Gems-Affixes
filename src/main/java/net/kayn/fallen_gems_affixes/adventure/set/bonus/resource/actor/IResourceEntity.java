package net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.actor;

import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public interface IResourceEntity {
    int getRemoveId();

    int getId();

    UUID getUUID();

    AttributeInstance getAttribute(Holder<Attribute> attr);

    void init(@NotNull ResourceInstance inst);

    UUID getOwnerUUID();

    void setDieOnHit(boolean b);

    void setHealth(float health);

    boolean isPlayerOwned();

    boolean isWatchedByOwner();

    ResourceInstance getResourceInst();

    AABB getBoundingBox();

    void discard();

    void onConsumed(BonusResource.From from);

    default void onConsumed() {
        this.onConsumed(BonusResource.From.PLAY);
    }

    Level level();
}
