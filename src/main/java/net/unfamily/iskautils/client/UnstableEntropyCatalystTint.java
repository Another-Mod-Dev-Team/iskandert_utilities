package net.unfamily.iskautils.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.unfamily.iskautils.item.component.UnstableEntropyCatalystDecay;
import org.jspecify.annotations.Nullable;

/**
 * Item tint that follows remaining decay ticks. When decay is disabled the color stays white,
 * including for stacks that have never entered a player inventory.
 */
public record UnstableEntropyCatalystTint() implements ItemTintSource {
    public static final UnstableEntropyCatalystTint INSTANCE = new UnstableEntropyCatalystTint();
    public static final MapCodec<UnstableEntropyCatalystTint> MAP_CODEC = MapCodec.unit(INSTANCE);

    @Override
    public int calculate(ItemStack itemStack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        return 0xFF000000 | UnstableEntropyCatalystDecay.calcTintRgb(itemStack);
    }

    @Override
    public MapCodec<UnstableEntropyCatalystTint> type() {
        return MAP_CODEC;
    }
}
