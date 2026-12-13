# ThunderStorm

Client-side Fabric mod for Minecraft **1.21.11** (Kotlin)

## Features (fully implemented)

- **ClickGUI** — Right Shift. Dark glass + cyan accents + gradients.
- **Combat**
  - Aim Assist (range, smoothness, body part, turn speed, targets)
  - TriggerBot (Crit / Combo / Click + shield break, strafe, jump-only, through walls)
  - AutoTotem (main/offhand + HP threshold, proper inventory swap)
  - AutoSwap (Totem/Head/Shield, main/offhand, keybind activated)
- **Movement**
  - Auto Sprint (water + on-hit options)
  - NoSlow (food + water + speed factor via mixin)
- **Visuals**
  - Particles (types, amount, triggers, dual color + rainbow)
  - World (time / weather / fog)
  - ESP (Box/Square/Skeleton, range, 20 colors, players only, HP/armor flags) — real line boxes via WorldRenderEvents
- **ArrayList** (top-right, rainbow)
- **Keybinds** — Middle-click module in GUI → press key. Works in-game.

## Build

```bash
cd ThunderStorm
./gradlew genSources
./gradlew build
```

Java 21 required.

Jar: `build/libs/thunderstorm-1.0.0.jar`

## Notes

All core logic is present. No empty method stubs for the requested features.
Some mixins beyond NoSlow are still minimal (reserved for future hooks).
Use only in environments where you are allowed to.
