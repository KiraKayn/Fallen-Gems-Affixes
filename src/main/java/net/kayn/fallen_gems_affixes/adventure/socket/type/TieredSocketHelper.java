package net.kayn.fallen_gems_affixes.adventure.socket.type;

import dev.shadowsoffire.apotheosis.Apoth;
import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import dev.shadowsoffire.apotheosis.socket.SocketedGems;
import dev.shadowsoffire.apotheosis.socket.gem.GemView;
import net.kayn.fallen_gems_affixes.Fallen;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

public final class TieredSocketHelper {

    private TieredSocketHelper() {}

    public static final int REGULAR_SOCKET = -1;

    public static ItemSocketTiers getSocketTiers(ItemStack stack) {
        if (!Fallen.FGARegistries.SOCKET_TIER_MANAGER.isEnabled()) return ItemSocketTiers.EMPTY;
        return stack.getOrDefault(Fallen.DataComponents.SOCKET_TIERS, ItemSocketTiers.EMPTY);
    }

    public static int getSocketTier(ItemStack stack, int index) {
        ItemSocketTiers tiers = getSocketTiers(stack);
        if (index < 0 || index >= tiers.size()) return REGULAR_SOCKET;
        return tiers.get(index);
    }

    public static void setSocketTiers(ItemStack stack, ItemSocketTiers tiers) {
        stack.set(Fallen.DataComponents.SOCKET_TIERS, tiers);
    }

    public static int getGemPurityOrdinal(GemView gem) {
        return gem.purity().ordinal();
    }

    public static boolean canGemFitSocket(ItemStack item, GemView gem, int socketIndex, TieredSocketMode mode) {
        return canGemFitTier(getSocketTier(item, socketIndex), getGemPurityOrdinal(gem), mode);
    }

    public static boolean canGemFitTier(int socketTier, int gemOrdinal, TieredSocketMode mode) {
        if (socketTier == REGULAR_SOCKET) return true;
        if (gemOrdinal < 0) return false;

        return switch (mode) {
            case HARDCORE -> gemOrdinal == socketTier;
            case ON       -> gemOrdinal <= socketTier;
            default -> true;
        };
    }

    public static boolean hasCompatibleEmptySocket(ItemStack item, GemView gem, TieredSocketMode mode) {
        return getFirstCompatibleEmptySocket(item, gem, mode) >= 0;
    }

    public static int getFirstCompatibleEmptySocket(ItemStack item, GemView gem, TieredSocketMode mode) {
        SocketedGems gems = SocketHelper.getGems(item);
        int gemOrdinal = getGemPurityOrdinal(gem);

        int bestIndex     = -1;
        int bestEffective = Integer.MAX_VALUE;

        for (int i = 0; i < gems.size(); i++) {
            if (gems.get(i).isValid()) continue;

            int tier = getSocketTier(item, i);
            if (!canGemFitTier(tier, gemOrdinal, mode)) continue;

            int effective = (tier == REGULAR_SOCKET) ? Integer.MAX_VALUE - 1 : tier;
            if (effective < bestEffective) {
                bestEffective = effective;
                bestIndex     = i;
            }
        }

        return bestIndex;
    }

    public static int getFirstCompatibleEmptySocketExcluding(ItemStack item, GemView gem, TieredSocketMode mode, int excludeIndex) {
        SocketedGems gems = SocketHelper.getGems(item);
        int gemOrdinal = getGemPurityOrdinal(gem);

        int bestIndex     = -1;
        int bestEffective = Integer.MAX_VALUE;

        for (int i = 0; i < gems.size(); i++) {
            if (i != excludeIndex && gems.get(i).isValid()) continue;

            int tier = getSocketTier(item, i);
            if (!canGemFitTier(tier, gemOrdinal, mode)) continue;

            int effective = (tier == REGULAR_SOCKET) ? Integer.MAX_VALUE - 1 : tier;
            if (effective < bestEffective) {
                bestEffective = effective;
                bestIndex     = i;
            }
        }

        return bestIndex;
    }

    public static int getFirstCompatibleEmptySocket(ItemSocketTiers tiers, boolean[] occupied, int gemOrdinal, TieredSocketMode mode) {
        int bestIndex     = -1;
        int bestEffective = Integer.MAX_VALUE;

        for (int i = 0; i < occupied.length; i++) {
            if (occupied[i]) continue;

            int tier = (i < tiers.size()) ? tiers.get(i) : REGULAR_SOCKET;
            if (!canGemFitTier(tier, gemOrdinal, mode)) continue;

            int effective = (tier == REGULAR_SOCKET) ? Integer.MAX_VALUE - 1 : tier;
            if (effective < bestEffective) {
                bestEffective = effective;
                bestIndex     = i;
            }
        }

        return bestIndex;
    }

    public static boolean hasEmptyRegularSocket(ItemStack item) {
        return getFirstEmptyRegularSocket(item) >= 0;
    }

    public static int getFirstEmptyRegularSocket(ItemStack item) {
        SocketedGems gems = SocketHelper.getGems(item);
        for (int i = 0; i < gems.size(); i++) {
            if (!gems.get(i).isValid() && getSocketTier(item, i) == REGULAR_SOCKET) {
                return i;
            }
        }
        return -1;
    }

    public static void assignSocketTiersToLootItem(ItemStack stack, RandomSource rand, ItemSocketTiers previousTiers, int previousSocketCount) {
        if (!Fallen.FGARegistries.SOCKET_TIER_MANAGER.isEnabled()) return;

        int totalSockets = stack.getOrDefault(Apoth.Components.SOCKETS, 0);
        if (totalSockets <= 0) return;

        SocketedGems gems = SocketHelper.getGems(stack);
        int[] newTiers = new int[totalSockets];

        for (int i = 0; i < totalSockets; i++) {
            boolean hasPrevious = i < previousTiers.size();
            boolean occupied = i < gems.size() && gems.get(i).isValid();
            boolean isPreExistingSocket = i < previousSocketCount;

            if (occupied && hasPrevious) {
                newTiers[i] = previousTiers.get(i);
            } else if (hasPrevious && previousTiers.get(i) == REGULAR_SOCKET) {
                newTiers[i] = REGULAR_SOCKET;
            } else if (!hasPrevious && isPreExistingSocket) {
                newTiers[i] = REGULAR_SOCKET;
            } else {
                newTiers[i] = Fallen.FGARegistries.SOCKET_TIER_MANAGER.rollSocketTier(rand);
            }
        }

        setSocketTiers(stack, ItemSocketTiers.of(newTiers));
    }

    public static void addRegularSocket(ItemStack stack) {
        int totalSockets = stack.getOrDefault(Apoth.Components.SOCKETS, 0);

        ItemSocketTiers existing = getSocketTiers(stack);
        if (existing.size() >= totalSockets) return;

        int[] newTiers = existing.copyOf(totalSockets);
        for (int i = existing.size(); i < totalSockets; i++) {
            newTiers[i] = REGULAR_SOCKET;
        }
        setSocketTiers(stack, ItemSocketTiers.of(newTiers));
    }

    public static void removeSocketTierAt(ItemStack stack, int index) {
        ItemSocketTiers existing = getSocketTiers(stack);
        if (index < 0 || index >= existing.size()) return;

        int[] newTiers = new int[existing.size() - 1];
        existing.arrayCopy(0, newTiers, 0, index);
        existing.arrayCopy(index + 1, newTiers, index, existing.size() - index - 1);
        setSocketTiers(stack, ItemSocketTiers.of(newTiers));
    }

    public static void trimSocketTiers(ItemStack stack) {
        int totalSockets = stack.getOrDefault(Apoth.Components.SOCKETS, 0);
        ItemSocketTiers existing = getSocketTiers(stack);
        if (existing.size() <= totalSockets) return;
        setSocketTiers(stack, ItemSocketTiers.of(existing.copyOf(totalSockets)));
    }

    public static String getEmptySocketTranslationKey(int ordinal) {
        SocketTierDefinition def = Fallen.FGARegistries.SOCKET_TIER_MANAGER.getByOrdinal(ordinal);
        if (def == null) return "socket_tier.fallen_gems_affixes.empty.regular";
        return def.getEmptyTranslationKey();
    }
}