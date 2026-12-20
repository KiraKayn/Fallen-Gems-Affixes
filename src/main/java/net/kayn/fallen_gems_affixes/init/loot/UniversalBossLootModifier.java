package net.kayn.fallen_gems_affixes.init.loot;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.affix.Affix;
import dev.shadowsoffire.apotheosis.affix.AffixRegistry;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.RarityRegistry;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.kayn.fallen_gems_affixes.config.ModConfig;
import net.kayn.fallen_gems_affixes.item.AffixScrollItem;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class UniversalBossLootModifier extends LootModifier {

    private final double enchantBookChance;
    private final Map<String, List<RarityDropEntry>> rarityDrops;
    private final Set<ResourceLocation> enchantBlacklist;

    public static final MapCodec<UniversalBossLootModifier> CODEC = RecordCodecBuilder.mapCodec(inst ->
            codecStart(inst).and(inst.group(
                    Codec.DOUBLE.fieldOf("enchant_book_chance").forGetter(m -> m.enchantBookChance),
                    Codec.unboundedMap(Codec.STRING, Codec.list(RarityDropEntry.CODEC)).fieldOf("rarity_drops").forGetter(m -> m.rarityDrops),
                    Codec.list(ResourceLocation.CODEC).optionalFieldOf("enchant_blacklist", Collections.emptyList()).forGetter(m -> new ArrayList<>(m.enchantBlacklist))
            )).apply(inst, (conditions, chance, drops, blacklist) ->
                    new UniversalBossLootModifier(conditions, chance, drops, new HashSet<>(blacklist))));

    public UniversalBossLootModifier(LootItemCondition[] conditions, double enchantBookChance, Map<String, List<RarityDropEntry>> rarityDrops, Set<ResourceLocation> enchantBlacklist) {
        super(conditions);
        this.enchantBookChance = enchantBookChance;
        this.rarityDrops = rarityDrops;
        this.enchantBlacklist = enchantBlacklist;
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext ctx) {
        // exclude blocks
        if (ctx.hasParam(LootContextParams.BLOCK_STATE)) {
            return loot;
        }
        Entity entity = ctx.getParamOrNull(LootContextParams.THIS_ENTITY);
        if (!(entity instanceof LivingEntity living)) return loot;

        var data = living.getPersistentData();
        if (!data.getBoolean("fga.universal_boss")) return loot;

        ResourceLocation rarityKey = ResourceLocation.parse(data.getString("fga.universal_boss.rarity"));
//        if (rarityKey.isEmpty()) return loot;

        List<Runnable> attempts = new ArrayList<>();

        attempts.add(() -> {
            DynamicHolder<LootRarity> rarity = resolveRarity(rarityKey);
            if (rarity.isBound() && ctx.getRandom().nextDouble() < ModConfig.AFFIX_SCROLL_DROP_CHANCE.get()) {
                Affix affix = rollRandomAffix(rarity.get(), ctx.getRandom());
                if (affix != null) {
                    DynamicHolder<Affix> affixId = AffixRegistry.INSTANCE.holder(affix);
                    if (affixId.isBound()) {
                        loot.add(AffixScrollItem.createScroll(affixId, rarity, ctx.getRandom().nextFloat()));
                    }
                }
            }
        });

        attempts.add(() -> {
            if (ctx.getRandom().nextDouble() < enchantBookChance) {
                ItemStack book = rollEnchantedBook(ctx, enchantBlacklist);
                if (!book.isEmpty()) loot.add(book);
            }
        });

        List<RarityDropEntry> entries = rarityDrops.getOrDefault(rarityKey, Collections.emptyList());
        for (RarityDropEntry entry : entries) {
            attempts.add(() -> {
                if (ctx.getRandom().nextDouble() < entry.chance()) {
                    var itemObj = BuiltInRegistries.ITEM.get(entry.item());
                    if (itemObj != Items.AIR) {
                        int count = entry.minCount() + ctx.getRandom().nextInt(Math.max(1, entry.maxCount() - entry.minCount() + 1));
                        loot.add(new ItemStack(itemObj, count));
                    }
                }
            });
        }

        Collections.shuffle(attempts, new Random(ctx.getRandom().nextLong()));
        int sizeBefore = loot.size();
        for (Runnable attempt : attempts) {
            attempt.run();
            if (loot.size() > sizeBefore) break;
        }

        return loot;
    }

    private static DynamicHolder<LootRarity> resolveRarity(ResourceLocation id) {
       return RarityRegistry.INSTANCE.holder(id);
    }

    private static Affix rollRandomAffix(LootRarity rarity, net.minecraft.util.RandomSource rand) {
        List<Affix> candidates = new ArrayList<>();
        for (Affix affix : AffixRegistry.INSTANCE.getValues()) {
            for (Holder<LootCategory> catHolder : Apoth.BuiltInRegs.LOOT_CATEGORY.asHolderIdMap()) {
                LootCategory cat = catHolder.value();
                if (!cat.isNone() && affix.canApplyTo(ItemStack.EMPTY, cat, rarity)) {
                    candidates.add(affix);
                    break;
                }
            }
        }
        if (candidates.isEmpty()) return null;
        return candidates.get(rand.nextInt(candidates.size()));
    }

    private static ItemStack rollEnchantedBook(LootContext ctx, Set<ResourceLocation> blacklist) {
        Optional<Registry<Enchantment>> enchantmentReg = ctx.getLevel().registryAccess().registry(Registries.ENCHANTMENT);
        if (enchantmentReg.isEmpty()) return ItemStack.EMPTY;
        List<Holder<Enchantment>> enchants = new ArrayList<>();
//        Collections.shuffle(, new Random(ctx.getRandom().nextLong()));
        boolean strict = ModConfig.STRICT_UNIVERSAL_BOSS_ENCHANT_DROP.get();
        Optional<Holder.Reference<Enchantment>> enchantmentOpt;
        int maxTry = 5;
        for (int i = 0; i < maxTry; i++) {
            enchantmentOpt = enchantmentReg.get().getRandom(ctx.getRandom());
            if (enchantmentOpt.isEmpty()) continue;
            Holder.Reference<Enchantment> ench = enchantmentOpt.get();
            if (ench.is(EnchantmentTags.CURSE)) continue;
            if (strict) {
                if (!EnchantmentHelper.canStoreEnchantments(Items.BOOK.getDefaultInstance())
                        || !ench.is(EnchantmentTags.IN_ENCHANTING_TABLE)
                        || ench.is(EnchantmentTags.TREASURE)) {
                    continue;
                }
            }
            int maxLevel = ench.value().getMaxLevel();
            int level = maxLevel > 1 ? 1 + ctx.getRandom().nextInt(maxLevel) : 1;
            return EnchantedBookItem.createForEnchantment(new EnchantmentInstance(ench, level));
        }
        return ItemStack.EMPTY;
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return CODEC;
    }

    public record RarityDropEntry(ResourceLocation item, double chance, int minCount, int maxCount) {
        public static final Codec<RarityDropEntry> CODEC = RecordCodecBuilder.create(inst -> inst.group(ResourceLocation.CODEC.fieldOf("item").forGetter(RarityDropEntry::item), Codec.DOUBLE.fieldOf("chance").forGetter(RarityDropEntry::chance), Codec.INT.fieldOf("min_count").forGetter(RarityDropEntry::minCount), Codec.INT.fieldOf("max_count").forGetter(RarityDropEntry::maxCount)).apply(inst, RarityDropEntry::new));
    }
}