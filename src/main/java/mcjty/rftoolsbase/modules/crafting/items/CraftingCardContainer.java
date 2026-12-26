package mcjty.rftoolsbase.modules.crafting.items;

import java.util.List;
import mcjty.lib.container.*;
import mcjty.lib.varia.ItemStackList;
import mcjty.rftoolsbase.modules.crafting.CraftingModule;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.Lazy;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.PlayerInventoryWrapper;


public class CraftingCardContainer extends GenericContainer {

    public static final int SLOT_INPUT = 0;
    public static final int GRID_WIDTH = 5;
    public static final int GRID_HEIGHT = 4;
    public static final int INPUT_SLOTS = GRID_WIDTH * GRID_HEIGHT;
    public static final int SLOT_OUT = INPUT_SLOTS;
    public static final int RECIPE_SLOTS = 1 + 3 * 3;

    private final int cardIndex;

    public static final Lazy<ContainerFactory> CONTAINER_FACTORY = Lazy.of(() -> new ContainerFactory(0)
            .playerSlots(10, 116));

    public CraftingCardContainer(int id, BlockPos pos, Player player) {
        super(CraftingModule.CONTAINER_CRAFTING_CARD.get(), id, CONTAINER_FACTORY.get(), pos, null, player);
        cardIndex = player.getInventory().getSelectedSlot();
    }

    @Override
    public void setupInventories(ResourceHandler<ItemResource> itemHandler, Inventory inventory) {
        addInventory(ContainerFactory.CONTAINER_PLAYER, PlayerInventoryWrapper.of(inventory));
        generateSlots(inventory.player);
    }

    @Override
    protected Slot createSlot(SlotFactory slotFactory, Player playerEntity, ResourceHandler<ItemResource> inventory, int index, int x, int y, SlotType slotType) {
        if (slotType == SlotType.SLOT_PLAYERHOTBAR && index == cardIndex) {
            return new BaseSlot(inventories.get(slotFactory.inventoryName()), null, slotFactory.index(), slotFactory.x(), slotFactory.y()) {
                @Override
                public boolean mayPickup(Player player) {
                    // We don't want to take the stack from this slot.
                    return false;
                }
            };
        } else {
            return super.createSlot(slotFactory, playerEntity, inventory, index, x, y, slotType);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return player.getInventory().getSelectedSlot() == cardIndex
                && player.getMainHandItem().is(CraftingModule.CRAFTING_CARD.get());
    }

    private boolean canEdit(Player player) {
        return !player.level().isClientSide() && player.containerMenu == this && !player.isSpectator() && stillValid(player);
    }

    @Override
    public boolean clickMenuButton(Player player, int slot) {
        if (!canEdit(player) || slot < 0 || slot > SLOT_OUT) {
            return false;
        }
        // Both the input slots and the manual output slot are ghost copies of the server cursor.
        ItemStack card = player.getMainHandItem();
        ItemStackList stacks = CraftingCardItem.getStacksFromItem(card);
        stacks.set(slot, getCarried().copy());
        return CraftingCardItem.saveRecipe(player.level(), card, stacks);
    }

    public void setGridContents(Player player, List<ItemStack> stacks) {
        if (!canEdit(player) || stacks.size() != RECIPE_SLOTS || stacks.get(0).isEmpty()) {
            return;
        }
        // Recipe viewers suggest item types only. Never persist their counts or item data.
        ItemStackList grid = ItemStackList.create(INPUT_SLOTS + 1);
        for (int i = 0; i < RECIPE_SLOTS - 1; i++) {
            ItemStack input = stacks.get(i + 1);
            if (!input.isEmpty()) {
                grid.set(i / 3 * GRID_WIDTH + i % 3, new ItemStack(input.getItem()));
            }
        }
        CraftingCardItem.updateResult(player.level(), grid);
        if (grid.get(SLOT_OUT).is(stacks.get(0).getItem())) {
            CraftingCardItem.saveRecipe(player.level(), player.getMainHandItem(), grid);
        }
    }
}
