package com.easel.charcoalpit.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks("charcoalpit");

    public static final DeferredBlock<Block> BURNING_CHARCOAL =
            BLOCKS.register("burning_charcoal",
                    () -> new BurningCharcoalBlock(
                            BlockBehaviour.Properties.ofFullCopy(
                                    Blocks.GRAVEL
                            ).noLootTable()
                    )
            );

    public static final DeferredBlock<Block> FINISHED_CHARCOAL =
            BLOCKS.register("finished_charcoal",
                    () -> new Block(
                            BlockBehaviour.Properties.ofFullCopy(
                                    Blocks.GRAVEL
                            ).strength(0.4f)
                    )
            );

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}