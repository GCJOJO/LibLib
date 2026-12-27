package io.github.gcjojo.liblib.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.architectury.networking.NetworkManager;
import io.github.gcjojo.liblib.network.LibLibNetwork;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import org.incendo.cloud.annotations.Argument;
import org.incendo.cloud.annotations.Command;
import org.incendo.cloud.minecraft.modded.data.MultiplePlayerSelector;

import java.util.ArrayList;
import java.util.Collection;

public class HideGUICommand {
    @Command("hide hud hide [targets]")
    @Commands.GameMasterOnly
    public void hideHud(CommandSourceStack sourceStack,
                        @Argument("targets") MultiplePlayerSelector targetPlayers) throws CommandSyntaxException {
        if ((targetPlayers == null && !sourceStack.isPlayer()))
            throw EntityArgument.NO_PLAYERS_FOUND.create();

        Collection<ServerPlayer> players = new ArrayList<>();
        if (targetPlayers == null)
            players.add(sourceStack.getPlayer());
        else
            players = targetPlayers.values();

        if(players.isEmpty())
            throw EntityArgument.NO_PLAYERS_FOUND.create();

        NetworkManager.sendToPlayers(players, new LibLibNetwork.HideHudPayload(LibLibNetwork.HideHudPayload.HideHudElement.Hud, true));
        int count = players.size();
        sourceStack.sendSuccess(() -> Component.translatable("commands.liblib.hide.hud.hidden", count), true);
    }

    @Command("hide hud show [targets]")
    @Commands.GameMasterOnly
    public void showHud(CommandSourceStack sourceStack,
                        @Argument("targets") MultiplePlayerSelector targetPlayers) throws CommandSyntaxException {
        if ((targetPlayers == null && !sourceStack.isPlayer()))
            throw EntityArgument.NO_PLAYERS_FOUND.create();

        Collection<ServerPlayer> players = new ArrayList<>();
        if (targetPlayers == null)
            players.add(sourceStack.getPlayer());
        else
            players = targetPlayers.values();

        if(players.isEmpty())
            throw EntityArgument.NO_PLAYERS_FOUND.create();

        NetworkManager.sendToPlayers(players, new LibLibNetwork.HideHudPayload(LibLibNetwork.HideHudPayload.HideHudElement.Hud, false));
        int count = players.size();
        sourceStack.sendSuccess(() -> Component.translatable("commands.liblib.hide.hud.shown", count), true);
    }

    @Command("hide hand hide [targets]")
    @Commands.GameMasterOnly
    public void hideHand(CommandSourceStack sourceStack,
                         @Argument("targets") MultiplePlayerSelector targetPlayers) throws CommandSyntaxException {
        if ((targetPlayers == null && !sourceStack.isPlayer()))
            throw EntityArgument.NO_PLAYERS_FOUND.create();

        Collection<ServerPlayer> players = new ArrayList<>();
        if (targetPlayers == null)
            players.add(sourceStack.getPlayer());
        else
            players = targetPlayers.values();

        if(players.isEmpty())
            throw EntityArgument.NO_PLAYERS_FOUND.create();

        NetworkManager.sendToPlayers(players, new LibLibNetwork.HideHudPayload(LibLibNetwork.HideHudPayload.HideHudElement.Hand, true));
        int count = players.size();
        sourceStack.sendSuccess(() -> Component.translatable("commands.liblib.hide.hand.hidden", count), true);
    }

    @Command("hide hand show [targets]")
    @Commands.GameMasterOnly
    public void showHand(CommandSourceStack sourceStack,
                         @Argument("targets") MultiplePlayerSelector targetPlayers) throws CommandSyntaxException {
        if ((targetPlayers == null && !sourceStack.isPlayer()))
            throw EntityArgument.NO_PLAYERS_FOUND.create();

        Collection<ServerPlayer> players = new ArrayList<>();
        if (targetPlayers == null)
            players.add(sourceStack.getPlayer());
        else
            players = targetPlayers.values();

        if(players.isEmpty())
            throw EntityArgument.NO_PLAYERS_FOUND.create();

        NetworkManager.sendToPlayers(players, new LibLibNetwork.HideHudPayload(LibLibNetwork.HideHudPayload.HideHudElement.Hand, false));
        int count = players.size();
        sourceStack.sendSuccess(() -> Component.translatable("commands.liblib.hide.hand.shown", count), true);
    }
}
