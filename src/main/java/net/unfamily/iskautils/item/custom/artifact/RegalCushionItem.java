package net.unfamily.iskautils.item.custom.artifact;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.unfamily.iskautils.Config;
import net.unfamily.iskautils.util.ArtifactBalanceFormat;
import net.unfamily.iskautils.util.ArtifactTooltipUtil;

import java.util.function.Consumer;

/**
 * Regal Cushion — NOT an arcane artifact anymore (does not count for Calling Bell,
 * Busted Crown or arcane traits). A Curios accessory with sleep perks:
 * - Fast sleep (duration configurable in ticks);
 * - Grants the "Regal Well Rested" buff (slow regeneration, configurable duration in
 *   ticks) after a full sleep.
 * Tooltip shows no numbers for the sleep perk and an auto-formatted duration for
 * the buff; no Curios mention (equip requirements are documented in the guide).
 */
public class RegalCushionItem extends Item {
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
        // Plain item: no "cursed" line; lore line + green tech lines only.
        ArtifactTooltipUtil.addLoreLine(tooltip, "tooltip.iska_utils.regal_cushion.desc0");
        ArtifactTooltipUtil.addTechLine(tooltip, "tooltip.iska_utils.regal_cushion.desc1");
        ArtifactTooltipUtil.addTechLine(
                tooltip,
                "tooltip.iska_utils.regal_cushion.desc2",
                ArtifactBalanceFormat.minutesFromTicks(Config.regalCushionWellRestedTicks));
        ArtifactTooltipUtil.addTechLine(tooltip, "tooltip.iska_utils.regal_cushion.desc3");
    }
}
