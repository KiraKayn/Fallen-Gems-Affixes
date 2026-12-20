package net.kayn.fallen_gems_affixes.adventure.set.bonus.extra_data;

import io.netty.buffer.ByteBuf;
import net.kayn.fallen_gems_affixes.Fallen;
import net.kayn.fallen_gems_affixes.adventure.set.bonus.BonusResource;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.rtxyd.fallen.lib.runtime.forgemod.network.BoundHolder;

public record ResourceSharedData(BoundHolder<BonusResource> resource, float current) {
    public static final StreamCodec<ByteBuf, ResourceSharedData> STREAM_CODEC = new StreamCodec<ByteBuf, ResourceSharedData>() {
        @Override
        public ResourceSharedData decode(ByteBuf buffer) {
            return new ResourceSharedData(
                    Fallen.FGARegistries.BONUS_RESOURCE_REGISTRY.holder(ResourceLocation.STREAM_CODEC.decode(buffer)),
                    ByteBufCodecs.FLOAT.decode(buffer));
        }

        @Override
        public void encode(ByteBuf buffer, ResourceSharedData value) {
            ResourceLocation.STREAM_CODEC.encode(buffer, value.resource.getId());
            ByteBufCodecs.FLOAT.encode(buffer, value.current);
        }
    };
}
