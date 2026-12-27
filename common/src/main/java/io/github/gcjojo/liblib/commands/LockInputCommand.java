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

public class LockInputCommand {
    @Command("input keyboard lock [targets]")
    @Commands.GameMasterOnly
    public void lockKeyboard(CommandSourceStack sourceStack,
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

        NetworkManager.sendToPlayers(players, new LibLibNetwork.LockInputPayload(LibLibNetwork.LockInputPayload.InputType.Keyboard, true));
        int count = players.size();
        sourceStack.sendSuccess(() -> Component.translatable("commands.liblib.input.keyboard.locked", count), true);
    }

    @Command("input keyboard unlock [targets]")
    @Commands.GameMasterOnly
    public void unlockKeyboard(CommandSourceStack sourceStack,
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

        NetworkManager.sendToPlayers(players, new LibLibNetwork.LockInputPayload(LibLibNetwork.LockInputPayload.InputType.Keyboard, false));
        int count = players.size();
        sourceStack.sendSuccess(() -> Component.translatable("commands.liblib.input.keyboard.unlocked", count), true);
    }

    @Command("input mouse lock [targets]")
    @Commands.GameMasterOnly
    public void lockMouse(CommandSourceStack sourceStack,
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

        NetworkManager.sendToPlayers(players, new LibLibNetwork.LockInputPayload(LibLibNetwork.LockInputPayload.InputType.Mouse, true));
        int count = players.size();
        sourceStack.sendSuccess(() -> Component.translatable("commands.liblib.input.mouse.locked", count), true);
    }

    @Command("input mouse unlock [targets]")
    @Commands.GameMasterOnly
    public void unlockMouse(CommandSourceStack sourceStack,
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

        NetworkManager.sendToPlayers(players, new LibLibNetwork.LockInputPayload(LibLibNetwork.LockInputPayload.InputType.Mouse, false));
        int count = players.size();
        sourceStack.sendSuccess(() -> Component.translatable("commands.liblib.input.mouse.unlocked", count), true);
    }
}
