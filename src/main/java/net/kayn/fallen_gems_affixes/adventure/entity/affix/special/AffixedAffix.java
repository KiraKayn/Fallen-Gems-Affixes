//package net.kayn.fallen_gems_affixes.adventure.entity.affix.special;
//
//import com.mojang.datafixers.util.Pair;
//import com.mojang.serialization.Codec;
//import com.mojang.serialization.DataResult;
//import com.mojang.serialization.DynamicOps;
//import com.mojang.serialization.Encoder;
//import com.mojang.serialization.codecs.RecordCodecBuilder;
//import dev.shadowsoffire.apotheosis.affix.Affix;
//import dev.shadowsoffire.apotheosis.affix.AffixRegistry;
//import dev.shadowsoffire.placebo.reload.DynamicHolder;
//import net.kayn.fallen_gems_affixes.adventure.entity.affix.EntityAffix;
//import net.minecraft.resources.ResourceLocation;
//
//import java.util.Map;
//
//public class AffixedAffix extends EntityAffix {
//
//    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath("fallen_gems_affixes", "affixed");
//    private Map<ResourceLocation, DynamicHolder<Affix>> affixMap;
//    public static final Codec<AffixedAffix> CODEC = RecordCodecBuilder.create(inst ->
//            inst.group(Codec.unboundedMap(ResourceLocation.CODEC, Codec.stringResolver(s -> s.getId().toString(), s -> AffixRegistry.INSTANCE.holder(ResourceLocation.parse(s))))
//                    .fieldOf("affixes").forGetter(a -> a.affixMap)
//            ).apply(inst, AffixedAffix::new));
//
//    public AffixedAffix(Map<ResourceLocation, DynamicHolder<Affix>> affixMap) {
//        this.affixMap = affixMap;
//    }
//
//    @Override
//    public ResourceLocation getType() {
//        return TYPE;
//    }
//
//    @Override
//    public Codec<? extends EntityAffix> fallen_lib$getCodec() {
//        return CODEC;
//    }
////    public record AffixedEntry(String name, DynamicHolder<? extends Affix> affixHolder) {
////        public static final Codec<DynamicHolder<? extends Affix>> AFFIX_HOLDER_CODEC = Codec.stringResolver(s -> s.getId().toString(), s -> AffixRegistry.INSTANCE.holder(ResourceLocation.parse(s)));
////        public static final Codec<AffixedEntry> ENTRY_CODEC = RecordCodecBuilder.create(inst ->
////            inst.group(
////                    Codec.STRING.fieldOf("name").forGetter(a -> a.name),
////                    AFFIX_HOLDER_CODEC.fieldOf("affix").forGetter(a -> a.affixHolder)
////            ).apply(inst, AffixedEntry::new)
////        );
////    }
//}
