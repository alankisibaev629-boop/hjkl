package com.arg.hollow;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(HollowMod.ID)
public class HollowMod {
    public static final String ID = "hollow";
    public HollowMod(IEventBus bus) {
        ModEntities.ENTITIES.register(bus);
    }
}
