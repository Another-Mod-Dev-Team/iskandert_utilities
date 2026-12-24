package net.unfamily.iskautils.events;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.CanPlayerSleepEvent;
import net.neoforged.neoforge.event.entity.player.PlayerWakeUpEvent;
import net.unfamily.iskautils.Config;
import net.unfamily.iskautils.effect.ModMobEffects;
import net.unfamily.iskautils.util.ArtifactEffectGate;
import net.unfamily.iskautils.util.ArtifactEquipStages;
import net.unfamily.iskalib.stage.StageRegistry;

/**
 * Resets Necrotic Crystal Heart hex and related state when the player wakes up.
 * Also grants the "Regal Well Rested" buff after a completed sleep when the Regal
 * Cushion is equipped in Curios.
 */
@EventBusSubscriber
public class PlayerSleep {

	@SubscribeEvent
	public static void onPlayerInBed(CanPlayerSleepEvent event) {
		// Reset happens on wake
	}
	
	/**
	 * When a player wakes up, resets hex / max health if they had necrotic hex,
	 * and clears a stale necrotic equip stage if hex was already zero.
	 * Grants "Regal Well Rested" after a real sleep with the Regal Cushion equipped.
	 * Note: the time already skipped to day by the time this event fires, so
	 * isDay() cannot discriminate; wakeImmediately is false only for a completed
	 * night sleep.
	 */
	@SubscribeEvent
	public static void onPlayerWakeUp(PlayerWakeUpEvent event) {
		if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
			return;
		}

		float hexCounter = LivingIncomingDamageEventHandler.getCurrentUsageCounter(player);

		if (hexCounter > 0) {
			LivingIncomingDamageEventHandler.resetNecroticCrystalHeartProgress(player);
		} else {
			StageRegistry.removePlayerStage(player, LivingIncomingDamageEventHandler.NECRO_CRYSTAL_HEART_EQUIP_STAGE, true);
		}

		// Regal Cushion: grant "Regal Well Rested" after a real sleep.
		if (!event.wakeImmediately()
				&& StageRegistry.playerHasStage(player, ArtifactEquipStages.REGAL_CUSHION)
				&& ArtifactEffectGate.shouldApply(player)) {
			player.addEffect(new MobEffectInstance(
					ModMobEffects.REGAL_WELL_RESTED,
					Config.regalCushionWellRestedTicks,
					0,
					false,
					false));
		}
	}
}
