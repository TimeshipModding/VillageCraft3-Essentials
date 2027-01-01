package com.timeshipmodding.villagecraft3essentials.infrastructure.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public record KickCommandData(long villagecraftCityKickCooldown, long oasisKickCooldown, long swedishFurnitureStoreKickCooldown, long londonKickCooldown, long vantablackDemonsKickCooldown) {
    public static final Codec<KickCommandData> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.LONG.fieldOf("villagecraftcity_kick_cooldown").forGetter(KickCommandData::villagecraftCityKickCooldown),
                    Codec.LONG.fieldOf("oasis_kick_cooldown").forGetter(KickCommandData::oasisKickCooldown),
                    Codec.LONG.fieldOf("swedishfurniturestore_kick_cooldown").forGetter(KickCommandData::swedishFurnitureStoreKickCooldown),
                    Codec.LONG.fieldOf("london_kick_cooldown").forGetter(KickCommandData::londonKickCooldown),
                    Codec.LONG.fieldOf("vantablackdemons_kick_cooldown").forGetter(KickCommandData::vantablackDemonsKickCooldown)
            ).apply(instance, KickCommandData::new));

    public KickCommandData setVillageCraftCityKickCooldown(long currentTime) {
        return new KickCommandData(currentTime, oasisKickCooldown, swedishFurnitureStoreKickCooldown, londonKickCooldown, vantablackDemonsKickCooldown);
    }

    public KickCommandData setOasisKickCooldown(long currentTime) {
        return new KickCommandData(villagecraftCityKickCooldown, currentTime, swedishFurnitureStoreKickCooldown, londonKickCooldown, vantablackDemonsKickCooldown);
    }

    public KickCommandData setSwedishFurnitureStoreKickCooldown(long currentTime) {
        return new KickCommandData(villagecraftCityKickCooldown, oasisKickCooldown, currentTime, londonKickCooldown, vantablackDemonsKickCooldown);
    }

    public KickCommandData setLondonKickCooldown(long currentTime) {
        return new KickCommandData(villagecraftCityKickCooldown, oasisKickCooldown, swedishFurnitureStoreKickCooldown, currentTime, vantablackDemonsKickCooldown);
    }

    public KickCommandData setVantablackDemonsKickCooldown(long currentTime) {
        return new KickCommandData(villagecraftCityKickCooldown, oasisKickCooldown, swedishFurnitureStoreKickCooldown, londonKickCooldown, currentTime);
    }

    public KickCommandData resetVillageCraftCityKickCooldown() {
        return new KickCommandData(-1, oasisKickCooldown, swedishFurnitureStoreKickCooldown, londonKickCooldown, vantablackDemonsKickCooldown);
    }

    public KickCommandData resetOasisKickCooldown() {
        return new KickCommandData(villagecraftCityKickCooldown, -1, swedishFurnitureStoreKickCooldown, londonKickCooldown, vantablackDemonsKickCooldown);
    }

    public KickCommandData resetSwedishFurnitureStoreCooldown() {
        return new KickCommandData(villagecraftCityKickCooldown, oasisKickCooldown, -1, londonKickCooldown, vantablackDemonsKickCooldown);
    }

    public KickCommandData resetLondonKickCooldown() {
        return new KickCommandData(villagecraftCityKickCooldown, oasisKickCooldown, swedishFurnitureStoreKickCooldown, -1, vantablackDemonsKickCooldown);
    }

    public KickCommandData resetVantablackDemonsKickCooldown() {
        return new KickCommandData(villagecraftCityKickCooldown, oasisKickCooldown, swedishFurnitureStoreKickCooldown, londonKickCooldown, -1);
    }
}