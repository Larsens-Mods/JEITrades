package de.larsensmods.jeitrades.networking;

import de.larsensmods.ddrvpcore.api.networking.Channel;
import de.larsensmods.jeitrades.JEITradesMod;
import de.larsensmods.jeitrades.data.BarteringData;
import de.larsensmods.jeitrades.data.ClientDataStore;
import de.larsensmods.jeitrades.data.VillagerTradeData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

public class TradesChannel extends Channel {

    public static final Identifier IDENTIFIER = Identifier.fromNamespaceAndPath(JEITradesMod.MOD_ID, "trades_sync");

    public static final TradesChannel INSTANCE = new TradesChannel(IDENTIFIER);

    private BarteringData barteringData = null;
    private VillagerTradeData tradeData = null;

    public TradesChannel(Identifier identifier) {
        super(identifier);
    }

    public void setBarteringData(BarteringData barteringData) {
        this.barteringData = barteringData;
    }

    public void setTradeData(VillagerTradeData tradeData) {
        this.tradeData = tradeData;
    }

    @Override
    public void receivedData(FriendlyByteBuf data) {
        boolean hasBartering = data.readBoolean();
        if(hasBartering){
            BarteringData receivedBartering = BarteringData.EMPTY.readFrom(data);
            ClientDataStore.storeBarteringData(receivedBartering);
        }
        boolean hasTrades = data.readBoolean();
        if(hasTrades){
            VillagerTradeData receivedTrades = VillagerTradeData.EMPTY.readFrom(data);
            ClientDataStore.storeVillagerTradeData(receivedTrades);
        }
    }

    @Override
    public void supplyDataTo(FriendlyByteBuf byteBuf) {
        boolean hasBartering = barteringData != null;
        boolean hasTrades = tradeData != null;

        byteBuf.writeBoolean(hasBartering);
        if(hasBartering){
            this.barteringData.writeTo(byteBuf);
        }

        byteBuf.writeBoolean(hasTrades);
        if(hasTrades){
            this.tradeData.writeTo(byteBuf);
        }

        JEITradesMod.LOG.info("Written Trades and Bartering data");
    }
}
