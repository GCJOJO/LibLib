package io.github.gcjojo.liblib.neoforge;

import io.github.gcjojo.liblib.LibLib;
import io.github.gcjojo.liblib.LibLibClient;
import io.github.gcjojo.liblib.events.LibLibEvents;
import io.github.gcjojo.liblib.neoforge.utils.NeoForgePlayerDataManager;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.incendo.cloud.SenderMapper;
import org.incendo.cloud.execution.ExecutionCoordinator;
import org.incendo.cloud.neoforge.NeoForgeServerCommandManager;

@Mod(LibLib.MOD_ID)
public final class LibLibNeoForge {

    public LibLibNeoForge() {
        // Run our common setup.
        LibLib.init();
        LibLib.setPlayerDataManager(new NeoForgePlayerDataManager());

        NeoForgeServerCommandManager<CommandSourceStack> commandManager =
                new NeoForgeServerCommandManager<>(ExecutionCoordinator.simpleCoordinator(), SenderMapper.identity());

        LibLib.registerCommands(commandManager);
    }

    @Mod(value = LibLib.MOD_ID, dist = Dist.CLIENT)
    public static class ClientModEntryForge {
        public ClientModEntryForge() {
            LibLibClient.initClient();

            NeoForge.EVENT_BUS.register(new ClientEventHandler());
        }
    }

    public static class ClientEventHandler {
        @SubscribeEvent
        public void onRenderFrame(RenderFrameEvent.Pre event) {
            LibLibEvents.PRE_FRAME_RENDER.invoker().onPreFrameRender(event.getPartialTick());
        }
    }
}
