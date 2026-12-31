package net.unfamily.iskautils.client.gui;

import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

/**
 * GUI preview of one Swiss Wrench radial option: the block state that would exist after that choice.
 */
public record SwissWrenchPreviewRenderState(
        BlockState blockState,
        BlockPos pos,
        float partialTick,
        Quaternionf rotation,
        int x0,
        int y0,
        int x1,
        int y1,
        float scale,
        @Nullable ScreenRectangle scissorArea,
        @Nullable ScreenRectangle bounds)
        implements PictureInPictureRenderState {
    public SwissWrenchPreviewRenderState(
            BlockState blockState,
            BlockPos pos,
            float partialTick,
            Quaternionf rotation,
            int x0,
            int y0,
            int x1,
            int y1,
            float scale,
            @Nullable ScreenRectangle scissorArea) {
        this(
                blockState,
                pos,
                partialTick,
                rotation,
                x0,
                y0,
                x1,
                y1,
                scale,
                scissorArea,
                PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissorArea));
    }
}
