package net.unfamily.iskautils.client;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.unfamily.iskautils.Config;
import net.unfamily.iskautils.IskaUtils;
import net.unfamily.iskautils.item.custom.artifact.ArcaneArtifacts;

import java.util.List;

/**
 * Centralized "Arcane Artifact" label for tag-classified arcane artifacts.
 * The line is inserted right below the item name (tooltip index 1) and is gated by the
 * {@code 559_show_arcane_artifact_tooltip} common config and the item tag classification.
 */
@EventBusSubscriber(modid = IskaUtils.MOD_ID, value = Dist.CLIENT)
public final class ArcaneArtifactTooltipHandler {
    public static final String LABEL_KEY = "tooltip.iska_utils.arcane_artifact.label";

    private ArcaneArtifactTooltipHandler() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !Config.showArcaneArtifactTooltip || !ArcaneArtifacts.isArcaneArtifact(stack)) {
            return;
        }
        List<Component> tooltip = event.getToolTip();
        for (Component line : tooltip) {
            if (line != null && line.getContents() instanceof TranslatableContents contents
                    && LABEL_KEY.equals(contents.getKey())) {
                return; // label already present
            }
        }
        Component label = Component.translatable(LABEL_KEY);
        if (tooltip.isEmpty()) {
            tooltip.add(label);
        } else {
            tooltip.add(1, label);
        }
    }
}
