package net.kayn.fallen_gems_affixes.loot;

import com.mojang.serialization.Codec;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.apotheosis.loot.LootRule;
import dev.shadowsoffire.apotheosis.tiers.GenContext;
import net.minecraft.world.item.ItemStack;

public class SetAffixLootRule implements LootRule {
    public static final Codec<SetAffixLootRule> CODEC = Codec.unit(SetAffixLootRule::new);
    @Override
    public void execute(ItemStack stack, LootRarity rarity, GenContext ctx) {
    }

    @Override
    public Codec<? extends LootRule> getCodec() {
        return CODEC;
    }
}
