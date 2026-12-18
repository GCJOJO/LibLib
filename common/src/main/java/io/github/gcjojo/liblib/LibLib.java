package io.github.gcjojo.liblib;

import com.mojang.logging.LogUtils;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import io.github.gcjojo.liblib.api.BlablaLibAPI;
import io.github.gcjojo.liblib.api.CutsceneLibAPI;
import io.github.gcjojo.liblib.api.QuestsLibAPI;
import io.github.gcjojo.liblib.client.FadeManager;
import io.github.gcjojo.liblib.client.entities.LibLibRenderers;
import io.github.gcjojo.liblib.client.gui.TestGui;
import io.github.gcjojo.liblib.client.gui.elements.GuiElement;
import io.github.gcjojo.liblib.commands.CameraCommand;
import io.github.gcjojo.liblib.commands.FadeCommand;
import io.github.gcjojo.liblib.commands.HideGUICommand;
import io.github.gcjojo.liblib.commands.LockInputCommand;
import io.github.gcjojo.liblib.entity.LibLibEntities;
import io.github.gcjojo.liblib.entity.Mannequin;
import io.github.gcjojo.liblib.events.LibLibEvents;
import io.github.gcjojo.liblib.factory.PlayerDataRegistry;
import io.github.gcjojo.liblib.network.LibLibNetwork;
import io.github.gcjojo.liblib.tween.TweenManager;
import io.github.gcjojo.liblib.utils.PlayerDataManager;
import lombok.Getter;
import lombok.Setter;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Pose;
import org.incendo.cloud.CommandManager;
import org.incendo.cloud.annotations.AnnotationParser;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;

import java.util.Arrays;

public final class LibLib {
    public static final String MOD_ID = "liblib";
    public static final KeyMapping TEST_SCREEN_KEY = new KeyMapping(
            String.format("key.%s.open_test_screen", LibLib.MOD_ID),
            GLFW.GLFW_KEY_K,
            String.format("key.categories.%s", LibLib.MOD_ID)
    );
    public static final KeyMapping TOGGLE_GUI_PIVOT_KEY = new KeyMapping(
            String.format("key.%s.toggle_gui_pivot_drawing", LibLib.MOD_ID),
            GLFW.GLFW_KEY_O,
            String.format("key.categories.%s", LibLib.MOD_ID)
    );
    public static final KeyMapping TOGGLE_GUI_BOUNDING_BOX_KEY = new KeyMapping(
            String.format("key.%s.toggle_gui_bounding_box_drawing", LibLib.MOD_ID),
            GLFW.GLFW_KEY_L,
            String.format("key.categories.%s", LibLib.MOD_ID)
    );
    public static final KeyMapping TOGGLE_GUI_SCISSORS_KEY = new KeyMapping(
            String.format("key.%s.toggle_gui_scissors_drawing", LibLib.MOD_ID),
            GLFW.GLFW_KEY_M,
            String.format("key.categories.%s", LibLib.MOD_ID)
    );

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

    private static final Logger LOGGER = LogUtils.getLogger();
    private static long lastTick = -1;
    private static PlayerDataManager PLAYER_DATA_MANAGER;


    private static BlablaLibAPI BLABLALIB_API = new BlablaLibAPI.EmptyBlablaLibAPI();
    private static QuestsLibAPI QUESTSLIB_API = new QuestsLibAPI.EmptyQuestsLibAPI();
    private static CutsceneLibAPI CUTSCENELIB_API = new CutsceneLibAPI.EmptyCutsceneLibAPI();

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
        PlayerEvent.PLAYER_QUIT.register(CameraChunkLoader::resetPlayerChunkPosition);

        LibLibEvents.PLAYER_INVENTORY_CHANGED.register((player, inventoryDifference) -> {
            getLogger().info("{}'s inventory has changed :", player.getName().getString());
            inventoryDifference.forEach((itemId, amountDelta) -> getLogger().info("    {}x{}", amountDelta, itemId));
        });

        LibLibEvents.PRE_FRAME_RENDER.register(deltaTracker -> TweenManager.updateSequences(deltaTracker.getGameTimeDeltaTicks(), TweenManager.TweenSide.CLIENT));

        LibLibNetwork.registerPayloadTypes();

        LibLibEntities.init();
    }

    public static void registerCommands(CommandManager<CommandSourceStack> commandManager) {
        AnnotationParser<CommandSourceStack> annotationParser = new AnnotationParser<>(commandManager, CommandSourceStack.class);
        annotationParser.parse(new CameraCommand());
        annotationParser.parse(new HideGUICommand());
        annotationParser.parse(new LockInputCommand());
        annotationParser.parse(new FadeCommand());
    }

    public static void initClient() {
        //ClientCameraManager.setCameraEffect(0, CameraEffects.shakePosition(0.25f, 10f));

        KeyMappingRegistry.register(TEST_SCREEN_KEY);
        KeyMappingRegistry.register(TOGGLE_GUI_PIVOT_KEY);
        KeyMappingRegistry.register(TOGGLE_GUI_BOUNDING_BOX_KEY);
        KeyMappingRegistry.register(TOGGLE_GUI_SCISSORS_KEY);

        ClientTickEvent.CLIENT_POST.register(minecraft -> {
            // TODO FIX BEFORE USING THIS FEATURE
            // ClientCameraManager.tick();

            while (TEST_SCREEN_KEY.consumeClick()) {
                minecraft.setScreen(new TestGui(Component.literal("Test GUI")));

                Mannequin testMannequin = new Mannequin(LibLibEntities.MANNEQUIN.get(), minecraft.level);
                testMannequin.setLocalOnly(true);
                testMannequin.setPos(minecraft.player.getX(), minecraft.player.getY(), minecraft.player.getZ());

                testMannequin.setProfileByName("GCJOJO");
                testMannequin.setPose(Pose.CROUCHING);

                minecraft.level.addEntity(testMannequin);
            }
            while (TOGGLE_GUI_PIVOT_KEY.consumeClick())
                GuiElement.DEBUG_DRAW_PIVOT_POINT = !GuiElement.DEBUG_DRAW_PIVOT_POINT;
            while (TOGGLE_GUI_BOUNDING_BOX_KEY.consumeClick())
                GuiElement.DEBUG_DRAW_BOUNDING_BOX = !GuiElement.DEBUG_DRAW_BOUNDING_BOX;
            while (TOGGLE_GUI_SCISSORS_KEY.consumeClick())
                GuiElement.DEBUG_DRAW_SCISSORS = !GuiElement.DEBUG_DRAW_SCISSORS;
        });

        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register((@Nullable LocalPlayer player) -> FadeManager.clearAllFade());

        LibLibNetwork.registerClientReceiver();

        LibLibRenderers.init();

        Mannequin.clientExecutor = Minecraft.getInstance();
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
