package net.unfamily.iskautils.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.unfamily.iskautils.IskaUtils;
import net.unfamily.iskautils.block.entity.MobReaperBlockEntity;
import net.unfamily.iskautils.util.MachineTargetType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Shared vanilla {@link Button} / {@link ItemIconButton} helpers for machine GUIs.
 */
public final class MachineGuiButtons {
    private MachineGuiButtons() {}

    public static final int ICON_SIZE = 16;
    public static final int DOT_SIZE = 8;
    public static final String DOT_FILLED = "\u25CF";

    public static final Identifier REDSTONE_GUI =
            Identifier.fromNamespaceAndPath(IskaUtils.MOD_ID, "textures/gui/redstone_gui.png");

    public static int displayRedstoneMode(int mode, boolean allowPulse) {
        if (mode == 3 && !allowPulse) {
            return 4;
        }
        return mode;
    }

    public static ItemStack redstoneIcon(int mode, boolean allowPulse) {
        return switch (displayRedstoneMode(mode, allowPulse)) {
            case 0 -> new ItemStack(Items.GUNPOWDER);
            case 1 -> new ItemStack(Items.REDSTONE);
            case 2 -> ItemStack.EMPTY;
            case 3 -> new ItemStack(Items.REPEATER);
            case 4 -> new ItemStack(Items.BARRIER);
            default -> new ItemStack(Items.REDSTONE);
        };
    }

    @Nullable
    public static Identifier redstoneOverlay(int mode, boolean allowPulse) {
        return displayRedstoneMode(mode, allowPulse) == 2 ? REDSTONE_GUI : null;
    }

    /** Lang key for a redstone mode's display name (e.g. "Low Signal"). */
    private static String redstoneModeNameKey(int mode) {
        return switch (mode) {
            case 0 -> "gui.iska_utils.generic.redstone_mode.none.name";
            case 1 -> "gui.iska_utils.generic.redstone_mode.low.name";
            case 2 -> "gui.iska_utils.generic.redstone_mode.high.name";
            case 3 -> "gui.iska_utils.generic.redstone_mode.pulse.name";
            case 4 -> "gui.iska_utils.generic.redstone_mode.disabled.name";
            default -> "gui.iska_utils.generic.redstone_mode.none.name";
        };
    }

    /** Lang key for a redstone mode's one-line description (e.g. "Works only while not powered."). */
    private static String redstoneModeDescKey(int mode) {
        return switch (mode) {
            case 0 -> "gui.iska_utils.generic.redstone_mode.none.desc";
            case 1 -> "gui.iska_utils.generic.redstone_mode.low.desc";
            case 2 -> "gui.iska_utils.generic.redstone_mode.high.desc";
            case 3 -> "gui.iska_utils.generic.redstone_mode.pulse.desc";
            case 4 -> "gui.iska_utils.generic.redstone_mode.disabled.desc";
            default -> "gui.iska_utils.generic.redstone_mode.none.desc";
        };
    }

    /**
     * AI-style redstone mode tooltip: title, mode name (yellow), short description (gray).
     * Only useful info — no layout / key hints.
     */
    public static List<Component> redstoneTooltipLines(int mode, boolean allowPulse) {
        int shown = displayRedstoneMode(mode, allowPulse);
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable("gui.iska_utils.generic.redstone_mode.title"));
        lines.add(Component.translatable(redstoneModeNameKey(shown)).withStyle(ChatFormatting.YELLOW));
        lines.add(Component.translatable(redstoneModeDescKey(shown)).withStyle(ChatFormatting.GRAY));
        return lines;
    }

    /** Append left=next / right=previous lines used by bidirectional cycle buttons. */
    public static Component withCycleHint(Component primary) {
        return primary.copy()
                .append(Component.literal("\n"))
                .append(Component.translatable("gui.iska_utils.cycle_hint.line1"))
                .append(Component.literal("\n"))
                .append(Component.translatable("gui.iska_utils.cycle_hint.line2"));
    }

    /**
     * Appends the click hints as extra real lines (one Component per line, styles preserved).
     * Used by screens that render pre-split line lists.
     */
    public static List<Component> withCycleHintLines(List<Component> lines) {
        List<Component> out = new ArrayList<>(lines);
        out.add(Component.translatable("gui.iska_utils.cycle_hint.line1").withStyle(ChatFormatting.GRAY));
        out.add(Component.translatable("gui.iska_utils.cycle_hint.line2").withStyle(ChatFormatting.GRAY));
        return out;
    }

    /**
     * Returns an EditBox hint component styled with light GRAY so empty-field placeholders
     * stay readable on the light machine GUI background (vanilla draws them dark).
     */
    public static Component hintComponent(Component hint) {
        return hint.copy().withStyle(ChatFormatting.GRAY);
    }

    /**
     * AI-style tooltip from lang keys: white title line followed by {@code <hintsBaseKey>.line0 ..}
     * hint lines in GRAY. Skips untranslated {@code .lineN} keys.
     */
    public static List<Component> titleHintLines(String titleKey, String hintsBaseKey, int maxLine) {
        List<Component> lines = new ArrayList<>();
        lines.add(Component.translatable(titleKey).withStyle(ChatFormatting.WHITE));
        for (int i = 0; i < maxLine; i++) {
            String lineKey = hintsBaseKey + ".line" + i;
            Component line = Component.translatable(lineKey);
            if (line.getString().equals(lineKey)) {
                continue; // Untranslated key: skip the line.
            }
            lines.add(line.copy().withStyle(ChatFormatting.GRAY));
        }
        return lines;
    }

    /**
     * Builds a multi-line tooltip from lang keys {@code <base>.line0 .. <base>.line<maxLine-1>}.
     * Falls back to the base key itself when no {@code .lineN} key is translated.
     */
    public static net.minecraft.client.gui.components.Tooltip multiLineLangTooltip(String baseKey, int maxLine) {
        MutableComponent joined = Component.empty();
        boolean any = false;
        for (int i = 0; i < maxLine; i++) {
            String lineKey = baseKey + ".line" + i;
            Component line = Component.translatable(lineKey);
            if (line.getString().equals(lineKey)) {
                continue; // Untranslated key: skip the line.
            }
            if (any) {
                joined = joined.append(Component.literal("\n"));
            }
            joined = joined.append(line);
            any = true;
        }
        if (!any) {
            return net.minecraft.client.gui.components.Tooltip.create(Component.translatable(baseKey));
        }
        return net.minecraft.client.gui.components.Tooltip.create(joined);
    }

    /**
     * Splits a multi-line component into per-line components, so tooltips can be drawn
     * with the screen's multi-line tooltip path (real separate lines instead of a visible "\n").
     * Also splits embedded "\n" inside translated strings (covers legacy lang entries).
     */
    public static List<Component> splitTooltipLines(Component tooltip) {
        List<Component> lines = new ArrayList<>();
        for (Component sibling : flattenSiblings(tooltip)) {
            String text = sibling.getString();
            if (text.indexOf('\n') < 0) {
                lines.add(sibling);
                continue;
            }
            String[] parts = text.split("\n", -1);
            for (String part : parts) {
                MutableComponent line = Component.literal(part);
                if (sibling.getStyle() != null && !sibling.getStyle().isEmpty()) {
                    line = line.withStyle(sibling.getStyle());
                }
                lines.add(line);
            }
        }
        // Trim leading/trailing empty lines produced by joiner newlines.
        while (!lines.isEmpty() && lines.get(0).getString().isEmpty()) lines.remove(0);
        while (!lines.isEmpty() && lines.get(lines.size() - 1).getString().isEmpty()) lines.remove(lines.size() - 1);
        return lines;
    }

    private static List<Component> flattenSiblings(Component root) {
        List<Component> out = new ArrayList<>();
        collectSiblings(root, out);
        return out;
    }

    private static void collectSiblings(Component node, List<Component> out) {
        // Own text only: re-create the node without siblings so getString() does not
        // concatenate children (which the old code then visited again -> duplicated lines).
        String text = net.minecraft.network.chat.MutableComponent.create(node.getContents()).getString();
        boolean hasChildren = !node.getSiblings().isEmpty();
        if (text.indexOf('\n') >= 0) {
            // Split literal newline joiners into separate components.
            String[] parts = text.split("\n", -1);
            for (String part : parts) {
                if (!part.isEmpty()) {
                    out.add(Component.literal(part).withStyle(node.getStyle()));
                }
            }
            // Newline-bearing nodes carry their whole text; nothing else to walk on this node.
            if (!hasChildren) {
                return;
            }
        } else if (!text.isEmpty()) {
            // Node with children: emit its own text as a literal so children are not doubled.
            out.add(hasChildren ? Component.literal(text).withStyle(node.getStyle()) : node);
        }
        for (Component child : node.getSiblings()) {
            collectSiblings(child, out);
        }
    }

    public static ItemIconButton redstoneIconButton(
            int x, int y, Button.OnPress onPress, Supplier<Integer> mode, boolean allowPulse) {
        return new ItemIconButton(
                x,
                y,
                ICON_SIZE,
                onPress,
                () -> redstoneIcon(mode.get(), allowPulse),
                () -> redstoneOverlay(mode.get(), allowPulse),
                Component.empty());
    }

    public static ItemStack targetTypeIcon(int targetTypeId) {
        return switch (MachineTargetType.fromId(targetTypeId)) {
            case MOBS_ONLY -> new ItemStack(Items.CREEPER_HEAD);
            case MOBS_AND_PLAYERS -> new ItemStack(Items.TNT);
            case PLAYERS_ONLY -> new ItemStack(Items.PLAYER_HEAD);
        };
    }

    public static ItemStack fanPushPullIcon(boolean pull) {
        return new ItemStack(pull ? Items.STICKY_PISTON : Items.PISTON);
    }

    public static ItemStack mobAgeFilterIcon(int ageFilterId) {
        return switch (MobReaperBlockEntity.MobAgeFilter.fromId(ageFilterId)) {
            case BOTH -> new ItemStack(Items.ROTTEN_FLESH);
            case ADULTS -> new ItemStack(Items.LEATHER);
            case BABIES -> new ItemStack(Items.EGG);
        };
    }

    public static ItemStack persistentModeIcon(boolean persistent) {
        return new ItemStack(persistent ? Items.LODESTONE : Items.BRUSH);
    }

    public static Button selectionDot(int x, int y, boolean selected, Button.OnPress onPress) {
        return Button.builder(selectionDotLabel(selected), onPress)
                .bounds(x, y, DOT_SIZE, DOT_SIZE)
                .build();
    }

    public static void updateSelectionDot(Button button, boolean selected) {
        button.setMessage(selectionDotLabel(selected));
    }

    private static Component selectionDotLabel(boolean selected) {
        return selected ? Component.literal(DOT_FILLED) : Component.empty();
    }

    public static int structureSelectionDotX(int entryX, int entryWidth) {
        int slotSize = 18;
        int slotX = entryX + entryWidth - slotSize - DOT_SIZE - 6;
        return slotX + slotSize + 2;
    }

    public static int structureSelectionDotY(int entryY, int entryHeight) {
        return entryY + (entryHeight - DOT_SIZE) / 2;
    }

    public static int filterSelectionDotX(int entryX, int entryWidth) {
        return entryX + entryWidth - DOT_SIZE - 4;
    }

    public static void renderTooltipLine(
            GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY, Component line) {
        // Split multi-line components into real separate lines (avoids visible "\n").
        List<net.minecraft.util.FormattedCharSequence> lines =
                splitTooltipLines(line).stream()
                        .map(Component::getVisualOrderText)
                        .collect(java.util.stream.Collectors.toList());
        graphics.setTooltipForNextFrame(
                font,
                lines,
                DefaultTooltipPositioner.INSTANCE,
                mouseX,
                mouseY,
                true);
    }

    /**
     * Renders a list of pre-split tooltip lines (e.g. {@link #redstoneTooltipLines}).
     * Each component becomes one real tooltip line, preserving per-line styles.
     */
    public static void renderTooltipLines(
            GuiGraphicsExtractor graphics, Font font, int mouseX, int mouseY, List<Component> lines) {
        List<net.minecraft.util.FormattedCharSequence> sequences =
                lines.stream().map(Component::getVisualOrderText).collect(java.util.stream.Collectors.toList());
        graphics.setTooltipForNextFrame(
                font,
                sequences,
                DefaultTooltipPositioner.INSTANCE,
                mouseX,
                mouseY,
                true);
    }
}
