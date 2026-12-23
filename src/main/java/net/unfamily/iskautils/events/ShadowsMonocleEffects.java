package net.unfamily.iskautils.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.unfamily.iskautils.Config;
import net.unfamily.iskautils.util.ArtifactEffectGate;
import net.unfamily.iskautils.util.ArtifactEquipStages;
import net.unfamily.iskautils.util.ShadowsMonoclePlayerState;
import net.unfamily.iskalib.stage.StageRegistry;

/**
 * Shadow's Monocle — saves the player from LETHAL damage only.
 * When an incoming hit would kill the player (health <= damage) and the monocle is
 * charged, the damage is negated entirely and the Necrotic Crystal Heart (the final
 * safety net) is not consumed.
 *
 * Recharge: after a save the monocle needs a window of consecutive damage-free ticks
 * (config {@code shadowsMonocleGraceTicks}, default 600 = 30s). Any damage taken
 * resets the grace timer. While discharged the monocle is inert on non-lethal hits.
 *
 * Curios-only: the equip stage is granted by {@link CurioEquipStageSync} when the
 * monocle sits in a Curios slot (head tag). Held in hands or kept in the vanilla
 * inventory it does nothing.
 *
 * Pipeline order: Greedy Shield -> Lasting Candy -> Shadow's Monocle (lethal-only)
 * -> Necrotic Crystal Heart. The monocle is evaluated BEFORE the Crystal Heart so a
 * monocle save never costs max health.
 */
public final class ShadowsMonocleEffects {

    private ShadowsMonocleEffects() {}

    /**
     * True only when the equip stage is active, i.e. the monocle is equipped in a
     * Curios slot. Hands/inventory are intentionally not accepted (artifact standard).
     */
    public static boolean isEquipped(ServerPlayer player) {
        if (player == null) {
            return false;
        }
        return StageRegistry.playerHasStage(player, ArtifactEquipStages.SHADOWS_MONOCLE);
    }

    /**
     * Called for every incoming (non-fully blocked) damage instance on the player,
     * after Greedy Shield / Lasting Candy and before the Necrotic Crystal Heart.
     * Negates the hit only when it would be lethal and the monocle is charged.
     */
    public static void tryActivate(LivingIncomingDamageEvent event, ServerPlayer player) {
        if (!isEquipped(player) || !ArtifactEffectGate.shouldApply(player)) {
            return;
        }

        long now = player.level().getGameTime();
        if (!ShadowsMonoclePlayerState.isCharged(player, now)) {
            return; // Still in the grace window: monocle is inert
        }

        // Lethal-only: the hit must kill the player outright
        if (!(player.getHealth() <= event.getAmount())) {
            return;
        }
        if (event.getAmount() <= 0.0f) {
            return;
        }

        // Save the player: fully negate the lethal hit and start the grace window.
        // The Necrotic Crystal Heart is skipped (no max health loss) because the
        // damage amount is zero when it is evaluated.
        event.setAmount(0.0f);
        ShadowsMonoclePlayerState.beginGraceWindow(player, now, Config.shadowsMonocleGraceTicks);
    }
}
