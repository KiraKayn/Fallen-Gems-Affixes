package net.kayn.fallen_gems_affixes.adventure.entity;

import com.mojang.serialization.Codec;
import dev.shadowsoffire.apotheosis.affix.Affix;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.kayn.fallen_gems_affixes.Fallen;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import java.util.function.Function;
import java.util.function.Predicate;

public class EntityAffixes {
    public static final EntityAffixes EMPTY = new EntityAffixes(new Object2FloatOpenHashMap<>());

    private final Object2FloatOpenHashMap<BoundHolder<EntityAffixBehavior>> affixes;

    private EntityAffixes(Object2FloatOpenHashMap<BoundHolder<EntityAffixBehavior>> affixes) {
        this.affixes = affixes;

        for (Object2FloatMap.Entry<BoundHolder<EntityAffixBehavior>> entry : affixes.object2FloatEntrySet()) {
            float level = entry.getFloatValue();
            if (level < 0 || level > Affix.MAX_LEVEL) {
                throw new IllegalArgumentException("EntityAffix " + entry.getKey() + " has invalid level " + level);
            }
        }
    }

    public static final Codec<EntityAffixes> CODEC = Codec.unboundedMap(Fallen.FGARegistries.ENTITY_AFFIX_REGISTRY.getHolderCodec(), Codec.floatRange(0, Affix.MAX_LEVEL))
            .xmap(Object2FloatOpenHashMap::new, Function.identity())
            .xmap(EntityAffixes::new, i -> i.affixes);

    public static final StreamCodec<ByteBuf, EntityAffixes> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(Object2FloatOpenHashMap::new, Fallen.FGARegistries.ENTITY_AFFIX_REGISTRY.getHolderStreamCodec(), ByteBufCodecs.FLOAT),
            ia -> ia.affixes,
            EntityAffixes::new);

    public boolean isEmpty() {
        return this.affixes.isEmpty();
    }

    public int size() {
        return this.affixes.size();
    }

    public ObjectSet<Object2FloatMap.Entry<BoundHolder<EntityAffixBehavior>>> entrySet() {
        return ObjectSets.unmodifiable(this.affixes.object2FloatEntrySet());
    }

    public ObjectSet<BoundHolder<EntityAffixBehavior>> keySet() {
        return ObjectSets.unmodifiable(this.affixes.keySet());
    }

    public EntityAffixes.Builder toBuilder() {
        return new EntityAffixes.Builder(this);
    }

    public float getLevel(BoundHolder<EntityAffixBehavior> affix) {
        return affixes.getFloat(affix);
    }

    public static class Builder {

        Object2FloatOpenHashMap<BoundHolder<EntityAffixBehavior>> affixes = new Object2FloatOpenHashMap<>();

        public Builder(EntityAffixes base) {
            this.affixes.putAll(base.affixes);
        }

        public EntityAffixes.Builder put(BoundHolder<EntityAffixBehavior> affix, float level) {
            if (level < 0) {
                this.affixes.removeFloat(affix);
            }
            else {
                this.affixes.put(affix, Math.clamp(level, 0, Affix.MAX_LEVEL));
            }
            return this;
        }

        public EntityAffixes.Builder upgrade(BoundHolder<EntityAffixBehavior> affix, float level) {
            if (level > 0) {
                this.affixes.merge(affix, Math.clamp(level, 0, Affix.MAX_LEVEL), Float::max);
            }
            return this;
        }

        public EntityAffixes.Builder remove(BoundHolder<EntityAffixBehavior> affix) {
            this.affixes.removeFloat(affix);
            return this;
        }

        public EntityAffixes.Builder removeIf(Predicate<BoundHolder<EntityAffixBehavior>> filter) {
            this.affixes.keySet().removeIf(filter);
            return this;
        }

        public float getLevel(BoundHolder<EntityAffixBehavior> key) {
            return this.affixes.getFloat(key);
        }

        public boolean isEmpty() {
            return this.affixes.isEmpty();
        }

        public int size() {
            return this.affixes.size();
        }

        public ObjectSet<Object2FloatMap.Entry<BoundHolder<EntityAffixBehavior>>> entrySet() {
            return ObjectSets.unmodifiable(this.affixes.object2FloatEntrySet());
        }

        public ObjectSet<BoundHolder<EntityAffixBehavior>> keySet() {
            return ObjectSets.unmodifiable(this.affixes.keySet());
        }

        public EntityAffixes build() {
            return new EntityAffixes(this.affixes);
        }

    }
}
