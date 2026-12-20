package com.lightfruit;

import com.lightfruit.network.ModNetwork;
import com.lightfruit.registry.ModEntities;
import com.lightfruit.registry.ModItems;
import com.lightfruit.registry.ModSounds;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(LightFruitMod.MODID)
public class LightFruitMod {
    public static final String MODID = "lightfruit";

    public LightFruitMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(bus);
        ModItems.TABS.register(bus);
        ModEntities.ENTITIES.register(bus);
        ModSounds.SOUNDS.register(bus);
        ModNetwork.init();
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }
}
