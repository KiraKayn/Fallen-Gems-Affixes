package net.kayn.fallen_gems_affixes.network;

import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.ResourceInstance;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.SetBonusHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class ClientboundSyncResourcePacket implements CustomPacketPayload  {
    public static final String version = "1.0";
    private final int entityId;
    private final BoundHolder<BonusResource> resource;
    private final float number;
    private final float extraMax;
    public static final CustomPacketPayload.Type<ClientboundSyncResourcePacket> TYPE = new CustomPacketPayload.Type<>(FallenGemsAffixes.id("sync_resource"));

    public ClientboundSyncResourcePacket(int entityId, BoundHolder<BonusResource> resource, float number, float extraMax) {
        this.entityId = entityId;
        this.resource = resource;
        this.number = number;
        this.extraMax = extraMax;
    }

    @Override
    public @NotNull CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSyncResourcePacket> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public void encode(@NotNull RegistryFriendlyByteBuf buf, @NotNull ClientboundSyncResourcePacket value) {
            ByteBufCodecs.INT.encode(buf, value.entityId);
            Fallen.FGARegistries.BONUS_RESOURCE_REGISTRY.getHolderStreamCodec().encode(buf, value.resource);
            ByteBufCodecs.FLOAT.encode(buf, value.number);
            ByteBufCodecs.FLOAT.encode(buf, value.extraMax);
        }

        @Override
        public @NotNull ClientboundSyncResourcePacket decode(@NotNull RegistryFriendlyByteBuf buf) {
            return new ClientboundSyncResourcePacket(
                    ByteBufCodecs.INT.decode(buf),
                    Fallen.FGARegistries.BONUS_RESOURCE_REGISTRY.getHolderStreamCodec().decode(buf),
                    ByteBufCodecs.FLOAT.decode(buf),
                    ByteBufCodecs.FLOAT.decode(buf));
        }
    };

    public static void handleClient(ClientboundSyncResourcePacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            Entity entity = context.player().level().getEntity(packet.entityId);
            if (!(entity instanceof LivingEntity livingEntity)) return;
            Map<BoundHolder<BonusResource>, ResourceInstance> resources = SetBonusHelper.getResources(livingEntity);
            ResourceInstance instance = new ResourceInstance(livingEntity, packet.getResource(), packet.number);
            instance.addExtraMax(packet.extraMax);
            resources.put(packet.getResource(), instance);
            instance.sendActionBar();
        });
    }

    public BoundHolder<BonusResource> getResource() {
        return resource;
    }
}
