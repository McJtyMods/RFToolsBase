package mcjty.rftoolsbase.compat.jei;

import mcjty.lib.network.CustomPacketPayload;
import mcjty.lib.network.NetworkTools;
import mcjty.lib.network.PlayPayloadContext;
import mcjty.rftoolsbase.RFToolsBase;
import mcjty.rftoolsbase.modules.crafting.items.CraftingCardContainer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public record PacketSendRecipe(List<ItemStack> stacks) implements CustomPacketPayload {

    public static final ResourceLocation ID = new ResourceLocation(RFToolsBase.MODID, "sendrecipe");

    public static PacketSendRecipe create(FriendlyByteBuf buf) {
        if (buf.readInt() != CraftingCardContainer.RECIPE_SLOTS) {
            buf.skipBytes(buf.readableBytes());
            return new PacketSendRecipe(List.of());
        }
        List<ItemStack> stacks = new ArrayList<>(CraftingCardContainer.RECIPE_SLOTS);
        for (int i = 0; i < CraftingCardContainer.RECIPE_SLOTS; i++) {
            stacks.add(buf.readItem());
        }
        return new PacketSendRecipe(stacks);
    }

    public static PacketSendRecipe create(List<ItemStack> stacks) {
        return new PacketSendRecipe(stacks);
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        NetworkTools.writeItemStackList(buf, stacks);
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    public void handle(PlayPayloadContext ctx) {
        ctx.workHandler().submitAsync(() -> ctx.player().ifPresent(player -> {
            if (player.containerMenu instanceof CraftingCardContainer menu) {
                menu.setGridContents(player, stacks);
            }
        }));
    }
}
