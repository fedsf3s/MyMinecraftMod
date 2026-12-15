# Maniac outdoor map: large haunted house, church, forest and 6 generators.
# Run /function maniac:build_monastery in a large open area with cheats enabled.
# Player position becomes the centre of the outdoor grounds.

fill ~-60 ~-2 ~-50 ~60 ~-2 ~50 dirt
fill ~-60 ~-1 ~-50 ~60 ~-1 ~50 grass_block
fill ~-57 ~ ~-47 ~57 ~ ~47 coarse_dirt replace grass_block
fill ~-58 ~ ~-48 ~58 ~ ~48 grass_block replace coarse_dirt

# Outer fence and entrance road
fill ~-56 ~ ~-44 ~56 ~2 ~-44 dark_oak_fence
fill ~-56 ~ ~44 ~56 ~2 ~44 dark_oak_fence
fill ~-56 ~ ~-43 ~-56 ~2 ~43 dark_oak_fence
fill ~56 ~ ~-43 ~56 ~2 ~43 dark_oak_fence
fill ~-4 ~ ~44 ~4 ~2 ~44 air
fill ~-3 ~ ~45 ~3 ~ ~60 gravel
fill ~-5 ~-1 ~58 ~5 ~-1 ~61 stone_bricks
setblock ~0 ~ ~44 dark_oak_fence_gate[facing=south]
setblock ~-5 ~2 ~43 soul_lantern
setblock ~5 ~2 ~43 soul_lantern

# Large two-storey haunted house in the west
fill ~-44 ~ ~-23 ~-16 ~ ~10 spruce_planks
fill ~-44 ~ ~-23 ~-16 ~10 ~10 stone_bricks hollow
fill ~-43 ~ ~-22 ~-17 ~ ~9 dark_oak_planks
fill ~-42 ~5 ~-20 ~-18 ~5 ~7 spruce_planks
fill ~-43 ~11 ~-22 ~-17 ~11 ~9 dark_oak_planks
fill ~-46 ~12 ~-25 ~-14 ~12 ~12 spruce_stairs
fill ~-43 ~13 ~-22 ~-17 ~13 ~9 spruce_stairs
fill ~-42 ~1 ~-23 ~-41 ~4 ~-23 glass_pane
fill ~-33 ~1 ~-23 ~-29 ~4 ~-23 glass_pane
fill ~-20 ~1 ~-23 ~-19 ~4 ~-23 glass_pane
fill ~-42 ~6 ~-23 ~-41 ~9 ~-23 glass_pane
fill ~-33 ~6 ~-23 ~-29 ~9 ~-23 glass_pane
fill ~-20 ~6 ~-23 ~-19 ~9 ~-23 glass_pane
fill ~-31 ~ ~-23 ~-29 ~2 ~-23 air
setblock ~-30 ~ ~-22 dark_oak_door[facing=south,half=lower]
setblock ~-30 ~1 ~-22 dark_oak_door[facing=south,half=upper]
fill ~-39 ~1 ~-16 ~-22 ~1 ~-16 dark_oak_stairs
fill ~-38 ~1 ~-5 ~-22 ~1 ~-5 dark_oak_stairs
fill ~-40 ~1 ~2 ~-20 ~1 ~2 dark_oak_planks
fill ~-40 ~5 ~-10 ~-20 ~5 ~-10 spruce_planks
setblock ~-30 ~8 ~-8 soul_lantern
setblock ~-26 ~8 ~-8 soul_lantern
fill ~-43 ~ ~10 ~-17 ~2 ~10 stone_bricks
fill ~-35 ~1 ~11 ~-25 ~1 ~17 gravel

# Church and bell tower in the east
fill ~18 ~ ~-25 ~46 ~ ~12 stone_bricks
fill ~18 ~ ~-25 ~46 ~13 ~12 stone_bricks hollow
fill ~20 ~ ~-23 ~44 ~ ~10 polished_deepslate
fill ~21 ~1 ~-24 ~43 ~11 ~-24 air
fill ~24 ~1 ~-24 ~27 ~7 ~-24 stained_glass
fill ~36 ~1 ~-24 ~39 ~7 ~-24 stained_glass
fill ~30 ~1 ~-24 ~34 ~3 ~-24 air
fill ~29 ~14 ~-26 ~35 ~14 ~13 deepslate_bricks
fill ~30 ~15 ~-25 ~34 ~15 ~12 deepslate_brick_stairs
fill ~31 ~16 ~-24 ~33 ~22 ~-22 stone_bricks hollow
fill ~30 ~23 ~-25 ~34 ~23 ~-21 deepslate_brick_stairs
setblock ~32 ~19 ~-23 bell
fill ~29 ~1 ~-25 ~35 ~12 ~-25 air
fill ~30 ~1 ~-25 ~34 ~3 ~-25 air
fill ~29 ~1 ~-26 ~35 ~1 ~-26 polished_deepslate
setblock ~32 ~2 ~-23 soul_lantern
setblock ~22 ~6 ~-20 soul_lantern
setblock ~42 ~6 ~-20 soul_lantern
fill ~30 ~1 ~13 ~34 ~1 ~21 stone_bricks

# Churchyard and cemetery, right side of the church
fill ~47 ~ ~-12 ~54 ~ ~20 coarse_dirt
fill ~48 ~ ~-10 ~49 ~2 ~-9 cobblestone
fill ~51 ~ ~-2 ~52 ~2 ~-1 mossy_cobblestone
fill ~48 ~ ~7 ~49 ~2 ~8 cobblestone
fill ~52 ~ ~14 ~53 ~2 ~15 mossy_cobblestone
setblock ~48 ~3 ~-10 soul_lantern
setblock ~52 ~3 ~7 soul_lantern

# Main path between the house, church and woods
fill ~-8 ~ ~-42 ~8 ~ ~39 gravel
fill ~-16 ~ ~-5 ~16 ~ ~1 gravel
fill ~-16 ~ ~-4 ~16 ~ ~-3 coarse_dirt
fill ~-7 ~ ~34 ~7 ~ ~43 gravel
fill ~-16 ~ ~15 ~-7 ~ ~15 gravel
fill ~7 ~ ~18 ~17 ~ ~18 gravel

# Six broken generators placed around the outdoor map
setblock ~-50 ~ ~-32 maniac:generator
setblock ~-8 ~ ~-39 maniac:generator
setblock ~50 ~ ~-28 maniac:generator
setblock ~52 ~ ~22 maniac:generator
setblock ~-48 ~ ~32 maniac:generator
setblock ~10 ~ ~40 maniac:generator

# Small generator sheds and lamps mark the objectives
fill ~-52 ~ ~-34 ~-48 ~2 ~-30 spruce_fence
fill ~-10 ~ ~-41 ~-6 ~2 ~-37 spruce_fence
fill ~48 ~ ~-30 ~52 ~2 ~-26 spruce_fence
fill ~50 ~ ~20 ~54 ~2 ~24 spruce_fence
fill ~-50 ~ ~30 ~-46 ~2 ~34 spruce_fence
fill ~8 ~ ~38 ~12 ~2 ~42 spruce_fence
setblock ~-53 ~2 ~-32 soul_lantern
setblock ~-9 ~2 ~-42 soul_lantern
setblock ~53 ~2 ~-28 soul_lantern
setblock ~55 ~2 ~22 soul_lantern
setblock ~-49 ~2 ~35 soul_lantern
setblock ~11 ~2 ~43 soul_lantern

# Dead forest around the perimeter
fill ~-54 ~ ~-40 ~-54 ~9 ~-40 spruce_log
fill ~-57 ~6 ~-43 ~-51 ~10 ~-37 spruce_leaves[persistent=true]
fill ~-48 ~ ~-43 ~-48 ~8 ~-43 spruce_log
fill ~-51 ~5 ~-46 ~-45 ~9 ~-40 spruce_leaves[persistent=true]
fill ~-42 ~ ~34 ~-42 ~10 ~34 spruce_log
fill ~-45 ~6 ~31 ~-39 ~10 ~37 spruce_leaves[persistent=true]
fill ~-28 ~ ~40 ~-28 ~8 ~40 spruce_log
fill ~-31 ~5 ~37 ~-25 ~9 ~43 spruce_leaves[persistent=true]
fill ~42 ~ ~36 ~42 ~10 ~36 spruce_log
fill ~39 ~6 ~33 ~45 ~10 ~39 spruce_leaves[persistent=true]
fill ~54 ~ ~-38 ~54 ~9 ~-38 spruce_log
fill ~51 ~6 ~-41 ~57 ~10 ~-35 spruce_leaves[persistent=true]
fill ~-55 ~ ~4 ~-55 ~8 ~4 spruce_log
fill ~-58 ~5 ~1 ~-52 ~9 ~7 spruce_leaves[persistent=true]

# Start area and test equipment
setworldspawn ~ ~ ~
give @s maniac:flashlight 1
give @s maniac:crowbar 1
give @s maniac:medkit 1
give @s maniac:bandage 3
give @s maniac:fuel_can 6
give @s maniac:generator_part 6
tellraw @s {"text":"Открытая карта Maniac: дом, церковь, лес и 6 генераторов. Почините все шесть и найдите выход!","color":"gold"}
