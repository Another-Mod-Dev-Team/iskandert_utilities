package net.unfamily.iskautils.util;

/**
 * Formats artifact balance config values for tooltips (fractions in config, percents in UI).
 */
public final class ArtifactBalanceFormat {
    private ArtifactBalanceFormat() {}

    public static int asPercent(double fraction) {
        return (int) Math.round(fraction * 100.0);
    }

    public static String percent(double fraction) {
        return asPercent(fraction) + "%";
    }

    /** Multiplier for tooltips (e.g. 2.0 → "2", 2.5 → "2.5"). */
    public static String multiplier(double value) {
        double rounded = Math.round(value * 10.0) / 10.0;
        if (Math.abs(rounded - Math.round(rounded)) < 1.0E-6) {
            return String.valueOf((int) Math.round(rounded));
        }
        return String.format("%.1f", rounded);
    }

    /** Bonus percent from a damage multiplier (e.g. 1.15 → "15%"). */
    public static String percentBonusFromMultiplier(double multiplier) {
        return percent(multiplier - 1.0);
    }

    /** Bonus percent from a break-speed multiplier (e.g. 1.5 → "50%"). */
    public static String speedBonusPercent(double multiplier) {
        return percent(Math.max(0.0, multiplier - 1.0));
    }

    /** Flat numeric bonus for tooltips (+damage, +armor, +HP). */
    public static String flatBonus(double value) {
        double rounded = Math.round(value * 10.0) / 10.0;
        if (Math.abs(rounded - Math.round(rounded)) < 1.0E-6) {
            return String.valueOf((int) Math.round(rounded));
        }
        return String.format("%.1f", rounded);
    }

    /** Duration in ticks as a plain minutes string (6000 → "5", 1500 → "1.25"). */
    public static String minutesFromTicks(int ticks) {
        double minutes = ticks / 1200.0D;
        double rounded = Math.round(minutes * 100.0D) / 100.0D;
        if (Math.abs(rounded - Math.round(rounded)) < 1.0E-6) {
            return String.valueOf((int) Math.round(rounded));
        }
        return String.valueOf(rounded);
    }

    /**
     * Duration in ticks as a translatable component: whole-minute multiples use
     * {@code util.iska_utils.time.minutes}, anything else seconds
     * ({@code util.iska_utils.time.seconds}). E.g. 600 → "30 seconds",
     * 3600 → "3 minutes".
     */
    public static net.minecraft.network.chat.Component durationFromTicks(int ticks) {
        if (ticks > 0 && ticks % 1200 == 0) {
            return net.minecraft.network.chat.Component.translatable(
                    "util.iska_utils.time.minutes", minutesFromTicks(ticks));
        }
        return net.minecraft.network.chat.Component.translatable(
                "util.iska_utils.time.seconds", String.valueOf(ticks / 20));
    }
}
