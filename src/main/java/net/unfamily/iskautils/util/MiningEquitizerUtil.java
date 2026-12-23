package net.unfamily.iskautils.util;

import net.minecraft.world.entity.player.Player;
import net.unfamily.iskautils.item.ModItems;

/**
 * Mining Equitizer: craftable curio (not an artifact), so the effect also works
 * when the item is held in hands or kept in the vanilla inventory — the Curios
 * slot is just the recommended way to carry it.
 */
public final class MiningEquitizerUtil {
    private MiningEquitizerUtil() {}

    /**
     * True when Mining Equitizer is equipped in a Curios slot, held in hands,
     * or present in the vanilla inventory.
     */
    public static boolean hasArtifact(Player player) {
        return !CurioEquipUtil.findActiveStack(player, ModItems.MINING_EQUITIZER.get()).isEmpty();
    }
}
