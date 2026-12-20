# BreakBattle

BreakBattle is an MVP rhythm-battle mod for Minecraft Forge 1.19.2 (Forge 43.x), targeting Java 17. Dance poses are procedural and applied through Mixins; no external animation library is used.

## Build

Install a Java 17 JDK, then run:

```sh
./gradlew genIntellijRuns
./gradlew build
```

The compiled mod jar is written to `build/libs/`. This sandbox did not have a JDK, so the Gradle build could not be run here; compile and test in a Java 17 Forge development environment before use.

## Play

- Put the **Boombox** in your hand and right-click a nearby player or Villager (within 5 blocks).
- Each battle runs four 15-second turns (two per participant), with a four-lane rhythm HUD at 110 BPM. Use **A/S/W/D** or the **arrow keys**.
- PERFECT and GOOD hits raise the score and animate the dancer; misses cause a stumble. Villagers score automatically.
- The winner gets Hero of the Village for 60 seconds and a firework. The battle participants are released after completion.
- Test poses with `/dance test 0` through `/dance test 3`.

## Implementation notes

The `battle`, `network`, `client.gui`, `client.mixin`, and `registry` packages separate session logic, Forge SimpleChannel messages, HUD/input, procedural animation, and item/sound registration. The generated `battle_track.ogg` is a 15-second 110 BPM loop, restarted at turn boundaries.
