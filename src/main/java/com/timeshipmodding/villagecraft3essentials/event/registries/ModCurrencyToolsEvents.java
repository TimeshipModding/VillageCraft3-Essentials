package com.timeshipmodding.villagecraft3essentials.event.registries;

import com.timeshipmodding.villagecraft3essentials.VillageCraft3Essentials;
import com.timeshipmodding.villagecraft3essentials.compat.luckperms.LuckpermsMethods;
import com.timeshipmodding.villagecraft3essentials.infrastructure.data.cache.LuckpermsTownGroupCache;
import com.timeshipmodding.villagecraft3essentials.infrastructure.interfacing.IHorseInventoryMenuEntity;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.handler.client.AnimalCurrencyArmorClientHandler;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.AnimalSyncCurrencyArmorEquipPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.config.ServerConfig;
import com.timeshipmodding.villagecraft3essentials.infrastructure.handler.item.AnimalArmorItemHandler;
import com.timeshipmodding.villagecraft3essentials.infrastructure.tags.registries.CommonItemTags;
import com.timeshipmodding.villagecraft3essentials.infrastructure.tags.registries.CompatItemTags;
import com.timeshipmodding.villagecraft3essentials.infrastructure.tags.registries.ModItemTags;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.inventory.HorseInventoryMenu;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@EventBusSubscriber(modid = VillageCraft3Essentials.MODID)
public class ModCurrencyToolsEvents {
    private static boolean cancelDamage = false;

    @SubscribeEvent
    public static void onPlayerLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (ModList.get().isLoaded("luckperms")) {
            if (event.getSide().isClient()) {
                return;
            }

            ItemStack stack = event.getItemStack();

            if (!(stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS))) {
                return;
            }

            boolean inVillageCraftCity = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get());
            boolean inOasis = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.OASIS_GROUP_NAME.get());
            boolean inSwedishFurnitureStore = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get());
            boolean inLondon = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.LONDON_GROUP_NAME.get());
            boolean inVantablackDemons = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get());

            if (inVillageCraftCity && !stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS)) {
                handleOnPlayerLeftClickBlock(event, stack);

            } else if (inOasis && !stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS)) {
                handleOnPlayerLeftClickBlock(event, stack);

            } else if (inSwedishFurnitureStore && !stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS)) {
                handleOnPlayerLeftClickBlock(event, stack);

            } else if (inLondon && !stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS)) {
                handleOnPlayerLeftClickBlock(event, stack);

            } else if (inVantablackDemons && !stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS)) {
                handleOnPlayerLeftClickBlock(event, stack);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (ModList.get().isLoaded("luckperms")) {
            ItemStack stack = event.getItemStack();

            if (stack.getItem() instanceof ArmorItem || !(stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS))) {
                return;
            }

            boolean inVillageCraftCity = false;
            boolean inOasis = false;
            boolean inSwedishFurnitureStore = false;
            boolean inLondon = false;
            boolean inVantablackDemons = false;

            if (event.getSide().isServer()) {
                inVillageCraftCity = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get());
                inOasis = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.OASIS_GROUP_NAME.get());
                inSwedishFurnitureStore = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get());
                inLondon = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.LONDON_GROUP_NAME.get());
                inVantablackDemons = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get());
            }

            else if (event.getSide().isClient()) {
                inVillageCraftCity = LuckpermsTownGroupCache.isInTownGroup(event.getEntity().getUUID(), ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get());
                inOasis = LuckpermsTownGroupCache.isInTownGroup(event.getEntity().getUUID(), ServerConfig.OASIS_GROUP_NAME.get());
                inSwedishFurnitureStore = LuckpermsTownGroupCache.isInTownGroup(event.getEntity().getUUID(), ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get());
                inLondon = LuckpermsTownGroupCache.isInTownGroup(event.getEntity().getUUID(), ServerConfig.LONDON_GROUP_NAME.get());
                inVantablackDemons = LuckpermsTownGroupCache.isInTownGroup(event.getEntity().getUUID(), ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get());
            }

            if (inVillageCraftCity && !stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS)) {
                handleOnPlayerRightClickBlock(event, stack);

            } else if (inOasis && !stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS)) {
                handleOnPlayerRightClickBlock(event, stack);

            } else if (inSwedishFurnitureStore && !stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS)) {
                handleOnPlayerRightClickBlock(event, stack);

            } else if (inLondon && !stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS)) {
                handleOnPlayerRightClickBlock(event, stack);

            } else if (inVantablackDemons && !stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS)) {
                handleOnPlayerRightClickBlock(event, stack);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (ModList.get().isLoaded("luckperms")) {
            ItemStack stack = event.getItemStack();

            if (event.getSide() == LogicalSide.CLIENT) {
                return;
            }

            if (!stack.is(CommonItemTags.TOOLS_FISHING_ROD)) {
                return;
            }

            if (!(stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS))) {
                return;
            }

            boolean inVillageCraftCity = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get());
            boolean inOasis = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.OASIS_GROUP_NAME.get());
            boolean inSwedishFurnitureStore = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get());
            boolean inLondon = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.LONDON_GROUP_NAME.get());
            boolean inVantablackDemons = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get());

            if (inVillageCraftCity && !stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS)) {
                handleOnPlayerRightClickItem(event, stack);

            } else if (inOasis && !stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS)) {
                handleOnPlayerRightClickItem(event, stack);

            } else if (inSwedishFurnitureStore && !stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS)) {
                handleOnPlayerRightClickItem(event, stack);

            } else if (inLondon && !stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS)) {
                handleOnPlayerRightClickItem(event, stack);

            } else if (inVantablackDemons && !stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS)) {
                handleOnPlayerRightClickItem(event, stack);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (ModList.get().isLoaded("luckperms")) {
            ItemStack stack = event.getItemStack();

            if (event.getSide().isClient()) {
                if (stack.getItem() instanceof AnimalArmorItem) {
                    if (!AnimalCurrencyArmorClientHandler.canEquip()) {
                        event.setCanceled(true);
                        event.setCancellationResult(InteractionResult.FAIL);
                    }
                }

                return;
            }

            if (event.getTarget() instanceof AbstractHorse && stack.getItem() instanceof AnimalArmorItem) {
                AnimalArmorItemHandler handler = event.getTarget().getCapability(ModEvents.ANIMAL_ARMOR_CAPABILITY);
                boolean canEquip = false;

                if (handler != null) {
                    canEquip = handler.canPlayerEquip(event.getEntity(), stack);
                }

                if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                    PacketDistributor.sendToPlayer(serverPlayer, new AnimalSyncCurrencyArmorEquipPacket(canEquip));
                    serverPlayer.getServer().tell(new TickTask(serverPlayer.getServer().getTickCount() + 1, () -> PacketDistributor.sendToPlayer(serverPlayer, new AnimalSyncCurrencyArmorEquipPacket(false))));
                }

                if (!canEquip) {
                    event.getEntity().displayClientMessage(Component.translatable("actionbar.villagecraft3essentials.armor_conversation_hint"), true);
                    event.getEntity().drop(stack.copy(), true);
                    stack.shrink(1);
                    event.setCancellationResult(InteractionResult.FAIL);
                    event.setCanceled(true);

                    if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                        List<SynchedEntityData.DataValue<?>> changes = event.getTarget().getEntityData().packDirty();

                        if (changes != null && !changes.isEmpty()) {
                            ClientboundSetEntityDataPacket packet = new ClientboundSetEntityDataPacket(event.getTarget().getId(), changes);
                            serverPlayer.connection.send(packet);
                        }
                    }

                } else {
                    if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                        serverPlayer.connection.send(new ClientboundSetCarriedItemPacket(serverPlayer.getInventory().selected));
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTickPost(PlayerTickEvent.Post event) {
        if (ModList.get().isLoaded("luckperms")) {
            if (event.getEntity().level().isClientSide()) {
                return;
            }

            if (event.getEntity().containerMenu instanceof HorseInventoryMenu horseInventoryMenu) {
                ItemStack stack = horseInventoryMenu.getSlot(1).getItem();

                if (!stack.isEmpty() && horseInventoryMenu instanceof IHorseInventoryMenuEntity iHorseInventoryMenuEntity) {
                    AnimalArmorItemHandler handler = iHorseInventoryMenuEntity.getEntity().getCapability(ModEvents.ANIMAL_ARMOR_CAPABILITY);

                    if (handler != null && !handler.canPlayerEquip(event.getEntity(), stack)) {
                        ItemStack stackToDrop = horseInventoryMenu.getSlot(1).remove(stack.getCount());
                        event.getEntity().drop(stackToDrop.copy(), true);
                        stackToDrop.shrink(1);
                        horseInventoryMenu.getSlot(0).setChanged();
                    }
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerAttack(AttackEntityEvent event) {
        if (ModList.get().isLoaded("luckperms")) {
            ItemStack stack = event.getEntity().getInventory().getSelected();

            if (event.getEntity().level().isClientSide) {
                return;
            }

            if (!(stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS))) {
                return;
            }

            boolean inVillageCraftCity = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get());
            boolean inOasis = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.OASIS_GROUP_NAME.get());
            boolean inSwedishFurnitureStore = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get());
            boolean inLondon = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.LONDON_GROUP_NAME.get());
            boolean inVantablackDemons = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get());

            if (inVillageCraftCity && !stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS)) {
                handleOnPlayerAttack(event, stack);

            } else if (inOasis && !stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS)) {
                handleOnPlayerAttack(event, stack);

            } else if (inSwedishFurnitureStore && !stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS)) {
                handleOnPlayerAttack(event, stack);

            } else if (inLondon && !stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS)) {
                handleOnPlayerAttack(event, stack);

            } else if (inVantablackDemons && !stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS)) {
                handleOnPlayerAttack(event, stack);
            }
        }
    }

    @SubscribeEvent
    public static void onEntityHurt(@NotNull LivingIncomingDamageEvent event) {
        if (ModList.get().isLoaded("luckperms")) {
            if (!event.getEntity().level().isClientSide) {
                if (cancelDamage) {
                    event.setCanceled(true);
                    cancelDamage = false;
                }

                if (event.getSource().getEntity() instanceof ServerPlayer player) {
                    ItemStack stack = player.getInventory().getSelected();

                    if (!(stack.is(CompatItemTags.VANILLA_BACKPORT_SPEARS)) && !(stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS) || stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS))) {
                        return;
                    }

                    boolean inVillageCraftCity = LuckpermsMethods.isInGroup(player, ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get());
                    boolean inOasis = LuckpermsMethods.isInGroup(player, ServerConfig.OASIS_GROUP_NAME.get());
                    boolean inSwedishFurnitureStore = LuckpermsMethods.isInGroup(player, ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get());
                    boolean inLondon = LuckpermsMethods.isInGroup(player, ServerConfig.LONDON_GROUP_NAME.get());
                    boolean inVantablackDemons = LuckpermsMethods.isInGroup(player, ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get());

                    if (inVillageCraftCity && !stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS)) {
                        handleOnEntityHurt(event, stack, player);

                    } else if (inOasis && !stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS)) {
                        handleOnEntityHurt(event, stack, player);

                    } else if (inSwedishFurnitureStore && !stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS)) {
                        handleOnEntityHurt(event, stack, player);

                    } else if (inLondon && !stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS)) {
                        handleOnEntityHurt(event, stack, player);

                    } else if (inVantablackDemons && !stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS)) {
                        handleOnEntityHurt(event, stack, player);
                    }
                }
            }
        }
    }

    public static void handleOnPlayerLeftClickBlock(PlayerInteractEvent.LeftClickBlock event, ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem) {
            event.getEntity().displayClientMessage(Component.translatable("actionbar.villagecraft3essentials.armor_conversation_hint"), true);

        } else {
            event.getEntity().displayClientMessage(Component.translatable("actionbar.villagecraft3essentials.tool_conversation_hint"), true);
        }

        event.getEntity().drop(stack.copy(), true);
        stack.shrink(1);
        event.setCanceled(true);
    }

    public static void handleOnPlayerRightClickBlock(PlayerInteractEvent.RightClickBlock event, ItemStack stack) {
        event.getEntity().displayClientMessage(Component.translatable("actionbar.villagecraft3essentials.tool_conversation_hint"), true);
        event.getEntity().drop(stack.copy(), true);
        stack.shrink(1);
        event.setCancellationResult(InteractionResult.FAIL);
        event.setCanceled(true);
    }

    public static void handleOnPlayerRightClickItem(PlayerInteractEvent.RightClickItem event, ItemStack stack) {
        event.getEntity().displayClientMessage(Component.translatable("actionbar.villagecraft3essentials.tool_conversation_hint"), true);
        event.getEntity().drop(stack.copy(), true);
        stack.shrink(1);
        event.setCancellationResult(InteractionResult.FAIL);
        event.setCanceled(true);
    }

    public static void handleOnPlayerAttack(AttackEntityEvent event, ItemStack stack) {
        if (stack.getItem() instanceof ArmorItem) {
            event.getEntity().displayClientMessage(Component.translatable("actionbar.villagecraft3essentials.armor_conversation_hint"), true);

        } else {
            event.getEntity().displayClientMessage(Component.translatable("actionbar.villagecraft3essentials.tool_conversation_hint"), true);
        }

        cancelDamage = true;
        event.getEntity().drop(stack.copy(), true);
        stack.shrink(1);
        event.setCanceled(true);
    }

    public static void handleOnEntityHurt(@NotNull LivingIncomingDamageEvent event, ItemStack stack, ServerPlayer player) {
        player.displayClientMessage(Component.translatable("actionbar.villagecraft3essentials.tool_conversation_hint"), true);
        player.drop(stack.copy(), true);
        stack.shrink(1);
        event.setCanceled(true);
    }
}