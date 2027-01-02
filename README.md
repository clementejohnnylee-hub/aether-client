# Aether Client

A Minecraft 1.21.11 Fabric client for Android, run through Mojo Launcher.

## Features in 0.15
Main menu, Mods Menu with search and categories, HUD editor (drag and resize), FPS, CPS,
ping, coordinates, keystrokes, armor status, potion effects, compass, crosshair, toggle sprint, zoom,
wardrobe with 3D preview (cloaks, wings, hats, bandanas, masks, bodywear, pets, auras), emote wheel, offline account switching, profiles with share codes, mod file on/off and keybinds.

## Layout
- `core/` game-independent logic, tested with `sh core/test.sh`
- `src/client/` the Fabric client
- `src/gametest/` starts the real game in CI and uses every screen

## Install
Put the jar and Fabric API in the `mods` folder of a Fabric 1.21.11 profile. Open the menu
with the Aether button on the pause screen, or bind a Mojo control to Right Shift.

Smooth drawing, icons and the cosmetic renderer are adapted from Saturn Client; the cosmetic designs and emotes are Aether's own. Font: Poppins (SIL OFL).
