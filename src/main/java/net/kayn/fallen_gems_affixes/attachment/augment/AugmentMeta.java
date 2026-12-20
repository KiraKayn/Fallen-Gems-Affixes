package net.kayn.fallen_gems_affixes.attachment.augment;

import com.mojang.datafixers.Products;
import com.mojang.datafixers.kinds.App;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import io.netty.buffer.ByteBuf;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentCompData;
import net.kayn.fallen_gems_affixes.types.augment.IAugment;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentInnerData;
import net.kayn.fallen_gems_affixes.util.ConditionalLootCategory;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.ItemAttributeModifierEvent;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.WrappedCritContext;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ICodecProvider;
import net.rtxyd.fallen.lib.util.ins_attr.InsAttributeModifier;

import java.util.Collections;
import java.util.Map;
import java.util.Set;


public class AugmentMeta implements ICodecProvider<AugmentMeta> {
    private final AugmentGeneral general;
    private final IAugment augment;
    private final IAugmentInnerData innerData;
    public static final AugmentMeta EMPTY = new AugmentMeta(AugmentGeneral.EMPTY, IAugment.NONE, IAugmentInnerData.EMPTY);
    @SuppressWarnings("unchecked")
    public static <T extends IAugmentInnerData> Codec<AugmentMeta> codecCreate(Codec<T> innerDataCodec) {
        return RecordCodecBuilder.create(ins ->
            ins.group(
                    AugmentGeneral.generalCodec(),
                    IAugment.CODEC.fieldOf("augment").forGetter(t -> t.augment),
                    innerDataCodec.fieldOf("inner_data").forGetter(t -> (T) t.innerData)
            ).apply(ins, AugmentMeta::new));
    }

    private AugmentMeta(AugmentGeneral general, IAugment augment, IAugmentInnerData defaultData) {
        this.general = general;
        this.augment = augment;
        this.innerData = defaultData;
    }

    public IAugment aug() {
        return augment;
    }

    // we shouldn't change the default data, it should be frozon after registered
    public IAugmentInnerData getInnerData() {
        return innerData;
    }

    public static IAugmentInnerData getDefaultDataFallback(IAugment augment) {
        AugmentMeta meta = Fallen.FGARegistries.AUGMENT_REGISTRY.getValue(augment.getId());
        if (meta == null) return augment.fallbackInnerData();
        return meta.innerData;
    }

    @Override
    public Codec<AugmentMeta> getCodec() {
        return augment.getMetaDataCodec();
    }

    public Codec<? extends IAugmentCompData> getCompCodec() {
        return augment.getCompCodec();
    }

    public StreamCodec<ByteBuf, ? extends IAugmentCompData> getCompStreamCodec() {
        return augment.getCompStreamCodec();
    }

    public boolean canApplyTo(LootCategory cat) {
        return general.categories.isEmpty() || general.categories.contains(cat);
    }

    public Set<LootCategory> getCategories() {
        return general.categories;
    }

    public AugmentInstance createInstance() {
        return new AugmentInstance(Fallen.FGARegistries.AUGMENT_REGISTRY.holder(this), augment.defaultCompData());
    }

    public boolean onApply(ItemStack stack, Map<BoundHolder<AugmentMeta>, AugmentInstance> augments, AugmentInstance inst) {
        return augment.onApply(stack, augments, inst);
    }

    public boolean onAssemble(ItemStack result, ItemStack augmentItem, SmithingRecipeInput cont, Level level) {
        return augment.onAssemble(result, augmentItem, this, cont, level);
    }

    public void onCombinerResultTake(ItemStack stack, Slot slot, Player player) {
        augment.onCombinerResultTake(stack, slot, player, this);
    }

    public InsAttributeModifier onAffixPowerModifier(DynamicHolder<Affix> affix, AugmentInstance inst) {
        return augment.onAffixPowerModifier(affix, innerData, inst);
    }

    public InsAttributeModifier onGemPowerModifier(ItemStack stack, Object unknownData, AugmentInstance inst) {
        return augment.onGemPowerModifier(stack, unknownData, innerData, inst);
    }

    public float onCritIterate(LivingEntity attacker, LivingEntity target, AugmentInstance inst, float decay, WrappedCritContext context) {
        return augment.onCritIterate(attacker, target, innerData, inst, decay, context);
    }

    public float onCritFinish(LivingEntity attacker, LivingEntity target, AugmentInstance inst, float amount, WrappedCritContext context) {
        return augment.onCritFinish(attacker, target, innerData, inst, amount, context);
    }

    public void onPlayerKill(DamageSource source, Player player, LivingEntity dying, ItemStack stack, AugmentInstance inst) {
        augment.onPlayerKill(source, player, dying, stack, innerData, inst);
    }

    public void onItemAttributeModifier(ItemStack stack, ItemAttributeModifierEvent e, AugmentInstance instance) {
        augment.onItemAttributeModifier(stack, e, innerData, instance);
    }

    public static class AugmentGeneral {
        private static final AugmentGeneral EMPTY = new AugmentGeneral(IAugment.None.ID, Set.of(), Set.of());
        private static final Products.P3<RecordCodecBuilder.Mu<AugmentGeneral>, ResourceLocation, Set<LootCategory>, Set<ConditionalLootCategory>> P3 = new RecordCodecBuilder.Instance<AugmentGeneral>().group(
                ResourceLocation.CODEC.fieldOf("texture").forGetter(t -> t.texture),
                LootCategory.SET_CODEC.optionalFieldOf("categories", Set.of()).forGetter(t -> t.categories),
                ConditionalLootCategory.SET_CODEC.optionalFieldOf("con_cat", Set.of()).forGetter(t -> t.conCat)
        );
        private static final Codec<AugmentGeneral> INTERNAL_CODEC = RecordCodecBuilder.create(inst ->
                P3.apply(inst, (texture, categories, conCategories) -> {
                    Set<LootCategory> mutableCategories = new java.util.HashSet<>(categories);
                    ConditionalLootCategory.addAll(conCategories, mutableCategories);
                    return new AugmentGeneral(texture, Collections.unmodifiableSet(mutableCategories), conCategories);
                }));

        private final ResourceLocation texture;
        private final Set<LootCategory> categories;
        private final Set<ConditionalLootCategory> conCat;

        private AugmentGeneral(ResourceLocation texture, Set<LootCategory> categories, Set<ConditionalLootCategory> conCat) {
            this.texture = texture;
            this.categories = categories;
            this.conCat = conCat;
        }

        public static App<RecordCodecBuilder.Mu<AugmentMeta>, AugmentGeneral> generalCodec() {
            return INTERNAL_CODEC.fieldOf("general").forGetter(t -> t.general);
        }
    }
}
