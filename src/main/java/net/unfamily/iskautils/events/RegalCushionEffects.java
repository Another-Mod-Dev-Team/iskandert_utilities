package net.unfamily.iskautils.events;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.unfamily.iskautils.Config;
import net.unfamily.iskautils.util.ArtifactEffectGate;
import net.unfamily.iskautils.util.ArtifactEquipStages;
import net.unfamily.iskautils.util.RegalCushionPlayerState;
import net.unfamily.iskalib.stage.StageRegistry;

/**
 * Regal Cushion — negates the first damage taken while equipped in Curios.
 * The effect is active once the recharge (config, in ticks) has finished.
 * Any damage taken — even damage negated by another mechanic, or when already
 * charged — restarts the recharge from the configured value.
 */
public final class RegalCushionEffects {

    private RegalCushionEffects() {}

    /**
     * Called for every incoming damage instance on the player.
     * Negates the damage if the cushion is charged, then always restarts the recharge.
     */
    public static void tryActivate(LivingIncomingDamageEvent event, ServerPlayer player) {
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
