package com.ddd.modernharderbedcrafting.compat.jei;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public record InWorldTransformation(
        List<List<ItemStack>> inputs,
        List<ItemStack> catalysts,
        ItemStack output,
        Component description) {
}
