package net.kayn.fallen_gems_affixes.adventure.socket.type;

import net.kayn.fallen_gems_affixes.Fallen;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public final class CatalystSocketHelper {

    private CatalystSocketHelper() {}

    public static boolean hasCatalystSocket(ItemStack stack) {
        return stack.has(Fallen.DataComponents.CATALYST_SOCKETS);
    }

    public static int getCatalystSocketCount(ItemStack stack, int index) {
        ItemCatalystSockets sockets = stack.getOrDefault(Fallen.DataComponents.CATALYST_SOCKETS, ItemCatalystSockets.EMPTY);
        if (sockets.isEmpty()) return 0;
        return sockets.getCount(index);
    }

    public static float getCatalystPower(ItemStack stack, int index) {
        ItemCatalystSockets sockets = stack.getOrDefault(Fallen.DataComponents.CATALYST_SOCKETS, ItemCatalystSockets.EMPTY);
        if (sockets.isEmpty()) return 0f;
        return sockets.getPower(index);
    }

    public static float getGemPowerMultiplier(ItemStack stack, int index) {
        if (!hasCatalystSocket(stack)) return 1.0f;
        int count = getCatalystSocketCount(stack, index);
        float power = getCatalystPower(stack, 0);
        return 1.0f + (count * power);
    }

    public static void apply(ItemStack stack, int totalSockets) {
//        ItemAffixes afxData = stack.getOrDefault(Apoth.Components.AFFIXES, ItemAffixes.EMPTY);
        if (hasCatalystSocket(stack)) {
            ItemCatalystSockets sockets = stack.get(Fallen.DataComponents.CATALYST_SOCKETS);
            if (sockets != null) {
                List<ItemCatalystSockets.CatalystSocket> list = new ArrayList<>();
                for (ItemCatalystSockets.CatalystSocket socket : sockets) {
                    list.add(socket);
                }
                list.add(new ItemCatalystSockets.CatalystSocket(list.size() + 1, totalSockets - list.size()));
                stack.set(Fallen.DataComponents.CATALYST_SOCKETS, new ItemCatalystSockets(list));
            }
        } else {
            stack.set(Fallen.DataComponents.CATALYST_SOCKETS, new ItemCatalystSockets(List.of(new ItemCatalystSockets.CatalystSocket(0, totalSockets))));
        }
        TieredSocketHelper.setSocketTiers(stack, ItemSocketTiers.of(new int[]{TieredSocketHelper.REGULAR_SOCKET}));
    }
}