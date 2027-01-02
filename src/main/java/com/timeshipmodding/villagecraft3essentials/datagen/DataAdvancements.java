package com.timeshipmodding.villagecraft3essentials.datagen;

import com.timeshipmodding.villagecraft3essentials.content.item.registries.ModItems;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementType;
import net.minecraft.advancements.critereon.InventoryChangeTrigger;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.advancements.AdvancementSubProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.data.AdvancementProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.function.Consumer;

public class DataAdvancements implements AdvancementProvider.AdvancementGenerator {

    @Override
    public void generate(HolderLookup.Provider registries, Consumer<AdvancementHolder> saver, ExistingFileHelper existingFileHelper) {
        Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder("minecraft:story/iron_tools"))
                .display(
                        new ItemStack(ModItems.JADE.get()),
                        Component.translatable("advancements.villagecraft3essentials.story.mine_jade.title"),
                        Component.translatable("advancements.villagecraft3essentials.story.mine_jade.description"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false)
                .addCriterion("jade", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.JADE.get()))
                .save(saver, ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "story/mine_jade"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder("minecraft:story/iron_tools"))
                .display(
                        new ItemStack(ModItems.AMBER.get()),
                        Component.translatable("advancements.villagecraft3essentials.story.mine_amber.title"),
                        Component.translatable("advancements.villagecraft3essentials.story.mine_amber.description"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false)
                .addCriterion("amber", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.AMBER.get()))
                .save(saver, ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "story/mine_amber"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder("minecraft:story/iron_tools"))
                .display(
                        new ItemStack(ModItems.SILICON.get()),
                        Component.translatable("advancements.villagecraft3essentials.story.mine_silicon.title"),
                        Component.translatable("advancements.villagecraft3essentials.story.mine_silicon.description"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false)
                .addCriterion("silicon", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SILICON.get()))
                .save(saver, ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "story/mine_silicon"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder("minecraft:story/iron_tools"))
                .display(
                    new ItemStack(ModItems.RUBY.get()),
                    Component.translatable("advancements.villagecraft3essentials.story.mine_ruby.title"),
                    Component.translatable("advancements.villagecraft3essentials.story.mine_ruby.description"),
                    null,
                    AdvancementType.TASK,
                    true,
                    true,
                    false)
                .addCriterion("ruby", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.RUBY.get()))
                .save(saver, ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "story/mine_ruby"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder("villagecraft3essentials:story/mine_jade"))
                .display(
                        new ItemStack(ModItems.JADE_CHESTPLATE.get()),
                        Component.translatable("advancements.villagecraft3essentials.story.shiny_jade_gear.title"),
                        Component.translatable("advancements.villagecraft3essentials.story.shiny_jade_gear.description"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false)
                .addCriterion("jade_helmet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.JADE_HELMET.get()))
                .addCriterion("jade_chestplate", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.JADE_CHESTPLATE.get()))
                .addCriterion("jade_leggings", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.JADE_LEGGINGS.get()))
                .addCriterion("jade_boots", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.JADE_BOOTS.get()))
                .requirements(AdvancementRequirements.Strategy.OR)
                .save(saver, ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "story/shiny_jade_gear"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder("villagecraft3essentials:story/mine_amber"))
                .display(
                        new ItemStack(ModItems.AMBER_CHESTPLATE.get()),
                        Component.translatable("advancements.villagecraft3essentials.story.shiny_amber_gear.title"),
                        Component.translatable("advancements.villagecraft3essentials.story.shiny_amber_gear.description"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false)
                .addCriterion("amber_helmet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.AMBER_HELMET.get()))
                .addCriterion("amber_chestplate", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.AMBER_CHESTPLATE.get()))
                .addCriterion("amber_leggings", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.AMBER_LEGGINGS.get()))
                .addCriterion("amber_boots", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.AMBER_BOOTS.get()))
                .requirements(AdvancementRequirements.Strategy.OR)
                .save(saver, ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "shiny_amber_gear"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder("villagecraft3essentials:story/mine_silicon"))
                .display(
                        new ItemStack(ModItems.SILICON_CHESTPLATE.get()),
                        Component.translatable("advancements.villagecraft3essentials.story.shiny_silicon_gear.title"),
                        Component.translatable("advancements.villagecraft3essentials.story.shiny_silicon_gear.description"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false)
                .addCriterion("silicon_helmet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SILICON_HELMET.get()))
                .addCriterion("silicon_chestplate", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SILICON_CHESTPLATE.get()))
                .addCriterion("silicon_leggings", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SILICON_LEGGINGS.get()))
                .addCriterion("silicon_boots", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.SILICON_BOOTS.get()))
                .requirements(AdvancementRequirements.Strategy.OR)
                .save(saver, ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "story/shiny_silicon_gear"), existingFileHelper);

        Advancement.Builder.advancement()
                .parent(AdvancementSubProvider.createPlaceholder("villagecraft3essentials:story/mine_ruby"))
                .display(
                        new ItemStack(ModItems.RUBY_CHESTPLATE.get()),
                        Component.translatable("advancements.villagecraft3essentials.story.shiny_ruby_gear.title"),
                        Component.translatable("advancements.villagecraft3essentials.story.shiny_ruby_gear.description"),
                        null,
                        AdvancementType.TASK,
                        true,
                        true,
                        false)
                .addCriterion("ruby_helmet", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.RUBY_HELMET.get()))
                .addCriterion("ruby_chestplate", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.RUBY_CHESTPLATE.get()))
                .addCriterion("ruby_leggings", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.RUBY_LEGGINGS.get()))
                .addCriterion("ruby_boots", InventoryChangeTrigger.TriggerInstance.hasItems(ModItems.RUBY_BOOTS.get()))
                .requirements(AdvancementRequirements.Strategy.OR)
                .save(saver, ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "story/shiny_ruby_gear"), existingFileHelper);
    }
}