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

## Glock 17 gameplay prototype

2026-12-15 · Base commit `07927ac0668ed24709168d3334b5168953c6be31`

The implementation follows the TaCZ 1.2.0 hotfix data and reload timing for the Glock 17. It distinguishes the magazine from the chamber and handles empty and tactical reloads. [Upstream gun definition](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/data/guns/glock_17_data.json) · [Upstream reload script](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/scripts/xmag_reload_logic.lua)

| Test | Result |
| --- | --- |
| Common module | All 6 JUnit tests passed, covering firing, the last chambered round, empty and tactical reloads, duplicate sequence numbers, cancellation around ammo transfer, packet length and existing HELLO/WELCOME behavior. |
| Paper 26.4 #67, Java 25.0.5.1+2, two Fabric 26.4 clients | Both clients connected simultaneously and completed HELLO/WELCOME. Item grant, equip, local HUD and a separate observer's shot and reload responses were verified. |
| Server authority | Submitting one shot sequence twice consumed one round, from `16+1` to `15+1`. In a separate hit test, the target's health went from `10` to `6`. |
| Reload | Cancelling before ammo transfer and replaying a shot request from before a slot switch left `15+1 / 34 reserve`. Completing the reload yielded `17+1 / 32 reserve`. |
| Movement and reconnect | The server moved the player about 0.90 blocks horizontally during a shot. A separate observer recording showed movement and muzzle flash. Reconnect and server restart preserved the item ID and `17+1 / 30 reserve`. |
| Paper 1.21.4 #232, Java 21.0.9+10 | The same Paper JAR passed the PDC and Glock item checks. An item saved in a chest kept its ID, 7 magazine rounds and 1 chambered round after server restart. |

### Implementation and test limits

- The Paper server validates the session, equipment generation, and request sequence. It deducts reserve ammo at the reload transfer point and stores the magazine, chamber and item ID in ItemStack PDC schema 1.
- Fabric binds attack, hold-to-aim, and R for reload or cancel. The tested Fabric 26.4 instance lacked an input bridge, so a test-only plugin sent requests through the server console to Paper's Messenger. Both clients received results and displayed the HUD and effects. End-to-end physical mouse and keyboard input remains untested.
- The cyan marker belongs to a developer-made placeholder. The JARs contain zero upstream models, textures or audio. The upstream model and gun pack loaders, precise sight alignment, hand and reload animation, and the Fabric integrated server remain pending. OpenGL comparison and Velocity transfer were outside this test.
- Paper 1.21.4 verification covers the same plugin on Java 21 and world save recovery. No Fabric 1.21.4 client took part. The server console test plugin is separate from the product JAR.

| File | SHA-256 |
| --- | --- |
| `paper/build/libs/tacz-fabric-paper-plugin-0.1.0-dev.jar` | `5d4c1a1311bf36d7f650afd980dd93a16da86a55909f16a2e4d4d9f4c7b9d4e0` |
| `fabric/build/libs/tacz-fabric-paper-client-0.1.0-dev.jar` | `a54d3074233f7ede18f69d3443f2b80855e3095ebc4bd1550b3863fddf92798c` |

The Paper JAR hash matched both installations. The final Fabric build was reconnected in both clients to verify the HUD and observer display.

## External Glock 17 gun pack prototype

2026-12-15 · Base commit `a42a7718981fd1af3bc2cf34753db22621f611a6`

Fabric reads the fixed TaCZ 1.2.0 hotfix Glock 17 from the `data/tacz` and `assets/tacz` trees under `config/taczport/gunpack` in each client's game directory. The test used a separate, unmodified local copy of the official definitions, geometry, animation and texture. Each client loads its own assets on startup. [TaCZ asset license](https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/readme.md#license)

- The reference pack loaded 57 bones, five animation clips and a 1024 × 1024 texture. The external model appears in first person and on the equipped player as seen by a separate Fabric client. With the required texture missing, the client uses the cyan development model.
- On Paper 26.4 #67 with two Fabric 26.4 clients, the server console test drove equip, aim, single shots while stationary and moving, and a tactical reload. The player moved 0.90 blocks during the second shot. Reconnecting with the fallback model preserved the same item ID, 17 magazine rounds, one chambered round and 31 reserve rounds. The same Java 21 Paper JAR ran the PDC checks on Paper 1.21.4 #232.
- The official Forge reference and the Fabric clients used a base FOV of 70. The reference footage confirms equip and movement. Equivalent reference aim, firing, reload and an independent reference observer remain unverified. Fabric 26.4 had no compatible official input bridge, so physical attack, use and R input remains unverified. The observer uses Minecraft's two-handed pose and a tactical reload visual for both reload variants. Pack scripts, audio, other guns and other render backends remain outside this verification.
- The development JARs contain no upstream asset files. The Paper JAR keeps `api-version: 1.21.4` and SHA-256 `5d4c1a1311bf36d7f650afd980dd93a16da86a55909f16a2e4d4d9f4c7b9d4e0`. The tested Fabric JAR SHA-256 is `24975b0731d3803c7bca4cdf2dc4f7c779a458b6e1a9cd75c358891bfe70d54d`.

## Glock 17 native first-person arms and iron sights

2026-12-15 · Base commit `05db380a00fa365ddcc5f79cb8f366125422530f`

- Fabric 26.4 submits both native avatar arms and their individual sleeve settings using the pack's hand joints. The rig's animated hand ends remain in place while the native arm mesh keeps its original proportions. Both main hands were checked with the wide model at base FOV 70 and the slim model at base FOV 90.
- One continuous aim transition drives the gun placement, the 60° to 45° model FOV, and the world magnification. At both base FOVs, the final iron sights aligned horizontally with the reticle, with a visible gap below its center. The fixed Forge reference supplied matching hip-fire frames and source behavior. Actual reference ADS remains unverified.
- Two Fabric clients connected to Paper 26.4 #67. Test console requests exercised equip, aim and release, one shot and a tactical reload through the normal server protocol. Both reloads ended at 17 magazine rounds, one chambered round and 32 in reserve. A separate observer saw the held gun. Omitting the texture restored the development model. The official Fabric 26.4 input bridge was unavailable, so physical input remains unverified.
- The Fabric JAR SHA-256 is `a3d5be74a71515b772140c499fac4cea2fa18c265f58d2db6f6d4e40591f11c0`. The same Java 21 Paper JAR passed the general and Glock PDC checks on Paper 26.4 #67 and 1.21.4 #232. The reference JAR and public source were examined for the arm, locator and FOV behavior. The implementation uses Minecraft APIs and loads pack assets from the client's own directory. [TaCZ hotfix source](https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a) · [Refabricated comparison release](https://modrinth.com/mod/tacz-refabricated-unofficial-port/version/aPiOQiFX)

## Glock 17 walking and firing

2026-12-15 · Base commit `3a8ceede89dcc851fb264d26e99fc2ec0806e817`

- The first-person hand pass keeps the vanilla walking phase and reduces its amplitude during recoil. A server-confirmed shot plays the pack's `shoot` clip and adds a brief shared recoil transform to the gun and both native arms. The world camera, arm proportions and existing aim FOV are preserved. The fixed TaCZ source, the decompiled Refabricated binary and both public Refabricated source trees were used as references for the separate movement and firing layers. [TaCZ hotfix source](https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a) · [Modrinth comparison build](https://modrinth.com/mod/tacz-refabricated-unofficial-port/version/aPiOQiFX) · [Sh1roCu 1.21.1](https://github.com/Sh1roCu/TACZ-Refabricated/tree/4b8dc175fe152fd552f587e2fe5c3e45d7bebb4d) · [q144 26.4](https://github.com/q14433686-arch/TaCZ_Refabricated_Unofficial/tree/89d243ea8774e2bac92713cf3e5f3c703cd98f4b)
- Paper 26.4 #67 and two Fabric 26.4 clients ran standing single shots, walking only, and walking single shots before and after the change with both dominant hands and both aim states. The console fixture requested 0.14 blocks per tick for both walking cases. Server samples varied by tick. In the final left-handed ADS pair, both runs moved 1.400 blocks by tick 10 and 3.361 blocks by tick 24. Four accepted shots per client reduced the magazine from 16 to 12 while the chamber stayed loaded. The separate observer received the shot events and displayed the existing third-person gun and muzzle flash.
- The missing-texture test used the existing development model. The same Java 21 Paper JAR passed both PDC checks on Paper 26.4 #67 and Paper 1.21.4 #232. Fabric 26.4's official input bridge was unavailable, so the tests used server console requests. Physical input and equivalent live firing in the reference builds remain unverified.
- The tested Fabric JAR SHA-256 is `6eadd977e01b9abc7537c80613dce919e4d9723f50e91cdf844b21cb8e05bf9d`. The Paper JAR SHA-256 is `5d4c1a1311bf36d7f650afd980dd93a16da86a55909f16a2e4d4d9f4c7b9d4e0`.

## Glock 17 observer grip and aiming

2026-12-15 · Baseline commit `e113c5da486ec233d3c6e42d831fe53f86ae2ca7`

- Two Fabric 26.4 clients and Paper 26.4 build 67 were used to verify grip and aim for both main hands on the standard and slim player models. The standard right-handed and slim left-handed runs also covered entering and leaving ADS, single shots while walking from hip and ADS, reloading, and swapping to a stick. The gun and native arms moved together, and the slide profile was visible in side-on ADS.
- An absent pack directory and a missing required texture both showed the development model and vanilla arms. Observers received reload start and feed events for both empty and tactical reloads. The observer presentation uses the tactical clip for both reload types.
- All six shared tests passed. The same Java 21 plugin passed PDC and Glock state round trips on Paper 26.4 build 67 and 1.21.4 build 232. The test console sent the requests. Physical input and matching in-game scenes in upstream TaCZ and Refabricated remain unverified.
- Tested Fabric JAR SHA-256: `b5957767669a11332a83c33a4ae802d15ce76027df9118979549ff64a8c5a228`. Tested Paper JAR SHA-256: `5d4c1a1311bf36d7f650afd980dd93a16da86a55909f16a2e4d4d9f4c7b9d4e0`.

## Glock 17 empty and tactical reloads for observers

2026-12-15 · Baseline commit `0ec43c42f18c4639a09da8cade80d60ac3490650`

- Paper 26.4 build 67 and two Fabric 26.4 clients were used to record both viewpoints under matching camera conditions. With both sides updated, the observer plays distinct empty and tactical reload clips. Observer packets continue to redact magazine, chamber, and reserve fields.
- Both mixed-version combinations delivered reload start and completion. Observers in mixed sessions played the existing tactical clip. The runs also covered canceling before and after feeding, changing slots, first-person shots while walking, observer aiming, and missing-texture fallback.
- All seven shared tests passed. The same Java 21 plugin passed PDC round trips on Paper 26.4 build 67 and Paper 1.21.4 build 232. Requests came from the test console. Physical input and comparable in-game runs of upstream TaCZ and Refabricated remain unverified.
- Tested Fabric JAR SHA-256: `f48baac0fb9b1d706345991ba13a2eb79ce2ea9264e794fc58bdccbc768a2a00`. Tested Paper JAR SHA-256: `a2d48983cc86721520f62220c5cae2afff3c46c4ed9a7724d58b749aa6bf8f0b`.

## Glock 17 pack audio for shots and reloads

2026-12-15 · Baseline commit `84446e62a672832031e7be1ac940f2c7c760324c`

- Paper 26.4 build 67 and two Fabric 26.4 clients were used to capture Windows process audio for the shooter and observer. Each heard one cue per stationary or walking shot, and four cues for each empty or tactical reload. Canceling before feeding or switching slots stopped pending cues.
- Missing packs, missing sounds, and both mixed-version directions used fallback shot sounds. The updated Paper plugin plays a fallback reload start cue. The old plugin is silent during reloads. Neither product JAR contains original sound files.
- All eight shared tests passed. The same Java 21 plugin passed PDC round trips on Paper 26.4 build 67 and Paper 1.21.4 build 232. Real button input, matching in-game runs of upstream TaCZ and Refabricated, and absolute audiovisual latency in the edited captures remain unverified.
- Tested Fabric JAR SHA-256: `e4223c7bb780f3a7750a6b01265a67526d692dac110e139d44defdc9cf4c0e13`. Tested Paper JAR SHA-256: `67832f8efac491b6eeda1b1ba4e70b74a657621c279593ee757f5f5d90c3d345`.

## Glock 17 across Velocity transfers and reconnects

2026-12-15 · Baseline commit `8460a778c626b89eff76ab0adafa513bb0c192b8`

- Velocity 4.4.0 build 1, two Paper 26.4 build 67 servers, and Fabric 26.4 covered a normal transfer, transfer just after a shot, transfers before and after feeding, and reconnects before and after feeding. The gun ID, magazine, chamber, and reserve matched the departure state on restore and again 50 ticks later. A duplicate shot request counted once.
- Cross-server tests used a QA adapter that serialized and restored full ItemStacks. Reconnects on the same backend used its normal player inventory persistence. External inventory plugins and real key input remain unverified.
- Client logs showed that aim, render, and reload audio tracking were cleared on the first tick without the previous Fabric PLAY listener. Audible output was not measured. Standalone Paper 26.4 and Paper 1.21.4 build 232 on Java 21 passed PDC round trips, and all eight shared tests passed.
- Tested Fabric JAR SHA-256: `fa9bc37db733ffb5675946c77e0d6c93fe67b77adb18c3e469489bab5b99144f`. Tested Paper JAR SHA-256: `67832f8efac491b6eeda1b1ba4e70b74a657621c279593ee757f5f5d90c3d345`.

## Glock 17 in Fabric 26.4 single-player

2026-12-15 · Baseline commit `84511079ce0b25b9282b24ef4fe467cc315c3446`

- The Fabric 26.4 integrated server was used to verify the owner grant command, equipping, single shots and duplicate requests, cancellation before feeding, and empty and tactical reloads. Reopening the world preserved the same gun ID, 16 rounds in the magazine, one chambered round, and 15 reserve rounds. The saved player file contained the same values.
- Leaving single-player during a reload and joining Paper cleared the previous session and transient state. The same Java 21 plugin passed PDC round trips on Paper 26.4 and 1.21.4. Standalone Paper shots, Velocity transfers after a shot and after feeding, and all eight shared tests passed.
- A test mod sent requests through the actual client's PLAY channel. Physical click and key input, visual comparisons, and audible output remain unverified. The single-player path applies to the integrated server's world owner.
- Tested Fabric JAR SHA-256: `3c5eca98f998862f5f6bf777e2fbdf4f9eadb043ebc40fec0a6261d778fc63aa`. Tested Paper JAR SHA-256: `67832f8efac491b6eeda1b1ba4e70b74a657621c279593ee757f5f5d90c3d345`.

## Desert Eagle alongside the existing Glock 17

2026-12-15 · Baseline commit `d0a0f017cc7045ef10a4e4c22f1884252f645303`

- In Fabric 26.4 single-player and Paper 26.4, players switched between the Desert Eagle (seven-round magazine, .50 AE) and the existing Glock 17 (9mm). Equipping, single shots, and tactical reloads used the matching reserve ammo. Reopening the world and reconnecting to Paper preserved both gun IDs and ammo counts.
- First-person tests with the official local pack showed the Desert Eagle model, single shots, and tactical reload. A missing pack showed the development model. Older Fabric clients could still use the Glock on the new server, and the newer client could use the Glock on the old server. The Desert Eagle is disabled on older Fabric clients.
- All ten shared tests passed. The same Java 21 plugin passed PDC round trips on Paper 26.4 build 67 and Paper 1.21.4 build 232. Requests were injected for testing. Physical input, in-game empty reloads and separate observer views for the Desert Eagle, audible output, and matching runs of upstream TaCZ remain unverified.
- Tested Fabric JAR SHA-256: `791d88575d092f03ef2f0678cc1f2609a39354a19c16b080c40b7cbe4602aea3`. Tested Paper JAR SHA-256: `3c27a95e4cd779fea28e420f3f6bd3b5135986042b801a71f778208c7c9ab776`.

## Desert Eagle empty reload and cancellation after feeding

2026-12-15 · Baseline commit `c72a6db6f862e19eb41d1e85c82e19d9f71697ca`

- Paper 26.4 and two Fabric clients captured empty and tactical reloads from the shooter and observer viewpoints. The first cue in each process recording was matched to the corresponding local pack waveform. Both pistols were also tested with aimed single shots while walking.
- Canceling immediately after feeding stopped the reload animation for both viewers and preserved the ammunition already transferred. An observer missing a sound still displayed the cancellation. Missing packs, missing sounds, and the older observer used server fallback sound.
- Reopening the Fabric single-player world after an empty reload preserved the Desert Eagle ID, six rounds in the magazine, one chambered round, five spare rounds, and the existing Glock. All ten shared tests and both pistol PDC round trips on Paper 26.4 and 1.21.4 passed. Physical input and subjective listening were not evaluated.
- Tested Fabric JAR SHA-256: `cc0e9e32c325f950cb3a944dccb053a4f834759285ce4cf9bab7d0740bfe8e2c`. Tested Paper JAR SHA-256: `3c27a95e4cd779fea28e420f3f6bd3b5135986042b801a71f778208c7c9ab776`.

## Glock 17 cancellation after feeding with a missing pack sound

2026-12-15 · Baseline commit `0adffe15cf1347f8b5362f38aed2174503868687`

- With the Glock model installed and a reload sound missing, Paper 26.4 and two Fabric 26.4 clients showed the idle pose for the shooter and observer after canceling immediately after feeding. The same gun ID, 16 rounds in the magazine, one chambered round, and 17 spare rounds were preserved. A normal empty reload finished its animation, and canceling before feeding consumed no ammunition.
- Older Fabric with newer Paper and newer Fabric with older Paper both passed connection and ammunition accounting checks. Cancellation paths involving an older version retain the previous animation behavior. Reopening the single-player world preserved the Glock ID, 12 rounds in the magazine, one chambered round, and no spare rounds.
- The same Java 21 plugin passed both pistol PDC round trips on Paper 26.4 and 1.21.4, and all eleven shared tests passed. Game footage and process audio were recorded. Requests came from a test console or injected test packets. Physical input and subjective listening were not evaluated.
- Tested Fabric JAR SHA-256: `35bd77086504ee50b3c3f71c4ec6c6adbdc08d94bf1b692369f5b67fece04d31`. Tested Paper JAR SHA-256: `5580824ce8acc23675063a44552c51c516e095bfa4ae060507a78b137b4b1937`.

## First M4A1 equipment verification

2026-12-15 · Baseline commit `950f745800b296e9710596389f0d82502d8f8994`

- The official local M4A1 pack was used to verify granting, equipping, aiming, single shots, and tactical reloads on Paper 26.4 and in Fabric single-player. Paper also covered empty reloads and a separate observer. Vulkan and OpenGL rendered the model, and the OpenGL session included an aimed shot while walking.
- The M4A1 used a 30-round magazine and separate reserve ammo. The Glock 17, Desert Eagle, and M4A1 IDs and ammo persisted through a Paper reconnect and a Fabric world reopen. Older Fabric clients could still use both pistols. A missing M4A1 texture used the development model and fallback sound.
- All thirteen shared tests and all three item PDC round trips passed on Paper 26.4 and 1.21.4 with the same Java 21 plugin. Actions were requested with the test console and packets. Physical input, subjective listening, and first-person primary-hand contact remain unverified. Automatic fire and fire-mode switching are outside this stage.
- Tested Fabric JAR SHA-256: `a8d97bfe8d120e731a3135936fe601621b5365c6bec7fa20452ad1d37ec90e48`. Tested Paper JAR SHA-256: `f532334afdfe3a65508d9b1ef5520a75e2392a6b39dbeedbf2683e8f6d37e28d`.

## M4A1 observer muzzle flash and arm placement

2026-12-15 · Baseline commit `5caad2ca3af8d7c91aa254d6be38d4f3fa33990f`

- A separate observer compared stationary hip and aimed shots and an aimed shot while walking. In a representative baseline hip shot, the flame and visible muzzle were about 130 pixels apart. The updated version displayed the flash at the pack muzzle bone. An older Fabric observer and an observer without a pack received the existing flame once for the same shot.
- Wide and slim arms and sleeves were retained for both main hands. The hidden primary hand was checked against the pack reference point using the native arm mesh and the same render matrix. This measures anchor alignment. It does not establish contact across the entire hand surface. Movement at the shot was about 1.20 blocks in the baseline and 0.99 blocks in the updated walking run.
- Fabric single-player covered an approved shot, reloading, and reopening the world. The same Java 21 Paper plugin passed PDC round trips on 26.4 and 1.21.4, and all thirteen shared tests passed. Requests were injected for testing and physical inputs remain unverified. Shooter and observer process audio were recorded separately.
- Tested Fabric JAR SHA-256: `9eec5680addca4cb7f017542632540b0430785f6cb817e5abedf2cea254711c0`. Tested Paper JAR SHA-256: `5cbd6156b9e0463259f8cfa5b759780c681d7e5eeec51ef8bdeec14952261004`.

## M4A1 semi-automatic and automatic modes

2026-12-15 · Baseline commit `9676a8411ad18287576fa07e8e408449e11ca9cc`

- Paper 26.4 and Fabric 26.4 single-player covered mode changes, duplicate single-shot and repeated requests, and stopping on reload or slot changes. Existing items without a mode opened in semi-automatic mode. Newly granted items started in automatic mode. Mode, gun ID, and ammunition persisted across reconnects and reopening the world.
- During a 24-shot Paper test, shooter and observer each recorded 24 visual events and 24 sound starts. Both game processes had separate digital audio captures. The two pistols and the M4A1 on an older Fabric client retained single-shot behavior.
- All sixteen shared tests passed, and the same Java 21 plugin passed PDC round trips on Paper 26.4 and 1.21.4. Tests used the console and injected packets. Physical G and hold-to-fire inputs, Velocity transfer of the new mode, and per-shot subjective listening remain unverified.
- Tested Fabric JAR SHA-256: `5ff1ae1690492955b9d8f73f4b87e67a47a4acd7f8690aa7c9e62bfea71eeb2d`. Tested Paper JAR SHA-256: `13213b8455d95fd3026ebef94c19680d76546be2a4b9334a512a8c9859a10559`.

## M4A1 EXP3 holographic sight

2026-12-15 · Baseline commit `149cdbb32c20e073e736114d3ea880b458ba08a0`

- Paper 26.4 and two Fabric 26.4 clients covered EXP3 attachment and removal, the shooter's 1.5× view and red reticle, and the observer's rendered model. Restarting Paper restored the same gun ID, four rounds in the magazine, one chambered round, automatic mode, and the EXP3.
- Fabric single-player preserved attachment and removal when reopening the world. An older Fabric client and a client missing optic assets used iron sights. Without the pack, the development model was displayed. The two pistols retained their saved state and ammunition.
- All seventeen shared tests passed. The same Java 21 plugin passed attachment and removal serialization round trips on Paper 26.4 and 1.21.4. Console and injected test packets were used. Physical keyboard and mouse input, in-game upstream comparisons, and Velocity transfers remain unverified.
- Tested Fabric JAR SHA-256: `c741dcc3e5ef2b0eb4d1d9a9a4bb8092a9de315d31bc6cfc9a686ecd425f38d5`. Tested Paper JAR SHA-256: `b17b5326f5d60d1c6683ec24dd46d857a2bd7a340c60a4fff01dc65c4886be85`.

## EXP3 refit screen and inventory return

2026-12-15 · Baseline commit `c6d4db455bb793bc79e48ce9ccf82998ef15674d`

- On Paper 26.4 and in Fabric single-player, the refit screen installed an EXP3 from inventory and returned the original item on removal. The Paper test item had the same serialization hash before installation, while stored in the gun, and after return. Removal preserved the installed optic when the inventory was full.
- Tests covered duplicate requests, requests from a closed screen, changing the hotbar slot or gun, and old requests after reconnecting. Restarting Paper and reopening the single-player world verified the stored EXP3, ammunition, and fire mode.
- Shooting and saving worked with an older Fabric client and with no local pack. The same Java 21 plugin passed PDC and full EXP3 item round trips on Paper 26.4 and 1.21.4, and all nineteen shared tests passed. The test mod invoked the slot widget and used test packets. Physical Z and mouse input were not tested.
- Tested Fabric JAR SHA-256: `df455218760e0e997303ce3c858c2b9b1d4a57b351d48473e2de7ced25e2d898`. Tested Paper JAR SHA-256: `7bfd55474e2588f3b706b6bb1f2b567521bc4116d936a7e246bf5b423d0c76d7`.

## Attachment workbench and EXP3 crafting

2026-12-15 · Baseline commit `8804705d408cad3d4a7425855d8a2615e9514c6e`

- A non-operator on Paper 26.4 and a Fabric single-player user crafted and placed the attachment workbench using the normal 3×3 grid. Each crafted one EXP3 with the official recipe counts of fourteen iron ingots, five gold ingots, eight redstone, and four glass blocks, then installed it through the M4A1 refit screen.
- Missing materials and insufficient inventory space preserved the inventory. Tests covered duplicate and closed-screen requests, reopening the menu, restarting Paper, and reopening the single-player world.
- All twenty-three shared tests passed. The same Java 21 plugin passed the existing gun and EXP3 PDC round trips on Paper 26.4 and 1.21.4. Test automation operated the actual inventory slots and block interaction. Physical keyboard and mouse input were not tested.
- Tested Fabric JAR SHA-256: `1104bcec4d7db42d97a325cce99ec2577bee9915129bd8bc2072ccb45c1fbb7a`. Tested Paper JAR SHA-256: `c12a0dfd52bbddf886b5d7fa8b778e4cd1b18ac0b8d3857a9472c79389c8e256`.

## Ammo workbench and M4A1 reserve ammunition

2026-12-15 · Baseline commit `fb1aa8e05f911a4fc41aefd1d7b311e576e32b8a`

- A non-operator on Paper 26.4 and a Fabric single-player survival user crafted and placed the ammo workbench after crafting the iron ammo box. Each crafted 45 in-game M4A1 reserve rounds and loaded them into an existing M4A1. A second craft verified the 60-round stack limit and overflow into another stack.
- Insufficient materials or inventory room preserved the inventory. Duplicate and closed-screen requests did not result in more crafting. The gun ID, mode, EXP3, and ammunition persisted across reconnects and reopening the world. Pistol reserves and the existing EXP3 recipe were also checked.
- All twenty-six shared tests and PDC round trips on Paper 26.4 and 1.21.4 passed using the same Java 21 plugin. A test fixture exercised the actual UI and reload request path. Physical input and breaking and recovering workbenches were not tested.
- Tested Fabric JAR SHA-256: `65c0a19cf8c96fe049756327df2051ab099f6d2b5e5b518ebd0a876d7b755c48`. Tested Paper JAR SHA-256: `c8b8adc9ec72806f6e2bcb3f843a0ed658008bbd8011d5067c980b8fc8026a89`.

## Workbench recovery and relocation

2026-12-15 · Baseline commit `d0c0d2ef68ab2b2ed1829da5c4a8317134345db0`

- A non-operator on Paper 26.4 and a Fabric single-player survival user broke each workbench and recovered one correctly named item. After placing both workbenches elsewhere and reconnecting or reopening the world, each still produced its own recipe output.
- Paper closes the relevant workbench menus when another player breaks the block. After replacing a workbench in the same position, requests from the previous menu left materials unchanged, and the newly opened menu crafted normally. Ordinary barrels and chests remained usable.
- All twenty-six shared tests passed. The same Java 21 plugin passed PDC round trips on Paper 26.4 and 1.21.4. Test requests were sent through the game. Physical keyboard and mouse input were not tested.
- Tested Fabric JAR SHA-256: `65c0a19cf8c96fe049756327df2051ab099f6d2b5e5b518ebd0a876d7b755c48`. Tested Paper JAR SHA-256: `0e12fb4a665e083e2a7705388623df0a57893d7ce606423b98ca6d35dd3a3a85`.

## Iron ammo box storage and withdrawal

2026-12-15 · Baseline commit `4f256b4980191c64cdc832c86070c0c20f91311a`

- A non-operator on Paper 26.4 and a Fabric single-player user crafted 225 in-game reserve rounds and stored 180 in an iron ammo box. One empty inventory slot took 60 rounds at a time. The 120 rounds left in the box survived reconnecting and reopening the world, and all 225 rounds were recovered.
- Other ammo types, ordinary items, and a full inventory preserved the counts. The ammo workbench recipe uses only an empty iron ammo box to preserve its contents. This differs from upstream. The existing EXP3 recipe and ordinary chests were also checked.
- All twenty-nine shared tests passed. The same Paper plugin passed the ammo box PDC and recipe conditions on 1.21.4. Test code operated the in-game inventory. Physical keyboard and mouse input were not tested.
- Tested Fabric JAR SHA-256: `891f68181f2c2a66b2b2107ec37740d89f3dcab44d901cb0c0d2ef89143faf03`. Tested Paper JAR SHA-256: `4ee4e3c3c2fea7f8251212ba781e3f2df8677a76166d6e396590eecd67d52994`.

## Reloading directly from iron ammo boxes

2026-12-15 · Baseline commit `8a73ef3b4aa2d1553f24fcc7aa04e43aa27db64d`

- Paper 26.4 and Fabric single-player covered loose ammunition, iron boxes, mixed sources, and caliber separation using the Glock 17, Desert Eagle, and M4A1. Inventory slot order controls source order. The owner's reserve display sums matching ammunition from both sources.
- Canceling before feeding preserved the ammunition. After canceling after feeding, the M4A1 magazine increased from 26 to 30 rounds. One chambered round and five rounds remaining in the box persisted across a reconnect and reopening the world. Manual withdrawal, the empty-box workbench recipe, and the older Fabric client's reload and shot paths were checked.
- All thirty-one shared tests passed. The same Java 21 plugin passed persistence checks on Paper 26.4 and 1.21.4. In-game requests came from the test path. Physical keyboard and mouse input were not tested.
- Tested Fabric JAR SHA-256: `c8ed04f7a1d39d501190b071656639aa28fae5d5722b1354daf7a6e799e4f241`. Tested Paper JAR SHA-256: `b4897a6b63ad0fc989b2c4130d80ba281c9aaa7cdfc002d63533f8e7f58d272d`.

## Gun workbench and survival M4A1 crafting

2026-12-15 · Baseline commit `14e8c4d3d5fa28d1a9fe1bb1cd7d21d190a0c63c`

- A Paper 26.4 non-operator and a Fabric single-player survival user crafted and placed the gun workbench, then crafted two M4A1 items each. The items had unique gun IDs, empty magazines and chambers, and automatic mode.
- One empty M4A1 was loaded with crafted in-game ammunition. Reconnecting and reopening the world preserved its ID, 29 rounds in the magazine, one chambered round, and 15 reserve rounds. The second gun remained empty. Missing materials, insufficient space, duplicate requests, and requests from a closed menu preserved inventory.
- All 34 shared tests passed. The same Java 21 Paper plugin passed loading, PDC, and recipe registration on Paper 1.21.4. The two pistols, EXP3, ammo, and iron ammo box also passed regression checks. Physical inputs and the Paper 1.21.4 crafting screen were not tested. The upstream default stock remains a separate follow-up.
- Tested Fabric JAR SHA-256: `730f258f7598b6796c9d38499a6c01626bc23819f7097d070322d7fbe67362c9`. Tested Paper JAR SHA-256: `38e41b249638ea299ba89feefa90f36e307a65ef363842f238b9761d180eb123`.

## Choosing Glock 17 and Desert Eagle at the gun workbench

2026-12-15 · Baseline commit `ea5d8424243d5406dcb94d73ee150b8211011681`

- A Paper 26.4 non-operator and a Fabric single-player survival user selected and crafted all three guns at the existing gun workbench. IDs were distinct. Both pistols started empty in semi-automatic mode, and the M4A1 started empty in automatic mode. The Desert Eagle recipe uses one blaze rod, matching the upstream default count for the ingredient without an explicit count.
- After loading with matching ammunition and reconnecting or reopening the world, Glock 17 `16+1/5`, Desert Eagle `6+1/5`, and M4A1 `29+1/15` and their IDs persisted. Tests covered missing materials, inventory capacity, duplicate requests, changing the selection, and closing the menu. An older Fabric client retained the default M4A1 display and the existing equipment state.
- All 36 shared tests passed. The same Java 21 plugin loaded and passed PDC round trips on Paper 1.21.4. Test code called the actual game widget and request paths. Physical keyboard and mouse input and the Paper 1.21.4 crafting screen were not tested.
- Tested Fabric JAR SHA-256: `1e155d0e4a739ea388d4b31f2db2dcb4c70a365229e99cdb81c2cc643275504b`. Tested Paper JAR SHA-256: `ca19fb9a1ae4bb97b52c7fe54aa9223c2de66e16f18a992c603be7e915e24d72`.

## Choosing ammunition at the ammo workbench

2026-12-15 · Baseline commit `2f6e2ea201df89df26bb7fe6e558eff2a2411ac6`

- A Paper 26.4 non-operator and a Fabric 26.4 single-player survival user crafted 5.56×45, 9mm, and .50 AE at the ammo workbench and loaded the matching equipment. Crafting yields 45, 50, and 36 in-game rounds respectively. Loose-stack limits are 60, 60, and 48, and iron box limits are 180, 180, and 144.
- Gun IDs, loaded rounds, and box contents persisted across reconnect or world reopen. Each box returned one stack. Wrong ammunition types, stale or duplicate requests, missing ingredients, and full inventories left the inventory intact. Older ammunition remains loadable and may stack separately when its saved stack limit differs.
- All 38 shared tests passed. The same Java 21 plugin loaded and passed PDC round trips on Paper 1.21.4. Test code exercised the game menus and requests. Physical keyboard and mouse input and the Paper 1.21.4 crafting screen were untested.
- Tested Fabric JAR SHA-256: `39988e3c3c31ddfd8d764a351e4804bfce9781ebab008b3ee4ada076072d0b45`. Tested Paper JAR SHA-256: `3bc26e6adc3cab88fba566da009989b44ea5078386b56a94971e716f4a9aabfa`.

## Default stock on crafted M4A1 items

2026-12-15 · Baseline commit `befc70dacb3a6a16357e2f56564f258c31b4db6a`

- Survival crafting on Paper 26.4 and Fabric 26.4 single-player attached `tacz:stock_m4ss` to new M4A1 items. The local gun pack renders it at `stock_pos` and hides the two built-in stock bones when the replacement model and texture load. An older client or a missing stock texture showed the built-in stock. A guest in an integrated world rendered a static pose from the equipped item without receiving ammunition data.
- Gun IDs, stock, EXP3, loaded ammunition, and automatic mode persisted across a Paper restart or a world reopen. The Paper observer view partly occludes the stock, so the captures were checked alongside geometry and render records.
- All 38 shared tests passed, and the same Java 21 plugin passed PDC round trips on Paper 1.21.4. Physical input and the Paper 1.21.4 crafting screen were untested.
- Tested Fabric JAR SHA-256: `c4799bcf37f3067d6917015914ff6d251fe2ac7ecc71c73a3119b7e4c4abf1fa`. Tested Paper JAR SHA-256: `f22c0a3af5e2b4c04f8ad9df7791494cdffc2ece6cccd43c057ca3ceeecfe4c4`.

## Removing and reinstalling the M4A1 stock

2026-12-15 · Baseline commit `77f1da9dc3fc0ae67b97ebb6d1cc37c43aadab2f`

- Non-operator survival on Paper 26.4 and Fabric 26.4 single-player verified that the M4A1 refit menu returns the stock and preserves its name, lore, and custom data through reinstallation and removal. Full inventories and old or repeated requests left items intact.
- A restart or world reopen preserved the gun ID, EXP3, ammunition, and fire mode. Guests in the integrated world saw the stock disappear and return. A client missing the stock texture used the built-in model for an installed stock and rendered an empty slot as empty. The previous Fabric client rendered the empty slot with the OEM model.
- All 38 shared tests passed. The same Java 21 plugin passed PDC round trips on Paper 1.21.4. A test driver used the game menu and request path. Physical input and the Paper 1.21.4 refit screen were untested.
- Tested Fabric JAR SHA-256: `b7aefdf05976457879210a9376b3dd00fbcf7f7ac1e4bda252698abe3ea9b046`. Tested Paper JAR SHA-256: `68663aecfe16f820025e6b554ca6d7463882e9f7d3fddeb5b3e3876c50bab545`.

## Crafting the M4A1 stock

2026-12-15 · Baseline commit `81cc745acca5cb3ad39a19cb81805ab887fc0a02`

- The attachment workbench now offers EXP3 and the M4A1 stock. One stock costs eight iron ingots and five leather and occupies one inventory slot. Survival tests on Paper 26.4 and Fabric 26.4 single-player crafted both attachments, exchanged stocks, and preserved the returned item's metadata after a restart or world reopen.
- Missing resources, a full inventory, and stale or duplicate requests preserved inventory. All 39 shared tests passed. The same Java 21 plugin loaded and passed PDC round trips on Paper 1.21.4. Physical input and the Paper 1.21.4 menu were untested.
- Tested Fabric JAR SHA-256: `bbe647502a3b14e6b008f529ff451490e7edefc3bcc8ef116758ceecf06643f1`. Tested Paper JAR SHA-256: `2888043449530edd84ae30e06441be9ffe1e4ff3f21f44dcda55be100efcfbe1`.

## Local attachment icons in the game menus

2026-12-15 · Baseline commit `7bdb44a5b5a4d749b471d903d70d72ea51d15c7c`

- Fabric showed the local TaCZ EXP3 and M4A1 stock icons in the attachment workbench, M4A1 refit slots, and inventory. Paper 26.4 and Fabric single-player covered crafting, attachment, recovery, and reconnect or world reopen. Ordinary bricks and amethyst shards retained their icons and counts, and recovered parts retained their names and descriptions.
- The previous client or a missing pack showed the standard item icons. With only the stock PNG missing, the stock used its standard icon and EXP3 retained the pack icon. No upstream textures were added to the product.
- All 39 shared tests passed. The Paper JAR matched the previous Paper 1.21.4 PDC test build byte for byte. Physical input was untested.
- Tested Fabric JAR SHA-256: `f6194cd20ef3b0ce9b57fb18788b9a0c431d8f0d8eb97b36a2b04d90fa99720a`. Tested Paper JAR SHA-256: `2888043449530edd84ae30e06441be9ffe1e4ff3f21f44dcda55be100efcfbe1`.

## Local ammunition icons in the game menus

2026-12-15 · Baseline commit `d0aa6baed83ed4cee7a81165d191eddc75fff8ad`

- Paper 26.4 and Fabric single-player displayed distinct local TaCZ icons for 5.56×45, 9mm, and .50 AE in the ammo workbench and inventory. The screenshots showed readable stack counts after crafting, storing, withdrawing, and reconnecting or reopening the world.
- Normal items and existing attachment icons retained their appearance. Removing only the 9mm PNG left the other icons available. An older client or a missing pack showed the standard item icons. The pack files are loaded locally.
- All 39 shared tests passed. The same Java 21 Paper plugin loaded and passed ammunition, box, and gun PDC round trips on Paper 1.21.4. Physical input was untested.
- Tested Fabric JAR SHA-256: `40fd4401f0a3a016127cefb74fc3e4d8214a188be949b391d5a7e026191ebdae`. Tested Paper JAR SHA-256: `8bc4f5ff701a27798f6448e59229fc5d586e13a1e5f825957fa7686e088fbfcf`.

## Local equipment icons in the game menus

2026-12-15 · Baseline commit `d23a4958b41c56e9cc9d0ea31ec38de6073bb5e4`

- On Paper 26.4 and Fabric single-player, the gun workbench, inventory, and hotbar displayed distinct local TaCZ icons for Glock 17, Desert Eagle, and M4A1. Hover names, the M4A1 HUD, normal items, and existing attachment and ammunition icons were compared with the baseline.
- The new icons persisted after reconnecting or reopening the world. Removing the Desert Eagle PNG only affected that icon. The previous client and no-pack profile used the standard port icons. This check covered recipe selection and existing inventory items.
- All 39 shared tests passed. The Paper JAR matched the earlier Paper 1.21.4 PDC test build byte for byte. Physical input was untested.
- Tested Fabric JAR SHA-256: `65e4b05e904796e4eac30dddf48507f4a13c4fa401357b8aa40e388fc53cfcad`. Tested Paper JAR SHA-256: `8bc4f5ff701a27798f6448e59229fc5d586e13a1e5f825957fa7686e088fbfcf`.

## Default tooltip for equipment with a loaded 3D model

2026-12-15 · Baseline commit `f893feaf817744daaa996d2c8c0d64fd8b62b82c`

- On Paper 26.4, Fabric shortened the three generated default tooltip names when the respective 3D model was ready. With only the 3D texture missing, the Paper fallback label appeared alongside the pack icon. With only the icon missing, the normal name appeared alongside the fallback icon. Fabric single-player kept its existing neutral default names.
- Anvil names, descriptions, and 31 saved stacks matched in each environment after reconnect or world reopen. A player name identical to the old generated default cannot be distinguished by the current item data.
- All 39 shared tests passed. The Paper JAR matched the prior Paper 1.21.4 PDC test build byte for byte. Physical input was untested.
- Tested Fabric JAR SHA-256: `960c9931617fa0b524df514241fa45794277c735bb91a52cb28f4c6e325b3e00`. Tested Paper JAR SHA-256: `8bc4f5ff701a27798f6448e59229fc5d586e13a1e5f825957fa7686e088fbfcf`.

## Gun workbench model in the world

2026-12-15 · Baseline commit `516edfdf512884437201ec0f66f9711ac0ef77da`

- Paper 26.4 and Fabric 26.4 single-player displayed the local gun workbench model at an existing workbench. An ordinary barrel with the same visible name retained its appearance and inventory. The original model proportions were preserved within the existing one-block footprint.
- Breaking the workbench dropped one item. Placing it elsewhere, retracking its chunk, and restarting the world preserved its model and menu. Older Fabric and clients without the pack could still use the barrel appearance and menu. A vanilla client opened the menu through a test event. Crafting requests use the existing Fabric channel.
- All 41 shared tests passed. The same Java 21 plugin loaded on Paper 1.21.4 and passed PDC and workbench restart checks. Physical input was untested.
- Tested Fabric JAR SHA-256: `c10f79e11d3f774a5671d5937fbaf6158a28f686ba884e4d4cb1529d439eda15`. Tested Paper JAR SHA-256: `bf43d6483d13b5a4b1b4f0f680db0573d4824437889634dabf7a86ec3909b9f2`.

## World models for all three workbenches

2026-12-15 · Baseline commit `2310dceedcab90428fc60b9f4119dbc401a9a777`

- Paper 26.4 and Fabric 26.4 single-player showed distinct local models for the gun, ammo, and attachment workbenches. An ordinary barrel with a matching visible name retained its appearance. Survival tests broke, recovered, and placed one of each, then retracked their chunk and restarted the world. Crafting an M4A1, 5.56 ammunition, and an EXP3 checked the menus and inventory changes after relocation.
- New and previous client/server combinations retained the gun workbench appearance. With only the ammo workbench texture absent, that bench used the barrel appearance. With no pack, all three used the barrel appearance and their menus opened.
- All 45 shared tests passed. The same Java 21 Paper plugin loaded on Paper 1.21.4 and passed PDC and restart checks for all three workbench types. Physical input was untested.
- Tested Fabric JAR SHA-256: `529d649a6f71ab7636c4cea062f6611e566ccb8bef28820ad4dceaa4191ce88b`. Tested Paper JAR SHA-256: `a85d222b3e8c14c5b1b0bb1181859476e198bf2a1815138cf1aeb937356c6efc`.

## Separate equipment and ammunition identifiers

2026-12-15 · Baseline commit `20e9562eec287504364664f8761053dd4e7ca12c`

- The three existing guns now reference independent ammunition definitions. Loose-ammo tags 1, 2, and 3 and the iron box's stored caliber IDs were preserved. The shared protocol class files matched the baseline.
- On Paper 26.4 and Fabric single-player, existing IDs, ammunition, mode, names, and iron box contents were checked. Crafting, box-fed reloads, duplicate requests, restart, and mixed versions were tested through internal requests. The compared menu and inventory regions matched the baseline pixel for pixel.
- All 47 shared tests passed. The same Java 21 plugin read nine legacy PDC items on Paper 1.21.4. Physical input and two guns using the same caliber in the same game session were untested.
- Tested Fabric JAR SHA-256: `78fa88c35bf9333b4e91782c4738bfbf3028de34265ce21977e8592107d35016`. Tested Paper JAR SHA-256: `52c0008361137bbc6e9f786d99f3d6ea644d3debf523c67d0851b1fa9bbdc25c`.

## HK416D and shared 5.56×45 ammunition

Baseline port commit `7236756b0fa928f2a16d721a71d5290151a0598f`

- The fixed pack's `tacz:hk416d` index selects the `hk416a5` geometry, textures, slot icon and animation clips. The gun workbench consumes 16 gold ingots, 64 iron ingots and 8 quartz for an empty, closed-bolt HK416D in auto mode. The 30-round base magazine and auto/semi selection use the existing port rules, with the fixed definition's draw and magazine reload timings and a 943 RPM repeat interval quantized at 20 TPS.
- The official recipe specifies `tacz:stock_hk_slim_line`, and the gun data lists `tacz:oem_sight_hk` as a built-in sight option. This step renders the base gun geometry and uses its iron-view locator. The external stock and OEM sight items, attachment and extended magazine rules, Lua state machine, scripted alternate reloads, inspect, unloading and melee remain unsupported. Projectile/drop, armor and hit-zone rules, movement modifiers, authored recoil curves, shell ejection, LOD, offhand and holstered models also remain outside the implemented slice.
- Fabric loads the model and animation locally. The shared display path uses the gun's baked locators, including the muzzle anchor, and selected local shot and reload cues. The held model and slot icon fall back independently to the vanilla crossbow appearance. Missing audio or muzzle resources use the server effects. A previous Fabric client keeps the three original gun recipes and sees a crossbow fallback for an existing HK416D item. HK416D controls require its optional state channel.
- Survival tests used the same loose stack for an HK416D and an M4A1, reducing it from 60 to 30 to 28, and the same iron ammo box, reducing it from 120 to 118 to 117. Gun IDs stayed distinct and the pistols' ammo was unaffected. Paper 26.4 and Fabric single-player used the existing internal requests and game UI calls. Physical input and original in-game parity remain unverified.
- Paper restart and integrated-world reopen retained distinct IDs, M4A1 at 30+1 in auto, and HK416D at 29+1 in semi. Captures show local first-person rendering, the Paper spectator and the integrated-world guest's static equipment view. Paper observer logs record empty and tactical reload plus shot events. All four guns fired in the no-pack Paper regression. The same Java 21 plugin loaded on Paper 1.21.4 and passed HK416D and older PDC item checks. All 50 shared tests passed.
- Fabric SHA-256 `631a1f049ce9bc969f59240affc0ead2c95e7292a92e3ff6813b044349040448`. Paper SHA-256 `3b41745f975242b7bd3a0d031084ba2f28da7e8873c45951f38d051cd2388fad`.

## B93R and burst fire

Baseline port commit `72c0c58655d7aae06990b8c75a7ecd24a5de16d2`

- The fixed pack's `tacz:b93r` uses the existing 9mm items and iron box. The gun workbench yields an empty B93R in burst mode from 21 iron ingots, 5 logs and 2 lapis lazuli. It retains a 20-round base magazine, closed-bolt chamber and burst/semi selection. The local pack supplies the model, slot icon and selected shot and reload clips.
- A single accepted trigger starts at most three shots. At 20 TPS, the 900 BPM definition yields shots at offsets 0, 2 and 3 ticks and an eight-tick trigger cooldown. Each shot that runs reduces the held item's state once and sends the existing shot event. Remaining burst shots are kept in the equipped session. Changing slot or mode, starting a reload or leaving the session discards pending shots while preserving the rounds already spent.
- The gun has its own saved item tag and optional state channel. The existing mode payload keeps semi and auto codes and adds burst code 2. A previous client keeps its original recipe list and a previous server leaves the new item unusable with its vanilla crossbow appearance. The local model and slot icon fall back independently. Paper observers receive shot events with zeroed ammo fields. Integrated-world guests can receive B93R observer events and use the server's basic particles and audio.
- This stage covers the approved trigger, storage and five selected animation clips. The original Lua state machine, selector animations, extended magazine/attachment rules, mode-specific inaccuracy and damage, ballistic and recoil curves, bolt-hold pose, inspection, unloading, casing and LOD rendering remain outside this slice. Tests used internal requests and game UI calls. Physical input and a matched upstream in-game run remain unverified. See [B93R disconnect and reopen](#b93r-disconnect-and-reopen) for the later disconnect checks.
- Survival crafting, duplicate requests, semi fire, one and two rounds remaining, slot cancellation and box-fed reloading passed on Paper 26.4 and Fabric single-player. Reloads drew 20 loose 9mm rounds and then 40 from an existing 9mm box. After restart/reopen, B93R was still 18+1 in burst with the same ID. The four previous guns retained their IDs, loaded counts and modes. Paper and integrated-world spectators received the matching 20 and 41 shot events during their capture runs.
- Previous Fabric with the new Paper plugin and new Fabric with the previous Paper plugin retained the four previous gun choices. The previous Paper server saved and preserved the B93R's ID, rounds and mode. New Fabric without a local pack showed the crossbow fallback and processed a three-shot burst. The same Java 21 Paper plugin round-tripped B93R PDC on Paper 1.21.4. All 53 shared tests passed.
- Fabric SHA-256 `c72105709121d29b1577b3ed147196fc26e80d272d0d2e7b0f44ca19bfd5fc5c`. Paper SHA-256 `082a95758f55ba90d5fb29ed2270ac62caa3013ea6cb1a23b0c88dd4dee5a3c8`.

## Ammunition icon size and stack counts

2026-12-15 · Baseline commit `db2302e9a894464e75e9cbd67eb5fcb82010f7b1`

- Ammunition uses a 16×16 GUI icon at every stack size. For stacks larger than one, the art is drawn two GUI pixels higher to leave room for the regular item count. The pinned upstream 16×16 size was checked against source.
- Paper 26.4 and Fabric single-player screenshots at GUI scales 2 and 3 covered the hotbar, inventory, and workbench previews. Normal items, guns, and attachments matched the baseline in the compared inventory regions. Missing icons still fell back independently.
- All 53 shared tests passed. The Paper JAR was byte-identical to the previous build. Physical input and a matched upstream game capture were untested.
- Tested Fabric JAR SHA-256: `229b4041cfae363ff8de4c7543fc144ce1277c89ba36e487775281ef30be95ee`. Tested Paper JAR SHA-256: `082a95758f55ba90d5fb29ed2270ac62caa3013ea6cb1a23b0c88dd4dee5a3c8`.

## M4A1 muzzle flash from a separate observer

2026-12-15 · Baseline commit `24f36b377db76709800a1ef7ce801df63326410d`

- Stationary single shots in Forge TaCZ and Paper 26.4 were recorded with matching observer placement and field of view. The M4A1's external model now shows a larger, shorter flash for observers using a stock Minecraft spark texture. The representative crop increased from 148 to 444 brightened pixels. Motion and capture sampling affect the footprint.
- The final observer frame at approximately 62 ms after the shot showed the flash had cleared. Three accepted shots each showed one aligned flash. Clients without the pack retained their existing flash; the distance between the fallback weapon model and the effect was present in both builds. The original's separate smoke and wall impact visuals remain follow-up work.
- All 53 shared tests passed. The Paper JAR was byte-identical to the prior build. The original used a test input bridge and the port used its console test path. Physical input was untested.
- Tested Fabric JAR SHA-256: `380eec24f877f26b1c27ef9903075dcc6e24930bd98a0c88c417318c81fa8742`. Tested Paper JAR SHA-256: `082a95758f55ba90d5fb29ed2270ac62caa3013ea6cb1a23b0c88dd4dee5a3c8`.

## M4A1 muzzle smoke for nearby observers

2026-12-15 · Baseline commit `4df82db05e7187bfe65ed920c8e8b7e40d0ecab8`

- In Paper 26.4, the external M4A1 model emitted one group of vanilla smoke particles per accepted shot for nearby Fabric observers. The smoke started at the muzzle and stayed visible briefly after the flash. Representative frames showed it at approximately 99 and 148 ms and clear by 266 ms. It appeared darker and more compact than in the earlier upstream recording.
- Stationary, walking, and mixed-client shots were checked. The smoke was visible around 10.7 blocks and absent around 19.2 blocks. The shooter and observers without the pack received no additional smoke. The mixed-client test captured the fallback flash on the same shots.
- All 53 shared tests passed. The Paper JAR was byte-identical to the prior build. The upstream comparison reused the previous recording. Physical input was untested.
- Tested Fabric JAR SHA-256: `81c244c7654fc523e80eef8cbc8d9eed9350f6e61254691d4410aeee9b3f6f3e`. Tested Paper JAR SHA-256: `082a95758f55ba90d5fb29ed2270ac62caa3013ea6cb1a23b0c88dd4dee5a3c8`.

## M4A1 block-surface impact marks

2026-12-15 · Baseline commit `a17a089e0079a1a8157bf003b2a1f2b66cd64583`

- Approved M4A1 block hits can leave a brief mark on the hit face for Fabric clients with the local model. The mark lasts approximately one second and fades near its end. In Paper 26.4, the shooter and observer recorded matching position and face for all 15 observed hits.
- Paper and Fabric single-player checks covered occlusion, block replacement, and leaving the world. Older and no-pack clients retained the standard impact particles. Partial blocks and near-edge hits use the existing effect.
- All 55 shared tests passed. The same Java 21 plugin loaded on Paper 1.21.4 and passed the existing PDC checks. Physical input, damage behavior, and the 1.21.4 visual effect were untested.
- Tested Fabric JAR SHA-256: `35568a038b651d664822849d9e957368ab7b787c5828ad5a7ceaa7bf534829c3`. Tested Paper JAR SHA-256: `0812ab9eba6f6ffc9a84f19649e05f8d23d860922054bdb621f79796de87ecbd`.

## M4A1 first-person casing effect

2026-12-15 · Baseline commit `89c3e3e32be281d8ca5d0c5f7e8863926c475ac1`

- In the recorded Forge TaCZ comparison, the original showed a casing moving out of the right side of the first-person view. The updated port showed one casing for each of three approved Paper 26.4 test shots, using the ejector visual resources from the locally installed gun pack. No casing was observed from the separate observer view or without the pack.
- An active casing cleared when the client left the world. The recordings were captured with the same first-person framing, with an original semi-auto sample and one approved shot at a time on the port. Local third-person presentation and physical input were untested.
- All 55 shared tests passed. The Paper JAR matched the prior Paper 1.21.4 PDC test build byte for byte.
- Tested Fabric JAR SHA-256: `9d7abb98bb0d275318430d0d88878ca798c2ac67a6ad22921854af9efbff9733`. Tested Paper JAR SHA-256: `0812ab9eba6f6ffc9a84f19649e05f8d23d860922054bdb621f79796de87ecbd`.

## HK416D first-person casing effect

2026-12-15 · Baseline commit `aabd433d76f7262f35ce37e0e59fa0923e332527`

- The original Forge TaCZ and updated port showed a casing moving out of the right side of the first-person view for each of three approved HK416D shots. Paper 26.4 and Fabric single-player confirmed the port's effect. M4A1 and HK416D share a casing resource and use their own locally loaded ejection poses.
- Switching between the two guns and leaving the world cleared the previously active casing. The separate observer and no-pack profiles retained their existing effects.
- All 55 shared tests passed. The Paper JAR matched the prior 1.21.4 test build byte for byte. Physical input and the shooter's third-person view were untested.
- Tested Fabric JAR SHA-256: `63518578702fbd1e9de4a4703e06557ce9ddeede277a1d01809be96d423a5b8c`. Tested Paper JAR SHA-256: `0812ab9eba6f6ffc9a84f19649e05f8d23d860922054bdb621f79796de87ecbd`.

## First-person casings for the three pistols

2026-12-15 · Baseline commit `37e44208e1ef3592fce8e138203b360443cb7484`

- Forge TaCZ recordings confirmed first-person casings for Glock 17, Desert Eagle, and B93R. The port now renders one casing per accepted shot through the existing local gun pack renderer. Paper 26.4 and Fabric single-player both exercised the effect.
- Three B93R bursts on Paper produced nine accepted shots and nine casings. A slot switch after the first accepted shot left one shot and one casing. Leaving the world cleared the active casings. The observer and no-pack profiles used their existing effects, and both earlier gun implementations passed casing checks.
- All 55 shared tests passed. The Paper JAR matched the earlier Paper 1.21.4 test build byte for byte. Physical input was untested.
- Tested Fabric JAR SHA-256: `0756cf0826e3e76edc74f0fcbc1f46b2a1bfc30931afa713b1abf930d37661ed`. Tested Paper JAR SHA-256: `0812ab9eba6f6ffc9a84f19649e05f8d23d860922054bdb621f79796de87ecbd`.

## First-person muzzle flash alignment for the three pistols

2026-12-15 · Baseline commit `fa462abd8689bcd591a20442ed3420234f2ed25f`

- On Paper 26.4 and Fabric single-player, the first-person Glock 17, Desert Eagle, and B93R flash followed each local model's muzzle. The Paper shooter received 10 muzzle effects for 10 accepted shots and no duplicate world flames. A B93R burst was checked across three consecutive frames.
- Separate observers retained their existing effects. A missing pack, missing muzzle bone, or previous Fabric client used its existing fallback. The port uses a vanilla spark and its shape and brightness differ from the recorded upstream flash.
- All 55 shared tests passed. The same Java 21 Paper plugin loaded and passed PDC checks on Paper 1.21.4. Physical input and camera switching were untested.
- Tested Fabric JAR SHA-256: `04c1d5ffdebc15fcd98d748a334a82923fe13a02c61a1b955f84e54000360a99`. Tested Paper JAR SHA-256: `e2a0c0f393749f4cdf5d91ea31ac6df73fc20e8a07ad9bd237c559d3b3891ef4`.

## Brighter first-person pistol flashes and camera switching

2026-12-15 · Baseline commit `390f446b47fc5d7295845218a90abf87a699ee92`

- Fabric 26.4 single-player used a product-authored yellow-white effect with pistol-specific sizes for Glock 17, Desert Eagle, and B93R. The flash retained its muzzle attachment and a 45 ms maximum. Its crossed planes remained visible from both sides.
- Forty approved shots, including transitions to and from front and rear third-person views, each produced one effect path. The log recorded 32 model flashes and eight fallback flame groups. Ten packless shots used the fallback. The previously recorded upstream footage was used for comparison.
- All 55 shared tests passed. The Paper JAR was byte-identical to the previous Paper 1.21.4 PDC test build. Physical input, OpenGL, and a separate observer were not retested.
- Tested Fabric JAR SHA-256: `de9426a516886c3f0cd98d6954b88be3b63d32fc528152bf25b01531c6e757f6`. Tested Paper JAR SHA-256: `e2a0c0f393749f4cdf5d91ea31ac6df73fc20e8a07ad9bd237c559d3b3891ef4`.

## M4A1 and HK416D first-person flash comparison

2026-12-15 · Baseline commit `64b89cc2788538769396769ab2512fa2d109bc40`

- The two rifles use the existing product-authored yellow-white sprite with their own sizes at the model muzzle, for up to 45 ms. The M4A1 flash is wider than HK416D's, following the sampled original recordings.
- On Paper 26.4, stationary and walking ADS tests recorded one flash each from shooter and observer for six accepted shots. The M4A1 rear sight occluded part of the flash during walking ADS. The observed M4A1 smoke and wall mark, shooter casings, and all four packless fallback flashes were present.
- All 55 shared tests passed. The Paper JAR was byte-identical to the earlier Paper 1.21.4 PDC test build. This comparison used test requests. Physical input, automatic fire, and OpenGL were untested.
- Tested Fabric JAR SHA-256: `aa87ab68dde7c2a728294e93622c173a692fe91cbde553d6bc2b5bd646487797`. Tested Paper JAR SHA-256: `e2a0c0f393749f4cdf5d91ea31ac6df73fc20e8a07ad9bd237c559d3b3891ef4`.

## Default stock on newly crafted HK416D items

2026-12-15 · Baseline commit `c3688a4ecf7033c04308d4d9d0409b09116a0eee`

- Crafting an HK416D in survival on Paper 26.4 or Fabric 26.4 single-player saved `tacz:stock_hk_slim_line`. The local pack renders it at the existing stock mount. Existing equipment retained its saved item data.
- The same item ID and attachment were restored after reconnecting or reopening the world. The Paper observer view used a test invisibility effect to expose the attachment and the first-person view was checked against render logs. A missing stock texture, previous Fabric, and no pack used the applicable existing fallback.
- All 55 shared tests passed. The same Java 21 Paper plugin loaded on Paper 1.21.4 and passed ItemStack/PDC tests. Physical input and the 1.21.4 crafting menu were untested.
- Tested Fabric JAR SHA-256: `8cb6e35da1a569f1a2cc16c21259c33c21afb515a80a95f7527d0a5d0a27b1fe`. Tested Paper JAR SHA-256: `30b9bf9d2775ecc257dbd1d313292621e9d71be8f9ed3739739f5ed3d7877b89`.

## HK416D stock removal and reinstallation

2026-12-15 · baseline commit `8388f64a4b667f4e1661030bc06797bb32396f25`

- A non-operator on Paper 26.4 and a survival player in Fabric 26.4 singleplayer each removed one factory stock from the HK416D. After reinstalling and removing a renamed stock, its name, lore and custom tag were preserved. Reconnecting and reopening the world preserved the saved equipment and inventory.
- A full inventory, an incompatible part, and duplicate or stale menu requests left the items and attachment state intact. Paper and LAN observers saw the stock attach and detach. The earlier Fabric build retained its existing official stock rendering. Pack-free and vanilla clients showed the fallback item.
- All 57 common tests passed. The same Java 21 plugin JAR passed PDC round trips on Paper 1.21.4. The game tests used internal requests. Physical keyboard and mouse input and the Paper 1.21.4 refit screen remain unverified.
- Tested Fabric JAR SHA-256: `894cfc7d9f0a4916412b175a783dda3c5fdcbaa2461c8c3f240714126781f9c0`. Tested Paper JAR SHA-256: `56c5697566c1e9982960a21ffd2cb8286a42b86bf96da174cb62b38a3527e3b4`.

## HK416D stock crafting and inventory icons

2026-12-15 · baseline commit `9a7a198e269f0a24d5910d0e85782994337b1d39`

- The attachment workbench cycles through EXP3, the M4A1 stock and the HK416D stock. On Paper 26.4 and in Fabric 26.4 singleplayer, each HK416D recipe consumed 16 iron ingots and five leather for one non-stackable part. Both environments passed crafting, installation, removal and save restoration checks.
- Insufficient materials, a full inventory, incompatible stock swaps and duplicate or stale requests left items and materials intact. An earlier Fabric build crafted the same part with a fallback preview.
- Fabric uses separate locally installed gun-pack icons for the two stocks in the workbench, inventory and refit screen. With only the HK416D PNG missing, only that stock used the fallback. Without a pack, both used their fallback icons. Original assets were absent from both product JARs.
- All 58 common tests passed. The same Java 21 Paper JAR passed the Paper 1.21.4 PDC round trip. Menu checks used internal game input. Physical keyboard and mouse input and the Paper 1.21.4 crafting screen remain unverified.
- Tested Fabric JAR SHA-256: `7a29704538e50c6cec87e31b523e714d933df17d135013f8f6b256a0ad5ceda3`. Tested Paper JAR SHA-256: `dc5c52f814320a3dd69e17f4f6479305238a874b38987ce5c154ab5b2449ebac`.

## B93R disconnect and reopen

2026-12-15 · tested commit `3432fc98ca43fb09d0924f937937aa3b08542f0e`

- On Paper 26.4 at 20 TPS, a normal disconnect after the second processed round discarded the last pending round. The loaded count went from 10 to 8. The observer recorded both shots and the corresponding flash and audio-start events. The departing client received the first shot event. A Paper disconnect after only one processed round remains unverified.
- In Fabric 26.4 singleplayer at 10 TPS, closing the world after the first processed round discarded both pending rounds. The loaded count went from 13 to 12. The LAN observer recorded one shot, one particle event and one audio start. The test restored 20 TPS after reopening the world.
- Both environments restored the same item ID, loaded count and burst mode. No previous burst resumed during the observed idle window after return. A fresh trigger produced three processed rounds in each environment. Normal full bursts and slot-change cancellation served as controls.
- The build and 58 common tests passed with the same JAR hashes as the preceding stage. The Paper JAR matched the previously verified Paper 1.21.4 PDC build. The checks used internal test input and the normal disconnect or world-close path. Physical input and listening tests remain unverified.

## Server-side gun-pack recipes

2026-12-16 · tested baseline `d78764025e82ed88193f3c8b483f42ca041697f1`

- Paper 26.4 and Fabric 26.4 singleplayer used an unpacked external test pack to craft one Glock 17 from three iron ingots and 11 rounds of in-game 9mm from two copper ingots. Both environments equipped the new item and restored the existing five gun types, attachment data and ammunition totals.
- The pinned TaCZ archive supplied eight recipes for the five supported guns and three ammo types. Paper restored the built-in recipes after duplicate definitions, and Fabric singleplayer did the same after pack removal. A unit test also read a ZIP with `data/` at its root.
- All 62 common tests passed. The same Java 21 Paper JAR passed eight PDC round trips on Paper 1.21.4. The game checks used internal input. New equipment IDs can be read as definitions. Crafting, equipping and saving equipment with those IDs need further implementation.
- Tested Fabric JAR SHA-256 `0d9f25281089b4c2556ad632c79d20c9f6756282de63bd03f70205f91034c2e9`. Tested Paper JAR SHA-256 `7d7855455d5d9a7b60dc9e9dd271431747b31b0643c5db269ffd31fabc7190ce`.

## Crafting and saving independent ZIP pack items

2026-12-16 · tested changes based on `ae571ed1b25a34656ddcc6a2517de35ef57b1ede`

- Paper 26.4 and Fabric 26.4 singleplayer crafted, equipped, loaded and fired the asset-free ZIP fixture's `north:trainer` and made its `north:cartridge` ammunition. Three iron ingots produced the gun. Two copper ingots produced eight cartridges. Feeding used five matching rounds and left all eight `south:cartridge` rounds intact. The tested shot left three rounds in the magazine and one chambered.
- Paper rejected equipment activation when the same full ID came from a pack with a different magazine capacity. Fabric rejected activation after pack removal. Both preserved item UUID, counts and namespaced IDs and restored function after reopening with matching definitions. Singleplayer also crafted `south:trainer` as a separate item and rejected crafting into a full inventory. Replaying a spent craft token left the materials intact.
- On Paper 26.4, the pinned official pack supplied the `tacz:m9a4` recipe. The new equipment used the existing 9mm ammunition and fired one approved round. The preceding Fabric client continued to show the five built-in gun choices and crafted a Glock 17. The server kept new items in inventory and showed an upgrade notice when that client held one.
- Gradle build and 65 common tests passed. The same Java 21 Paper JAR loaded on Paper 1.21.4 #232, where the eight legacy checks and both external gun-and-ammo PDC checks passed. In-game checks used internal test input. Physical input, pack-specific models, scripted behavior and other upstream equipment combinations remain unverified.
- Tested Fabric JAR SHA-256 `42db3c0349a55ede14ff2028752577aecc9e5c12b13ae3ab9e0b3c6cbc543514`. Tested Paper JAR SHA-256 `1b991e2cb536125b2580724360df15d6b3f9221a6d9a5e1c6fae06e28fa9117e`.

## Local pack inventory icons and held models

2026-12-16 · tested baseline `3560a993df2f5c1825e3e89f58c9d76208bdd7d3`

- Paper 26.4 and Fabric 26.4 singleplayer displayed locally installed icons and first-person models for the official M9A4 and an independent ZIP. Inventory and workbench previews distinguished items with the same short name in two namespaces. A separate Paper viewer saw the held models in their idle pose. Remote aiming and reload poses remain unverified.
- An absent icon used the default icon while retaining the model. An absent model texture used the crossbow fallback while retaining the icon. The older client, older server, pack-free client and five existing equipment types were checked separately. Saved item identity and loaded ammunition survived reconnect and world reopen.
- The Paper actor and viewer each requested 65 models and 176 icons in sequence. Late entries and the first evicted entry rendered again within the 48-model and 160-icon limits. The visible actor and observer assets stayed available during replacement. The synthetic ZIP's arm pose was adjusted in its fixture, and the official M9A4 comparison retained its original pose.
- The full build and 65 common tests passed. The Paper JAR matched the previous Paper 1.21.4 PDC test artifact. The game checks used internal test input. Physical controls remain unverified.
- Tested Fabric JAR SHA-256 `e2958620d35bdb65994f9f6f7c016855fdcc405f5f66e529f88740e12687bfe1`. Tested Paper JAR SHA-256 `1b991e2cb536125b2580724360df15d6b3f9221a6d9a5e1c6fae06e28fa9117e`.


## Additional official workbench equipment

2026-12-16 · tested changes based on `495b03d`

- The pinned official pack contains 70 gun indexes and 25 ammo indexes. The product read 69 gun and 25 ammo definitions. Its current-client workbench lists grew from 12 to 13 guns and from 20 to 21 ammo types. The server now counts ingredients across inventory stacks. The four ingredient preview slots retain legal item-stack sizes and the lore shows the full requirement. [Full-ID audit and remaining blockers](DEFAULT-PACK-COVERAGE.md)
- Paper 26.4 and Fabric 26.4 singleplayer both crafted, displayed, equipped and restored five official guns. M1911, M9A4, SKS Tactical, and Timeless .50 also loaded and fired one approved game shot each. SCAR Mk20 used 96 iron across stacks and was equipped and restored with an empty magazine and chamber. Its official .308 recipe still requires multi-stack output.
- Both environments crafted and saved five official ammo types. The 9mm, .50 AE, .45 ACP, and 7.62×39 results fed the four tested guns. The 50 BMG recipe consumed 110 copper across stacks and produced 24. Repeated use of its spent token left the remaining materials intact. Inventory and held captures used the installed official assets.
- The independent ZIP’s gun and ammo passed crafting, loading, firing and restoration on both platforms. The old Fabric client retained existing equipment and showed the fallback for a newly crafted M1911. All five older gun types were present in the Paper reconnect check. Singleplayer kept the M1911’s UUID and loaded count when the pack was removed, and resolved the same item after the server-side pack was restored.
- The Gradle build and 66 shared tests passed. The same Java 21 plugin JAR loaded on Paper 1.21.4 and passed built-in and external ItemStack/PDC checks. Gameplay used internal game requests and a server console. Physical input, observer rendering, and upstream advanced actions remain unverified in this stage.
- Tested Fabric JAR SHA-256 `65f3eff48121c81c568c76bad7d04fdcbd8e7f7412edac3ccb189f7465e67975`. Tested Paper JAR SHA-256 `5d45237a6ad727fe00140c80c39b9efcc7823250cfb64dea85cea61e50e8c3c4`.


## Crafting ammunition across stacks

2026-12-16 · tested changes based on `93ad43b`

- The official workbench still lists 13 guns and now lists 24 ammo types, up from 21. Paper 26.4 and Fabric 26.4 singleplayer preserved the original batch sizes for .308 (60, in stacks of 48+12), .22 WMR (100, in stacks of 64+36), and 7.92×57 (48, in stacks of 36+12). The preview count fits one stack and the tooltip name gives the total.
- Both environments placed .22 WMR into the two slots freed by consuming the ingredients in a full inventory. A .308 trial with room for 59 rounds left all 36 slots intact. With room for 12 in a matching partial stack and 48 in a freed slot, a full 60-round batch succeeded. Replaying the same approval tokens left every slot intact.
- SCAR Mk20 loaded 10 crafted official .308 rounds and fired one approved game shot in both environments. The same equipment UUID, magazine 8 plus one chambered, and 86 loose .308 rounds were recovered after reconnecting or reopening. The other ammo stacks, 50 BMG, EXP3 and independent ZIP recipe results were preserved. The pre-change `93ad43b` Fabric client produced a second .22 WMR batch on the new Paper server, leaving 200 rounds across four legal stacks.
- Cumulatively, both environments have crafted, equipped, fired and restored five official guns and crafted and saved eight official ammo types. Five of those ammo types fed sampled guns. [Full-ID audit](DEFAULT-PACK-COVERAGE.md)
- Gradle build and 69 shared tests passed. The same Java 21 plugin JAR loaded on Paper 1.21.4 and passed PDC round trips for existing items, the three split outputs and SCAR Mk20. Runtime actions used internal test requests and a server console. Physical controls remain unverified.
- Tested Fabric JAR SHA-256 `2f0868a566482e634eff0bc15e1ac2691504655b58bbe0647ef675cc39f34cce`. Tested Paper JAR SHA-256 `8dc6f871b38f0cc4238a1095ebc45b8f78ab0c1944e3c81a2c5b8eced8f1e317`.


## M107 crafting and the factory Contender scope

2026-12-16 · Public main baseline `bf5a566`

- The pinned M107 recipe supplies five ingredients and the result’s `tacz:scope_contender`. The official workbench lists 14 guns, up from 13, and 24 ammo types. The scope is installed on the crafted result. The result tooltip shows the required and available counts for the fifth ingredient, which is beyond the four material slots. [Full-ID audit](DEFAULT-PACK-COVERAGE.md)
- Paper 26.4 #67 with a non-operator survival player and Fabric 26.4 singleplayer both verified workbench selection, crafting, the inventory icon and first-person model, and restore on reconnect or world reopen. A one-blaze-rod shortage consumed no ingredients and a spent token could not craft twice. The gun started at 0+0. Both environments loaded 10 of the 24 crafted 50 BMG rounds and recovered the same gun UUID and Contender with 9 in the magazine, 1 chambered and 14 spare.
- Omitting only the Contender definition on Paper or in the singleplayer world removed the M107 recipe from the selection cycle. The saved gun still equipped with the same counts and scope ID, and the intact local display pack still rendered the scope.
- Fabric uses the installed pack’s `scope_pos` and `scope_view`, zoom 4.25 and model FOV 36. Basic ADS showed the target and central reticle using world FOV interpolation and the model’s ocular ring. Upstream stencil and separate lens compositing, refit and extended magazines are outside this implementation. Removing only the scope UV texture kept the body, icon and stored scope ID and switched to iron sights in both environments.
- Both environments preserved the five existing gun states, M4A1 EXP3 and both stocks and checked independent ZIP gun and ammo crafting. Paper 1.21.4 #232 loaded the same Java 21 Paper JAR and passed PDC round trips for the five built-ins, independent ZIP, crafted M107 with its scope, and older M107 without a scope marker. Gradle build and 70 shared tests passed.
- Tests used internal game requests and the server console. Physical input and M107 firing were outside this pass. Original assets were read from the local pack installation.
- Fabric JAR SHA-256 `09a9c49b00865c014a621a7a28fd59741c2772991520f5edf9c012a76edb80db`. Paper JAR SHA-256 `f19a3223c9ff5129c8c9feca6027fed1ec89da93d6f63e246ef9d2bb185cf9e9`.


## Pack-scope refit and persistence

2026-12-16 · Public main baseline `dd4765d`

- The pinned game checks slot type and the gun’s individual allow list. The M107 recipe specifies Contender, and `tacz:scope_lowsight` allows direct reinstallation. Both M107 and SCAR Mk20 allow EXP3 through `tacz:scope`. SCAR Mk20 rejects Contender. An older M107 with only its factory scope ID can return one physical part when the active pack recipe confirms provenance. [Full-ID audit](DEFAULT-PACK-COVERAGE.md)
- Paper 26.4 #67 non-operator survival and Fabric 26.4 singleplayer detached the factory Contender, replaced it with EXP3 and reinstalled it using the existing refit screen. SCAR Mk20 mounted and removed EXP3 and showed both ADS states. Returned parts retained their name, lore and custom tag. Reconnect or world reopen preserved the saved inventory and five existing guns. A full inventory, an incompatible Contender and a replayed token left inventory unchanged.
- The previously saved independent ZIP gun `north:trainer` had no gun crafting recipe in this test pack. With a declared scope slot and allow list it still mounted, rendered and returned the real EXP3. The saved M4A1 EXP3 and both stock items were checked for regression.
- The older `dd4765d` Fabric client kept the saved SCAR Mk20 attachment ID and used its iron-sight fallback. Its existing refit screen returned and reinstalled the same EXP3. Removing only the Contender UV in singleplayer restored iron sights and preserved the M107 body, scope data and refit access.
- The identical Java 21 Paper JAR passed PDC tests on Paper 1.21.4 #232 for the five existing guns, independent ZIP, M107 factory scope and the real EXP3 stored on SCAR Mk20. Gradle build and 72 shared tests passed.
- Tests used internal game requests and server console input. Physical keyboard and mouse, adapters, upstream lens compositing and extended magazines were outside this pass. Original assets were read from the local pack installation.
- Fabric JAR SHA-256 `1e001d0bfa78e1f81ad389ea63e7421bc7d428556d59e431d7063dc477d87c3e`. Paper JAR SHA-256 `f698d64d1150d8d760fb1789b1dfa5dcaf1af21c8d67e67728b60533ecb38685`.

## SCAR Mk20 level 1 extended magazine

2026-12-16 · Public main baseline `bf1e293`

- The fixed TaCZ 1.2.0 hotfix pack supplies the compatibility tag and the `tacz:extended_mag_1` recipe. Paper 26.4 #67 and the Fabric 26.4 integrated server used the existing attachment workbench to craft two distinct parts in survival. Official crafted `tacz:308` supplied the existing SCAR Mk20, whose magazine limit rose from 10 to 12. The HUD shows the chamber separately. The base and level 1 use the pack's separate empty and tactical feed and ready times. [Default pack coverage](DEFAULT-PACK-COVERAGE.md)
- Both game environments preserved the gun ID and restored a loaded magazine of 12 plus one chambered round. Exchange emptied the magazine, retained the chamber, and returned the actual part's name, lore, and custom tag. Installing the magazine on an M107 was rejected. With 36 storage slots occupied, detach left the inventory and loaded magazine alone. Freeing one slot returned the part and put precisely 12 overflow rounds in the world. Replaying the used request left the result unchanged. An existing M4A1 consumed all 12 rounds from the iron ammo box in each environment.
- Paper 1.21.4 #232 loaded the same Java 21 plugin JAR as Paper 26.4. PDC round trips covered the five built-in guns, independent pack IDs, M107 Contender, SCAR EXP3, and the loaded extended magazine with its complete part metadata. A missing catalog left the expanded item's stored data intact. Gradle build and 76 common tests passed.
- With the `bf1e293` Fabric client connected to the new Paper server, the same gun ID, 12 plus one chambered, and stored part survived. Fabric single-player restored the expanded item after removing and returning the server pack. Without that pack the item remained saved but could not be equipped. With only the local display pack removed, the restored part used the fallback icon and the item remained usable. SCAR EXP3 and M107 Contender showed their reticles in both test environments.
- The tests used in-game internal requests and a local console, with no physical keyboard or mouse input. The local icon, HUD, and supported magazine state use the existing renderer and menu. The dedicated magazine 3D model, attachment-specific animation, higher tiers, and the upstream creative-mode refill rule remain open. Original assets are read from the local installation.
- Fabric JAR SHA-256 `b6fb2fdb562f8376681cb76f93bcce983a768f656e504807efdee807c0e7b5c1`. Paper JAR SHA-256 `1f2e344614f3a73855506510fe506fa8b1c29f694c4d1ed58a1b21d9c0889cd3`.

## SCAR Mk20 level 2 and 3 extended magazines

2026-12-16 · Public main baseline `4a451b7`

- The fixed TaCZ 1.2.0 hotfix pack allows all three standard extended magazines on the SCAR Mk20. The original level 2 recipe uses 20 iron ingots, 8 gold ingots and 8 lapis lazuli. Level 3 uses 32 iron ingots, 12 gold ingots and 3 diamonds. Each produces one part. The fixed pack's base and level 1–3 magazine limits are 10, 12, 15 and 20. The HUD counts the chamber separately. Empty and tactical feed/ready ticks are 41/51 and 24/41 for the base, 43/52 and 26/44 for level 1, 45/57 and 28/46 for level 2, and 49/59 and 34/50 for level 3. The times come from the pack's game definitions and were checked in the common tests. [Default pack coverage](DEFAULT-PACK-COVERAGE.md)
- A non-operator on Paper 26.4 #67 and a survival player on the Fabric 26.4 integrated server crafted levels 2 and 3 with the original slot icons. Both loaded the previous level 1 save, exchanged 1→2→3→1, and restored the same loaded level 3 item with 20 in the magazine and one chambered. The upper tiers loaded 14+1 and 19+1 from empty, then 15+1 and 20+1 with a chambered round. Exchanges returned all magazine rounds and the actual part with its name, lore and custom tag. Full storage blocked removal. With a single free slot, removal returned the part and dropped 20 rounds once. Replay attempts and an incompatible M107 request left the resulting inventory intact.
- The `4a451b7` Fabric client retained the saved gun and 20+1 on the new Paper server, with the old fallback icon. In single-player a missing server pack disabled equipping while keeping the item and counts; restoring that pack brought it back. Without the display pack the part used the fallback icon. M107 Contender and SCAR EXP3 reticles remained visible on both test environments. The three existing workbench menus and representative recipe previews were checked on Paper.
- The same Java 21 Paper JAR loaded on 26.4 #67 and 1.21.4 #232. The 1.21.4 PDC tests round-tripped all three loaded magazine tiers with full part metadata, existing gun data and optics. Gradle build and 76 common tests passed. Physical input, the original game at runtime, and dedicated magazine 3D and animation are outside this test. The game scenarios used a local console and internal test requests.
- Fabric JAR SHA-256 `9f11b9b914bdc45a204a85dfd5728d5861ec6ed5a40a716836d81107ce6540c7`. Paper JAR SHA-256 `31b5dc34ed83903bd3b7e3b8e65855336bf59f2443f87378905323ef8aa6094f`.

## SCAR Mk20 first-person magazine models and reloads

2026-12-16 · Public main baseline `6f94cb4`

- The fixed TaCZ 1.2.0 hotfix display uses one gun geometry with four magazine branches, even though the attachment display definitions supply slot icons only. The original first-person state machine selects eight reload clips by the installed tier and whether both the magazine and chamber are empty. The port reads each matching mesh and clip from the local pack. The additional magazine copies the selected geometry when the active clip exposes its anchor. The original tier 3 tactical clip keeps that anchor hidden.
- Paper 26.4 #67 and Fabric 26.4 single-player recorded the base plus tiers 1–3, each from the same viewpoint within its environment. Empty reloads fed 9, 11, 14 and 19 into the magazine plus one into the chamber. Tactical reloads topped up to 10, 12, 15 and 20. Feed and ready remained server events, and the local authored clip returned to idle at its original duration. Cancel before feed kept 19+1 and reserve 140; cancel after feed kept 20+1 and reserve 139 and immediately returned to idle. Hotbar switching and reconnecting cleared the old animation. The same gun and attachment metadata, EXP3, the existing M107 and its 50 BMG stacks survived. All five built-in guns played their existing first-person reload clips on Paper.
- Without the client display pack, the item used its fallback in both environments and continued to load and save. A dedicated, optional owner-only channel carries explicit SCAR cancellation in the existing pack-state byte format. Older clients still receive the established pack state. No transfer of detailed ammo or reload variants to observers was added.
- The same Java 21 Paper JAR loaded on both Paper builds and passed all three tiers and the existing PDC checks on 1.21.4 #232. Gradle build and 76 common tests passed. The port recording used the internal test bridge and server console. Physical input and a fresh upstream runtime comparison were outside this check. Camera, audio, the general Lua state machine, and tier-specific observer animation remain out of scope.
- Fabric JAR SHA-256 `f70aded2499b6f32e3d70a01f77e4937de4c1cb4ef8fcd3b2051ecb2ce531014`. Paper JAR SHA-256 `0ba0c94b1bf98f28896f6ac5ffec0224f2e4ed56c2a975fee658ebac5bcb7951`.

## Pack gun first-person muzzle flash

2026-12-16 · Public main baseline `7b6eb3d`

- Fabric attaches the existing flash sprite to the animated `muzzle_flash` bone of a local pack model. The fixed TaCZ 1.2.0 hotfix gives the SCAR Mk20 and M9A4 scale values of 1.25 and 0.4 and uses the standard 20 ms game particle for both. Missing models or muzzle bones retain the vanilla effect. The product reads the installed pack and uses its own flash sprite.
- On Paper 26.4 #67 and the Fabric 26.4 integrated server with a separate loopback LAN viewer, hip-fire and aimed samples for both guns each spent one round and rendered one muzzle flash for the shooter. The fallback replay sent one vanilla flame event to each viewer. When the shooter used the model flash, only the separate viewer received that event. In an independent test ZIP, `north:trainer` rendered an attached flash while `south:trainer` used the fallback. Sending the north ID while holding the south gun preserved the south gun's normal shot and fallback.
- Removing the client display pack retained the vanilla effect for both guns on Paper and Fabric single-player. The previous `7b6eb3d` Fabric build also received the fallback on the new Paper server. The five built-in guns retained their first-person effect path and shell render submissions. On both current servers, the SCAR Mk20 level 3 magazine kept 20+1 after cancelling a reload after feed and returned to idle.
- The same Java 21 Paper JAR loaded on Paper 1.21.4 #232 and passed the existing PDC round trips and all three SCAR magazine tiers. Gradle build and 78 common tests passed. Approval and rendering were exercised through internal test requests and a server console. Physical input and a new upstream runtime comparison remain unverified.
- Fabric JAR SHA-256 `1b7414e885b1a5b7035d5e973d482e40e1e0d6f181305baf1f86a2951c96f0da`. Paper JAR SHA-256 `b3bd246f1c97e613df8314610823a7bce0d25ead6f9d340ba00173b462ae1ff0`.

## Pack gun muzzle flash for observers

2026-12-16 · Public main baseline `b5a6cee`

- Nearby observers tracking the shooter in the same world receive one visual event per approved pack-gun shot when their client supports the channel. The event contains the shooter's entity ID, the complete pack gun ID, and the vanilla fallback position. The client uses the muzzle bone in the model actually submitted by the observer's arm layer. If that layer cannot show the effect, the client plays one vanilla flame event at the supplied position. Recipients on the old protocol receive the existing server effect.
- Paper 26.4 #67 and the Fabric 26.4 integrated server each had a separate observer. SCAR Mk20 and M9A4 were tested stationary from the hip and aimed, while walking, after changing guns, and after the observer reconnected. The camera comparison shows the flash on both actual gun models. The observer still uses the existing third-person pose while the shooter aims. No ammo counts, magazine state, or aiming controls are sent in the visual event.
- In both environments, the independent `north:trainer` used its model flash and `south:trainer` used the client fallback because its local model lacked the muzzle bone. With all local packs removed from the observing client, each official gun produced one client fallback. An occupied off hand and the old `b5a6cee` observer each received one server flame event. The shooter retained the first-person effect, and all five built-in guns retained their existing shooter flash route and shell rendering on Paper.
- The same Java 21 plugin JAR loaded on Paper 1.21.4 #232 and passed existing PDC round trips. The full Gradle build and 80 common tests passed. Real-time recordings used internal test input. Still captures of the new flash held the already presented frame briefly in the test bridge. Physical input was not verified.
- Fabric JAR SHA-256 `77369f55bb5a32648748eaa45f898528abfd5e78bf705b0fef916ef2fb35ac9e`. Paper JAR SHA-256 `43e85ae1503558a3d46d5bcd73e3a1f449f4be58e39717f83869e68c7a3f6629`.

## SVD and 12g workbench recipes

2026-12-17 · Public main baseline `ee4daf3`

- A survival non-operator on Paper 26.4 #67 and a Fabric 26.4 single-player survival character crafted one SVD from 98 iron ingots, 18 gold ingots, three diamonds, five blaze rods and two lapis lazuli. The result tooltip shows the fifth ingredient through the M107 path. With one lapis in storage, the craft left all five material stacks unchanged. The existing M107 preview and an M4A1 with 29 rounds plus one chambered were checked in both environments.
- The fixed Forge tag `forge:nuggets/iron` contains `minecraft:iron_nugget`. Both platforms crafted 18 `tacz:12g` rounds from 15 copper ingots, six gunpowder and 18 plain iron nuggets. The result has a stack limit of 36. Two pack ammo types use the same backing iron-nugget item. Both stayed intact when plain iron was short and when the valid recipe was crafted. Full storage blocked the craft without consuming materials. Retrying a used request or a request from a previous selection or menu left the inventory unchanged.
- Both environments crafted 60 `tacz:762x54`, loaded ten rounds into the SVD, and fired one approved shot. Rejoining Paper and reopening the single-player world restored the same SVD ID with 8+1, reserve 50 and the 18-round 12g stack. The two previews and the stored items used the official local pack icons. The SVD hand model rendered in both environments. The 12g work covers the ammo item. Upstream shotgun reload controls, pellet effects and dedicated shell and impact effects remain open.
- The official catalog now exposes 15 guns and all 25 ammo types. The same Java 21 Paper JAR loaded on Paper 1.21.4 #232 and passed SVD, 12g and existing PDC round trips. The full Gradle build and 82 shared tests passed. Internal test input drove the existing menu clicks, firing and reload, with a console used for fixture inventory. Physical keyboard and mouse input were not verified. [Default pack audit](DEFAULT-PACK-COVERAGE.md)

## M1014 single-shell reload

- A survival non-operator on Paper 26.4 #67 and a Fabric 26.4 single-player survival character crafted an M1014 and 18 loose 12g rounds in the existing workbenches. In a complete empty reload, seven accepted feed events changed `0+0` to `0+1` and then `1+1` through `6+1`. Reserve decreased by one per event. A partial reload stopped at capacity and a replayed request added no feed. Reloading with a box of four 9mm rounds left the box unchanged. This pass used loose 12g.
- Cancel before the first feed preserved `0+0` and all 18 rounds. Cancel after the chamber feed preserved `0+1` and 17 loose rounds. Changing slots after one tactical insertion preserved `1+1` and 16. Paper's normal disconnect and the integrated world's save-and-quit each ran after one accepted insertion. The same ID and `5+1` returned with the committed reserve. A new request loaded the remaining space. The sampled SVD and SCAR Mk20 each retained their existing bulk feed in both environments.
- The first-person view used the local official `reload_intro_empty`, `reload_intro`, `reload_loop` and `reload_end` clips. The server reads the fixed pack's timing fields and uses the single-insertion branch. The phase packet is optional and owner-only. The `2b21c4b` Fabric client used the existing state channel to fire and reload on the updated Paper server. The product JARs contain no official pack assets.
- The same Java 21 Paper JAR passed the Paper 1.21.4 #232 M1014 PDC round trip at `1+1`, including metadata preservation when its server pack is unavailable. The full Gradle build and 86 shared tests passed. Tests used internal game requests and isolated fixture materials. Physical input, original-game capture, spectator reload motion, pellet handling and dedicated shell and impact effects remain unverified in this pass. [Default pack audit](DEFAULT-PACK-COVERAGE.md)

## 12g in the iron ammo box

- Paper 26.4 #67 survival without operator permissions and Fabric 26.4 single-player survival each crafted 126 rounds. The iron box held 108 and left 18 loose. One withdrawal moved 36 into a single stack and left 72 in the box. Mixing calibers was rejected. The three legacy ammo types still went in and out, and the ammo workbench recipe accepted an empty box while preserving a filled box.
- The M1014 selected the first matching source in inventory slot order. A box-first feed changed the box from 72 to 71 with 54 loose. After moving the box later, the next feed changed loose ammo from 54 to 53 with 71 in the box. Cancellation, slot changes, duplicate reload requests, normal disconnect and world reopen preserved committed counts. Both restored the same M1014 at `5+1` with 65 boxed and 53 loose; a fresh request used one more boxed round.
- The existing box record uses the full ID and count. The server needs a compatible `tacz:12g` definition with a stack size of 36. Undefined or incompatible contents stay on the item and cannot supply a reload or be withdrawn. Restoring the correct server pack makes the stored contents usable again. This pass covers the official 12g and the three legacy ammo types.
- A pack-free Paper server and a single-player world with a 48-stack test definition each retained 64 boxed and 53 loose. After the correct pack returned, one withdrawal left 28 in the box and returned a stack of 36. The `751d7d4` Paper server preserved the filled box with a current Fabric client. The `751d7d4` Fabric client could use the box and feed one shell on current Paper.
- The same Java 21 Paper JAR passed the Paper 1.21.4 #232 PDC checks for a 108-round 12g box and the three legacy types. The Gradle build and 87 shared tests passed. The game checks used internal inventory and reload requests, with materials prepared in the isolated test environments. Physical input was unverified. [Default pack audit](DEFAULT-PACK-COVERAGE.md)
- Fabric JAR SHA-256 `6bf7b6645217666f3c99299426957bfb7651958d100c16fd6b5f411fcdf44ae3`. Paper JAR SHA-256 `18c14612bdfe0514a78455102102275f78424e522daae342ed26a99ede63bcb5`.
