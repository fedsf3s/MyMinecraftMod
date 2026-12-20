# NAR SULTAN ADMIN

Client-side Fabric mod for Minecraft 1.21.1. Open the orange/black admin panel with **Right Shift**.

## Build
- Java 21
- Run `gradle build` from this directory.
- Output JAR: `build/libs/NAR-SULTAN-ADMIN-0.1.0.jar`

## Current buttons
- Invisibility on/off (vanilla effect command)
- Hide/show name tag (scoreboard team command)
- Teleport to a player
- Creative/survival mode
- Ban/kick by entered player name
- Give yourself golden apples

The mod sends standard Minecraft commands. In singleplayer, the integrated world owner can use them. On multiplayer servers, commands work only if the server grants the account the required permission (typically OP). It does not bypass server permissions.

**Limitations:** a client mod cannot make the server conceal a player from the player list (TAB) or hide the player from other clients by itself. Name-tag hiding is server-side scoreboard behavior and may be restricted by server configuration. Full TAB-list hiding needs compatible server-side support.


Build uses Java 21 and Gradle 8.8 for Fabric Loom 1.7.4 compatibility.
