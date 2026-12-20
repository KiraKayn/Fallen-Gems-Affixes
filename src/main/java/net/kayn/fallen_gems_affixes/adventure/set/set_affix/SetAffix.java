package net.kayn.fallen_gems_affixes.adventure.set.set_affix;

import com.mojang.serialization.Codec;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.loot.LootRarity;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.EntitySetBonusFullData;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.EntitySetBonuses;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.def.SetBonus;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.resource.actor.IResourceEntity;
import net.kayn.fallen_gems_affixes.util.MiscUtil;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.phys.HitResult;
import net.rtxyd.fallen.lib.runtime.forgemod.addon.apotheosis.WrappedCritContext;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import net.rtxyd.fallen.lib.runtime.forgemod.util.ICodecProvider;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.function.BiConsumer;

public abstract class SetAffix implements ICodecProvider<SetAffix> {
    protected final SetAffixBase base;
    public static final Codec<BoundHolder<SetAffix>> HOLDER_CODEC = Codec.lazyInitialized(() -> Fallen.FGARegistries.SET_AFFIX_REGISTRY.getHolderCodec());
    protected SetAffix(SetAffixBase base) {
        this.base = base;
    }

    public BoundHolder<SetBonus> getBonus() {
        return this.base.setBonus();
    }

    public SetAffixBase getBase() {
        return this.base;
    }

    public abstract ResourceLocation getTypeId();

    public MutableComponent getDescription(SetAffixInstance instance) {
        ResourceLocation id = this.getId();
        String cleanKey = id != null ? id.toString().replace(":", ".").replace("/", "_") : "unknown";
        return Component.translatable("set_affix." + cleanKey + ".desc", MiscUtil.fmt(instance.level() * 100))
                .withStyle(ChatFormatting.DARK_RED);
    }

    public Component getName(boolean prefix) {
        ResourceLocation id = this.getId();
        String cleanKey = id != null ? id.toString().replace(":", ".").replace("/", "_") : "unknown";
        if (prefix) return Component.translatable("set_affix." + cleanKey);
        return Component.translatable("set_affix." + cleanKey + ".suffix");
    }

    public Component getAugmentingText(SetAffixInstance instance) {
        return this.getDescription(instance);
    }

    public boolean canApplyTo(ItemStack stack, LootCategory cat, LootRarity rarity) { return !cat.isNone(); }

    public static MutableComponent valueBounds(Component min, Component max) {
        return CommonComponents.space().append(
                Component.translatable("misc.apotheosis.affix_bounds", min, max).withStyle(ChatFormatting.DARK_GRAY));
    }

    protected static boolean isShiftDown() {
        return net.minecraft.client.gui.screens.Screen.hasShiftDown();
    }

    public final ResourceLocation getId() {
        return Fallen.FGARegistries.SET_AFFIX_REGISTRY.getKey(this);
    }

    @Override
    public String toString() {
        return String.format("SetAffix: %s [Set: %s]", this.getId(), this.base);
    }

    public void doPostApplyResourceCallback(SetAffixInstance setAffixInstance, SetBonusInstance bonusInstance, ResourceInstance resInst) {

    }
}