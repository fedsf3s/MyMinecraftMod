# Maniac Monastery - run /function maniac:build_monastery on a large flat area.
# The executing player is the centre of the monastery courtyard.
fill ~-28 ~-1 ~-22 ~28 ~-1 ~22 deepslate_bricks
fill ~-25 ~ ~-19 ~25 ~10 ~19 stone_bricks hollow
fill ~-24 ~10 ~-18 ~24 ~10 ~18 deepslate_bricks
fill ~-24 ~ ~-18 ~24 ~ ~18 dark_oak_planks
fill ~-23 ~ ~-17 ~23 ~ ~17 stone_bricks
fill ~-25 ~1 ~-19 ~-23 ~8 ~19 cracked_stone_bricks
fill ~23 ~1 ~-19 ~25 ~8 ~19 cracked_stone_bricks

# Main nave and chapel
fill ~-7 ~1 ~-17 ~7 ~8 ~-3 air
fill ~-6 ~1 ~-16 ~-6 ~8 ~-4 stone_bricks
fill ~6 ~1 ~-16 ~6 ~8 ~-4 stone_bricks
fill ~-9 ~1 ~-14 ~9 ~1 ~-4 polished_deepslate
fill ~-4 ~1 ~-3 ~4 ~2 ~-1 chiseled_stone_bricks
fill ~-2 ~3 ~-3 ~2 ~4 ~-2 redstone_lamp
fill ~-12 ~1 ~-13 ~-10 ~1 ~-5 dark_oak_stairs
fill ~10 ~1 ~-13 ~12 ~1 ~-5 dark_oak_stairs
fill ~-3 ~1 ~-12 ~3 ~1 ~-12 dark_oak_stairs
fill ~-3 ~1 ~-8 ~3 ~1 ~-8 dark_oak_stairs
fill ~-2 ~1 ~-16 ~2 ~1 ~-16 dark_oak_stairs
setblock ~0 ~5 ~-10 soul_lantern
setblock ~-5 ~5 ~-10 soul_lantern
setblock ~5 ~5 ~-10 soul_lantern

# Monastery cells and side corridors
fill ~-22 ~1 ~-1 ~-8 ~8 ~16 stone_bricks hollow
fill ~8 ~1 ~-1 ~22 ~8 ~16 stone_bricks hollow
fill ~-21 ~ ~0 ~-9 ~ ~15 spruce_planks
fill ~9 ~ ~0 ~21 ~ ~15 spruce_planks
fill ~-20 ~1 ~2 ~-19 ~3 ~5 iron_bars
fill ~-15 ~1 ~2 ~-14 ~3 ~5 iron_bars
fill ~-10 ~1 ~2 ~-9 ~3 ~5 iron_bars
fill ~9 ~1 ~2 ~10 ~3 ~5 iron_bars
fill ~14 ~1 ~2 ~15 ~3 ~5 iron_bars
fill ~19 ~1 ~2 ~20 ~3 ~5 iron_bars
fill ~-22 ~1 ~-2 ~-8 ~1 ~-2 stone_brick_slab
fill ~8 ~1 ~-2 ~22 ~1 ~-2 stone_brick_slab
setblock ~-17 ~2 ~8 iron_door
setblock ~17 ~2 ~8 iron_door
setblock ~-12 ~3 ~12 soul_lantern
setblock ~12 ~3 ~12 soul_lantern

# Two roof towers
fill ~-24 ~1 ~-18 ~-18 ~15 ~-12 deepslate_bricks hollow
fill ~18 ~1 ~-18 ~24 ~15 ~-12 deepslate_bricks hollow
fill ~-23 ~15 ~-17 ~-19 ~15 ~-13 deepslate_brick_slab
fill ~19 ~15 ~-17 ~23 ~15 ~-13 deepslate_brick_slab
setblock ~-21 ~12 ~-15 soul_lantern
setblock ~21 ~12 ~-15 soul_lantern

# Basement and crypt underneath the monastery
fill ~-13 ~-9 ~-12 ~13 ~-2 ~12 deepslate_bricks hollow
fill ~-12 ~-2 ~-11 ~12 ~-2 ~11 polished_deepslate
fill ~-12 ~-8 ~-10 ~12 ~-8 ~10 cobbled_deepslate
fill ~-10 ~-7 ~-8 ~-8 ~-3 ~-8 iron_bars
fill ~8 ~-7 ~-8 ~10 ~-3 ~-8 iron_bars
fill ~-1 ~-8 ~4 ~1 ~-1 ~6 air
fill ~-1 ~-7 ~5 ~1 ~-2 ~5 stone_brick_stairs
setblock ~-6 ~-4 ~-5 soul_lantern
setblock ~6 ~-4 ~-5 soul_lantern
setblock ~0 ~-4 ~-10 redstone_lamp
setblock ~0 ~-4 ~-9 redstone_lamp

# Generators: broken until a player fuels and repairs each one
setblock ~-18 ~1 ~-12 maniac:generator
setblock ~18 ~1 ~-12 maniac:generator
setblock ~0 ~-7 ~9 maniac:generator

# Courtyard gate and path
fill ~-5 ~1 ~19 ~5 ~5 ~19 iron_bars
fill ~-2 ~1 ~19 ~2 ~3 ~19 air
fill ~-2 ~1 ~20 ~2 ~1 ~34 gravel
fill ~-4 ~-1 ~34 ~4 ~-1 ~37 stone_bricks
setblock ~0 ~1 ~35 iron_door
setblock ~-8 ~1 ~22 soul_lantern
setblock ~8 ~1 ~22 soul_lantern

# Cemetery to the east
fill ~31 ~-1 ~-11 ~47 ~-1 ~11 coarse_dirt
fill ~31 ~ ~-11 ~47 ~ ~11 podzol
fill ~33 ~ ~-8 ~34 ~2 ~-7 cobblestone
fill ~38 ~ ~-3 ~39 ~2 ~-2 mossy_cobblestone
fill ~43 ~ ~3 ~44 ~2 ~4 cobblestone
fill ~34 ~ ~6 ~35 ~2 ~7 mossy_cobblestone
fill ~39 ~ ~-9 ~40 ~2 ~-8 cobblestone
setblock ~33 ~3 ~-8 soul_lantern
setblock ~43 ~3 ~3 soul_lantern

# Foggy dead forest around the graveyard
fill ~51 ~ ~-10 ~51 ~7 ~-10 spruce_log
fill ~49 ~5 ~-12 ~53 ~8 ~-8 spruce_leaves[persistent=true]
fill ~56 ~ ~-2 ~56 ~8 ~-2 spruce_log
fill ~54 ~6 ~-4 ~58 ~9 ~0 spruce_leaves[persistent=true]
fill ~51 ~ ~7 ~51 ~6 ~7 spruce_log
fill ~49 ~4 ~5 ~53 ~7 ~9 spruce_leaves[persistent=true]
fill ~-42 ~ ~-12 ~-42 ~8 ~-12 spruce_log
fill ~-44 ~5 ~-14 ~-40 ~8 ~-10 spruce_leaves[persistent=true]
fill ~-48 ~ ~2 ~-48 ~7 ~2 spruce_log
fill ~-50 ~4 ~0 ~-46 ~8 ~4 spruce_leaves[persistent=true]

# Make it a playable starting area and provide the core test items
setworldspawn ~ ~ ~
give @s maniac:flashlight 1
give @s maniac:crowbar 1
give @s maniac:medkit 1
give @s maniac:bandage 3
give @s maniac:fuel_can 3
give @s maniac:generator_part 3
tellraw @s {"text":"Монастырь Maniac построен. Соберите топливо и детали, почините генераторы и найдите выход!","color":"gold"}
