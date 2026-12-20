package net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.trickster_piece;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.piece.BonusPiece;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.Cooldowns;

import java.util.List;

public class TricksterTier4 extends BonusPiece {
    // "five_piece_bonus_clones"
    private final int extraMaxResource;
    private final float refreshChance;
    private final List<ResourceLocation> cooldownIds;

    public static Codec<TricksterTier4> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.INT.fieldOf("bonus_resource").forGetter(a -> a.extraMaxResource),
            Codec.FLOAT.fieldOf("refresh_chance").forGetter(a -> a.refreshChance),
            ResourceLocation.CODEC.listOf().fieldOf("cooldown_ids").forGetter(a -> a.cooldownIds)
    ).apply(inst, TricksterTier4::new));

    protected TricksterTier4(int extraMaxResource, float refreshChance, List<ResourceLocation> cooldownIds) {
        super();
        this.extraMaxResource = extraMaxResource;
        this.refreshChance = refreshChance;
        this.cooldownIds = cooldownIds;
    }

    @Override
    public void apply(ResourceInstance resInst) {
        resInst.addExtraMax(extraMaxResource);
        resInst.addKillCallback((r, dead, source, flag) -> {
            LivingEntity owner = r.getOwner();
            if (owner.getRandom().nextFloat() < refreshChance) {
                for (ResourceLocation id : cooldownIds) {
                    Cooldowns.clear(id, owner);
                }
            }
        });
    }

    @Override
    public Component getBonusDescription() {
        Component chanceVal = Component.literal(MiscUtil.fmt(refreshChance * 100f) + "%").withStyle(ChatFormatting.DARK_RED);
        MutableComponent desc = Component.translatable("set_bonus.fallen_gems_affixes.trickster.5", chanceVal);

        if (MiscUtil.isShiftDown()) {
            int bonusClones = extraMaxResource;
            Component clonesVal = Component.literal(String.valueOf(bonusClones)).withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_bonus.fallen_gems_affixes.trickster.5.shift", clonesVal)
                    .withStyle(ChatFormatting.GRAY));
        }
        return desc;
    }

    @Override
    public Codec<? extends BonusPiece> getCodec() {
        return CODEC;
    }
}
