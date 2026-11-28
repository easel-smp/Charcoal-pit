package com.easel.charcoalpit.event;

import com.easel.charcoalpit.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import com.easel.charcoalpit.processing.CharcoalProcessor;
import net.minecraft.server.level.ServerLevel;

public class IgnitionHandler {

    @SubscribeEvent
    public static void onIgnition(
            PlayerInteractEvent.RightClickBlock event) {

        var player = event.getEntity();
        var level = event.getLevel();
        var pos = event.getPos();

        // Check if the player is crouching
        if (!player.isShiftKeyDown())
            return;

        // Check if the player is holding a Fire Stick
        if (!event.getItemStack().is(ModItems.FIRE_STICK.get()))
            return;

        // Check if the targeted block is a log
        if (!level.getBlockState(pos).is(BlockTags.LOGS))
            return;

        // Prevent ordinary fire placement
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);

        // Only execute processing on the server
//        if (level.isClientSide())
//            return;
//
//        level.setBlockAndUpdate(
//                pos,
//                ModBlocks.BURNING_CHARCOAL.get().defaultBlockState()
//        );

        if (!(level instanceof ServerLevel serverLevel))
            return;

        int ignited = CharcoalProcessor.ignite(serverLevel, pos);

        player.sendSystemMessage(
                Component.literal("Ignited " + ignited + " logs.")
        );
    }
}