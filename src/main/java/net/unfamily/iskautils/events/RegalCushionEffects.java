package net.unfamily.iskautils.events;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.unfamily.iskautils.Config;
import net.unfamily.iskautils.util.ArtifactEffectGate;
import net.unfamily.iskautils.util.ArtifactEquipStages;
import net.unfamily.iskautils.util.RegalCushionPlayerState;
import net.unfamily.iskalib.stage.StageRegistry;

/**
 * RETIRED: Regal Cushion no longer negates incoming damage.
 * The effect was moved to the Shadow's Monocle with lethal-only semantics
 * (see {@link ShadowsMonocleEffects}). This class is kept as compiling,
 * disabled reference code for possible future reuse.
 *
 * Old behavior: negated the first damage taken while equipped in Curios;
 * active once the recharge (config, in ticks) had finished; any damage taken —
 * even damage negated by another mechanic, or when already charged — restarted
 * the recharge from the configured value.
 */
public final class RegalCushionEffects {

    private RegalCushionEffects() {}

    /**
     * DISABLED (moved to Shadow's Monocle with lethal-only semantics).
     * Kept as compiling reference; not invoked from the damage pipeline anymore.
     */
    @SuppressWarnings("unused")
    public static void tryActivate(LivingIncomingDamageEvent event, ServerPlayer player) {
        if (true) {
            return; // Disabled: effect moved to ShadowsMonocleEffects
        }
        if (Config.regalCushionCooldownTicks <= 0
                || !ArtifactEffectGate.shouldApply(player)
                || !StageRegistry.playerHasStage(player, ArtifactEquipStages.REGAL_CUSHION)) {
            return;
        }
        if (event.getAmount() <= 0.0f) {
            return;
        }

        long now = player.level().getGameTime();
        if (RegalCushionPlayerState.isCharged(player, now)) {
            // Cushion was charged: negate this hit.
            event.setAmount(0.0f);
        }
        // Any damage taken restarts the recharge (even negated damage, even when already at 0).
        RegalCushionPlayerState.beginRecharge(player, now, Config.regalCushionCooldownTicks);
    }
}
