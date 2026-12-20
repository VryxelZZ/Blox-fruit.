package com.lightfruit.event;

import com.lightfruit.LightFruitMod;
import com.lightfruit.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Mod-bus events: puts the fruit into the vanilla "Food & Drinks" tab (it also shows up in Search). */
@Mod.EventBusSubscriber(modid = LightFruitMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class CommonModEvents {
    private CommonModEvents() {}

    @SubscribeEvent
    public static void addToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FOOD_AND_DRINKS) {
            event.accept(ModItems.LIGHT_FRUIT);
        }
    }
}
