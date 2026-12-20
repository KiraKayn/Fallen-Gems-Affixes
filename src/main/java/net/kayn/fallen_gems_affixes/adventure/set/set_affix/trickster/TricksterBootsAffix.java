package net.kayn.fallen_gems_affixes.adventure.set.set_affix.trickster;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusInstance;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffix;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixBase;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixInstance;
import net.kayn.fallen_gems_affixes.entity.ShadowCloneEntity;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.List;

public class TricksterBootsAffix extends SetAffix {
    public static final Codec<TricksterBootsAffix> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            SetAffixBase.CODEC.fieldOf("base").forGetter(a -> a.base)
    ).apply(inst, TricksterBootsAffix::new));

    public TricksterBootsAffix(SetAffixBase base) {
        super(base);
    }

    @Override
    public ResourceLocation getTypeId() { return FallenGemsAffixes.id("trickster_boots"); }

    @Override
    public MutableComponent getDescription(SetAffixInstance instance) {
        MutableComponent desc = Component.translatable("set_affix.fallen_gems_affixes.trickster_boots.desc")
                .withStyle(ChatFormatting.YELLOW);
        int cd = -100;
        if (!this.getBase().resource().isValid()) cd = this.base.resource().get().getCooldownTicks(BonusResource.Ability.INTERACT);
        if (isShiftDown()) {
            Component value = Component.literal(MiscUtil.fmt(cd / 20f) + "s").withStyle(ChatFormatting.DARK_RED);
            desc.append(Component.translatable("set_affix.fallen_gems_affixes.trickster_boots.desc.shift", value)
                    .withStyle(ChatFormatting.GRAY));
        }

        return desc;
    }

    @Override
    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {
        resInst.addResourceTickCallback(r -> {
            checkBootsSwap(bonusInstance, setAffixInstance, r);
        });
    }

    private void checkBootsSwap(SetBonusInstance bonusInst, SetAffixInstance setAffixInstance, ResourceInstance resInst) {
        if (!(resInst.getOwner() instanceof ServerPlayer player)) return;
        if (!player.isCrouching()) return;
        if (!bonusInst.bonus().isValid()
                || !setAffixInstance.isValid()
                || !resInst.resource().isValid()
        ) return;
        if (resInst.isOnCooldown(BonusResource.Ability.INTERACT)) return;
        List<ShadowCloneEntity> clones = resInst.getValidEntities(player.serverLevel(), ShadowCloneEntity.class);

        ShadowCloneEntity target = null;
        double closest = Double.MAX_VALUE;
        for (ShadowCloneEntity clone : clones) {
            if (resInst.canInteractNow(clone)) {
                double d = clone.getDistToOwnerEye();
                if (d < closest) {
                    closest = d;
                    target = clone;
                }
            }
        }
        if (target == null) return;

        Vec3 clonePos = target.position();
        target.onConsumed(BonusResource.From.PLAY);
        target.discard();
        player.teleportTo(clonePos.x, clonePos.y, clonePos.z);
        resInst.startCooldown(BonusResource.Ability.INTERACT);
    }

    @Override
    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) {
        return !cat.isNone() && cat == Apoth.LootCategories.BOOTS;
    }

    @Override
    public Codec<? extends SetAffix> getCodec() { return CODEC; }
}