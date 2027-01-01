package com.timeshipmodding.villagecraft3essentials.compat.spell_engine;

import com.timeshipmodding.villagecraft3essentials.infrastructure.config.ServerConfig;
import com.timeshipmodding.villagecraft3essentials.infrastructure.data.cache.LuckpermsTownGroupCache;
import com.timeshipmodding.villagecraft3essentials.infrastructure.tags.registries.ModItemTags;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.ModList;

public class SpellEngineMethods {
    public static boolean shouldBlockRightClickCast(Player player, ItemStack stack) {
        if (ModList.get().isLoaded("luckperms")) {
            if (!(stack.is(ModItemTags.CURRENCY_SPELL_WEAPONS))) {
                return false;
            }

            boolean inVillageCraftCity = LuckpermsTownGroupCache.isInTownGroup(player.getUUID(), ServerConfig.VILLAGECRAFTCITY_GROUP_NAME.get());
            boolean inOasis = LuckpermsTownGroupCache.isInTownGroup(player.getUUID(), ServerConfig.OASIS_GROUP_NAME.get());
            boolean inSwedishFurnitureStore = LuckpermsTownGroupCache.isInTownGroup(player.getUUID(), ServerConfig.SWEDISHFURNITURESTORE_GROUP_NAME.get());
            boolean inLondon = LuckpermsTownGroupCache.isInTownGroup(player.getUUID(), ServerConfig.LONDON_GROUP_NAME.get());
            boolean inVantablackDemons = LuckpermsTownGroupCache.isInTownGroup(player.getUUID(), ServerConfig.VANTABLACKDEMONS_GROUP_NAME.get());

            if (inVillageCraftCity && !stack.is(ModItemTags.DIAMOND_CONVERTIBLE_TOOLS)) {
                return handleShouldBlockRightClickCast(player, stack);

            } else if (inOasis && !stack.is(ModItemTags.JADE_CONVERTIBLE_TOOLS)) {
                return handleShouldBlockRightClickCast(player, stack);

            } else if (inSwedishFurnitureStore && !stack.is(ModItemTags.AMBER_CONVERTIBLE_TOOLS)) {
                return handleShouldBlockRightClickCast(player, stack);

            } else if (inLondon && !stack.is(ModItemTags.SILICON_CONVERTIBLE_TOOLS)) {
                return handleShouldBlockRightClickCast(player, stack);

            } else if (inVantablackDemons && !stack.is(ModItemTags.RUBY_CONVERTIBLE_TOOLS)) {
                return handleShouldBlockRightClickCast(player, stack);
            }
        }

        return false;
    }

    private static boolean handleShouldBlockRightClickCast(Player player, ItemStack stack) {
        player.displayClientMessage(Component.translatable("actionbar.villagecraft3essentials.tool_conversation_hint"), true);
        return true;
    }
}