package de.larsensmods.jeitrades.mixin;

import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.trading.TradeCost;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.providers.number.floats.ContextFloatProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;
import java.util.Optional;

@Mixin(VillagerTrade.class)
public interface VillagerTradeAccessor {

    @Accessor("wants")
    TradeCost jeitrades$wants();

    @Accessor("additionalWants")
    Optional<TradeCost> jeitrades$additionalWants();

    @Accessor("gives")
    ItemStackTemplate jeitrades$gives();

    @Accessor("merchantPredicate")
    Optional<LootItemCondition> jeitrades$merchantPredicate();

    @Accessor("maxUses")
    Holder<ContextIntProvider> jeitrades$maxUses();

    @Accessor("reputationDiscount")
    Holder<ContextFloatProvider> jeitrades$reputationDiscount();

    @Accessor("xp")
    Holder<ContextIntProvider> jeitrades$xp();

    @Accessor("doubleTradePriceEnchantments")
    Optional<HolderSet<Enchantment>> jeitrades$doubleTradePriceEnchantments();

}
