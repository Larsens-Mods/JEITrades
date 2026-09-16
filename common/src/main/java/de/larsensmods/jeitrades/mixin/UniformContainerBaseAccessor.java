package de.larsensmods.jeitrades.mixin;

import net.minecraft.world.level.storage.loot.entries.SingleEntryContainerBase;
import net.minecraft.world.level.storage.loot.entries.UniformContainerBase;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin(UniformContainerBase.class)
public interface UniformContainerBaseAccessor {

    @Accessor("weight")
    int jeitrades$weight();

}
