package com.timeshipmodding.villagecraft3essentials.event.registries;

import com.timeshipmodding.villagecraft3essentials.VillageCraft3Essentials;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.DebugTownPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.AnimalSyncCurrencyArmorEquipPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.LuckpermsTownGroupPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.wallet.OpenWalletMenuPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.atm.*;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.atm.button.AtmRandomConvertButtonPressedPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.atm.button.AtmSyncSlotPositionsPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.atm.button.AtmToolConvertButtonPressedPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.wallet.CloseWalletMenuPacket;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = VillageCraft3Essentials.MODID)
public class ModNetworkingEvents {
    @SubscribeEvent
    private static void registerPackets(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(VillageCraft3Essentials.MODID).versioned("1.0.0");

        // playToClient
        registrar.playToClient(
                AtmRandomConversionRatesPacket.TYPE,
                AtmRandomConversionRatesPacket.STREAM_CODEC,
                AtmRandomConversionRatesPacket::handle);
        registrar.playToClient(
                DebugTownPacket.TYPE,
                DebugTownPacket.STREAM_CODEC,
                DebugTownPacket::handle);
        registrar.playToClient(
                LuckpermsTownGroupPacket.TYPE,
                LuckpermsTownGroupPacket.STREAM_CODEC,
                LuckpermsTownGroupPacket::handle);

        // playToServer
        registrar.playToServer(
                AtmSwitchTabPacket.TYPE,
                AtmSwitchTabPacket.STREAM_CODEC,
                AtmSwitchTabPacket::handle);
        registrar.playToServer(
                AtmRandomConvertButtonPressedPacket.TYPE,
                AtmRandomConvertButtonPressedPacket.STREAM_CODEC,
                AtmRandomConvertButtonPressedPacket::handle);
        registrar.playToClient(
                AtmSyncSlotPositionsPacket.TYPE,
                AtmSyncSlotPositionsPacket.STREAM_CODEC,
                AtmSyncSlotPositionsPacket::handle);
        registrar.playToServer(
                AtmToolConvertButtonPressedPacket.TYPE,
                AtmToolConvertButtonPressedPacket.STREAM_CODEC,
                AtmToolConvertButtonPressedPacket::handle);
        registrar.playToServer(
                OpenWalletMenuPacket.TYPE,
                OpenWalletMenuPacket.STREAM_CODEC,
                OpenWalletMenuPacket::handle);
        registrar.playToServer(
                CloseWalletMenuPacket.TYPE,
                CloseWalletMenuPacket.STREAM_CODEC,
                CloseWalletMenuPacket::handle);

        // playBidirectional
        registrar.playBidirectional(
                AnimalSyncCurrencyArmorEquipPacket.TYPE,
                AnimalSyncCurrencyArmorEquipPacket.STREAM_CODEC,
                AnimalSyncCurrencyArmorEquipPacket::handle);
    }
}