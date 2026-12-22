package net.unfamily.iskautils.events;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.unfamily.iskautils.IskaUtils;
import net.unfamily.iskautils.item.ModItems;
import net.unfamily.iskalib.stage.StageRegistry;

import java.time.LocalDate;

/**
 * Handler for date events.
 *  - Gives the Gift item on login during December 20-30.
 *  - Gives the Entropic Champagne item on login during January 1-10.
 *  - Gives Lasting Candy on login during October 26–November 5.
 *
 * Each seasonal item is given once per year, tracked by a per-year stage in
 * {@link StageRegistry}. Since player stages live in the root of the player's
 * persistent NBT (they are wiped on death / dimension change, which only copies
 * the {@code PlayerPersisted} subtag), a death-safe marker is also stored under
 * {@code PlayerPersisted} as a second line of defense against duplicates.
 */
@EventBusSubscriber(modid = IskaUtils.MOD_ID)
public class DateEvents {

    /** Death-safe seasonal markers live in this subtag of the player persistent data. */
    private static final String SEASONAL_MARKERS = "seasonalGiftMarkers";

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }

        LocalDate currentDate = LocalDate.now();
        int month = currentDate.getMonthValue();
        int day = currentDate.getDayOfMonth();
        int year = currentDate.getYear();

        giveGift(player, month, day, year);
        giveChampagne(player, month, day, year);
        giveLastingCandy(player, month, day, year);
    }

    private static void giveGift(ServerPlayer player, int month, int day, int year) {
        if (month != 12 || day < 20 || day > 30) {
            return;
        }
        giveSeasonalItem(player, "CH:" + year, new ItemStack(ModItems.GIFT.get(), 1));
    }

    private static void giveChampagne(ServerPlayer player, int month, int day, int year) {
        if (month != 1 || day < 1 || day > 10) {
            return;
        }
        giveSeasonalItem(player, "champagne:" + year, new ItemStack(ModItems.ENTROPIC_CHAMPAGNE.get(), 1));
    }

    private static void giveLastingCandy(ServerPlayer player, int month, int day, int year) {
        if (!isLastingCandySeason(month, day)) {
            return;
        }
        giveSeasonalItem(player, "lasting_candy:" + year, new ItemStack(ModItems.LASTING_CANDY.get(), 1));
    }

    private static boolean isLastingCandySeason(int month, int day) {
        return (month == 10 && day >= 26) || (month == 11 && day <= 5);
    }

    /**
     * Shared seasonal delivery: give the stack at most once per marker (per year).
     * Checks both the StageRegistry stage and the death-safe marker so dying during
     * the season cannot cause the item to be handed out again.
     */
    private static void giveSeasonalItem(ServerPlayer player, String marker, ItemStack stack) {
        String stageName = "iska_utils_internal-" + marker;

        // Death-safe marker (survives death / dimension change via PlayerPersisted)
        if (hasSeasonalMarker(player, marker)) {
            // Keep the stage in sync in case the marker survived but the stage was wiped
            StageRegistry registry = StageRegistry.getInstance(player.getServer());
            if (!registry.hasPlayerStage(player, stageName)) {
                registry.setPlayerStage(player, stageName, true, true);
            }
            return;
        }

        StageRegistry registry = StageRegistry.getInstance(player.getServer());
        if (registry.hasPlayerStage(player, stageName)) {
            // Stage survived (no death happened): write the marker too, then stop
            setSeasonalMarker(player, marker);
            return;
        }

        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
        registry.setPlayerStage(player, stageName, true, true);
        setSeasonalMarker(player, marker);
    }

    private static CompoundTag getOrCreateMarkersTag(ServerPlayer player) {
        CompoundTag persistentData = player.getPersistentData();
        CompoundTag persisted = persistentData.contains(Player.PERSISTED_NBT_TAG)
                ? persistentData.getCompound(Player.PERSISTED_NBT_TAG)
                : new CompoundTag();
        return persisted;
    }

    private static boolean hasSeasonalMarker(ServerPlayer player, String marker) {
        CompoundTag persisted = getOrCreateMarkersTag(player);
        if (!persisted.contains(SEASONAL_MARKERS)) {
            return false;
        }
        CompoundTag markers = persisted.getCompound(SEASONAL_MARKERS);
        return markers.getBoolean(marker);
    }

    private static void setSeasonalMarker(ServerPlayer player, String marker) {
        CompoundTag persistentData = player.getPersistentData();
        CompoundTag persisted = persistentData.contains(Player.PERSISTED_NBT_TAG)
                ? persistentData.getCompound(Player.PERSISTED_NBT_TAG)
                : new CompoundTag();
        CompoundTag markers = persisted.contains(SEASONAL_MARKERS)
                ? persisted.getCompound(SEASONAL_MARKERS)
                : new CompoundTag();
        markers.putBoolean(marker, true);
        persisted.put(SEASONAL_MARKERS, markers);
        persistentData.put(Player.PERSISTED_NBT_TAG, persisted);
    }
}
