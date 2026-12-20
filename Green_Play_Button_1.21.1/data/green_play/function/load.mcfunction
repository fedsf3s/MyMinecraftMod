kill @e[type=minecraft:interaction,tag=green_play_button]
kill @e[type=minecraft:text_display,tag=green_play_label]
fill 4 -61 7 8 -61 11 minecraft:green_concrete
fill 5 -61 8 7 -61 10 minecraft:lime_concrete
setblock 6 -61 9 minecraft:lime_concrete
summon minecraft:text_display 6.5 -59.15 9.5 {Tags:["green_play_label"],billboard:"center",text:'{"text":"ИГРАТЬ","color":"white","bold":true,"italic":false}',background:0,default_background:false,alignment:"center",see_through:true,shadow:true}
summon minecraft:interaction 6.5 -60 9.5 {Tags:["green_play_button"],width:5.0f,height:1.0f,response:1b}
