package net.unfamily.iskautils.network.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.unfamily.iskautils.IskaUtils;
import net.unfamily.iskautils.client.gui.ImprovedPatternCrafterMenu;

/**
 * Client-to-server: sets the number of active output pages on the Pattern Crafter.
 * Crafting inserts only into active pages; extraction stays allowed from every page.
 */
public record OutputPagesSetC2SPacket(BlockPos pos, int pages) implements CustomPacketPayload {
    public static final Type<OutputPagesSetC2SPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(IskaUtils.MOD_ID, "pc_output_pages_set"));
    public static final StreamCodec<FriendlyByteBuf, OutputPagesSetC2SPacket> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, OutputPagesSetC2SPacket::pos,
            ByteBufCodecs.INT, OutputPagesSetC2SPacket::pages,
            OutputPagesSetC2SPacket::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(OutputPagesSetC2SPacket packet, IPayloadContext context) {
        context.enqueueWork(() -> {
            ServerPlayer player = (ServerPlayer) context.player();
            if (player.containerMenu instanceof ImprovedPatternCrafterMenu menu
                    && menu.getBlockEntity() != null
                    && menu.getBlockEntity().getBlockPos().equals(packet.pos())) {
                menu.getBlockEntity().setActiveOutputPages(packet.pages());
                menu.setOutputViewOffset(0);
                menu.broadcastFullState();
            }
        });
    }
}
