package net.unfamily.iskautils.events;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerSpawnPhantomsEvent;
import net.unfamily.iskautils.IskaUtils;
import net.unfamily.iskautils.world.NullifierChunkIndex;

/**
 * Blocks vanilla {@code PhantomSpawner} insomnia spawns via NeoForge's
 * {@link PlayerSpawnPhantomsEvent} (the vanilla phantom spawner does not fire
 * {@code FinalizeSpawnEvent}). Active only when a Phantom Nullifier covers the player.
 */
@EventBusSubscriber(modid = IskaUtils.MOD_ID)
public final class PhantomNullifierEvents {
    private PhantomNullifierEvents() {}

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onPlayerSpawnPhantoms(PlayerSpawnPhantomsEvent event) {
        // Respect other mods that already forced an ALLOW result.
        if (event.getResult() == PlayerSpawnPhantomsEvent.Result.ALLOW) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (!(player.level() instanceof ServerLevel level)) {
            return;
        }
        if (NullifierChunkIndex.isWithinActiveCoverage(
                level, player.getX(), player.getY(), player.getZ(), NullifierChunkIndex.Kind.PHANTOM)) {
            event.setResult(PlayerSpawnPhantomsEvent.Result.DENY);
        }
    }
}
