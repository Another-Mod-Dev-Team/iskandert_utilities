package net.unfamily.iskautils.client.gui;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.CardinalLighting;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.model.data.ModelData;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Draws the real block for a Swiss Wrench preview: baked model when present, plus the block-entity
 * renderer so chests, machines, and other BER-only blocks show the orientation they will have.
 */
public final class SwissWrenchPreviewRenderer extends PictureInPictureRenderer<SwissWrenchPreviewRenderState> {
    private static final Logger LOGGER = LoggerFactory.getLogger(SwissWrenchPreviewRenderer.class);
    private static final int FULL_BRIGHT = 0xF000F0;

    public SwissWrenchPreviewRenderer(MultiBufferSource.BufferSource bufferSource) {
        super(bufferSource);
    }

    @Override
    public Class<SwissWrenchPreviewRenderState> getRenderStateClass() {
        return SwissWrenchPreviewRenderState.class;
    }

    @Override
    protected void renderToTexture(SwissWrenchPreviewRenderState preview, PoseStack poseStack) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        mc.gameRenderer.getLighting().setupFor(Lighting.Entry.ENTITY_IN_UI);
        poseStack.translate(0.0F, 0.5F, 0.0F);
        poseStack.mulPose(preview.rotation());
        poseStack.translate(-0.5F, 0.0F, -0.5F);

        FeatureRenderDispatcher features = mc.gameRenderer.getFeatureRenderDispatcher();
        BlockState blockState = preview.blockState();
        if (blockState.getRenderShape() == RenderShape.MODEL) {
            MovingBlockRenderState moving = new MovingBlockRenderState();
            moving.blockState = blockState;
            moving.blockPos = BlockPos.ZERO;
            moving.randomSeedPos = preview.pos();
            moving.cardinalLighting = CardinalLighting.DEFAULT;
            moving.biome = mc.level.getBiome(preview.pos());
            moving.lightEngine = mc.level.getLightEngine();
            moving.modelData = ModelData.EMPTY;
            features.getSubmitNodeStorage().submitMovingBlock(poseStack, moving);
        }

        submitBlockEntity(mc, preview, poseStack, features);
        features.renderAllFeatures();
    }

    private static void submitBlockEntity(
            Minecraft mc,
            SwissWrenchPreviewRenderState preview,
            PoseStack poseStack,
            FeatureRenderDispatcher features) {
        BlockEntity live = mc.level.getBlockEntity(preview.pos());
        if (live == null) {
            return;
        }
        BlockEntityRenderDispatcher dispatcher = mc.getBlockEntityRenderDispatcher();
        BlockEntityRenderer<BlockEntity, BlockEntityRenderState> liveRenderer = dispatcher.getRenderer(live);
        if (liveRenderer == null) {
            return;
        }
        BlockEntity previewBe = live.getType().create(preview.pos(), preview.blockState());
        if (previewBe == null) {
            return;
        }
        previewBe.setLevel(mc.level);
        copyLiveData(live, previewBe);
        try {
            BlockEntityRenderer<BlockEntity, BlockEntityRenderState> renderer = dispatcher.getRenderer(previewBe);
            if (renderer == null) {
                return;
            }
            BlockEntityRenderState state = renderer.createRenderState();
            renderer.extractRenderState(previewBe, state, preview.partialTick(), Vec3.ZERO, null);
            state.lightCoords = FULL_BRIGHT;
            dispatcher.submit(state, poseStack, features.getSubmitNodeStorage(), new CameraRenderState());
        } catch (RuntimeException ignored) {
            // A broken preview must not close the radial; the sector label still names the choice.
        } finally {
            previewBe.setLevel(null);
        }
    }

    /** Keep formed meshes, colors, and other saved visuals; orientation still comes from the preview state. */
    private static void copyLiveData(BlockEntity live, BlockEntity preview) {
        if (live.getLevel() == null) {
            return;
        }
        try {
            CompoundTag tag = live.saveCustomOnly(live.getLevel().registryAccess());
            try (ProblemReporter.ScopedCollector reporter =
                    new ProblemReporter.ScopedCollector(preview.problemPath(), LOGGER)) {
                preview.loadCustomOnly(TagValueInput.create(reporter, live.getLevel().registryAccess(), tag));
            }
        } catch (RuntimeException ignored) {
            // The preview state still carries the orientation if saved data cannot be copied.
        }
    }

    @Override
    protected float getTranslateY(int height, int guiScale) {
        return height / 2.0F;
    }

    @Override
    protected String getTextureLabel() {
        return "swiss wrench preview";
    }
}
