package com.samsthenerd.hexgloop.client;

import at.petrak.hexcasting.api.block.circle.BlockCircleComponent;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.samsthenerd.hexgloop.HexGloop;
import com.samsthenerd.hexgloop.blockentities.SlateChestEntity;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.blockentity.state.ChestRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(modid = HexGloop.ID, value = Dist.CLIENT)
public final class SlateChestRenderer extends ChestRenderer<SlateChestEntity> {
    private static final SpriteId SLATE = Sheets.CHEST_MAPPER.apply(HexGloop.id("slate_chest"));
    private static final SpriteId GLOOPY = Sheets.CHEST_MAPPER.apply(HexGloop.id("gloopy_slate_chest"));
    private static final Identifier PULSE_TEXTURE = Identifier.withDefaultNamespace("textures/block/white_concrete_powder.png");
    private static final float RADIUS = 15f / 32;
    private static final float HEIGHT = 0.75f;
    private static final int FULL_BRIGHT = 0xF000F0;

    public SlateChestRenderer(BlockEntityRendererProvider.Context context) {
        super(context);
    }

    @SubscribeEvent
    public static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HexGloop.SLATE_CHEST_ENTITY.get(), SlateChestRenderer::new);
    }

    @Override
    protected SpriteId getCustomSprite(SlateChestEntity chest, ChestRenderState state) {
        return chest.isGloopy() ? GLOOPY : SLATE;
    }

    @Override
    public ChestRenderState createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(SlateChestEntity chest, ChestRenderState state, float partialTick, Vec3 camera,
                                   ModelFeatureRenderer.@Nullable CrumblingOverlay overlay) {
        super.extractRenderState(chest, state, partialTick, camera, overlay);
        var pulse = (State) state;
        pulse.energized = chest.getBlockState().getValue(BlockCircleComponent.ENERGIZED);
        pulse.gloopy = chest.isGloopy();
    }

    @Override
    public void submit(ChestRenderState state, PoseStack pose, SubmitNodeCollector collector, CameraRenderState camera) {
        super.submit(state, pose, collector, camera);
        var pulse = (State) state;
        if (!pulse.energized) return;
        int bottom = pulse.gloopy ? 0xA6A0F2CD : 0xA6FECBE6;
        int top = pulse.gloopy ? 0x00378A6D : 0x00B38EF3;
        collector.submitCustomGeometry(pose, RenderTypes.entityTranslucentCull(PULSE_TEXTURE), (matrix, buffer) -> {
            for (var face : Direction.Plane.HORIZONTAL) {
                var along = face.getCounterClockWise();
                float x = 0.5f + face.getStepX() * RADIUS;
                float z = 0.5f + face.getStepZ() * RADIUS;
                float dx = along.getStepX() * RADIUS;
                float dz = along.getStepZ() * RADIUS;
                vertex(buffer, matrix, face, x - dx, 0, z - dz, bottom, 0, 1);
                vertex(buffer, matrix, face, x + dx, 0, z + dz, bottom, 1, 1);
                vertex(buffer, matrix, face, x + dx, HEIGHT, z + dz, top, 1, 0);
                vertex(buffer, matrix, face, x - dx, HEIGHT, z - dz, top, 0, 0);
            }
        });
    }

    private static void vertex(VertexConsumer buffer, PoseStack.Pose pose, Direction face,
                               float x, float y, float z, int color, float u, float v) {
        buffer.addVertex(pose, x, y, z).setColor(color).setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
            .setNormal(pose, face.getStepX(), 0, face.getStepZ());
    }

    private static final class State extends ChestRenderState {
        private boolean energized;
        private boolean gloopy;
    }
}
