package de.larsensmods.jeitrades.viewer;

import de.larsensmods.ddrvpcore.api.viewer.ICategory;
import de.larsensmods.ddrvpcore.api.viewer.ui.IRecipeWidget;
import de.larsensmods.ddrvpcore.api.viewer.ui.LabelWidget;
import de.larsensmods.ddrvpcore.api.viewer.ui.SlotWidget;
import de.larsensmods.jeitrades.JEITradesMod;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class BarteringCategory implements ICategory<BarteringRecipeEntry> {

    public static final Identifier BARTERING_CATEGORY = Identifier.fromNamespaceAndPath(JEITradesMod.MOD_ID, "bartering_category");

    @Override
    public @NotNull Identifier categoryIdentifier() {
        return BARTERING_CATEGORY;
    }

    @Override
    public @NotNull Class<BarteringRecipeEntry> contentClass() {
        return BarteringRecipeEntry.class;
    }

    @Override
    public @NotNull Component categoryTitle() {
        return Component.translatable("jeitrades.bartering.title");
    }

    @Override
    public @NotNull ItemLike categoryIconItem() {
        return Items.GOLD_INGOT;
    }

    @Override
    public int getWidth() {
        return 156;
    }

    @Override
    public int getHeight() {
        return 36;
    }

    @Override
    public List<IRecipeWidget> setupEntry(BarteringRecipeEntry entry) {
        List<Component> outTooltip = new ArrayList<>();
        if(entry.entry.minCount() != entry.entry.maxCount()){
            outTooltip.add(Component.translatable("jeitrades.bartering.count_range", entry.entry.minCount(), entry.entry.maxCount()));
        }else if(entry.entry.minCount() != 1){
            outTooltip.add(Component.translatable("jeitrades.bartering.count", entry.entry.minCount()));
        }

        List<IRecipeWidget> widgets = new ArrayList<>();

        widgets.add(new SlotWidget(10, 10).addStacks(new ItemStack(Items.GOLD_INGOT)).setInput());
        widgets.add(new SlotWidget(44, 10).addStacks(entry.getOutputs()).addTooltip(outTooltip).setOutput());
        widgets.add(new LabelWidget(85, 13, entry.buildChanceText()));

        return widgets;
    }
}
