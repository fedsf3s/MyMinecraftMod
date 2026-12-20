scoreboard objectives add player_count dummy
scoreboard objectives add player_display dummy
scoreboard objectives setdisplay sidebar player_display
scoreboard players set Онлайн player_display 0
scoreboard players set Лимит player_display 10
tellraw @a {"text":"Счётчик игроков включён","color":"green"}
