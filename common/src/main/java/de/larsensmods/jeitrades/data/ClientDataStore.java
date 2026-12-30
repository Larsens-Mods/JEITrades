package de.larsensmods.jeitrades.data;

import de.larsensmods.ddrvpcore.api.cache.DataCache;

public final class ClientDataStore {

    public static VillagerTradeData VILLAGER_TRADE_DATA = null;
    public static BarteringData BARTERING_DATA = null;

    public static void storeVillagerTradeData(VillagerTradeData data){
        VILLAGER_TRADE_DATA = data;
        DataCache.writeCache(data);
    }

    public static void storeBarteringData(BarteringData data){
        BARTERING_DATA = data;
        DataCache.writeCache(data);
    }

}
