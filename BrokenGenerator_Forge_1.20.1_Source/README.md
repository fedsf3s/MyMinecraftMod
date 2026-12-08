# Broken Generator (Forge 1.20.1)

A Minecraft Forge mod that adds a broken generator block. Right-click it to repair it.

## Current prototype

- Adds a **Broken Generator** block to the Redstone Blocks creative tab.
- The generator starts broken.
- Right-clicking the block repairs it.
- A repaired generator changes its model, emits light, plays a repair sound and displays particles.
- The block can be crafted.

## Requirements

- Minecraft Java Edition 1.20.1
- Minecraft Forge 47.2.0 or a compatible Forge 47.x build
- Java 17

## Build

The GitHub Actions workflow builds the mod automatically when code is pushed to `main`.

Open the repository's **Actions** tab, select the latest **Build Forge Mod** run, and download the `BrokenGenerator-1.0.0` artifact. Put the downloaded JAR into the Minecraft instance's `mods` folder.

To build locally, use Gradle 8.8 and run:

```bash
gradle build
```

The compiled mod is written to `build/libs/`.

## Controls

Look at the generator and press **right mouse button (ПКМ)**. No repair item is required in this first prototype.

## Project

- Mod ID: `broken_generator`
- Mod name: `Broken Generator`
- Minecraft: `1.20.1`
- Loader: Forge
- Java: 17

This is the first functional prototype. The generator currently uses built-in Minecraft block textures; custom textures, animations and additional repair stages can be added later.
