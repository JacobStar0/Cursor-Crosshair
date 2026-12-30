# Cursor Crosshair

A client-side Fabric mod by **JacobStar**. Hold **Left Alt** to move the crosshair around the screen while keeping the camera still. Point at a block to place, break or interact with it, or click a hotbar slot to select it.

[Download on Modrinth](https://modrinth.com/mod/cursor-crosshair) · [Release history](https://modrinth.com/mod/cursor-crosshair/versions)

## Installation

Choose the 1.4 JAR for your Minecraft version and put it in the instance's `mods` folder. Install only one Cursor Crosshair JAR at a time. All builds require Java 25.

| Minecraft | Fabric Loader | Source folder |
| --- | --- | --- |
| 26.2 | 0.19.3 or later | MC-26.2 |
| 26.3 | 0.20.1 or later | MC-26.3 |
| 26.4 and 26.4.1 | 0.20.1 or later | MC-26.4x |

## Controls

| Action | Default input |
| --- | --- |
| Move the crosshair | Hold Left Alt and move the mouse |
| Select a hotbar slot | Left-click the slot while holding Left Alt |
| Pick the targeted block | Tap the middle mouse button while holding Left Alt |
| Look around while keeping the crosshair in place | Hold the middle mouse button while holding Left Alt |

Change the activation key under **Options → Controls → Key Binds → Cursor Crosshair**. When you release the activation key, the crosshair returns to the precise center of the screen.

## Compatibility

Axiom and Accurate Block Placement Reborn are optional. Cursor Crosshair integrates with Axiom's Fast Place, Infinite Reach, Bulldozer, Angel Placement and Replace Mode. If Axiom's context menu uses the same key, the menu takes priority. Assign separate keys to use both features.

## Update notifications

When the title screen opens, the mod checks the public Modrinth API for newer stable Fabric releases for your exact Minecraft version. **Update** opens the release page. **X** closes the notice for the current session. **Don't show this again** hides that version until a newer one is available. The preference is stored in `config/cursor-crosshair-dismissed.txt`.

## Build from source

Install JDK 25. In the repository, open the source folder for your Minecraft version. If you downloaded a single source archive, open its extracted folder. Run the command from the directory containing `build.gradle`.

- Windows PowerShell — `.\gradlew.bat build`
- Linux or macOS — `sh gradlew build`

The first build downloads dependencies. The installable file is `build-release-ui/libs/cursor-crosshair-1.4.jar`.

## License

Cursor Crosshair is licensed under the [GNU General Public License v3.0 only](LICENSE).