package io.github.gcjojo.liblib;

import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.platform.Platform;
import dev.architectury.registry.client.keymappings.KeyMappingRegistry;
import io.github.gcjojo.liblib.client.ClientCameraManager;
import io.github.gcjojo.liblib.client.FadeManager;
import io.github.gcjojo.liblib.client.compat.DistantHorizonsCompat;
import io.github.gcjojo.liblib.client.entities.LibLibRenderers;
import io.github.gcjojo.liblib.client.gui.TestGui;
import io.github.gcjojo.liblib.client.gui.elements.GuiElement;
import io.github.gcjojo.liblib.entity.Mannequin;
import io.github.gcjojo.liblib.events.LibLibEvents;
import io.github.gcjojo.liblib.network.LibLibNetwork;
import io.github.gcjojo.liblib.tween.TweenManager;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public class LibLibClient {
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

    public static void initClient() {
        KeyMappingRegistry.register(TEST_SCREEN_KEY);
        KeyMappingRegistry.register(TOGGLE_GUI_PIVOT_KEY);
        KeyMappingRegistry.register(TOGGLE_GUI_BOUNDING_BOX_KEY);
        KeyMappingRegistry.register(TOGGLE_GUI_SCISSORS_KEY);

        ClientTickEvent.CLIENT_POST.register(minecraft -> {
            ClientCameraManager.tick();

            if (Platform.isModLoaded("distanthorizons")) DistantHorizonsCompat.tick(minecraft);

            while (TEST_SCREEN_KEY.consumeClick()) {
                minecraft.setScreen(new TestGui(Component.literal("Test GUI")));
            }
            while (TOGGLE_GUI_PIVOT_KEY.consumeClick())
                GuiElement.DEBUG_DRAW_PIVOT_POINT = !GuiElement.DEBUG_DRAW_PIVOT_POINT;
            while (TOGGLE_GUI_BOUNDING_BOX_KEY.consumeClick())
                GuiElement.DEBUG_DRAW_BOUNDING_BOX = !GuiElement.DEBUG_DRAW_BOUNDING_BOX;
            while (TOGGLE_GUI_SCISSORS_KEY.consumeClick())
                GuiElement.DEBUG_DRAW_SCISSORS = !GuiElement.DEBUG_DRAW_SCISSORS;
        });

        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register((@Nullable LocalPlayer player) -> FadeManager.clearAllFade());
        LibLibEvents.PRE_FRAME_RENDER.register(deltaTracker -> TweenManager.updateSequences(deltaTracker.getGameTimeDeltaTicks(), TweenManager.TweenSide.CLIENT));
        LibLibNetwork.registerClientReceiver();
        LibLibRenderers.init();
        Mannequin.clientExecutor = Minecraft.getInstance();
    }
}
