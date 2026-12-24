package net.unfamily.iskautils.item.custom.artifact;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.unfamily.iskautils.IskaUtils;

import org.jetbrains.annotations.Nullable;

/**
 * Data-driven classification of arcane artifacts via the item tag {@code #iska_utils:arcane_artifacts}.
 * Default membership ships in the mod datapack; packmakers can extend or override it.
 */
public final class ArcaneArtifacts {
    /** Items classified as arcane artifacts (default membership defined by the mod datapack). */
    public static final TagKey<Item> ARCANE_ARTIFACTS =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(IskaUtils.MOD_ID, "arcane_artifacts"));

    private ArcaneArtifacts() {}

    /** Whether the item belongs to the {@code #iska_utils:arcane_artifacts} tag (null-safe). */
    public static boolean isArcaneArtifact(@Nullable Item item) {
        return item != null && item.builtInRegistryHolder().is(ARCANE_ARTIFACTS);
    }

    /** Whether the stack's item belongs to the {@code #iska_utils:arcane_artifacts} tag (null/empty-safe). */
    public static boolean isArcaneArtifact(@Nullable ItemStack stack) {
        return stack != null && !stack.isEmpty() && stack.is(ARCANE_ARTIFACTS);
    }

    /** Whether the given item's registry id belongs to the {@code #iska_utils:arcane_artifacts} tag. */
    public static boolean isArcaneArtifact(@Nullable ItemLike item) {
        return item != null && item.asItem().builtInRegistryHolder().is(ARCANE_ARTIFACTS);
    }
}
