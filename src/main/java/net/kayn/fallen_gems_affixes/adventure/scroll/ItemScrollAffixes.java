package net.kayn.fallen_gems_affixes.adventure.scroll;

import com.mojang.serialization.Codec;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixRegistry;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import io.netty.buffer.ByteBuf;
import it.unimi.dsi.fastutil.objects.Object2FloatLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.ObjectSet;
import it.unimi.dsi.fastutil.objects.ObjectSets;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

public class ItemScrollAffixes {

    public static final ItemScrollAffixes EMPTY = new ItemScrollAffixes(new Object2FloatLinkedOpenHashMap<>());

    private final Object2FloatLinkedOpenHashMap<DynamicHolder<Affix>> affixes;

    private ItemScrollAffixes(Object2FloatLinkedOpenHashMap<DynamicHolder<Affix>> affixes) {
        this.affixes = affixes;

        for (Object2FloatMap.Entry<DynamicHolder<Affix>> entry : affixes.object2FloatEntrySet()) {
            float level = entry.getFloatValue();
            if (level < 0 || level > Affix.MAX_LEVEL) {
                throw new IllegalArgumentException("Affix " + entry.getKey() + " has invalid level " + level);
            }
        }
    }

    public static final Codec<ItemScrollAffixes> CODEC = Codec.unboundedMap(AffixRegistry.INSTANCE.holderCodec(), Codec.floatRange(0, Affix.MAX_LEVEL))
            .xmap(Object2FloatLinkedOpenHashMap::new, Function.identity())
            .xmap(ItemScrollAffixes::new, i -> i.affixes);

    public static final StreamCodec<ByteBuf, ItemScrollAffixes> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(Object2FloatLinkedOpenHashMap::new, AffixRegistry.INSTANCE.holderStreamCodec(), ByteBufCodecs.FLOAT),
            ia -> ia.affixes,
            ItemScrollAffixes::new);

    public boolean isEmpty() {
        return this.affixes.isEmpty();
    }
    
    public boolean contains(DynamicHolder<Affix> affix) {
        return affixes.containsKey(affix);
    }

    public int size() {
        return this.affixes.size();
    }

    public ItemScrollAffixes.Builder toBuilder() {
        return new ItemScrollAffixes.Builder(this);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ItemScrollAffixes affixes1)) return false;
        return Objects.equals(affixes, affixes1.affixes);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(affixes);
    }

    public static class Builder {

        Object2FloatLinkedOpenHashMap<DynamicHolder<Affix>> affixes = new Object2FloatLinkedOpenHashMap<>();

        public Builder(ItemScrollAffixes base) {
            this.affixes.putAll(base.affixes);
        }

        public ItemScrollAffixes.Builder put(DynamicHolder<Affix> affix, float level) {
            if (level < 0) {
                this.affixes.removeFloat(affix);
            }
            else {
                this.affixes.put(affix, Math.clamp(level, 0, Affix.MAX_LEVEL));
            }
            return this;
        }

        public ItemScrollAffixes.Builder upgrade(DynamicHolder<Affix> affix, float level) {
            if (level > 0) {
                this.affixes.merge(affix, Math.clamp(level, 0, Affix.MAX_LEVEL), Float::max);
            }
            return this;
        }

        public ItemScrollAffixes.Builder remove(DynamicHolder<Affix> affix) {
            this.affixes.removeFloat(affix);
            return this;
        }

        public ItemScrollAffixes.Builder removeIf(Predicate<DynamicHolder<Affix>> filter) {
            this.affixes.keySet().removeIf(filter);
            return this;
        }

        public float getLevel(DynamicHolder<Affix> key) {
            return this.affixes.getFloat(key);
        }

        public boolean isEmpty() {
            return this.affixes.isEmpty();
        }

        public int size() {
            return this.affixes.size();
        }

        public ObjectSet<Object2FloatMap.Entry<DynamicHolder<Affix>>> entrySet() {
            return ObjectSets.unmodifiable(this.affixes.object2FloatEntrySet());
        }

        public ObjectSet<DynamicHolder<Affix>> keySet() {
            return ObjectSets.unmodifiable(this.affixes.keySet());
        }

        public ItemScrollAffixes build() {
            return new ItemScrollAffixes(this.affixes);
        }

    }
}
