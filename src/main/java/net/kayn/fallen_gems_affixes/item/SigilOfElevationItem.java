package net.kayn.fallen_gems_affixes.item;

import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.socket.type.TieredSocketHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class SigilOfElevationItem extends Item {

    public SigilOfElevationItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context,
                                List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.fallen_gems_affixes.sigil_of_elevation.desc")
                .withStyle(ChatFormatting.GRAY));

        if (context.level() != null && Fallen.FGARegistries.SOCKET_TIER_MANAGER.isEnabled()) {
            int max = Fallen.FGARegistries.SOCKET_TIER_MANAGER.getMaxOrdinal();
            if (max >= 0) {
                String maxKey = TieredSocketHelper
                        .getEmptySocketTranslationKey(max);
                tooltip.add(Component.translatable("item.fallen_gems_affixes.sigil_of_elevation.cap_hint",
                                Component.translatable(maxKey))
                        .withStyle(ChatFormatting.DARK_GRAY));
            }
        }
    }
}
