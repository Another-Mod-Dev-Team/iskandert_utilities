package net.unfamily.iskautils.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.unfamily.iskautils.IskaUtils;
import net.unfamily.iskautils.item.ModItems;
import net.unfamily.iskautils.util.ModUtils;

/**
 * Client layer that renders the Shadow's Monocle on the player's head when it is
 * equipped in the Curios HEAD slot. Uses the vanilla helmet armor model (head+hat
 * parts, armor UV layout) with an armor cutout render type so the texture's
 * transparent pixels are preserved (never solid). The rest of the model stays
 * invisible; head animation follows the player render state.
 */
@net.neoforged.api.distmarker.OnlyIn(Dist.CLIENT)
public final class ShadowsMonocleRenderer
        extends RenderLayer<AvatarRenderState, PlayerModel> {

    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(
            IskaUtils.MOD_ID, "textures/entity/equipment/humanoid/shadows_monocle.png");
    private static final String CURIOS_HEAD_SLOT = "head";

    private final HumanoidModel<AvatarRenderState> model;

    private ShadowsMonocleRenderer(
            RenderLayerParent<AvatarRenderState, PlayerModel> parent,
            EntityModelSet modelSet,
            boolean slim) {
        super(parent);
        // Dedicated helmet-UV model (vanilla armor helmet layer: head+hat, outer deformation).
        this.model = new HumanoidModel<>(modelSet.bakeLayer(
                (slim ? ModelLayers.PLAYER_SLIM_ARMOR : ModelLayers.PLAYER_ARMOR).head()));
    }

    /**
     * Registers the layer on both default and slim player renderers.
     * Called from the EntityRenderersEvent.AddLayers client event.
     */
    public static void register(net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers event) {
        if (FMLEnvironment.getDist() != Dist.CLIENT) {
            return;
        }
        EntityModelSet modelSet = event.getEntityModels();
        for (PlayerModelType skinModel : event.getSkins()) {
            AvatarRenderer<AbstractClientPlayer> renderer = event.getPlayerRenderer(skinModel);
            if (renderer != null) {
                boolean slim = skinModel == PlayerModelType.SLIM;
                renderer.addLayer(new ShadowsMonocleRenderer(renderer, modelSet, slim));
            }
        }
    }

    @Override
    public void submit(
            PoseStack poseStack,
            SubmitNodeCollector submitNodeCollector,
            int lightCoords,
            AvatarRenderState state,
            float yRot,
            float xRot) {
        if (state.isInvisible) {
            return;
        }
        Player player = resolvePlayer(state);
        if (player == null || !ModUtils.isCuriosLoaded()) {
            return;
        }
        boolean worn = net.unfamily.iskautils.util.CurioEquipUtil.isEquippedInCuriosSlot(
                player, ModItems.SHADOWS_MONOCLE.get(), CURIOS_HEAD_SLOT);
        if (!worn) {
            return;
        }
        // Render only the helmet head+hat parts (armor UV layout); the dedicated
        // model animates itself from the render state inside ModelFeatureRenderer.
        this.model.head.visible = true;
        this.model.hat.visible = true;
        this.model.body.visible = false;
        this.model.rightArm.visible = false;
        this.model.leftArm.visible = false;
        this.model.rightLeg.visible = false;
        this.model.leftLeg.visible = false;
        submitNodeCollector.submitModel(
                this.model,
                state,
                poseStack,
                RenderTypes.armorCutoutNoCull(TEXTURE),
                lightCoords,
                net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
                state.outlineColor,
                null);
    }

    private static Player resolvePlayer(AvatarRenderState state) {
        // The 26.x render state keeps only the entity id; resolve via the client level.
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || state.id <= 0) {
            return null;
        }
        return level.getEntity(state.id) instanceof AbstractClientPlayer player ? player : null;
    }
}
