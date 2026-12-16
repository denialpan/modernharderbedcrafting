package com.ddd.modernharderbedcrafting.item;

import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;

public final class BedBlanketItem extends Item {
    private final DyeColor color;

    public BedBlanketItem(DyeColor color, Properties properties) {
        super(properties);
        this.color = color;
    }

    public DyeColor color() {
        return color;
    }
}
