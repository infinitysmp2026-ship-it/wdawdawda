# Pixy Hardcore Death System
Fabric mod, Minecraft 1.21.11, server side. Status: NOT YET COMPILED OR TESTED IN GAME.

## Build the jar
Without a PC: put these files in a GitHub repository (keep the .github folder), open
Actions > build, then download the `pixy-mod-jar` artifact.
With a PC: install JDK 21 and Gradle 9.2.1, run `gradle build`. Jar is in build/libs/
(use the one without `-sources`).

## Install
1. Fabric server for 1.21.11 (Loader 0.18.1 or newer), Java 21.
2. Put this jar and Fabric API for 1.21.11 in `mods/`.
3. Start the server. `config/pixy-hardcore-death.json` is created automatically.
Players need nothing installed.

## How it works
Vanilla sends the death message untouched. Fabric's AFTER_DEATH event then adds a yellow
`multiplayer.player.left` line. Nobody is disconnected. No mixins; gameplay is unchanged.

## Config (restart to apply)
- enableDeathMessages: master switch. false = plain vanilla.
- enableFakeLeaveMessage: fake leave line on/off.
- messageDelayTicks: 0-200 (20 ticks = 1 second).
- broadcastToAllPlayers: true = everyone; false = follow team death message visibility.
- preventDuplicateMessages: one fake leave per life.
Nothing is sent if the showDeathMessages game rule is off.

## Test checklist (in game; each death = one death line, then one leave line)
[ ] killed by player  [ ] killed by mob  [ ] fall  [ ] lava  [ ] explosion
[ ] several players   [ ] two close deaths  [ ] respawn and die again
[ ] server restart    [ ] unmodded client on dedicated server
