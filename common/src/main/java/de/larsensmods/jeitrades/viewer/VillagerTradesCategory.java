package de.larsensmods.jeitrades.viewer;

import de.larsensmods.ddrvpcore.api.viewer.ICategory;
import de.larsensmods.ddrvpcore.api.viewer.ui.ArrowWidget;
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

public class VillagerTradesCategory implements ICategory<VillagerTradesRecipeEntry> {

    public static final Identifier TRADES_CATEGORY = Identifier.fromNamespaceAndPath(JEITradesMod.MOD_ID, "trades_category");

    @Override
    public @NotNull Identifier categoryIdentifier() {
        return TRADES_CATEGORY;
    }

    @Override
    public @NotNull Class<VillagerTradesRecipeEntry> contentClass() {
        return VillagerTradesRecipeEntry.class;
    }

    @Override
    public @NotNull Component categoryTitle() {
        return Component.translatable("jeitrades.villager.title");
    }

    @Override
    public @NotNull ItemLike categoryIconItem() {
        return Items.EMERALD;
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
    public List<IRecipeWidget> setupEntry(VillagerTradesRecipeEntry entry) {
        List<IRecipeWidget> widgets = new ArrayList<>();

        widgets.add(new SlotWidget(10, 10).addStacks(entry.poiBlock.create()).addTooltip(entry.professionName).setInput());
        widgets.add(new SlotWidget(44, 10).addStacks(entry.wants.withCount(Math.min(entry.wants.count(), entry.wants.getMaxStackSize())).create()).setInput());
        entry.additionalWants.ifPresent(template -> widgets.add(new SlotWidget(68, 10).addStacks(template.create()).setInput()));

        widgets.add(new SlotWidget(120, 10).addStacks(entry.gives.create()).setOutput());

        widgets.add(new ArrowWidget(90, 9));
        widgets.add(new LabelWidget(30, 13, entry.levelDisplay));

        return widgets;
    }
}
