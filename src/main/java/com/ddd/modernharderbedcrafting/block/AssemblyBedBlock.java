package com.ddd.modernharderbedcrafting.block;

import com.ddd.modernharderbedcrafting.item.BedBlanketItem;
import com.ddd.modernharderbedcrafting.registry.ModBlocks;
import com.ddd.modernharderbedcrafting.registry.ModItems;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BedPart;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import javax.annotation.Nullable;

public final class AssemblyBedBlock extends HorizontalDirectionalBlock {
    public static final EnumProperty<BedPart> PART = BlockStateProperties.BED_PART;
    private static final VoxelShape FRAME_SHAPE = Block.box(0, 0, 0, 16, 5, 16);
    private static final VoxelShape PADDED_SHAPE = Block.box(0, 0, 0, 16, 9, 16);

    private final Stage stage;
    private final MapCodec<AssemblyBedBlock> codec;

    public AssemblyBedBlock(Stage stage, BlockBehaviour.Properties properties) {
        super(properties);
        this.stage = stage;
        this.codec = MapCodec.unit(this);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, BedPart.FOOT));
    }

    @Override
    protected MapCodec<? extends AssemblyBedBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection();
        BlockPos footPos = context.getClickedPos();
        BlockPos headPos = footPos.relative(facing);
        Level level = context.getLevel();
        return level.getBlockState(headPos).canBeReplaced(context)
                && level.getWorldBorder().isWithinBounds(headPos)
                && Block.canSupportCenter(level, footPos.below(), Direction.UP)
                && Block.canSupportCenter(level, headPos.below(), Direction.UP)
                ? defaultBlockState().setValue(FACING, facing)
                : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            BlockPos headPos = pos.relative(state.getValue(FACING));
            level.setBlock(headPos, state.setValue(PART, BedPart.HEAD), 3);
            level.blockUpdated(pos, Blocks.AIR);
            state.updateNeighbourShapes(level, pos, 3);
        }
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (stage == Stage.FRAME && stack.is(ModItems.BED_MATTRESS.get())) {
            return replacePair(level, pos, state, ModBlocks.BED_FRAME_MATTRESS.get(), stack, player);
        }
        if (stage == Stage.MATTRESS && stack.is(ModItems.BED_PILLOW.get())) {
            return replacePair(level, pos, state, ModBlocks.BED_FRAME_MATTRESS_PILLOW.get(), stack, player);
        }
        if (stage == Stage.PILLOW && stack.getItem() instanceof BedBlanketItem blanket) {
            return finishBed(level, pos, state, blanket.color(), stack, player);
        }
        showMissingItemMessage(level, player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        showMissingItemMessage(level, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private void showMissingItemMessage(Level level, Player player) {
        if (!level.isClientSide) {
            Component missingItem = switch (stage) {
                case FRAME -> ModItems.BED_MATTRESS.get().getDescription();
                case MATTRESS -> ModItems.BED_PILLOW.get().getDescription();
                case PILLOW -> Component.translatable("item.modernharderbedcrafting.bed_blanket");
            };
            player.displayClientMessage(
                    Component.translatable("message.modernharderbedcrafting.missing_item", missingItem), true);
        }
    }

    private ItemInteractionResult replacePair(Level level, BlockPos pos, BlockState state,
                                               Block replacement, ItemStack stack, Player player) {
        BlockPos otherPos = otherPartPos(pos, state);
        BlockState otherState = level.getBlockState(otherPos);
        if (!isMatchingOtherHalf(state, otherState)) {
            return ItemInteractionResult.FAIL;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }

        BlockState replacementState = replacement.defaultBlockState()
                .setValue(FACING, state.getValue(FACING));
        level.setBlock(pos, replacementState.setValue(PART, state.getValue(PART)), 18);
        level.setBlock(otherPos, replacementState.setValue(PART, otherState.getValue(PART)), 18);
        finishReplacement(level, pos, otherPos, replacementState, stack, player);
        return ItemInteractionResult.CONSUME;
    }

    private ItemInteractionResult finishBed(Level level, BlockPos pos, BlockState state,
                                            DyeColor color, ItemStack stack, Player player) {
        BlockPos otherPos = otherPartPos(pos, state);
        BlockState otherState = level.getBlockState(otherPos);
        if (!isMatchingOtherHalf(state, otherState)) {
            return ItemInteractionResult.FAIL;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }

        Block bed = bedForColor(color);
        BlockState bedState = bed.defaultBlockState()
                .setValue(BedBlock.FACING, state.getValue(FACING))
                .setValue(BedBlock.OCCUPIED, false);
        level.setBlock(pos, bedState.setValue(BedBlock.PART, state.getValue(PART)), 18);
        level.setBlock(otherPos, bedState.setValue(BedBlock.PART, otherState.getValue(PART)), 18);
        finishReplacement(level, pos, otherPos, bedState, stack, player);
        return ItemInteractionResult.CONSUME;
    }

    private void finishReplacement(Level level, BlockPos pos, BlockPos otherPos,
                                   BlockState replacement, ItemStack stack, Player player) {
        level.blockUpdated(pos, replacement.getBlock());
        level.blockUpdated(otherPos, replacement.getBlock());
        level.playSound(null, pos, replacement.getSoundType().getPlaceSound(),
                SoundSource.BLOCKS, 1.0F, 1.0F);
        stack.consume(1, player);
    }

    private boolean isMatchingOtherHalf(BlockState state, BlockState otherState) {
        return otherState.is(this)
                && otherState.getValue(FACING) == state.getValue(FACING)
                && otherState.getValue(PART) != state.getValue(PART);
    }

    private static BlockPos otherPartPos(BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        return pos.relative(state.getValue(PART) == BedPart.FOOT ? facing : facing.getOpposite());
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Direction otherDirection = state.getValue(PART) == BedPart.FOOT
                ? state.getValue(FACING) : state.getValue(FACING).getOpposite();
        if (direction == otherDirection) {
            return isMatchingOtherHalf(state, neighborState) ? state : Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return stage == Stage.FRAME ? FRAME_SHAPE : PADDED_SHAPE;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        super.fallOn(level, state, pos, entity, stage == Stage.FRAME ? fallDistance : fallDistance * 0.5F);
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        if (stage == Stage.FRAME || entity.isSuppressingBounce()) {
            super.updateEntityAfterFallOn(level, entity);
            return;
        }
        Vec3 movement = entity.getDeltaMovement();
        if (movement.y < 0.0) {
            double multiplier = entity instanceof LivingEntity ? 1.0 : 0.8;
            entity.setDeltaMovement(movement.x, -movement.y * 0.66 * multiplier, movement.z);
        }
    }

    private static Block bedForColor(DyeColor color) {
        return switch (color) {
            case WHITE -> Blocks.WHITE_BED;
            case ORANGE -> Blocks.ORANGE_BED;
            case MAGENTA -> Blocks.MAGENTA_BED;
            case LIGHT_BLUE -> Blocks.LIGHT_BLUE_BED;
            case YELLOW -> Blocks.YELLOW_BED;
            case LIME -> Blocks.LIME_BED;
            case PINK -> Blocks.PINK_BED;
            case GRAY -> Blocks.GRAY_BED;
            case LIGHT_GRAY -> Blocks.LIGHT_GRAY_BED;
            case CYAN -> Blocks.CYAN_BED;
            case PURPLE -> Blocks.PURPLE_BED;
            case BLUE -> Blocks.BLUE_BED;
            case BROWN -> Blocks.BROWN_BED;
            case GREEN -> Blocks.GREEN_BED;
            case RED -> Blocks.RED_BED;
            case BLACK -> Blocks.BLACK_BED;
        };
    }

    public enum Stage {
        FRAME,
        MATTRESS,
        PILLOW
    }
}
