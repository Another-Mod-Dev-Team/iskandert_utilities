package net.unfamily.iskautils.mixin;

import net.minecraft.world.entity.player.Player;
import net.unfamily.iskautils.Config;
import net.unfamily.iskautils.item.ModItems;
import net.unfamily.iskautils.util.ArtifactActivationUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fast sleep (Regal Cushion sleep perk): while sleeping with a Regal Cushion
 * equipped in a Curios slot, the sleep counter advances at an accelerated rate
 * so the fade-in and the time skip happen after ~5 ticks instead of ~100.
 *
 * Vanilla Player.tick() increments {@code sleepCounter} by 1 per tick while
 * sleeping (capped at 100); the time skip triggers via {@code isSleepingLongEnough()}
 * (counter >= 100). The mixin targets {@link Player} because the field is declared
 * there and the counter is evaluated server-side too. The equipment check follows
 * the Curios-only artifact standard (same rule as CurioEquipStageSync: no hands,
 * no vanilla inventory); when the cushion is not equipped behavior is vanilla.
 */
@Mixin(Player.class)
public abstract class PlayerSleepMixin {

    // NeoForge 1.21.1 ships Mojang official mappings at runtime, so no refmap remap is needed.
    @Shadow(remap = false)
    private int sleepCounter;

    @Inject(method = "tick()V", at = @At("TAIL"), remap = false)
    private void iskautils$accelerateSleepCounter(CallbackInfo ci) {
        Player self = (Player) (Object) this;
        if (!self.isSleeping() || Config.regalCushionFastSleepTicks <= 0) {
            return;
        }
        // Only when the Regal Cushion is equipped in a Curios slot (Curios-only
        // standard: hands and vanilla inventory do not count). Degrades to vanilla
        // behavior otherwise.
        if (!ArtifactActivationUtil.hasItemActiveInCurioOnly(self, ModItems.REGAL_CUSHION.get())) {
            return;
        }
        // Advance the counter by extra steps so the configured fast-sleep duration
        // (~5 ticks) reaches the 100-tick threshold. Vanilla increments once more
        // next tick, keeping the client fade smooth and the server skip aligned.
        int steps = Math.max(1, 100 / Config.regalCushionFastSleepTicks);
        for (int i = 1; i < steps; i++) {
            if (this.sleepCounter < 100) {
                this.sleepCounter++;
            }
        }
    }
}
