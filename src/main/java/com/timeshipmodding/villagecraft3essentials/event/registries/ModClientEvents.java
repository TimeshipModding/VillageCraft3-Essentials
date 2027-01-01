package com.timeshipmodding.villagecraft3essentials.event.registries;

import com.blackgear.platform.client.GameRendering;
import com.timeshipmodding.villagecraft3essentials.VillageCraft3Essentials;
import com.timeshipmodding.villagecraft3essentials.compat.aquaculture.AquaMethods;
import com.timeshipmodding.villagecraft3essentials.compat.aquaculture.registries.ModAquaRegistry;
import com.timeshipmodding.villagecraft3essentials.compat.vanillabackport.VanillaBackportMethods;
import com.timeshipmodding.villagecraft3essentials.content.block.registries.ModBlocks;
import com.timeshipmodding.villagecraft3essentials.content.entity.client.registries.ModEntities;
import com.timeshipmodding.villagecraft3essentials.content.entity.client.renderers.MoleRenderer;
import com.timeshipmodding.villagecraft3essentials.content.item.registries.ModItems;
import com.timeshipmodding.villagecraft3essentials.content.menu.registries.ModMenus;
import com.timeshipmodding.villagecraft3essentials.content.screen.AtmScreen;
import com.timeshipmodding.villagecraft3essentials.content.screen.WalletScreen;
import com.timeshipmodding.villagecraft3essentials.infrastructure.bakedmodels.GamblingChipBakedModel;
import com.timeshipmodding.villagecraft3essentials.infrastructure.config.ServerConfig;
import com.timeshipmodding.villagecraft3essentials.infrastructure.data.cache.DebugTownDataCache;
import com.timeshipmodding.villagecraft3essentials.infrastructure.data.cache.LuckpermsTownGroupCache;
import com.timeshipmodding.villagecraft3essentials.infrastructure.mixin.MouseHandlerMixinAccessor;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.wallet.OpenWalletMenuPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.tags.registries.ModItemTags;
import io.wispforest.accessories.api.client.AccessoriesRendererRegistry;
import io.wispforest.accessories.api.client.DefaultAccessoryRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.WidgetSprites;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.model.CompositeModel;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

@EventBusSubscriber(modid = VillageCraft3Essentials.MODID, value = Dist.CLIENT)
public class ModClientEvents {
    private static ImageButton walletButton;
    public static double savedX;
    public static double savedY;
    public static boolean shouldRestore = false;

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        EntityRenderers.register(ModEntities.MOLE.get(), MoleRenderer::new);

        if (ModList.get().isLoaded("aquaculture")) {
            AquaMethods.registerAquaFishingRodModelProperties(ModAquaRegistry.JADE_FISHING_ROD.get());
            AquaMethods.registerAquaFishingRodModelProperties(ModAquaRegistry.AMBER_FISHING_ROD.get());
            AquaMethods.registerAquaFishingRodModelProperties(ModAquaRegistry.SILICON_FISHING_ROD.get());
            AquaMethods.registerAquaFishingRodModelProperties(ModAquaRegistry.RUBY_FISHING_ROD.get());
        }

        if (ModList.get().isLoaded("vanillabackport") && ModList.get().isLoaded("platform")) {
            GameRendering.registerItemLikeRenderers(VanillaBackportMethods::itemLikeRendering);
        }

        event.enqueueWork(() -> {
            AccessoriesRendererRegistry.registerRenderer(ModItems.VILLAGECRAFTCITY_HAT_1.get(), DefaultAccessoryRenderer::new);
            AccessoriesRendererRegistry.registerRenderer(ModItems.VILLAGECRAFTCITY_HAT_2.get(), DefaultAccessoryRenderer::new);
            AccessoriesRendererRegistry.registerRenderer(ModItems.VILLAGECRAFTCITY_HAT_3.get(), DefaultAccessoryRenderer::new);
            AccessoriesRendererRegistry.registerRenderer(ModItems.VILLAGECRAFTCITY_NECKLACE_1.get(), DefaultAccessoryRenderer::new);
            AccessoriesRendererRegistry.registerRenderer(ModItems.OASIS_HAT_1.get(), DefaultAccessoryRenderer::new);
            AccessoriesRendererRegistry.registerRenderer(ModItems.LONDON_HAT_1.get(), DefaultAccessoryRenderer::new);
            AccessoriesRendererRegistry.registerRenderer(ModItems.LONDON_HAT_2.get(), DefaultAccessoryRenderer::new);
            AccessoriesRendererRegistry.registerRenderer(ModItems.PROPELLER_HAT.get(), DefaultAccessoryRenderer::new);
        });

    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.ATM_MENU.get(), AtmScreen::new);
        event.register(ModMenus.WALLET_MENU.get(), WalletScreen::new);
    }

    @SubscribeEvent
    public static void addItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();

        if (stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS)) {
            if(Screen.hasShiftDown()) {
                if (stack.getItem() instanceof ArmorItem) {
                    event.getToolTip().add(Component.translatable("tooltips.villagecraft3essentials.armor_conversation_hint"));

                } else {
                    event.getToolTip().add(Component.translatable("tooltips.villagecraft3essentials.tool_conversation_hint"));
                }

            } else {
                event.getToolTip().add(Component.translatable("tooltips.villagecraft3essentials.press_shift"));
            }
        }
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof InventoryScreen inventoryScreen) {
            WidgetSprites WALLET_BUTTON_SPRITES = new WidgetSprites(
                    ResourceLocation.fromNamespaceAndPath(VillageCraft3Essentials.MODID, "widget/wallet_button"),
                    ResourceLocation.fromNamespaceAndPath(VillageCraft3Essentials.MODID, "widget/wallet_button_highlighted")
            );

            walletButton = new ImageButton(inventoryScreen.getGuiLeft() + 132, inventoryScreen.getGuiTop() + 61, 20, 18, WALLET_BUTTON_SPRITES, (button) -> {
                PacketDistributor.sendToServer(new OpenWalletMenuPacket());
            });

            event.addListener(walletButton);

        }

        if (shouldRestore && event.getScreen() instanceof InventoryScreen) {
            Minecraft minecraft = Minecraft.getInstance();
            org.lwjgl.glfw.GLFW.glfwSetCursorPos(minecraft.getWindow().getWindow(), savedX, savedY);
            MouseHandlerMixinAccessor accessor = (MouseHandlerMixinAccessor) minecraft.mouseHandler;
            accessor.setXPos(savedX);
            accessor.setYPos(savedY);
            shouldRestore = false;
        }
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (event.getScreen() instanceof InventoryScreen inventoryScreen) {
            GuiGraphics graphics = event.getGuiGraphics();
            graphics.blitSprite(ResourceLocation.fromNamespaceAndPath(VillageCraft3Essentials.MODID, "wallet_icon"), inventoryScreen.getGuiLeft() + 134, inventoryScreen.getGuiTop() + 62, 16, 16);
            walletButton.setX(inventoryScreen.getGuiLeft() + 132);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onRenderNameTag(RenderNameTagEvent event) {
        LocalPlayer viewer = Minecraft.getInstance().player;

        if (ServerConfig.ENABLE_WAR_SYSTEM_FEATURES.get() && ServerConfig.ENABLE_NAME_TAG_HIDING.get()) {
            if (LuckpermsTownGroupCache.isInTownGroup(viewer.getUUID(), ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get())) {
                disableNameTagRenderingOnLuckpermsGroup(event, ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get());

            } else if (LuckpermsTownGroupCache.isInTownGroup(viewer.getUUID(), ServerConfig.OASIS_GROUP_NAME.get())) {
                disableNameTagRenderingOnLuckpermsGroup(event, ServerConfig.OASIS_GROUP_NAME.get());

            } else if (LuckpermsTownGroupCache.isInTownGroup(viewer.getUUID(), ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get())) {
                disableNameTagRenderingOnLuckpermsGroup(event, ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get());

            } else if (LuckpermsTownGroupCache.isInTownGroup(viewer.getUUID(), ServerConfig.LONDON_GROUP_NAME.get())) {
                disableNameTagRenderingOnLuckpermsGroup(event, ServerConfig.LONDON_GROUP_NAME.get());

            } else if (LuckpermsTownGroupCache.isInTownGroup(viewer.getUUID(), ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get())) {
                disableNameTagRenderingOnLuckpermsGroup(event, ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get());
            }
        }
    }

    @SubscribeEvent
    public static void onClientPlayerNetwork(ClientPlayerNetworkEvent.LoggingOut event) {
        LuckpermsTownGroupCache.clear();
    }

    @SubscribeEvent
    public static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        ModelResourceLocation stateLoc = BlockModelShaper.stateToModelLocation(ModBlocks.OASIS_GAMBLING_CHIPS.get().defaultBlockState());

        if (event.getModels().get(stateLoc) instanceof CompositeModel.Baked composite) {
            event.getModels().put(stateLoc, new GamblingChipBakedModel(composite));
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRenderOverlay(CustomizeGuiOverlayEvent.DebugText event) {
        List<String> town = event.getLeft();
        String townName = DebugTownDataCache.getTown();

        if (!townName.isEmpty()) {
            town.add("");
            town.add("[VillageCraft 3 Essentials] Town: " + townName);
        }
    }

    private static void disableNameTagRenderingOnLuckpermsGroup(RenderNameTagEvent event, String groupName) {
        if (event.getEntity() instanceof AbstractClientPlayer player) {
            if (!LuckpermsTownGroupCache.isInTownGroup(player.getUUID(), groupName)) {
                event.setCanRender(TriState.FALSE);
            }
        }
    }
}