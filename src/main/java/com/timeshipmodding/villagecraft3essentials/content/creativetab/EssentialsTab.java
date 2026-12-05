package com.timeshipmodding.villagecraft3essentials.content.creativetab;

import com.teammetallurgy.aquaculture.init.AquaItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import vectorwing.farmersdelight.common.registry.ModItems;

import static net.minecraft.world.item.Items.*;
import static com.timeshipmodding.villagecraft3essentials.compat.aquaculture.registries.ModAquaRegistry.*;
import static com.timeshipmodding.villagecraft3essentials.compat.farmersdelight.registries.ModFDRegistry.*;
import static com.timeshipmodding.villagecraft3essentials.compat.creategoggles.registries.ModCGRegistry.*;
import static com.timeshipmodding.villagecraft3essentials.compat.vanillabackport.registries.ModVanillaBackportRegistry.*;

import static com.timeshipmodding.villagecraft3essentials.content.item.registries.ModItems.*;
import static com.timeshipmodding.villagecraft3essentials.content.block.registries.ModBlocks.*;

import static com.timeshipmodding.villagecraft3essentials.VillageCraft3Essentials.MODID;

public class EssentialsTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ESSENTIALS_TAB = CREATIVE_MODE_TABS.register("essentials_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("creativemodetab.villagecraft3essentials.essentialstab"))
            .icon(() -> new ItemStack(DIAMOND_CORE))
            .displayItems((parameters, pOutput) -> {
                pOutput.accept(Blocks.DIAMOND_BLOCK);
                pOutput.accept(JADE_BLOCK);
                pOutput.accept(AMBER_BLOCK);
                pOutput.accept(SILICON_BLOCK);
                pOutput.accept(RUBY_BLOCK);
                pOutput.accept(Blocks.DIAMOND_ORE);
                pOutput.accept(Blocks.DEEPSLATE_DIAMOND_ORE);
                pOutput.accept(JADE_ORE);
                pOutput.accept(DEEPSLATE_JADE_ORE);
                pOutput.accept(AMBER_ORE);
                pOutput.accept(DEEPSLATE_AMBER_ORE);
                pOutput.accept(SILICON_ORE);
                pOutput.accept(DEEPSLATE_SILICON_ORE);
                pOutput.accept(RUBY_ORE);
                pOutput.accept(DEEPSLATE_RUBY_ORE);
                pOutput.accept(WHITE_ATM);
                pOutput.accept(LIGHT_GRAY_ATM);
                pOutput.accept(GRAY_ATM);
                pOutput.accept(BLACK_ATM);
                pOutput.accept(BROWN_ATM);
                pOutput.accept(RED_ATM);
                pOutput.accept(ORANGE_ATM);
                pOutput.accept(YELLOW_ATM);
                pOutput.accept(LIME_ATM);
                pOutput.accept(GREEN_ATM);
                pOutput.accept(CYAN_ATM);
                pOutput.accept(LIGHT_BLUE_ATM);
                pOutput.accept(BLUE_ATM);
                pOutput.accept(PURPLE_ATM);
                pOutput.accept(MAGENTA_ATM);
                pOutput.accept(PINK_ATM);
                pOutput.accept(DIAMOND_CORE);
                pOutput.accept(JADE_CORE);
                pOutput.accept(AMBER_CORE);
                pOutput.accept(SILICON_CORE);
                pOutput.accept(RUBY_CORE);
                pOutput.accept(DIAMOND_SHOVEL);
                pOutput.accept(DIAMOND_PICKAXE);
                pOutput.accept(DIAMOND_AXE);
                pOutput.accept(DIAMOND_HOE);
                pOutput.accept(DIAMOND_SWORD);

                if (ModList.get().isLoaded("vanillabackport")) {
                    pOutput.accept(com.blackgear.vanillabackport.common.registries.items.ModItems.DIAMOND_SPEAR.get());
                }

                if (ModList.get().isLoaded("archers")) {
                    pOutput.accept(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("archers", "diamond_spear")));
                }

                if (ModList.get().isLoaded("farmersdelight")) {
                    pOutput.accept(ModItems.DIAMOND_KNIFE.get());
                }

                if (ModList.get().isLoaded("aquaculture")) {
                    pOutput.accept(AquaItems.DIAMOND_FISHING_ROD.get());
                    pOutput.accept(AquaItems.DIAMOND_FILLET_KNIFE.get());
                    pOutput.accept(AquaItems.DIAMOND_HOOK.get());
                }

                pOutput.accept(JADE_SHOVEL);
                pOutput.accept(JADE_PICKAXE);
                pOutput.accept(JADE_AXE);
                pOutput.accept(JADE_HOE);
                pOutput.accept(JADE_SWORD);

                if (ModList.get().isLoaded("vanillabackport")) {
                    pOutput.accept(JADE_BACKPORT_SPEAR.get());
                }

                if (ModList.get().isLoaded("archers")) {
                    pOutput.accept(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "jade_spear")));
                }

                if (ModList.get().isLoaded("farmersdelight")) {
                    pOutput.accept(JADE_KNIFE.get());
                }

                if (ModList.get().isLoaded("aquaculture")) {
                    pOutput.accept(JADE_FISHING_ROD.get());
                    pOutput.accept(JADE_FILLET_KNIFE.get());
                    pOutput.accept(JADE_HOOK.get());
                }

                pOutput.accept(AMBER_SHOVEL);
                pOutput.accept(AMBER_PICKAXE);
                pOutput.accept(AMBER_AXE);
                pOutput.accept(AMBER_HOE);
                pOutput.accept(AMBER_SWORD);

                if (ModList.get().isLoaded("vanillabackport")) {
                    pOutput.accept(AMBER_BACKPORT_SPEAR.get());
                }

                if (ModList.get().isLoaded("archers")) {
                    pOutput.accept(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "amber_spear")));
                }

                if (ModList.get().isLoaded("farmersdelight")) {
                    pOutput.accept(AMBER_KNIFE.get());
                }

                if (ModList.get().isLoaded("aquaculture")) {
                    pOutput.accept(AMBER_FISHING_ROD.get());
                    pOutput.accept(AMBER_FILLET_KNIFE.get());
                    pOutput.accept(AMBER_HOOK.get());
                }

                pOutput.accept(SILICON_SHOVEL);
                pOutput.accept(SILICON_PICKAXE);
                pOutput.accept(SILICON_AXE);
                pOutput.accept(SILICON_HOE);
                pOutput.accept(SILICON_SWORD);

                if (ModList.get().isLoaded("vanillabackport")) {
                    pOutput.accept(SILICON_BACKPORT_SPEAR.get());
                }

                if (ModList.get().isLoaded("archers")) {
                    pOutput.accept(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "silicon_spear")));
                }

                if (ModList.get().isLoaded("farmersdelight")) {
                    pOutput.accept(SILICON_KNIFE.get());
                }

                if (ModList.get().isLoaded("aquaculture")) {
                    pOutput.accept(SILICON_FISHING_ROD.get());
                    pOutput.accept(SILICON_FILLET_KNIFE.get());
                    pOutput.accept(SILICON_HOOK.get());
                }

                pOutput.accept(RUBY_SHOVEL);
                pOutput.accept(RUBY_PICKAXE);
                pOutput.accept(RUBY_AXE);
                pOutput.accept(RUBY_HOE);
                pOutput.accept(RUBY_SWORD);

                if (ModList.get().isLoaded("vanillabackport")) {
                    pOutput.accept(RUBY_BACKPORT_SPEAR.get());
                }

                if (ModList.get().isLoaded("archers")) {
                    pOutput.accept(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("villagecraft3essentials", "ruby_spear")));
                }

                if (ModList.get().isLoaded("farmersdelight")) {
                    pOutput.accept(RUBY_KNIFE.get());
                }

                if (ModList.get().isLoaded("aquaculture")) {
                    pOutput.accept(RUBY_FISHING_ROD.get());
                    pOutput.accept(RUBY_FILLET_KNIFE.get());
                    pOutput.accept(RUBY_HOOK.get());
                }

                pOutput.accept(DIAMOND_HELMET);

                if (ModList.get().isLoaded("creategoggles")) {
                    pOutput.accept(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("creategoggles", "goggle_diamond_helmet")));
                }

                pOutput.accept(DIAMOND_CHESTPLATE);

                if (ModList.get().isLoaded("creategoggles")) {
                    pOutput.accept(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("creategoggles", "diamond_backtank")));
                }

                pOutput.accept(DIAMOND_LEGGINGS);
                pOutput.accept(DIAMOND_BOOTS);
                pOutput.accept(DIAMOND_HORSE_ARMOR);

                if (ModList.get().isLoaded("vanillabackport")) {
                    pOutput.accept(com.blackgear.vanillabackport.common.registries.items.ModItems.DIAMOND_NAUTILUS_ARMOR.get());
                }

                pOutput.accept(JADE_HELMET);

                if (ModList.get().isLoaded("creategoggles")) {
                    pOutput.accept(GOGGLE_JADE_HELMET.get());
                }

                pOutput.accept(JADE_CHESTPLATE);

                if (ModList.get().isLoaded("creategoggles")) {
                    pOutput.accept(JADE_BACKTANK);
                }

                pOutput.accept(JADE_LEGGINGS);
                pOutput.accept(JADE_BOOTS);
                pOutput.accept(JADE_HORSE_ARMOR);

                if (ModList.get().isLoaded("vanillabackport")) {
                    pOutput.accept(JADE_NAUTILUS_ARMOR.get());
                }

                pOutput.accept(AMBER_HELMET);

                if (ModList.get().isLoaded("creategoggles")) {
                    pOutput.accept(GOGGLE_AMBER_HELMET.get());
                }

                pOutput.accept(AMBER_CHESTPLATE);

                if (ModList.get().isLoaded("creategoggles")) {
                    pOutput.accept(AMBER_BACKTANK);
                }

                pOutput.accept(AMBER_LEGGINGS);
                pOutput.accept(AMBER_BOOTS);
                pOutput.accept(AMBER_HORSE_ARMOR);

                if (ModList.get().isLoaded("vanillabackport")) {
                    pOutput.accept(AMBER_NAUTILUS_ARMOR.get());
                }

                pOutput.accept(SILICON_HELMET);

                if (ModList.get().isLoaded("creategoggles")) {
                    pOutput.accept(GOGGLE_SILICON_HELMET.get());
                }

                pOutput.accept(SILICON_CHESTPLATE);

                if (ModList.get().isLoaded("creategoggles")) {
                    pOutput.accept(SILICON_BACKTANK);
                }

                pOutput.accept(SILICON_LEGGINGS);
                pOutput.accept(SILICON_BOOTS);
                pOutput.accept(SILICON_HORSE_ARMOR);

                if (ModList.get().isLoaded("vanillabackport")) {
                    pOutput.accept(SILICON_NAUTILUS_ARMOR.get());
                }

                pOutput.accept(RUBY_HELMET);

                if (ModList.get().isLoaded("creategoggles")) {
                    pOutput.accept(GOGGLE_RUBY_HELMET.get());
                }

                pOutput.accept(RUBY_CHESTPLATE);

                if (ModList.get().isLoaded("creategoggles")) {
                    pOutput.accept(RUBY_BACKTANK);
                }

                pOutput.accept(RUBY_LEGGINGS);
                pOutput.accept(RUBY_BOOTS);
                pOutput.accept(RUBY_HORSE_ARMOR);

                if (ModList.get().isLoaded("vanillabackport")) {
                    pOutput.accept(RUBY_NAUTILUS_ARMOR.get());
                }

                pOutput.accept(POLICE_BATON);
                pOutput.accept(WORM_ON_A_STICK);
                pOutput.accept(WORM);
                pOutput.accept(COOKED_WORM);
                pOutput.accept(DIAMOND);
                pOutput.accept(JADE);
                pOutput.accept(AMBER);
                pOutput.accept(SILICON);
                pOutput.accept(RUBY);
                pOutput.accept(CRACKED_DIAMOND);
                pOutput.accept(CRACKED_JADE);
                pOutput.accept(CRACKED_AMBER);
                pOutput.accept(CRACKED_SILICON);
                pOutput.accept(CRACKED_RUBY);
                pOutput.accept(MOLE_SPAWN_EGG);
                pOutput.accept(PROPELLER_HAT);
                pOutput.accept(VILLAGECRAFTCITY_HAT_1);
                pOutput.accept(VILLAGECRAFTCITY_HAT_2);
                pOutput.accept(VILLAGECRAFTCITY_HAT_3);
                pOutput.accept(VILLAGECRAFTCITY_NECKLACE_1);
                pOutput.accept(OASIS_HAT_1);
                pOutput.accept(OASIS_DEED_1);
                pOutput.accept(OASIS_DEED_2);
                pOutput.accept(OASIS_DEED_3);
                pOutput.accept(OASIS_DEED_4);
                pOutput.accept(OASIS_GAMBLING_CHIP_1);
                pOutput.accept(OASIS_GAMBLING_CHIP_2);
                pOutput.accept(OASIS_GAMBLING_CHIP_3);
                pOutput.accept(OASIS_GAMBLING_CHIP_4);
                pOutput.accept(SWEDISH_FURNITURE_STORE_BLAHAJ);
                pOutput.accept(LONDON_HAT_1);
                pOutput.accept(LONDON_HAT_2);
            }).build());
}