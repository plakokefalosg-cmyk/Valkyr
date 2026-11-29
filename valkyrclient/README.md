# Valkyr Client (Fabric, Minecraft 26.2)

An all-in-one client-side HUD/utility mod. Original code; no Lunar Client assets or code.

## Build
Requires JDK 25.

    gradle wrapper --gradle-version 9.5.1     # first time only
    ./gradlew build

Output: build/libs/valkyrclient-1.0.0.jar -> put in .minecraft/mods with Fabric Loader + Fabric API.

Check https://fabricmc.net/develop and set `fabric_version` / `loom_version` in gradle.properties
to the exact recommended values for 26.2.

## Use
- Right Shift: open menu (toggle modules, "Edit HUD Layout" to drag/scale)
- C (hold): zoom
- Logo: src/main/resources/assets/valkyr/textures/gui/logo.png
- Config: .minecraft/config/valkyr.json

## Modules
FPS, CPS, Ping, Coordinates, Direction, Speed, Clock, Memory, Keystrokes, Armor Status,
Potion Status, Toggle Sprint, Zoom, Fullbright

## If it fails to compile
Rendering calls are centralised in util/Draw.java. Screen/HUD signatures are in
ValkyrClient.java, gui/MenuScreen.java (logo blit), gui/HudEditorScreen.java.
