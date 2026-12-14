# TaCZ for Fabric & Paper verification

**EN** / [한국어](VERIFICATION.ko.md)

## Initial connection tests

2026-12-15 · Development build `0.1.0-dev` before the rename

The baseline is TaCZ `1.2.0-hotfix-forge-mc1.20.1`. This round covered Paper plugin compatibility, the Fabric handshake, and persistent data (PDC) on a test item. [Upstream release](https://github.com/MCModderAnchor/TACZ/releases/tag/1.2.0-hotfix-forge-mc1.20.1)

| Environment | Result |
| --- | --- |
| Paper 26.4 #67 ALPHA, Temurin 25.0.5.1+2 | Server started, plugin enabled, and `taczport status` and `taczport verify` passed. |
| Paper 1.21.4 #232 STABLE, Temurin 21.0.9+10 | Server started with the same plugin JAR, the plugin enabled, and both commands passed. |
| Fabric 26.4, Loader 0.20.1, Fabric API 0.169.3+26.4, Temurin 25.0.5.1+2 | Two clients joined Paper 26.4 simultaneously. Each request ID matched its response ID, and both clients received the same server session. |
| Shared message codec, Java 21 | Request and response bytes and round trips were verified. Truncated messages, excessive lengths, and invalid flags were rejected. |
| Reproducible build | Built with Gradle 9.8.2 and Loom 1.19.7. An offline rerun of all tasks in the same environment produced identical SHA-256 hashes for both JARs. |

Two offline test accounts connected to Paper 26.4 over loopback. Each client received a `taczport:welcome` containing the ID from its `taczport:hello`. Both replies identified protocol 1 and Minecraft 26.4 and reported pack support as `false`.

`taczport verify` stores a schema number, a unique ID, and a revision in the PDC of a test paper item. It verifies that all three values survive serialization and restoration of the ItemStack.

## Initial build artifacts

| File | SHA-256 |
| --- | --- |
| `taczport-paper-0.1.0-dev.jar` | `795228b75a010d1f08de0d107418393b79bd8cede503c57eb3fdc9c0f35cbbe8` |
| `taczport-fabric-0.1.0-dev.jar` | `121fe00044772bc6d5e315e1d244922b88fa8da4ace8215ea0df8fed2cb2d562` |

The Paper JAR was built against `paper-api:1.21.4-R0.1-SNAPSHOT` with `api-version` set to `1.21.4`. The plugin and bundled shared classes use Java 21 bytecode. The files installed on both servers matched the offline rebuild hash.

## Follow-up tests

- Follow-up gameplay tests cover input, server decisions, ammunition, first-person and observer displays, and inventory persistence after reconnecting.
- Velocity server transfers, Fabric single-player, Vulkan and OpenGL rendering comparisons, default and external gun packs, full upstream feature parity, and compatibility with external mods were outside this test round.

## Verification procedure after the rename

1. Check the fetch and push URLs using `git remote get-url origin` and `git remote get-url --push origin`. Compare the repository ID and visibility on GitHub and check remote branches and tags using `git ls-remote --refs origin`. [Public repository](https://github.com/minsuho/tacz-fabric-paper)
2. Confirm the Gradle project name is `tacz-fabric-paper` and build both JARs. Check the display name and existing mod ID in Fabric's `fabric.mod.json` and the space-free plugin name and API version in Paper's `plugin.yml`.
3. Install the new Paper JAR on both test servers and compare their SHA-256 hashes. Check the plugin name in the server log and the output of `taczport status` and `taczport verify`. The item key remains `taczport:verification_probe`.

## Rename verification results

2026-12-15 · Development build `0.1.0-dev`

- The GitHub repository ID matched before and after the rename. Public visibility and the local origin fetch and push URLs were verified. At the time of the rename, both the local and remote repositories had no commits. [Public repository](https://github.com/minsuho/tacz-fabric-paper)
- The renamed JAR was installed on Paper 26.4 #67 with Java 25 and Paper 1.21.4 #232 with Java 21. Both enabled `TaCZFabricPaper`, reported the project description via `version TaCZFabricPaper`, and passed `taczport status` and `taczport verify`. The PDC root key and three field keys matched the earlier build.
- The Fabric JAR displays **TaCZ for Fabric & Paper** and retains the mod ID `taczport`. The Fabric class files matched byte for byte before and after the rename. The initial server request IDs and both client response IDs were checked again. No Fabric reconnect test was run against the renamed build.

| File | SHA-256 |
| --- | --- |
| `tacz-fabric-paper-plugin-0.1.0-dev.jar` | `b27c4a279e9cb44a0e4fe1dbcb43a62ca930c663554119e9ee7f5c96a0f2adf7` |
| `tacz-fabric-paper-client-0.1.0-dev.jar` | `aa7b8c5bb0457b48068dfa7a787e9a923f3fa63676cdbebfd51540dc8f02cf3e` |
