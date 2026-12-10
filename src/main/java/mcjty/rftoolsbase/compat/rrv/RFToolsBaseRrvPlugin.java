package mcjty.rftoolsbase.compat.rrv;

import cc.cassian.rrv.api.ReliableRecipeViewerClientPlugin;
import mcjty.lib.compat.rrv.RrvCompatibility;
import mcjty.lib.compat.rrv.RrvCraftingTransfer;
import mcjty.rftoolsbase.compat.jei.PacketSendRecipe;
import mcjty.rftoolsbase.modules.crafting.items.CraftingCardContainer;
import mcjty.rftoolsbase.setup.RFToolsBaseMessages;

public class RFToolsBaseRrvPlugin implements ReliableRecipeViewerClientPlugin {

    @Override
    public void onIntegrationInitialize() {
        if (RrvCompatibility.isSupported()) {
            RrvCraftingTransfer.registerGhostTransfer(CraftingCardContainer.class, PacketSendRecipe.TYPE,
                    (menu, stacks) -> RFToolsBaseMessages.sendToServer(PacketSendRecipe.create(stacks)));
        }
    }
}
