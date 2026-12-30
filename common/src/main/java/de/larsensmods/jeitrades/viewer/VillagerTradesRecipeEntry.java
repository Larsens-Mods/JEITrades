package de.larsensmods.jeitrades.viewer;

import de.larsensmods.ddrvpcore.api.viewer.IRecipeEntry;
import de.larsensmods.jeitrades.JEITradesMod;
import de.larsensmods.jeitrades.data.VillagerTradeData;
import de.larsensmods.jeitrades.data.transformed.TransformedVillagerTrade;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public class VillagerTradesRecipeEntry implements IRecipeEntry {

    public static List<VillagerTradesRecipeEntry> buildRecipes(VillagerTradeData data) {
        JEITradesMod.LOG.info("Building VillagerTrades recipes");

        if(data == null) {
            JEITradesMod.LOG.warn("VillagerTrades data is null");
            return Collections.emptyList();
        }

        List<VillagerTradesRecipeEntry> recipes = new ArrayList<>();

        //Wandering Trader
        ItemStackTemplate traderPoiBlock = ItemStackTemplate.fromNonEmptyStack(Items.LEAD.getDefaultInstance());
        Component traderProfession = Component.translatable("entity.minecraft.wandering_trader");
        //Buys
        for(TransformedVillagerTrade trade : data.wanderingBuy().trades()){
            recipes.add(new VillagerTradesRecipeEntry(traderPoiBlock, trade.wants(), trade.additionalWants(), trade.gives(), Component.literal("B"), traderProfession, true));
        }
        //Sells Common
        for(TransformedVillagerTrade trade : data.wanderingSellCommon().trades()){
            recipes.add(new VillagerTradesRecipeEntry(traderPoiBlock, trade.wants(), trade.additionalWants(), trade.gives(), Component.literal("C"), traderProfession, true));
        }
        //Sells Uncommon
        for(TransformedVillagerTrade trade : data.wanderingSellUncommon().trades()){
            recipes.add(new VillagerTradesRecipeEntry(traderPoiBlock, trade.wants(), trade.additionalWants(), trade.gives(), Component.literal("U"), traderProfession, true));
        }

        //Professions
        for(VillagerTradeData.ProfessionData profession : data.villagerProfessions()){
            Component professionName = profession.name();
            ItemStackTemplate professionPoiBlock = profession.poiBlock();
            for(int level : profession.tradeSetsByLevel().keySet()){
                Identifier trade = profession.tradeSetsByLevel().get(level);
                if(data.villagerTradeSets().containsKey(trade)){
                    for(TransformedVillagerTrade tradeData : data.villagerTradeSets().get(trade).trades()){
                        recipes.add(new VillagerTradesRecipeEntry(professionPoiBlock, tradeData.wants(), tradeData.additionalWants(), tradeData.gives(), Component.translatable("jeitrades.villager.level_" + level), professionName, false));
                    }
                }
            }
        }

        return recipes;
    }

    //Implementation

    public final ItemStackTemplate poiBlock, wants, gives;
    public final Optional<ItemStackTemplate> additionalWants;
    public final Component levelDisplay, professionName;
    public final boolean isTrader;

    public VillagerTradesRecipeEntry(ItemStackTemplate poiBlock, ItemStackTemplate wants, Optional<ItemStackTemplate> additionalWants, ItemStackTemplate gives, Component levelDisplay, Component professionName, boolean isTrader) {
        this.poiBlock = poiBlock;
        this.wants = wants;
        this.additionalWants = additionalWants;
        this.gives = gives;
        this.levelDisplay = levelDisplay;
        this.professionName = professionName;
        this.isTrader = isTrader;
    }

    @Override
    public @NotNull Identifier category() {
        return VillagerTradesCategory.TRADES_CATEGORY;
    }

    @Override
    public @NotNull List<ItemLike> inputStacks() {
        List<ItemLike> inputs = new ArrayList<>();
        inputs.add(poiBlock.item().value());
        inputs.add(wants.item().value());
        additionalWants.ifPresent(template -> inputs.add(template.item().value()));

        if(isTrader){
            inputs.add(Items.WANDERING_TRADER_SPAWN_EGG);
        }else{
            inputs.add(Items.VILLAGER_SPAWN_EGG);
        }
        return inputs;
    }

    @Override
    public @NotNull List<ItemLike> resultStacks() {
        return List.of(gives.item().value());
    }
}
