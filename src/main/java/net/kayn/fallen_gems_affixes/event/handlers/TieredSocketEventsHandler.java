package net.kayn.fallen_gems_affixes.event.handlers;

import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import dev.shadowsoffire.apotheosis.socket.SocketedGems;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.UnsocketedGem;
import net.kayn.fallen_gems_affixes.adventure.socket.type.TieredSocketHelper;
import net.kayn.fallen_gems_affixes.adventure.socket.type.TieredSocketMode;
import net.kayn.fallen_gems_affixes.config.ModConfig;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class TieredSocketEventsHandler {

    public static boolean test(ItemStack input, ItemStack gemStack) {
        UnsocketedGem gem = UnsocketedGem.of(gemStack);
        if (!gem.isValid()) return false;

        TieredSocketMode mode = ModConfig.TIERED_SOCKET_MODE.get();
        if (!TieredSocketHelper.hasCompatibleEmptySocket(input, gem, mode)) {
            return true;
        }
        return false;
    }
    public static ItemStack modifySocketingOutput(ItemStack input, ItemStack output, ItemStack gemStack) {
        UnsocketedGem gem = UnsocketedGem.of(gemStack);
        List<GemInstance> gems = new ArrayList<>(SocketHelper.getGems(output).gems());
        int vanillaSlot = -1;
        for (int i = 0; i < gems.size(); i++) {
            if (gems.get(i).isValid() && ItemStack.matches(gems.get(i).gemStack(), gemStack)) {
                vanillaSlot = i;
                break;
            }
        }
        if (vanillaSlot < 0) return output;
        TieredSocketMode mode = ModConfig.TIERED_SOCKET_MODE.get();
        int correctSlot = TieredSocketHelper.getFirstCompatibleEmptySocketExcluding(output, gem, mode, vanillaSlot);
        if (correctSlot < 0 || correctSlot == vanillaSlot) return output;

        ItemStack insertedGem = gems.get(vanillaSlot).gemStack();
        gems.set(vanillaSlot, GemInstance.EMPTY);
        gems.set(correctSlot, GemInstance.socketed(output, insertedGem, correctSlot));
        SocketHelper.setGems(output, new SocketedGems(gems));
        return output;
    }
}
