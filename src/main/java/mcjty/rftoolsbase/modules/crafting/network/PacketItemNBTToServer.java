package mcjty.rftoolsbase.modules.crafting.network;

import mcjty.lib.network.CustomPacketPayload;
import mcjty.lib.network.PlayPayloadContext;
import mcjty.rftoolsbase.RFToolsBase;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

// Keep this Forge discriminator reserved so old clients cannot shift the other packet IDs.
public record PacketItemNBTToServer() implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(RFToolsBase.MODID, "itemnbt");

    public static PacketItemNBTToServer create(FriendlyByteBuf buf) {
        buf.skipBytes(buf.readableBytes());
        return new PacketItemNBTToServer();
    }

    @Override
    public void write(FriendlyByteBuf buf) {
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public void handle(PlayPayloadContext ctx) {
        // Retired. The server handles edits through CraftingCardContainer.
    }
}
