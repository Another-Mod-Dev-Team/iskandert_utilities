package net.unfamily.iskautils.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;
import net.unfamily.iskalib.client.marker.AreaBorderRenderer;
import net.unfamily.iskautils.IskaUtils;
import net.unfamily.iskautils.item.ModItems;
import net.unfamily.iskautils.network.packet.NullifierRangeC2SPacket;
import net.unfamily.iskautils.network.packet.NullifierRedstoneModeC2SPacket;
import net.unfamily.iskautils.network.packet.NullifierShowAreaC2SPacket;
import net.unfamily.iskautils.network.packet.NullifierTargetModeC2SPacket;
import net.unfamily.iskautils.block.entity.INullifierBE;
import net.unfamily.iskautils.block.entity.NullifierTargetMode;
import net.unfamily.iskautils.util.MachineTargetType;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class NullifierScreen extends AbstractContainerScreen<NullifierMenu> {

    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(
            IskaUtils.MOD_ID, "textures/gui/backgrounds/nullifier.png");
    private static final ResourceLocation REDSTONE_GUI = ResourceLocation.fromNamespaceAndPath(
            IskaUtils.MOD_ID, "textures/gui/redstone_gui.png");
    private static final ResourceLocation SINGLE_SLOT_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            IskaUtils.MOD_ID, "textures/gui/single_slot.png");

    private static final ItemStack GHOST_RANGE_MODULE = new ItemStack(ModItems.RANGE_MODULE.get());

    private static final int GUI_WIDTH = NullifierMenu.GUI_WIDTH;
    private static final int GUI_HEIGHT = NullifierMenu.GUI_HEIGHT;
    private static final int TEXTURE_WIDTH = NullifierMenu.TEXTURE_WIDTH;
    private static final int TEXTURE_HEIGHT = NullifierMenu.TEXTURE_HEIGHT;

    private static final int TITLE_COLOR = 0x404040;
    private static final int BTN = 16;
    private static final int CLOSE_BUTTON_SIZE = 12;
    private static final int CLOSE_BUTTON_X = GUI_WIDTH - CLOSE_BUTTON_SIZE - 5;
    private static final int CLOSE_BUTTON_Y = 5;

    private static final int REDSTONE_BTN_X = 59;
    private static final int TARGET_BTN_X = 101;
    private static final int SLOT_SIDE_BTN_Y = NullifierMenu.MODULE_SLOT_Y;

    private static final int ROW_BTN_GAP = 2;
    private static final int RANGE_ROW_Y = NullifierMenu.PLAYER_INV_Y - BTN - 2;
    private static final int RANGE_BTN_X = 8;
    private static final int SHOW_BTN_W = 40;
    private static final int SHOW_BTN_X = GUI_WIDTH - 8 - SHOW_BTN_W;
    private static final int RANGE_INNER_X = RANGE_BTN_X;
    private static final int RANGE_INNER_WIDTH = SHOW_BTN_X - RANGE_INNER_X - ROW_BTN_GAP;

    private ItemIconButton redstoneModeButton;
    private ItemIconButton targetModeButton;
    private Button rangeMinusButton;
    private Button rangePlusButton;
    private Button showAreaButton;
    private Button closeButton;
    private boolean showingArea;

    public NullifierScreen(NullifierMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
        this.inventoryLabelY = 10000;
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;

        closeButton = Button.builder(Component.literal("\u2715"), b -> {
            if (minecraft != null && minecraft.player != null) {
                minecraft.player.closeContainer();
            }
        }).bounds(leftPos + CLOSE_BUTTON_X, topPos + CLOSE_BUTTON_Y, CLOSE_BUTTON_SIZE, CLOSE_BUTTON_SIZE).build();
        addRenderableWidget(closeButton);

        redstoneModeButton = addRenderableWidget(new ItemIconButton(
                leftPos + REDSTONE_BTN_X,
                topPos + SLOT_SIDE_BTN_Y,
                BTN,
                b -> cycleRedstoneMode(false),
                this::nullifierRedstoneIcon,
                this::nullifierRedstoneOverlay,
                Component.empty()));

        targetModeButton = addRenderableWidget(new ItemIconButton(
                leftPos + TARGET_BTN_X,
                topPos + SLOT_SIDE_BTN_Y,
                BTN,
                b -> cycleTargetMode(false),
                this::nullifierTargetIcon,
                () -> null,
                Component.empty()));
        updateTargetModeButtonState();

        rangeMinusButton = addRenderableWidget(Button.builder(Component.literal("-"), b -> sendRange(-rangeStep()))
                .bounds(leftPos + RANGE_INNER_X, topPos + RANGE_ROW_Y, BTN, BTN)
                .tooltip(Tooltip.create(Component.translatable("gui.iska_utils.nullifier.tooltip.range_minus")))
                .build());
        rangePlusButton = addRenderableWidget(Button.builder(Component.literal("+"), b -> sendRange(rangeStep()))
                .bounds(leftPos + SHOW_BTN_X - BTN - ROW_BTN_GAP, topPos + RANGE_ROW_Y, BTN, BTN)
                .tooltip(Tooltip.create(Component.translatable("gui.iska_utils.nullifier.tooltip.range_plus")))
                .build());

        showingArea = menu.isShowAreaEnabled();
        showAreaButton = addRenderableWidget(Button.builder(showAreaLabel(), b -> toggleArea())
                .bounds(leftPos + SHOW_BTN_X, topPos + RANGE_ROW_Y, SHOW_BTN_W, BTN)
                .tooltip(Tooltip.create(Component.translatable(
                        showingArea
                                ? "gui.iska_utils.nullifier.tooltip.hide_area"
                                : "gui.iska_utils.nullifier.tooltip.show_area")))
                .build());
    }

    @Override
    public void containerTick() {
        super.containerTick();
        boolean nowShowing = menu.isShowAreaEnabled();
        if (nowShowing != showingArea) {
            showingArea = nowShowing;
            if (showAreaButton != null) {
                showAreaButton.setMessage(showAreaLabel());
                showAreaButton.setTooltip(Tooltip.create(Component.translatable(
                        showingArea
                                ? "gui.iska_utils.nullifier.tooltip.hide_area"
                                : "gui.iska_utils.nullifier.tooltip.show_area")));
            }
            if (!showingArea) {
                AreaBorderRenderer.getInstance().clearArea(areaKey());
            }
        }
        if (showingArea) {
            refreshAreaPreview();
        }
        if (redstoneModeButton != null) {
            redstoneModeButton.setTooltip(null);
        }
        if (targetModeButton != null) {
            updateTargetModeButtonState();
            targetModeButton.setTooltip(Tooltip.create(nullifierTargetTooltip(menu.getTargetModeId())));
        }
    }

    private void updateTargetModeButtonState() {
        if (targetModeButton == null) {
            return;
        }
        INullifierBE.NullifierType type = INullifierBE.NullifierType.fromId(menu.getTypeId());
        targetModeButton.active = !type.locksTargetToMobsOnly();
    }

    @Override
    public void removed() {
        super.removed();
        // Keep the area border after closing the GUI while Show is enabled (Fan-style persistence).
    }

    /** Label text for the range row, drawn as a plain string between the - and + buttons. */
    private Component rangeButtonLabel() {
        return Component.translatable(
                "gui.iska_utils.nullifier.range",
                menu.getRange() + " / " + menu.getMaxRange());
    }

    /** Step for the range +/- buttons: Shift+click = clamp to max/min, Ctrl/Alt = step 10, plain = 1. */
    private int rangeStep() {
        if (isShiftDownNow()) {
            return Integer.MAX_VALUE; // Sentinel: server clamps current + delta to max/min bounds.
        }
        return isCtrlOrAltDownNow() ? 10 : 1;
    }

    /** True if the mouse is over the center range label area (between the - and + buttons). */
    private boolean isOverRangeLabel(double mouseX, double mouseY) {
        int labelX = leftPos + RANGE_INNER_X + BTN + ROW_BTN_GAP;
        int labelY = topPos + RANGE_ROW_Y;
        int labelW = RANGE_INNER_WIDTH - (BTN + ROW_BTN_GAP) * 2;
        return mouseX >= labelX && mouseX < labelX + labelW
                && mouseY >= labelY && mouseY < labelY + BTN;
    }

    private boolean isShiftDownNow() {
        if (minecraft == null) {
            return false;
        }
        long window = minecraft.getWindow().getWindow();
        return InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_SHIFT)
                || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_SHIFT);
    }

    private boolean isCtrlOrAltDownNow() {
        if (minecraft == null) {
            return false;
        }
        long window = minecraft.getWindow().getWindow();
        return InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_CONTROL)
                || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_CONTROL)
                || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_LEFT_ALT)
                || InputConstants.isKeyDown(window, GLFW.GLFW_KEY_RIGHT_ALT);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Range +/- buttons: left click = +, right click = - (Shift = max/min, Ctrl/Alt = 10).
        if (rangePlusButton != null && rangePlusButton.isMouseOver(mouseX, mouseY)) {
            if (button == 0) {
                sendRange(rangeStep());
                return true;
            }
            if (button == 1) {
                sendRange(-rangeStep());
                return true;
            }
        }
        if (rangeMinusButton != null && rangeMinusButton.isMouseOver(mouseX, mouseY)) {
            if (button == 0) {
                sendRange(-rangeStep());
                return true;
            }
            if (button == 1) {
                sendRange(rangeStep());
                return true;
            }
        }
        // Center range label: left = +1 (or modifier step), right = -1.
        if (isOverRangeLabel(mouseX, mouseY)) {
            boolean shift = isShiftDownNow();
            boolean step10 = !shift && isCtrlOrAltDownNow();
            int range = menu.getRange();
            int max = menu.getMaxRange();
            if (button == 0) {
                sendRange(shift ? (max - range) : (step10 ? 10 : 1));
                return true;
            }
            if (button == 1) {
                sendRange(shift ? (1 - range) : (step10 ? -10 : -1));
                return true;
            }
        }
        if (button == 1 && redstoneModeButton != null && redstoneModeButton.isMouseOver(mouseX, mouseY)) {
            cycleRedstoneMode(true);
            return true;
        }
        if (targetModeButton != null && targetModeButton.active && targetModeButton.isMouseOver(mouseX, mouseY)) {
            if (button == 0) {
                cycleTargetMode(false);
                return true;
            }
            if (button == 1) {
                cycleTargetMode(true);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void sendRange(int delta) {
        if (delta == 0) {
            return;
        }
        // Shift+click on +/- uses Integer.MAX_VALUE sentinel: clamp to max (or min) server-side.
        PacketDistributor.sendToServer(new NullifierRangeC2SPacket(menu.getSyncedBlockPos(), delta));
    }

    private void cycleRedstoneMode(boolean backward) {
        int next = backward ? cycleModeBackward(menu.getRedstoneModeGui()) : cycleModeForward(menu.getRedstoneModeGui());
        PacketDistributor.sendToServer(new NullifierRedstoneModeC2SPacket(menu.getSyncedBlockPos(), next));
        if (backward && minecraft != null) {
            minecraft.getSoundManager().play(
                    net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                            net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    private static int cycleModeForward(int mode) {
        return switch (mode) {
            case 0 -> 2;
            case 2 -> 3;
            case 3 -> 1;
            default -> 0;
        };
    }

    private static int cycleModeBackward(int mode) {
        return switch (mode) {
            case 0 -> 1;
            case 1 -> 3;
            case 3 -> 2;
            default -> 0;
        };
    }

    private void cycleTargetMode(boolean backward) {
        INullifierBE.NullifierType type = INullifierBE.NullifierType.fromId(menu.getTypeId());
        if (type.locksTargetToMobsOnly()) {
            return;
        }
        NullifierTargetMode current = NullifierTargetMode.fromId(menu.getTargetModeId());
        NullifierTargetMode next = backward
                ? cycleTargetBackward(current)
                : cycleTargetForward(current);
        PacketDistributor.sendToServer(new NullifierTargetModeC2SPacket(menu.getSyncedBlockPos(), next.getId()));
    }

    /** Reaper-style: Only mobs → Both → Only players (no Disabled). */
    private static NullifierTargetMode cycleTargetForward(NullifierTargetMode mode) {
        return switch (mode) {
            case ONLY_MOBS, DISABLED -> NullifierTargetMode.MOBS_AND_PLAYERS;
            case MOBS_AND_PLAYERS -> NullifierTargetMode.ONLY_PLAYERS;
            case ONLY_PLAYERS -> NullifierTargetMode.ONLY_MOBS;
        };
    }

    private static NullifierTargetMode cycleTargetBackward(NullifierTargetMode mode) {
        return switch (mode) {
            case ONLY_MOBS, DISABLED -> NullifierTargetMode.ONLY_PLAYERS;
            case ONLY_PLAYERS -> NullifierTargetMode.MOBS_AND_PLAYERS;
            case MOBS_AND_PLAYERS -> NullifierTargetMode.ONLY_MOBS;
        };
    }

    private ItemStack nullifierTargetIcon() {
        return MachineGuiButtons.targetTypeIcon(toMachineTargetTypeId(menu.getTargetModeId()));
    }

    private static Component nullifierTargetTooltip(int modeId) {
        MachineTargetType targetType = MachineTargetType.fromId(toMachineTargetTypeId(modeId));
        return Component.translatable("gui.iska_utils.mob_reaper.target_type." + targetType.getName());
    }

    private static int toMachineTargetTypeId(int nullifierModeId) {
        return switch (NullifierTargetMode.fromId(nullifierModeId)) {
            case ONLY_PLAYERS -> MachineTargetType.PLAYERS_ONLY.getId();
            case MOBS_AND_PLAYERS -> MachineTargetType.MOBS_AND_PLAYERS.getId();
            default -> MachineTargetType.MOBS_ONLY.getId();
        };
    }

    private void toggleArea() {
        boolean enabling = !menu.isShowAreaEnabled();
        showingArea = enabling;
        if (showAreaButton != null) {
            showAreaButton.setMessage(showAreaLabel());
        }
        PacketDistributor.sendToServer(new NullifierShowAreaC2SPacket(menu.getSyncedBlockPos(), enabling));
        if (enabling) {
            refreshAreaPreview();
        } else {
            AreaBorderRenderer.getInstance().clearArea(areaKey());
        }
        if (showAreaButton != null) {
            showAreaButton.setTooltip(Tooltip.create(Component.translatable(
                    enabling
                            ? "gui.iska_utils.nullifier.tooltip.hide_area"
                            : "gui.iska_utils.nullifier.tooltip.show_area")));
        }
    }

    private void refreshAreaPreview() {
        BlockPos synced = menu.getSyncedBlockPos();
        if (synced.equals(BlockPos.ZERO)) {
            return;
        }
        BlockPos center = synced.offset(menu.getAreaOffsetX(), 0, 0);
        int r = menu.getRange();
        AreaBorderRenderer.getInstance().showArea(
                areaKey(),
                center.offset(-r, -r, -r),
                center.offset(r, r, r),
                AreaBorderRenderer.DEFAULT_MACHINE_COLOR,
                0);
    }

    private Component showAreaLabel() {
        return showingArea
                ? Component.translatable("gui.iska_utils.generic.hide")
                : Component.translatable("gui.iska_utils.generic.show");
    }

    private Object areaKey() {
        return "nullifier_area_" + menu.getSyncedBlockPos().toShortString();
    }

    /** GUI mode: 0=Ignore redstone (gunpowder), 1=Disabled, 2=Low, 3=High */
    private ItemStack nullifierRedstoneIcon() {
        return switch (menu.getRedstoneModeGui()) {
            case 0 -> new ItemStack(Items.GUNPOWDER);
            case 1 -> new ItemStack(Items.BARRIER);
            case 2 -> new ItemStack(Items.REDSTONE);
            case 3 -> ItemStack.EMPTY;
            default -> new ItemStack(Items.GUNPOWDER);
        };
    }

    private ResourceLocation nullifierRedstoneOverlay() {
        return menu.getRedstoneModeGui() == 3 ? REDSTONE_GUI : null;
    }

    private static List<Component> nullifierRedstoneTooltip(int mode) {
        int shown = switch (mode) {
            case 0 -> 0; // Ignore
            case 1 -> 4; // Disabled
            case 2 -> 1; // Low
            case 3 -> 2; // High (redstone_gui.png overlay)
            default -> 0;
        };
        return MachineGuiButtons.redstoneTooltipLines(shown, true);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        GuiSlotLock.renderIfLocked(graphics, leftPos, topPos, menu.getSlot(NullifierMenu.MODULE_SLOT_INDEX));
        renderButtonTooltips(graphics, mouseX, mouseY);
        this.renderTooltip(graphics, mouseX, mouseY);
        renderModuleGhostTooltip(graphics, mouseX, mouseY);
    }

    /** Custom AI-style tooltip for the redstone button (with cycle hints). */
    private void renderButtonTooltips(GuiGraphics graphics, int mouseX, int mouseY) {
        if (redstoneModeButton != null && redstoneModeButton.isMouseOver(mouseX, mouseY)) {
            MachineGuiButtons.renderTooltipLines(
                    graphics, font, mouseX, mouseY,
                    MachineGuiButtons.withCycleHintLines(nullifierRedstoneTooltip(menu.getRedstoneModeGui())));
        }
        // Range button tooltip comes from the widget's own Tooltip (set in init); no custom draw here.
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.blit(
                BACKGROUND,
                leftPos,
                topPos,
                0,
                0,
                imageWidth,
                imageHeight,
                TEXTURE_WIDTH,
                TEXTURE_HEIGHT);
        graphics.blit(
                SINGLE_SLOT_TEXTURE,
                leftPos + NullifierMenu.MODULE_SLOT_FRAME_X,
                topPos + NullifierMenu.MODULE_SLOT_FRAME_Y,
                0,
                0,
                18,
                18,
                18,
                18);
        renderModuleGhost(graphics);
    }

    private void renderModuleGhost(GuiGraphics graphics) {
        Slot slot = menu.getSlot(NullifierMenu.MODULE_SLOT_INDEX);
        GuiGhostItem.render(graphics, leftPos, topPos, slot, GHOST_RANGE_MODULE);
    }

    private void renderModuleGhostTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        Slot moduleSlot = menu.getSlot(NullifierMenu.MODULE_SLOT_INDEX);
        if (!isMouseOverSlot(moduleSlot, mouseX, mouseY)) {
            return;
        }
        if (GuiSlotLock.isLocked(moduleSlot)) {
            graphics.renderTooltip(font, GuiSlotLock.lockedTooltip(), mouseX, mouseY);
            return;
        }
        if (!moduleSlot.getItem().isEmpty()) {
            return;
        }
        graphics.renderTooltip(
                font,
                getTooltipFromContainerItem(GHOST_RANGE_MODULE),
                GHOST_RANGE_MODULE.getTooltipImage(),
                mouseX,
                mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        String titleKey = switch (menu.getTypeId()) {
            case 1 -> "gui.iska_utils.wander_nullifier.title";
            case 2 -> "gui.iska_utils.soul_nullifier.title";
            case 3 -> "gui.iska_utils.flight_nullifier.title";
            case 4 -> "gui.iska_utils.climbing_nullifier.title";
            case 5 -> "gui.iska_utils.phantom_nullifier.title";
            default -> "gui.iska_utils.ender_nullifier.title";
        };
        Component title = Component.translatable(titleKey);
        graphics.drawString(font, title, (imageWidth - font.width(title)) / 2, 8, TITLE_COLOR, false);

        // Center range label drawn as a plain string between the - and + buttons (no widget).
        Component rangeLabel = rangeButtonLabel();
        int rangeRowY = RANGE_ROW_Y + (BTN - font.lineHeight) / 2 + 1;
        int rangeLabelX = RANGE_INNER_X + BTN + ROW_BTN_GAP
                + (RANGE_INNER_WIDTH - (BTN + ROW_BTN_GAP) * 2 - font.width(rangeLabel)) / 2;
        graphics.drawString(font, rangeLabel, rangeLabelX, rangeRowY, TITLE_COLOR, false);
    }

    private boolean isMouseOverSlot(Slot slot, int mouseX, int mouseY) {
        return isHovering(slot.x, slot.y, 16, 16, mouseX, mouseY);
    }
}
