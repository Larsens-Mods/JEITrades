package de.larsensmods.jeitrades.data.transformed;

import de.larsensmods.jeitrades.JEITradesMod;
import de.larsensmods.jeitrades.mixin.VillagerTradeAccessor;
import de.larsensmods.jeitrades.util.NumberProviderUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;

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
        var provider = cost.count().value();
        int min = NumberProviderUtils.minFromNumberProvider(provider);
        int max = NumberProviderUtils.maxFromNumberProvider(provider);

        if(min == max){
            int count = min > 0 ? min : 1;
            JEITradesMod.LOG.debug("Parsed data: item={}, count={}", cost.item().getRegisteredName(), count);
            return new ItemStackTemplate(cost.item(), count, DataComponentPatch.EMPTY);
        }

        int count = max == Integer.MAX_VALUE ? 1 : Math.max(1, max);
        count = Math.min(count, cost.item().value().getDefaultMaxStackSize());

        Component priceRange = (min == Integer.MIN_VALUE || max == Integer.MAX_VALUE)
                ? Component.translatable("jeitrades.villager.price_varies")
                : Component.translatable("jeitrades.villager.price_range", min, max);
        priceRange = priceRange.copy().withStyle(style -> style.withColor(ChatFormatting.YELLOW).withItalic(false));

        JEITradesMod.LOG.debug("Parsed data: item={}, count={} (varies {}-{})", cost.item().getRegisteredName(), count, min, max);
        return new ItemStackTemplate(cost.item(), count, DataComponentPatch.builder()
                .set(DataComponents.LORE, new ItemLore(List.of(priceRange)))
                .build());
    }

}
