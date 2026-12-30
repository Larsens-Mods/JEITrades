package de.larsensmods.jeitrades.viewer;

import de.larsensmods.ddrvpcore.api.viewer.IRecipeEntry;
import de.larsensmods.jeitrades.data.BarteringData;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class BarteringRecipeEntry implements IRecipeEntry {

    public static int totalWeight = 0;

    public static List<BarteringRecipeEntry> buildRecipes(BarteringData data) {
        if(data == null){
            return List.of();
        }
        List<BarteringRecipeEntry> recipes = new ArrayList<>();
        int newTotalWeight = 0;
        for(BarteringData.Entry entry : data.entries()){
            newTotalWeight += entry.weight();
            recipes.add(new BarteringRecipeEntry(entry));
        }
        totalWeight = newTotalWeight;
        return recipes;
    }

    //Implementation

    public final BarteringData.Entry entry;

    public BarteringRecipeEntry(BarteringData.Entry entry) {
        this.entry = entry;
    }

    public List<ItemStack> getOutputs() {
        List<ItemStack> outputs = new ArrayList<>();

        ItemStack stack = entry.item().create();
        if(entry.potionType().isPresent() && stack.getItem() instanceof PotionItem){
            stack.set(DataComponents.POTION_CONTENTS, new PotionContents(entry.potionType().get()));
        }
        if(entry.enchantmentOptions().isPresent()){
            if(Minecraft.getInstance().level != null) {
                for (ResourceKey<Enchantment> enchantmentKey : entry.enchantmentOptions().get()) {
                    Optional<Holder.Reference<Enchantment>> optionalEnchantmentReference = Minecraft.getInstance().level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(enchantmentKey);
                    if (optionalEnchantmentReference.isPresent()) {
                        Holder.Reference<Enchantment> holder = optionalEnchantmentReference.get();
                        for (int level = holder.value().getMinLevel(); level <= holder.value().getMaxLevel(); level++) {
                            ItemStack cloneStack = stack.copy();
                            cloneStack.enchant(holder, level);
                            outputs.add(cloneStack);
                        }
                    }
                }
            }
        }

        if(outputs.isEmpty()){
            outputs.add(stack);
        }

        return outputs;
    }

    public Component buildChanceText() {
        DecimalFormat decimalFormat = new DecimalFormat("#.00");
        return Component.literal(decimalFormat.format(((double) entry.weight() / totalWeight) * 100) + "%");
    }

    @Override
    public @NotNull Identifier category() {
        return BarteringCategory.BARTERING_CATEGORY;
    }

    @Override
    public @NotNull List<ItemLike> inputStacks() {
        return List.of(Items.GOLD_INGOT);
    }

    @Override
    public @NotNull List<ItemLike> resultStacks() {
        return getOutputs().stream().map(ItemStack::getItem).collect(Collectors.toList());
    }
}
