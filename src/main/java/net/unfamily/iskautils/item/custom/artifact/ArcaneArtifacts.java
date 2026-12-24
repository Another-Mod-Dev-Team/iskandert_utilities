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
 * The nested tag {@code #iska_utils:arcane/inventory} marks relics that also count from
 * the player inventory; membership of that sub-tag alone does not classify an item as arcane.
 */
public final class ArcaneArtifacts {
    /** Items classified as arcane artifacts (default membership defined by the mod datapack). */
    public static final TagKey<Item> ARCANE_ARTIFACTS =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(IskaUtils.MOD_ID, "arcane_artifacts"));
    /**
     * Relics that count from the player inventory. An item must also be in
     * {@link #ARCANE_ARTIFACTS}; this tag alone does not make the item arcane.
     */
    public static final TagKey<Item> ARCANE_INVENTORY =
            ItemTags.create(ResourceLocation.fromNamespaceAndPath(IskaUtils.MOD_ID, "arcane/inventory"));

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

    /**
     * True when the item is an arcane artifact <em>and</em> is tagged to count from the
     * player inventory ({@code #iska_utils:arcane_artifacts} and {@code #iska_utils:arcane/inventory}).
     */
    public static boolean countsFromInventory(@Nullable Item item) {
        return isArcaneArtifact(item) && item.builtInRegistryHolder().is(ARCANE_INVENTORY);
    }

    /** Stack variant of {@link #countsFromInventory(Item)}. */
    public static boolean countsFromInventory(@Nullable ItemStack stack) {
        return isArcaneArtifact(stack) && stack.is(ARCANE_INVENTORY);
    }
}
