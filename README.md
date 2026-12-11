# Client Utilities (Minecraft 1.21.11, Fabric, client-side)

One mod with four features and one Mod Menu config screen.

| Feature  | Key (default)        | Config |
|----------|----------------------|--------|
| Gamma    | G (toggle)           | on/off, level 1-15 |
| Free Look| Left Alt (hold/toggle)| mode, third person on look |
| Zoom     | C (hold)             | amount, smooth, scroll to zoom, lower sensitivity |
| Freecam  | O (fixed, hidden)    | none |

Gamma, Free Look and Zoom keys are in Options > Controls under "Client Utilities". Freecam's O key is not registered there, so it never shows up and cannot be rebound.

## Build
Needs JDK 21 and Gradle 9.x (Fabric Loom 1.14 requirement).

    gradle wrapper --gradle-version 9.2.0
    ./gradlew build

Jar: `build/libs/clientutils-1.0.0.jar`. Requires Fabric Loader, Fabric API and (optional) Mod Menu.
If Gradle can't find the Fabric API / Mod Menu versions in `gradle.properties`, set them to the newest 1.21.11 builds.
