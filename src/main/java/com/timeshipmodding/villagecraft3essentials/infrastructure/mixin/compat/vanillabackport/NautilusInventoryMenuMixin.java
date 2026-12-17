package com.timeshipmodding.villagecraft3essentials.infrastructure.mixin.compat.vanillabackport;

import com.blackgear.vanillabackport.common.level.entities.mob.animal.nautilus.AbstractNautilus;
import com.blackgear.vanillabackport.common.level.inventory.NautilusInventoryMenu;
import com.timeshipmodding.villagecraft3essentials.infrastructure.interfacing.INautilusInventoryMenuEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

@Mixin(NautilusInventoryMenu.class)
public abstract class NautilusInventoryMenuMixin implements INautilusInventoryMenuEntity {
    @Shadow
    private final AbstractNautilus nautilus;

    protected NautilusInventoryMenuMixin(AbstractNautilus nautilus) {
        this.nautilus = nautilus;
    }

    @Unique
    public AbstractNautilus getEntity() {
        return this.nautilus;
    }
}