package com.easel.charcoalpit;

import com.easel.charcoalpit.item.ModItems;
import com.easel.charcoalpit.block.ModBlocks;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import com.easel.charcoalpit.event.IgnitionHandler;
import net.neoforged.neoforge.common.NeoForge;

@Mod(CharcoalPit.MODID)
public class CharcoalPit {


    public static final String MODID = "charcoalpit";

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(ModItems.FIRE_STICK.get());
        }
    }

    public CharcoalPit(IEventBus modEventBus) {
        System.out.println("[CharcoalPit] Constructor called");

        ModItems.ITEMS.register(modEventBus);

        ModBlocks.register(modEventBus);

        NeoForge.EVENT_BUS.register(IgnitionHandler.class);

        System.out.println("[CharcoalPit] Item registry attached");
        modEventBus.addListener(this::addCreative);
    }

}
