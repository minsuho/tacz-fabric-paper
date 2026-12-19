# TaCZ for Fabric & Paper

[한국어](README.md) | [English](README.en.md)

> This is an unofficial TaCZ port. This is a solo hobby project that I work on in my spare time with help from AI. Updates and issue responses may be slow, and I may miss some reports. Testing is limited, so bugs and compatibility issues are possible. Please report bugs specific to this port only in this repository. [Report an issue](https://github.com/minsuho/tacz-fabric-paper/issues)

The current development build verifies the client–server handshake, Paper item persistence, and a Glock 17 gameplay prototype. The Fabric client can render the Glock 17 from a locally supplied TaCZ 1.2.0 hotfix gun pack. Server-side shooting and reloading were tested through console-driven requests. Full mouse and keyboard input verification is pending. [Verification results](docs/VERIFICATION.md)

[Feature coverage](docs/FEATURE-COVERAGE.md) · [Default pack workbench audit](docs/DEFAULT-PACK-COVERAGE.md) · [Attachment coverage](docs/ATTACHMENT-COVERAGE.md) · [Change history](https://github.com/minsuho/tacz-fabric-paper/commits/main/)

| Module | Verified environment |
| --- | --- |
| Fabric client | Minecraft 26.4, Java 25, Fabric Loader 0.20.1, Fabric API 0.169.3+26.4 |
| Paper plugin | Paper 26.4 and Paper 1.21.4, Java 21 bytecode |

## Build and installation

Build with Java 25. Run `gradlew.bat build` on Windows or `sh ./gradlew build` on Unix-like systems. [Public repository](https://github.com/minsuho/tacz-fabric-paper)

- Put `fabric/build/libs/tacz-fabric-paper-client-<version>.jar` and the Fabric API listed above in the Fabric client's `mods/` directory. The mod is displayed as **TaCZ for Fabric & Paper**.
- Put `paper/build/libs/tacz-fabric-paper-plugin-<version>.jar` in the Paper server's `plugins/` directory. The plugin is named `TaCZFabricPaper`. When upgrading from an early verification build, replace that instance's previous port JAR with the current one.

On Paper, run `/taczport status` to inspect the protocol and server or `/taczport verify` to verify that item persistent data (PDC) survives serialization. Both commands require console or operator access. Fabric records handshake results in the client log.

In a Fabric single-player world, the owner can run `/taczport give` with two free inventory slots to receive a Glock 17 and reserve ammo. Equip it in your main hand and use `/taczport glock-status` to check its ID and ammo. Minecraft saves the equipment with the world.

The Desert Eagle preview uses the default pack's `tacz:deagle` with a seven-round base magazine and separate .50 AE reserve ammo. Use `/taczport give-deagle` in single-player or `/taczport give-deagle <player>` with Paper operator permissions. The Desert Eagle needs the updated client and server when playing on Paper.

The M4A1 preview uses `tacz:m4a1`, a 30-round base magazine and separate `tacz:556x45` reserve ammo. Use `/taczport give-m4a1` in single-player or `/taczport give-m4a1 <player>` as a Paper operator. On the updated Fabric client and server, press `G` by default to switch between semi and auto. Newly issued rifles start in auto and rifles saved by earlier builds open in semi. The selected mode is saved with the item.

Hold an M4A1 and press `Z` on the updated Fabric client, or run `/taczrefit`. Click an EXP3 in your inventory to install it. Click the center slot to return the same item to an empty inventory slot. An operator can supply a test item with `/taczport give-exp3 <player>`. In single-player, use `/taczport give-exp3`. The EXP3 HCOG (`tacz:sight_exp3`) is saved with the rifle. Fabric clients with the sight assets show the attachment and its 1.5× aiming view. Clients without the sight assets use the rifle's existing sights.

Craft an Attachment Workbench at a crafting table using rows `GCG / G G / IBI`, where `G` is glass, `C` is a redstone torch, `I` is an iron ingot, and `B` is a chest. Place the resulting workbench and use it to craft one EXP3 from 14 iron ingots, 5 gold ingots, 8 redstone, and 4 glass blocks in your inventory. Clear, stained, and tinted glass blocks count. The crafted EXP3 can be installed directly in the M4A1 refit menu.

## Optional gun pack

Place an unchanged copy of the TaCZ 1.2.0 hotfix default gun pack that you are permitted to use under `config/taczport/gunpack` in each Fabric instance. The five built-in guns continue to use this path. Each viewer needs a local copy to see the upstream models. A missing built-in model uses its development preview and unavailable audio uses server effects. [Upstream TaCZ release](https://github.com/MCModderAnchor/TACZ/releases/tag/1.2.0-hotfix-forge-mc1.20.1)

For newly crafted pack guns and ammo, place a ZIP with `data/` and `assets/` at its root in `config/taczport/gunpack-zips/` on each Fabric client. This separate folder also accepts the local TaCZ 1.2.0 hotfix JAR. Use one local index entry per full item ID across the directory and archives.

Fabric resolves the gun or ammo index's `display` reference and the display's `slot` PNG for the workbench preview and inventory. Gun displays also support `model`, `texture`, and optional `animation`. A missing icon keeps the base inventory icon. A missing hand model keeps the crossbow display. Other players can see the idle pose when the held item is synced and the model includes a third-person grip locator.

## Optional server-side pack recipes

Place an unpacked pack directory containing `data/`, a ZIP with `data/` at its root, or the official TaCZ 1.2.0 hotfix JAR in `plugins/TaCZFabricPaper/server-packs/` on Paper. In Fabric single-player, use `saves/<world>/taczport/server-packs/`. The server reads this directory at startup or when the single-player world opens. Client models, textures and sounds still use the client path above.

The loader reads TaCZ gun and ammo indexes and workstation recipes. The existing gun and ammo workbenches also list supported pack items on updated Fabric clients. Cycle the result with right-click and craft it with left-click. Crafted items appear in the normal inventory. Pack guns currently support closed-bolt semi-automatic fire and loose ammo, using the local hand model when available and the server's basic effects. Use one recipe per supported result and ingredients the workbench recognizes.

Built-in items keep their existing recipes if pack entries are missing, invalid or conflicting. New items keep their full pack IDs and saved state if a server or world lacks compatible definitions. Equip a pack gun with a compatible definition to use it. The server logs rejected inputs. Pack ammo in iron boxes, scripted behavior and pack synchronization remain outside this slice.

## Upstream and licensing

The port targets MCModderAnchor and the TaCZ contributors' `1.2.0-hotfix-forge-mc1.20.1` release at commit `4a038593b980b901941f54c397afc7854f8b017a`. [Upstream TaCZ release](https://github.com/MCModderAnchor/TACZ/releases/tag/1.2.0-hotfix-forge-mc1.20.1)

The port's code is licensed under [GNU GPL v3.0](LICENSE). The upstream default gun pack assets are licensed under [CC BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/) and are excluded from the current build. [Upstream licensing notice](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/readme.md#license)
