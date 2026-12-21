# TaCZ feature coverage

**EN** / [한국어](FEATURE-COVERAGE.ko.md)

For the current workbench catalog and the newer item-by-item tests, see the [fixed default pack audit](DEFAULT-PACK-COVERAGE.md). The [current HUD and menu audit](#current-hud-workbench-and-refit) precedes the historical three-gun baseline.

Snapshot at port main `011bbc2f1c9c2dccba4e1a18345ae09cc73f8421`. The reference is the official TaCZ `1.2.0-hotfix-forge-mc1.20.1` JAR and source at `4a038593b980b901941f54c397afc7854f8b017a`. This audit uses prior captures, output records and saved-state checks alongside the code and [verification report](VERIFICATION.md). [Official baseline][up-release]

Reference JAR SHA-256 `6b26506e73cfbc8ad56c39d4da09b9463dfa7e23b8b13389b80354e526548f5d`.

## Current HUD, workbench and refit

This follow-up compares the pinned Forge JAR with the port after D-232 (`d80e677`). The historical tables below cover the earlier three-gun baseline. [Current attachment and persistence coverage](ATTACHMENT-COVERAGE.md)

| Feature | Pinned Forge | Current Paper and Fabric port |
| --- | --- | --- |
| Owner HUD | Gun, ammo and fire-mode icons, a loaded count that includes any separate chamber round, reserve and a heat bar. Pack definitions can select percentage and infinite-ammo display. Its own HUD switch, spectator exclusion and the vanilla hide path apply. | Text shows magazine, separate chamber where applicable, reserve, the approved fire mode and reload or ADS status. Inventory-fed weapons show inventory rounds and heat. The owner HUD hides on unequip, held-gun mismatch or spectator state. It follows the vanilla F1 hide path through the Fabric HUD layer before chat. |
| Attachment workbench | Dedicated screen with categories, pages, pack and held-item filters and a selected-item preview. | The barrel-backed attachment bench cycles through 104 results by right-clicking the result slot. Left-click crafts that selection. Material slots show stock and requirements, and overflow ingredients appear in result lore. The Fabric client resolves local pack icons. The port has no dedicated catalog, filter or 3D result preview. |
| Refit | Dedicated gun preview, per-slot compatibility choices, virtual defaults, adapters and stat diagrams. | The five ordinary positions are muzzle, grip, optic, stock and the shared magazine/ammo-modifier slot. A laser-capable host gets a sixth part position in the nine-slot menu only when the client advertises support. The five-slot menu preserves the existing laser. The port supports physical exchange and recovery and the documented virtual defaults, with adapter selection and stat diagrams still open. |

Isolated JVM tests exercised the actual workbench display and selection paths on both platforms and checked all 104 IDs, quantities, result names and stale tokens. Fabric decoded and resolved each preview and crafted-item icon with both folder and ZIP packs. The LPVO uses its authored 72×72 icon. A missing Contender icon falls back to the ordinary item display. Empty optic hints now match the catalog. The HUD stops presenting cached counts after unequip or a held-item mismatch, avoids guessing semi-auto before a selector update and keeps the fixed mode visible during reload and ADS. Built-in guns use their held-item capacity markers, including the tier-three HK416D readout of 99/100 + 1.

The Paper server probe negotiated both slot layouts with controlled capabilities. Actual reconnect and exchange with two earlier Fabric builds are D-232 evidence. The images in this pass are CPU diagrams. Live GPU output, physical input, on-screen readability and earlier-client reconnect onto this build remain unverified.

## At a glance

| Area | Proven slice | Largest remaining gap |
| --- | --- | --- |
| Guns and controls | Glock 17, Desert Eagle and M4A1 on Paper 26.4 and the Fabric 26.4 integrated server. M4A1 adds semi and auto selection. | Physical input from the default bindings to server approval, the rest of the equipment catalog, and additional gun actions. |
| Refit and game screens | M4A1 EXP3 and stock installation, removal, persistence and item return. Local icons for three guns, three ammo types and those two attachments. Default hover text reflects 3D model readiness. | Other attachment slots and effects, full upstream refit UI and a wider rendering test matrix. |
| Crafting and world | Survival recipes for the supported items, iron ammo boxes, and three barrel-backed workbenches with distinct local world models. Placement, recovery, relocation and restart were tested for all three benches. | The rest of the recipes and original world blocks, target, display and progression features. |
| Saves and platforms | Paper 26.4 and integrated Fabric gameplay. Same Paper JAR loaded on 1.21.4 with PDC and workbench restore. Glock 17 Velocity transfer exercised with a test inventory adapter. | Full gameplay with additional server/client combinations and a real cross-server inventory integration. |
| Packs and integrations | A local subset of the fixed pack supplies models, textures, selected animations, audio and icons. | General pack loading and server synchronization, Lua execution and tested third-party integrations. |

**How to read the evidence.** *Game / test input* means an actual client or server ran, with console injection, a test mod driving PLAY packets, or test calls into game widgets and block interactions. *Captured output* means a rendered frame, video or digital game-process audio was captured. *Server check* covers loading, a codec, state or a save round trip without a full client gameplay run. *Code only* means the path exists and its stated outcome has no runtime evidence here. *Missing* means the upstream feature has no port implementation in this baseline. *Unverified* means evidence for the stated scenario is absent. Evidence applies to the named stages and environments. End-to-end physical mouse and keyboard input still needs verification.

## Equipment and controls

| Feature | Port at `011bbc2` | Evidence and boundary |
| --- | --- | --- |
| Glock 17, `tacz:glock_17` | 9mm, 17-round base magazine, semi. Available through grants and survival crafting. | Game / test input on Paper 26.4 and integrated Fabric. Equip, fire, reload, separate magazine and chamber, and recover the saved ID. [Paper gameplay][glock] · [Integrated server][solo] · [Survival crafting][pistolcraft] |
| Desert Eagle, `tacz:deagle` | .50 AE, seven-round base magazine, semi. Available through grants and survival crafting. | Game / test input and shooter/observer captures on Paper. The integrated server save recovered after an empty reload. Older clients retain Glock support but cannot use Desert Eagle on the new Paper build. [Two pistols][deagle] · [Reload and audio][deaglereload] |
| M4A1, `tacz:m4a1` | 5.56×45, 30-round base magazine, semi/auto. Available through grants and survival crafting. New rifles start in auto. Old items without a mode restore semi. | Game / test input in both environments. Loaded state and mode persisted. A compatible older M4A1 client retained single-shot behavior. [M4A1 gameplay][m4] · [Mode verification][auto] |
| Equipment catalog | The three IDs above are the current `GunType` entries. 9mm, .50 AE and 5.56×45 are the recognized ammo types. | Source and stage evidence agree. The remaining fixed-pack entries, including HK416D, are a backlog. [Port catalog][port-guns] · [Upstream gun index][up-guns] · [Catalog inventory](#fixed-pack-catalog-backlog) |
| Equip and aim | Main-hand equip, draw delay, hotbar invalidation and a held-aim request. | Game / test input covered equip, change slots, ADS and release. The physical button-to-request route still needs a run. [Glock gameplay][glock] · [M4A1 gameplay][m4] · [Client controls][port-client] |
| Attack, reload/cancel, mode and refit bindings | Attack, hold Use for ADS, `R` for reload/cancel, `G` for M4A1 mode and `Z` for refit, with the `/taczrefit` command. | Code only for physical binding dispatch. Console/PLAY injection and widget tests exercised the downstream actions. [Client bindings][port-client] · [Mode verification][auto] · [Refit verification][refit] |
| Single and repeated fire | Server approves at most one round per accepted request. M4A1 repeated fire uses the selected mode. Existing pistols use semi. | Game / test input checked duplicate and stale sequences, mode changes, reload and slot boundaries. Paper recorded 24 approved shots with 24 visual events and sound starts per view. Physical hold/release is unverified. [Authority][glock] · [M4A1 auto][auto] |
| Reloading and cancellation | Empty and tactical reload timing, reserve validation, feeding, cancellation before/after feed and owner HUD. | Game / test input. The pistols have observer reload/cancellation evidence, including missing-audio and mixed-version cases. A cancel after feeding preserves the rounds already moved. This covers the implemented magazine reload and cancel flow. [Observer reload][reload] · [Desert Eagle][deaglereload] · [Glock fallback][cancel] |
| Additional actions and gun families | Missing burst selection, manual bolt/pump cycles, open-bolt rules, per-round reload, manual unloading, inspect, melee, crawl, heat and special feed/projectile behavior. | Upstream action and data paths identified. Full sprint/crouch handling and its ADS, sprint-to-fire and movement combinations are unverified. The walking tests cover selected cases. [Original inputs][up-input] · [Original action handlers][up-shooter] · [Pack scripts][up-scripts] |
| Hits and projectiles | Both port servers have prototype ray checks, damage and basic impact effects. | A Paper Glock hit test verified a health change. Per-weapon trajectories, spread, projectile/drop/penetration, head or armor handling, pellets, explosions, target integration and original casing/impact effects remain gaps. [Paper hit test][glock] · [Paper code][port-paper] · [Integrated code][port-single] · [Original projectile][up-bullet] |

## Equipping, visuals and refit

| Feature | Port at `011bbc2` | Evidence and boundary |
| --- | --- | --- |
| Native arms, ADS and movement | Supported gun models, native player arms and sleeves, iron sight alignment, aim transitions, walking and recoil, with a development model fallback. | Captured output for Glock standard/slim, dominant-hand and sampled FOV 70/90 cases, and walking vs standing. M4A1 hand-anchor checks establish anchor alignment. Full hand-surface contact remains unverified. The reference clips establish selected equip/walk views. Matching original ADS, fire/reload and full pose/backend combinations remain unverified. [Native arms][arms] · [Walking][walk] · [M4A1 anchors][flash] · [Original rendering][up-render] |
| Shooter view recoil | A confirmed shot for the equipped gun applies pitch and yaw differences from the local pack to the Fabric player's rotation. The next shot starts its curve from the rotation already applied. | Headless JVM checks cover 70 official gun definitions in folders and archives, recorded receipts from both server paths, and vanilla direction calculation. Live gameplay, GPU output and physical input remain unverified. [Section 07](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| Attachment view recoil | Confirmed equipped slots use per-axis addends, percentages, multipliers and complete gun-specific overrides. Stored bundled parts and the explicit M4A1 OEM selection are included. | Headless checks cover 36 physical parts across 798 official direct pairs, exchanges, removal, matching random sequences and missing or malformed folder and archive data. Visual-only defaults, scripts, recoil push and other attachment attributes remain separate. [Section 05](PORT-CHECKLIST.ko.md#05-부착물) |
| Attachment aiming time | The equipped ADS duration is calculated once. The general crosshair's 90% boundary, confirmed-shot recoil and camera input use raw progress interpolated between the shooter's local ticks. Releasing aim, reversing the transition or changing parts continues from current progress. | Headless checks cover 83 physical parts across 2,110 official direct pairs and the SVD's 250 ms duration with its display-only PSO-1. Five representative configurations replayed Forge's elapsed time plus 1 ms and partial ticks at 30, 60 and 120 fps. Live connections remain unverified. [Section 05](PORT-CHECKLIST.ko.md#05-부착물) |
| World and model FOV during ADS | The camera applies the pack's world and model curves independently and smooths both outputs on the frame clock. Aim direction and zoom changes on the held item continue from the current FOV. Equipment, perspective and session changes clear the previous smoothing state. | Product camera callbacks were compared against controlled Forge worker phases across 18,666 frames. GPU output and live Forge worker scheduling remain unverified. [Section 06](PORT-CHECKLIST.ko.md#06-조준경과-화면-효과) |
| Hand and gun pose during ADS | M4A1 iron sights and REAP-IR, and the SVD built-in PSO-1, use hand-only smoothing followed by the pack's separate position and rotation curves. Both scopes use the original camera-axis direction for their hip height offset. The M4A1 keeps its iron-sight clearance and fades its extra firing pitch with ADS progress. | Isolated CPU replays fired at 650 and 1650 ms to distinguish draw overlap from firing itself. Full and total occlusion of a fixed world-direction target fell in the original 84 conditions and all 108 additional horizontal-recoil conditions. Reversing the horizontal direction moved Fabric's remaining full occlusion to the opposite hand. The Forge left-hand comparison mirrors the original pose. Live GPU composition, live connections and visibility during movement remain unverified. [Section 07](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| M4A1 forward walk | The first-person iron-sight path blends the local pack's forward and ADS walking tracks and the post-shot idle track with the joint correction. It removes the vanilla hand bob applied to that walking pass and falls back to the previous pose when the required track is unavailable. | Matched stationary and forward CPU replays reduced position and rotation error against the pinned Forge reference for both hands, bobbing options, and 30, 60, and 120 fps. Live GPU composition, live connections and world-target visibility during movement remain unverified. [Section 07](PORT-CHECKLIST.ko.md#07-모델모션소리) |
| Observer models, reloads and flashes | Separate observer displays for supported guns, distinct new-client empty/tactical pistol reloads, M4A1 flash at the pack muzzle, and classic effect fallback. Ammo values are private to the owner. | Captured output and event tests on two Fabric clients on Paper. Mixed pistol reloads can use the previous clip. An integrated-world guest has static equipped-item render evidence, with selected stock swaps visible. Full guest operation/effect streams are unverified. [Observer][observer] · [Reload clips][reload] · [M4A1 flash][flash] · [Integrated guest][stockrefit] · [Original third-person system][up-third] |
| HUD and effects audio | Owner ammo, reserve and mode indications, selected official shot/reload cues, and server fallback when supported pack audio is unavailable. | Captured output includes separate game-process audio for Glock and Desert Eagle and M4A1 runs, alongside logs for cue starts and cancel/fallback. It establishes output in those runs. Absolute A/V latency, subjective listening, broad distance mixing and full audio parity remain unverified. [Glock audio][audio] · [Desert Eagle audio][deaglereload] · [M4A1 audio][auto] · [Original HUD][up-hud] |
| EXP3 on the M4A1 | `tacz:sight_exp3`, local reticle and 1.5× aim view, observer model and iron-sight fallback. Refit returns the original item and protects it if inventory is full. | Game / test input, screenshots, serialization and restart evidence. Paper 1.21.4 covered serialization. Physical Z/click, original live comparison and transfer across Velocity are unverified. [Optic][optic] · [Refit return][refit] · [Original refit screen][up-refit] |
| M4A1 stock | `tacz:stock_m4ss` by default on crafted M4A1s. Removal and reinstallation preserve original item metadata. Legacy ID-only data can return a standard stock. | Game / test input and reopen on Paper and integrated Fabric. Missing model uses the built-in stock for an installed part. An empty slot remains empty on the current client. Older clients may render OEM in the empty slot. [Crafted defaults][stock] · [Return and fallback][stockrefit] |
| Remaining refit and attachment families | General OEM selection, variants, locks, slot adapters, weight, movement, spread and other attachment attributes remain open. | The checklist tracks current crafting and refit coverage and outstanding optic effects. [Attachment coverage](PORT-CHECKLIST.ko.md#05-부착물) · [Optic coverage](PORT-CHECKLIST.ko.md#06-조준경과-화면-효과) · [Original modifiers][up-props] |
| Menu icons and item names | Supported guns in the workbench, inventory and hotbar. Ammo and two attachment icons in their relevant menus. The three generated default gun names use 3D readiness independently of the 2D icon. | Captured output and saved-state checks across reconnect/reopen, ordinary items, missing assets and older clients. Anvil names and lore were preserved in tests. A custom name identical to the old generated default has no distinguishing marker. Coverage applies to these menu surfaces and items. [Attachments][iconsatt] · [Ammo][iconsammo] · [Guns][iconsgun] · [Tooltip][tooltip] |

### Loose ammo and unattached parts

Fabric 26.4 shows the default appearance of all 25 default-pack ammo types and 104 craftable attachments in hand, on the ground, in item frames, on shelves, and in item displays. The port uses the original ground and fixed poses. Vanilla still positions items on shelves and selects the transform of an item display. The original gun pegboard and display case also use the fixed pose for these loose items.

An isolated JVM checked 2,064 world submissions and 2,064 left- and right-hand submissions across folder and ZIP packs and both Paper and Fabric item markers. Nineteen ammo types and 86 attachments use 3D models. The other 24 items use 2D icons. A damaged 3D resource falls back to a valid icon. An absent display resource falls back to the vanilla item appearance. GPU output, distance-based model switching, special lenses on unattached optics, and the original display blocks remain separate work.

In first person, a loose EXP3, 552, T2, 1P87, Coyote, OKP-7, or SRS-02 clips its emissive reticle to the authored ocular geometry and texture alpha. The port unions overlapping ocular faces and retains the housing and rim depth test. The fixed Forge build writes the ocular to its stencil before drawing the reticle. Across 192 CPU projection cases in both hands, coverage, rim occlusion, and color matched the reconstructed Forge path. An isolated JVM also checked folder and ZIP packs, missing-resource fallbacks, third-person and world submissions, and loading the same optics when mounted. In-game GPU output and the rest of the unattached optics still need verification.

When an APM4s or UH-1 is held by itself, Forge uses zero aim progress and the circular stencil opening stays closed. The emissive reticle and the UH-1 instrument icons remain hidden. Without a gun, the UH-1 omits the ammo count and submits `--- m` at its authored range anchor. The port submits that text at the authored depth, where the lens or housing occluded it in the CPU samples. Mounted APM4s depth and height offsets and the mounted UH-1 readout retain their existing paths.

When held loose in either hand, the pistol variants of RMR, SRO, ACRO, DeltaPoint, FastFire, and PK-06 use the 3D model in the fixed Forge build and clip the emissive reticle to the ocular stencil without requiring aim input. Fabric applies that boundary to the first-person rendering of these six items. An isolated JVM and CPU projection checked the center, partial overlap, outside, overlapping ocular faces, transparent rear faces, and front-rim occlusion. Folder and ZIP regression checks covered mounted, third-person, and world rendering and icon fallback. Final GPU color composition and scene depth remain unverified.

The loose T1 uses a 3D first-person model and shows its emissive point through the ocular without aim input. At zero aim the FMP13 keeps its inner reticle hidden and renders the closed ocular and separate rim markings at full brightness. CPU projection checked both hands at the center, boundary and outside, including rim occlusion. Isolated JVM tests also checked mounted, third-person and world submissions and missing-resource fallbacks with folder and ZIP packs. FMP13 thermal compositing is unsupported. Live GPU output remains unverified.

When held loose at zero aim, Scout, MK4ERT and Contender show a closed ocular that hides the inner reticle. In first person the closed ocular uses Forge's default expansion. The Scout and MK4ERT objective lenses use the authored emissive lighting. The Contender objective uses ordinary lighting. Scout's per-item choice of 4.5× or 10× produces the same loose-item display. CPU projection checked the center, boundary, outside and both sides of the three optics in both hands. Folder and ZIP tests checked mounted, third-person and world submissions and missing-resource fallbacks. Live GPU output and scene compositing remain unverified.

The 121 previously reported CPU color and alpha differences agreed when checked against vertices captured from the fixed Forge JAR on a common raster grid and depth precision. Nearby poses independently reproduced back faces visible in the port and culled in Forge. The loose first-person cutout passes for these three optics now cull those faces. Isolated JVM regression checks covered the closed ocular, authored UVs, mounted rendering, and submissions in the other item display contexts.

Loose first-person TA31, C79 and QMK152 models use the closed ocular, hiding the inner reticle at zero aim. They use Forge's ocular expansion and back-face culling. The TA31 external marking and QMK152 objective lens are emissive. The C79 hides housing inside the ocular, matching the fixed Forge stencil. Both hands were compared in an isolated JVM and CPU projection. The remaining 129 Scout, MK4ERT and Contender color/alpha samples agreed under common edge and depth rules. Live GPU lens compositing remains unverified.

Loose first-person Retro, M1866 and Springfield 1873 optics hide the inner reticle at zero aim and use the expanded ocular and back-face culling. The M1866 and Springfield 1873 objective lenses use their authored emissive parts. Across 108 CPU projections, no emissive pixels were missing or added. Both hands and folder and ZIP packs were checked. The hidden PSO-1 remains an SVD built-in optic. Under common edge and depth rules, 165 of the 166 previous TA31, C79 and QMK152 color samples agreed. The remaining TA31 point straddled a triangle and texel edge and depended on raster precision. Live GPU output and lens compositing remain unverified.

Loose 98k, MK5HD and XL50 optics use the closed magnified ocular with Forge's ocular expansion and back-face culling in either first-person hand. The MK5HD objective glow and auxiliary sight are separate from the closed magnified view. A loose MK5HD keeps the static `AMMO` caption with no count. The MK5HD's 5×, 25× and 1.25× and the XL50's 6× and 10× are installed view selections. The XL50 rangefinder belongs to the magnified reticle and is hidden when the optic is held loose. Live GPU output and XL50 thermal compositing remain outside this verification.

Loose first-person ELCAN, HAMR, LPVO and Vudu optics use the closed magnified ocular and back-face culling. The HAMR objective glow and the HAMR and Vudu auxiliary reticles render independently of the closed magnified view. Saved zoom determines the installed view. The `AMMO` caption reads `text_show` only for the MK5HD, and folder and ZIP tests checked that malformed caption metadata could no longer discard other held models. Both hands, installed optics, third-person and world display were checked in an isolated JVM with CPU projection. Live GPU output and lens compositing remain unverified.

Loose AMG 10, XM157 and REAP-IR optics use the closed magnified ocular and Forge's back-face culling. The AMG 10 upper reticle draws through its own ocular. The XM157 objective glows and its loose range display submits `--- M` at the authored position and depth. Saved zoom selects the installed view. The 33 previously checked optics and these three cover all 36 scope recipe IDs. The 47-entry scope index also contains seven built-ins and four variants without recipes. For the XM157 `--- M`, MK5HD `AMMO`, and UH-1 control `--- m`, glyph placement, alignment, alpha, and final visibility agreed across 240 CPU poses covering both hands and both ends of each optic. Back-face culling, ocular stencil, or housing depth hid the marks in the tested poses. Folder and ZIP submissions also matched in 240 pairs. Live GPU output has not been verified. REAP-IR thermal compositing and XM157 impact prediction are separate work.

The pack definitions and Forge render calls establish when all 36 craftable optics draw their loose effects. At zero aim progress, the 22 magnified oculars stay closed. Four combination optics still submit their auxiliary reticles, and 14 reflex-only optics submit their reticles through their respective oculars. XM157 uses the combination branch with no separate auxiliary ocular. Live ranging and thermal masks require an aimed, installed optic. The original magnified scene compositor has not been verified on the GPU.

The M1866 scope, Springfield 1873 scope, TA31, HAMR, MK4ERT, MK5HD, QMK152, Scout, XM157, and FMP13 now restore full brightness on the relevant parts when held loose in third person. Of 432 paired folder and ZIP render submissions, only the 40 affected third-person hand poses changed lighting. Position and UV data stayed identical. FMP13 retains the port's existing ocular geometry. Forge's ocular visibility after a first-person draw is recorded separately.

## Crafting and world

| Feature | Port at `011bbc2` | Evidence and boundary |
| --- | --- | --- |
| Survival recipes | Three barrel-backed workbench items. Gun bench crafts the three supported guns. Ammo bench crafts the three matching types. Attachment bench crafts EXP3 and M4A1 stock. | Game / test input by non-operators on Paper 26.4 and integrated Fabric. Correct results, materials, missing ingredients, full inventory, duplicate/stale or closed-menu requests and item reload/storage were checked in the relevant rounds. General upstream recipes, filtering/grouping and pack recipe import remain open. [First gun recipe][guncraft] · [Gun choices][pistolcraft] · [First ammo recipe][ammostart] · [Ammo choices][ammocraft] · [EXP3 crafting][expcraft] · [Stock crafting][stockcraft] · [Original recipes][up-recipes] · [Port recipes][port-recipes] |
| Three placed workbench models | Existing barrel markers select three distinct models from the local pack at the placed position. Same-named ordinary barrels stay ordinary. The port keeps a one-block footprint. | Captured output and game/test input after break, single-item recovery, adjacent placement, chunk retracking and restart in both environments. Actual craft transactions after relocation covered M4A1, 5.56 and EXP3. Ammo-only UV loss leaves the other models loaded. With no pack, all three use barrels. Mixed versions retain the legacy gun bench, and crafting requests require Fabric. [Recovery][relocate] · [First world model][worldgun] · [Three workbenches][world] · [Original bench index][up-bench-index] · [Original block registry][up-blocks] · [Paper workbench][port-workbench] |
| Iron ammo box and reload supply | Level-0 iron box, store/withdraw, one ammo type, menu handling and direct feeding in slot order. Matching loose rounds and boxes contribute to the reserve display. The ammo workbench consumes empty iron boxes only to preserve their contents, a documented port difference. | Game / test input for the three calibers, mix/separation, full inventory, cancellation before/after feed and saved contents. [Box storage][box] · [Direct feeding][boxfeed] · [Original ammo box][up-box] |
| Creative ammo boxes | Admin grants for caliber-bound and universal boxes, slot-ordered feeding, an infinite reserve display, and loose-ammo returns that account for the firing order of physical and virtual rounds. | Paper 26.4 and Fabric 26.4 singleplayer verified persistence, refunds, first-time binding through the server container click handler, preservation of sample rounds, and finite/infinite reserve text. An older Fabric client also received the reserve state. Physical input and GPU HUD output remain unverified. [Commands and usage in Korean](CREATIVE-AMMO-BOX.ko.md) |
| Other world systems | Missing original multi-block workbench shapes and generalized bench registration, separate iron/gold/diamond storage blocks and upgrades, target block/minecart, statue, normal/glowing pegboards, display case and their item/block/menu behavior. | Source catalog only. Barrel-backed workbenches and an iron box item cover narrower functions. [Original blocks][up-blocks] · [Items][up-items] · [Entities][up-entities] · [Menus][up-containers] · [Recipe types][up-crafting] |
| Loot, progression and admin tools | Port has scoped status, probe, grants and test/status commands. Original loot injection, creative catalog parity, advancement triggers, weapon progression/experience and the wider reload-pack, list, convert, lock, dummy-ammo and debug tooling are missing. | Initial status/PDC and test grants have evidence. The remaining original systems are source catalog entries. [Port commands][port-plugin] · [Original commands][up-commands] · [Loot][up-loot] · [Advancements][up-advancement] · [Original item data][up-item-state] |

## Persistence and server environments

| Feature | Port at `011bbc2` | Evidence and boundary |
| --- | --- | --- |
| Paper 26.4 and Fabric 26.4 clients | PLAY HELLO/WELCOME, session/equipment/sequence checks and optional compatibility channels, including old boolean and new typed workbench displays. | Server and two-client handshake tested. Gameplay and selected mixed versions ran in isolated worlds. The test reply advertises pack support as false. [Connection][connection] · [Paper gameplay][glock] · [Workbench compatibility][world] · [Typed codec][port-world-kind] |
| Paper 1.21.4 | Same plugin artifact, API `1.21.4` and Java 21 bytecode. | Server check: load on #232, ItemStack PDC round trips and three workbench markers after restart, using the same JAR as 26.4. Full client gameplay, menus and mixed Minecraft versions are unverified here. [Initial validation][connection] · [Latest save check][world] · [Build checks][port-ci] |
| Saved item state and reconnect | ID, magazine/chamber, mode, supported attachments and their return payload, separate ammo, and iron box contents. Paper uses PDC. Integrated Fabric uses item custom data and normal world persistence. | Game / test input plus reconnect/reopen and server persistence checks. Confirmed feeding survives interruption. Transient aim/recoil/audio sessions are cleared at the relevant boundaries. A reload-in-progress resume contract beyond the verified accounting is unverified. [Gun persistence][pistolcraft] · [Refit][refit] · [Stock][stockrefit] · [Ammo persistence][ammocraft] · [Port state][port-state] |
| Fabric integrated server and LAN | Owner combat path on the integrated server. LAN guest equipment rendering is a narrower path. The Fabric package declares a client environment. | Owner gameplay and world reopen tested. Static equipped models and selected stock updates have guest evidence. The current combat receiver accepts only the owner. Full authoritative LAN guest combat and a dedicated Fabric server are unverified. [Integrated server][solo] · [Guest stock evidence][stockrefit] · [Receiver][port-single] |
| Velocity transfer | Tested Glock 17 handoffs between two Paper 26.4 backends through Velocity. A test adapter carried full ItemStacks. Session reset clears previous aim/render/audio tracking. | Game / test input before/after shots and feeding plus reconnect, with duplicate accounting. No validation of an external inventory plugin, new M4A1 mode/parts across Velocity, proxy-wide effects or audible silence after transfer. [Velocity evidence][velocity] · [Mode boundary][auto] · [Optic boundary][optic] · [Session code][port-session] |
| Render backend coverage | Fabric 26.4 Vulkan and a sampled OpenGL run for M4A1. | Captured output shows model and observer/ADS behavior, including an OpenGL aimed walking shot. Repeating the same pose, hand, aim, accessory and observer matrix for all three guns on both backends remains open. [M4A1 backend evidence][m4] |

## Packs, Lua and external integrations

| Feature | Port at `011bbc2` | Evidence and boundary |
| --- | --- | --- |
| Local official base pack | Reads the supported subset from `config/taczport/gunpack` in each Fabric instance. Known equipment uses official local geometry, textures, selected clips and sounds, plus supported icons and workbench displays. | Recorded rendering and feature-specific fallback runs, including a single missing icon or bench UV. Tested JARs exclude original assets. Individual assets and support are scoped to the named IDs. [Glock pack][packglock] · [Gun icons][iconsgun] · [Workbench models][world] · [Port loaders][port-models] |
| General packs and data sync | Missing arbitrary pack discovery/indexing, general recipes/tags/attachment resolution, pack compatibility negotiation/download, reload and invalid/mismatched definitions lifecycle. | Source review and the handshake establish a fixed local subset. Independent community pack combinations, server transfers with differing packs, and invalid definitions with saved items are unverified end to end. [Handshake][connection] · [Upstream loader][up-packs] · [Common assets][up-common] · [Client assets][up-client] · [Pack sync][up-sync] |
| Lua and config | Missing upstream Lua logic/animation runtime, script API, configuration pages, and broad synchronized server/common/client settings. Supported behavior is implemented by port code. Selected clips are read locally. | Source only for the upstream rules. There is no verified run of an upstream gameplay or animation Lua script in the port. [Pack scripts][up-scripts] · [Lua animation state machine][up-lua] · [Original config][up-config] |
| External integrations | The baseline has no port equivalents for the upstream JEI, KubeJS, Cloth Config, Oculus, OptiFine, Shoulder Surfing, PlayerAnimator, Controllable, Carry On and Accelerated Rendering hooks, or the broader upstream mod API. | Upstream integration and event/API sources were inspected as a catalog. Each corresponding port combination is unverified. Refabricated readings and comparison captures are references. Original Forge add-on binaries as a general compatibility layer are outside the approved scope. [Original integrations][up-compat] · [Original APIs][up-api] · [Refabricated reference in verification][walk] |

## Fixed-pack catalog backlog

The pinned JAR indexes 70 guns and 25 ammo types. Class names are the pack's category keys. Only the three guns above are selectable port entries. Every ID below is an upstream entry without a product implementation at this baseline.

| Upstream gun category | Remaining reference IDs |
| --- | --- |
| Pistol | `b93r`, `cz75`, `deagle_golden`, `hk_mk23`, `lonetrail`, `m1911`, `m9a4`, `p320`, `rhino357`, `taurus500`, `taurus943`, `tec_9`, `timeless50` |
| Rifle | `ak12`, `ak47`, `ak74m`, `aug`, `fn_fal`, `g36k`, `hcar`, `hk416d`, `hk_g3`, `m16a1`, `m16a4`, `mcx_spear_lt`, `mk18`, `qbz_191`, `qbz_95`, `qr_24`, `scar_h`, `scar_l`, `type_81`, `urgi` |
| DMR | `m1866`, `mk14`, `scar_mk20`, `sks_tactical`, `spr15hb` |
| SMG | `hk_mp5a5`, `hk_mp7a1`, `p90`, `ump45`, `uzi`, `vector45` |
| Shotgun | `aa12`, `db_long`, `db_short`, `m1014`, `m1897`, `m870`, `spas_12` |
| Sniper | `ai_awp`, `hm50b`, `kar98`, `m107`, `m700`, `m95`, `mrad`, `springfield1873`, `svd` |
| MG | `fn_evolys`, `m249`, `minigun`, `pkm`, `rpk` |
| RPG | `m320`, `rpg7` |

- **Ammunition.** Of 25 index entries, the current three are `9mm`, `50ae` and `556x45`. Remaining IDs are `12g`, `22wmr`, `300blk`, `308`, `30_06`, `338`, `357mag`, `40mm`, `45_70`, `45acp`, `46x30`, `500mag`, `50bmg`, `545x39`, `57x28`, `58x42`, `68x51fury`, `762x25`, `762x39`, `762x54`, `792x57` and `rpg_rocket`. [Ammo index][up-ammo]
- **Attachments.** The 128 upstream index entries group as scope (47), muzzle (22), stock (18), extended_mag (18), grip (16) and laser (7), including OEM entries and ammunition modifiers. Only `sight_exp3` and `stock_m4ss` have the current M4A1 installation and crafting path. [Attachment index][up-attachments]
- **Other definitions.** The three bench display index IDs are `gun_smith_table`, `ammo_workbench` and `attachment_workbench`. The embedded pack also contains 70 gun recipe files, 25 ammo recipe files, 104 attachment recipe files and 13 Lua scripts. These counts describe the pinned filesystem inventory. [Bench index][up-bench-index] · [Recipes][up-recipes] · [Lua scripts][up-scripts]

## PRD completion gates

| Gate | Evidence available | Still open |
| --- | --- | --- |
| 1. First two-client equipment proof | PLAY handshake, Glock authority, ammunition and both views. A later bounded Velocity test covers server transfer. | End-to-end physical input through the actual bindings. |
| 2. Target environments and recovery | Paper #67, integrated Fabric, same Java 21 JAR on Paper 1.21.4, bounded Velocity transfer and sampled graphics-backend evidence. | Matched Vulkan/OpenGL pose matrix, transfer with a real inventory integration, differing pack combinations during transfer, and full client gameplay on Paper 1.21.4. |
| 3. Feature checklist and upstream comparison | This document records implementations and evidence for the reviewed slices, with selected source and reference-frame comparisons. | Gap rows, equivalent upstream combat/observer runs and remaining feature combinations. |
| 4. Pack and external compatibility | Fixed local base-pack subset and missing-resource fallbacks. | Other packs, runtime scripts, server pack sync and a validated third-party compatibility matrix. |
| 5. Distribution checks | Public README names the upstream baseline, licenses, unofficial status, issue route and test scope. The build workflow defines artifact compatibility checks. | Full 1.0 coverage and a release-candidate installation pass. Source coverage here is a development audit. [README](../README.en.md) · [CI definition][port-ci] |

## Next three tasks

1. **Verify the production input path on the current three guns.** Use [Fabric controls][port-client], [the session][port-session] and [the shared action gate][port-window]. Depends on matched 26.4 installations, a documented physical-input test session and the current packet harness for repeatable boundary checks. **Acceptance** — record physical attack, hold/release ADS, `R` reload/cancel, `G` mode and auto hold/release, and `Z` refit/click through client, server and observer. Cover Paper 26.4 plus the integrated owner, slot/screen/focus/disconnect boundaries, and a matched Vulkan/OpenGL slice. Record approval, ammo change, effect and physical vs injected provenance separately for each run.
2. **Separate gun identity from caliber and prove a data-driven definition with HK416D.** The current [GunType][port-guns] resolves ammo through a gun enum and [IronAmmoBox][port-box] matches the same enum. Keep gun IDs, ammo IDs and legacy storage mappings distinct. Use the existing 5.56×45 caliber to isolate catalog loading from a new ammo family. Depends on the baseline from task 1 and agreement on the validated definition fields and compatibility behavior. **Acceptance** — HK416D loads its approved local definition, can be crafted, equipped, rendered and used in semi/auto with the existing 5.56×45 and iron box on both authorities, and keeps ID/ammo/mode through reconnect/reopen. Existing M4A1 ammo and three saved gun types still work. Reject unsupported or invalid definitions while preserving items, prove the same Java 21 Paper artifact's PDC on 1.21.4, and keep original assets local. [HK416D definition][up-hk416d] · [Legacy item codec][port-items]
3. **Implement and verify the first missing fire mode with B93R.** The fixed definition selects burst and semi and uses the existing 9mm caliber. Use [GlockState][port-state], [GlockActionWindow][port-window] and [the existing protocol][port-codec] for authority, then extend the mode path with compatibility checks. Depends on task 2's shared caliber/catalog path and task 1's real-trigger baseline. **Acceptance** — match the fixed reference's burst/semi trigger rules and verify approved rounds, ammunition, shooter/observer effects, replay/duplicate rejection and interruption boundaries for reload, slot/session changes and disconnect on both authorities. Check physical trigger behavior separately, preserve mode through reload of saved data, and regress current pistols, M4A1 and older clients. [B93R definition][up-b93r] · [Original fire selection and input][up-input]

[connection]: VERIFICATION.md#initial-connection-tests
[glock]: VERIFICATION.md#glock-17-gameplay-prototype
[packglock]: VERIFICATION.md#external-glock-17-gun-pack-prototype
[arms]: VERIFICATION.md#glock-17-native-first-person-arms-and-iron-sights
[walk]: VERIFICATION.md#glock-17-walking-and-firing
[observer]: VERIFICATION.md#glock-17-observer-grip-and-aiming
[reload]: VERIFICATION.md#glock-17-empty-and-tactical-reloads-for-observers
[audio]: VERIFICATION.md#glock-17-pack-audio-for-shots-and-reloads
[velocity]: VERIFICATION.md#glock-17-across-velocity-transfers-and-reconnects
[solo]: VERIFICATION.md#glock-17-in-fabric-264-single-player
[deagle]: VERIFICATION.md#desert-eagle-alongside-the-existing-glock-17
[deaglereload]: VERIFICATION.md#desert-eagle-empty-reload-and-cancellation-after-feeding
[cancel]: VERIFICATION.md#glock-17-cancellation-after-feeding-with-a-missing-pack-sound
[m4]: VERIFICATION.md#first-m4a1-equipment-verification
[flash]: VERIFICATION.md#m4a1-observer-muzzle-flash-and-arm-placement
[auto]: VERIFICATION.md#m4a1-semi-automatic-and-automatic-modes
[optic]: VERIFICATION.md#m4a1-exp3-holographic-sight
[refit]: VERIFICATION.md#exp3-refit-screen-and-inventory-return
[expcraft]: VERIFICATION.md#attachment-workbench-and-exp3-crafting
[ammostart]: VERIFICATION.md#ammo-workbench-and-m4a1-reserve-ammunition
[relocate]: VERIFICATION.md#workbench-recovery-and-relocation
[box]: VERIFICATION.md#iron-ammo-box-storage-and-withdrawal
[boxfeed]: VERIFICATION.md#reloading-directly-from-iron-ammo-boxes
[guncraft]: VERIFICATION.md#gun-workbench-and-survival-m4a1-crafting
[pistolcraft]: VERIFICATION.md#choosing-glock-17-and-desert-eagle-at-the-gun-workbench
[ammocraft]: VERIFICATION.md#choosing-ammunition-at-the-ammo-workbench
[stock]: VERIFICATION.md#default-stock-on-crafted-m4a1-items
[stockrefit]: VERIFICATION.md#removing-and-reinstalling-the-m4a1-stock
[stockcraft]: VERIFICATION.md#crafting-the-m4a1-stock
[iconsatt]: VERIFICATION.md#local-attachment-icons-in-the-game-menus
[iconsammo]: VERIFICATION.md#local-ammunition-icons-in-the-game-menus
[iconsgun]: VERIFICATION.md#local-equipment-icons-in-the-game-menus
[tooltip]: VERIFICATION.md#default-tooltip-for-equipment-with-a-loaded-3d-model
[worldgun]: VERIFICATION.md#gun-workbench-model-in-the-world
[world]: VERIFICATION.md#world-models-for-all-three-workbenches
[up-release]: https://github.com/MCModderAnchor/TACZ/releases/tag/1.2.0-hotfix-forge-mc1.20.1
[up-guns]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/index/guns
[up-ammo]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/index/ammo
[up-attachments]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/index/attachments
[up-bench-index]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/index/blocks
[up-recipes]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/recipes
[up-scripts]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/scripts
[up-hk416d]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/data/guns/hk416d_data.json
[up-b93r]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/resources/assets/tacz/custom/tacz_default_gun/data/tacz/data/guns/b93r_data.json
[up-input]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/input
[up-shooter]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/entity/shooter
[up-bullet]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/entity/EntityKineticBullet.java
[up-render]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/event/FirstPersonRenderGunEvent.java
[up-third]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/animation/third
[up-hud]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/gui/overlay/GunHudOverlay.java
[up-refit]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/gui/GunRefitScreen.java
[up-props]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/resource/modifier
[up-scope]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/renderer/scope
[up-blocks]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/init/ModBlocks.java
[up-items]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/init/ModItems.java
[up-entities]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/init/ModEntities.java
[up-containers]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/init/ModContainer.java
[up-crafting]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/crafting
[up-box]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/item/AmmoBoxItem.java
[up-loot]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/loot
[up-advancement]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/advancement
[up-commands]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/command/sub
[up-item-state]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/api/item/nbt/GunItemDataAccessor.java
[up-packs]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/resource/GunPackLoader.java
[up-common]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/resource/CommonAssetsManager.java
[up-client]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/client/resource/ClientAssetsManager.java
[up-sync]: https://github.com/MCModderAnchor/TACZ/blob/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/resource/network/GunPackSync.java
[up-lua]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/api/client/animation/statemachine
[up-config]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/config
[up-compat]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/compat
[up-api]: https://github.com/MCModderAnchor/TACZ/tree/4a038593b980b901941f54c397afc7854f8b017a/src/main/java/com/tacz/guns/api
[port-guns]: ../common/src/main/java/io/github/minsuho/taczport/gun/GunType.java
[port-box]: ../common/src/main/java/io/github/minsuho/taczport/gun/IronAmmoBox.java
[port-recipes]: ../common/src/main/java/io/github/minsuho/taczport/gun/WorkbenchCrafting.java
[port-state]: ../common/src/main/java/io/github/minsuho/taczport/gun/GlockState.java
[port-window]: ../common/src/main/java/io/github/minsuho/taczport/gun/GlockActionWindow.java
[port-codec]: ../common/src/main/java/io/github/minsuho/taczport/protocol/GlockProtocol.java
[port-client]: ../fabric/src/main/java/io/github/minsuho/taczport/fabric/GlockClient.java
[port-single]: ../fabric/src/main/java/io/github/minsuho/taczport/fabric/GlockSingleplayer.java
[port-paper]: ../paper/src/main/java/io/github/minsuho/taczport/paper/GlockService.java
[port-items]: ../paper/src/main/java/io/github/minsuho/taczport/paper/GlockItems.java
[port-session]: ../fabric/src/main/java/io/github/minsuho/taczport/fabric/PortClient.java
[port-models]: ../fabric/src/main/java/io/github/minsuho/taczport/fabric/gunpack
[port-workbench]: ../paper/src/main/java/io/github/minsuho/taczport/paper/PaperWorkbench.java
[port-world-kind]: ../common/src/main/java/io/github/minsuho/taczport/protocol/WorkbenchKindVisual.java
[port-plugin]: ../paper/src/main/java/io/github/minsuho/taczport/paper/PortPlugin.java
[port-ci]: ../.github/workflows/build.yml
