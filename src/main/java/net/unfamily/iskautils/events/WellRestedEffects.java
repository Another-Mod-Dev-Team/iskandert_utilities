package net.unfamily.iskautils.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.unfamily.iskautils.Config;
import net.unfamily.iskautils.effect.ModMobEffects;

/**
 * Regal Well Rested effect (Regal Cushion sleep perk).
 * Marker-effect pattern: while the effect is active, regenerates 1 HP every 100 ticks
 * (slightly weaker than vanilla Regeneration = 1 HP every 80 ticks) as long as the
 * player is not at full health.
 */
@EventBusSubscriber
public final class WellRestedEffects {

    /** Ticks between 1 HP heals (vanilla Regeneration I heals every 80 ticks). */
    private static final int REGEN_INTERVAL_TICKS = 100;

    private WellRestedEffects() {}

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player
                && !player.level().isClientSide()
                && player.isAlive()
                && player.hasEffect(ModMobEffects.REGAL_WELL_RESTED)) {
            // Use the effect duration remainder to schedule heals every REGEN_INTERVAL_TICKS
            MobEffectInstance effect = player.getEffect(ModMobEffects.REGAL_WELL_RESTED);
            if (effect != null && effect.getDuration() > 0
                    && effect.getDuration() % REGEN_INTERVAL_TICKS == 0
                    && player.getHealth() < player.getMaxHealth()) {
                player.heal(1.0f);
            }
        }
    }
}
