package com.timeshipmodding.villagecraft3essentials.event.registries;

import  com.timeshipmodding.villagecraft3essentials.VillageCraft3Essentials;
import com.timeshipmodding.villagecraft3essentials.compat.aquaculture.AquaMethods;
import com.timeshipmodding.villagecraft3essentials.compat.aquaculture.registries.ModAquaRegistry;
import com.timeshipmodding.villagecraft3essentials.compat.bluemap.BlueMapMethods;
import com.timeshipmodding.villagecraft3essentials.compat.dcintegration.DiscordIntegrationMethods;
import com.timeshipmodding.villagecraft3essentials.compat.luckperms.LuckpermsMethods;
import com.timeshipmodding.villagecraft3essentials.content.command.DiscordLinkPlayerCommand;
import com.timeshipmodding.villagecraft3essentials.content.block.registries.ModBlocks;
import com.timeshipmodding.villagecraft3essentials.content.command.RefreshLuckpermsTownGroupsCommand;
import com.timeshipmodding.villagecraft3essentials.content.command.SpawnCommand;
import com.timeshipmodding.villagecraft3essentials.content.command.vantablackdemons.*;
import com.timeshipmodding.villagecraft3essentials.content.command.swedishfurniturestore.*;
import com.timeshipmodding.villagecraft3essentials.content.command.london.*;
import com.timeshipmodding.villagecraft3essentials.content.command.oasis.*;
import com.timeshipmodding.villagecraft3essentials.content.command.removecooldown.*;
import com.timeshipmodding.villagecraft3essentials.content.command.tpa.*;
import com.timeshipmodding.villagecraft3essentials.content.command.villagecraftcity.*;
import com.timeshipmodding.villagecraft3essentials.content.command.warscore.*;
import com.timeshipmodding.villagecraft3essentials.infrastructure.config.ServerConfig;
import com.timeshipmodding.villagecraft3essentials.infrastructure.data.CoreRespawnData;
import com.timeshipmodding.villagecraft3essentials.infrastructure.data.attachment.registries.ModDataAttachments;
import com.timeshipmodding.villagecraft3essentials.infrastructure.data.JailAndPardonCommandData;
import com.timeshipmodding.villagecraft3essentials.infrastructure.data.saveddata.SpawnSavedData;
import com.timeshipmodding.villagecraft3essentials.infrastructure.data.saveddata.WarPointsSavedData;
import com.timeshipmodding.villagecraft3essentials.infrastructure.handler.item.AnimalArmorItemHandler;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.DebugTownPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.LuckpermsTownGroupPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.networking.packet.atm.AtmRandomConversionRatesPacket;
import com.timeshipmodding.villagecraft3essentials.infrastructure.data.saveddata.AtmRandomConversionRatesSavedData;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.EntityCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.server.command.ConfigCommand;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@EventBusSubscriber(modid = VillageCraft3Essentials.MODID)
public class ModEvents {
    public static final Map<UUID, TeleportCommandsData> pendingTeleports = new HashMap<>();
    public static final Map<UUID, TpaCommandData> pendingTPAs = new HashMap<>();
    public record TeleportCommandsData(ServerLevel serverLevel, int ticksLeft, Vec3 startPos, int[] destination, Component teleportMessage) {}
    public record TpaCommandData(ServerLevel serverLevel, int ticksLeft, Vec3 startPos, ServerPlayer targetPlayer, ServerPlayer requestingPlayer, Component targetPlayerMessage, Component requestingPlayerMessage, String teleportType) {}
    private static final List<CoreRespawnData> PENDING_CORE_RESPAWNS = new ArrayList<>();
    public static final EntityCapability<AnimalArmorItemHandler, Void> ANIMAL_ARMOR_CAPABILITY = EntityCapability.createVoid(ResourceLocation.fromNamespaceAndPath(VillageCraft3Essentials.MODID, "horse_armor_handler"), AnimalArmorItemHandler.class);

    @SubscribeEvent
    public static void onCommandsRegister(RegisterCommandsEvent event) {
        new VillageCraftCityBlacklistCommand(event.getDispatcher());
        new VillageCraftCityGetRoleplayItemCommand(event.getDispatcher(), event.getBuildContext());
        new VillageCraftCityJailCommand(event.getDispatcher());
        new VillageCraftCityKickCommand(event.getDispatcher());
        new VillageCraftCityPardonCommand(event.getDispatcher());
        new VillageCraftCityRemoveJailCommand(event.getDispatcher());
        new VillageCraftCityRemoveSpawnCommand(event.getDispatcher());
        new VillageCraftCitySetJailCommand(event.getDispatcher());
        new VillageCraftCitySetSpawnCommand(event.getDispatcher());
        new VillageCraftCitySpawnCommand(event.getDispatcher());
        new VillageCraftCityWhitelistCommand(event.getDispatcher());
        new OasisBlacklistCommand(event.getDispatcher());
        new OasisGetRoleplayItemCommand(event.getDispatcher(), event.getBuildContext());
        new OasisJailCommand(event.getDispatcher());
        new OasisKickCommand(event.getDispatcher());
        new OasisPardonCommand(event.getDispatcher());
        new OasisRemoveJailCommand(event.getDispatcher());
        new OasisRemoveSpawnCommand(event.getDispatcher());
        new OasisSetJailCommand(event.getDispatcher());
        new OasisSetSpawnCommand(event.getDispatcher());
        new OasisSpawnCommand(event.getDispatcher());
        new OasisWhitelistCommand(event.getDispatcher());
        new SwedishFurnitureStoreBlacklistCommand(event.getDispatcher());
        new SwedishFurnitureStoreGetRoleplayItemCommand(event.getDispatcher(), event.getBuildContext());
        new SwedishFurnitureStoreJailCommand(event.getDispatcher());
        new SwedishFurnitureStoreKickCommand(event.getDispatcher());
        new SwedishFurnitureStorePardonCommand(event.getDispatcher());
        new SwedishFurnitureStoreRemoveJailCommand(event.getDispatcher());
        new SwedishFurnitureStoreRemoveSpawnCommand(event.getDispatcher());
        new SwedishFurnitureStoreSetJailCommand(event.getDispatcher());
        new SwedishFurnitureStoreSetSpawnCommand(event.getDispatcher());
        new SwedishFurnitureStoreSpawnCommand(event.getDispatcher());
        new SwedishFurnitureStoreWhitelistCommand(event.getDispatcher());
        new LondonBlacklistCommand(event.getDispatcher());
        new LondonGetRoleplayItemCommand(event.getDispatcher(), event.getBuildContext());
        new LondonJailCommand(event.getDispatcher());
        new LondonKickCommand(event.getDispatcher());
        new LondonPardonCommand(event.getDispatcher());
        new LondonRemoveJailCommand(event.getDispatcher());
        new LondonRemoveSpawnCommand(event.getDispatcher());
        new LondonSetJailCommand(event.getDispatcher());
        new LondonSetSpawnCommand(event.getDispatcher());
        new LondonSpawnCommand(event.getDispatcher());
        new LondonWhitelistCommand(event.getDispatcher());
        new VantablackDemonsBlacklistCommand(event.getDispatcher());
        new VantablackDemonsGetRoleplayItemCommand(event.getDispatcher(), event.getBuildContext());
        new VantablackDemonsJailCommand(event.getDispatcher());
        new VantablackDemonsKickCommand(event.getDispatcher());
        new VantablackDemonsPardonCommand(event.getDispatcher());
        new VantablackDemonsRemoveJailCommand(event.getDispatcher());
        new VantablackDemonsRemoveSpawnCommand(event.getDispatcher());
        new VantablackDemonsSetJailCommand(event.getDispatcher());
        new VantablackDemonsSetSpawnCommand(event.getDispatcher());
        new VantablackDemonsSpawnCommand(event.getDispatcher());
        new VantablackDemonsWhitelistCommand(event.getDispatcher());
        new SpawnCommand(event.getDispatcher());
        new TpacceptCommand(event.getDispatcher());
        new TpaCommand(event.getDispatcher());
        new TpadenyCommand(event.getDispatcher());
        new TpahereCommand(event.getDispatcher());
        new CompletedMissionsGetCommand(event.getDispatcher());
        new CompletedMissionsResetCommand(event.getDispatcher());
        new ToggleWarScoreGainingCommand(event.getDispatcher());
        new WarScoreAddCommand(event.getDispatcher());
        new WarScoreGetCommand(event.getDispatcher());
        new WarScoreRemoveCommand(event.getDispatcher());
        new WarScoreResetCommand(event.getDispatcher());
        new RemoveCooldownJailCommand(event.getDispatcher());
        new RemoveCooldownKickCommand(event.getDispatcher());
        new RefreshLuckpermsTownGroupsCommand(event.getDispatcher());

        if (ModList.get().isLoaded("dcintegration")) {
            new DiscordLinkPlayerCommand(event.getDispatcher());
        }

        ConfigCommand.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onPlayerJoined(OnDatapackSyncEvent event) {
        if (event.getPlayer() instanceof ServerPlayer player) {
            MinecraftServer server = player.getServer();

            if (server != null) {
                int[] diamondToJade = AtmRandomConversionRatesSavedData.getData(server).getDiamondToJade();
                int[] diamondToAmber = AtmRandomConversionRatesSavedData.getData(server).getDiamondToAmber();
                int[] diamondToSilicon = AtmRandomConversionRatesSavedData.getData(server).getDiamondToSilicon();
                int[] diamondToRuby = AtmRandomConversionRatesSavedData.getData(server).getDiamondToRuby();
                int[] jadeToDiamond = AtmRandomConversionRatesSavedData.getData(server).getJadeToDiamond();
                int[] jadeToAmber = AtmRandomConversionRatesSavedData.getData(server).getJadeToAmber();
                int[] jadeToSilicon = AtmRandomConversionRatesSavedData.getData(server).getJadeToSilicon();
                int[] jadeToRuby = AtmRandomConversionRatesSavedData.getData(server).getJadeToRuby();
                int[] amberToDiamond = AtmRandomConversionRatesSavedData.getData(server).getAmberToDiamond();
                int[] amberToJade = AtmRandomConversionRatesSavedData.getData(server).getAmberToJade();
                int[] amberToSilicon = AtmRandomConversionRatesSavedData.getData(server).getAmberToSilicon();
                int[] amberToRuby = AtmRandomConversionRatesSavedData.getData(server).getAmberToRuby();
                int[] siliconToDiamond = AtmRandomConversionRatesSavedData.getData(server).getSiliconToDiamond();
                int[] siliconToJade = AtmRandomConversionRatesSavedData.getData(server).getSiliconToJade();
                int[] siliconToAmber = AtmRandomConversionRatesSavedData.getData(server).getSiliconToAmber();
                int[] siliconToRuby = AtmRandomConversionRatesSavedData.getData(server).getSiliconToRuby();
                int[] rubyToDiamond = AtmRandomConversionRatesSavedData.getData(server).getRubyToDiamond();
                int[] rubyToJade = AtmRandomConversionRatesSavedData.getData(server).getRubyToJade();
                int[] rubyToAmber = AtmRandomConversionRatesSavedData.getData(server).getRubyToAmber();
                int[] rubyToSilicon = AtmRandomConversionRatesSavedData.getData(server).getRubyToSilicon();

                if (diamondToJade != null && diamondToJade.length > 0) {
                    PacketDistributor.sendToPlayer(player, new AtmRandomConversionRatesPacket(diamondToJade, diamondToAmber, diamondToSilicon, diamondToRuby, jadeToDiamond, jadeToAmber, jadeToSilicon, jadeToRuby, amberToDiamond, amberToJade, amberToSilicon, amberToRuby, siliconToDiamond, siliconToJade, siliconToAmber, siliconToRuby, rubyToDiamond, rubyToJade, rubyToAmber, rubyToSilicon));
                }
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }

        ServerPlayer player = (ServerPlayer) event.getEntity();
        UUID uuid = player.getUUID();

        // Manage spawn command teleports
        if (pendingTeleports.containsKey(uuid)) {
            TeleportCommandsData teleportCommandsData = pendingTeleports.get(uuid);

            if (distanceToPlayerXZCoordinates(player, teleportCommandsData.startPos.x, teleportCommandsData.startPos.z) > 0.25 && teleportCommandsData.ticksLeft <= 50) {
                player.sendSystemMessage(Component.literal("Teleport cancelled: you moved.").withStyle(ChatFormatting.RED));
                pendingTeleports.remove(uuid);
                return;
            }

            if (teleportCommandsData.ticksLeft <= 0) {
                int[] destination = teleportCommandsData.destination;
                player.teleportTo(teleportCommandsData.serverLevel, destination[0] + 0.5, destination[1], destination[2] + 0.5, destination[3], destination[4]);
                player.sendSystemMessage(teleportCommandsData.teleportMessage);
                pendingTeleports.remove(uuid);

            } else {
                if (teleportCommandsData.ticksLeft % 20 == 0) {
                    player.displayClientMessage(Component.literal("Teleporting in " + (teleportCommandsData.ticksLeft / 20) + "...").withStyle(ChatFormatting.GOLD), true);
                }

                pendingTeleports.put(uuid, new TeleportCommandsData(teleportCommandsData.serverLevel, teleportCommandsData.ticksLeft - 1, teleportCommandsData.startPos, teleportCommandsData.destination, teleportCommandsData.teleportMessage));
            }
        }

        // Manage tpa and tpa command teleports
        if (pendingTPAs.containsKey(uuid)) {
            TpaCommandData teleportCommandsData = pendingTPAs.get(uuid);

            if (Objects.equals(teleportCommandsData.teleportType, "tpa")) {
                if (distanceToPlayerXZCoordinates(player, teleportCommandsData.startPos.x, teleportCommandsData.startPos.z) > 0.25 && teleportCommandsData.ticksLeft <= 30) {
                    player.sendSystemMessage(Component.literal("TPA cancelled: you moved.").withStyle(ChatFormatting.RED));
                    MutableComponent targetPlayerMessage = Component.literal("TPA cancelled: ").withStyle(ChatFormatting.RED);

                    if (ModList.get().isLoaded("luckperms")) {
                        targetPlayerMessage.append(player.getDisplayName().copy());

                    } else {
                        targetPlayerMessage.append(player.getDisplayName().copy().withStyle(ChatFormatting.WHITE));
                    }

                    targetPlayerMessage.append(Component.literal(" moved.").withStyle(ChatFormatting.RED));
                    teleportCommandsData.targetPlayer.sendSystemMessage(targetPlayerMessage);
                    pendingTPAs.remove(uuid);
                    return;
                }

                if (teleportCommandsData.ticksLeft <= 0) {
                    player.teleportTo(teleportCommandsData.serverLevel, teleportCommandsData.targetPlayer.getX(), teleportCommandsData.targetPlayer.getY(), teleportCommandsData.targetPlayer.getZ(), player.getYRot(), player.getXRot());
                    player.sendSystemMessage(teleportCommandsData.requestingPlayerMessage);
                    teleportCommandsData.targetPlayer.sendSystemMessage(teleportCommandsData.targetPlayerMessage);
                    pendingTPAs.remove(uuid);

                } else {
                    if (teleportCommandsData.ticksLeft % 20 == 0) {
                        player.displayClientMessage(Component.literal("Teleporting in " + (teleportCommandsData.ticksLeft / 20) + "...").withStyle(ChatFormatting.GOLD), true);
                        MutableComponent targetPlayerMessage = player.getDisplayName().copy();
                        targetPlayerMessage.append(Component.literal(" is teleporting to you in " + (teleportCommandsData.ticksLeft / 20) + "...").withStyle(ChatFormatting.GOLD));
                        teleportCommandsData.targetPlayer.displayClientMessage(targetPlayerMessage, true);
                    }

                    pendingTPAs.put(uuid, new TpaCommandData(teleportCommandsData.serverLevel, teleportCommandsData.ticksLeft - 1, teleportCommandsData.startPos, teleportCommandsData.targetPlayer(), teleportCommandsData.requestingPlayer(), teleportCommandsData.targetPlayerMessage(), teleportCommandsData.requestingPlayerMessage(), teleportCommandsData.teleportType()));
                }

            } else if (Objects.equals(teleportCommandsData.teleportType, "tpahere")) {
                if (distanceToPlayerXZCoordinates(player, teleportCommandsData.startPos.x, teleportCommandsData.startPos.z) > 0.25 && teleportCommandsData.ticksLeft <= 30) {
                    teleportCommandsData.targetPlayer.sendSystemMessage(Component.literal("TPA here cancelled: you moved.").withStyle(ChatFormatting.RED));
                    MutableComponent requestingPlayerMessage = Component.literal("TPA here cancelled: ").withStyle(ChatFormatting.RED);

                    if (ModList.get().isLoaded("luckperms")) {
                        requestingPlayerMessage.append(teleportCommandsData.targetPlayer.getDisplayName().copy());

                    } else {
                        requestingPlayerMessage.append(teleportCommandsData.targetPlayer.getDisplayName().copy().withStyle(ChatFormatting.WHITE));
                    }

                    requestingPlayerMessage.append(Component.literal(" moved.").withStyle(ChatFormatting.RED));
                    player.sendSystemMessage(requestingPlayerMessage);
                    pendingTPAs.remove(uuid);
                    return;
                }

                if (teleportCommandsData.ticksLeft <= 0) {
                    teleportCommandsData.targetPlayer.teleportTo(teleportCommandsData.serverLevel, teleportCommandsData.requestingPlayer.getX(), teleportCommandsData.requestingPlayer.getY(), teleportCommandsData.requestingPlayer.getZ(), teleportCommandsData.targetPlayer.getYRot(), teleportCommandsData.targetPlayer.getXRot());
                    teleportCommandsData.targetPlayer.sendSystemMessage(teleportCommandsData.targetPlayerMessage);
                    player.sendSystemMessage(teleportCommandsData.requestingPlayerMessage);
                    pendingTPAs.remove(uuid);

                } else {
                    if (teleportCommandsData.ticksLeft % 20 == 0) {
                        teleportCommandsData.targetPlayer.displayClientMessage(Component.literal("Teleporting in " + (teleportCommandsData.ticksLeft / 20) + "...").withStyle(ChatFormatting.GOLD), true);
                        MutableComponent requestingPlayerMessage = teleportCommandsData.targetPlayer.getDisplayName().copy();
                        requestingPlayerMessage.append(Component.literal(" is teleporting to you in " + (teleportCommandsData.ticksLeft / 20) + "...").withStyle(ChatFormatting.GOLD));
                        player.displayClientMessage(requestingPlayerMessage, true);
                    }

                    pendingTPAs.put(uuid, new TpaCommandData(teleportCommandsData.serverLevel, teleportCommandsData.ticksLeft - 1, teleportCommandsData.startPos, teleportCommandsData.targetPlayer, teleportCommandsData.requestingPlayer, teleportCommandsData.targetPlayerMessage, teleportCommandsData.requestingPlayerMessage, teleportCommandsData.teleportType));
                }
            }
        }

        // Automatically release player from jail once maximum time has elapsed
        if (player.hasData(ModDataAttachments.JAIL_COMMAND_DATA)) {
            JailAndPardonCommandData jailCommandData = player.getData(ModDataAttachments.JAIL_COMMAND_DATA);
            player.setData(ModDataAttachments.JAIL_COMMAND_DATA, jailCommandData.tick());

            if (jailCommandData.jailReleaseTime() > 0) {
                player.setData(ModDataAttachments.JAIL_COMMAND_DATA, jailCommandData.tick());

                if (jailCommandData.jailReleaseTime() - 1 == 0) {
                    MinecraftServer server = event.getEntity().getServer();
                    ServerLevel serverlevel = server.getLevel(ServerLevel.OVERWORLD);
                    SpawnSavedData savedData = SpawnSavedData.getData(server);
                    int[] spawn = null;
                    MutableComponent targetPlayerMessage;
                    BlockPos blockpos = serverlevel.getSharedSpawnPos();
                    player.setRespawnPosition(ServerLevel.OVERWORLD, blockpos, player.getYRot(), true, false);
                    player.removeAllEffects();

                    if (jailCommandData.townComponent().contains(Component.literal("VillageCraft City's"))) {
                        spawn = savedData.getVillagecraftCitySpawn();

                    } else if (jailCommandData.townComponent().contains(Component.literal("Oasis's"))) {
                        spawn = savedData.getOasisSpawn();

                    } else if (jailCommandData.townComponent().contains(Component.literal("Swedish Furniture Store's"))) {
                        spawn = savedData.getSwedishFurnitureStoreSpawn();

                    } else if (jailCommandData.townComponent().contains(Component.literal("London's"))) {
                        spawn = savedData.getLondonSpawn();

                    } else if (jailCommandData.townComponent().contains(Component.literal("Vantablack Demons'"))) {
                        spawn = savedData.getVantablackDemonsSpawn();
                    }

                    if (ModList.get().isLoaded("luckperms")) {
                        LuckpermsMethods.removeGroup(player, ServerConfig.JAILED_GROUP_NAME.get());
                    }

                    if (ModList.get().isLoaded("dcintegration")) {
                        DiscordIntegrationMethods.removeDiscordRole(player, ServerConfig.DISCORD_JAIL_ROLE_ID.get());
                    }

                    if (spawn[3] != 0 && spawn[4] != 0) {
                        player.teleportTo(serverlevel, spawn[0] + 0.5, spawn[1], spawn[2] + 0.5, spawn[3], spawn[4]);
                        targetPlayerMessage = Component.literal("You have been pardoned from jail and teleported to ");
                        targetPlayerMessage.append(jailCommandData.townComponent());
                        targetPlayerMessage.append(Component.literal(" spawn!"));
                        player.sendSystemMessage(targetPlayerMessage, false);
                        ServerPlayer jailerPlayer = event.getEntity().getServer().getPlayerList().getPlayerByName(jailCommandData.jailerUsername());
                        MutableComponent jailerPlayerMessage = Component.literal(player.getDisplayName().getString() + " has reached the maximum jail time. They have been automatically pardoned and teleported to ");
                        jailerPlayerMessage.append(jailCommandData.townComponent());
                        jailerPlayerMessage.append(Component.literal(" spawn!"));
                        
                        if (jailerPlayer != null) {
                            jailerPlayer.sendSystemMessage(jailerPlayerMessage, false);
                        }

                    } else {
                        int playerYaw = (int) player.getYRot();
                        int playerPitch = (int) player.getXRot();
                        player.teleportTo(serverlevel, blockpos.getX(), blockpos.getY(), blockpos.getZ(), playerYaw, playerPitch);
                        targetPlayerMessage = Component.literal("You have been pardoned from jail and teleported to ");
                        targetPlayerMessage.append(Component.literal("World Spawn").withStyle(ChatFormatting.GREEN));
                        targetPlayerMessage.append(Component.literal("!"));
                        player.sendSystemMessage(targetPlayerMessage, false);
                        ServerPlayer jailerPlayer = event.getEntity().getServer().getPlayerList().getPlayerByName(jailCommandData.jailerUsername());
                        MutableComponent jailerPlayerMessage = Component.literal(player.getDisplayName().getString() + " has reached the maximum jail time. They have been automatically pardoned and teleported to ");
                        jailerPlayerMessage.append(Component.literal("World spawn").withStyle(ChatFormatting.GREEN));
                        jailerPlayerMessage.append(Component.literal(" due to "));
                        jailerPlayerMessage.append(jailCommandData.townComponent());
                        jailerPlayerMessage.append(Component.literal(" unset spawn position."));

                        if (jailerPlayer != null) {
                            jailerPlayer.sendSystemMessage(jailerPlayerMessage, false);
                        }
                    }

                    player.setData(ModDataAttachments.JAIL_COMMAND_DATA, jailCommandData.releaseTimeReset());
                }
            }
        }

        if (ModList.get().isLoaded("bluemap") && ServerConfig.ENABLE_TOWN_DEBUG_BLUEMAP_MARKERS.get()) {
            if (player.tickCount % 20 == 0) {
                String town = BlueMapMethods.townPlayerIsStandingIn(player);
                PacketDistributor.sendToPlayer(player, new DebugTownPacket(town));
            }
        }
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (ServerConfig.ENABLE_WAR_SYSTEM_FEATURES.get() && !event.getLevel().isClientSide() && ModList.get().isLoaded("luckperms") && ToggleWarScoreGainingCommand.gainWarPoints) {
            if (!(event.getState().getBlock() == ModBlocks.DIAMOND_CORE.get() || event.getState().getBlock() == ModBlocks.JADE_CORE.get() || event.getState().getBlock() == ModBlocks.AMBER_CORE.get() || event.getState().getBlock() == ModBlocks.SILICON_CORE.get() || event.getState().getBlock() == ModBlocks.RUBY_CORE.get())) {
                return;
            }

            WarPointsSavedData savedData = WarPointsSavedData.getData(event.getLevel().getServer());

            if (event.getState().getBlock() == ModBlocks.DIAMOND_CORE.get()) {
                if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.OASIS_GROUP_NAME.get())) {
                    savedData.addOasisWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by Oasis.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get())) {
                    savedData.addSwedishFurnitureStoreWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by Swedish Furniture Store.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.LONDON_GROUP_NAME.get())) {
                    savedData.addLondonWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by London.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get())) {
                    savedData.addVantablackDemonsWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by Vantablack Demons.").withStyle(ChatFormatting.RED));
                        }
                    }
                }

            } else if (event.getState().getBlock() == ModBlocks.JADE_CORE.get()) {
                if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get())) {
                    savedData.addVillagecraftCityWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.OASIS_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by VillageCraft City.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get())) {
                    savedData.addSwedishFurnitureStoreWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.OASIS_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by Swedish Furniture Store.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.LONDON_GROUP_NAME.get())) {
                    savedData.addLondonWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.OASIS_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by London.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get())) {
                    savedData.addVantablackDemonsWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.OASIS_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by Vantablack Demons.").withStyle(ChatFormatting.RED));
                        }
                    }
                }

            } else if (event.getState().getBlock() == ModBlocks.AMBER_CORE.get()) {
                if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get())) {
                    savedData.addVillagecraftCityWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by VillageCraft City.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.OASIS_GROUP_NAME.get())) {
                    savedData.addOasisWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by Oasis.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.LONDON_GROUP_NAME.get())) {
                    savedData.addLondonWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by London.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get())) {
                    savedData.addVantablackDemonsWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by Vantablack Demons.").withStyle(ChatFormatting.RED));
                        }
                    }
                }

            } else if (event.getState().getBlock() == ModBlocks.RUBY_CORE.get()) {
                if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get())) {
                    savedData.addVillagecraftCityWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by VillageCraft City.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.OASIS_GROUP_NAME.get())) {
                    savedData.addOasisWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by Oasis.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get())) {
                    savedData.addSwedishFurnitureStoreWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by Swedish Furniture Store.").withStyle(ChatFormatting.RED));
                        }
                    }

                } else if (LuckpermsMethods.isInGroup(event.getPlayer(), ServerConfig.LONDON_GROUP_NAME.get())) {
                    savedData.addLondonWarScore((ServerLevel) event.getLevel(), 1);

                    for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                        if (LuckpermsMethods.isInGroup(player, ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get())) {
                            player.sendSystemMessage(Component.literal("Core at [" + event.getPos().toShortString() + "] is destroyed by London.").withStyle(ChatFormatting.RED));
                        }
                    }
                }
            }

            long respawnTime = event.getLevel().getLevelData().getGameTime() + randomCoreRegenerationTime();
            PENDING_CORE_RESPAWNS.add(new CoreRespawnData(event.getPos(), event.getState(), respawnTime));
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (ServerConfig.ENABLE_WAR_SYSTEM_FEATURES.get() && event.getLevel() instanceof ServerLevel serverLevel && ToggleWarScoreGainingCommand.gainWarPoints) {
            long currentTime = serverLevel.getGameTime();
            Iterator<CoreRespawnData> iterator = PENDING_CORE_RESPAWNS.iterator();

            while (iterator.hasNext()) {
                CoreRespawnData task = iterator.next();

                if (currentTime >= task.respawnTime()) {
                    if (!(task.state().getBlock() == ModBlocks.DIAMOND_CORE.get() || task.state().getBlock() == ModBlocks.JADE_CORE.get() || task.state().getBlock() == ModBlocks.AMBER_CORE.get() || task.state().getBlock() == ModBlocks.SILICON_CORE.get() || task.state().getBlock() == ModBlocks.RUBY_CORE.get())) {
                        return;
                    }

                    serverLevel.setBlockAndUpdate(task.pos(), task.state());

                    if (task.state().getBlock() == ModBlocks.DIAMOND_CORE.get()) {
                        for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                            if (LuckpermsMethods.isInGroup(player, ServerConfig.VILLAGECRAFTCITY_BLACKLISTED_GROUP_NAME.get())) {
                                player.sendSystemMessage(Component.literal("Core at [" + task.pos() + "] has respawned!").withStyle(ChatFormatting.GREEN));
                            }
                        }

                    } else if (task.state().getBlock() == ModBlocks.JADE_CORE.get()) {
                        for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                            if (LuckpermsMethods.isInGroup(player, ServerConfig.OASIS_GROUP_NAME.get())) {
                                player.sendSystemMessage(Component.literal("Core at [" + task.pos() + "] has respawned!").withStyle(ChatFormatting.GREEN));
                            }
                        }

                    } else if (task.state().getBlock() == ModBlocks.AMBER_CORE.get()) {
                        for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                            if (LuckpermsMethods.isInGroup(player, ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get())) {
                                player.sendSystemMessage(Component.literal("Core at [" + task.pos() + "] has respawned!").withStyle(ChatFormatting.GREEN));
                            }
                        }

                    } else if (task.state().getBlock() == ModBlocks.SILICON_CORE.get()) {
                        for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                            if (LuckpermsMethods.isInGroup(player, ServerConfig.LONDON_GROUP_NAME.get())) {
                                player.sendSystemMessage(Component.literal("Core at [" + task.pos() + "] has respawned!").withStyle(ChatFormatting.GREEN));
                            }
                        }

                    } else if (task.state().getBlock() == ModBlocks.RUBY_CORE.get()) {
                        for (ServerPlayer player : ((ServerLevel) event.getLevel()).getServer().getPlayerList().getPlayers()) {
                            if (LuckpermsMethods.isInGroup(player, ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get())) {
                                player.sendSystemMessage(Component.literal("Core at [" + task.pos() + "] has respawned!").withStyle(ChatFormatting.GREEN));
                            }
                        }
                    }

                    iterator.remove();
                }
            }
        }
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerEntity(
                ANIMAL_ARMOR_CAPABILITY,
                EntityType.HORSE,
                (entity, context) -> new AnimalArmorItemHandler()
        );

        if (ModList.get().isLoaded("aquaculture")) {
            AquaMethods.registerAquaFishingRodCapability(event, ModAquaRegistry.JADE_FISHING_ROD.get());
            AquaMethods.registerAquaFishingRodCapability(event, ModAquaRegistry.AMBER_FISHING_ROD.get());
            AquaMethods.registerAquaFishingRodCapability(event, ModAquaRegistry.SILICON_FISHING_ROD.get());
            AquaMethods.registerAquaFishingRodCapability(event, ModAquaRegistry.RUBY_FISHING_ROD.get());
        }
    }

    @SubscribeEvent
    public static void onPlayerDrops(LivingDropsEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ItemStackHandler wallet = player.getData(ModDataAttachments.WALLET);
            int totalItems = 0;

            for (int i = 0; i < wallet.getSlots(); i++) {
                totalItems += wallet.getStackInSlot(i).getCount();
            }

            if (totalItems <= 0) {
                return;
            }

            int amountToDrop = Math.max(1, (int) (totalItems * ServerConfig.WALLET_PERCENTAGE_DROPPED_ON_DEATH.get()));
            int droppedSoFar = 0;

            for (int i = 0; i < wallet.getSlots() && droppedSoFar < amountToDrop; i++) {
                ItemStack stack = wallet.getStackInSlot(i);

                if (stack.isEmpty()) {
                    continue;
                }

                int remainingToDrop = amountToDrop - droppedSoFar;
                int toTake = Math.min(stack.getCount(), remainingToDrop);
                ItemStack dropStack = stack.split(toTake);
                ItemEntity entity = new ItemEntity(player.level(), player.getX(), player.getY(), player.getZ(), dropStack);
                event.getDrops().add(entity);
                droppedSoFar += toTake;
                wallet.setStackInSlot(i, stack);
            }

            player.setData(ModDataAttachments.WALLET, wallet);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (ModList.get().isLoaded("luckperms")) {
            boolean inVillageCraftCity = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get());
            boolean inOasis = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.OASIS_GROUP_NAME.get());
            boolean inSwedishFurnitureStore = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get());
            boolean inLondon = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.LONDON_GROUP_NAME.get());
            boolean inVantablackDemons = LuckpermsMethods.isInGroup(event.getEntity(), ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get());
            PacketDistributor.sendToAllPlayers(new LuckpermsTownGroupPacket(event.getEntity().getUUID(), inVillageCraftCity, inOasis, inSwedishFurnitureStore, inLondon, inVantablackDemons));
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (ServerConfig.ENABLE_VILLAGER_DEATH_LOGGING.get() && !event.getEntity().level().isClientSide && event.getEntity() instanceof Villager villager) {
            Object WRITE_LOCK = new Object();
            Path logFile = villager.getServer().getWorldPath(LevelResource.ROOT).resolve("villager-deaths.log");
            String timeFormat = "[" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")) + "] ";
            String message = timeFormat + villager + " died: " + villager.getCombatTracker().getDeathMessage().getString() + System.lineSeparator();

            Util.ioPool().execute(() -> {
                synchronized (WRITE_LOCK) {
                    try {
                        Files.createDirectories(logFile.getParent());
                        Files.writeString(logFile, message, StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);

                    } catch (IOException exception) {
                        VillageCraft3Essentials.LOGGER.error("Failed to write villager death to villager-deaths.log", exception);
                    }
                }
            });
        }
    }

    public static double distanceToPlayerXZCoordinates(ServerPlayer player, double x, double z) {
        double d0 = x - player.getX();
        double d2 = z - player.getZ();
        return d0 * d0 + d2 * d2;
    }

    public static int randomCoreRegenerationTime() {
        Random random = new Random();
        double rawRandom = ServerConfig.CORE_RESPAWN_TIME_MIN.getAsInt() + (ServerConfig.CORE_RESPAWN_TIME_MAX.getAsInt() - ServerConfig.CORE_RESPAWN_TIME_MIN.getAsInt()) * random.nextDouble();
        double roundedNumber = Math.round(rawRandom * 100.0) / 100.0;
        return (int) (roundedNumber * 72000);
    }
}