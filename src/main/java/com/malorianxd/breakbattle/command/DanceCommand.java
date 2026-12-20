package com.malorianxd.breakbattle.command;

import com.malorianxd.breakbattle.client.mixin.IDanceEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.PacketDistributor;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;

public final class DanceCommand {
    private DanceCommand() {}
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("dance")
                .then(Commands.literal("test").then(Commands.argument("pose", IntegerArgumentType.integer(0, 3)).executes(DanceCommand::test)))
                .then(Commands.literal("stop").executes(DanceCommand::stop)));
    }
    private static int test(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        int pose = IntegerArgumentType.getInteger(context, "pose");
        if (player instanceof IDanceEntity dance) {
            dance.breakbattle$setDance(true, pose);
            player.displayClientMessage(Component.literal("Dance pose " + pose + " enabled. Run /dance stop to reset."), false);
        }
        return 1;
    }
    private static int stop(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        if (player instanceof IDanceEntity dance) dance.breakbattle$setDance(false, 0);
        player.displayClientMessage(Component.literal("Dance animation stopped."), false);
        return 1;
    }
}
