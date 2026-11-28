package com.easel.charcoalpit.item;

import com.easel.charcoalpit.CharcoalPit;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredItem;

public class ModItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(CharcoalPit.MODID);

    public static final DeferredItem<FlintAndSteelItem> FIRE_STICK =
            ITEMS.register("fire_stick", () -> {
                System.out.println("[CharcoalPit] Creating fire stick");

                return new FlintAndSteelItem(
                        new Item.Properties().durability(16)
                );
            });
}