package com.maniac.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;

public final class GeneratorProgressData extends SavedData {
    private static final String DATA_NAME = "maniac_generator_progress";
    private final Set<String> completed = new HashSet<>();

    public static GeneratorProgressData get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage().computeIfAbsent(
                GeneratorProgressData::load, GeneratorProgressData::new, DATA_NAME);
    }

    public static GeneratorProgressData load(CompoundTag tag) {
        GeneratorProgressData data = new GeneratorProgressData();
        ListTag list = tag.getList("completed", 8);
        for (int i = 0; i < list.size(); i++) data.completed.add(list.getString(i));
        return data;
    }

    public boolean markCompleted(ServerLevel level, BlockPos pos) {
        String key = level.dimension().location() + ":" + pos.getX() + "," + pos.getY() + "," + pos.getZ();
        boolean added = completed.add(key);
        if (added) setDirty();
        return added;
    }

    public int getCompletedCount() {
        return completed.size();
    }

    public void clearRound() {
        completed.clear();
        setDirty();
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (String key : completed) list.add(StringTag.valueOf(key));
        tag.put("completed", list);
        return tag;
    }
}
