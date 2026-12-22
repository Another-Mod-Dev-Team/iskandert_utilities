package net.unfamily.iskautils.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * Tracks the Regal Cushion recharge window using server game time.
 * The cushion is "charged" (ready to negate the next hit) when the stored
 * recharge-until timestamp is in the past. Any damage taken restarts the recharge.
 */
public final class RegalCushionPlayerState {
    private static final String RECHARGE_UNTIL = "regal_cushion_recharge_until";

    private RegalCushionPlayerState() {}

    /**
     * @return true when the cushion effect is active (recharge finished)
     */
    public static boolean isCharged(Player player, long gameTime) {
        return gameTime >= getLong(player, RECHARGE_UNTIL);
    }

    /**
     * Restarts the recharge window after any damage taken (even negated damage).
     */
    public static void beginRecharge(Player player, long gameTime, int cooldownTicks) {
        setLong(player, RECHARGE_UNTIL, gameTime + cooldownTicks);
    }

    private static long getLong(Player player, String key) {
        try {
            CompoundTag persistentData = player.getPersistentData();
            if (!persistentData.contains("iskautils")) {
                return 0L;
            }
            CompoundTag iskaData = persistentData.contains("iskautils")
                    ? persistentData.getCompound("iskautils").orElse(null)
                    : null;
            if (iskaData == null || !iskaData.contains("longValues")) {
                return 0L;
            }
            CompoundTag longValues = iskaData.getCompound("longValues").orElse(null);
            if (longValues == null) {
                return 0L;
            }
            return longValues.getLong(key).orElse(0L);
        } catch (Exception e) {
            return 0L;
        }
    }

    private static void setLong(Player player, String key, long value) {
        try {
            CompoundTag persistentData = player.getPersistentData();
            CompoundTag iskaData = persistentData.contains("iskautils")
                    ? persistentData.getCompound("iskautils").orElse(new CompoundTag())
                    : new CompoundTag();
            CompoundTag longValues = iskaData.contains("longValues")
                    ? iskaData.getCompound("longValues").orElse(new CompoundTag())
                    : new CompoundTag();
            longValues.putLong(key, value);
            iskaData.put("longValues", longValues);
            persistentData.put("iskautils", iskaData);
        } catch (Exception ignored) {
            // Silently fail
        }
    }
}
