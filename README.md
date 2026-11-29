# HexGloop for NeoForge 26.3

**Unofficial port for Minecraft 26.3, NeoForge 26.3.0.98 through 26.3.0.102 and Java 25.** All credit for the original project goes to its original owners, authors and credited contributors. [Original project](https://github.com/SamsTheNerd/HexGloop) · [Pinned source and original notices](https://github.com/SamsTheNerd/HexGloop/tree/c2b5819a2c76e8a9f54c81807873e80066386ec6)

Please do not open pull requests on this fork. Send proposed changes for the original project to its maintainers under their contribution rules. Report problems specific to the NeoForge 26.3 port in this fork’s issue tracker when enabled. See the original material below for its authors, artist, translation, and contributor credits and relative asset links. Recorded attribution: Unstated. Upstream credits samsthenerd.

## Build the port

From the root of a local checkout of the `neoforge-26.3` branch, use JDK 25 and the Gradle wrapper in `port/`. Guide conversion also uses Python 3. The first build needs network access for the wrapper, plugins and ordinary Gradle dependencies.

Set `HEXPORT_MAVEN` to a Maven directory containing the exact paths and SHA-256 values in the [build-input lock](port/dependency-lock.json). Use the pinned Hex Casting JAR and POM and any additional files listed for this project. The historical HexPort-produced artifacts are currently available through the local build-input kit. A fresh checkout needs access to those exact files before it can build.

```sh
cd port
./gradlew "-PhexLocalMaven=${HEXPORT_MAVEN:?Set HEXPORT_MAVEN to the extracted maven directory}" :jar
```

In Windows PowerShell, run `cd port` followed by `.\gradlew.bat "-PhexLocalMaven=$env:HEXPORT_MAVEN" :jar`. The gameplay JAR appears in `port/build/libs/` relative to the repository root. Copy that JAR and its required mods into a fresh NeoForge 26.3.0.98 through 26.3.0.102 profile’s `mods/` directory.

### Required runtime dependencies

- Hex Casting `[1.0.0]`
- Kotlin for Forge `[6.4.0,)`

### Optional runtime integrations

Modonomicon `[2.23.1,)`, WNBOI `[0.0.4+26.3.1]` (client), and MoreIotas for extra iota and label patterns.

Curios `17.0.2+26.3` is available for a separately tested Minecraft 26.3 profile with NeoForge 26.3.0.98. [Curios 17.0.2](https://modrinth.com/mod/curios/version/bSnCUKKF)

### Pinned local build and verification inputs

- `at.petrak.hexcasting:hexcasting:1.0.0+26.3.r34.e4eb6b46ee9b` (pinned-base)
- `com.klikli_dev:modonomicon-26.3-neoforge:2.23.1` (hexgloop-runtime)
- `com.samsthenerd.wnboi:wnboi-neoforge:0.0.4+26.3.1.r34.befe6b72798e` (hexgloop-runtime)

## Notices

LGPLv3 ships with the GNU GPLv3 companion. The original model credits Iron Chests. The historical Iron Chests repository describes its own project as GPLv3. The exact source revision, model identity and any asset-specific terms remain to be confirmed before distribution. Chest behavior and art match the qualified RC3 path. The pinned upstream source remains at the repository root. The NeoForge 26.3 implementation, build, and guide inputs live in `port/`. [Port provenance](port/PORT-SOURCE.json)


## Original upstream documentation

# HexGloop
A very gloopy hex casting addon

## Release behavior

The shared east-facing wawaw drawing uses Hexpose’s range-and-world-bounds query when both addons are installed. The HexGloop action ID and standalone drawing retain the original range-only query.

## Build inputs from public sources

To prepare the locked dependencies from public sources, use the [Hex Casting bootstrap](https://github.com/Dustin-Wleczyk/HexMod/blob/neoforge-26.3/port/README.md#build-from-source) with this port and its producer checkouts. Pass its Maven directory to the documented wrapper command.
