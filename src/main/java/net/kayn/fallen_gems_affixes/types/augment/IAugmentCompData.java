package net.kayn.fallen_gems_affixes.types.augment;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public interface IAugmentCompData {
    IAugmentCompData EMPTY = new IAugmentCompData() {};
    Codec<IAugmentCompData> EMPTY_CODEC = Codec.unit(() -> EMPTY);
    StreamCodec<ByteBuf, IAugmentCompData> EMPTY_STREAM_CODEC = StreamCodec.unit(EMPTY);
}
