package com.bedrockskeleton.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagProvider;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

public class BedrockSkeletonDataGenerator extends FabricTagProvider<LootItemCondition> {

    public BedrockSkeletonDataGenerator(FabricDataGenerator dataGenerator) {
        super(dataGenerator, Registries.LOOT_CONDITION);
    }

    @Override
    protected void addTags() {
    }
}