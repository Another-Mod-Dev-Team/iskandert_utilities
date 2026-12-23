package net.unfamily.iskautils.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidArmorModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.unfamily.iskautils.IskaUtils;
import net.unfamily.iskautils.item.ModItems;
import net.unfamily.iskautils.util.ModUtils;

/**
 * Client layer that renders the Shadow's Monocle on the player's head when it is
 * equipped in the Curios HEAD slot. Uses the vanilla helmet armor model (head+hat
 * parts, armor UV layout) with an armor cutout-no-cull render type so the texture's
 * transparent pixels are preserved (never solid). The rest of the model stays
 * invisible; pose is copied from the parent player model.
 */
@net.neoforged.api.distmarker.OnlyIn(Dist.CLIENT)
public final class ShadowsMonocleRenderer
        extends RenderLayer<AbstractClientPlayer, net.minecraft.client.model.PlayerModel<AbstractClientPlayer>> {

    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(
            IskaUtils.MOD_ID, "textures/models/armor/shadows_monocle_layer_1.png");
    private static final String CURIOS_HEAD_SLOT = "head";

    private final HumanoidArmorModel<AbstractClientPlayer> model;

    private ShadowsMonocleRenderer(
            RenderLayerParent<AbstractClientPlayer, net.minecraft.client.model.PlayerModel<AbstractClientPlayer>> parent,
            net.minecraft.client.model.geom.EntityModelSet modelSet,
            boolean slim) {
        super(parent);
        // Dedicated helmet-UV model (vanilla armor outer layer: head+hat, outer deformation).
        this.model = new HumanoidArmorModel<>(modelSet.bakeLayer(
                slim ? ModelLayers.PLAYER_SLIM_OUTER_ARMOR : ModelLayers.PLAYER_OUTER_ARMOR));
    }

    /**
     * Registers the layer on both default and slim player renderers.
     * Called from the EntityRenderersEvent.AddLayers client event.
     */
    public static void register(net.neoforged.neoforge.client.event.EntityRenderersEvent.AddLayers event) {
        if (FMLEnvironment.dist != Dist.CLIENT) {
            return;
        }
        var modelSet = event.getEntityModels();
        for (PlayerSkin.Model skinModel : event.getSkins()) {
            PlayerRenderer renderer = event.getSkin(skinModel);
            if (renderer != null) {
                boolean slim = skinModel == PlayerSkin.Model.SLIM;
                renderer.addLayer(new ShadowsMonocleRenderer(renderer, modelSet, slim));
            }
        }
    }

    @Override
    public void render(
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            AbstractClientPlayer player,
            float limbSwing,
            float limbSwingAmount,
            float partialTicks,
            float ageInTicks,
            float netHeadYaw,
            float headPitch) {
        if (player.isInvisible()) {
            return;
        }
        if (!ModUtils.isCuriosLoaded()) {
            return;
        }
        boolean worn = net.unfamily.iskautils.util.CurioEquipUtil.isEquippedInCuriosSlot(
                player, ModItems.SHADOWS_MONOCLE.get(), CURIOS_HEAD_SLOT);
        if (!worn) {
            return;
        }
        // Render only the helmet head+hat parts (armor UV layout).
        this.getParentModel().copyPropertiesTo(this.model);
        this.model.setAllVisible(false);
        this.model.head.visible = true;
        this.model.hat.visible = true;
        VertexConsumer vertexConsumer = buffer.getBuffer(RenderType.armorCutoutNoCull(TEXTURE));
        this.model.renderToBuffer(
                poseStack,
                vertexConsumer,
                packedLight,
                LivingEntityRenderer.getOverlayCoords(player, 0.0F),
                -1);
    }
}
