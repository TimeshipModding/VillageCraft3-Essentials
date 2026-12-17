package com.timeshipmodding.villagecraft3essentials.infrastructure.mixin.compat.spell_engine;

import com.timeshipmodding.villagecraft3essentials.compat.spell_engine.SpellEngineMethods;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.spell_engine.client.input.SpellHotbar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = SpellHotbar.class, remap = false)
public class SpellHotbarMixin {
    @Inject(method = "handleUseKey", at = @At("HEAD"), cancellable = true)
    private void cancelRightClickCast(LocalPlayer player, Options options, CallbackInfoReturnable<SpellHotbar.Handle> cir) {
        if (player != null && SpellEngineMethods.shouldBlockRightClickCast(player, player.getMainHandItem())) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "handleAll", at = @At("HEAD"), cancellable = true)
    private void cancelInHandleAll(LocalPlayer player, Options options, java.util.List<net.minecraft.client.KeyMapping> exclude, CallbackInfoReturnable<SpellHotbar.Handle> cir) {
        if (player != null && SpellEngineMethods.shouldBlockRightClickCast(player, player.getMainHandItem())) {
            cir.setReturnValue(((SpellHotbar) (Object) this).handleOther(player, options, exclude));
        }
    }
}