package com.maniac.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class GeneratorProgressData extends SavedData {
    private static final String DATA_NAME = "maniac_generator_progress";
    private final Set<String> completed = new HashSet<>();
    private final Map<String, Integer> fuelByPosition = new HashMap<>();

    public static GeneratorProgressData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                GeneratorProgressData::load, GeneratorProgressData::new, DATA_NAME);
    }

    public static GeneratorProgressData load(CompoundTag tag) {
        GeneratorProgressData data = new GeneratorProgressData();
        ListTag list = tag.getList("completed", 8);
        for (int i = 0; i < list.size(); i++) data.completed.add(list.getString(i));
        CompoundTag fuelTag = tag.getCompound("fuel");
        for (String key : fuelTag.getAllKeys()) data.fuelByPosition.put(key, fuelTag.getInt(key));
        return data;
    }

    private static String key(ServerLevel level, BlockPos pos) {
        return level.dimension().location() + ":" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
    }

    public int getFuelPercent(ServerLevel level, BlockPos pos) {
        return fuelByPosition.getOrDefault(key(level, pos), 0);
    }

    public int addFuelPercent(ServerLevel level, BlockPos pos, int amount) {
        String key = key(level, pos);
        int oldValue = fuelByPosition.getOrDefault(key, 0);
        int newValue = Math.max(0, Math.min(100, oldValue + amount));
        if (newValue != oldValue) {
            fuelByPosition.put(key, newValue);
            setDirty();
        }
        return newValue;
    }

    public boolean markCompleted(ServerLevel level, BlockPos pos) {
        boolean added = completed.add(key(level, pos));
        if (added) setDirty();
        return added;
    }

    public int getCompletedCount() { return completed.size(); }

    public void clearRound() {
        completed.clear();
        fuelByPosition.clear();
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (String key : completed) list.add(StringTag.valueOf(key));
        tag.put("completed", list);
        CompoundTag fuelTag = new CompoundTag();
        for (Map.Entry<String, Integer> entry : fuelByPosition.entrySet()) {
            fuelTag.putInt(entry.getKey(), entry.getValue());
        }
        tag.put("fuel", fuelTag);
        return tag;
    }
}