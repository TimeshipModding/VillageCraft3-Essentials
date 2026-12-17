package com.timeshipmodding.villagecraft3essentials.compat.vanillabackport.event.registries;

import com.blackgear.vanillabackport.common.level.entities.mob.animal.nautilus.AbstractNautilus;
import com.blackgear.vanillabackport.common.level.inventory.NautilusInventoryMenu;
import com.blackgear.vanillabackport.common.level.items.NautilusArmorItem;
import com.blackgear.vanillabackport.common.registries.entities.ModEntityTypes;
import com.timeshipmodding.villagecraft3essentials.compat.bluemap.event.registries.ModBluemapEvents;
import com.timeshipmodding.villagecraft3essentials.event.registries.ModEvents;
import com.timeshipmodding.villagecraft3essentials.infrastructure.handler.item.AnimalArmorItemHandler;
import com.timeshipmodding.villagecraft3essentials.infrastructure.interfacing.INautilusInventoryMenuEntity;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.handler.client.AnimalCurrencyArmorClientHandler;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.AnimalSyncCurrencyArmorEquipPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public class ModVanillaBackportEvents {
    public static void registerEvents(IEventBus modEventBus) {
        NeoForge.EVENT_BUS.register(ModVanillaBackportEvents.class);
        modEventBus.addListener(ModVanillaBackportEvents::registerCapabilities);
    }

    @SubscribeEvent
    public static void onPlayerEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (ModList.get().isLoaded("luckperms")) {
            ItemStack stack = event.getItemStack();

            if (event.getSide().isClient()) {
                if (ModList.get().isLoaded("vanillabackport") && stack.getItem() instanceof NautilusArmorItem) {
                    if (!AnimalCurrencyArmorClientHandler.canEquip()) {
                        event.setCanceled(true);
                        event.setCancellationResult(InteractionResult.FAIL);
                    }
                }

                return;
            }

            if ( ModList.get().isLoaded("vanillabackport") && event.getTarget() instanceof AbstractNautilus && stack.getItem() instanceof NautilusArmorItem) {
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

            if (ModList.get().isLoaded("vanillabackport") && event.getEntity().containerMenu instanceof NautilusInventoryMenu nautilusInventoryMenu) {
                ItemStack stack = nautilusInventoryMenu.getSlot(1).getItem();

                if (!stack.isEmpty() && nautilusInventoryMenu instanceof INautilusInventoryMenuEntity iNautilusInventoryMenuEntity) {
                    AnimalArmorItemHandler handler = iNautilusInventoryMenuEntity.getEntity().getCapability(ModEvents.ANIMAL_ARMOR_CAPABILITY);

                    if (handler != null && !handler.canPlayerEquip(event.getEntity(), stack)) {
                        ItemStack stackToDrop = nautilusInventoryMenu.getSlot(1).remove(stack.getCount());
                        event.getEntity().drop(stackToDrop.copy(), true);
                        stackToDrop.shrink(1);
                        nautilusInventoryMenu.getSlot(0).setChanged();
                    }
                }
            }
        }
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        if (ModList.get().isLoaded("vanillabackport")) {
            event.registerEntity(
                    ModEvents.ANIMAL_ARMOR_CAPABILITY,
                    ModEntityTypes.NAUTILUS.get(),
                    (entity, context) -> new AnimalArmorItemHandler()
            );
        }
    }
}