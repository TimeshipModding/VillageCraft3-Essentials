package com.timeshipmodding.villagecraft3essentials.content.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.timeshipmodding.villagecraft3essentials.compat.luckperms.LuckpermsMethods;
import com.timeshipmodding.villagecraft3essentials.infrastructure.config.ServerConfig;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.LuckpermsTownGroupPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.network.PacketDistributor;

public class RefreshLuckpermsTownGroupsCommand {
    public RefreshLuckpermsTownGroupsCommand(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("refreshluckpermstowngroups").requires(context -> context.hasPermission(2)).executes(this::execute));
    }

    private int execute(CommandContext<CommandSourceStack> context) {
        if (ModList.get().isLoaded("luckperms")) {
            for (ServerPlayer player : context.getSource().getServer().getPlayerList().getPlayers()) {
                boolean inVillageCraftCity = LuckpermsMethods.isInGroup(player, ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get());
                boolean inOasis = LuckpermsMethods.isInGroup(player, ServerConfig.OASIS_GROUP_NAME.get());
                boolean inSwedishFurnitureStore = LuckpermsMethods.isInGroup(player, ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get());
                boolean inLondon = LuckpermsMethods.isInGroup(player, ServerConfig.LONDON_GROUP_NAME.get());
                boolean inVantablackDemons = LuckpermsMethods.isInGroup(player, ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get());
                PacketDistributor.sendToAllPlayers(new LuckpermsTownGroupPacket(player.getUUID(), inVillageCraftCity, inOasis, inSwedishFurnitureStore, inLondon, inVantablackDemons));
            }
            context.getSource().sendSuccess(() -> Component.literal("Luckperms town group refreshed. Name tag display should now be accurate to town groups."), false);
            return 1;
        }

        MutableComponent message = Component.literal("Luckperms is not installed on the server.").withStyle(ChatFormatting.RED);
        context.getSource().sendFailure(message);
        return 0;
    }
}