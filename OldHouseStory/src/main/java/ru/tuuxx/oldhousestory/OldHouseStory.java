package ru.tuuxx.oldhousestory;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(OldHouseStory.MOD_ID)
public final class OldHouseStory {
    public static final String MOD_ID = "oldhousestory";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public OldHouseStory() {
        NeoForge.EVENT_BUS.addListener(StoryCommands::register);
        LOGGER.info("OldHouseStory commands registered.");
    }
}