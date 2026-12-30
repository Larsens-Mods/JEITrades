package de.larsensmods.jeitrades.data.transformed;

import de.larsensmods.ddrvpcore.api.util.NumberProviderUtils;
import de.larsensmods.jeitrades.JEITradesMod;
import de.larsensmods.jeitrades.mixin.VillagerTradeAccessor;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;

import java.util.List;
import java.util.Optional;

public record TransformedVillagerTrade(ItemStackTemplate wants, Optional<ItemStackTemplate> additionalWants, ItemStackTemplate gives) {

    public void writeTo(FriendlyByteBuf buf) {
        buf.writeJsonWithCodec(ItemStackTemplate.CODEC, wants);
        buf.writeOptional(additionalWants, (b, template) -> b.writeJsonWithCodec(ItemStackTemplate.CODEC, template));
        buf.writeJsonWithCodec(ItemStackTemplate.CODEC, gives);
    }

    public static TransformedVillagerTrade readFrom(FriendlyByteBuf buf) {
        ItemStackTemplate wants = buf.readLenientJsonWithCodec(ItemStackTemplate.CODEC);
        Optional<ItemStackTemplate> additionalWants = buf.readOptional(b -> b.readLenientJsonWithCodec(ItemStackTemplate.CODEC));
        ItemStackTemplate gives = buf.readLenientJsonWithCodec(ItemStackTemplate.CODEC);

        return new TransformedVillagerTrade(wants, additionalWants, gives);
    }

    public static TransformedVillagerTrade fromVillagerTrade(VillagerTrade trade) {
        VillagerTradeAccessor accessor = (VillagerTradeAccessor) trade;

        ItemStackTemplate wants;
        Optional<ItemStackTemplate> additionalWants;
        ItemStackTemplate gives;

        wants = templateFromTradeCost(accessor.jeitrades$wants());
        if(accessor.jeitrades$additionalWants().isPresent()){
            additionalWants = Optional.of(templateFromTradeCost(accessor.jeitrades$additionalWants().get()));
        }else{
            additionalWants = Optional.empty();
        }
        gives = accessor.jeitrades$gives();

        return new TransformedVillagerTrade(wants, additionalWants, gives);
    }

    private static ItemStackTemplate templateFromTradeCost(TradeCost cost){
        int minCount = Math.max(NumberProviderUtils.minFromNumberProvider(cost.count().value()), 1);
        int maxCount = Math.min(NumberProviderUtils.maxFromNumberProvider(cost.count().value()), cost.item().value().getDefaultMaxStackSize());

        JEITradesMod.LOG.debug("Parsed data: item={}, count={} to {}", cost.item().getRegisteredName(), minCount, maxCount);
        if(minCount == maxCount) {
            return new ItemStackTemplate(cost.item(), minCount, DataComponentPatch.EMPTY);
        }else{
            ItemLore lore = new ItemLore(List.of(Component.translatable("jeitrades.villager.cost_range", minCount, maxCount)
                    .withStyle(style -> style.withColor(ChatFormatting.GRAY))));
            try {
                return new ItemStackTemplate(cost.item(), Math.max(minCount, maxCount), DataComponentPatch.builder().set(DataComponents.LORE, lore).build());
            }catch (IllegalStateException e){
                JEITradesMod.LOG.error("Encountered template creation error for:");
                JEITradesMod.LOG.error(" - Item: {}", cost.item());
                JEITradesMod.LOG.error(" - Count: {} to {}", minCount, maxCount);
                return new ItemStackTemplate(Items.STONE);
            }
        }
    }

}
