package net.kayn.fallen_gems_affixes.adventure.set.set_affix;

import dev.shadowsoffire.apotheosis.loot.LootRarity;
import dev.shadowsoffire.placebo.reload.DynamicHolder;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.EntitySetBonusFullData;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.EntitySetBonuses;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.SetBonus;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.actor.IResourceEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.WrappedCritContext;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

import javax.annotation.Nullable;

public record SetAffixInstance(SetAffixRegistry.SetAffixToken token,
                               ItemStack stack,
                               DynamicHolder<LootRarity> rarity,
                               BoundHolder<SetBonus> bonus,
                               float level) {

    public boolean isValid() {
        return this.token.getAffix().isValid() && this.rarity.isBound();
    }

    public SetAffix afx() {
        return this.token.getAffix().get();
    }

    public LootRarity rty() {
        return this.rarity.get();
    }

    public MutableComponent getDescription() {
        return this.afx().getDescription(this);
    }

    public Component getAugmentingText() {
        return this.afx().getAugmentingText(this);
    }

    public Component getName(boolean prefix) {
        return this.afx().getName(prefix);
    }

    public void doPostApplyResourceCallback(SetBonusInstance bonusInstance, ResourceInstance resInst) {
        afx().doPostApplyResourceCallback(this, bonusInstance, resInst);
    }
}