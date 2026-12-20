package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.actor.IResourceEntity;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.actor.ResourceEntities;
import net.kayn.fallen_gems_affixes.network.ClientboundSyncResourcePacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.EffectInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.network.PacketDistributor;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.WrappedCritContext;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.util.EvictingSlotArray;
import net.rtxyd.fallen.lib.util.call.*;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class ResourceInstance {

    public static final ResourceInstance EMPTY = new ResourceInstance(null, null,  -1);
    private final LivingEntity owner;
    private final BoundHolder<BonusResource> resource;
    private ResourceEntities entities;
    private ResourceCallbacks callbacks;
    private float current;
    private float extraMax;
    private float extraLeast;
    private boolean changed = true;
    private boolean isReset = true;

    public ResourceInstance(LivingEntity owner, BoundHolder<BonusResource> resource, float current) {
        this.owner = owner;
        this.resource = resource;
        this.current = current;
        this.callbacks = new ResourceCallbacks(this);
    }

    private BonusResource res() {
        return resource.get();
    }

    public float getMax() {
        return Math.max(res().getMax() + extraMax, res().getLeast());
    }

    public float getLeast() {
        return Math.clamp(res().getLeast() + extraLeast, res().getLeast(), getMax());
    }

    public float current() {
        return current;
    }

    public boolean isMax() {
        return current >= getMax();
    }

    public float getEffectiveCurrent() {
        return Math.clamp(current, getLeast(), getMax());
    }

    public void normalize() {
        current = getEffectiveCurrent();
    }

    public void recover(float value) {
        recover(value, BonusResource.From.PLAY);
    }

    public void recover(float value, BonusResource.From from) {
        if (value <= 0) return;
        float reced = Math.min(current + value, getMax());
        if (current == reced) return;
        value = callbacks.onRecover(value, from);
        reced = Math.min(current + value, getMax());
        if (current == reced) return;
        if (res().onRecover(this, from, reced - current)) {
            this.changed = true;
            current = reced;
        }
    }

    public void recover(IResourceEntity resEntity, BonusResource.From from) {
        float reced = Math.min(current + 1, getMax());
        if (current == reced) return;
        if (res().onRecover(this, from, resEntity)) {
            this.changed = true;
            current = reced;
        }
    }

    public void recover(IResourceEntity resEntity) {
        recover(resEntity, BonusResource.From.PLAY);
    }

    public void consume(float value, BonusResource.From from) {
        if (value <= 0) return;
        float csned = Math.max(current - value, getLeast());
        if (current == csned) return;
        value = callbacks.onConsume(value, from);
        csned = Math.max(current - value, getLeast());
        if (current == csned) return;
        if (res().onConsume(this, from, current - csned)) {
            this.changed = true;
            current = csned;
        }
    }

    public void consume(float value) {
        consume(value, BonusResource.From.PLAY);
    }

    public void consume(IResourceEntity resEntity, BonusResource.From from) {
        if (entities == null) return;
        float csned = Math.max(current - 1, getLeast());
        if (current == csned) return;
        if (res().onConsume(this, from, resEntity)) {
            this.changed = true;
            current = csned;
        }
    }

    public void consume(IResourceEntity resEntity) {
        consume(resEntity, BonusResource.From.PLAY);
    }

    public void addExtraMax(float value) {
        extraMax += value;
        normalize();
        if (entities != null) {
            if (entities.size() < getMax() + extraMax) {
                entities.expand((int) extraMax);
            }
        }
    }

    public void addExtraLeast(float value) {
        extraLeast += value;
        normalize();
    }

    public void attack(LivingEntity target, float damage) {
        res().onAttack(target, this, damage, false);
    }

    public BoundHolder<BonusResource> resource() {
        return resource;
    }

    public void validateEntities() {
        if (entities == null) return;
        entities.validateEntities(owner.level());
    }

    public void addEntity(IResourceEntity entity) {
        initEntities();
        this.entities.add(entity);
    }

    public void removeEntity(IResourceEntity entity) {
        if (entities == null) return;
        this.entities.remove(entity);
    }

    public void removeEntities() {
        this.entities = null;
    }

    public boolean isEmpty() {
        return resource == null;
    }

    public void resetExtraEffects() {
        this.extraLeast = 0;
        this.extraMax = 0;
        if (this.entities != null) {
            this.entities.clearCallback();
        }
        callbacks.onReset();
        callbacks = new ResourceCallbacks(this);
        // set to true for better control
        this.isReset = true;
    }

    public LivingEntity getOwner() {
        return owner;
    }

    public void initEntities() {
        if (entities != null) return;
        entities = new ResourceEntities(new EvictingSlotArray<>((int) getMax()), this);
    }

    public void sycEntities() {
        if (entities == null) return;
        this.current = entities.size();
    }

    public void tick() {
        if (entities != null) {
            entities.validateEntities(owner.level());
            this.current = entities.size();
        }
        callbacks.onTick();
        if (changed && owner instanceof ServerPlayer player) {
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new ClientboundSyncResourcePacket(player.getId(), resource, current, extraMax));
        }
        this.changed = false;
        this.isReset = false;
    }

    public void onDeath(DamageSource source, ResourceCallbacks.CancelFlag flag) {
        callbacks.onDeath(source, flag);
    }

    public boolean isOnCooldown(BonusResource.Ability ability) {
        return res().isOnCooldown(this, ability);
    }

    public void startCooldown(BonusResource.Ability ability) {
        res().startCooldown(this, ability);
    }

    public int getCooldownTicks(BonusResource.Ability ability) {
        return res().getCooldownTicks(ability);
    }

    public boolean canInteractNow(IResourceEntity entity) {
        return res().canInteractNow(this, entity);
    }

    public void aoe(AABB center, Level level, float damage, double radius, boolean isSpecial) {
        res().onAoe(this, center, level, damage, radius, isSpecial);
    }

    public void addRecoverEntityCallback(Consumer<IResourceEntity> consumer) {
        initEntities();
        entities.addRecoverCallback(consumer);
    }

    public void addConsumeEntityCallback(Consumer<IResourceEntity> consumer) {
        initEntities();
        entities.addConsumeCallback(consumer);
    }

    /**
     * Currently it's on client side logic.
     */
    public void sendActionBar() {
        if (owner instanceof Player player && player.level().isClientSide) {
            int max = (int) this.getMax();
            int current = (int) this.getEffectiveCurrent();
            player.displayClientMessage(Component.translatable("fga.resource.display", resource.getId().getPath(), current, max).withStyle(ChatFormatting.LIGHT_PURPLE), true);
        }
    }

    /**
     * In resetCallback, you cannot assume {@literal BoundHolder<BonusResource> } item is valid,
     * It's probably invalid, but to assure the cleanup is done, we need to invoke it when holder is invalid.
     * @param o
     */
    public void addResetCallback(Consumer<ResourceInstance> o) {
        callbacks.addResetCallback(o);
    }

    public void addResourceTickCallback(Consumer<ResourceInstance> consumer) {
        callbacks.addTickCallback(consumer);
    }

    public void addRecoverValueCallback(TriFunction<ResourceInstance, Float, BonusResource.From, Float> function) {
        callbacks.addRecoverValueCallback(function);
    }

    public void addConsumeValueCallback(TriFunction<ResourceInstance, Float, BonusResource.From, Float> function) {
        callbacks.addConsumeValueCallback(function);
    }

    public void addOnHitCallback(PentaFunction<ResourceInstance, DamageSource, LivingEntity, Float, ResourceCallbacks.CancelFlag, Float> onHit) {
        callbacks.addOnHitCallback(onHit);
    }

    public void addOnHurtCallback(QuadFunction<ResourceInstance, DamageSource, Float, ResourceCallbacks.CancelFlag, Float> onHurt) {
        callbacks.addOnHurtCallback(onHurt);
    }

    /**
     * @param onKill return true means cancel kill
     */
    public void addKillCallback(QuadConsumer<ResourceInstance, Entity, DamageSource, ResourceCallbacks.CancelFlag> onKill) {
        callbacks.addKillCallback(onKill);
    }

    /**
     * @param onDeath return true means cancel death
     */
    public void addDeathCallback(TriConsumer<ResourceInstance, DamageSource, ResourceCallbacks.CancelFlag> onDeath) {
        callbacks.addDeathCallback(onDeath);
    }

    public void addEffectApplicableCallback(TriConsumer<ResourceInstance, MobEffectInstance, ResourceCallbacks.CancelFlag> onEffectApplicable) {
        callbacks.addEffectApplicableCallback(onEffectApplicable);
    }

    public void addOnShieldBlockCallback(PentaFunction<ResourceInstance, DamageSource, Float, ResourceCallbacks.ShieldBlockEventContext, ResourceCallbacks.CancelFlag, Float> onBlock) {
        callbacks.addOnShieldBlockCallback(onBlock);
    }

    public void addApothCritFinishedCallback(PentaFunction<ResourceInstance, DamageSource, LivingEntity, Float, WrappedCritContext, Float> onApothCritFinished) {
        callbacks.addApothCritFinishedCallback(onApothCritFinished);
    }

    public void addOnProjectileImpact(QuadConsumer<ResourceInstance, Projectile, HitResult, ResourceCallbacks.CancelFlag> consumer) {
        callbacks.addOnProjectileImpact(consumer);
    }

    public void addOnKnockBackCallback(TriConsumer<ResourceInstance, ResourceCallbacks.KnockBackEventContext, ResourceCallbacks.CancelFlag> consumer) {
        callbacks.addOnKnockBackCallback(consumer);
    }

    public <T> List<T> getValidEntities(Level level, Class<T> iResourceEntityClass) {
        if (entities == null) return List.of();
        return entities.getValidEntities(level, iResourceEntityClass);
    }

    public int entityCount() {
        if (entities == null) return -1;
        return entities.size();
    }

    public int lastEntityIndex() {
        if (entities == null) return -1;
        return entities.getLastIndex();
    }

    public float onHurt(DamageSource source, float damage, ResourceCallbacks.CancelFlag flag) {
        return callbacks.onHurt(source, damage, flag);
    }

    public float onHit(DamageSource source, LivingEntity target, float damage, ResourceCallbacks.CancelFlag flag) {
        return callbacks.onHit(source, target, damage, flag);
    }

    public void onKill(LivingEntity dead, DamageSource source, ResourceCallbacks.CancelFlag flag) {
        callbacks.onKill(dead, source, flag);
    }

    public void onProjectileImpact(Projectile projectile, HitResult result, ResourceCallbacks.CancelFlag flag) {
        callbacks.onProjectileImpact(projectile, result, flag);
    }

    public float onApothCritFinished(DamageSource source, LivingEntity target, float damage, WrappedCritContext context) {
        return callbacks.onApothCritFinished(source, target, damage, context);
    }

    public float onShieldBlock(DamageSource source, float damage, ResourceCallbacks.ShieldBlockEventContext ctx, ResourceCallbacks.CancelFlag flag) {
        return callbacks.onShieldBlock(source, damage, ctx, flag);
    }

    public void mark(LivingEntity owner, LivingEntity target, int duration) {
        res().onMark(this, owner, target, duration);
    }

    public void renderClientVisual() {
        res().onRenderClientVisual(this);
    }

    public boolean isStateChanged() {
        return changed || isReset;
    }

    public void onKnockBack(ResourceCallbacks.KnockBackEventContext ctx, ResourceCallbacks.CancelFlag flag) {
        callbacks.onKnockBack(this, ctx, flag);
    }
}
