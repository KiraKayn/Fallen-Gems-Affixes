package net.kayn.fallen_gems_affixes.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.ModList;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

public record ConditionalLootCategory(Optional<String> modid, ResourceLocation cat, boolean notMode) {
    public static final Codec<ConditionalLootCategory> CODEC = RecordCodecBuilder.create((inst) -> inst
            .group(
                    Codec.STRING.optionalFieldOf("modid").forGetter(ConditionalLootCategory::modid),
                    ResourceLocation.CODEC.fieldOf("category").forGetter(ConditionalLootCategory::cat),
                    Codec.BOOL.optionalFieldOf("not_mode", false).forGetter(ConditionalLootCategory::notMode))
            .apply(inst, ConditionalLootCategory::new));
    public static final Codec<Set<ConditionalLootCategory>> SET_CODEC = CODEC.listOf().xmap(HashSet::new, ArrayList::new);

    public static void addAll(Set<ConditionalLootCategory> conCategories, Set<LootCategory> categories) {
        if (conCategories != null && !conCategories.isEmpty()) {
            conCategories.forEach(cat -> {
                LootCategory category = Apoth.BuiltInRegs.LOOT_CATEGORY.get(cat.cat());
                if (cat.test()) {
                    if (category != null && !category.isNone()) {
                        categories.add(category);
                    }
                } else {
                    if (category != null) {
                        categories.remove(category);
                    }
                }
            });
        }
    }

    public boolean test() {
        if (modid().isEmpty()) return false;
        LootCategory category = Apoth.BuiltInRegs.LOOT_CATEGORY.get(cat);
        if (!ModList.get().isLoaded(modid.get())) {
            return notMode;
        }
        return category != null && !category.isNone();
    }
}
