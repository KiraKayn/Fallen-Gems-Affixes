package net.kayn.fallen_gems_affixes.adventure.set.bonus;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import io.netty.buffer.ByteBuf;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixInstance;
import net.kayn.fallen_gems_affixes.adventure.set.set_affix.SetAffixRegistry;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.rtxyd.fallen.lib.util.LongBitty;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public final class EntitySetData {
    public static final StreamCodec<ByteBuf, EntitySetData> STREAM_CODEC = new StreamCodec<ByteBuf, EntitySetData>() {
        @Override
        public EntitySetData decode(ByteBuf buffer) {
            return new EntitySetData(new LongBitty.LongBittyBuilder(buffer.readLong()), new HashMap<>());
        }

        @Override
        public void encode(ByteBuf buffer, EntitySetData value) {
            buffer.writeLong(value.bitties.getValue());
        }
    };
    public static final EntitySetData EMPTY = new EntitySetData(LongBitty.EMPTY.toBuilder(), Map.of());
    private final LongBitty.LongBittyBuilder bitties;
    private final Map<SetAffixRegistry.SetAffixToken, SetAffixInstance> affixes;

    public EntitySetData(LongBitty.LongBittyBuilder bitties, Map<SetAffixRegistry.SetAffixToken, SetAffixInstance> affixes) {
        this.bitties = bitties;
        this.affixes = affixes;
    }

    public void applySetAffix(SetAffixInstance inst) {
        bitties.apply(inst.token().getBitty());
        affixes.put(inst.token(), inst);
    }

    public void removeSetAffix(SetAffixRegistry.SetAffixToken token) {
        bitties.remove(token.getBitty());
        affixes.remove(token);
    }

    public void validate() {
        affixes.entrySet().removeIf(e -> {
            boolean flag =!e.getValue().isValid();
            if (flag) {
                bitties.remove(e.getKey().getBitty());
            }
            return flag;
        });
    }

    public LongBitty peekBitty() {
        return bitties.build();
    }

    public boolean isEmpty() {
        return bitties.getValue() <= 0;
    }

    public Map<SetAffixRegistry.SetAffixToken, SetAffixInstance> peekAffixes() {
        return new HashMap<>(affixes);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (obj == null || obj.getClass() != this.getClass()) return false;
        var that = (EntitySetData) obj;
        return Objects.equals(this.bitties, that.bitties);
    }

    @Override
    public int hashCode() {
        return Objects.hash(bitties);
    }

    @Override
    public String toString() {
        return "EntitySetConsts[" +
                "bitty=" + bitties + ", " +
                "affixes=" + affixes + ']';
    }
}
