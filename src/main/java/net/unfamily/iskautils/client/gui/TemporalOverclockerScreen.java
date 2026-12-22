package net.unfamily.iskautils.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import net.neoforged.neoforge.network.PacketDistributor;
import net.unfamily.iskautils.Config;
import net.unfamily.iskautils.client.TemporalOverclockerAreaPreview;
import net.unfamily.iskautils.item.ModItems;
import net.unfamily.iskautils.network.packet.TemporalOverclockerShowAreaC2SPacket;
import net.minecraft.core.BlockPos;

/**
 * Screen per la GUI del Temporal Overclocker
 */
public class TemporalOverclockerScreen extends AbstractContainerScreen<TemporalOverclockerMenu> {
    
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath("iska_utils", "textures/gui/backgrounds/temporal_overclocker.png");
    private static final ResourceLocation ENERGY_BAR = ResourceLocation.fromNamespaceAndPath("iska_utils", "textures/gui/energy_bar.png");
    private static final ResourceLocation ENTRY_TEXTURE = ResourceLocation.fromNamespaceAndPath("iska_utils", "textures/gui/entry_wide.png");
    private static final ResourceLocation SINGLE_SLOT_TEXTURE = ResourceLocation.fromNamespaceAndPath("iska_utils", "textures/gui/single_slot.png");
    
    // GUI dimensions (based on temporal_overclocker.png: 200x260)
    private static final int GUI_WIDTH = TemporalOverclockerMenu.GUI_WIDTH;
    private static final int GUI_HEIGHT = TemporalOverclockerMenu.GUI_HEIGHT;
    
    // Energy bar dimensions
    private static final int ENERGY_BAR_WIDTH = 8;
    private static final int ENERGY_BAR_HEIGHT = TemporalOverclockerMenu.ENERGY_BAR_HEIGHT;
    
    // Entry dimensions (entry_wide is 140x24)
    private static final int ENTRY_WIDTH = 140;
    private static final int ENTRY_HEIGHT = 24; // entry_wide is 24px high
    private static final int ENTRIES_START_X = (GUI_WIDTH - ENTRY_WIDTH) / 2; // Centered: (200-140)/2 = 30
    private static final int ENTRIES_START_Y = TemporalOverclockerMenu.LINKED_ENTRIES_START_Y;
    // Calculate max entries: GUI_HEIGHT (200) - ENTRIES_START_Y (30) - button height (20) - spacing (5) - bottom margin (5) = 140px
    // With entry height 24px: 140 / 24 = 5.83, so max 5 entries
    private static final int VISIBLE_ENTRIES = 5;
    
    // Scrollbar constants
    private static final int SCROLLBAR_WIDTH = GuiScroller.SCROLLER_WIDTH;
    private static final int SCROLLER_HEIGHT = GuiScroller.SCROLLER_HEIGHT;
    private static final int SCROLL_ARROW_SIZE = GuiScroller.SCROLL_ARROW_SIZE;
    private static final int SCROLLBAR_X = ENTRIES_START_X + ENTRY_WIDTH + 4; // 4 pixel margin
    private static final int BUTTON_UP_Y = ENTRIES_START_Y;
    private static final int BUTTON_DOWN_Y = GuiScroller.buttonDownY(BUTTON_UP_Y, VISIBLE_ENTRIES, ENTRY_HEIGHT);
    private static final int SCROLLBAR_Y = GuiScroller.trackY(BUTTON_UP_Y);
    private static final int SCROLLBAR_HEIGHT = GuiScroller.trackHeight(BUTTON_UP_Y, BUTTON_DOWN_Y);
    
    // Close button
    private Button closeButton;
    private Button scrollUpButton;
    private Button scrollDownButton;
    private static final int CLOSE_BUTTON_Y = 5;
    private static final int CLOSE_BUTTON_SIZE = 12;
    private static final int CLOSE_BUTTON_X = GUI_WIDTH - CLOSE_BUTTON_SIZE - 5;
    
    // Custom redstone / persistent mode buttons (positions derived from imageHeight)
    private static final int REDSTONE_BUTTON_SIZE = TemporalOverclockerMenu.SIDE_BUTTON_SIZE;
    private static final int PERSISTENT_BUTTON_SIZE = TemporalOverclockerMenu.SIDE_BUTTON_SIZE;
    
    private ItemIconButton redstoneModeButton;
    private ItemIconButton persistentModeButton;

    // Acceleration factor buttons (vanilla buttons, -/+ pair)
    private Button accelerationMinusButton;
    private Button accelerationPlusButton;
    private Button previewButton;
    private boolean showingArea;
    
    // Entry buttons (vanilla buttons for each visible entry)
    private final java.util.List<Button> highlightButtons = new java.util.ArrayList<>();
    private final java.util.List<Button> removeButtons = new java.util.ArrayList<>();
    
    // Scrolling variables
    private int scrollOffset = 0;
    private java.util.List<BlockPos> linkedBlocks = new java.util.ArrayList<>();
    private boolean isDraggingHandle = false;
    private int dragStartY = 0;
    private int dragStartScrollOffset = 0;
    
    // Cache per evitare il lampeggiamento dei tooltip
    private int lastScrollOffset = -1;
    private int lastLinkedBlocksSize = -1;
    
    public TemporalOverclockerScreen(TemporalOverclockerMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        
        this.imageWidth = GUI_WIDTH;
        this.imageHeight = GUI_HEIGHT;
        this.inventoryLabelY = 10000;
    }
    
    @Override
    protected void init() {
        super.init();
        
        // Center the GUI on screen
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;
        
        // Close button - top right
        closeButton = Button.builder(Component.literal("✕"), 
                                    button -> {
                                        playButtonSound();
                                        this.onClose();
                                    })
                           .bounds(this.leftPos + CLOSE_BUTTON_X, this.topPos + CLOSE_BUTTON_Y, 
                                  CLOSE_BUTTON_SIZE, CLOSE_BUTTON_SIZE)
                           .build();
        addRenderableWidget(closeButton);
        
        // Acceleration row: [-] "X%" [+] across the full entry width (140px)
        int accelerationButtonY = TemporalOverclockerMenu.ACCELERATION_BUTTON_Y;
        int accelerationButtonHeight = TemporalOverclockerMenu.ACCELERATION_BUTTON_HEIGHT;
        int accelerationBtnW = 14;
        int rowStartX = ENTRIES_START_X;
        int rowEndX = ENTRIES_START_X + ENTRY_WIDTH;

        this.accelerationMinusButton = Button.builder(
            Component.literal("-"),
            button -> {
                // Click handling in mouseClicked (modifiers + right/middle click)
            }
        ).bounds(
            this.leftPos + rowStartX,
            this.topPos + accelerationButtonY,
            accelerationBtnW,
            accelerationButtonHeight
        ).build();
        this.addRenderableWidget(this.accelerationMinusButton);

        this.accelerationPlusButton = Button.builder(
            Component.literal("+"),
            button -> {
                // Click handling in mouseClicked (modifiers + right/middle click)
            }
        ).bounds(
            this.leftPos + rowEndX - accelerationBtnW,
            this.topPos + accelerationButtonY,
            accelerationBtnW,
            accelerationButtonHeight
        ).build();
        this.addRenderableWidget(this.accelerationPlusButton);

        showingArea = menu.isShowAreaEnabled();
        this.previewButton = Button.builder(previewAreaLabel(), b -> toggleAreaPreview())
                .bounds(
                        this.leftPos + TemporalOverclockerMenu.PREVIEW_BUTTON_X,
                        this.topPos + TemporalOverclockerMenu.PREVIEW_BUTTON_Y,
                        TemporalOverclockerMenu.PREVIEW_BUTTON_WIDTH,
                        TemporalOverclockerMenu.PREVIEW_BUTTON_HEIGHT)
                .tooltip(Tooltip.create(Component.translatable(
                        showingArea
                                ? "gui.iska_utils.temporal_overclocker.tooltip.hide_area"
                                : "gui.iska_utils.temporal_overclocker.tooltip.preview_area")))
                .build();
        this.addRenderableWidget(this.previewButton);
        if (showingArea) {
            BlockPos synced = menu.getSyncedBlockPos();
            if (!synced.equals(BlockPos.ZERO)) {
                TemporalOverclockerAreaPreview.setActive(synced, true);
                TemporalOverclockerAreaPreview.refresh(synced);
            }
        }

        redstoneModeButton = addRenderableWidget(MachineGuiButtons.redstoneIconButton(
                sideButtonsScreenX(),
                redstoneButtonScreenY(),
                b -> onRedstoneModePressed(false),
                menu::getRedstoneMode,
                false));
        persistentModeButton = addRenderableWidget(new ItemIconButton(
                sideButtonsScreenX(),
                persistentButtonScreenY(),
                PERSISTENT_BUTTON_SIZE,
                b -> onPersistentModePressed(),
                () -> MachineGuiButtons.persistentModeIcon(menu.isPersistentMode()),
                Component.empty()));

        scrollUpButton = addRenderableWidget(GuiScroller.createUpButton(
                leftPos + SCROLLBAR_X, topPos + BUTTON_UP_Y, this::scrollUp));
        scrollDownButton = addRenderableWidget(GuiScroller.createDownButton(
                leftPos + SCROLLBAR_X, topPos + BUTTON_DOWN_Y, this::scrollDown));
        updateScrollArrowState();
    }

    private void updateScrollArrowState() {
        GuiScroller.setArrowActive(scrollUpButton, scrollDownButton, linkedBlocks.size() > VISIBLE_ENTRIES);
    }
    
    @Override
    public void containerTick() {
        super.containerTick();
        
        // Update cached linked blocks from server (like DeepDrawerExtractor does with filters)
        menu.updateCachedLinkedBlocks();
        
        // Get cached data for linked blocks
        java.util.List<BlockPos> cachedLinkedBlocks = menu.getCachedLinkedBlocks();
        
        // Update linked blocks list
        this.linkedBlocks = new java.util.ArrayList<>(cachedLinkedBlocks);
        
        // Ensure scrollOffset is valid
        if (linkedBlocks.size() > VISIBLE_ENTRIES) {
            scrollOffset = Math.max(0, Math.min(scrollOffset, linkedBlocks.size() - VISIBLE_ENTRIES));
        } else {
            scrollOffset = 0;
        }
        updateScrollArrowState();
        
        // Overclock label color is computed per-frame in renderLabels (no cached button text).

        boolean nowShowing = menu.isShowAreaEnabled();
        if (nowShowing != showingArea) {
            showingArea = nowShowing;
            if (previewButton != null) {
                previewButton.setMessage(previewAreaLabel());
                previewButton.setTooltip(Tooltip.create(Component.translatable(
                        showingArea
                                ? "gui.iska_utils.temporal_overclocker.tooltip.hide_area"
                                : "gui.iska_utils.temporal_overclocker.tooltip.preview_area")));
            }
            if (!showingArea) {
                TemporalOverclockerAreaPreview.setActive(menu.getSyncedBlockPos(), false);
            } else {
                BlockPos pos = menu.getSyncedBlockPos();
                TemporalOverclockerAreaPreview.setActive(pos, true);
                TemporalOverclockerAreaPreview.refresh(pos);
            }
        }
        
        // Update entry buttons SOLO se necessario (evita lampeggiamento tooltip)
        if (scrollOffset != lastScrollOffset || linkedBlocks.size() != lastLinkedBlocksSize) {
            updateEntryButtons();
            lastScrollOffset = scrollOffset;
            lastLinkedBlocksSize = linkedBlocks.size();
            if (showingArea) {
                refreshAreaPreview();
            }
        }
    }
    
    /**
     * Updates entry buttons (highlight and remove) for visible entries
     */
    private void updateEntryButtons() {
        // Remove all existing buttons
        highlightButtons.forEach(this::removeWidget);
        removeButtons.forEach(this::removeWidget);
        highlightButtons.clear();
        removeButtons.clear();
        
        // Create buttons for each visible entry
        int buttonSize = 12;
        int buttonSpacing = 2;
        
        for (int i = 0; i < VISIBLE_ENTRIES; i++) {
            int entryIndex = scrollOffset + i;
            if (entryIndex >= linkedBlocks.size()) continue;
            
            int entryX = this.leftPos + ENTRIES_START_X;
            int entryY = this.topPos + ENTRIES_START_Y + i * ENTRY_HEIGHT;
            int buttonY = entryY + (ENTRY_HEIGHT - buttonSize) / 2;
            
            BlockPos linkedPos = linkedBlocks.get(entryIndex);
            
            // Button margin from right edge
            int buttonMargin = 3; // 3 pixels from right edge
            
            // Highlight button (circle with dot)
            int highlightButtonX = entryX + ENTRY_WIDTH - buttonMargin - buttonSize - buttonSize - buttonSpacing;
            Button highlightButton = Button.builder(Component.literal("◎"), 
                button -> {
                    net.unfamily.iskautils.network.ModMessages.sendTemporalOverclockerHighlightBlockPacket(linkedPos);
                    playButtonSound();
                })
                .bounds(highlightButtonX, buttonY, buttonSize, buttonSize)
                .tooltip(net.minecraft.client.gui.components.Tooltip.create(
                    Component.translatable("gui.iska_utils.temporal_overclocker.show")))
                .build();
            highlightButtons.add(highlightButton);
            this.addRenderableWidget(highlightButton);
            
            // Remove button (X)
            int removeButtonX = entryX + ENTRY_WIDTH - buttonMargin - buttonSize;
            Button removeButton = Button.builder(Component.literal("✕"), 
                button -> {
                    net.unfamily.iskautils.network.ModMessages.sendTemporalOverclockerRemoveLinkPacket(
                        this.menu.getSyncedBlockPos(), linkedPos);
                    playButtonSound();
                })
                .bounds(removeButtonX, buttonY, buttonSize, buttonSize)
                .tooltip(net.minecraft.client.gui.components.Tooltip.create(
                    Component.translatable("gui.iska_utils.temporal_overclocker.disconnect")))
                .build();
            removeButtons.add(removeButton);
            this.addRenderableWidget(removeButton);
        }
    }
    
    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        // Draw the background texture
        guiGraphics.blit(BACKGROUND, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, GUI_WIDTH, GUI_HEIGHT);
        
        // Draw the energy bar
        renderEnergyBar(guiGraphics);
        
        // Draw entries (always draw backgrounds, content only if blocks are linked)
        renderEntries(guiGraphics, mouseX, mouseY);
        
        // Draw scrollbar (only if there are more entries than visible)
        if (linkedBlocks.size() > VISIBLE_ENTRIES) {
            renderScrollbar(guiGraphics, mouseX, mouseY);
        }
        renderMachineSlots(guiGraphics);
    }

    private void renderMachineSlots(GuiGraphics guiGraphics) {
        renderSlotBackground(guiGraphics, TemporalOverclockerMenu.UPGRADE_SLOT_X, TemporalOverclockerMenu.ENTROPY_ROW_Y);
        renderSlotBackground(guiGraphics, TemporalOverclockerMenu.FUEL_SLOT_X, TemporalOverclockerMenu.ENTROPY_ROW_Y);
    }

    private static ItemStack machineSlotGhost(Slot slot) {
        if (slot.index == TemporalOverclockerMenu.UPGRADE_SLOT_INDEX) {
            return new ItemStack(ModItems.ENTROPIC_CLOCK.get());
        }
        if (slot.index == TemporalOverclockerMenu.FUEL_SLOT_INDEX) {
            return new ItemStack(ModItems.DROP_OF_ENTROPY.get());
        }
        return ItemStack.EMPTY;
    }

    private void renderMachineSlotItem(GuiGraphics guiGraphics, int x, int y, ItemStack stack, @Nullable String itemCount) {
        int seed = x + y * this.imageWidth;
        guiGraphics.renderItem(stack, x, y, seed);
        guiGraphics.renderItemDecorations(this.font, stack, x, y, itemCount);
    }

    private void renderMachineSlotGhost(GuiGraphics guiGraphics, int x, int y, ItemStack stack) {
        GhostItemRenderer.render(guiGraphics, stack, x, y, GuiGhostItem.DEFAULT_ARGB);
    }

    private void renderSlotBackground(GuiGraphics guiGraphics, int slotX, int slotY) {
        guiGraphics.blit(
                SINGLE_SLOT_TEXTURE,
                this.leftPos + slotX,
                this.topPos + slotY,
                0,
                0,
                18,
                18,
                18,
                18);
    }

    private static boolean isMachineSlot(Slot slot) {
        return slot.index == TemporalOverclockerMenu.UPGRADE_SLOT_INDEX
                || slot.index == TemporalOverclockerMenu.FUEL_SLOT_INDEX;
    }

    @Override
    protected void renderSlotContents(GuiGraphics guiGraphics, ItemStack itemStack, Slot slot, @Nullable String itemCount) {
        if (!isMachineSlot(slot)) {
            super.renderSlotContents(guiGraphics, itemStack, slot, itemCount);
            return;
        }
        int x = TemporalOverclockerMenu.machineSlotItemX(slot.x);
        int y = TemporalOverclockerMenu.machineSlotItemY(slot.y);
        if (itemStack.isEmpty()) {
            ItemStack ghost = machineSlotGhost(slot);
            if (!ghost.isEmpty()) {
                renderMachineSlotGhost(guiGraphics, x, y, ghost);
            }
            return;
        }
        renderMachineSlotItem(guiGraphics, x, y, itemStack, itemCount);
    }

    @Override
    protected void renderSlotHighlight(GuiGraphics guiGraphics, Slot slot, int mouseX, int mouseY, float partialTick) {
        if (isMachineSlot(slot)) {
            AbstractContainerScreen.renderSlotHighlight(
                    guiGraphics,
                    TemporalOverclockerMenu.machineSlotItemX(slot.x),
                    TemporalOverclockerMenu.machineSlotItemY(slot.y),
                    0,
                    getSlotColor(slot.index));
            return;
        }
        super.renderSlotHighlight(guiGraphics, slot, mouseX, mouseY, partialTick);
    }

    private int sideButtonsScreenX() {
        return this.leftPos + TemporalOverclockerMenu.sideButtonsX(ENTRIES_START_X, ENTRY_WIDTH);
    }

    private int energyBarScreenY() {
        return this.topPos + TemporalOverclockerMenu.energyBarY();
    }

    private int sideButtonsStartScreenY() {
        return this.topPos + TemporalOverclockerMenu.sideButtonsStartY();
    }

    private int redstoneButtonScreenY() {
        return sideButtonsStartScreenY();
    }

    private int persistentButtonScreenY() {
        return sideButtonsStartScreenY() + REDSTONE_BUTTON_SIZE + TemporalOverclockerMenu.SIDE_BUTTONS_GAP;
    }
    
    private void renderEnergyBar(GuiGraphics guiGraphics) {
        int energyBarX = this.leftPos + TemporalOverclockerMenu.energyBarX(ENTRIES_START_X, ENERGY_BAR_WIDTH);
        int energyBarY = energyBarScreenY();
        
        // Always draw empty energy bar background
        guiGraphics.blit(ENERGY_BAR, energyBarX, energyBarY, 
                       8, 0, // Source: right half starts at x=8 (empty part)
                       ENERGY_BAR_WIDTH, ENERGY_BAR_HEIGHT, 
                       16, 32); // Total texture size: 16x32
        
        // Calculate energy fill percentage
        int energy = this.menu.getEnergyStored();
        int maxEnergy = this.menu.getMaxEnergyStored();
        
        if (energy > 0 && maxEnergy > 0) {
            int energyHeight = (energy * ENERGY_BAR_HEIGHT) / maxEnergy;
            int energyY = energyBarY + (ENERGY_BAR_HEIGHT - energyHeight);
            
            // Draw filled energy bar
            guiGraphics.blit(ENERGY_BAR, energyBarX, energyY,
                           0, ENERGY_BAR_HEIGHT - energyHeight, // Source: left half (charged part), from bottom
                           ENERGY_BAR_WIDTH, energyHeight,
                           16, 32); // Total texture size: 16x32
        }
    }
    
    /**
     * Renders linked block entries
     */
    private void renderEntries(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Always draw entry backgrounds for visible entries
        for (int i = 0; i < VISIBLE_ENTRIES; i++) {
            int entryIndex = scrollOffset + i;
            int entryX = this.leftPos + ENTRIES_START_X;
            int entryY = this.topPos + ENTRIES_START_Y + i * ENTRY_HEIGHT;
            
            // Draw entry background
            guiGraphics.blit(ENTRY_TEXTURE, entryX, entryY, 0, 0, 
                           ENTRY_WIDTH, ENTRY_HEIGHT, ENTRY_WIDTH, ENTRY_HEIGHT);
            
            // If entry has a linked block, show information
            if (entryIndex < linkedBlocks.size()) {
                BlockPos linkedPos = linkedBlocks.get(entryIndex);
                renderLinkedBlockEntry(guiGraphics, entryX, entryY, linkedPos, mouseX, mouseY);
            }
        }
    }
    
    /**
     * Renders a single linked block entry
     */
    private void renderLinkedBlockEntry(GuiGraphics guiGraphics, int entryX, int entryY, BlockPos pos, int mouseX, int mouseY) {
        // Draw single slot for block item
        int slotX = entryX + 3; // 3 pixels from left edge
        int slotY = entryY + 3; // 3 pixels from top edge
        guiGraphics.blit(SINGLE_SLOT_TEXTURE, slotX, slotY, 0, 0, 18, 18, 18, 18);
        
        // Get block state and render as item if possible
        if (this.minecraft != null && this.minecraft.level != null) {
            net.minecraft.world.level.block.state.BlockState blockState = this.minecraft.level.getBlockState(pos);
            if (blockState != null && !blockState.isAir()) {
                net.minecraft.world.item.ItemStack blockStack = new net.minecraft.world.item.ItemStack(blockState.getBlock().asItem());
                if (!blockStack.isEmpty()) {
                    guiGraphics.renderItem(blockStack, slotX + 1, slotY + 1);
                }
                
                // Show block name (truncated if too long)
                int textX = slotX + 18 + 6; // After slot + 6 pixel margin
                int textY = entryY + (ENTRY_HEIGHT - this.font.lineHeight) / 2; // Centered vertically
                
                // Calculate available width: from text start to buttons start
                int buttonSize = 12;
                int buttonSpacing = 2;
                int buttonMargin = 3;
                int buttonsStartX = entryX + ENTRY_WIDTH - buttonMargin - buttonSize - buttonSize - buttonSpacing;
                int availableWidth = buttonsStartX - textX - 4; // 4 pixel margin before buttons
                
                // Get block name
                Component blockName = blockState.getBlock().getName();
                String blockNameString = blockName.getString();
                
                // Truncate if too long
                int textWidth = this.font.width(blockNameString);
                if (textWidth > availableWidth) {
                    // Truncate and add "..."
                    String truncated = this.font.plainSubstrByWidth(blockNameString, availableWidth - this.font.width("..."));
                    blockNameString = truncated + "...";
                }
                
                guiGraphics.drawString(this.font, blockNameString, textX, textY, 0x404040, false);
            }
        }
        
        // Buttons are now vanilla Button widgets, rendered automatically
    }
    
    
    
    /**
     * Renderizza la scrollbar
     */
    private void renderScrollbar(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        GuiScroller.draw(
                guiGraphics,
                leftPos + SCROLLBAR_X,
                topPos + BUTTON_UP_Y,
                topPos + BUTTON_DOWN_Y,
                scrollOffset,
                Math.max(0, linkedBlocks.size() - VISIBLE_ENTRIES));
    }
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Handle acceleration buttons FIRST (for all button types and modifiers)
        boolean onMinus = this.accelerationMinusButton != null && this.accelerationMinusButton.isMouseOver(mouseX, mouseY);
        boolean onPlus = this.accelerationPlusButton != null && this.accelerationPlusButton.isMouseOver(mouseX, mouseY);
        if (onMinus || onPlus) {
            boolean shift = hasShiftDown();
            boolean ctrl = hasControlDown();
            boolean alt = hasAltDown();

            if (button == 2) {
                // Middle click on either button: reset to default
                onAccelerationSetDefault();
                return true;
            }
            if (onPlus) {
                // "+" increases; Shift = max, Ctrl/Alt = +5, plain = +1
                if (button == 0) {
                    if (shift) {
                        onAccelerationSetMax();
                    } else if (ctrl || alt) {
                        onAccelerationIncreaseBy5();
                    } else {
                        onAccelerationIncrease();
                    }
                    return true;
                } else if (button == 1) {
                    // Right click on "+": mirror = decrease
                    if (shift) {
                        onAccelerationSetMin();
                    } else if (ctrl || alt) {
                        onAccelerationDecreaseBy5();
                    } else {
                        onAccelerationDecrease();
                    }
                    return true;
                }
            } else {
                // "-" decreases; Shift = min, Ctrl/Alt = -5, plain = -1
                if (button == 0) {
                    if (shift) {
                        onAccelerationSetMin();
                    } else if (ctrl || alt) {
                        onAccelerationDecreaseBy5();
                    } else {
                        onAccelerationDecrease();
                    }
                    return true;
                } else if (button == 1) {
                    // Right click on "-": mirror = increase
                    if (shift) {
                        onAccelerationSetMax();
                    } else if (ctrl || alt) {
                        onAccelerationIncreaseBy5();
                    } else {
                        onAccelerationIncrease();
                    }
                    return true;
                }
            }
        }
        
        if (button == 0) { // Left click
            // Handle handle drag start
            if (handleHandleClick(mouseX, mouseY)) {
                MachineGuiInput.markScrollbarPressed();
                return true;
            }
            
            // Handle scrollbar area clicks
            if (handleScrollbarClick(mouseX, mouseY)) {
                MachineGuiInput.markScrollbarPressed();
                return true;
            }
            
        }

        if (button == 1 && redstoneModeButton.isHovered()) {
            onRedstoneModePressed(true);
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }
    
    private void onAccelerationIncrease() {
        BlockPos machinePos = this.menu.getSyncedBlockPos();
        if (!machinePos.equals(BlockPos.ZERO)) {
            net.unfamily.iskautils.network.ModMessages.sendTemporalOverclockerAccelerationChangePacket(machinePos, 0);
        }
    }
    
    private void onAccelerationDecrease() {
        BlockPos machinePos = this.menu.getSyncedBlockPos();
        if (!machinePos.equals(BlockPos.ZERO)) {
            net.unfamily.iskautils.network.ModMessages.sendTemporalOverclockerAccelerationChangePacket(machinePos, 1);
        }
    }
    
    private void onAccelerationIncreaseBy5() {
        BlockPos machinePos = this.menu.getSyncedBlockPos();
        if (!machinePos.equals(BlockPos.ZERO)) {
            net.unfamily.iskautils.network.ModMessages.sendTemporalOverclockerAccelerationChangePacket(machinePos, 2);
        }
    }
    
    private void onAccelerationDecreaseBy5() {
        BlockPos machinePos = this.menu.getSyncedBlockPos();
        if (!machinePos.equals(BlockPos.ZERO)) {
            net.unfamily.iskautils.network.ModMessages.sendTemporalOverclockerAccelerationChangePacket(machinePos, 3);
        }
    }
    
    private void onAccelerationSetMax() {
        BlockPos machinePos = this.menu.getSyncedBlockPos();
        if (!machinePos.equals(BlockPos.ZERO)) {
            net.unfamily.iskautils.network.ModMessages.sendTemporalOverclockerAccelerationChangePacket(machinePos, 4);
        }
    }
    
    private void onAccelerationSetMin() {
        BlockPos machinePos = this.menu.getSyncedBlockPos();
        if (!machinePos.equals(BlockPos.ZERO)) {
            net.unfamily.iskautils.network.ModMessages.sendTemporalOverclockerAccelerationChangePacket(machinePos, 5);
        }
    }
    
    private void onAccelerationSetDefault() {
        BlockPos machinePos = this.menu.getSyncedBlockPos();
        if (!machinePos.equals(BlockPos.ZERO)) {
            net.unfamily.iskautils.network.ModMessages.sendTemporalOverclockerAccelerationChangePacket(machinePos, 6);
        }
    }
    
    private void onPersistentModePressed() {
        BlockPos machinePos = this.menu.getSyncedBlockPos();
        if (!machinePos.equals(BlockPos.ZERO)) {
            net.unfamily.iskautils.network.ModMessages.sendTemporalOverclockerTogglePersistentPacket(machinePos);
            playButtonSound();
        }
    }
    
    private void onRedstoneModePressed(boolean backward) {
        BlockPos machinePos = this.menu.getSyncedBlockPos();
        if (!machinePos.equals(BlockPos.ZERO)) {
            net.unfamily.iskautils.network.ModMessages.sendTemporalOverclockerRedstoneModePacket(machinePos, backward);
            if (backward) {
                playButtonSound(); // LMB: widget click already plays
            }
        }
    }
    
    private boolean handleHandleClick(double mouseX, double mouseY) {
        if (linkedBlocks.size() <= VISIBLE_ENTRIES) return false;
        
        int scrollbarX = this.leftPos + SCROLLBAR_X;
        int scrollbarY = this.topPos + SCROLLBAR_Y;
        
        float scrollRatio = (float) scrollOffset / (linkedBlocks.size() - VISIBLE_ENTRIES);
        int handleY = scrollbarY + (int)(scrollRatio * GuiScroller.handleRange(SCROLLBAR_HEIGHT));
        
        if (mouseX >= scrollbarX && mouseX < scrollbarX + SCROLL_ARROW_SIZE &&
            mouseY >= handleY && mouseY < handleY + SCROLLER_HEIGHT) {
            
            isDraggingHandle = true;
            dragStartY = (int) mouseY;
            dragStartScrollOffset = scrollOffset;
            playButtonSound();
            return true;
        }
        return false;
    }
    
    private boolean handleScrollbarClick(double mouseX, double mouseY) {
        if (linkedBlocks.size() <= VISIBLE_ENTRIES) return false;
        
        int scrollbarX = this.leftPos + SCROLLBAR_X;
        int scrollbarY = this.topPos + SCROLLBAR_Y;
        
        if (mouseX >= scrollbarX && mouseX < scrollbarX + SCROLLBAR_WIDTH &&
            mouseY >= scrollbarY && mouseY < scrollbarY + SCROLLBAR_HEIGHT) {
            
            int max = linkedBlocks.size() - VISIBLE_ENTRIES;
            int newScrollOffset = GuiScroller.scrollOffsetFromTrackClick(
                    mouseY, scrollbarY, SCROLLBAR_HEIGHT, max);
            scrollOffset = newScrollOffset;
            isDraggingHandle = true;
            dragStartY = (int) mouseY;
            dragStartScrollOffset = scrollOffset;
            playButtonSound();
            return true;
        }
        return false;
    }
    
    // Entry click handling is now done by vanilla Button widgets
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0) {
            MachineGuiInput.clearScrollbarPressed();
            if (isDraggingHandle) {
                isDraggingHandle = false;
                return true;
            }
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (MachineGuiInput.handleContainerKeyPressed(this, keyCode, scanCode, modifiers, isDraggingHandle)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (button == 0 && isDraggingHandle && linkedBlocks.size() > VISIBLE_ENTRIES) {
            int deltaY = (int) mouseY - dragStartY;
            float scrollRatio = (float) deltaY / GuiScroller.handleRange(SCROLLBAR_HEIGHT);
            
            int newScrollOffset = dragStartScrollOffset + (int)(scrollRatio * (linkedBlocks.size() - VISIBLE_ENTRIES));
            newScrollOffset = Math.max(0, Math.min(linkedBlocks.size() - VISIBLE_ENTRIES, newScrollOffset));
            
            scrollOffset = newScrollOffset;
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (deltaY > 0) {
            return scrollUpSilent();
        } else if (deltaY < 0) {
            return scrollDownSilent();
        }
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }
    
    private void scrollUp() {
        if (scrollUpSilent()) {
            playButtonSound();
        }
    }
    
    private void scrollDown() {
        if (scrollDownSilent()) {
            playButtonSound();
        }
    }
    
    private boolean scrollUpSilent() {
        if (linkedBlocks.size() > VISIBLE_ENTRIES && scrollOffset > 0) {
            scrollOffset--;
            return true;
        }
        return false;
    }
    
    private boolean scrollDownSilent() {
        if (linkedBlocks.size() > VISIBLE_ENTRIES && scrollOffset < linkedBlocks.size() - VISIBLE_ENTRIES) {
            scrollOffset++;
            return true;
        }
        return false;
    }
    
    private void playButtonSound() {
        if (this.minecraft != null) {
            this.minecraft.getSoundManager().play(
                    net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                            net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    private void toggleAreaPreview() {
        BlockPos pos = menu.getSyncedBlockPos();
        if (pos.equals(BlockPos.ZERO)) {
            return;
        }
        playButtonSound();
        boolean enabling = !menu.isShowAreaEnabled();
        showingArea = enabling;
        if (previewButton != null) {
            previewButton.setMessage(previewAreaLabel());
            previewButton.setTooltip(Tooltip.create(Component.translatable(
                    enabling
                            ? "gui.iska_utils.temporal_overclocker.tooltip.hide_area"
                            : "gui.iska_utils.temporal_overclocker.tooltip.preview_area")));
        }
        PacketDistributor.sendToServer(new TemporalOverclockerShowAreaC2SPacket(pos, enabling));
        TemporalOverclockerAreaPreview.setActive(pos, enabling);
        if (enabling) {
            refreshAreaPreview();
        }
    }

    private void refreshAreaPreview() {
        BlockPos center = menu.getSyncedBlockPos();
        if (center.equals(BlockPos.ZERO)) {
            return;
        }
        TemporalOverclockerAreaPreview.refresh(center);
    }

    private Component previewAreaLabel() {
        return showingArea
                ? Component.translatable("gui.iska_utils.generic.hide")
                : Component.translatable("gui.iska_utils.generic.show");
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // Draw the title (centered)
        Component titleComponent = Component.translatable("block.iska_utils.temporal_overclocker");
        String title = titleComponent.getString();
        int titleX = (this.imageWidth - this.font.width(title)) / 2;
        guiGraphics.drawString(this.font, title, titleX, 6, 0x404040, false);

        // "Overclock: X%" label centered between the - and + buttons.
        // Only the numeric value is colored when entropic; prefix and "%" keep the base color.
        if (this.accelerationMinusButton != null) {
            int accelerationFactor = this.menu.getAccelerationFactor();
            int percentage = accelerationFactor * 100;
            boolean entropic = accelerationFactor > Config.temporalOverclockerAccelerationFactorMax;
            boolean depowered = entropic && this.menu.isAccelerationDepowered();
            // Depowered: dark gray (readable on the light GUI); entropic: purple; base factor: default color.
            Style valueStyle = entropic
                    ? (depowered ? Style.EMPTY.withColor(0x666666) : Style.EMPTY.withColor(ChatFormatting.DARK_PURPLE))
                    : Style.EMPTY;
            MutableComponent value = Component.literal(String.valueOf(percentage)).withStyle(valueStyle);
            Component label = Component.translatable("gui.iska_utils.temporal_overclocker.overclock.title")
                    .append(Component.literal(": "))
                    .append(value)
                    .append(Component.literal("%"));
            int rowY = TemporalOverclockerMenu.ACCELERATION_BUTTON_Y;
            int rowH = TemporalOverclockerMenu.ACCELERATION_BUTTON_HEIGHT;
            int labelX = ENTRIES_START_X + 14
                    + (ENTRY_WIDTH - 2 * 14 - this.font.width(label)) / 2;
            int labelY = rowY + (rowH - this.font.lineHeight) / 2 + 1;
            guiGraphics.drawString(this.font, label, labelX, labelY, 0x404040, false);
        }

        int max = menu.getMaxStoredEntropy();
        if (max > 0) {
            int pct = (int) Math.floor(100.0 * menu.getStoredEntropy() / max);
            String text = pct + "%";
            int tx = TemporalOverclockerMenu.machineSlotLabelX(TemporalOverclockerMenu.FUEL_SLOT_X, font.width(text));
            guiGraphics.drawString(font, text, tx, TemporalOverclockerMenu.machineSlotLabelY(TemporalOverclockerMenu.ENTROPY_ROW_Y), 0x404040, false);
        }
    }
    
    private void renderEnergyTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int energyBarX = this.leftPos + TemporalOverclockerMenu.energyBarX(ENTRIES_START_X, ENERGY_BAR_WIDTH);
        int energyBarY = energyBarScreenY();
        
        if (mouseX >= energyBarX && mouseX <= energyBarX + ENERGY_BAR_WIDTH &&
            mouseY >= energyBarY && mouseY <= energyBarY + ENERGY_BAR_HEIGHT) {
            
            int energy = this.menu.getEnergyStored();
            int maxEnergy = this.menu.getMaxEnergyStored();
            
            Component tooltip = Component.literal(String.format("%,d / %,d RF", energy, maxEnergy))
                    .withStyle(ChatFormatting.RED);
            guiGraphics.renderTooltip(this.font, tooltip, mouseX, mouseY);
        }
    }
    
    private void renderButtonTooltips(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (persistentModeButton.isHovered()) {
            boolean isPersistent = menu.isPersistentMode();
            java.util.List<Component> lines = java.util.List.of(
                    Component.translatable("gui.iska_utils.temporal_overclocker.persistent.title")
                            .withStyle(ChatFormatting.WHITE),
                    Component.translatable(isPersistent
                            ? "gui.iska_utils.temporal_overclocker.persistent.on"
                            : "gui.iska_utils.temporal_overclocker.persistent.off")
                            .withStyle(ChatFormatting.YELLOW),
                    Component.translatable("gui.iska_utils.temporal_overclocker.persistent.description")
                            .withStyle(ChatFormatting.GRAY));
            MachineGuiButtons.renderTooltipLines(guiGraphics, font, mouseX, mouseY, lines);
        } else if (redstoneModeButton.isHovered()) {
            MachineGuiButtons.renderTooltipLines(guiGraphics, font, mouseX, mouseY,
                    MachineGuiButtons.redstoneTooltipLines(menu.getRedstoneMode(), false));
        }
    }

    private void renderAccelerationTooltip(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        boolean onMinus = this.accelerationMinusButton != null && this.accelerationMinusButton.isMouseOver(mouseX, mouseY);
        boolean onPlus = this.accelerationPlusButton != null && this.accelerationPlusButton.isMouseOver(mouseX, mouseY);
        if (onMinus || onPlus) {
            MachineGuiButtons.renderTooltipLines(guiGraphics, font, mouseX, mouseY, accelerationTooltipLines());
        }
    }

    /** AI-style acceleration tooltip: title, state line, modifier hints (no percentage line). */
    private java.util.List<Component> accelerationTooltipLines() {
        int accelerationFactor = this.menu.getAccelerationFactor();
        boolean entropic = accelerationFactor > Config.temporalOverclockerAccelerationFactorMax;
        boolean depowered = entropic && this.menu.isAccelerationDepowered();

        java.util.List<Component> tooltipLines = new java.util.ArrayList<>();
        tooltipLines.add(Component.translatable("gui.iska_utils.temporal_overclocker.overclock.title")
                .withStyle(ChatFormatting.WHITE));
        if (entropic) {
            tooltipLines.add(Component.translatable(
                    depowered
                            ? "gui.iska_utils.temporal_overclocker.overclock.depowered"
                            : "gui.iska_utils.temporal_overclocker.overclock.extended",
                    Config.temporalOverclockerAccelerationFactorMax * 100)
                    .withStyle(ChatFormatting.GRAY));
        }
        tooltipLines.add(Component.translatable("gui.iska_utils.temporal_overclocker.acceleration_tooltip.line1")
                .withStyle(ChatFormatting.GRAY));
        tooltipLines.add(Component.translatable("gui.iska_utils.temporal_overclocker.acceleration_tooltip.line2")
                .withStyle(ChatFormatting.GRAY));
        int defaultValue = Config.temporalOverclockerAccelerationFactor;
        tooltipLines.add(Component.translatable("gui.iska_utils.temporal_overclocker.acceleration_tooltip.line3", defaultValue)
                .withStyle(ChatFormatting.GRAY));
        return tooltipLines;
    }
    
    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        
        // Render energy bar tooltip
        renderEnergyTooltip(guiGraphics, mouseX, mouseY);
        
        renderButtonTooltips(guiGraphics, mouseX, mouseY);

        // Render acceleration button tooltip
        renderAccelerationTooltip(guiGraphics, mouseX, mouseY);
        
        // Render tooltips
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}

