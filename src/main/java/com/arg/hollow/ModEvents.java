package com.arg.hollow;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.Pack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;

@EventBusSubscriber(modid = HollowMod.ID, bus = EventBusSubscriber.Bus.MOD)
public class ModEvents {
    @SubscribeEvent
    public static void attrs(EntityAttributeCreationEvent e) { e.put(ModEntities.WATCHER.get(), WatcherEntity.attrs().build()); }

    /** Built-in pack, force-enabled: swaps textures to the Alpha look. */
    @SubscribeEvent
    public static void packs(AddPackFindersEvent e) {
        if (e.getPackType() != PackType.CLIENT_RESOURCES) return;
        e.addPackFinders(ResourceLocation.fromNamespaceAndPath(HollowMod.ID, "resourcepacks/alpha"),
            PackType.CLIENT_RESOURCES, Component.literal("Alpha 1.2.3_01"), PackSource.BUILT_IN, true, Pack.Position.TOP);
    }
}
