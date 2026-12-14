# TaCZ for Fabric & Paper

**EN** / [한국어](README.ko.md)

> This is an unofficial TaCZ port. This is a solo hobby project that I work on in my spare time with help from AI. Updates and issue responses may be slow, and I may miss some reports. Testing is limited, so bugs and compatibility issues are possible. Please report bugs specific to this port only in this repository. [Report an issue](https://github.com/minsuho/tacz-fabric-paper/issues)

The current development build verifies the client–server handshake, Paper item persistence, and a Glock 17 gameplay prototype. The prototype uses a placeholder model. Server-side shooting and reloading were tested through console-driven requests, with full mouse and keyboard input still pending. Upstream rendering and gun pack support are in development. [Verification results](docs/VERIFICATION.md)

| Module | Verified environment |
| --- | --- |
| Fabric client | Minecraft 26.4, Java 25, Fabric Loader 0.20.1, Fabric API 0.169.3+26.4 |
| Paper plugin | Paper 26.4 and Paper 1.21.4, Java 21 bytecode |

## Build and installation

Build with Java 25. Run `gradlew.bat build` on Windows or `sh ./gradlew build` on Unix-like systems. [Public repository](https://github.com/minsuho/tacz-fabric-paper)

- Put `fabric/build/libs/tacz-fabric-paper-client-<version>.jar` and the Fabric API listed above in the Fabric client's `mods/` directory. The mod is displayed as **TaCZ for Fabric & Paper**.
- Put `paper/build/libs/tacz-fabric-paper-plugin-<version>.jar` in the Paper server's `plugins/` directory. The plugin is named `TaCZFabricPaper`. When upgrading from an early verification build, replace that instance's previous port JAR with the current one.

On Paper, run `/taczport status` to inspect the protocol and server or `/taczport verify` to verify that item persistent data (PDC) survives serialization. Both commands require console or operator access. Fabric records handshake results in the client log.

## Upstream and licensing

The port targets MCModderAnchor and the TaCZ contributors' `1.2.0-hotfix-forge-mc1.20.1` release at commit `4a038593b980b901941f54c397afc7854f8b017a`. [Upstream TaCZ release](https://github.com/MCModderAnchor/TACZ/releases/tag/1.2.0-hotfix-forge-mc1.20.1)

The port's code is licensed under [GNU GPL v3.0](LICENSE). The upstream default gun pack assets are licensed under [CC BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/) and are excluded from the current build. [Upstream licensing notice](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/readme.md#license)
