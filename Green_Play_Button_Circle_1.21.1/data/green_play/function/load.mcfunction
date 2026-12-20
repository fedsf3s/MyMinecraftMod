kill @e[type=minecraft:interaction,tag=green_play_button]
kill @e[type=minecraft:text_display,tag=green_play_label]
setblock 6 -60 6 minecraft:green_concrete
fill 5 -60 7 7 -60 7 minecraft:green_concrete
fill 4 -60 8 8 -60 10 minecraft:green_concrete
fill 5 -60 11 7 -60 11 minecraft:green_concrete
setblock 6 -60 9 minecraft:lime_concrete
summon minecraft:text_display 6.5 -58.7 9.5 {Tags:["green_play_label"],billboard:"center",text:'{"text":"ИГРАТЬ","color":"white","bold":true,"italic":false}',background:0,default_background:false,alignment:"center",see_through:true,shadow:true}
summon minecraft:interaction 6.5 -59.4 9.5 {Tags:["green_play_button"],width:5.0f,height:1.6f,response:1b}
