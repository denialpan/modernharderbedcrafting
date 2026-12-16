package com.ddd.modernharderbedcrafting.event;

import com.ddd.modernharderbedcrafting.ModernHarderBedCrafting;
import com.ddd.modernharderbedcrafting.registry.ModItems;
import com.mojang.math.Transformation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Interaction;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.UUID;

@EventBusSubscriber(modid = ModernHarderBedCrafting.MODID)
public final class ClothInteractions {
    private static final float ZOMBIE_CLOTH_DROP_CHANCE = 0.55F;
    private static final int DRYING_DURATION_TICKS = 1200;

    // Keys from the original ItemEntity implementation are retained for save migration.
    private static final String LEGACY_DRYING_MARKER = ModernHarderBedCrafting.MODID + ":drying_cloth";
    private static final String DRYING_TICKS = ModernHarderBedCrafting.MODID + ":drying_ticks";
    private static final String DRYING_LOG_POS = ModernHarderBedCrafting.MODID + ":drying_log_pos";
    private static final String CLOTH_STATION = ModernHarderBedCrafting.MODID + ":cloth_station";
    private static final String CLOTH_READY = ModernHarderBedCrafting.MODID + ":cloth_ready";
    private static final String DISPLAY_UUID = ModernHarderBedCrafting.MODID + ":cloth_display";

    private ClothInteractions() {
    }

    @SubscribeEvent
    public static void addZombieClothDrop(LivingDropsEvent event) {
        if (event.getEntity().getType() != EntityType.ZOMBIE
                || event.getEntity().getRandom().nextFloat() >= ZOMBIE_CLOTH_DROP_CHANCE) {
            return;
        }

        event.getDrops().add(new ItemEntity(
                event.getEntity().level(),
                event.getEntity().getX(),
                event.getEntity().getY(),
                event.getEntity().getZ(),
                new ItemStack(ModItems.ZOMBIE_CLOTH.get())));
    }

    @SubscribeEvent
    public static void tickEntity(EntityTickEvent.Post event) {
        if (!(event.getEntity().level() instanceof ServerLevel level) || event.getEntity().isRemoved()) {
            return;
        }

        if (event.getEntity() instanceof Interaction interaction
                && interaction.getPersistentData().getBoolean(CLOTH_STATION)) {
            tickClothStation(level, interaction);
            return;
        }

        if (!(event.getEntity() instanceof ItemEntity itemEntity)) {
            return;
        }

        if (itemEntity.getPersistentData().getBoolean(LEGACY_DRYING_MARKER)
                && itemEntity.getItem().is(ModItems.WET_TATTERED_CLOTH.get())) {
            BlockPos logPos = BlockPos.of(itemEntity.getPersistentData().getLong(DRYING_LOG_POS));
            int elapsedTicks = itemEntity.getPersistentData().getInt(DRYING_TICKS);
            itemEntity.discard();
            beginDrying(level, logPos, elapsedTicks);
            return;
        }

        if (itemEntity.getItem().is(ModItems.ZOMBIE_CLOTH.get())) {
            tryWaterMixing(level, itemEntity);
        }
    }

    @SubscribeEvent
    public static void collectDryCloth(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof Interaction interaction)
                || !(event.getLevel() instanceof ServerLevel level)
                || !interaction.getPersistentData().getBoolean(CLOTH_STATION)
                || !interaction.getPersistentData().getBoolean(CLOTH_READY)) {
            return;
        }

        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        Player player = event.getEntity();
        ItemStack cloth = new ItemStack(ModItems.TATTERED_CLOTH.get());
        if (!player.getInventory().add(cloth) && !cloth.isEmpty()) {
            player.drop(cloth, false);
        }

        removeDisplay(level, interaction);
        interaction.discard();
        level.playSound(null, player.blockPosition(), SoundEvents.ITEM_PICKUP,
                SoundSource.PLAYERS, 0.3F, 1.0F);
    }

    private static void tryWaterMixing(ServerLevel level, ItemEntity zombieCloth) {
        BlockPos waterPos = BlockPos.containing(
                zombieCloth.getX(),
                (zombieCloth.getBoundingBox().minY + zombieCloth.getBoundingBox().maxY) * 0.5,
                zombieCloth.getZ());
        FluidState fluidState = level.getFluidState(waterPos);
        if (!fluidState.is(FluidTags.WATER) || !fluidState.isSource()) {
            return;
        }

        ItemEntity charcoal = level.getEntitiesOfClass(
                        ItemEntity.class,
                        new AABB(waterPos),
                        candidate -> candidate != zombieCloth
                                && !candidate.isRemoved()
                                && candidate.getItem().is(Items.CHARCOAL))
                .stream()
                .findFirst()
                .orElse(null);
        if (charcoal == null) {
            return;
        }

        int resultCount = Math.min(zombieCloth.getItem().getCount(), charcoal.getItem().getCount());
        consume(zombieCloth, resultCount);
        consume(charcoal, resultCount);

        ItemEntity result = new ItemEntity(
                level,
                waterPos.getX() + 0.5,
                waterPos.getY() + 0.5,
                waterPos.getZ() + 0.5,
                new ItemStack(ModItems.WET_TATTERED_CLOTH.get(), resultCount),
                0.0,
                0.1,
                0.0);
        result.setDefaultPickUpDelay();
        level.addFreshEntity(result);
    }

    private static void consume(ItemEntity entity, int amount) {
        ItemStack stack = entity.getItem();
        stack.shrink(amount);
        if (stack.isEmpty()) {
            entity.discard();
        } else {
            entity.setItem(stack);
        }
    }

    public static void beginDrying(Level level, BlockPos logPos, int elapsedTicks) {
        if (!(level instanceof ServerLevel serverLevel) || !isStrippedLog(level.getBlockState(logPos))) {
            return;
        }

        Display.ItemDisplay display = new Display.ItemDisplay(EntityType.ITEM_DISPLAY, serverLevel);
        configureFlatDisplay(display);
        display.getSlot(0).set(new ItemStack(ModItems.WET_TATTERED_CLOTH.get()));
        positionDisplay(display, logPos);
        serverLevel.addFreshEntity(display);

        Interaction interaction = new Interaction(EntityType.INTERACTION, serverLevel);
        CompoundTag interactionConfig = interaction.saveWithoutId(new CompoundTag());
        interactionConfig.putFloat("width", 1.0F);
        interactionConfig.putFloat("height", 0.2F);
        interactionConfig.putBoolean("response", true);
        interaction.load(interactionConfig);
        positionInteraction(interaction, logPos);
        interaction.getPersistentData().putBoolean(CLOTH_STATION, true);
        interaction.getPersistentData().putBoolean(CLOTH_READY, false);
        interaction.getPersistentData().putInt(DRYING_TICKS, Math.max(0, elapsedTicks));
        interaction.getPersistentData().putLong(DRYING_LOG_POS, logPos.asLong());
        interaction.getPersistentData().putUUID(DISPLAY_UUID, display.getUUID());
        serverLevel.addFreshEntity(interaction);
    }

    private static void tickClothStation(ServerLevel level, Interaction interaction) {
        BlockPos logPos = BlockPos.of(interaction.getPersistentData().getLong(DRYING_LOG_POS));
        Display.ItemDisplay display = getDisplay(level, interaction);
        if (!isStrippedLog(level.getBlockState(logPos))) {
            releaseStationItem(level, interaction, display, logPos);
            return;
        }
        if (display == null) {
            releaseStationItem(level, interaction, null, logPos);
            return;
        }

        positionDisplay(display, logPos);
        positionInteraction(interaction, logPos);
        if (interaction.getPersistentData().getBoolean(CLOTH_READY)) {
            return;
        }

        int dryingTicks = interaction.getPersistentData().getInt(DRYING_TICKS) + 1;
        if (dryingTicks >= DRYING_DURATION_TICKS) {
            display.getSlot(0).set(new ItemStack(ModItems.TATTERED_CLOTH.get()));
            interaction.getPersistentData().putBoolean(CLOTH_READY, true);
            interaction.getPersistentData().remove(DRYING_TICKS);
        } else {
            interaction.getPersistentData().putInt(DRYING_TICKS, dryingTicks);
        }
    }

    private static void positionDisplay(Display.ItemDisplay display, BlockPos logPos) {
        display.setPos(logPos.getX() + 0.5, logPos.getY() + 1.015, logPos.getZ() + 0.5);
        display.setYRot(0.0F);
        display.setXRot(0.0F);
    }

    private static void configureFlatDisplay(Display.ItemDisplay display) {
        Transformation flatTransformation = new Transformation(
                new Vector3f(),
                new Quaternionf().rotationX((float) (Math.PI / 2.0)),
                new Vector3f(1.0F, 1.0F, 1.0F),
                new Quaternionf());
        CompoundTag config = display.saveWithoutId(new CompoundTag());
        Transformation.EXTENDED_CODEC.encodeStart(NbtOps.INSTANCE, flatTransformation)
                .result()
                .ifPresent(encoded -> config.put("transformation", encoded));
        display.load(config);
    }

    private static void positionInteraction(Interaction interaction, BlockPos logPos) {
        interaction.setPos(logPos.getX() + 0.5, logPos.getY() + 1.0, logPos.getZ() + 0.5);
    }

    private static Display.ItemDisplay getDisplay(ServerLevel level, Interaction interaction) {
        if (!interaction.getPersistentData().hasUUID(DISPLAY_UUID)) {
            return null;
        }
        UUID displayId = interaction.getPersistentData().getUUID(DISPLAY_UUID);
        Entity entity = level.getEntity(displayId);
        return entity instanceof Display.ItemDisplay display ? display : null;
    }

    private static void removeDisplay(ServerLevel level, Interaction interaction) {
        Display.ItemDisplay display = getDisplay(level, interaction);
        if (display != null) {
            display.discard();
        }
    }

    private static void releaseStationItem(ServerLevel level, Interaction interaction,
                                           Display.ItemDisplay display, BlockPos logPos) {
        boolean ready = interaction.getPersistentData().getBoolean(CLOTH_READY);
        ItemStack stack = new ItemStack(ready
                ? ModItems.TATTERED_CLOTH.get()
                : ModItems.WET_TATTERED_CLOTH.get());
        level.addFreshEntity(new ItemEntity(
                level,
                logPos.getX() + 0.5,
                logPos.getY() + 1.1,
                logPos.getZ() + 0.5,
                stack));
        if (display != null) {
            display.discard();
        }
        interaction.discard();
    }

    public static boolean isStrippedLog(BlockState state) {
        return state.is(BlockTags.LOGS)
                && BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath().startsWith("stripped_");
    }
}
