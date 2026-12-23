package net.unfamily.iskautils.item.custom.artifact;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.unfamily.iskautils.Config;
import net.unfamily.iskautils.util.ArtifactBalanceFormat;
import net.unfamily.iskautils.util.ArtifactTooltipUtil;

import java.util.function.Consumer;

/**
 * Regal Cushion — arcane artifact worn in a Curios charm slot.
 * Sleep perks only (old damage negation moved to the Shadow's Monocle):
 * - Fast sleep (duration configurable in ticks);
 * - Grants the "Well Rested" buff (slow regeneration, configurable duration in
 *   ticks) after a full sleep.
 * Tooltip shows no numbers for the sleep perk and an auto-formatted duration for
 * the buff; no Curios mention (equip requirements are documented in the guide).
 */
public class RegalCushionItem extends ArcaneArtifactItem {
    public RegalCushionItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltip,
            TooltipFlag flag) {
        // No super call: ArcaneArtifactItem would duplicate the "cursed" line and desc lines.
        tooltip.accept(Component.translatable("tooltip.iska_utils.regal_cushion.cursed"));
        ArtifactTooltipUtil.addLoreLine(tooltip, "tooltip.iska_utils.regal_cushion.desc0");
        ArtifactTooltipUtil.addTechLine(tooltip, "tooltip.iska_utils.regal_cushion.desc1");
        ArtifactTooltipUtil.addTechLine(
                tooltip,
                "tooltip.iska_utils.regal_cushion.desc2",
                ArtifactBalanceFormat.minutesFromTicks(Config.regalCushionWellRestedTicks));
    }
}
