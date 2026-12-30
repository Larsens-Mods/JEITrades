package de.larsensmods.jeitrades;

import de.larsensmods.jeitrades.networking.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

@Mod(JEITradesMod.MOD_ID)
public class JEITradesModNeoForge {

    public JEITradesModNeoForge(IEventBus eventBus) {
        JEITradesMod.preInit();
        JEITradesMod.init();
    }

    @EventBusSubscriber
    public static class ServerStartHandlerGameBus {

        static boolean loaded = false;

        @SubscribeEvent
        public static void onServerStarted(ServerStartedEvent event) {
            if(!loaded) {
                JEITradesMod.onWorldLoaded(event.getServer());
                loaded = true;
            }
        }

    }

}