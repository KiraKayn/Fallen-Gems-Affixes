package net.kayn.fallen_gems_affixes.util;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import dev.shadowsoffire.apotheosis.Apotheosis;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixRegistry;
import dev.shadowsoffire.apotheosis.socket.gem.bonus.GemBonus;
import net.kayn.fallen_gems_affixes.mixin.accessor.DynamicRegistryAccessor;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.fml.ModList;
import net.rtxyd.fallen.lib.runtime.forgemod.util.FriendlyByteBufCodec;
import net.rtxyd.fallen.lib.runtime.forgemod.util.Indexed;

import java.util.*;
import java.util.function.Function;
import java.util.function.Supplier;

public class CodecUtil {
    public static final Codec<Holder<MobEffect>> HOLDER_MOB_EFFECT_CODEC = BuiltInRegistries.MOB_EFFECT.holderByNameCodec();

    public static <T> FriendlyByteBufCodec<T> unitCodecF(Supplier<T> ctor) {
        return new FriendlyByteBufCodec<T>() {
            @Override
            public T decode(FriendlyByteBuf friendlyByteBuf) {
                return ctor.get();
            }

            @Override
            public void encode(FriendlyByteBuf o, T t) {
            }
        };
    }

    private static <T> DataResult<Dynamic<T>> field(Dynamic<T> dyn, String name) {
        return dyn.get(name).flatMap(d -> DataResult.success(d)).mapError(e -> "Missing '" + name + "': " + e);
    }

    public static final Codec<GemBonus> CONDITIONAL_CAT_CODEC = new Codec<>() {

        @Override
        public <T> DataResult<T> encode(GemBonus input, DynamicOps<T> ops, T prefix) {
            return DataResult.error(() -> "Encoding is not supported");
        }

        @Override
        public <T> DataResult<Pair<GemBonus, T>> decode(DynamicOps<T> ops, T input) {
            Dynamic<T> dynamic = new Dynamic<>(ops, input);
            Optional<Dynamic<T>> conCatOpt = dynamic.get("con_cat").result();
            if (conCatOpt.isEmpty()) {
                return DataResult.error(() -> "Missing 'con_cat' field");
            }
            Dynamic<T> conCatDyn = conCatOpt.get();
            Optional<Pair<Set<ConditionalLootCategory>, T>> conCats = ConditionalLootCategory.SET_CODEC.decode(conCatDyn).result();
            if (conCats.isEmpty()) {
                return DataResult.error(() -> "Can't parse conditional loot category");
            }
            Optional<Dynamic<T>> bonusOpt = dynamic.get("bonus").result();
            if (bonusOpt.isEmpty()) {
                return DataResult.error(() -> "Missing 'bonus' field");
            }
            Optional<String> type = bonusOpt.get().get("type").asString().result();
            if (type.isEmpty()) {
                return DataResult.error(() -> "Missing 'type' field");
            }
            Dynamic<T> bonusDyn = bonusOpt.get();
            Optional<Dynamic<T>> unmodifiedGemClassOpt = bonusDyn.get("gem_class").result();
            if (unmodifiedGemClassOpt.isEmpty()) {
                return DataResult.error(() -> "Missing 'gem_class' field");
            }
            Dynamic<T> unmodifiedGemClass = unmodifiedGemClassOpt.get();
            Optional<Dynamic<T>> unmodifiedTypesOpt = unmodifiedGemClass.get("types").result();
            if (unmodifiedTypesOpt.isEmpty()) {
                return DataResult.error(() -> "Missing 'types' field");
            }
            Dynamic<T> unmodifiedTypesDyn = unmodifiedTypesOpt.get();
            List<Dynamic<T>> tempList = new ArrayList<>(unmodifiedTypesDyn.asList(Function.identity()));
            for (ConditionalLootCategory conCat : conCats.get().getFirst()) {
                if (conCat.test()) {
                    tempList.add(unmodifiedTypesDyn.createString(conCat.cat().toString()));
                }
            }
            Dynamic<T> modifiedBonus = bonusDyn.set("gem_class", unmodifiedGemClass.set("types", unmodifiedTypesDyn.createList(tempList.stream())));
            Codec<? extends GemBonus> defaultCodec = GemBonus.CODEC.getValue(ResourceLocation.parse(type.get()));
            if (defaultCodec == null) {
                return DataResult.error(() -> "Unknown GemBonus type: " + type.get());
            }
            return defaultCodec.decode(modifiedBonus).map(p -> Pair.of(p.getFirst(), p.getSecond()));
        }
    };

    @SuppressWarnings("unchecked")
    public static final Codec<Affix> CONDITIONAL_AFFIX_TYPE_CODEC = new Codec<>() {
        @Override
        public <T> DataResult<Pair<Affix, T>> decode(DynamicOps<T> ops, T input) {
            Dynamic<T> dyn = new Dynamic<>(ops, input);

            Optional<Dynamic<T>> affixOpt = dyn.get("affix").result();
            if (affixOpt.isEmpty()) {
                return DataResult.error(() -> "Missing 'affix' field");
            }
            Dynamic<T> affix = affixOpt.get();
            Optional<String> defaultAffixTypeOpt = affix.get("type").asString().result();
            if (defaultAffixTypeOpt.isEmpty()) {
                return DataResult.error(() -> "Can't find valid affix type, no default type provided");
            }
            String defaultAffixType = defaultAffixTypeOpt.get();
            Optional<Dynamic<T>> valuesOpt = affix.get("values").result();
            if (valuesOpt.isEmpty()) {
                return DataResult.error(() -> "Missing 'values' field");
            }
            Map<Dynamic<T>, Dynamic<T>> unmodifiableValues = valuesOpt.get().asMap(Function.identity(), Function.identity());
            Map<Dynamic<T>, Dynamic<T>> tempValues = new HashMap<>(unmodifiableValues);
            tempValues.entrySet().removeIf(e -> {
                String key = e.getKey().asString("");
                if (key.isEmpty()) return false;
                ResourceLocation loc = ResourceLocation.parse(key);
                String modid = loc.getNamespace();
                if (modid.equals(Apotheosis.MODID)) return false;
                if (!ModList.get().isLoaded(modid)) return true;
                return false;
            });
            affix = affix.set("values", affix.createMap(tempValues));
            dyn = dyn.set("affix", affix.set("values", affix.createMap(tempValues)));

            Optional<Dynamic<T>> conCatOpt = affix.get("con_cat").result();
            if (!conCatOpt.isEmpty()) {
                Optional<Pair<Set<ConditionalLootCategory>, T>> conCats = ConditionalLootCategory.SET_CODEC.decode(conCatOpt.get()).result();
                if (conCats.isEmpty()) {
                    return DataResult.error(() -> "Can't parse conditional loot category");
                }
                String categoryName = "categories";
                Optional<Dynamic<T>> unmodifiableTypesOpt = affix.get("categories").result();
                if (unmodifiableTypesOpt.isEmpty()) {
                    unmodifiableTypesOpt = affix.get("types").result();
                    if (unmodifiableTypesOpt.isEmpty()) {
                        return DataResult.error(() -> "Missing 'categories'/'types' field");
                    }
                    categoryName = "types";
                }
                Dynamic<T> unmodifiableTypes = unmodifiableTypesOpt.get();
                List<Dynamic<T>> tempList = new ArrayList<>(unmodifiableTypes.asList(Function.identity()));
                for (ConditionalLootCategory conCat : conCats.get().getFirst()) {
                    if (conCat.test()) {
                        tempList.add(unmodifiableTypes.createString(conCat.cat().toString()));
                    }
                }
                affix = affix.set(categoryName, unmodifiableTypes.createList(tempList.stream()));
                dyn = dyn.set("affix", affix);
            }

            Codec<? extends Affix> actualCodec = (Codec<? extends Affix>) ((DynamicRegistryAccessor) AffixRegistry.INSTANCE).getCodecs().getValue(ResourceLocation.tryParse(defaultAffixType));
            Optional<Dynamic<T>> conTypeOpt = dyn.get("con_type").result();
            String realType = defaultAffixType;
            if (!conTypeOpt.isEmpty()) {

                Optional<Pair<Set<ConditionalType>, T>> conAffixesOpt = ConditionalType.SET_CODEC.decode(conTypeOpt.get()).result();
                if (conAffixesOpt.isEmpty()) {
                    return DataResult.error(() -> "Can't decode conditional bonus");
                }
                Set<ConditionalType> conTypes = conAffixesOpt.get().getFirst();


                for (ConditionalType conType : conTypes) {
                    if (conType.test()) {
                        realType = conType.type();
                    }
                }

                actualCodec = (Codec<? extends Affix>) ((DynamicRegistryAccessor) AffixRegistry.INSTANCE).getCodecs().getValue(ResourceLocation.tryParse(realType));
            }

            if (actualCodec == null) {
                return DataResult.error(() -> "Unknown GemBonus type: " + defaultAffixType);
            }
            return actualCodec.decode(affix).map(p -> Pair.of(p.getFirst(), p.getSecond()));
        }

        @Override
        public <T> DataResult<T> encode(Affix input, DynamicOps<T> ops, T prefix) {
            throw new UnsupportedOperationException();
        }
    };

    public static <T> Codec<Indexed<T>> toDefaultIndexedCodec(Codec<T> codec) {
        Codec<Pair<T, Integer>> entryCodec = Codec.pair(
                codec,
                Codec.INT
        );

        return new Codec<>() {
            @Override
            public <R> DataResult<R> encode(Indexed<T> input, DynamicOps<R> ops, R prefix) {
                return entryCodec.encode(Pair.of(input.get(), input.getId()), ops, prefix);
            }

            @Override
            public <R> DataResult<Pair<Indexed<T>, R>> decode(DynamicOps<R> ops, R input) {
                return entryCodec.decode(ops, input).map(pair -> {
                    Pair<T, Integer> pairFirst = pair.getFirst();
                    return Pair.of(Indexed.simple(pairFirst.getSecond(), pairFirst.getFirst()), ops.empty());
                });
            }
        };
    }

    public static <T> Optional<Dynamic<T>> getNested(Dynamic<T> root, String[] path) {
        if (path.length == 0) return Optional.of(root);

        String key = path[0];
        if (path.length == 1) {
            return root.get(key).result();
        } else {
            Optional<Dynamic<T>> dynOpt = root.get(key).result();
            if (dynOpt.isEmpty()) {
                return Optional.empty();
            }
            return getNested(dynOpt.get(), Arrays.copyOfRange(path, 1, path.length));
        }
    }

    public static <T> Optional<Dynamic<T>> updateNested(Dynamic<T> root, String[] path, Dynamic<T> newValue) {
        if (path.length == 0) return Optional.of(root);

        String key = path[0];
        if (path.length == 1) {
            Optional<Dynamic<T>> dynOpt = root.get(key).result();
            if (dynOpt.isEmpty()) {
                return Optional.empty();
            }
            root.set(key, newValue);
        } else {
            Optional<Dynamic<T>> dynOpt = root.get(key).result();
            if (dynOpt.isEmpty()) {
                return Optional.empty();
            }
            return Optional.of(root.set(key, updateNested(dynOpt.get(), Arrays.copyOfRange(path, 1, path.length), newValue).get()));
        }
        return Optional.of(root);
    }
}
