package net.unfamily.iskautils.item.custom.artifact;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.unfamily.iskautils.Config;
import net.unfamily.iskautils.item.ModItems;
import net.unfamily.iskautils.util.ArtifactBalanceFormat;
import net.unfamily.iskautils.util.ArtifactTooltipUtil;

import java.util.function.Consumer;

/**
 * Shadow's Monocle — arcane artifact worn in the Curios HEAD slot (rendered on the
 * player model). Not a vanilla helmet: equipability comes from the Curios head tag.
 * Tooltip: lore line + green tech lines only (effect description and dynamic
 * recharge duration); no equip/curio mentions in the tooltip itself.
 */
public class ShadowsMonocleItem extends ArcaneArtifactItem {

    public ShadowsMonocleItem(Properties properties) {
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
        tooltip.accept(Component.translatable("tooltip.iska_utils.shadows_monocle.cursed"));
        ArtifactTooltipUtil.addLoreLine(tooltip, "tooltip.iska_utils.shadows_monocle.desc0");
        ArtifactTooltipUtil.addTechLine(tooltip, "tooltip.iska_utils.shadows_monocle.desc1");
        ArtifactTooltipUtil.addTechLine(
                tooltip,
                "tooltip.iska_utils.shadows_monocle.desc2",
                ArtifactBalanceFormat.durationFromTicks(Config.shadowsMonocleGraceTicks));
        ArtifactTooltipUtil.addTechLine(tooltip, "tooltip.iska_utils.shadows_monocle.desc3");
    }

    /** Accessor for pipeline checks without a hard dependency on the item class. */
    public static boolean isMonocle(Item item) {
        return item == ModItems.SHADOWS_MONOCLE.get();
    }
}
