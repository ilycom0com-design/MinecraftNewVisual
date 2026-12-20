# Minecraft New Visual

Client-side Fabric project for Minecraft 1.21.4 / Java 21.

## Build
Use JDK 21 and Gradle 8.12:
```sh
gradle --no-daemon build
```

The GitHub Actions workflow builds on pushes and uploads the JAR from `build/libs/` as an artifact.

## Controls
- Right Shift: open ClickGUI.
- Crystal ESP: draws a compact orbiting crystal swarm around other players.
- China Hat: draws a translucent cone above the local player.
- Settings are stored in `config/minecraftnewvisual.json`.

## Current implementation notes
The ViewModel and Ghost Self switches are exposed in the settings UI, but their renderer mixin behavior is not yet implemented. The GUI currently offers click-to-cycle controls for the main visual parameters rather than continuous draggable sliders.
