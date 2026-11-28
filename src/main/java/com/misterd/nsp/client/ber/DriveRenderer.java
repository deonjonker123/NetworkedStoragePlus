package com.misterd.nsp.client.ber;

import com.misterd.nsp.NetworkedStoragePlus;
import com.misterd.nsp.block.custom.DriveBlock;
import com.misterd.nsp.blockentity.custom.DriveBlockEntity;
import com.misterd.nsp.component.DiskUsage;
import com.misterd.nsp.component.NSPDataComponents;
import com.misterd.nsp.item.custom.DiskItem;
import com.misterd.nsp.util.DiskType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jspecify.annotations.Nullable;

public class DriveRenderer implements BlockEntityRenderer<DriveBlockEntity, DriveRenderState> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(NetworkedStoragePlus.MODID, "textures/block/drive_disks.png");
    private static final float PX = 1.0F / 16.0F;
    private static final float DISK_Z = 0.25F * PX;
    private static final float LED_Z = 0.24F * PX;
    private static final float DISK_U = 6.0F / 16.0F;
    private static final float WHITE_U = 1.5F / 16.0F;
    private static final float WHITE_V = 0.5F / 16.0F;
    private static final int FLUID_ROW_OFFSET = 8;
    private static final int LED_OK = 0xFF62E09A;
    private static final int LED_WARN = 0xFFFFB54F;
    private static final int LED_FULL = 0xFFF0505A;
    private static final int WARN_PERMILLE = 750;
    private static final int FULL_PERMILLE = 1000;

    public DriveRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public DriveRenderState createRenderState() {
        return new DriveRenderState();
    }

    @Override
    public void extractRenderState(DriveBlockEntity drive, DriveRenderState state, float partialTicks, Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(drive, state, partialTicks, cameraPosition, breakProgress);
        state.facing = drive.getBlockState().getValue(DriveBlock.FACING);
        state.any = false;
        for (int slot = 0; slot < DriveBlockEntity.SLOTS; slot++) {
            ItemResource resource = drive.getDisks().getResource(slot);
            if (resource.isEmpty() || !(resource.getItem() instanceof DiskItem disk)) {
                state.rows[slot] = -1;
                continue;
            }
            state.rows[slot] = (disk.type() == DiskType.FLUID ? FLUID_ROW_OFFSET : 0) + disk.tier().ordinal() * 2;
            DiskUsage usage = resource.toStack(1).getOrDefault(NSPDataComponents.DISK_USAGE.get(), DiskUsage.EMPTY);
            long capacity = disk.capacity();
            int permille = capacity <= 0 ? 0 : (int) Math.min(FULL_PERMILLE, usage.stored() * FULL_PERMILLE / capacity);
            state.leds[slot] = permille >= FULL_PERMILLE ? LED_FULL : permille >= WARN_PERMILLE ? LED_WARN : LED_OK;
            state.any = true;
        }
    }

    @Override
    public void submit(DriveRenderState state, PoseStack poseStack, SubmitNodeCollector collector, CameraRenderState camera) {
        if (!state.any) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - state.facing.toYRot()));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        int light = state.lightCoords;
        collector.submitCustomGeometry(poseStack, RenderTypes.entityCutout(TEXTURE), (pose, buffer) -> {
            for (int slot = 0; slot < DriveBlockEntity.SLOTS; slot++) {
                int row = state.rows[slot];
                if (row < 0) {
                    continue;
                }
                float x0 = (slot % 2 == 0 ? 9 : 1) * PX;
                float x1 = x0 + 6 * PX;
                float y1 = (15 - 3 * (slot / 2)) * PX;
                float y0 = y1 - 2 * PX;
                face(buffer, pose, light, -1, x0, y0, x1, y1, DISK_Z, 0.0F, row / 16.0F, DISK_U, (row + 2) / 16.0F);
                face(buffer, pose, LightCoordsUtil.FULL_BRIGHT, state.leds[slot], x0, y0, x0 + PX, y1, LED_Z, WHITE_U, WHITE_V, WHITE_U, WHITE_V);
            }
        });
        poseStack.popPose();
    }

    private static void face(VertexConsumer buffer, PoseStack.Pose pose, int light, int color, float x0, float y0, float x1, float y1, float z,
                             float uStart, float vStart, float uEnd, float vEnd) {
        vertex(buffer, pose, light, color, x1, y1, z, uStart, vStart);
        vertex(buffer, pose, light, color, x1, y0, z, uStart, vEnd);
        vertex(buffer, pose, light, color, x0, y0, z, uEnd, vEnd);
        vertex(buffer, pose, light, color, x0, y1, z, uEnd, vStart);
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, int light, int color, float x, float y, float z, float u, float v) {
        buffer.addVertex(pose, x, y, z)
                .setColor(color)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0F, 0.0F, -1.0F);
    }
}