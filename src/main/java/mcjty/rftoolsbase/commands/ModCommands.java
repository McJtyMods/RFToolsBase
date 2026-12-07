package mcjty.rftoolsbase.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import mcjty.lib.api.infusable.CapabilityInfusable;
import mcjty.lib.api.infusable.IInfusable;
import mcjty.lib.base.GeneralConfig;
import mcjty.rftoolsbase.RFToolsBase;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public class ModCommands {

    private static final SimpleCommandExceptionType CREATIVE_REQUIRED = new SimpleCommandExceptionType(
            Component.translatable("command.rftoolsbase.infuse.creative_required"));
    private static final SimpleCommandExceptionType NO_TARGET = new SimpleCommandExceptionType(
            Component.translatable("command.rftoolsbase.infuse.no_target"));

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal(RFToolsBase.MODID)
                .then(Commands.literal("infuse")
                        .executes(context -> infuse(context.getSource()))));
    }

    private static int infuse(CommandSourceStack source) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        if (!player.isCreative()) {
            throw CREATIVE_REQUIRED.create();
        }

        HitResult target = player.pick(player.getBlockReach(), 1, false);
        if (!(target instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
            throw NO_TARGET.create();
        }

        Level level = player.level();
        BlockPos pos = hit.getBlockPos();
        BlockEntity blockEntity = level.getBlockEntity(pos);
        IInfusable infusable = blockEntity == null ? null
                : blockEntity.getCapability(CapabilityInfusable.INFUSABLE_CAPABILITY).orElse(null);
        if (infusable == null) {
            throw NO_TARGET.create();
        }

        infusable.setInfused(GeneralConfig.maxInfuse.get());
        BlockState state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
        source.sendSuccess(() -> Component.translatable("command.rftoolsbase.infuse.success", state.getBlock().getName()), false);
        return 1;
    }
}
