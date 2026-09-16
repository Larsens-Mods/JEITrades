package de.larsensmods.jeitrades.util;

import de.larsensmods.jeitrades.JEITradesMod;
import net.minecraft.world.level.storage.loot.providers.number.ints.BinomialDistributionGenerator;
import net.minecraft.world.level.storage.loot.providers.number.ints.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.ints.UniformGenerator;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;

public class NumberProviderUtils {

    public static int minFromNumberProvider(ContextIntProvider provider){
        switch (provider) {
            case ConstantValue constant -> {
                return (int) constant.value();
            }
            case BinomialDistributionGenerator ignored -> {
                return 0;
            }
            case UniformGenerator uniform -> {
                return minFromNumberProvider(uniform.min().value());
            }
            default -> {
                JEITradesMod.LOG.warn("Found unsupported loot item function number provider type (min): {}", provider.getClass().getName());
                return Integer.MIN_VALUE;
            }
        }
    }

    public static int maxFromNumberProvider(ContextIntProvider provider){
        switch (provider) {
            case ConstantValue constant -> {
                return (int) constant.value();
            }
            case BinomialDistributionGenerator binomial -> {
                return maxFromNumberProvider(binomial.n().value());
            }
            case UniformGenerator uniform -> {
                return minFromNumberProvider(uniform.max().value());
            }
            default -> {
                JEITradesMod.LOG.warn("Found unsupported loot item function number provider type (max): {}", provider.getClass().getName());
                return Integer.MAX_VALUE;
            }
        }
    }

}
