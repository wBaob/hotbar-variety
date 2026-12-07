# Hotbar Variety

A client-side Fabric mod for Minecraft Java Edition 26.2. Inspired by [Shuffle by Trikzon](https://www.curseforge.com/minecraft/mc-mods/shuffle).

Install Fabric Loader 0.19.3 or newer and [Fabric API for 26.2](https://modrinth.com/mod/fabric-api/version/0.161.1%2B26.2). Put both mod JARs in your client's `mods` directory.

1. Put building blocks in your hotbar and hold one in your main hand.
2. Press **R** to toggle random selection. After a successful placement, the mod picks a block for your next placement. A slot can be picked twice in a row.
3. Press **Shift+R** to open settings. You can exclude individual slots, weight selection by stack size and turn sounds off. The Controls menu lets you rebind **R** and assign a dedicated settings key.

Build with Java 25 using `./gradlew build` (Windows: `gradlew.bat build`).
Run `./gradlew runClientGameTest` to check the shortcut, saved slot exclusions, and placement behavior in a temporary single-player world.
