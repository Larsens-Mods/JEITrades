package de.larsensmods.jeitrades.viewer;

import de.larsensmods.ddrvpcore.api.viewer.ICategoryRegistration;
import de.larsensmods.ddrvpcore.api.viewer.IRecipeEntryRegistration;
import de.larsensmods.ddrvpcore.api.viewer.IViewerPlugin;
import de.larsensmods.jeitrades.JEITradesMod;
import de.larsensmods.jeitrades.data.BarteringData;
import de.larsensmods.jeitrades.data.ClientDataStore;
import de.larsensmods.jeitrades.data.VillagerTradeData;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class JEITradesViewerPlugin implements IViewerPlugin {

    @Override
    public @NotNull Identifier pluginIdentifier() {
        return Identifier.fromNamespaceAndPath(JEITradesMod.MOD_ID, "trades");
    }

    @Override
    public void registerCategories(@NotNull ICategoryRegistration registration) {
        registration.registerCategory(new BarteringCategory());
        registration.registerCategory(new VillagerTradesCategory());
    }

    @Override
    public void registerRecipeEntries(@NotNull IRecipeEntryRegistration registration) {
        JEITradesMod.LOG.info("Registering trades recipes");

        VillagerTradeData villagerTradeData = ClientDataStore.VILLAGER_TRADE_DATA;
        if(villagerTradeData != null) {
            JEITradesMod.LOG.info("Trades data has been registered: {}", villagerTradeData.villagerProfessions().size());
        }else{
            JEITradesMod.LOG.warn("Trades data has not been registered");
        }
        VillagerTradesRecipeEntry.buildRecipes(villagerTradeData).forEach(registration::addRecipeEntry);

        BarteringData barteringData = ClientDataStore.BARTERING_DATA;
        if(barteringData != null) {
            JEITradesMod.LOG.info("Bartering data has been registered: {}", barteringData.entries().size());
        }else{
            JEITradesMod.LOG.warn("Bartering data has not been registered");
        }
        BarteringRecipeEntry.buildRecipes(barteringData).forEach(registration::addRecipeEntry);
    }
}
