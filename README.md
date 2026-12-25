# VOID Client — Minecraft 1.21.11 (Fabric)

Client-side mod project. Default ClickGUI key: **Right Shift**.

## Included in this starter build
- CORZ-inspired charcoal / red ClickGUI.
- StorageFinder and SpawnerFinder toggles.
- Configurable highlight colors, opacity, scan radius, and render-mode selection UI.
- Chests, trapped chests, barrels, droppers, dispensers, shulker boxes, and spawners are included in the scan logic.

## Important status
This source project has **not been compiled or tested in Minecraft** in the current environment. The build environment did not have Gradle installed and could not reach the Gradle distribution host, so an installable JAR could not be produced or honestly verified here. Some UI settings are currently starter controls; filled/both rendering modes and persisted config are not implemented yet. The scan currently checks a cube around the player and is intended for local/client-side visibility only.

## Build on a computer
1. Install JDK 21.
2. Install Gradle 8.14+ (or open the folder in IntelliJ IDEA with Gradle support).
3. Run `gradle build` from this folder.
4. The remapped mod JAR will be in `build/libs/`.
5. Put the JAR in the `mods` folder alongside Fabric API for Minecraft 1.21.11.

Versions used: Minecraft 1.21.11, official Mojang mappings, Fabric Loader `0.18.1`, Fabric API `0.141.7+1.21.11`, Java 21.

## Build from an Android phone (GitHub Actions)
1. Create a GitHub account and a **public** repository named `VOID-Client`.
2. Extract this ZIP on your phone using your file manager.
3. In the repository, use **Add file → Upload files** and upload the contents of the `void-client` folder (including the hidden `.github` folder; if your browser hides it, use GitHub's web editor to create `.github/workflows/build.yml` with the workflow from this project).
4. Commit the upload to the `main` branch. GitHub Actions will start the build automatically.
5. Open the repository's **Actions** tab, select **Build VOID Client**, open the completed run, and download the `VOID-Client-1.21.11` artifact.
6. Extract the downloaded artifact ZIP. Put the `.jar` inside your Minecraft `mods` folder. Install Fabric API for 1.21.11 too.

The workflow builds in GitHub's cloud; you do not need a computer. The project itself still needs compile/runtime testing, and a successful workflow is not a guarantee that every feature works in-game.
