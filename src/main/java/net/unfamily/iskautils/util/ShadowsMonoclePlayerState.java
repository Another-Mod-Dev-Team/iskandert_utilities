package net.unfamily.iskautils.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * Tracks the Shadow's Monocle recharge window using server game time.
 * After the monocle negates lethal damage, it needs a grace window of
 * consecutive damage-free ticks (config) to recharge; any damage taken
 * resets the grace timer (stored as a "grace until" game-time timestamp).
 */
public final class ShadowsMonoclePlayerState {
    private static final String GRACE_UNTIL = "shadows_monocle_grace_until";

    private ShadowsMonoclePlayerState() {}

    /**
     * @return true when the monocle is charged (recharge finished)
     */
    public static boolean isCharged(Player player, long gameTime) {
        return gameTime >= getLong(player, GRACE_UNTIL);
    }

    /**
     * Starts (or restarts) the grace window. Called after negating lethal damage
     * and after any damage taken (which resets the timer to the full duration).
     */
    public static void beginGraceWindow(Player player, long gameTime, int graceTicks) {
        setLong(player, GRACE_UNTIL, gameTime + graceTicks);
    }

    private static long getLong(Player player, String key) {
        try {
            CompoundTag persistentData = player.getPersistentData();
            if (!persistentData.contains("iskautils")) {
                return 0L;
            }
            CompoundTag iskaData = persistentData.getCompound("iskautils").orElse(null);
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
