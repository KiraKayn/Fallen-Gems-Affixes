package net.kayn.fallen_gems_affixes.adventure.socket.type;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.NotNull;

import java.util.Iterator;
import java.util.List;
import java.util.Objects;

public class ItemCatalystSockets implements Iterable<ItemCatalystSockets.CatalystSocket> {
    private final List<CatalystSocket> entries;

    public static final ItemCatalystSockets EMPTY = new ItemCatalystSockets(List.of());
    public static final Codec<ItemCatalystSockets> CODEC = CatalystSocket.CODEC.listOf().xmap(
            ItemCatalystSockets::new,
            a -> a.entries
    );

    public static final StreamCodec<ByteBuf, ItemCatalystSockets> STREAM_CODEC = CatalystSocket.STREAM_CODEC.apply(ByteBufCodecs.list()).map(
            ItemCatalystSockets::new,
            a -> a.entries
    );

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public int size() {
        return entries.size();
    }

    public ItemCatalystSockets(List<CatalystSocket> entries) {
        this.entries = List.copyOf(entries);
    }

    public float getPower(int index) {
        return getCount(index) * CatalystSocketConfig.INSTANCE.getPowerPerSocket();
    }

    public int getCount(int index) {
        return entries.get(index).count;
    }

    @Override
    public @NotNull Iterator<CatalystSocket> iterator() {
        return entries.iterator();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ItemCatalystSockets sockets)) return false;
        return Objects.equals(entries, sockets.entries);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(entries);
    }

    public record CatalystSocket(int index, int count) {
        public static final Codec<CatalystSocket> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                Codec.INT.fieldOf("index").forGetter(a -> a.index),
                Codec.INT.fieldOf("count").forGetter(a -> a.count)
        ).apply(inst, CatalystSocket::new));
        public static final StreamCodec<ByteBuf, CatalystSocket> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT,
                a -> a.index,
                ByteBufCodecs.INT,
                b -> b.count,
                CatalystSocket::new
        );
    }
}
