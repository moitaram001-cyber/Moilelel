# Shinnono

Meteor Client addon for Minecraft **1.21.11** (Fabric, Java 21). This is an independent clean-room implementation and does not contain or copy ALICE proprietary code.

## Included
- Meteor addon entrypoint and `Shinnono` category.
- `Easy Place` module with hold-to-place, delay, auto-switch, optional rotation, and air-target support.
- Standard Fabric/Loom build configuration.

## Build
Requires JDK 21 and internet access for Gradle dependency resolution.

- Windows: `gradlew.bat build`
- Linux/macOS: `./gradlew build`

The remapped addon JAR is named `Shinnono-1.21.11.jar` and is written to `build/libs/`. Put it in the same `mods` folder as Fabric Loader and Meteor Client.

## GitHub Actions

Every push and pull request runs the build workflow. After a successful run, open the workflow run and download the `Shinnono-1.21.11` artifact. The artifact contains the real remapped addon JAR, not Meteor Client or a renamed archive.

## Compatibility

The module uses ordinary client placement requests. It cannot bypass server permissions, reach limits, or anti-cheat rules.
