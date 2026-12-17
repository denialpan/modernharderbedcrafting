package com.ddd.modernharderbedcrafting.mixin;

import com.ddd.modernharderbedcrafting.registry.ModItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Pseudo
@Mixin(targets = {
        "com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes$SmokingType",
        "com.simibubi.create.content.kinetics.fan.processing.AllFanProcessingTypes$BlastingType"
}, remap = false)
public abstract class CreateFanDryingMixin {
    @Inject(method = "canProcess", at = @At("HEAD"), cancellable = true, remap = false)
    private void modernharderbedcrafting$canDryWetCloth(
            ItemStack stack,
            Level level,
            CallbackInfoReturnable<Boolean> callback) {
        if (stack.is(ModItems.WET_TATTERED_CLOTH.get())) {
            callback.setReturnValue(true);
        }
    }

    @Inject(method = "process", at = @At("HEAD"), cancellable = true, remap = false)
    private void modernharderbedcrafting$dryWetCloth(
            ItemStack stack,
            Level level,
            CallbackInfoReturnable<List<ItemStack>> callback) {
        if (stack.is(ModItems.WET_TATTERED_CLOTH.get())) {
            callback.setReturnValue(List.of(
                    new ItemStack(ModItems.TATTERED_CLOTH.get(), stack.getCount())));
        }
    }
}
