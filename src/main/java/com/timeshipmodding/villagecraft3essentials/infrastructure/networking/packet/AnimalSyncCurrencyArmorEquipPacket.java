package com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet;

import com.timeshipmodding.villagecraft3essentials.VillageCraft3Essentials;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.handler.client.AnimalCurrencyArmorClientHandler;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record AnimalSyncCurrencyArmorEquipPacket(boolean canEquip) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<AnimalSyncCurrencyArmorEquipPacket> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(VillageCraft3Essentials.MODID, "horse_sync_currency_armor_equip"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AnimalSyncCurrencyArmorEquipPacket> STREAM_CODEC = StreamCodec.of(
                    AnimalSyncCurrencyArmorEquipPacket::encode,
                    AnimalSyncCurrencyArmorEquipPacket::decode
            );

    public static void encode(FriendlyByteBuf buffer, AnimalSyncCurrencyArmorEquipPacket packet) {
        buffer.writeBoolean(packet.canEquip);
    }

    public static AnimalSyncCurrencyArmorEquipPacket decode(FriendlyByteBuf buffer) {
        return new AnimalSyncCurrencyArmorEquipPacket(buffer.readBoolean());
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(AnimalSyncCurrencyArmorEquipPacket message, IPayloadContext context) {
        context.enqueueWork(() -> AnimalCurrencyArmorClientHandler.setCanEquipState(message.canEquip));
    }
}