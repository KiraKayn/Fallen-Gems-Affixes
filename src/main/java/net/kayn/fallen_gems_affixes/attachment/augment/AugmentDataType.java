package net.kayn.fallen_gems_affixes.attachment.augment;

import com.mojang.serialization.MapCodec;
import net.kayn.fallen_gems_affixes.types.augment.IAugmentInnerData;

public record AugmentDataType<T extends IAugmentInnerData>(MapCodec<T> codec) {}