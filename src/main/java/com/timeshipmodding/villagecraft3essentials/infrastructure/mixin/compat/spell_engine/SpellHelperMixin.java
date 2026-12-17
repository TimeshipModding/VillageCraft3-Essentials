package com.timeshipmodding.villagecraft3essentials.infrastructure.mixin.compat.spell_engine;

import com.timeshipmodding.villagecraft3essentials.compat.spell_engine.SpellEngineMethods;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.spell_engine.internals.SpellHelper;
import net.spell_engine.internals.casting.SpellCast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SpellHelper.class, remap = false)
public class SpellHelperMixin {
    @Inject(method = "attemptCasting", at = @At("HEAD"), cancellable = true)
    private static void onAttemptCasting(Player player, ItemStack itemStack, ResourceLocation spellId, CallbackInfoReturnable<SpellCast.Attempt> cir) {
        if (player != null && SpellEngineMethods.shouldBlockRightClickCast(player, itemStack)) {
            cir.setReturnValue(SpellCast.Attempt.none());
        }
    }
}