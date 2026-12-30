package de.larsensmods.jeitrades;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

public class JEITradesModFabric implements ModInitializer, PreLaunchEntrypoint {
    
    @Override
    public void onInitialize() {
        JEITradesMod.init();

        ServerLevelEvents.LOAD.register((server, level) -> JEITradesMod.onWorldLoaded(server));
    }

    @Override
    public void onPreLaunch() {
        JEITradesMod.preInit();
    }
}
