package net.kayn.fallen_gems_affixes.attachment.augment;

import net.kayn.fallen_gems_affixes.types.augment.IAugmentAccessor;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentHandler;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.capabilities.EntityCapability;

import static net.kayn.fallen_gems_affixes.Fallen.Misc.AUGMENT_CAP_ID;

public class AugmentCapability {
    private final LivingEntity entity;

    public static final EntityCapability<AugmentCapability, Void> CAPABILITY =
            EntityCapability.createVoid(AUGMENT_CAP_ID, AugmentCapability.class);

    private final IAugmentAccessor accessor;

    public AugmentCapability(LivingEntity entity) {
        this.entity = entity;
        this.accessor = new AugmentAccessor(entity);
    }

    public AugmentCapability() {
        this.entity = null;
        this.accessor = new AugmentAccessor(null);
    }

    public IAugmentHandler getHandler() {
        return accessor.getHandler();
    }


    public LivingEntity getEntity() {
        return entity;
    }
}