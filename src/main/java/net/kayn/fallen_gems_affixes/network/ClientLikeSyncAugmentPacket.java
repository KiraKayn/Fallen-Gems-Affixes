package net.kayn.fallen_gems_affixes.network;

import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.FallenGemsAffixes;
import net.kayn.fallen_gems_affixes.attachment.augment.AugmentMeta;
import net.minecraft.resources.ResourceLocation;
import net.rtxyd.fallen.lib.runtime.forgemod.network.AbstractRegistryBoundPacketPayload;
import net.rtxyd.fallen.lib.runtime.forgemod.network.IVanillaLikeCustomPacketPayload;
import net.rtxyd.fallen.lib.runtime.forgemod.util.FriendlyByteBufCodec;
import org.jetbrains.annotations.NotNull;

public class ClientLikeSyncAugmentPacket extends AbstractRegistryBoundPacketPayload<AugmentMeta> {

    public static final Type<ClientLikeSyncAugmentPacket> TYPE = IVanillaLikeCustomPacketPayload.createType(FallenGemsAffixes.MOD_ID, "aug_cl");
    public static final FriendlyByteBufCodec<ClientLikeSyncAugmentPacket> BUF_CODEC =
            createByteBufCodec(FallenGemsAffixes.LOGGER, Fallen.FGARegistries.AUGMENT_REGISTRY.getCodec(), ClientLikeSyncAugmentPacket::new);

    public ClientLikeSyncAugmentPacket(ResourceLocation path, AugmentMeta data) {
        super(path, data);
    }

    @Override
    public @NotNull Type<ClientLikeSyncAugmentPacket> type() {
        return TYPE;
    }

    @Override
    public Type<?> getProcessType() {
        return TYPE;
    }
}
