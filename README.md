# RFToolsBase

Base mod for RFTools and McJty tech mods.

Install Patchouli 26.1-94 and McJtyLib 26.1.2-10.0.6-fabric or newer to open
the Technology Guide. It also shows pages from the installed RFTools add-ons,
XNet and Deep Resonance.

The `26.1.2_fabric` branch targets Minecraft 26.1.2 with Fabric, Java 25, Gradle 9.5.1 and Fabric Loom 1.17.17. It ports the 26.1.2 NeoForge implementation using native Fabric entrypoints, lookups, attachments, menus, networking and transactional transfer APIs. Config files use Forge Config API Port.

Build with `./gradlew build`, or run `./gradlew :RFToolsBase:build` from the parent workspace. Development runs use `:workspace:runClient` and `:workspace:runServer`; resource generation uses `:RFToolsBase:runDatagen`.

Builds use the workspace `gradletools.gradle`. A standalone checkout can load `../gradletools.gradle` from its parent or use the matching remote Fabric script.

The shared script uses these Jenkins Fabric artifacts when the corresponding source projects are absent.

- `com.github.mcjty:mcjtylib-fabric:26.1.2-10.0.1-fabric.2`
- `mcjty.theoneprobe:theoneprobe:26.1.2-14.0.0-fabric-4`

Minimum runtime mod versions omit the artifact revision suffix: McJtyLib `26.1.2-10.0.1-fabric` and RFToolsBase `26.1.2-7.0.0-fabric`. TOP remains an optional mod integration. Workspace builds prefer the included source projects.

Validation covers all three builds, generated resources, seven JUnit tests, and an integrated Fabric client/server test against the Jenkins libraries. From the workspace root, run `./gradlew -PfabricPortTests :RFToolsBase:runClientGameTest` to check native energy and inventory rollback, fluid rounding, generation, menus, facade removal and cable/antenna models. The fixture is excluded from release jars.
