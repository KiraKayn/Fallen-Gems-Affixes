package net.kayn.fallen_gems_affixes.client.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import dev.shadowsoffire.apotheosis.affix.AffixHelper;
import net.kayn.fallen_gems_affixes.adventure.affix.ProspectorAffix;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class ProspectorRenderHelper {

    public static final ProspectorRenderHelper HELPER = new ProspectorRenderHelper();
    private final List<BlockPos> ORE_POSITIONS = new ArrayList<>();
    private int scanCooldown = 0;

    private ProspectorRenderHelper() {}

    public boolean isNoOre() {
        return ORE_POSITIONS.isEmpty();
    }

    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.isPaused()) return;

        if (--scanCooldown > 0) return;
        scanCooldown = 20;

        Player player = mc.player;
        int range = getProspectorRange(player);

        if (range <= 0) {
            ORE_POSITIONS.clear();
            return;
        }

        Level level = mc.level;
        BlockPos playerPos = player.blockPosition();
        List<BlockPos> found = new ArrayList<>();

        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    mutable.set(playerPos.getX() + x, playerPos.getY() + y, playerPos.getZ() + z);
                    BlockState state = level.getBlockState(mutable);
                    if (state.is(BlockTags.COAL_ORES)
                            || state.is(BlockTags.IRON_ORES)
                            || state.is(BlockTags.GOLD_ORES)
                            || state.is(BlockTags.DIAMOND_ORES)
                            || state.is(BlockTags.EMERALD_ORES)
                            || state.is(BlockTags.LAPIS_ORES)
                            || state.is(BlockTags.REDSTONE_ORES)
                            || state.is(BlockTags.COPPER_ORES)
                            || state.is(BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", "ores")))) {
                        found.add(mutable.immutable());
                    }
                }
            }
        }

        ORE_POSITIONS.clear();
        ORE_POSITIONS.addAll(found);
    }

    public void render(BufferBuilder buf, Matrix4f mat, Vec3 cam, float r, float g, float b, float a) {
        for (BlockPos pos : ORE_POSITIONS) {
            double x = pos.getX() - cam.x;
            double y = pos.getY() - cam.y;
            double z = pos.getZ() - cam.z;
            renderProspectorBox(buf, mat, x, y, z, x + 1, y + 1, z + 1, r, g, b, a);
        }
    }

    public void renderProspectorBox(BufferBuilder buf, Matrix4f mat,
                                            double x1, double y1, double z1,
                                            double x2, double y2, double z2,
                                            float r, float g, float b, float a) {
        // Bottom face
        buf.addVertex(mat, (float)x1, (float)y1, (float)z1).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y1, (float)z1).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y1, (float)z1).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y1, (float)z2).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y1, (float)z2).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x1, (float)y1, (float)z2).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x1, (float)y1, (float)z2).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x1, (float)y1, (float)z1).setColor(r,g,b,a);
        // Top face
        buf.addVertex(mat, (float)x1, (float)y2, (float)z1).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y2, (float)z1).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y2, (float)z1).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y2, (float)z2).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y2, (float)z2).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x1, (float)y2, (float)z2).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x1, (float)y2, (float)z2).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x1, (float)y2, (float)z1).setColor(r,g,b,a);
        // Vertical edges
        buf.addVertex(mat, (float)x1, (float)y1, (float)z1).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x1, (float)y2, (float)z1).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y1, (float)z1).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y2, (float)z1).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y1, (float)z2).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x2, (float)y2, (float)z2).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x1, (float)y1, (float)z2).setColor(r,g,b,a);
        buf.addVertex(mat, (float)x1, (float)y2, (float)z2).setColor(r,g,b,a);
    }

    public int getProspectorRange(Player player) {
        for (var stack : player.getAllSlots()) {
            for (var inst : AffixHelper.getAffixes(stack).values()) {
                if (!inst.isValid()) continue;
                if (inst.affix().get() instanceof ProspectorAffix affix) {
                    return affix.getRange(inst.rarity().get());
                }
            }
        }
        return 0;
    }
}
