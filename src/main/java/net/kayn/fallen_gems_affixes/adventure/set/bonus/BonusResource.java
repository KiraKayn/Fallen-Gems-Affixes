package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.actor.IResourceEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ICodecProvider;

public abstract class BonusResource implements ICodecProvider<BonusResource> {
    protected final ResourceBase base;
    public static final Codec<BoundHolder<BonusResource>> HOLDER_CODEC = Codec.lazyInitialized(() -> Fallen.FGARegistries.BONUS_RESOURCE_REGISTRY.getHolderCodec());
    public static final Codec<Actor> ACTOR_CODEC = Codec.STRING.xmap(
            Actor::valueOf,
            Enum::name
    );
    protected BonusResource(ResourceBase base) {
        this.base = base;
    }

    public ResourceBase getBase() {
        return base;
    }

    public boolean onConsume(ResourceInstance inst, From from, float value) {
        if (base.actor == Actor.ENTITY) {
            int consumed = 0;
            for (IResourceEntity e : inst.getValidEntities(inst.getOwner().level(), IResourceEntity.class)) {
                if (this.onConsume(inst, From.PLAY, e)) {
                    consumed++;
                }
            }
            return consumed > 0;
        }
        return true;
    }

    public boolean onConsume(ResourceInstance inst, From from, IResourceEntity resEntity) {
        int preSize = inst.entityCount();
        inst.removeEntity(resEntity);
        return inst.entityCount() < preSize;
    }

    public void onAttack(LivingEntity target, ResourceInstance resInst, float damage, boolean isSpecial) {
        LivingEntity attacker = resInst.getOwner();
        int time = target.invulnerableTime;
        target.invulnerableTime = 0;
        target.hurt(attacker.damageSources().mobAttack(attacker), damage);
        target.invulnerableTime = time;
    }

    public void onAoe(ResourceInstance resInst, AABB center, Level level, float damage, double radius, boolean isSpecial) {
    }

    public void onMark(ResourceInstance resourceInstance, LivingEntity entity, Entity target, int duration) {
    }

    public boolean onRecover(ResourceInstance inst, From from, float value) {
        return true;
    }

    public boolean onRecover(ResourceInstance inst, From from, IResourceEntity resEntity) {
        inst.addEntity(resEntity);
        return true;
    }

    public float getMax() {
        return base.max;
    }

    public float getLeast() {
        return base.least;
    }

    public Actor getActor() {
        return base.actor;
    }

    public boolean isOnCooldown(ResourceInstance resourceInstance, Ability ability) {
        return false;
    }

    public int getCooldownTicks(Ability ability) {
        return -1;
    }

    public void startCooldown(ResourceInstance resourceInstance, Ability ability) {}

    public boolean canInteractNow(ResourceInstance instance, IResourceEntity entity) {
        return false;
    }

    public String getName() {
        return "Resource";
    }

    public void onRenderClientVisual(ResourceInstance resourceInstance) {
        if (resourceInstance.isStateChanged()) {
            resourceInstance.tick();
            resourceInstance.sendActionBar();
        }
    }

    public static enum Actor {
        ENTITY,
        NONE
    }

    public static enum Ability {
        ATTACK,
        INTERACT,
        SPAWN,
        AOE,
        AOE_SPECIAL,
        ATTACK_SPECIAL,
        INTERACT_SPECIAL,
        SPAWN_SPECIAL,
        MARK,
        NONE, TARGET, DEATH_IMMUNE
    }

    public static enum From {
        NONE,
        DECAY,
        PLAY
    }

    public record ResourceBase(float max, float least, Actor actor) {
        public static final Codec<ResourceBase> CODEC = RecordCodecBuilder.create(inst ->
                inst.group(
                        Codec.FLOAT.fieldOf("max").forGetter(a -> a.max),
                        Codec.FLOAT.optionalFieldOf("least", 0f).forGetter(a -> a.least),
                        ACTOR_CODEC.optionalFieldOf("actor", Actor.NONE).forGetter(a -> a.actor)
                ).apply(inst, (max, least, actor) -> {
                    if (least.compareTo(0f) < 0) {
                        least = 0f;
                    }
                    return new ResourceBase(max, least, actor);
                })
        );
    }
}
