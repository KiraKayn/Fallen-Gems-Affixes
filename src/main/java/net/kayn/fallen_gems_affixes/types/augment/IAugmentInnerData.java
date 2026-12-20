package net.kayn.fallen_gems_affixes.types.augment;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.RecordBuilder;
import net.kayn.fallen_gems_affixes.Fallen;
import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ICodecProvider;
import org.jetbrains.annotations.NotNull;

public interface IAugmentInnerData extends ICodecProvider<IAugmentInnerData> {

    public static final Codec<IAugmentInnerData> BY_TYPE_CODEC = new Codec<>() {
        @Override
        public <T> DataResult<Pair<IAugmentInnerData, T>> decode(DynamicOps<T> ops, T input) {
            return ops.getMap(input).flatMap(map -> {
                T typeValue = map.get("type");
                if (typeValue == null) {
                    return DataResult.error(() -> "Missing 'type' field");
                }
                return ResourceLocation.CODEC.parse(ops, typeValue).flatMap(id -> {
                    IAugment augment = Fallen.FGARegistries.AUGMENT_REGISTRY.getAug(id);
                    if (augment == null) {
                        return DataResult.error(() -> "Unknown augment type: " + id);
                    }
                    T innerValue = map.get("inner_data");
                    if (innerValue == null) {
                        return DataResult.error(() -> "Missing 'meta_data' for type " + id);
                    }
                    @SuppressWarnings("unchecked")
                    Codec<IAugmentInnerData> codec = (Codec<IAugmentInnerData>) augment.getDataLoadCodec();
                    return codec.decode(ops, innerValue);
                });
            });
        }

        @Override
        public <T> DataResult<T> encode(IAugmentInnerData value, DynamicOps<T> ops, T prefix) {
            IAugment type = value.getType();
            ResourceLocation id = type.getId();
            if (id == null) {
                return DataResult.error(() -> "Unregistered augment type: " + type);
            }
            @SuppressWarnings("unchecked")
            Codec<IAugmentInnerData> innerCodec = (Codec<IAugmentInnerData>) value.getCodec();
            RecordBuilder<T> builder = ops.mapBuilder();
            builder.add("type", ResourceLocation.CODEC.encodeStart(ops, id));
            builder.add("inner_data", innerCodec.encodeStart(ops, value));
            return builder.build(prefix);
        }
    };
    IAugmentInnerData EMPTY = new IAugmentInnerData() {

        @Override
        public Codec<? extends IAugmentInnerData> getCodec() {
            return Codec.unit(EMPTY);
        }

        @Override
        public @NotNull IAugment getType() {
            return IAugment.NONE;
        }
    };

    @NotNull IAugment getType();
}
