# dihhcpvp's Visual Client

A client-side Fabric visual/HUD mod for Minecraft 1.21.11. It is not a cheat client and does not modify gameplay, combat, movement, packets, or server state.

## Features in v1.1.0
- Right Shift opens the animated visual module menu.
- Toggleable FPS, coordinates, keystrokes, and potion-effect widgets.
- HUD Editor tab: click and drag each visible HUD widget to reposition it.
- Five color themes: Purple, Ocean, Crimson, Emerald, and Mono.
- Client-side HUD only; no server-side installation required.

## Build
Requires Java 21 and Gradle. From this folder run:

```bash
gradle build
```

The mod JAR is generated in `build/libs/`.

## Install
1. Install Fabric Loader for Minecraft 1.21.11.
2. Install the matching Fabric API version listed in `gradle.properties`.
3. Put the built JAR in your `.minecraft/mods` folder.
4. Launch the Fabric 1.21.11 profile and press Right Shift.

HUD positions and theme selections currently reset when the game restarts.
