package net.unfamily.iskautils.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

/** Marker effect; slow health regeneration handled in {@link net.unfamily.iskautils.events.WellRestedEffects}. */
public class WellRestedMobEffect extends MobEffect {
    public WellRestedMobEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xF7C873);
    }
}
