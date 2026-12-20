package net.kayn.fallen_gems_affixes.attachment.augment;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.RecordBuilder;
import io.netty.buffer.ByteBuf;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentCompData;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import org.jetbrains.annotations.NotNull;

import java.util.*;

@SuppressWarnings("rawtypes")
public class LiveAugments implements Iterable<Map.Entry<BoundHolder<AugmentMeta>, AugmentInstance>> {
    private final Map<BoundHolder<AugmentMeta>, AugmentInstance> map;
    public static final LiveAugments EMPTY = new LiveAugments(Map.of());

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

    public static final Codec<LiveAugments> CODEC = Codec.list(INSTANCE_CODEC).xmap(
            list -> {
                Map<BoundHolder<AugmentMeta>, AugmentInstance> map = new HashMap<>();
                for (AugmentInstance inst : list) {
                    map.put(inst.meta(), inst);
                }
                return new LiveAugments(map);
                },
            augments -> new ArrayList<>(augments.map.values())
    );

    public static final StreamCodec<ByteBuf, AugmentInstance> AUGMENT_INSTANCE_STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public AugmentInstance decode(ByteBuf buf) {
                    BoundHolder<AugmentMeta> meta = Fallen.FGARegistries.AUGMENT_REGISTRY.getHolderStreamCodec().decode(buf);
                    @SuppressWarnings("unchecked")
                    StreamCodec<ByteBuf, ? extends IAugmentCompData> comp = meta.get().getCompStreamCodec();
                    IAugmentCompData data = comp.decode(buf);
                    return new AugmentInstance(meta, data);
                }

                @Override
                public void encode(ByteBuf buf, AugmentInstance value) {
                    Fallen.FGARegistries.AUGMENT_REGISTRY.getHolderStreamCodec().encode(buf, value.meta());
                    @SuppressWarnings("unchecked")
                    StreamCodec<ByteBuf, IAugmentCompData> inner = (StreamCodec<ByteBuf, IAugmentCompData>) value.meta().get().getCompStreamCodec();
                    inner.encode(buf, value.compData());
                }
            };

    public static final StreamCodec<ByteBuf, LiveAugments> STREAM_CODEC =
            ByteBufCodecs.collection(ArrayList::new, AUGMENT_INSTANCE_STREAM_CODEC)
                    .map(
                            list -> {
                                if (list.isEmpty()) {
                                    return LiveAugments.EMPTY;
                                }
                                Map<BoundHolder<AugmentMeta>, AugmentInstance> map = new HashMap<>();
                                for (AugmentInstance inst : list) {
                                    map.put(inst.meta(), inst);
                                }
                                return new LiveAugments(map);
                            },
                            live -> new ArrayList<>(live.map.values())
                    );

    private LiveAugments(Map<BoundHolder<AugmentMeta>, AugmentInstance> map) {
        this.map = Collections.unmodifiableMap(map);
    }

    public static LiveAugments of(Map<BoundHolder<AugmentMeta>, AugmentInstance> instances) {
        return new LiveAugments(instances);
    }

    public Set<BoundHolder<AugmentMeta>> augments() {
        return map.keySet();
    }

    public Collection<AugmentInstance> instances() {
        return map.values();
    }

    public AugmentInstance get(BoundHolder<AugmentMeta> aug) {
        return map.get(aug);
    }

    public IAugmentCompData getData(BoundHolder<AugmentMeta> aug) {
        AugmentInstance ins = get(aug);
        return ins == null ? null : ins.compData();
    }

    public boolean contains(BoundHolder<AugmentMeta> aug) {
        return map.containsKey(aug);
    }

    public Set<Map.Entry<BoundHolder<AugmentMeta>, AugmentInstance>> entries() {
        return map.entrySet();
    }

    public int size() {
        return map.size();
    }

    public boolean isEmpty() {
        return size() == 0;
    }

    @Override
    public @NotNull Iterator<Map.Entry<BoundHolder<AugmentMeta>, AugmentInstance>> iterator() {
        return map.entrySet().iterator();
    }

    public Map<BoundHolder<AugmentMeta>, AugmentInstance> toMap() {
        return new HashMap<>(map);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof LiveAugments augments)) return false;
        return Objects.equals(map, augments.map);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(map);
    }
}
