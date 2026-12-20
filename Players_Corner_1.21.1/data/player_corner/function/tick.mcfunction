scoreboard players set #online player_count 0
execute as @a run scoreboard players add #online player_count 1
scoreboard players operation Онлайн player_display = #online player_count
scoreboard players set Лимит player_display 10
