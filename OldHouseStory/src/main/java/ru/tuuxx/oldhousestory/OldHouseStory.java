package ru.tuuxx.oldhousestory;

import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main entry point for OldHouseStory.
 * The mod is intentionally self-contained: no content mods are required.
 */
@Mod(OldHouseStory.MOD_ID)
public final class OldHouseStory {
    public static final String MOD_ID = "oldhousestory";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public OldHouseStory() {
        LOGGER.info("OldHouseStory is starting. Story, NPC and dialogue systems will be registered here.");
    }
}
