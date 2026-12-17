package com.ddd.modernharderbedcrafting.item;

import com.ddd.modernharderbedcrafting.event.ClothInteractions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class WetTatteredClothItem extends Item {
    public WetTatteredClothItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (context.getClickedFace() != net.minecraft.core.Direction.UP
                || !ClothInteractions.isDryingSurface(context.getLevel().getBlockState(context.getClickedPos()))) {
            return InteractionResult.PASS;
        }

        Level level = context.getLevel();
        if (!level.isClientSide) {
            ItemStack heldStack = context.getItemInHand();
            Player player = context.getPlayer();
            if (player == null || !player.getAbilities().instabuild) {
                heldStack.shrink(1);
            }

            ClothInteractions.beginDrying(level, context.getClickedPos(), 0);
            level.playSound(null, context.getClickedPos(), SoundEvents.WOOL_PLACE,
                    SoundSource.BLOCKS, 1.0F, 1.0F);
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
