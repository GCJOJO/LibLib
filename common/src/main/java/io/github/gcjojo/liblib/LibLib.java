package io.github.gcjojo.liblib;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.logging.LogUtils;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import io.github.gcjojo.liblib.api.BlablaLibAPI;
import io.github.gcjojo.liblib.api.CutsceneLibAPI;
import io.github.gcjojo.liblib.api.QuestsLibAPI;
import io.github.gcjojo.liblib.commands.*;
import io.github.gcjojo.liblib.entity.LibLibEntities;
import io.github.gcjojo.liblib.factory.PlayerDataRegistry;
import io.github.gcjojo.liblib.network.LibLibNetwork;
import io.github.gcjojo.liblib.tween.TweenManager;
import io.github.gcjojo.liblib.utils.PlayerDataManager;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.ResourceLocation;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.annotations.AnnotationParser;
import org.incendo.cloud.exception.CommandExecutionException;
import org.incendo.cloud.exception.handling.ExceptionHandler;
import org.incendo.cloud.permission.PredicatePermission;
import org.slf4j.Logger;

import java.util.Arrays;

public final class LibLib {
    public static final String MOD_ID = "liblib";

    private static final Logger LOGGER = LogUtils.getLogger();
    private static long lastTick = -1;
    private static PlayerDataManager PLAYER_DATA_MANAGER;

    @Getter
    @Setter
    private static boolean hideHud = false;
    @Getter
    @Setter
    private static boolean hideHand = false;

    @Getter
    @Setter
    private static boolean lockKeyboardInput = false;
    @Getter
    @Setter
    private static boolean lockMouseInput = false;

    private static BlablaLibAPI BLABLALIB_API = new BlablaLibAPI.EmptyBlablaLibAPI();
    private static QuestsLibAPI QUESTSLIB_API = new QuestsLibAPI.EmptyQuestsLibAPI();
    private static CutsceneLibAPI CUTSCENELIB_API = new CutsceneLibAPI.EmptyCutsceneLibAPI();

    // Stolen from NeoForge
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init() {
        LibLibEventManager.registerEvents();
        PlayerDataRegistry.register(PlayerInventorySaveData.class, PlayerInventorySaveData::new);

        TickEvent.ServerLevelTick.SERVER_PRE.register((server) -> {
            if (lastTick == -1) {
                lastTick = System.nanoTime();
                return;
            }

            long now = System.nanoTime();
            // Merci claude slop pour la valeur marrante
            float deltaTime = (float) (now - lastTick) / 1_000_000_000.0f;
            lastTick = now;

            TweenManager.updateSequences(deltaTime, TweenManager.TweenSide.SERVER);
        });

        TickEvent.SERVER_POST.register(CameraChunkLoader::tick);
        PlayerEvent.PLAYER_QUIT.register(CameraChunkLoader::forget);

        LibLibNetwork.registerPayloadTypes();

        LibLibEntities.init();
    }

    public static void registerCommands(CommandManager<CommandSourceStack> commandManager) {
        AnnotationParser<CommandSourceStack> annotationParser = new AnnotationParser<>(commandManager, CommandSourceStack.class);
        annotationParser.registerBuilderModifier(Commands.GameMasterOnly.class, (annotation, builder) ->
                builder.permission(PredicatePermission.of(source -> source.hasPermission(2))));

        commandManager.exceptionController()
                .registerHandler(CommandExecutionException.class,
                        ExceptionHandler.unwrappingHandler(CommandSyntaxException.class))
                .registerHandler(CommandSyntaxException.class, context ->
                        context.context().sender().sendFailure(
                                ComponentUtils.fromMessage(context.exception().getRawMessage())));

        annotationParser.parse(new CameraCommand());
        annotationParser.parse(new HideGUICommand());
        annotationParser.parse(new LockInputCommand());
        annotationParser.parse(new FadeCommand());
    }

    public static PlayerDataManager getPlayerDataManager() {
        return PLAYER_DATA_MANAGER;
    }

    public static void setPlayerDataManager(PlayerDataManager newPlayerDataManager) {
        PLAYER_DATA_MANAGER = newPlayerDataManager;
    }

    @SuppressWarnings("unused")
    public static BlablaLibAPI getBlablaLibAPI() {
        return BLABLALIB_API;
    }

    @SuppressWarnings("unused")
    public static void setBlablaLibAPI(BlablaLibAPI api) {
        BLABLALIB_API = api;
    }

    @SuppressWarnings("unused")
    public static QuestsLibAPI getQuestsLibAPI() {
        return QUESTSLIB_API;
    }

    @SuppressWarnings("unused")
    public static void setQuestsLibAPI(QuestsLibAPI api) {
        QUESTSLIB_API = api;
    }

    @SuppressWarnings("unused")
    public static CutsceneLibAPI getCutscenelibAPI() {
        return CUTSCENELIB_API;
    }

    @SuppressWarnings("unused")
    public static void setCutsceneLibAPI(CutsceneLibAPI api) {
        CUTSCENELIB_API = api;
    }


    public static Logger getLogger() {
        return LOGGER;
    }

    public static void printException(String message, Throwable e) {
        getLogger().error("{}\nError : {}", message, e.toString());
        Arrays.stream(e.getStackTrace()).forEach(stackTraceElement -> getLogger().error(stackTraceElement.toString()));
    }
}
