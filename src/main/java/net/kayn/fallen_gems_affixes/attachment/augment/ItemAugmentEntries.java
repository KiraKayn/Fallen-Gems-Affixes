package net.kayn.fallen_gems_affixes.attachment.augment;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.RecordBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentCompData;
import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import java.util.Map;
import java.util.Objects;

public class ItemAugmentEntries {
    private final Map<BoundHolder<AugmentMeta>, IAugmentCompData> entries;
    public static final Codec<AugmentInstance> INSTANCE_CODEC = new Codec<>() {
        @Override
        public <T> DataResult<Pair<AugmentInstance, T>> decode(DynamicOps<T> ops, T input) {
            return ops.getMap(input).flatMap(map -> {
                T typeValue = map.get("type");
                if (typeValue == null) {
                    return DataResult.error(() -> "Missing 'type' field");
                }
                return ResourceLocation.CODEC.parse(ops, typeValue).flatMap(id -> {
                    BoundHolder<AugmentMeta> meta = Fallen.FGARegistries.AUGMENT_REGISTRY.holder(id);
                    if (!meta.isValid()) {
                        return DataResult.error(() -> "Unknown augment type: " + id);
                    }
                    T innerValue = map.get("data");
                    if (innerValue == null) {
                        return DataResult.error(() -> "Missing 'data' for type " + id);
                    }
                    Codec<? extends IAugmentCompData> innerCodec = meta.get().getCompCodec();
                    return innerCodec.parse(ops, innerValue).map(data -> Pair.of(new AugmentInstance(meta, data), ops.empty()));
                });
            });
        }

        @Override
        public <T> DataResult<T> encode(AugmentInstance value, DynamicOps<T> ops, T prefix) {
            BoundHolder<AugmentMeta> meta = value.meta();
            if (!meta.isValid()) {
                return DataResult.error(() -> "Unregistered augment type: " + meta.getId());
            }
            @SuppressWarnings("unchecked")
            Codec<IAugmentCompData> compCodec = (Codec<IAugmentCompData>) value.meta().get().getCompCodec();
            RecordBuilder<T> builder = ops.mapBuilder();
            builder.add("type", ResourceLocation.CODEC.encodeStart(ops, meta.getId()));
            builder.add("data", compCodec.encodeStart(ops, value.compData()));
            return builder.build(prefix);
        }
    };

    public ItemAugmentEntries(Map<BoundHolder<AugmentMeta>, IAugmentCompData> entries) {
        this.entries = entries;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ItemAugmentEntries that)) return false;
        return Objects.equals(entries, that.entries);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(entries);
    }
}
