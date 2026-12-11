package com.arg.hollow;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

public class HorrorData extends SavedData {
    public long startTick = -1;
    public static HorrorData get(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(new SavedData.Factory<>(HorrorData::new, HorrorData::load, null), "hollow_horror");
    }
    static HorrorData load(CompoundTag t, HolderLookup.Provider p) { HorrorData d = new HorrorData(); d.startTick = t.getLong("start"); return d; }
    @Override public CompoundTag save(CompoundTag t, HolderLookup.Provider p) { t.putLong("start", startTick); return t; }
}
