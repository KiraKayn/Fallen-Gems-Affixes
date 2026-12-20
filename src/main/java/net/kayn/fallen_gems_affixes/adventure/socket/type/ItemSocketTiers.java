package net.kayn.fallen_gems_affixes.adventure.socket.type;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.Arrays;
import java.util.Objects;

public class ItemSocketTiers {
    public static final ItemSocketTiers EMPTY = new ItemSocketTiers(new int[0]);
    public static final Codec<ItemSocketTiers> CODEC = Codec.INT_STREAM.xmap(a -> new ItemSocketTiers(a.toArray()), b -> Arrays.stream(b.entries));
    public static final StreamCodec<ByteBuf, ItemSocketTiers> STREAM_CODEC = ByteBufCodecs.INT.apply(ByteBufCodecs.list()).map(
            list -> new ItemSocketTiers(list.stream().mapToInt(Integer::intValue).toArray()),
            a -> Arrays.stream(a.entries).boxed().toList());
    private final int[] entries;

    private ItemSocketTiers(int[] entries) {
        this.entries = entries;
    }

    public static ItemSocketTiers of(int[] newTiers) {
        return new ItemSocketTiers(newTiers);
    }

    public int get(int index) {
        return entries[index];
    }
    public int size() {
        return entries.length;
    }

    public int[] copyOf(int newSize) {
        return Arrays.copyOf(entries, newSize);
    }

    public int[] copy() {
        return Arrays.copyOf(entries, entries.length);
    }

    public void arrayCopy(int srcPos, int[] newArray, int destPos, int length) {
        System.arraycopy(entries, srcPos, newArray, destPos, length);
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof ItemSocketTiers that)) return false;
        return Objects.deepEquals(entries, that.entries);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(entries);
    }
}
