package net.kayn.fallen_gems_affixes.event;

import dev.shadowsoffire.apotheosis.compat.GameStagesCompat;
import dev.shadowsoffire.apotheosis.loot.LootCategory;
import dev.shadowsoffire.apotheosis.mobs.types.Invader;
import dev.shadowsoffire.apotheosis.socket.SocketHelper;
import dev.shadowsoffire.apotheosis.socket.SocketedGems;
import dev.shadowsoffire.apotheosis.socket.gem.GemInstance;
import dev.shadowsoffire.apotheosis.socket.gem.GemRegistry;
import dev.shadowsoffire.apotheosis.tiers.GenContext;
import dev.shadowsoffire.apotheosis.tiers.WorldTier;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.socket.type.TieredSocketHelper;
import net.kayn.fallen_gems_affixes.adventure.socket.type.TieredSocketMode;
import net.kayn.fallen_gems_affixes.config.ModConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@EventBusSubscriber
public class MobGearGemInjector {

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (!ModConfig.ENABLE_SOCKET_GEM_MODIFIER.get()) return;

        if (!(event.getEntity() instanceof LivingEntity le)) return;

        Level level = event.getLevel();
        if (level.isClientSide()) return;

        CompoundTag tag = le.getPersistentData();
        if (!tag.getBoolean(Invader.BOSS_KEY)) return;

        RandomSource random = level.getRandom();
        Player player = level.getNearestPlayer(le, 50);
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = le.getItemBySlot(slot);
            if (stack.isEmpty()) continue;

            int sockets = SocketHelper.getSockets(stack);
            if (sockets <= 0) continue;

            LootCategory category = LootCategory.forItem(stack);
            if (category == null || category.isNone()) continue;

            List<GemInstance> gems = new ArrayList<>(Collections.nCopies(sockets, GemInstance.EMPTY));

            for (int i = 0; i < sockets; i++) {
                GemInstance selected = GemInstance.EMPTY;

                if (random.nextFloat() <= ModConfig.SOCKET_GEM_CHANCE.get()) {
                    if (player != null) {
                        GenContext genContext = new GenContext(player.getRandom(), WorldTier.getTier(player), player.getLuck(), level.dimension(), level.getBiome(le.blockPosition()), GameStagesCompat.getStages(player));
                        selected = rollGemForTieredSocket(stack, i, genContext);
                    } else {
                        GenContext genContext = GenContext.dummy(random);
                        selected = rollGemForTieredSocket(stack, i, genContext);
                    }
                }
                gems.set(i, selected);
            }

            SocketHelper.setGems(stack, new SocketedGems(gems));
        }
    }

    private static final int MAX_ROLL_ATTEMPTS = 5;

    public static GemInstance rollGemForTieredSocket(ItemStack stack, int socketIndex, GenContext genContext) {
        int socketTier = TieredSocketHelper.getSocketTier(stack, socketIndex);
        boolean anyGemOk = !Fallen.FGARegistries.SOCKET_TIER_MANAGER.isEnabled()
                || socketTier == TieredSocketHelper.REGULAR_SOCKET;
        TieredSocketMode mode = ModConfig.TIERED_SOCKET_MODE.get();
        int attempts = anyGemOk ? 1 : MAX_ROLL_ATTEMPTS;
        for (int attempt = 0; attempt < attempts; attempt++) {
            ItemStack gemStack = GemRegistry.createRandomGemStack(genContext);
            if (gemStack.isEmpty()) break;
            GemInstance instance = GemInstance.socketed(stack, gemStack, socketIndex);
            if (!instance.isValid()) continue;

            if (anyGemOk || isCompatible(instance, socketTier, mode)) {
                return instance;
            }
        }
        return GemInstance.EMPTY;
    }

    private static boolean isCompatible(GemInstance gem, int socketTier, TieredSocketMode mode) {
        int gemOrdinal = TieredSocketHelper.getGemPurityOrdinal(gem);
        if (gemOrdinal < 0) return false;
        return switch (mode) {
            case HARDCORE -> gemOrdinal == socketTier;
            case ON       -> gemOrdinal <= socketTier;
            default -> true;
        };
    }
}