# Fixed default pack workbench audit

**EN** / [한국어](DEFAULT-PACK-COVERAGE.ko.md)

This audit uses official TaCZ `1.2.0-hotfix-forge-mc1.20.1`. All 25 ammo IDs were verified on public main `f602799`. The reference SHA-256 is `6b26506e73cfbc8ad56c39d4da09b9463dfa7e23b8b13389b80354e526548f5d`. The three-gun audit remains a historical snapshot. [Earlier audit](FEATURE-COVERAGE.md) · [Runtime verification](VERIFICATION.md)

The official JAR was compared by full ID with the product’s `GunPackCatalog` and the current-client `WorkbenchSelection`. The pack has 70 gun and 25 ammo indexes. The catalog reads 70 gun and 25 ammo definitions. The workbenches list all 70 gun IDs and 25 ammo IDs.

Crafting, equipping, ammo settlement and restoring have been verified in both environments for 65 pack-driven gun IDs. Recent additions through Minigun use server-side checks for this count. The 70 workbench entries comprise those 65 pack-driven IDs and the five built-in guns. Listing an ID does not certify every feature. All 25 official ammo IDs passed crafting, save and reopen, and pack-removal recovery in both environments. The 70 official gun definitions reference 23 of those ammo IDs, each verified with a representative reload. No default-pack gun uses `tacz:68x51fury` or `tacz:762x25`, so neither has an applicable reload sample.

The factory Kar98 has no scope. Paper and Fabric verified the unscoped empty clip, individual insertions with ammo remaining, the separate post-shot cycle and the local first-person clips. The port allows cancellation before the empty clip settles its ammo. In the fixed upstream script, the empty clip branch runs before the interruption check.

Both environments verified crafting one `tacz:scope_98k` from 10 iron ingots and one amethyst shard, fitting it to a Kar98 and recovering the named part with its lore and custom tag after saving. The dedicated part uses the Kar98 allow-list. Scoped empty reload uses individual insertions, and Fabric samples the pack's `shoot_scope` and `bolt_scope` clips. The local optic renderer uses the official model, ring, division geometry, 4.25 zoom and 30° model FOV. Upstream stencil and separate lens composition, physical input and upstream scoped runtime comparison remain open.

Since D-069, the 98k aperture clears the foreground gun mesh so the target and reticle remain visible. Removing only the scope UV texture left the icon and attachment save intact and returned the view to the Kar98 iron sights in both environments.

With the physical 98k fitted, switching view bob off leaves Kar98’s scoped hand animation and joint constraint active. An isolated JVM verified the built JAR’s option branch and camera transition, folder and ZIP assets, and the missing-track fallback. See the [optic audit](ATTACHMENT-COVERAGE.md#aug-and-p90-built-in-optics-and-the-kar98-98k-scope) for the CPU sample scope.

A non-operator on Paper 26.4 and a survival player in Fabric 26.4 singleplayer each crafted one Rhino 357 from eight lapis lazuli, four gold ingots, 32 iron ingots and five logs, plus 48 game rounds from 25 copper ingots and six gunpowder. Empty reload, one shot and tactical reload gave 6→5→6 loaded with 42→42→41 in reserve. The updated client sends one shot request after a three-tick hold, and the server uses the existing approval and inventory paths. The runtime checks sent those approved actions through the test driver. Physical input, the upstream charge animation and Lua state machine, and a full upstream runtime comparison remain open.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each crafted one M870 from 25 iron ingots and 12 logs. Both used the 18-round 12g recipe, verified individual feed steps from loose items and an iron box, and restored the same item with 5 loaded, an empty chamber and 11 in the box. The separate cycle moved one round into the chamber without consuming reserve. Fabric displayed the local pack's empty and tactical reload intros, loop, ending and cycle clips. The game tests used internal menu clicks and normal action payloads. Physical controls and fixed Forge gameplay remain unverified. The base definition leaves the optional scripted unload feature unset. Inspection and attachment effects remain open. See the 12g section for first-person ejection and server pellet behavior.

On Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival, one AUG was crafted from 39 iron ingots, eight lapis lazuli, six logs and one amethyst shard. The fixed definition selects AUTO first and then SEMI and uses `tacz:556x45`. The port reads the pack's base draw and magazine reload timings. In the crafting verification, both environments recorded one approved shot in the SEMI hold, 11 in the AUTO hold, and three before a slot interruption. The same items restored in AUTO at 30 in the magazine, one chambered and 14 in reserve.

The fixed AUG definition selects `tacz:scope_aug_default` through `builtin_attachments.scope.display_attachment`. The workbench recipe creates the gun alone. Fabric reads the local scope model and texture, hides the rail when the built-in model is ready, and aligns `scope_view` with the gun's `scope_pos`. The optic uses the pack's 4.25× setting and 35° model FOV. With a base FOV of 70°, the measured ADS world FOV was 18.71° in Paper 26.4 and Fabric 26.4 singleplayer. The local sight lines stay inside the eyepiece and the surrounding world remains visible. Missing scope geometry or texture uses the base gun and iron-sight view. Both environments covered aim entry and release, movement, slot changes, sight and muzzle rendering, and AUG mode and ammunition persistence through isolated game input. The fixed Forge instance supplied hip and ADS frames through an isolated aim API hook. Forge's lens edge shading, physical input and other AUG attachments remain outside that comparison.

Workbench entries use the implemented game rules. Upstream scripts, attachment effects, projectile behavior and controls need separate checks. The recipe IDs `gun/…` and `ammo/…` are relative to `data/tacz/recipes/` in the pack.

The SCAR Mk20 attachment checks after public main `4a451b7` cover all three standard magazine tiers. Base and tier 1–3 magazine limits are 10, 12, 15, and 20 rounds, with the chamber counted separately.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each crafted one P90 from eight gold ingots, 72 iron ingots, three quartz and two diamonds. A full inventory accepted the result in the slot freed by consuming iron. The fixed definition starts in AUTO and then selects BURST. An authorized BURST uses up to five game shots. Holding the input can start another group after 12 server ticks. Releasing the input lets the approved group complete. Changing slots or closing the session drops the pending shots. Both environments confirmed one short burst of five, three groups during a hold, and the original item ID with the selected mode and settled ammunition after reopening.

The fixed P90 definition uses `builtin_attachments.scope` to select `tacz:sight_p90` for display. The recipe creates the gun alone. Fabric joins the local optic's `scope_view` to the gun's `scope_pos` and renders its red dot with the pack's 1.35× zoom and 45° model FOV. From a base FOV of 70°, the measured ADS world FOV was 54.83° on both environments. Removing the optic geometry or texture leaves the gun model and iron-sight view available. The fixed Forge frames use an isolated aim hook. Lens stenciling, other attachment effects and physical controls were outside the comparison.

Both environments crafted 48 rounds of in-game `tacz:57x28` at the ammo workbench from 15 copper ingots, five lapis lazuli and two gunpowder. A P90 at 16 in the magazine and one chambered reached 50 and one, leaving 14 in reserve. Isolated input exercised aim entry and release, movement, slot changes, and both firing modes. The two modes and ammunition were checked after reopening.

On Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival, each player crafted one QBZ-95 from 40 iron ingots, three gold ingots, eight lapis lazuli and six logs. The ammo workbench made 40 rounds of in-game `tacz:58x42` from 15 copper ingots and three gunpowder. An empty reload settled at 29 in the magazine, one chambered and ten in reserve. Missing ingredients, a full gun-result inventory and replayed craft requests left the inventory unchanged.

The fixed definition selects AUTO → SEMI → BURST → AUTO for `tacz:qbz_95`. With the isolated Fabric attack callback and held-key state, Paper and singleplayer approved nine and eight AUTO shots respectively, one SEMI shot each, and one group of three while holding BURST in each environment. Replaying the shot request spent no ammo. A slot change stopped the sequence after two approvals in both interrupted samples. The item ID, mode and ammunition matched after reconnecting or reopening in each of the three modes. AUG, P90, B93R and M4A1 were checked using previously saved items. The previous Fabric build kept the server's chosen BURST mode and approved one group without the new mode label. A client without the local pack used the fallback display. Removing the Paper server pack blocked use and preserved the ID, mode and ammo. Reinstalling the pack restored normal use. Physical controls, fixed Forge gameplay for QBZ-95, and specialized attachment or visual effects remain unverified.

On Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival, both guns were crafted separately with no attachment item in either recipe result. M16A1 used 32 iron ingots, six lapis lazuli and six logs. Mk14 used 84 iron ingots, 20 gold ingots, four diamonds and two blaze rods. The M16A1 definition lists `tacz:oem_m16a1_handguard_a2` in the built-in grip rules. Mk14 has no built-in attachment. The M16A1 OEM part, the attachment screen and other attachment effects remain outside the runtime check.

M16A1 starts in AUTO and switches to SEMI. Mk14 starts in SEMI and switches to AUTO. For Mk14 the fixed pack adds 380 to the base game rate of 300 in AUTO. The port uses this addition for input timing. Other mode-dependent changes to game damage and projectile behavior were outside this pass. The two results used crafted `tacz:556x45` (45 per craft) and `tacz:308` (60 in stacks of 48 and 12), respectively. Empty reloads settled at 19 in the magazine plus one chambered with 25 in reserve for M16A1 and 9 plus one with 50 in reserve for Mk14.

In both environments, a short isolated Fabric attack produced one approval in each mode of each gun. A repeated request left ammunition unchanged. The M16A1 slot interruption stopped repeat requests, and releasing the held Mk14 AUTO input stopped new repeat requests. Both items kept their original IDs, modes and ammunition when reopened with the default modes and again with the switched modes. Previously saved AUG, P90 and QBZ-95 items were checked. The previous Fabric build approved one shot with either item while omitting the new mode labels. A client without local display assets kept the fallback display and normal approvals. An absent Paper server pack blocked both items, preserved their saved state and let them work again once restored. Physical controls, separate observer views, fixed Forge gameplay for the two new guns, and specialized visual effects remain unverified.

In Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival, AK-12 used 56 iron ingots, 12 gold ingots and eight quartz. AK-74M used 28 iron ingots, four lapis lazuli and four logs. Neither workbench result contains a part item. The AK-74M definition lists `tacz:oem_stock_tactical` as a built-in stock option. Both guns start in AUTO and switch to SEMI. Both use `tacz:545x39`. Thirteen copper ingots and three gunpowder produce 45 game rounds, with a stack limit of 60.

The fixed `tacz:xmag_reload_logic` selects its first parameter set at magazine level zero. On the port's 20-tick server clock, the base empty feed and finish points are 38 and 47 ticks for AK-12, and 52 and 62 ticks for AK-74M. The tactical points are 24 and 41, and 24 and 46, respectively. AK-12 uses the script values where they differ from the generic reload table. The verified catalog entries use the existing magazine transaction with these time points.

Both environments made two batches of 45. An empty AK-12 reached 29 in the magazine and one chambered. AK-74M used the remaining 15 rounds, reached 14 plus one, and did not start another reload with zero reserve. Before feed, cancelling AK-12, switching slots or disconnecting kept the current ammunition. Cancelling AK-74M after its tactical feed kept the committed transfer. Each short internal attack produced one approval in each mode of both guns. Material shortage and replayed craft and shot requests left inventory unchanged. Both items restored the original IDs and amounts in AUTO and SEMI. Previously saved M16A1 and Mk14 worked on both environments, and SCAR Mk20 retained its base and tier-1 reload and refit path. The earlier Fabric build submitted an accepted short attack for both guns without the new mode labels. Removing the local client pack kept the fallback display and approvals. Removing the Paper server pack blocked use and retained both items. Restoring the pack recovered their saved states and allowed new inputs. Physical controls, fixed Forge gameplay, separate observers, the AK-74M OEM stock and dedicated visual effects were outside the runtime check.

### AK-12 and AK-74M level-1 extended magazine

Both guns accept the fixed pack's `#tacz:extended_mag` tag. The level-1 pass added `tacz:extended_mag_1` for these two guns. The attachment workbench uses the official recipe of 16 iron ingots and four gold ingots for one part. The magazine holds 40 rounds instead of 30, and the chamber is counted separately. On the 20-tick server clock, the level-1 feed and finish points are 42/52 ticks when empty and 27/46 with a round chambered on AK-12, and 50/70 and 30/49 on AK-74M. The server selects the profile by both full gun ID and attachment ID.

On Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival, both level-1 parts were crafted, attached to existing items, and showed a capacity of 40 in the HUD. An empty reload reached 39 in the magazine plus one chambered, then a tactical reload reached 40 plus one. Both saved items retained their IDs, SEMI mode and loaded rounds at reconnect or world reopen. Detaching returned all 40 magazine rounds and the part with its custom name, lore and tag, and preserved the chambered round and other ammunition. In that level-1 build, a full inventory, the then unsupported level-2 part and duplicate requests left inventory unchanged. A previously saved SCAR Mk20 with level 1 still reloaded to 12 plus one. The previous Fabric build and a Fabric singleplayer client without local display assets each submitted one approved shot per gun. When the Paper server pack was removed, neither gun was equipped for use and the saved item data remained intact. Restoring the pack recovered the attachments and allowed new inputs. The test used isolated input callbacks and existing menus. First-person animations were outside that level-1 pass. Physical input and fixed Forge gameplay were outside this pass.

### AK-12 and AK-74M level-2 and level-3 extended magazines

The same fixed `#tacz:extended_mag` allow-list includes `tacz:extended_mag_2` and `tacz:extended_mag_3`. The workbench produces one level-2 part from 20 iron ingots, eight gold ingots and eight lapis lazuli, or one level-3 part from 32 iron ingots, 12 gold ingots and three diamonds. Both guns hold 50 and 60 rounds in their respective magazines with the chamber counted separately.

| Gun | Level 2 empty / tactical feed and finish | Level 3 empty / tactical feed and finish |
| --- | --- | --- |
| AK-12 | 45/56 · 32/49 ticks | 48/61 · 36/56 ticks |
| AK-74M | 50/70 · 30/49 ticks | 50/70 · 30/49 ticks |

The full gun and attachment IDs select the fixed-pack game profile. The existing workbench, refit, inventory settlement, storage and HUD paths are shared with other supported levels. First-person geometry and clips are covered in the next section.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival verified recipe output, 1 → 2 → 3 → 1 exchanges, empty reloads to 49/59 plus one chambered, and tactical reloads to 50/60 plus one. Reconnect or world reopen preserved both IDs, SEMI mode, ammunition, and the fitted parts. Recovery returned the original part with its name, lore and custom tag, and all rounds from the magazine while preserving the chamber. Full-inventory craft and detach, a level-3 part offered to M16A1, and stale or replayed requests left inventory unchanged. The saved SCAR Mk20 level-1 item reloaded to 12 plus one. The same Java 21 Paper JAR loaded in 1.21.4 and round-tripped the three tiers in both modes for each AK. The baseline Fabric client and a client without local display assets both kept the fitted item and submitted one approved shot per sampled gun. With the Paper server pack absent, both guns retained their full item tags and neither approved a shot. Restoring the pack brought back the fitted parts and one-shot approvals. The runtime check used isolated input callbacks and existing menus.

### AK-12 and AK-74M first-person magazines and reloads

Both local pack models use `mag_standard` and `mag_extended_1` through `mag_extended_3` under `magazine`. Levels 1 and 2 have the same shape and different texture coordinates. Level 3 has a separate shape. During reloads the selected branch is reused at the animated `additional_magazine` locator.

| Gun | Base | Extended levels |
| --- | --- | --- |
| AK-12 | `reload_empty` / `reload_tactical` | A separate `_xmag_1`, `_xmag_2`, or `_xmag_3` pair from `ak12_state_machine.lua` |
| AK-74M | `reload_empty` / `reload_tactical` | One shared `reload_empty_xmag` / `reload_tactical_xmag` pair for levels 1–3 from `ak47_state_machine.lua` |

Fabric uses the installed part ID to choose geometry and clips. If a selected branch is missing, it shows the basic magazine and reload. If only the selected clip is missing, it keeps the available magazine geometry and uses the base clip. Without the local display pack, the existing item display is used. Normal completion lets the local clip finish. An explicit cancellation uses the existing optional SCAR cancellation signal and the regular AK state remains available to older clients.

Paper 26.4 and Fabric 26.4 singleplayer exercised all 32 gun, tier, and reload combinations. Both passed cancellations before and after ammo transfer and slot switches. An isolated partial display pack confirmed the base mesh fallback for AK-12 and the base clip with the tier-3 AK-74M mesh. A client without the display pack still completed reloads at the saved 60-round limit. The existing SCAR tier-1 mesh and reload and the M16A1 reload were checked in both environments. The preceding Fabric client received the ordinary cancellation snapshot on the updated Paper server. The same Java 21 Paper JAR loaded on 1.21.4 and passed 12 AK PDC round trips. Physical input and fixed Forge runtime were outside this check.

### AK-47 and G36K base magazines

| Gun | Game crafting ingredients | Crafted ammo | Empty reload feed / finish | Tactical reload feed / finish |
| --- | --- | --- | --- | --- |
| AK-47 | 38 iron ingots, six lapis lazuli, ten logs | 35 `tacz:762x39` | 45 / 52 ticks | 31 / 40 ticks |
| G36K | 64 iron ingots, 16 gold ingots, eight quartz | 45 `tacz:556x45` | 48 / 60 ticks | 36 / 47 ticks |

A non-operator on Paper 26.4 and a survival player in Fabric 26.4 singleplayer crafted both guns and their ammo. Empty reload finished with 29 in the magazine and one chambered, leaving five in reserve for the AK-47 and 15 for the G36K. Canceling before feed or switching slots preserved the inventory. Canceling after feed preserved the two rounds already transferred. Both AUTO and SEMI approved one shot per short input, and resending an approved request caused no additional debit. Both modes restored on the original item IDs. The SEMI snapshot restored with 30 in each magazine plus one chambered, with two and 12 in reserve respectively. The isolated test harness used game input callbacks. Physical input and upstream gameplay remain open.

Both fixed definitions use AUTO → SEMI and a 30-round base magazine. The table gives level-zero `tacz:xmag_reload_logic` timing on the port's 20-tick server clock. Each ammo recipe uses 15 copper ingots and three gunpowder, with a stack limit of 60. The AK-47 definition declares a built-in OEM stock option. Neither recipe result specifies an individual attachment. Extended magazine profiles, special attachments and other scripted behavior remain outside this pass.

An older Fabric client retained ordinary shot approval with the new Paper server. The new mode label was unavailable in that client. A current Fabric client without local art kept the game state. Removing the Paper server pack disabled the two guns and preserved their full item data and reserves. Reinstalling the server pack restored use of both existing items.

### AK-47 and G36K extended magazines at levels 1–3

The official `extended_mag` slot and `#tacz:extended_mag` allow the same three parts on both guns. The existing workbench recipes produce one part each. Their materials are 16 iron and four gold ingots, 20 iron and eight gold ingots with eight lapis lazuli, and 32 iron and 12 gold ingots with three diamonds.

| Gun | Level 1–3 capacity | Empty feed and ready ticks | Tactical feed and ready ticks |
|---|---|---|---|
| AK-47 | 34/37/40 | 50 / 57 at each level | 31 / 46 at each level |
| G36K | 50/75/100 | 54 / 64, 59 / 70, 69 / 80 | 41 / 50, 45 / 56, 54 / 67 |

The full gun ID selects the official timing for each part. On survival exchange or removal, the full magazine count is returned and the chamber is preserved. The 5.56 game item retains its stack limit of 60 in the inventory and in world returns. The G36K owner state and HUD can carry a 100-round magazine on the existing wire format. That pass covered crafting, exchange, reload, persistence and HUD. The first-person presentation is covered separately below.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer verified crafting all three parts, 1→2→3→1 exchanges, both reload types, cancellation before and after feed, and save/restore. Duplicate, incompatible, low-stock and full-inventory requests preserved inventory where applicable. The G36K empty reload drew 100 from multiple 5.56 stacks. A 3→1 exchange returned all 100 to inventory, or dropped stacks of 60 and 40 when full. The 100-round magazine and the chambered round persisted on reconnect. Current clients retained server approval without local art. An older client preserved the item data but could neither display nor operate the G36K at 100 rounds. The same Java 21 JAR completed 12 Paper 1.21.4 PDC round trips across both guns, all three levels and both modes.

Removing the Paper server pack disabled use while preserving both items and their ammo. With the same pack restored, the G36K resumed normal approval at a magazine count of 100.

### AK-47 and G36K first-person magazines and reloads

The fixed models define `mag_standard`, `mag_extended_1` through `mag_extended_3`, and `additional_magazine`. The existing Fabric rig selects the installed branch. The spare magazine uses that branch only when its track is present in the active clip and its transform is visible.

| Gun | Base empty and tactical | Extended levels 1–3 |
|---|---|---|
| AK-47 | `reload_empty`, `reload_tactical` | The three extended branches have identical meshes. `ak47_state_machine.lua` selects the shared `_xmag` empty and tactical clips for each level. |
| G36K | `reload_empty`, `reload_tactical` | The tier meshes differ. `g36k_state_machine.lua` selects the `_xmag_1` through `_xmag_3` empty and tactical clips. |

The G36K level-2 and level-3 tactical clips keep the spare-magazine scale at zero. The empty clips show the spare magazine early in those same tiers.

Paper 26.4 survival with a non-operator and Fabric 26.4 singleplayer survival checked 32 combinations across both guns, four levels and both reload types. At level 3, canceling before and after feed, swapping slots, and reopening the saved session cleared the animation without repeating the feed. The G36K retained its item identity and `100+1` in the HUD, including after a disconnect once feed had finished. Representative SCAR Mk20, AK-12 and AK-74M clips also passed. The port was exercised with isolated game input. The official Forge reference was inspected through the fixed pack and source.

Both environments checked the following fallbacks. A missing gun model or local pack used the existing display fallback. Removing just the extended tactical clip kept the installed tier mesh and used the base tactical clip. A separate singleplayer fixture missing only the G36K level-3 branch used the base mesh and clip. In all cases the game item kept its level and the server settled the same ammo count.

### FN FAL and HK G3 with base magazines

Both fixed definitions use `tacz:308`, a closed bolt, a 20-round magazine, and SEMI → AUTO. Neither recipe grants a separate part. HK G3 declares `tacz:oem_stock_tactical` as its default virtual OEM stock. The .308 workbench recipe yields 60 game rounds from 30 copper ingots, ten gunpowder and one lapis lazuli. A stack holds 48.

| Gun | Official Minecraft workbench materials | SEMI / AUTO pack RPM | Empty feed / finish | Tactical feed / finish |
|---|---|---|---|---|
| FN FAL | 64 iron ingots, 20 lapis lazuli, 30 logs, 10 gold ingots | 350 / 650 | 51 / 56 ticks | 29 / 42 ticks |
| HK G3 | 72 iron ingots, 9 gold ingots, 5 quartz | 350 / 550 | 54 / 63 ticks | 31 / 41 ticks |

The port reads the level-zero `tacz:xmag_reload_logic` times and the `fire_mode_adjust.auto.rpm` value in the existing approval path. Special attachments and OEM swapping, separate unloading, and non-cadence AUTO modifiers such as damage and spread remain open.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival verified both workbench recipes, the local icons and held models, and empty and tactical reloads from crafted .308. A 64+7 iron inventory failed with no loss, and a 64+9 inventory consumed 72 and left one. The .308 recipe failed without inventory space and yielded 48+12 when space was available. Replayed crafts and shots had no second effect. Both guns approved one shot per SEMI press and stopped repeating on release in AUTO. Before-feed cancellation and slot changes retained the original counts. After-feed cancellation retained the transfer, and both guns reopened with the same IDs, AUTO setting, and loaded ammo. Existing Mk14, AK-12, AK-74M, AK-47 and G36K approved representative inputs.

The default HK G3 rendering selects the local tactical OEM model branch as a visual default without issuing a separate part. Paper and integrated-server gameplay used isolated game input. The 19-client-tick AUTO sample on the final build approved 10 FN FAL shots in both environments, with 8 HK G3 shots on Paper and in a singleplayer repeat. An earlier singleplayer run approved 5 HK G3 shots, with tracing showing pairs of requests arriving on alternate server ticks. The shared approval test exercises each server tick directly. Forge gameplay and full parity of client-side cadence were not measured.

An older Fabric client accepted one short input from each gun while omitting the selector label. With the client art absent, singleplayer retained approval and the base display. With the Paper pack absent, both items preserved their IDs, mode and ammo and refused use. Restoring that pack resumed approval.

### FN FAL and HK G3 extended magazines

The fixed pack allows `#tacz:extended_mag` for both guns. The workbench makes one part per recipe. Level 1 uses 16 iron and four gold ingots. Level 2 uses 20 iron ingots, eight gold ingots and eight lapis lazuli. Level 3 uses 32 iron ingots, 12 gold ingots and three diamonds.

| Gun | Base / levels 1–3 | Empty feed / finish, levels 1–3 | Tactical feed / finish, levels 1–3 |
|---|---|---|---|
| FN FAL | 20 / 25, 30, 35 | 63 / 70 ticks at each level | 30 / 46 ticks at each level |
| HK G3 | 20 / 30, 35, 40 | 69 / 82 ticks at each level | 37 / 54 ticks at each level |

The existing refit exchange returns the old part with its metadata and all magazine ammunition. It preserves the chamber, item ID and selected mode. The .308 stack limit stays at 48.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each crafted two parts at every level and supplied both guns with crafted .308. Both ran 1→2→3→1, checked empty and tactical feeds, and tested tactical cancellation on both sides of the feed point at level 2. The shared test checks feed and finish boundaries for all levels. A 3→1 exchange returned 35 FN FAL rounds and 40 HK G3 rounds with the chamber preserved and stacks capped at 48. Part names, lore and tags survived the exchanges and the saved inventory matched after reconnect. Full inventory, missing materials, duplicate tokens and an incompatible M16A1 request left items unchanged. Existing SCAR Mk20, AK-47 and G36K sample actions passed.

An older Fabric client retained and used both saved level-1 parts. With the singleplayer client pack absent, fallback presentation and approval were available, and restoring the pack recovered the local icon and held model. Removing the Paper server pack blocked use and preserved the serialized inventory. Restoring the same pack resumed approval. With zero reserve, a reload request left the current counts unchanged in both environments. The same Java 21 Paper JAR passed 12 PDC cases on Paper 1.21.4 across both guns, all levels and both modes. Forge gameplay and physical controls were outside this check.

### FN FAL and HK G3 first-person magazines and reloads

The fixed `fn_fal_geo` and `hk_g3_geo` files each provide `mag_standard` and `mag_extended_1` through `mag_extended_3`. For each gun, all three extended branches use identical mesh and UV data. The two Lua state machines choose `reload_empty` or `reload_tactical` for the base magazine and the corresponding shared `_xmag` clip for all extended levels.

| Item | Spare in empty clips | Spare in tactical clips | Extended clip duration, empty / tactical |
|---|---|---|---|
| FN FAL | Hidden | Keyframed for base and extended magazines | 4.0333 s / 2.6667 s |
| HK G3 | Hidden | Present in the extended clip | 4.45 s / 2.8 s |

The existing first-person renderer selects the local model branch and clip. With an extended clip missing, it keeps the fitted mesh and plays the base clip. Without the local model, the existing item presentation remains available. The HK G3 tactical OEM stock still uses its local model branch. Existing server reload timings, item data and messages apply.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival checked 32 combinations across both guns, four levels and both reload types. The level-3 cancel returned to idle both before and after feed, and switching slots cleared the previous animation. Normal reconnect and world reopen restored the same parts and `35+1` / `40+1` rounds without replaying a reload. A separate HK G3 run closed the session after feed while the animation was still active, then restored the fed state without restarting the clip. SCAR Mk20 level 1, AK-47 level 3 and G36K level 3 retained their existing clips. The port used isolated game callbacks. The fixed Forge pack and source provided the reference for models and clip selection.

Both environments separately exercised a missing extended tactical clip, a missing model and a missing local pack. Reload settlement held at `35+1` / `40+1`, and reconnecting with the full local pack restored the fitted level-3 models. The Paper JAR hash matched the earlier Java 21 / Paper 1.21.4 build verified across 12 PDC cases. Forge gameplay and physical controls were outside this check.

### MCX Spear LT and URGI with base magazines

| Item | Workbench materials | Ammo | Empty feed / ready | Tactical feed / ready |
|---|---|---|---|---|
| MCX Spear LT | 48 iron ingots, eight gold ingots, six quartz, two diamonds | `tacz:300blk` | 33 / 51 ticks | 27 / 46 ticks |
| URGI | 56 iron ingots, ten lapis lazuli, 12 logs | `tacz:556x45` | 38 / 44 ticks | 28 / 38 ticks |

The fixed pack defines a 30-round magazine, closed bolt and AUTO → SEMI for both items. The pack-defined recipe yields 45 rounds of each caliber from 15 copper ingots and three gunpowder. Stack limits are 50 for .300 BLK and 60 for 5.56. The port uses the level-0 branch of `tacz:xmag_reload_logic` and the existing mode and persistence formats.

The MCX local renderer selects the Phantom S1 default model at `muzzle_pos` and replaces the base muzzle mesh when the attachment model and texture are available. URGI selects the existing `oem_stock_tactical` branch. Both are visual defaults. Other attachment refits and the OEM parts' gameplay, sound and effect changes remain open.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each crafted both items and 45 rounds of each caliber. The other caliber was unchanged at every feed. Empty reload reached `29+1`; tactical reload reached `30+1`. Canceling before feed and switching slots preserved the counts. Canceling after feed retained the rounds already transferred. Material shortage, a full inventory, a replayed craft token and a replayed shot did not spend extra items. Both environments recovered the same IDs, rounds and reserves from separate AUTO and SEMI saves. G36K, M4A1, FN FAL and HK G3 each approved a regression shot.

An older Fabric client on Paper approved one shot for each new item while omitting the mode label. Singleplayer approved shots with the client pack absent and recovered local models when it was restored. Removing the Paper server pack refused use and preserved both stored items and reserves; restoring that pack recovered the models and use. Java 21 / Paper 1.21.4 loaded the same Paper JAR and passed four gun and two ammo PDC cases. The port was tested with isolated game callbacks. The official Forge reference for this pass was the fixed pack and source.

### MCX Spear LT and URGI extended magazines

Both fixed definitions allow `#tacz:extended_mag` and use `tacz:extended_mag_1` through `tacz:extended_mag_3`. The existing workbench recipes yield one part each. Level 1 uses 16 iron and four gold. Level 2 uses 20 iron, eight gold and eight lapis lazuli. Level 3 uses 32 iron, 12 gold and three diamonds.

| Item | Level | Capacity | Empty feed / ready | Tactical feed / ready |
|---|---|---|---|---|
| MCX Spear LT | 1 | 40 | 36 / 54 ticks | 29 / 49 ticks |
| MCX Spear LT | 2 | 50 | 40 / 58 ticks | 32 / 54 ticks |
| MCX Spear LT | 3 | 60 | 42 / 60 ticks | 35 / 52 ticks |
| URGI | 1–3 | 40 / 50 / 60 | 46 / 54 ticks | 30 / 46 ticks |

The existing magazine exchange preserves the chamber, item ID, mode and part metadata. It returns rounds in matching stacks and uses the existing split world return for overflow. The .300 BLK and 5.56 stack limits remain 50 and 60 respectively. This pass covers the workbench, refit, HUD, inventory settlement and saved state. First-person rendering uses the installed pack's magazine branches and reload clips.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each crafted both calibers and two parts at every level. The checks covered 1→2→3→1, 24 empty/tactical reload combinations, cancellation before and after feed, and slot changes. The MCX loaded an exact 50+10 rounds from two stacks. Both environments returned 60 as 50+10 to inventory when space was available and as two world stacks when the inventory was full. Picking up the world stacks restored all 60. The other caliber, chamber, selected mode and equipment ID were preserved. Reconnect or world reopen restored the original tagged parts at 60+1 and at 40+1.

Missing materials, insufficient space for the part, an incompatible M16A1 and replayed requests left the inventory intact. The same builds also passed base tactical reloads, the MCX Phantom S1 and URGI tactical stock display, and reload checks for G36K, FN FAL and HK G3. The previous Fabric build could still fire both new samples on Paper. Removing the local pack in singleplayer selected the default display. Removing the server pack on Paper blocked equipment use and preserved the saved items and inventory. Restoring each pack restored local models and allowed approved requests again. The identical Java 21 plugin JAR passed 12 Paper 1.21.4 PDC round trips across both guns, all three tiers and both fire modes. These game checks used isolated menu calls and product input callbacks. The fixed Forge build was checked against local pack and source data.

The MCX display uses `mcx_spear_lt_state_machine` and separate empty and tactical clips for each extended tier. URGI uses `mk18_state_machine` and shares one empty and one tactical clip across the three extended tiers. Both models define four magazine branches. URGI's level 2 geometry lives in child bones. Additional magazines follow the animation track and scale. URGI's shared tactical clip sets the additional magazine's scale to zero. MCX Phantom S1 and the URGI tactical stock use the existing local display paths.

Paper 26.4 and Fabric 26.4 singleplayer each verified all 16 first-person cases: two guns, four tiers, and empty or tactical reload. All cases returned to the idle pose with the expected amount in the magazine and chamber. Tests used isolated game input callbacks. The fixed Forge build was compared using its local pack and source data.

Both environments verified cancellation before and after feed, slot changes, and restoration of the same equipment ID, part metadata, mode and 60+1 after reconnect or world reopen. Interrupting URGI immediately after the feed kept the new count and cleared the animation. Missing gun models or the entire local pack used the normal fallback. With the extended tactical clip missing, the level 3 mesh used the base tactical clip. G36K, FN FAL and HK G3 reloads passed the regression check, and the HK G3 tactical OEM mesh remained enabled. The Paper plugin matched the SHA-256 of the previous Java 21/Paper 1.21.4 PDC verification build.

### QBZ-191 and RPK base equipment

| Item | Workbench ingredients | Crafted game ammo | Level 0 empty feed / ready | Level 0 tactical feed / ready |
|---|---|---|---|---|
| QBZ-191 | 64 iron, eight gold, 16 lapis, eight quartz | 40 `tacz:58x42` per craft | 38 / 51 ticks | 26 / 42 ticks |
| RPK | 56 iron, eight gold, eight quartz, 12 logs | 35 `tacz:762x39` per craft | 59 / 74 ticks | 39 / 56 ticks |

Both use a closed bolt and start in AUTO before switching to SEMI. The pack uses 750 RPM for QBZ-191 and 600 for RPK, without mode-specific RPM offsets. Base capacities are 30 and 40. Both ammo recipes use 15 copper and three gunpowder, and the resulting stacks are limited to 60. The port reads the level 0 timing from `tacz:xmag_reload_logic`. RPK uses the local heavy OEM stock branch. QBZ-191 uses its base stock. The crafted items have no separate parts. That base-equipment pass covered the level 0 profiles.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival both crafted the two guns and both calibers. A 15-tick AUTO hold recorded nine and eight approved shots respectively, with no continued requests after release. A 13-tick SEMI hold recorded one each. Empty reloads reached 29+1 and 39+1. Tactical reloads reached 30+1 and 40+1. Reload cancellation before and after feed, slot changes, insufficient materials and full inventories, expired and duplicate requests, and restoration of both modes with the same items and reserves passed. QBZ-95 and AK-47 drew from the same crafted ammo, while MCX Spear LT and URGI retained shooting and visual behavior. Game inputs came from isolated callbacks. The fixed Forge build was compared through its pack and source.

The previous Fabric build could fire either new item once on Paper but did not report the selected mode in its HUD. In both environments removing the local display pack selected the fallback. Removing the Paper server pack blocked the two items and preserved the raw inventory. Restoring the packs recovered models and approved inputs. Paper 1.21.4 on Java 21 loaded the identical plugin JAR and passed four gun and two ammo PDC round trips.

### QBZ-191 and RPK extended magazines

Both fixed definitions allow `#tacz:extended_mag`. The existing recipes produce one part each. Level 1 uses 16 iron and four gold. Level 2 uses 20 iron, eight gold and eight lapis. Level 3 uses 32 iron, 12 gold and three diamonds.

| Item | Level | Capacity | Empty feed / ready | Tactical feed / ready |
|---|---|---|---|---|
| QBZ-191 | 1 | 40 | 40 / 54 ticks | 29 / 47 ticks |
| QBZ-191 | 2 | 50 | 42 / 57 ticks | 32 / 51 ticks |
| QBZ-191 | 3 | 75 | 51 / 66 ticks | 44 / 64 ticks |
| RPK | 1–3 | 50 / 60 / 75 | 69 / 84 ticks | 41 / 63 ticks |

The owner-state decoder accepts up to 75 magazine rounds for these two full IDs. G36K retains its separate 100-round limit. Other IDs keep the default limit of 64. Both ammo types retain the stack limit of 60 and use the existing split return path. The preceding pass covered the workbench, refit, HUD, inventory settlement and saved state. The first-person renderer now selects the installed magazine branch and the matching local clip. This change leaves server settlement, storage and the wire format intact.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each crafted two of each tier and both calibers. The 1→2→3→1 exchanges preserved the equipment ID, selected mode, chamber, tagged part metadata and the other caliber. Both environments verified 24 empty and tactical cases in total, cancellation before and after feed, a slot change and restoration of 75+1 and the level 1 states. For each caliber, an exact 60+15 fed the 75-round magazine. The same split returned to inventory when there was room. A full inventory caused a split world return, and both stacks could be recovered in full. Resource shortages, duplicate requests and the incompatible QBZ-95 left the inventory intact. Regression checks covered G36K at 100+1, the stored MCX and URGI extended magazines, RPK heavy OEM and base reload cancellation. The port was checked with isolated game input. The fixed Forge build was compared through its local pack and source.

The previous Fabric build from `b3ce26a` showed the held RPK model at 75+1, but on a fresh Paper connection it lacked an owner HUD and neither trigger request was approved. At exactly 64+1, its HUD showed the round count and each gun received one approved shot. It did not show the new /75 capacity. The current build showed 75+1 and accepted actions at that count with the local display pack removed in singleplayer. With the Paper server pack missing, both 75+1 items retained raw inventory data while use was blocked. Pack restoration recovered the expected behavior. The same Java 21 plugin JAR passed 12 gun and four ammo PDC round trips on Paper 1.21.4.

### QBZ-191 and RPK first-person display

- QBZ-191 uses a separate empty and tactical clip pair at each stage. Levels 1 and 2 share the same visible mesh geometry and pivots. Level 3 uses a drum. The clips control the spare magazine's visibility, and the level 3 tactical clip keeps it hidden.
- RPK uses one empty and one tactical clip for the base magazine, and one shared extended pair for all three levels. Each extended level selects its own branch, with identical visible extended geometry. The official model has no separate spare-magazine branch. The heavy OEM stock stays visible.
- The local model and clip are independent. A missing model or pack uses the basic display. A missing expanded clip can fall back to the base reload while retaining the expanded model. The older 64-round client boundary described above concerns owner state and supported actions. The server still stores and settles up to 75 magazine rounds for these two guns.


Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each completed all 16 first-person combinations. The tests matched the selected magazine branch, reload clip and spare visibility with the approved feed and a return to idle. At level 3, canceling before feed kept the reserve, canceling after feed kept the transferred round, and slot changes stopped the animation. Both environments restored the two tagged magazines and 75+1 after a normal exit and after an exit while the server still reported `FED`. G36K at 100+1, MCX Phantom S1 and the URGI tactical stock passed representative reload checks. The product input callback was driven by an isolated game hook. The exact feed-frame exit used the isolated session hook. The Forge evidence for these clips is the fixed pack and its source.

### SCAR-H and SCAR-L base equipment

| Item | Workbench materials | Ammo | Mode order | Empty feed / ready | Tactical feed / ready |
|---|---|---|---|---|---|
| SCAR-H | 96 iron, 16 gold, two diamonds, four blaze rods | `tacz:308` | SEMI → AUTO | 41 / 51 ticks | 24 / 41 ticks |
| SCAR-L | 48 iron, six gold, three quartz | `tacz:556x45` | AUTO → BURST → SEMI | 37 / 46 ticks | 23 / 38 ticks |

Both recipes create one empty, closed-bolt item. The port reads level 0 of `tacz:xmag_reload_logic` for base capacities 20 and 30. SCAR-L uses three-round bursts at 800 rounds per minute within a burst and a nine-tick minimum between burst starts. Holding the input can start another burst. Releasing it stops new bursts, while the approved burst may finish. The fixed pack selects a virtual side cover with the base stock. The grip cover and stock adapter branches stay hidden in the base pose. The virtual cover is not an inventory item. Extended magazines, additional attachments and ammo unloading were outside this pass.

A non-operator on Paper 26.4 and a survival player in Fabric 26.4 singleplayer each crafted both items and both ammo recipes. SCAR-H drew from two iron stacks and used the slot freed by the recipe in a full inventory. With 95 of 96 iron the craft was denied. The SCAR-L craft was denied with no output space. The .308 recipe produced 60 in stacks of 48 and 12; the 5.56 recipe produced 45. Both types stayed separate during empty and tactical reloads. Canceling before feed kept the reserve; canceling after feed kept the transferred ammo. Normal exit and reconnect or world re-entry restored the same IDs, reserve and stored modes (SCAR-H AUTO and SCAR-L BURST). The SCAR-L short press approved three shots and the held sample approved nine in each environment. No new burst started after release or after switching away. QBZ-95 stopped after a single three-shot burst, while P90 produced two five-shot bursts during the held sample. SCAR Mk20 base and one extended reload, plus FN FAL, HK G3 and URGI, passed representative checks.

The port was driven through isolated Minecraft input callbacks. The reference was the fixed Forge pack and source. The identical Java 21 Paper JAR passed five gun-mode and two ammo serialization round trips on Paper 1.21.4.

The baseline Fabric client could display the new item and send its first attack request. It lacked owner mode display and held repeats for the new IDs, while the server could still finish the stored SCAR-L burst. Removing a local display pack left the existing fallback and approvals available. Removing the authoritative pack blocked use without changing the stored items. After restoring the pack, both environments recovered the same inventories before approving new actions. Stale workbench tokens and duplicate requests left the inventory intact.

### SCAR-H and SCAR-L extended magazines

The fixed pack allows `#tacz:extended_mag` for both guns. Each crafting recipe produces one part. Level 1 uses 16 iron and four gold, level 2 uses 20 iron, eight gold and eight lapis, and level 3 uses 32 iron, 12 gold and three diamonds. The same full part IDs select separate profiles for the two guns.

| Gun | Level | Capacity | Empty feed / ready | Tactical feed / ready |
|---|---|---|---|---|
| SCAR-H | 1 | 25 | 43 / 52 ticks | 26 / 44 ticks |
| SCAR-H | 2 | 30 | 45 / 57 ticks | 28 / 46 ticks |
| SCAR-H | 3 | 40 | 49 / 59 ticks | 34 / 50 ticks |
| SCAR-L | 1 | 40 | 42 / 53 ticks | 27 / 44 ticks |
| SCAR-L | 2 | 55 | 49 / 60 ticks | 33 / 50 ticks |
| SCAR-L | 3 | 70 | 58 / 70 ticks | 44 / 57 ticks |

The `tacz:scar_l` owner packet accepts up to 70 magazine rounds with its existing byte field. The chamber is separate. The .308 stack limit is 48, and 5.56 uses 60 per stack. Exchange returns the magazine contents through the existing inventory and split world-drop path while preserving the chamber and the part.

A non-operator on Paper 26.4 and a survival player in Fabric 26.4 singleplayer each crafted two parts per tier. Across the two environments, all 24 empty and tactical cases reached the approved feed, including the level 2 tactical cases canceled after feed. Both guns went through a 1→2→3→1 exchange. The game checks covered cancellation before and after feed, a slot change, reconnect and world re-entry, part metadata, the other caliber, and blocked material, space, duplicate and incompatible requests. SCAR-H returned 40 rounds using the .308 stack limit of 48. In both environments SCAR-L returned 60+10 to inventory, used those two stacks to feed 70, and dropped two matching stacks when inventory was full. The player recovered all 70. The installed part and 70+1 returned after reconnect.

SCAR-L kept its held-burst behavior and local side cover. SCAR Mk20, QBZ-191, RPK and G36K passed representative saved-state and capacity checks. The same Java 21 Paper plugin JAR passed 15 equipped gun, part and mode combinations and four ammo item round trips on Paper 1.21.4. Runtime input came from the isolated game hook. The reference for the upstream rules is the fixed local Forge pack and source.

The baseline Fabric build showed the held model at 70+1 on a fresh Paper connection, while its owner HUD and attack approval were unavailable. At 64+1, the same client showed the count and received one approved shot. Server storage retained the full magazine state. Removing the local display pack used the existing basic visuals. Removing the authoritative pack blocked use while preserving the stored item and ammunition. Restoring it recovered the same inventory before approving new inputs.

### SCAR-H and SCAR-L first-person magazines and reloads

Both local models have a `mag_standard` branch and three separate `mag_extended_*` branches. Both official state machines, `scar_h_state_machine` and `scar_l_state_machine`, select individual `reload_empty_xmag_1/2/3` and `reload_tactical_xmag_1/2/3` clips. Fabric reads those clips and uses the installed part to select the branch. The spare magazine follows `additional_magazine` in the selected clip.

| Model | Empty reload spare | Tactical reload spare |
| --- | --- | --- |
| SCAR-H | Visible briefly at base and levels 1–2. Hidden at level 3. | Visible during part of the clip at base and levels 1–2. Hidden at level 3. |
| SCAR-L | Visible during part of the clip at base and levels 1–2. Hidden at level 3. | Visible at base and level 1. Hidden at levels 2–3. |

The default side cover and stock stay on the model. With an extended clip missing, the renderer can use the base clip while keeping the equipped mesh. Missing model or pack uses the existing handheld fallback. The Paper plugin, state messages and inventory formats use the existing rules. Comparison with the fixed Forge release used the local pack and source.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival completed 32 checks across both guns, all four magazine configurations and both reload types. Early cancellation, cancellation after feed and slot changes returned to the idle pose. Normal exit and a disconnect immediately after feed restored the equipment IDs, tagged parts and 40+1 or 70+1 without replaying the animation. SCAR-L kept the stored burst mode and stopped repeating after release. Representative extended reloads on SCAR Mk20, QBZ-191, RPK and G36K kept their existing clips. The Paper SHA-256 matched the Java 21 JAR previously verified on Paper 1.21.4. Isolated in-game tooling supplied the input; physical controls and new Forge runtime measurements were outside this pass.

Both environments separately loaded with the gun models missing, the level 3 tactical clips missing, and the local display pack absent. Approved reloads still reached 40+1 and 70+1. Restoring the display pack brought back the level 3 meshes and the idle pose.

### MP5A5 and MP7A1 with base magazines

| Gun | Official gun recipe | Ammo per craft | Capacity | Modes | Empty feed / ready | Tactical feed / ready |
| --- | --- | --- | --- | --- | --- | --- |
| MP5A5 | 36 iron, four lapis | 50 `tacz:9mm` | 30 | AUTO → BURST → SEMI | 54 / 61 ticks | 27 / 38 ticks |
| MP7A1 | 44 iron, four gold, six quartz | 48 `tacz:46x30` | 20 | AUTO → SEMI | 42 / 52 ticks | 26 / 40 ticks |

Both recipes create one empty, closed-bolt item. The authority uses level 0 of `tacz:xmag_reload_logic`, including the MP7A1 timing that differs from its generic reload fields. Both ammo types stack to 60. MP5A5 shares the existing Glock 9mm ammo type. One MP5A5 burst initiates up to three approved shots. Continuing to hold the input starts no further group. MP7A1's listed modes are AUTO and SEMI. Its unused `burst_data` field remains outside the active profile.

The local models select the virtual `oem_stock_unfolded` branch. The base and competing stock meshes are hidden where the official branch is available. The gun recipe has no separate attachment.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each crafted both guns and both ammo types. Empty and tactical reloads showed the local clips and used only the matching reserve. The tests covered material and capacity failures, stale and repeated craft requests, cancellation before and after feed, slot changes, and the same IDs, rounds, reserves and modes after reconnect or world re-entry. MP5A5 approved three shots during a held burst; QBZ-95, P90 and SCAR-L approved three, ten and nine respectively in their held samples. Glock drew two rounds from the same crafted 9mm stack. The same Java 21 Paper JAR loaded on 1.21.4 and passed five equipment and two ammo PDC serialization round trips.

The preceding Fabric build displayed both items on the updated Paper server and sent the initial attack, with owner mode display and held repeats unavailable for these new IDs. The server still completed a stored MP5A5 burst. Both environments retained gameplay and used the default hand visual when the local display pack was absent. With the authoritative pack absent, gameplay was blocked and the saved inventory was preserved. Restoring the pack recovered the models and approvals on the original items. Tests used isolated game input. The fixed Forge comparison used the local pack and source.

### MP5A5 and MP7A1 light extended magazines

The pack allows `#tacz:light_extended_mag` for these two guns. Each light part has its own full ID, `tacz:light_extended_mag_1`, `tacz:light_extended_mag_2` or `tacz:light_extended_mag_3`. Each recipe yields one item.

| Level | Materials | MP5A5 capacity | MP5A5 empty / tactical feed and ready | MP7A1 capacity | MP7A1 empty / tactical feed and ready |
| --- | --- | --- | --- | --- | --- |
| 1 | Eight iron | 40 | 61–68 / 34–43 ticks | 30 | 42–52 / 26–40 ticks |
| 2 | 12 iron, eight lapis | 50 | 61–68 / 34–43 ticks | 40 | 42–52 / 26–40 ticks |
| 3 | 16 iron, eight lapis, four quartz | 60 | 61–68 / 34–43 ticks | 60 | 56–72 / 33–50 ticks |

The refit menu and stored item use the full part ID. Each gun's own profile supplies the capacity and reload times. The existing exchange preserves the chamber and returns the contents and the actual removed part. The 60-round stack limit applies to both ammo types. The unfolded stock uses the existing local model. Other refit types remain open.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each crafted two of every tier and completed 24 combined empty and tactical reload cases. A 1→2→3→1 exchange on both guns returned all 60 magazine rounds at level 3 and preserved the chamber, equipped mode, tagged part and other ammo type. Reload cancellation before and after feed, slot switches, a full inventory, material shortage and stale or duplicate actions passed. Both refit directions rejected incompatible magazine IDs. Reconnect and world re-entry restored the same equipment and parts, including 60+1 at level 3. The same Java 21 Paper JAR passed 15 gun, mode and attached-part round trips and four ammo round trips on Paper 1.21.4.

Glock used the shared 9mm reserve, MP5A5 kept one burst group per press, and SCAR-L and SCAR Mk20 still used the standard family. The previous Fabric build on the updated Paper server showed 60+1 and the selected mode and could operate both guns. The capacity suffix is visible on the current Fabric build. Those checks used isolated game input and the reference used fixed Forge data and source.

Both environments used the default hand visual and accepted actions with the local display pack removed. Removing the authoritative pack blocked use while preserving the inventory. Restoring it brought back the original installed parts, models and approvals.

#### First-person magazine models and reload clips

| Gun | Local model | Local reload clips |
| --- | --- | --- |
| MP5A5 | The base magazine has its own branch. Levels 1–3 select their respective branches, which have the same drum geometry and transforms in the fixed pack. | Level 0 uses the base empty and tactical clips. All three extended levels share the corresponding `_xmag` clips. |
| MP7A1 | The base magazine and each extended level select distinct branches. | Levels 0–2 share the base, `_2` and `_3` variants, including the 1% empty Easter egg. Level 3 uses the corresponding `_xmag_3` clips. The choice stays fixed throughout each reload. |

The local clips control spare magazine visibility. MP5A5 extended clips hide it with scale keys. MP7A1 empty clips have no spare track. MP7A1's base and second tactical variants can show the spare, while the third tactical variant and level 3 keep it hidden. A missing extended clip falls back to the base clip while retaining the loaded magazine branch. A missing magazine branch falls back to the base branch. A missing model or pack uses the default hand visual. The server's ammo settlement, item storage and protocol are unchanged.

Paper 26.4 survival and Fabric 26.4 singleplayer survival completed 32 first-person reload cases across both guns, all four stages and empty and tactical reloads. Cancellation before and after feed and slot changes recovered the idle pose. Re-entry after both a normal exit and an exit immediately after feed restored 60+1, the same gun ID, mode and part without resuming the old motion. The unfolded stocks and the standard SCAR-L and SCAR Mk20 magazine paths remained visible, and a held MP5A5 burst still approved one group of three. The Paper plugin SHA-256 matches the existing Java 21 Paper 1.21.4 PDC-tested artifact. Runtime tests used isolated game input. The Forge reference was checked through local data and source, and the rare MP7A1 empty variant remains without a separately isolated runtime sample.

Both environments also tested each gun with the model missing, the extended tactical clip missing, and the local display pack absent. The clip-only test kept the level-three branch and played the base tactical clip. Each fallback completed feed to 60+1 on the same gun.

### Type 81 and M16A4 with base magazines

| Gun | Materials | Ammo | Initial mode → next mode | Empty feed / ready | Tactical feed / ready |
| --- | --- | --- | --- | --- | --- |
| Type 81 | 28 iron, ten logs | 35 `tacz:762x39` per craft | AUTO → SEMI | 45 / 52 ticks | 28 / 40 ticks |
| M16A4 | 36 iron, eight lapis, six logs | 45 `tacz:556x45` per craft | BURST → SEMI | 44 / 53 ticks | 27 / 37 ticks |

Both recipes create one empty closed-bolt item with a 30-round magazine and no attached item. Type 81 uses the pack's game input rates of 650 in AUTO and 320 in SEMI after its −330 adjustment. The unlisted Type 81 burst data does not create a selectable mode. M16A4 approves a single three-shot group per press under its 937 game rounds-per-minute burst profile and six-tick restart interval. Holding input does not start another group. The local model shows the base Type 81 magazine with its keyed spare and hides the M16A4's folded-sight branch in the factory configuration. Additional refits and mode-dependent changes to damage or projectile behavior remain open.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each crafted both guns and ammo types at the existing workbenches. The empty reloads reached 29+1, and tactical reloads reached 30+1. Held Type 81 AUTO approved six shots in each sampled run and stopped on release. Both SEMI samples approved one shot and the held M16A4 BURST samples approved one group of three. The tests covered insufficient materials and inventory space, stale or repeated requests, slot changes, cancellation on both sides of feed and preservation of the other ammo type. Re-entry restored the same gun IDs, Type 81 in SEMI and M16A4 in BURST, both at 30+1. M16A1 drew from the crafted 5.56 reserve, while AK-47 and RPK drew from the crafted 7.62 reserve. The MP5A5 and SCAR-L held samples remained at three and nine shots respectively. The identical Java 21 Paper artifact passed eight gun-state and four ammo PDC round trips on Paper 1.21.4. The fixed Forge reference was checked through local data and source. Runtime tests used isolated game input.

The preceding Fabric build showed both local models on updated Paper and sent the first attack. Its HUD did not label their new selector modes. The server approved one Type 81 SEMI shot and one M16A4 BURST group in that combination. Removing the local display pack kept action approvals and used the fallback appearance in both environments. Removing the authoritative pack blocked use and preserved the saved inventory. Restoring both packs recovered the models and approvals on the same items.

#### Type 81 and M16A4 standard extended magazines

| Level | Part recipe | Type 81 capacity | M16A4 capacity |
| --- | --- | --- | --- |
| 1 | 16 iron, four gold → `tacz:extended_mag_1` | 33 | 33 |
| 2 | 20 iron, eight gold, eight lapis → `tacz:extended_mag_2` | 36 | 39 |
| 3 | 32 iron, 12 gold, three diamonds → `tacz:extended_mag_3` | 40 | 45 |

Both guns have the standard `#tacz:extended_mag` allow-list. The fixed definitions have ordinary magazine reload data and no reload script. `ModernKineticGunItem.defaultTickReload` uses `reload.feed` and `reload.cooldown`, and `getNeededAmmoAmount` reads the capacity with the attached magazine. Type 81 therefore uses 45/52 ticks for empty feed and completion and 28/40 for tactical at every stage. M16A4 uses 44/53 and 27/37. The local animation durations are separate.

Internal input exercised 24 extended-magazine reloads in survival across Paper 26.4 (non-operator) and Fabric 26.4 single-player: two guns × three levels × empty/tactical × two environments. Both completed 1→2→3→1 changes, returned all magazine rounds to inventory, and preserved the chamber, other caliber, equipment ID, selected mode, and attachment metadata. Reconnect or world reopen restored Type 81 at 40+1 and M16A4 at 45+1 with the recorded attachments. An aborted reload before feed changed no rounds; cancelling after feed retained the applied rounds. Changing slots before feed stopped pending feed, and changing slots after feed kept the committed rounds. M16A4 approved one three-shot burst while held.

Paper 1.21.4 ran the same Java 21 plugin JAR and round-tripped 12 gun states and four ammo items. The preceding Fabric client could receive the 40+1 and 45+1 values and use both guns; its HUD lacked the new capacity suffix. On the current client, missing local display assets retained approved play with fallback visuals. Missing authoritative definitions blocked use and left the stored items intact. Restoring the pack recovered the same equipment and approvals. Forge gameplay and physical input were not measured.

#### Type 81 and M16A4 first-person magazines

Type 81 uses `default_state_machine_v2`. M16A4 inherits that module's reload selection through `m16a4_state_machine`. Both use `reload_empty` and `reload_tactical` at levels 0–3. Type 81's three extended branches share one shape and use the clip's additional-magazine keyframes. M16A4 has a distinct level-one shape; levels two and three share a shape, and its reload clips contain no additional-magazine keys. D-098's server timing remains independent of the displayed clips.

Paper 26.4 and Fabric 26.4 single-player passed 32 first-person cases (two guns × four levels × empty/tactical × two environments) using internal game input. Cancelling or changing slots before and after feed cleared the reload pose while preserving the corresponding ammo settlement. Normal exit and exit on the first feed update restored Type 81 at 40+1 and M16A4 at 45+1 with the same equipment and attachment metadata, with no resumed reload pose. The Paper JAR matched the existing Java 21 and 1.21.4 PDC verification hash.

The official pack has no separate extended reload clip for these guns. The missing-resource checks isolated the model, the shared tactical clip and the entire local display pack. The shared-clip check kept the attached branch in its idle pose; missing model or pack used the fallback display. Authoritative ammo settlement continued in each case. Original Forge gameplay and physical input were not measured.

### UMP45 and Vector base magazines

| Gun | Game ammo / base capacity | Mode order | Empty feed / ready | Tactical feed / ready |
| --- | --- | --- | --- | --- |
| UMP45 | `tacz:45acp` / 25 | AUTO → BURST | 48 / 58 ticks | 32 / 44 ticks |
| Vector | `tacz:45acp` / 20 | AUTO → BURST → SEMI | 41 / 56 ticks | 34 / 51 ticks |

The base UMP45 recipe is 62 iron ingots, five gold ingots and three quartz. Vector uses 60 iron ingots, eight lapis lazuli, 12 gold ingots and ten diamonds. Neither recipe yields a separate attachment. Vector uses the virtual light stock and the level-zero values from `tacz:xmag_reload_logic`; UMP45 uses the ordinary reload definition. Both use one two-shot burst per press. The common .45 ACP recipe yields 30 rounds from ten copper ingots and two gunpowder, with a stack limit of 60. M1911 uses the same ammo ID.

Paper 26.4 non-operator survival and Fabric 26.4 single-player verified crafting, both reloads, the listed modes, cancellation and slot changes before and after feed, and saving and reopening the same equipment ID, mode and ammo. Keeping the input held approved one two-shot group on either gun. M1911 loaded the crafted shared ammo. MP5A5 and M16A4 each approved their existing three-shot group. The Java 21 Paper JAR also passed the 1.21.4 PDC round trips. The tests used isolated game input. Upstream Forge gameplay and physical input were not measured.

The preceding Fabric build retained both new items and approved two shots per burst on the updated Paper server. Its mode label was unavailable for these IDs, and Vector still drew overlapping OEM stock branches. Missing the local display pack kept gameplay available with fallback visuals. Missing the authoritative pack blocked use and preserved item and ammo data. Restoring the pack recovered the same items and approval.

Ammunition unloading, additional refit options and Vector's dedicated selector animations remain open.

#### UMP45 and Vector light extended magazines

Both guns allow the existing `#tacz:light_extended_mag` family. The three full part IDs and recipes remain the same ones listed for the MP5A5 and MP7A1.

| Level | UMP45 capacity | UMP45 empty / tactical feed and ready | Vector capacity | Vector empty / tactical feed and ready |
| --- | --- | --- | --- | --- |
| 1 | 32 | 48/58 · 32/44 ticks | 30 | 50/64 · 38/54 ticks |
| 2 | 40 | 48/58 · 32/44 ticks | 40 | 53/72 · 42/60 ticks |
| 3 | 48 | 48/58 · 32/44 ticks | 50 | 53/72 · 42/60 ticks |

UMP45 uses the ordinary pack reload timing at each level. Vector reads the level-specific values in `tacz:xmag_reload_logic`. The same .45 ACP and base profiles remain available. Ammunition unloading and further refit options remain open.

Paper 26.4 non-operator survival and integrated Fabric 26.4 survival each crafted all three official light parts and completed 12 empty and tactical reload combinations. Switching level 3 back to 1 returned all 48 UMP45 rounds or 50 Vector rounds and kept the chambered round, mode and weapon ID. The returned part kept its custom name, lore and tag. Level 3 restored at 48+1 and 50+1, and level 1 restored at 32+1 and 30+1. Cancellation, slot changes, insufficient materials or inventory space, replayed and stale requests, and incompatible magazine families were exercised in both environments. M1911 shared the crafted .45 ACP. MP5A5 and MP7A1 accepted and returned the existing light parts, and SCAR Mk20 used an ordinary extended magazine.

The previous Fabric build with updated Paper retained both level-three states and approved two shots per burst. The previous HUD code does not show the extended capacity denominator for these IDs. Both environments kept using the items with fallback visuals when the client display pack was absent. With the authoritative pack missing, zero shots were approved and the stored inventory was unchanged. Restoring the pack restored the original parts, visuals and controls. The tests used the isolated in-game input hooks and server console. The official Forge runtime and physical inputs were outside this verification.

#### UMP45 and Vector first-person magazines

The fixed UMP45 display uses `default_state_machine_v2`. It selects the base empty or tactical clip at every level and uses the same extended mesh at levels 1–3. Vector uses `vector45_state_machine` and selects the base clip at level 0, the `_xmag_1` clip at level 1, and the shared `_xmag_23` clip at levels 2 and 3. Vector has three shapes across the four levels, since levels 2 and 3 share their mesh. Neither model or clip set includes an additional-magazine anchor. The original round visibility keys and Vector light stock are retained.

Paper 26.4 non-operator survival and Fabric 26.4 single-player survival completed all 32 first-person cases using isolated game input. Footage consists of in-game frame captures from hidden, focus-blocked clients. Both sights and the Vector light stock remained visible. Each gun approved two shots per held burst. Cancellation and slot changes before and after feed cleared the reload pose and preserved the approved rounds. Re-entry after a normal exit or an exit at feed restored 48+1 and 50+1 with the same parts and modes. The Paper JAR matched the existing Java 21 and 1.21.4 PDC verification hash.

If Vector’s extended clip is missing, the base clip plays. Missing models or local packs use the existing fallback display. Both environments also exercised representative MP5A5, MP7A1, Type 81 and M16A4 reloads. Upstream Forge gameplay and physical input were outside this verification.

### CZ75 and QR-24 base equipment

| Gun | Recipe | Ammo / magazine | Modes | Empty / tactical feed and ready |
| --- | --- | --- | --- | --- |
| CZ75 | 17 iron ingots | `tacz:9mm` / 16 | AUTO | 35/43 · 20/29 ticks |
| QR-24 | 48 iron ingots, six gold ingots and 14 lapis lazuli | `tacz:545x39` / 32 | AUTO → BURST → SEMI | 40/55 · 25/44 ticks |

Both recipes produce one empty item with a unique ID and no attached part. CZ75 uses one fixed AUTO mode and restores it from the verified equipment profile. QR-24 uses the active game definition for a four-shot burst with hold repetition, 1,000 game rounds per minute and an 11-tick restart interval. The pack's commented alternative is ignored by the existing JSON reader. The selected QR-24 mode uses the existing saved mode key. Extended magazines, unloading, further attachments and mode-dependent damage or projectile adjustments remain open.

Paper 26.4 non-operator survival and Fabric 26.4 single-player survival exercised both recipes, crafted both ammo types, and verified empty and tactical reloads. CZ75 stopped repeating on release. QR-24 approved one group of four on a tap and three groups on the held sample. Slot changes stopped the previous input, and re-entry during a burst preserved the rounds already settled. A replay from the old equipment session did not remove further rounds. Normal re-entry restored the same equipment at 16+1 and 32+1. Glock 17 and AK-12 used the shared crafted ammo. The existing P90 and SCAR-L burst behaviors were sampled in both environments.

The previous Fabric build acquired both items on updated Paper, kept their ammo and displayed their local models. CZ75 approved its first shot and QR-24 approved the saved burst group; the old HUD has no mode label or held-repeat support for these IDs. Without local assets the updated client used the existing fallback appearance. Without authoritative definitions, both environments blocked use and retained the items and inventory. The same Java 21 Paper JAR passed four equipment-state and four ammo PDC round trips on 1.21.4. Window capture and input came from the isolated in-game path with the focus guard enabled. The original Forge runtime and physical input were outside this verification.

#### CZ75 and QR-24 extended magazines

| Gun | Attachment IDs | Capacity by level | Empty feed / ready | Tactical feed / ready |
| --- | --- | --- | --- | --- |
| CZ75 | `tacz:light_extended_mag_1`, `tacz:light_extended_mag_2`, `tacz:light_extended_mag_3` | 19 / 23 / 27 | 35 / 43 ticks | 20 / 29 ticks |
| QR-24 | `tacz:extended_mag_1`, `tacz:extended_mag_2`, `tacz:extended_mag_3` | 40 / 52 / 72 | 40 / 55 ticks | 25 / 44 ticks |

The fixed pack admits `#tacz:light_extended_mag` on the CZ75 and `#tacz:extended_mag` on the QR-24. Each uses the official general server reload timing at all levels. The two families retain their own crafting recipes and full attachment IDs. QR-24 alone gets a 72-round upper bound on the existing unsigned magazine byte. The chamber, state format and other guns' bounds retain their current meanings. The CZ75 stays fixed in AUTO, and the QR-24 keeps its selected mode and repeated burst rules.

In Paper 26.4 survival and Fabric 26.4 single-player survival, all six attachment recipes and the 24 empty and tactical reload cases were verified. Level 3 restored at 27+1 and 72+1 with the same item ID, mode and attachment details. QR-24 fed 60+12 from two stacks and returned the 72 rounds in the same two stack sizes. The previous Fabric build handled 64+1, while its display and input were limited at 72+1 and the saved state was retained. Local visual pack and server definition omissions and restoration were tested separately. The same Java 21 Paper JAR passed 12 equipment and four ammo PDC round trips on Paper 1.21.4.

#### CZ75 and QR-24 first-person magazines

Both guns have four distinct magazine model branches. The CZ75 uses the light attachment family and the pack's `default_state_machine_v2`. The QR-24 uses the standard family and `qr_24_state_machine`. Each state machine uses `reload_empty` and `reload_tactical` at every stage. Fabric uses the selected local branch for both the primary and additional magazine, and the `additional_magazine` animation keys drive the temporary copy.

The Paper 26.4 and Fabric 26.4 single-player comparison covered 32 cases across the two guns, four magazine levels and two reload types. Cancellation, slot changes and normal or immediate post-feed disconnects cleared the old animation and preserved the saved attachment, mode and rounds. Level 3 restored at 27+1 and 72+1. Missing geometry or the whole local pack used the fallback display; removing both shared reload clips left the model in its idle pose with normal server feed in the tactical reload sample. The updated Paper JAR matches the existing Java 21/1.21.4 PDC-tested artifact byte for byte. Input and capture used the guarded, hidden in-game test path. The original Forge runtime and physical input were outside this comparison. Unloading and other refits remain open.

### HCAR and SPR-15 HB base equipment

| Gun | Recipe | Ammo / capacity | Modes | Empty / tactical feed and ready |
| --- | --- | --- | --- | --- |
| HCAR | 130 iron, 18 gold, four diamonds, six blaze rods and four quartz | `tacz:30_06` / 20 | AUTO → BURST | 59/72 · 42/59 ticks |
| SPR-15 HB | 72 iron, eight gold, two diamonds and five blaze rods | `tacz:556x45` / 15 | SEMI → BURST | 40/50 · 24/35 ticks |

Both recipes produce one empty weapon without separately granting a part. The fixed pack's `xmag_reload_logic` applies the base reload timings above. HCAR uses an AUTO rate of 350 game rounds per minute. Its BURST has one shot per repeated group, with a 125 ms minimum between group starts represented by three game ticks. SPR-15 HB's SEMI adjustment gives 300 game rounds per minute, or four ticks. Its BURST has two shots at 850 game rounds per minute, with a 500 ms minimum between group starts. Releasing the input stops new groups. The existing approval path finishes any already accepted group.

Paper 26.4 non-operator survival and Fabric 26.4 single-player survival verified both weapons and ammo recipes. Iron for HCAR was consumed from three stacks as 64+64+2. The .30-06 recipe produced 32 per craft with a stack limit of 36. The 5.56 recipe produced 45 per craft with a stack limit of 60 and fed the existing SCAR-L. Empty and tactical reloads, cancellation, slot changes and normal re-entry preserved item IDs, mode and ammo. In the 7542e31 Fabric baseline, the first request used the saved server mode, with mode labels and held repeat unavailable for the two new IDs. Local display and authoritative pack absence were tested independently and the saved inventory survived restoration. The same Java 21 Paper JAR passed four weapon-state and four ammo-stack PDC round trips on Paper 1.21.4.

The base equipment pass covered standard reload and modes. The extended magazine pass is below. Unloading, other refits and official mode-dependent damage or projectile adjustments remain open.

### HCAR and SPR-15 HB standard extended magazines

Both guns allow the three existing `tacz:extended_mag_1/2/3` attachments through the official `#tacz:extended_mag` tag. HCAR holds 30/40/50 and SPR-15 HB holds 20/25/30 with the respective attachments.

| Gun / tier | Empty feed and ready | Tactical feed and ready |
| --- | --- | --- |
| HCAR 1 | 62/75 ticks | 44/61 ticks |
| HCAR 2 | 64/78 ticks | 48/65 ticks |
| HCAR 3 | 70/70 ticks | 56/72 ticks |
| SPR-15 HB 1 | 43/52 ticks | 27/40 ticks |
| SPR-15 HB 2 | 44/53 ticks | 32/46 ticks |
| SPR-15 HB 3 | 46/67 ticks | 40/55 ticks |

HCAR tier 3 empty reload reads the original 3.47 s feed and 3.15 s completion values. The fixed Lua checks feed first. It remains in `EMPTY_RELOAD_FEEDING` through 3.469 s. At 3.47 s it settles ammo and goes straight to `NOT_RELOADING`. The Forge caller invokes the script before recording the new state and timestamp. An isolated replay of the unchanged Lua verified one settlement at this boundary. The port represents it as an atomic feed and completion at tick 70. Forge gameplay was outside the comparison.

Paper 26.4 non-operator survival and Fabric 26.4 single-player survival covered 24 extended reload cases. Survival workbench crafting, tier exchange, cancellation, slot switching, transient-state cleanup and saved attachment metadata were checked, including final 50+1 and 30+1. The HCAR fed and returned all 50 magazine rounds as stacks of 36 and 14, preserving the chamber on exchange. The preceding Fabric build handled the new equipped ammo snapshots, bursts and normal reloads through the unchanged messages. It displays loaded rounds and chamber state without the separate magazine capacity label for these two guns. The same Java 21 Paper JAR passed 12 equipment and four ammo PDC round trips on 1.21.4. The first-person magazine and clip pass is below. Unloading and other refits remain open. Inputs were injected by the hidden test clients' internal game harness.

#### HCAR and SPR-15 HB first-person magazines

Each gun has four model branches and a different empty and tactical clip at every tier. The port selects the matching local branch and the pack's base or tier-specific clip. HCAR has no additional magazine node. SPR-15 HB shows the extra magazine in its tactical clips at tiers 0 through 2. Its four empty clips and tier-3 tactical clip hide the extra magazine.

The fixed HCAR Lua selects `reload_empty_xmag_3` with `PLAY_ONCE_STOP`. Its last authored model key is at 4.4833 s. The Forge finish event does not stop that first-person track. The server settles at 3.47 s upstream and at tick 70 in the port. With the gun still equipped and no interrupting input, the clip continues after the HUD receives the settled ammo and reload completion. This was checked against the upstream state machine and runner, and observed in the guarded port clients. The Forge runtime was not used for a visual comparison.

Paper 26.4 and Fabric 26.4 single-player covered all 32 combinations. ADS, bursts, cancellation before and after feed, slot changes and regular or immediate post-feed re-entry were checked. The same attachments and modes restored with 50+1 and 30+1, with no resumed animation. Missing models or a missing local pack use the existing fallback display. Removing the dedicated tier-3 tactical clip falls back to the base tactical clip with the selected model branch and normal feed. Internal game input and capture were used. The Paper JAR matches the previously verified Java 21/1.21.4 PDC artifact. Unloading and other refits remain open.

### MK18 base crafting and stock

The MK18 recipe uses 48 iron ingots, eight lapis lazuli and ten logs, with `tacz:stock_militech_b5` stored in the result's stock slot. The virtual `tacz:oem_stock_tactical` does not grant a separate part. When Fabric loads the B5 from the local pack, it mounts the part at `stock_pos` and hides the built-in stock branch. If the B5 model is unavailable, the gun can display its built-in stock. A missing local display pack uses the existing item fallback.

The base magazine holds 30 game rounds with the chamber counted separately. The fixed `xmag_reload_logic` level-0 feed and finish are 38/44 ticks when empty and 28/38 ticks with a chambered round. Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival verified crafting the MK18 and its 5.56, AUTO hold and release, one SEMI shot, cancellation before and after feed, slot changes and restoration of the original ID, stock, SEMI and 30+1. M4A1, URGI and HK416D also loaded from the same 5.56 inventory. HK416D retained its existing stock display. The same Java 21 Paper JAR round-tripped both MK18 modes, the B5 and 5.56 inventory items through PDC on 1.21.4. With the previous Fabric build and current Paper, one shot was approved in saved SEMI and the B5 marker persisted. That client lacks MK18 mode switching and the B5 display. Both environments verified reloading without the local display pack, retaining the saved state without the authoritative server pack, and resuming after pack restoration. Runtime tests used isolated in-game input. Physical controls and fixed Forge gameplay remain unverified. The MK18 standard extended magazines are assessed separately below.

#### Standalone Militech B5 crafting and MK18 refit

The official `tacz:stock_militech_b5` recipe takes 16 iron ingots and five leather for one part, with a stack limit of one. The existing attachment workbench reads the recipe from the fixed pack. The refit menu accepts the verified part on the MK18. An MK18 with only the factory attachment ID returns one standard B5 on its first removal. Installing a physical part stores the entire item, including its name, lore and tags. Replacing it with another B5 returns the installed part to the source slot. An empty slot displays the virtual tactical stock.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each formed two B5 parts through the workbench. Both verified factory removal, replacement and removal of named parts, swapping in a full inventory, refusal to detach into a full inventory, missing materials, repeated craft and refit requests, ordinary bricks and incompatible parts and guns. Reconnecting or reopening restored the same MK18 ID, SEMI, 30+1 and the B5 part with its metadata. Both also checked removal and refitting of the existing M4A1 and HK416D stocks. The same Java 21 Paper JAR round-tripped the standard and named B5 through 1.21.4 PDC. Removing only the B5 geometry in both environments showed the virtual stock and kept the B5 slot icon and item exchange available. Without the authoritative pack, refitting was blocked and item state was retained. After pack restoration, refitting worked in current Fabric singleplayer and on current Paper with the previous Fabric client. The previous client displayed the existing B5 3D model and used the vanilla brick icon. These checks used isolated in-game input and capture. Other refits, including extended magazines, are outside this pass.

#### MK18 standard extended magazines

The fixed pack allows `tacz:extended_mag_1/2/3` through `#tacz:extended_mag`. The MK18 magazine limit changes from 30 to 40/50/60, with the chamber counted separately. All three extension levels share the official `xmag_reload_logic` timings of 46/54 ticks for empty feed/finish and 30/46 ticks for tactical feed/finish. The existing 5.56 stack limit is 60. Light extended magazines are rejected on the MK18.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival crafted all three standard parts. Both tested 12 empty and tactical reload combinations in total, 1→2→3→1 replacement, returning all 60 magazine rounds while retaining the chamber and unrelated ammo, pre-feed and post-feed cancellation and slot changes, shortages, repeated requests and incompatible parts. Reconnecting and reopening restored the same MK18 ID, SEMI, 60+1 and the names, lore and tags of the installed B5 and magazine. URGI and M4A1 shared the 5.56 inventory, and HK416D rejected the B5. The same Java 21 Paper JAR round-tripped stock and magazine metadata for the three levels and both modes on Paper 1.21.4. Reloading worked without the local display pack. Removing the authoritative pack blocked use and preserved the item. Current singleplayer and the previous Fabric client with current Paper reloaded to 60+1 after pack restoration. The previous client shows the round and chamber counts without the MK18 capacity denominator. In one Paper reconnect without the display pack, re-equipping restored the saved SEMI label. This pass covers the existing game UI, server settlement and persistence. First-person meshes and reload clips are assessed below. Other attachments remain open.

#### MK18 first-person magazines and reload animations

The fixed local model defines `mag_standard` and `mag_extended_1/2/3`. The tier-two geometry is on its child bones. The MK18 state machine uses `reload_empty` and `reload_tactical` for the standard magazine. All three extended tiers share `reload_empty_xmag` and `reload_tactical_xmag`. The original `additional_magazine` scale shows the spare early in the standard empty clip, keeps it visible in the standard tactical and extended empty clips, and hides it during the extended tactical clip. Fabric now uses the existing magazine rig for these branches and clips, alongside the B5 mounting point, the virtual tactical stock, and the existing iron-sight view.

Paper 26.4 and Fabric 26.4 singleplayer each verified all eight tier and reload combinations using in-game input hooks and hidden-client captures. Both checked early and late cancellation and slot changes, ADS, the B5 and virtual stock, plus normal exit and immediate exit on the tier-three tactical feed at tick 30. Reconnecting or reopening restored 60+1, the same ID, SEMI and the same B5 and magazine metadata. The previous reload did not resume. Removing only the MK18 model kept the icon and existing held-item fallback. Removing only the shared extended tactical clip kept the tier-three model and used the standard tactical clip. With no local pack, the existing fallback and server-approved reload still worked. Three entries per environment with the MK18 already selected showed SEMI before any slot switch. The previous single missing-label observation did not recur. The Paper JAR SHA-256 matches the previously tested Java 21 Paper 1.21.4 PDC artifact. Physical input and fixed Forge gameplay were outside this pass.

### AI AWP and M700 base crafting and manual cycle

| Game item | Recipe for one gun | Ammo | Empty feed/end | Tactical feed/end | Cycle feed/end |
| --- | --- | --- | --- | --- | --- |
| AI AWP | 200 iron ingots, 50 gold ingots, 10 diamonds, five blaze rods | `tacz:338` | 57 / 65 ticks | 41 / 45 ticks | 18 / 18 ticks |
| M700 | 45 iron ingots, four gold ingots, one diamond | `tacz:30_06` | 57 / 69 ticks | 35 / 45 ticks | 15 / 15 ticks |

Both fixed definitions use SEMI and a standard magazine limit of five. The recipe embeds `tacz:scope_contender` after validating the factory attachment. Fabric uses the existing Contender renderer, which reads the locally installed 4.25× optic and 36° model FOV. The renderer shows the ring and sight lines with the existing Contender composition. Upstream stencil and complete lens composition were outside this pass.

A Paper 26.4 non-operator and a Fabric 26.4 singleplayer survival player each crafted the two guns and their ammo, tested empty and tactical reloads and verified a separate cycle after a single shot. A cycle transfers an already loaded round and leaves reserve unchanged. The tests checked insufficient materials, a full inventory that could not free a destination, duplicate and stale requests, cancellation and slot changes, and disconnect before and immediately after reload feed. Rejoining restored the same ID, ammo and Contender. The optional first-person cycle cue carries a full pack ID. The `815aadf` Fabric client on current Paper approved a shot and a cycle on each gun and used the existing ammo snapshots without the new cycle animation. Missing local packs fell back to the existing item view. Missing authoritative packs blocked use and preserved the two items until the packs were restored. The same Java 21 Paper JAR passed PDC on 1.21.4. The tests used isolated game input and server console setup. Physical controls, the fixed Forge runtime and spectator animations were outside the check. Extended magazines, additional refits and separate ammo unload are open.

## AI AWP and M700 sniper extended magazines

The fixed pack allows `#tacz:sniper_extended_mag` for `tacz:ai_awp` and `tacz:m700`. Both keep the factory Contender and use the original server reload values at each tier. The game separates chambered ammunition from the magazine capacity.

| Official part ID | Workbench ingredients | AI AWP capacity | M700 capacity |
| --- | --- | ---: | ---: |
| `tacz:sniper_extended_mag_1` | 18 iron, six gold | 6 | 6 |
| `tacz:sniper_extended_mag_2` | 26 iron, 12 gold, 12 lapis | 7 | 8 |
| `tacz:sniper_extended_mag_3` | 36 iron, 16 gold, eight quartz, five diamonds | 8 | 10 |

At 20 ticks per second, AI AWP feeds/finishes at 57/65 ticks empty and 41/45 tactical. M700 uses 57/69 empty and 35/45 tactical. Refit accepts the compatible official sniper part IDs on these two guns. The existing exchange returns the magazine contents and the actual part while retaining the chamber, weapon ID, mode, and scope. The local pack provides a separate icon for each part. First-person magazine models and clips are covered below. Other refits and manual unloading remain open.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each crafted the three parts and used the corresponding crafted ammunition. All 24 empty and tactical cases reached the approved feed. Both environments tested 1→2→3→1 exchange, ammo return and chamber preservation, manual cycling without reserve consumption, insufficient materials and space, stale or repeated requests, and rejection of general and light parts. Cancellation and slot changes before feed kept the reserves, and after feed kept the transfer. Reconnecting restored the same gun ID, mode, Contender, and named part at 8+1 or 10+1. Paper 1.21.4 loaded the same Java 21 plugin JAR and passed 12 PDC rows covering the sniper, general and light profiles. Game input and 960×600 captures used guarded, hidden test clients. Physical input and upstream Forge gameplay were unmeasured.

With the local display pack absent, both environments kept their fallback display and accepted a shot, manual cycling and a reload. Removing the server or world rules pack blocked both guns’ inputs and preserved the saved state. Restoring the pack made the items usable again. The older `815aadf` Fabric client also shot, cycled and reloaded on the new Paper server, including a stored M700 with tier 3. In both environments, MK18 and MP7A1 rejected the sniper part and reloaded with their own general and light parts respectively. M107 and Kar98 each approved a representative shot.

### AI AWP and M700 first-person magazine models and reload clips

Each local model has a base `mag_standard` branch and extended branches `mag_extended_1/2/3`. The AI AWP uses the parent `magzine` and the extended mesh children `mag`, `mag2` and `mag3`. The M700 uses `magazine` with `mag_default` for the base mesh and `mag2`, `mag3`, `mag4` and their children for the extended meshes. Neither model nor the two reload clips use a separate `additional_magazine`.

The AI AWP selects its clips in `ai_awp_state_machine`. The M700 delegates from `manual_action_state_machine` to `default_state_machine_v2`. Both use `reload_empty` when the chamber and magazine are empty and `reload_tactical` when either holds ammunition, regardless of tier. The local clip lengths are 3.7167 seconds empty and 3 seconds tactical on the AI AWP, and 3.7 and 2.6 seconds on the M700. Existing server rules govern feeding, cycling and attachments. First-person extended branches require one of the official sniper part IDs on one of the two matching gun IDs.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each verified 16 combinations: two guns, four magazine states, and empty and tactical reloads. The measured frames selected the expected magazine branch and shared clip, then returned to the idle pose. Both environments kept the Contender reticle and manual-cycle clip, and restored the same weapon IDs, parts and 8+1 or 10+1 after both a normal exit and an exit immediately after feeding. Canceling and changing slots before feed transferred no rounds. After feed, those actions kept the completed transfer and cleared the old animation.

Removing only the two held models kept the item icons and switched the hands to the existing fallback. Removing only the shared tactical clip kept the local model and selected magazine branch in the static pose while the server completed the reload.

Without the local pack, both models and their icons fell back while reloads and saved parts remained available. Restoring the pack restored the original model, icon and clip. The Paper JAR matched the previous Java 21 Paper 1.21.4 PDC-tested SHA-256. Hidden test clients supplied game-internal input and captured the frames. Physical input and an upstream Forge gameplay comparison remain unmeasured.

The MK18 standard extended magazine reload, MP7A1 light magazine reload, M107 reload and Kar98 manual cycle also passed representative checks in both environments.

### Golden Desert Eagle and P320 base crafting and reloads

Each uses its own fixed official model, icon and full ID. Both use SEMI. The table lists magazine capacity separately from the chamber.

| Gun ID | Gun recipe ingredients | Ammo · base magazine | Empty feed/finish | Tactical feed/finish |
| --- | --- | --- | --- | --- |
| `tacz:deagle_golden` | 1 diamond, 32 gold ingots, 16 iron ingots, 1 blaze rod | `tacz:357mag` · 9 | 34/40 ticks | 24/33 ticks |
| `tacz:p320` | 4 gold ingots, 28 iron ingots, 2 lapis lazuli | `tacz:45acp` · 12 | 40/50 ticks | 24/40 ticks |

The Golden Desert Eagle uses the base stage of `xmag_reload_logic` and the P320 uses its standard magazine reload definition. The baseline JAR used the generic empty 33/38 and tactical 21/30 tick timings on both. The corrected profiles keep the existing ammo, capacity, gun IDs and saved rules. The ordinary Desert Eagle uses `tacz:deagle`, `tacz:50ae` and a seven-round base magazine.

A non-operator in Paper 26.4 survival and a player in Fabric 26.4 singleplayer survival crafted both items and their ammunition using the official recipes. The checks covered material consumption, insufficient materials and inventory space, replayed requests, workbench previews, inventory and first-person aiming. The corrected JAR verified both reload types and one approved shot per tap or held press. Cancellation before and after feed and slot changes were checked against loaded ammunition and reserves.

The same crafted items restored at 9+1 and 12+1 with their IDs and reserves on reconnect or world re-entry. Rhino 357 used the same crafted .357 supply as the Golden Desert Eagle, M1911 used the P320’s .45 ACP supply, and the ordinary Desert Eagle fed from its separate .50 AE stack. The current client kept basic display and reloads without its local pack. Removing the server rules pack blocked both items without changing storage, and reinstalling the pack restored use. The `79ebb86` Fabric client also fired and reloaded both items on the corrected Paper server. The same Java 21 JAR passed four weapon and four ammo PDC round trips on Paper 1.21.4. Input and captures came from the guarded game-internal test path. Physical input and upstream Forge gameplay were unmeasured. Other refits remain open.

### Golden Desert Eagle and P320 light extended magazines

Both guns accept the three official `tacz:light_extended_mag_1/2/3` parts through `#tacz:light_extended_mag`. The existing recipes yield one part. Stage 1 requires eight iron ingots, stage 2 requires twelve iron ingots and eight lapis lazuli, and stage 3 requires sixteen iron ingots, eight lapis lazuli and four quartz. The magazine limit excludes the chamber.

| Gun ID | Base / stages 1?3 | Empty feed/finish, stages 1?3 | Tactical feed/finish, stages 1?3 |
| --- | --- | --- | --- |
| `tacz:deagle_golden` | 9 / 12 · 15 · 17 | 39/47 ticks | 31/39 ticks |
| `tacz:p320` | 12 / 14 · 16 · 18 | 40/50 ticks | 24/40 ticks |

Each Golden Desert Eagle extension stage specifies the same values in `xmag_reload_logic`. The P320 keeps its standard reload values across all stages. Both use the existing light-part transactions and save the returned component?s own metadata. This stage also covers first-person magazine selection and reload clips.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each crafted the three parts and verified stages 1 → 2 → 3 → 1, removal, ammo return, and preservation of the chamber and the other ammo types. Both environments completed 24 extended reload combinations and eight base controls in total. Cancellation and slot changes before and after feed, clean reconnects and disconnects immediately after feed preserved the same gun IDs and tagged parts, with 17+1 and 18+1 restored at stage 3. The same Java 21 Paper JAR passed all six new item and ammo PDC combinations on Paper 1.21.4. The counts of listed guns and guns verified in both environments are unchanged.

Without the client display pack, the basic display, loaded state and transactions remained available. Without the server rules pack, the game refused new actions and kept the stored quantities and parts. Reinstalling the server pack restored both items. The ordinary Desert Eagle still required its separate .50 AE, while Rhino 357 and M1911 used the shared .357 Magnum and .45 ACP inventory respectively. MP7A1 light-magazine reloads also passed.

The older `79ebb86` Fabric client also passed an approved single shot and tactical reload at stage 3 for each gun on the updated Paper server. The guarded internal game path supplied the inputs and captured the frames. Physical input and upstream Forge gameplay were not measured.

#### First-person magazine models and reload clips

| Gun ID | Basic clip selection | Extended clip selection | Additional magazine |
| --- | --- | --- | --- |
| `tacz:deagle_golden` | `reload_empty` / `reload_tactical` | `reload_empty_xmag` / `reload_tactical_xmag` for stages 1–3 | The four clips hide it with scale keys. |
| `tacz:p320` | `reload_empty` / `reload_tactical` | The same clips at every stage | The empty clip animates it out of view without a scale key. The tactical clip hides it with a scale key. |

The Fabric rig selects `mag_standard` or `mag_extended_1/2/3` from the installed pack using the full weapon and light-magazine IDs. The Golden Desert Eagle uses its own model and animation definitions. The regular Desert Eagle retains its existing rendering path. The reload clips render independently of the existing server feed, completion and storage timings.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each covered both guns at all four stages in empty and tactical reloads. The 32 cases checked the selected branch, clip, additional magazine and return to idle. The checks covered cancellation before and after feed, changing slots, normal exit and exit immediately after feed. Both environments restored the same gun IDs and parts at 17+1 and 18+1. The Paper JAR has the same SHA-256 as the existing Java 21 Paper 1.21.4 PDC verification.

With model files missing, both guns used the basic visual fallback and kept their icons. With the local pack absent, both lost the pack icon and model while reloads and saved state still worked. When only the tactical clip was missing, the Golden Desert Eagle used its base tactical clip and the P320 used the idle pose. Restoring the local pack restored both stage-3 poses and clips. The ordinary Desert Eagle, MP7A1 light magazine and MK18 standard extended magazine passed representative reload checks.

### M107 sniper extended magazines

The existing M107 accepts sniper magazines 1–3 with capacities of 12, 14 and 20. Both survival environments covered two reload types at each of the four capacities. An empty reload consumes up to the magazine limit and moves one round into the chamber. A subsequent tactical reload tops up the magazine and keeps that chambered round. Refitting returns the magazine rounds and preserves the chamber, optic and original parts.

In-game .50 BMG was tracked through each measured reload and exchange. At tier three, a reconnect before feed kept the gun empty. A reconnect after feed kept 19 rounds in the magazine and one chambered. Folder and ZIP model checks used the base clips for levels 0–1 and the `_xmag` clips for levels 2–3. Java 21 Paper 1.21.4 round-tripped all four capacities with the same plugin JAR.

### HM50B and M95 base crafting, Contender and manual cycling

The fixed pack definitions use `manual_action`, SEMI and the same `tacz:50bmg` inventory item as M107. Both crafting recipes install `tacz:scope_contender`. The port uses the existing factory scope and manual-magazine paths. The local first-person rig shows the standard magazine and loads the pack's `reload_empty`, `reload_tactical` and `bolt` clips.

| Gun | Official crafting materials | Base magazine | Empty feed / ready | Tactical feed / ready | Manual cycle |
| --- | --- | ---: | --- | --- | --- |
| HM50B | 350 iron ingots, 60 gold ingots, 16 diamonds, 3 netherite ingots, 5 blaze rods | 10 | 98 / 111 ticks | 64 / 91 ticks | 24 ticks |
| M95 | 300 iron ingots, 60 gold ingots, 15 diamonds, 3 netherite ingots, 5 blaze rods | 5 | 99 / 105 ticks | 56 / 82 ticks | 29 ticks |

Paper 26.4 non-operator and Fabric 26.4 singleplayer survival both crafted the two guns and `tacz:50bmg` (24 per craft, stack limit 30). HM50B rejected 349 iron ingots and accepted 350 supplied across seven stacks. When the inventory was full, the gun occupied a slot freed by ingredient consumption. A separate .45 ACP recipe with surplus ingredients rejected crafting when it would free no slot. Stale and duplicate crafting requests preserved the inventory.

Both environments confirmed local model and Contender aim, empty and tactical reloads, one approved shot during held SEMI input, and cycling without consuming reserve ammunition. Reload and cycle disconnect samples preserved only settled ammo. Reload cancellation and switching slots were checked before feed, and cancellation was checked after feed. Normal reconnect or world reopen restored the same IDs, scopes and 10+1 / 5+1 with no resumed animation. The identical Java 21 plugin JAR passed ten weapon state round trips and the shared .50 BMG item check on Paper 1.21.4.

Without the local display pack, both environments used fallback visuals and still approved a shot and a cycle for each gun. Removing the authoritative pack blocked use and preserved the saved items and reserve stacks. Restoring the pack restored use. The archived `79ebb86` Fabric client also completed one shot and one manual cycle per ID on the current Paper server. M107 used the shared .50 BMG stock. Existing AI AWP and M700 sniper magazines and the MP7A1 light magazine passed representative checks.

The runtime checks used an isolated in-game input harness and hidden frame capture. The original was checked against the fixed pack and Forge source. Physical input and a new Forge runtime capture were unmeasured.

### HM50B and M95 sniper magazines and first-person reloads

The fixed pack allows `#tacz:sniper_extended_mag` on both guns. The three full IDs, `tacz:sniper_extended_mag_1/2/3`, use the existing workbench and refit path also used by AI AWP and M700.

| Gun | Base / levels 1–3 | Empty feed / ready | Tactical feed / ready | Local clip duration empty / tactical |
| --- | --- | --- | --- | --- |
| HM50B | 10 / 12 / 15 / 18 | 98 / 111 ticks | 64 / 91 ticks | 5.7 / 4.7333 s |
| M95 | 5 / 6 / 8 / 10 | 99 / 105 ticks | 56 / 82 ticks | 5.6 / 4.5 s |

The base and three extended capacities share their gun's server timings. The local state machines select `reload_empty` or `reload_tactical` for every level, and the renderer selects `mag_standard` or `mag_extended_1/2/3`, including the child meshes on M95. Neither local model has an `additional_magazine` bone. The clip lengths do not determine server feed or completion. Additional refit types, attachment stat modifiers, and separate ammo unloading remain outside this check.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival covered 32 cases across both guns, four magazine levels and two reload modes. Each case paired feed and reserve counts with the visible branch, selected clip and return to idle. Both environments crafted the three sniper parts and made the 1→2→3→1 exchange. The 3→1 exchange returned all 18 or 10 rounds while keeping the chambered round. They also checked detachment, insufficient materials and space, stale and repeated requests, and rejection of standard and light extended magazines. The identical Java 21 plugin JAR passed 12 PDC round trips on Paper 1.21.4 across these guns and the existing AI AWP and M700.

Both environments confirmed Contender aim and that manual cycling used the loaded magazine without spending reserve ammo. Reload cancellation, switching slots, and disconnecting before or just after feed preserved the appropriate ammo state. Normal reconnect or world reopen restored the same IDs, named parts with their lore and tags, and 18+1 / 10+1. Previous reload animations returned to idle.

Both environments retained the icon with the gun model missing, used the level-3 branch with an idle pose when the tactical clip was missing, and used fallback visuals when the local pack was absent. Feed and storage worked through these visual fallbacks. Removing the authoritative pack blocked use and preserved the saved items. Restoring the pack recovered the local model and reload clip. The archived `79ebb86` Fabric build fired, cycled and reloaded both guns on current Paper. AI AWP and M700 passed representative cycle checks with their existing sniper parts. M107 reloaded from the shared .50 BMG inventory.

### MRAD base crafting and manual cycling

The fixed `tacz:mrad` recipe produces one gun from 210 iron ingots, 55 gold ingots, 10 diamonds and 6 blaze rods. It supplies no attachment. The official data defines SEMI, a 10-round base magazine and `tacz:338`, shared with the AI AWP. The .338 recipe produces 18 per craft and each stack holds up to 30. At 20 ticks per second, empty reload feeds at tick 85 and finishes at 96, tactical reload feeds at 65 and finishes at 84, and the manual cycle completes at tick 21.

The local model provides a `mag_standard` branch and uses `reload_empty`, `reload_tactical` and `bolt`. The renderer selects the standard branch. The official compatibility list has no extended-magazine tag, so the port leaves the three extra geometry branches inactive. MRAD has no factory Contender. Its base optic position uses the pack’s iron-sight view. Ammunition removal and other refits remain open.

Server-side test commands exercised the actual workbench on Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival. Both accepted the iron spread over five slots and rejected the 209-ingot and replayed requests. Using crafted .338, both servers went from 0+0 to 9+1 with eight reserve rounds. Firing and replaying the same request left 9+0. The manual cycle used one magazine round and preserved all eight reserve rounds. Cancelling the tactical reload after feed left 10+1 and six in reserve. Paper reconnect and the Fabric world reopen kept the same item ID, SEMI and those counts. The reopen samples used no local display pack. The Paper reconnect used an older Fabric client; its visuals were not measured.

Both environments kept 9+1 with six in reserve after closing before feed, and 10+1 with five in reserve after closing just after feed. The integrated server kept the saved MRAD item when the authoritative pack was absent. Restoring the pack recovered the same ID, mode, chamber and reserve.

The same Java 21 Paper JAR passed serialized-item recovery on Paper 26.4 and 1.21.4 for five ammo states and the .338 stack, including a server restart and a catalog-absence and recovery check. The Fabric display loader read the fixed model and clips for MRAD and the previous four manual-magazine guns. The guarded test clients launched with the game’s startup options. Physical input, original Forge gameplay, and first-person frames are unverified.

The initial MRAD workbench sample produced the gun, but the fixture expected 30 reserve rounds from one .338 craft. The fixed recipe produces 18 and the stack limit is 30. Corrected samples started with the already crafted 18, counted eight after an empty reload and six after a tactical reload, then observed five in reserve after the separate feed-and-close sample. The later renderer audit also loaded the MRAD base branch, empty and tactical reloads, the 1.05-second cycle clip and its iron-sight transform at aim progress 0, 0.5 and 1. First-person frames are still unverified.

### UZI and TEC-9 base equipment

Both use the official `tacz:9mm` reserve, a 20-round open-bolt magazine and a single AUTO mode. The workbench gives the gun alone. The UZI’s unfolded OEM stock lives in the local model. TEC-9 uses the base stock mesh.

| Gun | Recipe | Empty feed / ready | Tactical feed / ready | Earliest repeated request |
| --- | --- | --- | --- | --- |
| UZI | 32 iron ingots | 40 / 57 ticks | 24 / 36 ticks | 2 ticks |
| TEC-9 | 20 iron ingots and 2 lapis lazuli | 39 / 53 ticks | 26 / 39 ticks | 1 tick |

The UZI uses the ordinary reload data. TEC-9 uses level 0 of `tacz:xmag_reload_logic`. Server-side tests on Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival crafted both guns and one 50-round 9mm result. Both checked missing ingredients, replayed and stale tokens, empty and tactical reloads, fixed AUTO, a duplicate shot request, stopping repeat requests, slot changes, and reload cancellation before and after feed. Sharing the same reserve left both guns at 20 rounds with no additional chambered round, and six rounds in reserve. The identical 1.21.4-compatible Paper JAR independently recovered eight item states and verified the 50-round 9mm stack against both guns, Glock, CZ75 and MP5A5.

Both environments recovered the same items, AUTO and 20 rounds each with six in reserve after reconnecting. With the authoritative pack removed, both environments kept the item data and could no longer resolve the two gun definitions. Restoring the fixed pack recovered both items. The older Fabric client connected without a local display pack, and Paper read both saved items. The legacy client’s input and display are unverified.

The base Fabric audit loaded the base magazine branches and both official reload clips, sampled the spare-magazine keys and the empty-bolt poses, and exercised the production iron-sight transform with the original assets. Physical input, first-person frames and other refits remain open.

### UZI and TEC-9 light extended magazines

Both guns accept the three official `tacz:light_extended_mag_1` through `tacz:light_extended_mag_3` items. The previous light magazine recipes remain available on the attachment workbench. Open-bolt AUTO continues to count only the rounds in the magazine. The HUD reads the capacity written to the item and uses 20 for older base items.

| Gun | Capacity at levels 0/1/2/3 | Empty feed / ready at each level | Tactical feed / ready at each level |
| --- | --- | --- | --- |
| UZI | 20 / 32 / 40 / 50 | All levels 40 / 57 ticks | All levels 24 / 36 ticks |
| TEC-9 | 20 / 30 / 40 / 50 | 39 / 53, 43 / 56, 48 / 62, 53 / 66 ticks | 26 / 39, 30 / 44, 33 / 48, 38 / 53 ticks |

Both models provide `mag_standard` and three `mag_extended_*` mesh groups. The UZI uses the base empty and tactical clips across all stages. TEC-9 uses the base clips for level 0 and `reload_empty_xmag_1` through `_3` and the matching tactical clips for the extensions. The Fabric model loader and animation sampler verified 16 model/clip combinations, spare-magazine keyframes and both iron-sight transforms using the installed local pack. The comparison of first-person pixels and physical input remain open.

The same final Fabric JAR completed 16 reload cases on Paper 26.4 non-operator survival and 16 in Fabric 26.4 singleplayer survival. Both environments crafted the light magazines, performed 1→2→3→1 exchanges and detachment, and checked full ammunition returns, stored part metadata, full inventory, replayed requests and rejected standard magazines. After eight approved shots from 150 crafted rounds, both guns held 50 rounds with an empty chamber, and shared reserve was 42. The TEC-9 was the disconnect sample in both environments. A pre-feed disconnect preserved 49 rounds and reserve 42. After feeding and before reload completion, disconnecting preserved 50 rounds and reserve 41. Both servers preserved the items when the authoritative pack was absent and recovered the same part and counts after restoring it. The identical Java 21 Paper JAR also round-tripped eight base states and twelve extended states on 1.21.4.

### M249, PKM and FN EVOLYS basic crafting and reloads

All three use an open bolt, a base capacity of 75 and fixed AUTO. The chamber stays at zero, and their official crafting results contain no separate attachments. The generic base limit remains 64. Only these three full IDs newly accept up to 75 in the existing state packet and storage format.

| Gun | Crafting ingredients | Game ammo / stack limit | Empty feed / ready | Tactical feed / ready |
| --- | --- | --- | --- | --- |
| M249 | Four diamonds, 16 gold ingots, 110 iron ingots, two blaze rods | `tacz:556x45` / 60 | 128 / 152 ticks | 94 / 118 ticks |
| PKM | 155 iron ingots, 32 gold ingots, five diamonds, seven blaze rods | `tacz:762x54` / 60 | 188 / 206 ticks | 156 / 180 ticks |
| FN EVOLYS | Six diamonds, 30 gold ingots, 145 iron ingots, five blaze rods | `tacz:308` / 48 | 120 / 134 ticks | 97 / 115 ticks |

Non-operator Paper 26.4 survival and Fabric 26.4 singleplayer survival crafted all three guns and their ammunition through the workbenches. Empty reloads consumed 75 from multiple stacks. Approved shots passed through 65 and 64, then tactical reloads restored 75 with no chambered round. One-short ingredients, full output inventory, stale and duplicate tokens, cancellation on either side of the feed, slot changes, and preservation of the other ammunition types were checked. Reconnect and world re-entry restored the same equipment IDs, 75 rounds, zero chamber and AUTO. With both the authority pack and local display pack removed, the server kept the items but could not resolve their definitions. Restoring the packs recovered the same gun and reserve data. The identical Java 21 Paper JAR round-tripped 0/64/65/75 states and the three ammunition stacks on 1.21.4.

Fabric automation loaded the three base models and empty/tactical clips, checked iron-sight transforms, and exercised the HUD text at 64/75, 65/75 and 75/75. In the basic-crafting audit, the client predating D-123 rejected 65 and above for these IDs and did not recognize their fixed AUTO mode. The Minecraft 26.4 mcuse target was unavailable, so the control checks used server-side test requests. Physical input, first-person frames and upstream gameplay remain unverified. PKM belt progression and alternate reload clips remain open. Standard extensions are covered below.

### M249, PKM and FN EVOLYS standard extended magazines

All three use the official `tacz:extended_mag_1`, `_2` and `_3` items in `#tacz:extended_mag`. The recipes use 16 iron and four gold for tier 1, 20 iron, eight gold and eight lapis for tier 2, and 32 iron, 12 gold and three diamonds for tier 3. The base capacity, zero chamber and fixed AUTO are unchanged. The ordinary server reload timings above apply at all four levels, including the PKM empty completion at 206 ticks.

| Gun | Base / tier 1 / tier 2 / tier 3 | Official first-person magazine |
| --- | --- | --- |
| M249 | 75 / 100 / 150 / 200 | Shared geometry |
| PKM | 75 / 100 / 150 / 200 | `mag_standard` and `mag_extended_1`–`_3` |
| FN EVOLYS | 75 / 100 / 125 / 150 | Shared geometry |

All four levels use the ordinary `reload_empty` and `reload_tactical` clips. Fabric automation checked the loaded models and clips, fallback to the PKM base mesh when the tier branch is unavailable, the missing local pack, iron-sight transforms, and HUD text. PKM Lua belt progression and the conditional alternate FN EVOLYS reloads remain outside this pass. First-person pixels and physical input were unverified.

Non-operator Paper 26.4 survival and Fabric 26.4 singleplayer survival completed 24 empty and tactical reload cases apiece, including the base tier. Server checks covered crafting, 1→2→3→1 and detachment, 129→128→127, feeding from several stacks, complete returns, installed-part name, lore and tag, cancellation on both sides of feed, and changing slots. A full inventory blocked bare detachment. A swap still returned the whole amount through inventory and world stacks, capped at 60, 60 and 48 for the three ammunition types.

The magazine count uses the same unsigned byte. The new 200/200/150 limits are specific to the three full IDs. The preceding Fabric client can decode their base counts through 75 and rejects 76 and above. The identical Java 21 Paper JAR tested each tier on 1.21.4, including 127/128, 150/200 and rejection of values above the equipped tier's capacity. In both 26.4 environments, disconnecting during the PKM tier-3 tactical reload saved 199 rounds before feed and 200 after it. Removing and restoring the packs preserved the recorded equipment IDs, parts and quantities.

### M1014 and M870 shotgun extensions

All four official hosts now accept the three existing shotgun extension parts. The M1014 holds 6, 8, 10 or 12 rounds in the tube, and the M870 holds 5, 6, 7 or 8. Each has a separate chamber. The M1014 retains the port's single-shell branch (D-065). The original two-shell branch remains outside this support. The M870 keeps its independent cycle, which moves one round from tube to chamber without consuming reserve.

Both survival environments verified base and all three extension levels in empty and tactical reloads. Refit returns the rounds in the tube, keeps the chambered round and restores the original part with its metadata. Folder and ZIP model checks use each tier's tube geometry and the same single-shell clips across tiers. Display evidence is CPU-based. Live GPU output and physical input remain unverified.

Both survival environments covered 16 combinations of equipment, tier and load condition. The port's empty chamber and first tube feed points are 20 and 43 ticks on M1014, and 27 and 48 on M870. The first tactical feed is at 17 and 13 ticks, respectively. Loose shells and the iron ammo box provide rounds one at a time. Cancellation and switching away before feed preserve the remaining stock. Separate shutdown cases on M870 covered both sides of the first tactical feed. Restoring the server pack made both retained items usable again. The same Java 21 Paper JAR round-tripped eight tier states with their chamber and saved parts in Paper 1.21.4.

### AUG, M16A1, Mk14, QBZ-95 and SKS Tactical standard magazines

These five guns complete the 29 official direct hosts for each standard extended magazine. AUG, M16A1, Mk14 and QBZ-95 share their base reload timing and clips across all three extensions. SKS Tactical uses the official script timing for the base magazine and each tier, and tier-specific extended reload clips. The separate chamber and original firing modes apply. The new QBZ-95 client receive limit is 75. Its previous client used the generic 64-round limit. Both survival environments covered 40 reload combinations and 30 exchanges or removals. Shutdowns on either side of feed and pack restoration on QBZ-95 tier 3 preserved 74 magazine rounds, one chambered round and 34 reserve rounds after feed.

| Gun | Base / 1 / 2 / 3 | Empty feed / finish | Tactical feed / finish |
| --- | --- | --- | --- |
| AUG | 30 / 35 / 40 / 50 | 53/60 | 29/45 |
| M16A1 | 20 / 30 / 40 / 50 | 44/53 | 27/37 |
| Mk14 | 10 / 15 / 18 / 20 | 40/48 | 31/42 |
| QBZ-95 | 30 / 33 / 36 / 75 | 45/53 | 26/43 |
| SKS Tactical | 10 / 15 / 20 / 25 | 44/57, 50/60, 51/63, 54/66 | 32/44, 36/48, 39/52, 49/60 |

Timing is in server ticks. CPU folder and ZIP checks cover the magazine geometry, clip and HUD. The AUG built-in optic returns when its physical scope is removed. M16A1 supports the mounted Retro 2X. These are model and server-inventory checks. GPU frames and physical inputs remain unverified.

### M4A1, HK416D and MK18 stock exchanges

M4A1, HK416D and MK18 each accept the three craftable stocks: M4SS, HK Slim Line and Militech B5. The first recovery of an ID-only factory stock returns one standard item. Swaps and later recovery retain the installed item, including its name, lore and tags. M4A1 retains its empty slot and virtual stock choices. An empty HK416D slot leaves the receiver visible, and MK18 returns to its virtual tactical stock. Both survival environments checked all nine pairs through the server refit path and reloaded each rifle with its third-stage magazine and a cross-mounted stock. Folder and ZIP stock geometry matched in CPU checks. Missing attachment assets use the base model. GPU first-person output remains unverified. Stock-specific numeric modifiers are outside current support.

### Three physical stocks on thirteen additional guns

AK-12, FN EVOLYS, G36K, M16A4, MCX Spear LT, Mk14, QBZ-191, QR-24, SCAR-H, SCAR-L, SCAR Mk20, SPR-15 HB and TEC-9 accept M4SS, HK Slim Line and Militech B5. These 39 direct pairs use an empty stock slot until a physical item is mounted. The default mesh does not yield a part. Both survival environments verified mounting, exchange, exact item recovery and the existing nine pairs through the game server. CPU checks covered both folder and ZIP resources, the stock_default branch, the matching adapter and base fallback when the attachment display is unavailable. GPU output remains unverified. Stock-specific numeric effects are outside current support.

AK-47, AK-74M, HCAR, HK G3, MP5A5, HM50B, RPK, SKS Tactical, SPAS-12, URGI and Vector add 33 official direct pairs. Paper 26.4 non-operator survival and Fabric 26.4 integrated survival each verified all 33 new and 48 existing mounts, exchanges and exact recoveries. Each environment reloaded one fitted sample per host through reconnect, a missing definition, and whole server pack removal and recovery. The older Fabric client reconnected to Paper. Forge specifies a factory-time virtual selection for nine guns. AK-74M and SPAS-12 list choices without a selected default. Removing a physical part in the port restores the seven selected model branches, the display-only CTR on HCAR or PSG on HM50B, or the base geometry on AK-74M and SPAS-12. The visual defaults create no stored or recoverable items. The three stocks now cover 27 official hosts each, for 81 direct pairs. Folder and ZIP CPU checks agreed on mounted geometry and missing-model fallbacks. GPU output and stat modifiers remain outside this verification.

### CTR stock direct refit

The CTR stock recipe yields one item from 18 iron ingots, four gold ingots and four leather. It uses the official stock slot and direct tag on 27 hosts. Paper 26.4 non-operator survival and Fabric 26.4 integrated survival each verified mounting, exchange and exact recovery across the 27 CTR pairs and the 81 existing stock pairs. The HCAR's virtual CTR is a display on an empty saved slot. Removing it yields nothing, while an installed item returns exactly one original with its name, lore and tags. After removal the default display returns. Folder and ZIP CPU checks found one identical CTR mesh in either state. If that shared model is missing, both states use the base gun geometry and any saved physical item remains intact. Reconnect, missing CTR data, whole server pack removal and restoration, and an older Fabric client on Paper were checked. The four stocks cover 108 direct pairs. Live GPU output and stat effects were not verified.

### Six more craftable stocks

AK-12, Carbon Bone C5, MOE, RipStock, SBA3 and Tactical AR (Magpul CTR) use the fixed pack's stock slot and direct rule on the same 27 hosts. AK-12 and SBA3 each use 14 iron ingots and five leather, MOE and RipStock each use 12 iron ingots and five leather, and Carbon Bone C5 uses 12 iron ingots and three leather. Tactical AR and the existing Heavy CTR each use 18 iron ingots, four gold ingots and four leather. Preview, token, output, icon and saved IDs stayed distinct across the three equal-material groups. Paper 26.4 non-operator survival and Fabric 26.4 integrated survival each verified mounting, exchange and exact recovery on 162 new and 108 existing pairs. The tests covered one stored sample per host, a missing Carbon Bone C5 definition, whole server pack removal and restoration, and an older Fabric client on Paper. The shared catalog separately rejected the correct recipe and 27 pairs for each missing definition. Folder and ZIP CPU checks compared models, adapters, icons and missing-model fallbacks. Factory parts and the HCAR's virtual CTR remain intact. Ten craftable stocks cover 270 direct pairs. The SPAS-12-specific parts, stat modifiers and live GPU output are outside this verification.

### Three vertical grips

Military, Ranger and Talon share 26 official direct hosts. Both survival environments verified 78 exchanges and exact recoveries each, plus 26 fitted samples each through reconnect and pack restoration. SCAR-H/L return to the virtual cover and M4A1/MK18 have no default selection. Folder and ZIP models and icons, and both-hand positions, were checked on the CPU. [Attachment recipes and verification coverage](ATTACHMENT-COVERAGE.md#military-ranger-and-talon-vertical-grips)

### Five additional grips

P-2, RK-0, RK-1 B25U, RK-6 and TD share the 26 official direct hosts of the existing vertical grips. Both survival environments verified 130 new and 78 existing combinations each through exchange, exact recovery and restoration. Folder and ZIP models and icons and both-hand positions were checked on the CPU. [Recipes and attachment verification coverage](ATTACHMENT-COVERAGE.md)

### Thirteen craftable grips

SI, Magpul AFG, Talon AFG1, SE-5 and TROY fit their 25 official direct hosts. Vector45 accepts the eight existing vertical grips and rejects the five new grips. The hidden CQR has no official recipe. Both survival environments verified 125 new and 208 existing combinations each through exchange, exact recovery and restoration. Folder and ZIP models, icons and both-hand positions were checked on the CPU. [Recipes and attachment verification coverage](ATTACHMENT-COVERAGE.md)

### Shotgun muzzle devices

Mastiff, Choke and the shotgun silencer fit AA-12, M1014, M1897, M870 and SPAS-12. Both survival environments verified replacement, exact recovery and persistence for 15 combinations each. M1897 starts with an empty muzzle slot and grants no virtual bayonet. Existing sound, flash and pellet accounting still apply. Attachment-specific effects are unsupported. CPU checks covered models, icons and muzzle anchors. [Official recipes and attachment coverage](ATTACHMENT-COVERAGE.md)

### Mirage, Ptilopsis and Wraith silencers

Both survival environments verified replacement, exact recovery and persistence for 42 Mirage, Ptilopsis and Wraith pairs each across their 14 official direct hosts. Compatibility excludes the Golden Desert Eagle and shotgun muzzles. Folder and ZIP models, icons and muzzle positions were checked on the CPU. Attachment-specific effects are unsupported. [Official recipes and coverage](ATTACHMENT-COVERAGE.md)

### Pioneer, Cthulhu, Cyclone D2, T-Rex and Trident

Both survival environments verified replacement, exact recovery and persistence for 185 new and 57 existing muzzle pairs each. The five parts fit the same 37 official direct hosts. Removing a physical MCX Spear LT muzzle restores the virtual Phantom S1 display and grants no item. Folder and ZIP models, icons and muzzle positions were checked on the CPU. Attachment-specific effects are unsupported. [Official recipes and coverage](ATTACHMENT-COVERAGE.md)

### Phantom S1, Ursus, Knight QD and SOCOM RC1

The four silencers share 39 direct hosts. The Golden Desert Eagle accepts only Phantom S1. Both survival environments verified 157 new pairs and 242 existing muzzle pairs each. Removing a physical Phantom S1 from the MCX Spear LT returns the original item and restores its virtual display. Folder and ZIP display was checked on the CPU. Silencer effects are unsupported. [Official recipes and coverage](ATTACHMENT-COVERAGE.md)

### Vulture and Timeless .50 Cal Brake

Vulture fits HM50B, M107 and M95. The Timeless .50 Cal Brake fits Timeless 50. Both survival environments verified four new and 399 existing muzzle pairs each. [Official muzzle and remaining recipe list](ATTACHMENT-COVERAGE.md)

Both survival environments verified eight new pairs for the 6H3 and M9 bayonets and the Golden Deagle long barrel, plus 403 existing pairs. All 411 direct pairs for the twenty craftable muzzle parts are supported. The virtual M1897 bayonet and M1866 built-in barrel issue no item. Folder and ZIP appearance was checked with CPU probes.

Both survival environments verified 109 direct combinations for the five craftable lasers. SCAR-H/L restore their virtual side covers, while M4A1 and MK18 retain the empty default. Folder and ZIP appearance was checked on the CPU. Beam, switching and stat effects are unsupported.

Each survival environment checked the existing 195 FMJ, HP and I refits and 26 new pairs for HE (18), Slug (7) and Overpressure Recoil (1). These parts share the extended-magazine slot. Exchange returns the original part and magazine rounds and preserves the chamber. All 104 workbench result IDs and counts and 2,552 craftable direct pairs match the fixed pack. Folder and ZIP CPU checks covered icons, the base magazine and HUD. Ammo-specific gameplay effects are unsupported.

### Dedicated physical SPAS-12 stocks

The SPAS-12 heavy stock recipe uses 18 iron ingots, two gold ingots and four leather. The tactical stock uses 16 iron ingots and three leather. Each yields one physical item. The two indexes carry builtin_attachment and hidden flags. Only the SPAS-12 has the stock slot and direct #tacz:spas_12_stock rule for both parts. Forge uses separate refit requests for inventory items and virtual choices. Recovery checks the item's VirtualOemAttachment marker. The SPAS-12 specifies neither default_attached nor display_attachment, so an empty slot yields no item. With no optic model, the folded default branch is shown. With a loaded optic model, the extended branch is shown. A fitted part replaces both default branches and the dedicated models show no AR stock adapter. Paper 26.4 non-operator survival and Fabric 26.4 integrated survival each verified the two dedicated pairs, 270 shared-stock pairs and SPAS-12 exchanges in SEMI and BURST with and without an optic. Restoration of both dedicated parts, per-definition and whole-pack loss and restoration, and an older Fabric client reconnecting to Paper were checked. Folder and ZIP models, icons and missing-resource fallbacks were compared with CPU probes. Live GPU output, stat effects and a virtual selection UI are outside this work.

### M4A1 and HK416D standard extended magazines

The built-in M4A1 and HK416D use the three standard extensions and share the existing 5.56 ammunition. The M4A1 holds 40/50/60 with an extension, while HK416D holds 40/50/100. Both keep their separate chamber, AUTO and SEMI modes, storage IDs, scope and stock fields and the existing request and state formats. The current client accepts magazine counts up to 60 and 100, respectively. The previous Fabric client accepts up to the base limit of 30. Both survival environments covered 16 reload combinations and 12 exchanges or removals. Following shutdown on either side of feed and pack restoration, the tier-3 HK416D retained 99 rounds in the magazine, one chambered round, 84 rounds in reserve, its mode and its attachments.

| Gun | Empty feed / finish, base and tiers 1–3 | Tactical feed / finish, base and tiers 1–3 |
| --- | --- | --- |
| M4A1 | 38/44, 46/54, 46/54, 46/54 | 28/38, 30/46, 30/46, 30/46 |
| HK416D | 38/46, 45/54, 48/57, 65/68 | 26/40, 38/46, 44/54, 57/68 |

Timing is in server ticks. M4A1 shares its two extended clips across all tiers. HK416D selects its stage-specific clips. Folder and ZIP models, the secondary magazine track and the HUD were checked on CPU. GPU output and physical input remain unverified.

### Glock 17, B93R and Desert Eagle light magazines

The three built-in guns complete the 17 official direct hosts for each light magazine. Glock 17 and B93R share 9mm. The regular Desert Eagle uses .50 AE and has independent capacity and timing from the Golden Desert Eagle. Usual fire modes and separate chambers are preserved. The state channels and item storage identifiers are unchanged. The current client accepts counts up to the official third tier. Older clients retain their original receive limits. Both survival environments checked 24 reload combinations and 18 magazine exchanges or removals. The Desert Eagle tier-3 sample retained 11 rounds in the magazine, one chambered round and 56 reserve rounds after shutdown and reconnect.

| Gun | Base / tier 1 / tier 2 / tier 3 | Empty feed / finish by tier | Tactical feed / finish by tier |
| --- | --- | --- | --- |
| Glock 17 | 17 / 20 / 25 / 30 | 33/38, 38/45, 38/45, 38/45 | 21/30, 27/42, 27/42, 27/42 |
| B93R | 20 / 23 / 26 / 32 | 31/42, 31/43, 32/45, 34/47 | 24/36, 28/38, 29/42, 33/48 |
| Desert Eagle | 7 / 8 / 10 / 12 | 34/40, 39/47, 39/47, 39/47 | 24/33, 31/39, 31/39, 31/39 |

Timing is in server ticks. Glock 17 and the Desert Eagle use one extended reload clip per reload type across the three tiers. B93R uses independent clips for each tier. Folder and ZIP assets were checked by CPU for branch, clip, secondary magazine and HUD capacity. GPU output and physical input remain unverified.

### M1911, M9A4 and Timeless 50 light magazines

These three guns use the existing three light magazine recipes and accept only the light family. The official magazine capacities, including each base value, are 7/9/12/14 for M1911 (.45 ACP), 17/20/25/30 for M9A4 (9mm), and 8/9/11/13 for Timeless 50 (.50 AE). Their separate chamber and SEMI mode are unchanged. Refit returns magazine rounds and keeps the chambered round and the original attachments.

| Gun | Empty feed / finish (ticks) | Tactical feed / finish (ticks) |
| --- | --- | --- |
| M1911 | 30 / 40 at all levels | 24 / 34 at all levels |
| M9A4 | 32 / 40 at all levels | 23 / 35 at all levels |
| Timeless 50 | 30 / 40 base, 41 / 45 for levels 1–3 | 24 / 33 base, 26 / 33, 29 / 33, 31 / 33 |

M1911 and M9A4 share their base reload clips across all tiers. Timeless 50 uses the level-specific clips. Folder and ZIP CPU probes checked the selected magazine branch, reload clip, submitted mesh and HUD capacity. GPU output and physical input were outside this test. Each survival environment covered 24 reloads and 18 refits. The tier-3 Timeless 50 sample retained chamber, attachment and reserve state across shutdowns on either side of feed and pack restoration.

### AA-12 crafting and dedicated magazine tiers

The official `tacz:aa12` recipe uses 80 iron ingots, 16 gold ingots, two diamonds and four blaze rods for one item with no factory attachment. The gun starts empty in SEMI. The base magazine holds eight `tacz:12g` rounds. Its open-bolt state uses a zero chamber count and cycles SEMI → AUTO. Feed and completion take 60/73 ticks when empty and 46/59 ticks when tactical. AA-12 uses the ordinary magazine transfer. M1014 and M870 retain their separate per-round transfer.

The official tag `#tacz:shotgun_extended_mag` supplies three dedicated parts: `tacz:shotgun_extended_mag_1`, `tacz:shotgun_extended_mag_2` and `tacz:shotgun_extended_mag_3`. The recipes make one part from 10 iron ingots, 16 iron and two gold ingots, or 24 iron and five gold ingots plus eight lapis. The capacities are 16, 24 and 32, with an empty chamber. All four tiers share the server reload schedule and stock `reload_empty` and `reload_tactical` clips. Fabric reads the part icons and `mag_standard` and `mag_extended_1/2/3` branches from the local pack. The shared magazine bone animates without a separate auxiliary magazine.

Non-operator Paper 26.4 survival and Fabric 26.4 singleplayer survival crafted the gun, 12g and all three parts, then checked the 16 empty and tactical reload cases. Server scenarios checked loose and iron-box supply, ammunition conservation and isolation, SEMI and AUTO, and rejected replays. The 1→2→3→1 swaps and detachment retained item metadata. Full inventory denied detachment and produced one recoverable 32-round 12g stack during replacement. Cancellation on either side of feed and slot changes preserved the committed counts. Disconnecting before feed preserved 31 loaded and 35 rounds in the iron box. Disconnecting just after feed preserved 32 loaded and 34 rounds in the iron box. Removing and restoring the server and local packs preserved the item ID, attachment, mode and counts in both environments.

Fabric automation checked the four magazine branches, shared reload clips, aiming and the 8/16/24/32-round HUD and local pack fallback. The previous Fabric codec reads AA-12 snapshots through eight rounds and rejects counts of nine or more. The current codec reads 32 and rejects 33. The same Java 21 Paper JAR on 1.21.4 round-tripped base 0/7/8 and 18 extended equipment, mode and metadata combinations. The 26.4 mcuse target was unavailable. Verification used the Paper server console and an integrated-server harness. First-person pixels and input remain unverified.

### DB Long and DB Short crafting and settlement

The DB Long recipe uses 14 iron ingots and ten logs. The DB Short recipe uses eight iron ingots and six logs. Both hold two `tacz:12g` rounds in an open-bolt state with an empty chamber. Loose rounds and the iron box share the existing ammo source code. Empty reload feeds and finishes at 37/46 ticks. Tactical reload feeds and finishes at 25/32 ticks. Long is SEMI and Short cycles BURST→SEMI. DB Short shows its built-in tactical stock from the local model. Neither recipe adds a part item or accepts an AA-12 magazine.

The pinned `LivingEntityShoot` returns before Lua when the gun is empty. The DB Short script calls `shootOnce` twice for one approved burst. `CycleTaskHelper` runs the first cycle immediately, and `ModernKineticGunScriptAPI.reduceAmmoOnce` consumes a round only if it is available. The original Lua with a mock API and both port servers produced 2/1/0 committed shots from 2/1/0 loaded. The upstream pre-fire notification can precede a failed reduction on the second attempt. The port publishes a successful shot only when a round was consumed.

Non-operator Paper 26.4 survival and Fabric 26.4 singleplayer survival crafted both guns and 12g. The scenarios exercised missing materials and output space, stale and duplicate requests, empty and tactical reloads, cancellation before and after feeding, slot changes, and SEMI and BURST. Disconnecting before feed preserved one loaded in Short and 26 rounds in the iron box. Disconnecting just after feed preserved two loaded in Short and 25 in the box. Long retained one loaded. Both item IDs and modes survived reconnect and restoration of the authority and local display packs.

Fabric automation checked both models and icons, empty/tactical/burst clips, the virtual DB Short stock, aim transforms, and the two-round HUD. The previous Fabric client decodes the 0–2 round snapshots. Its selector does not recognize Short's modes. The same Java 21 Paper JAR round-tripped nine DB cases on Paper 1.21.4 and regressed AA-12 at 32. The 26.4 mcuse target was unavailable. First-person pixels, physical input and upstream Forge gameplay remain unverified. The rare DB Short reload clip and other refits are outside this pass.

### M1897 crafting, single-shell reload and fixed AUTO

The pinned `tacz:m1897` recipe uses 28 iron ingots and 12 logs for one item. It holds five 12g rounds in the tube and one in the chamber. The fixed mode is AUTO. The recipe adds no part. M1897 shares `m870_unload_gun_logic` with M870. M870 transfers to the chamber at tick six and ends at tick 11. M1897 transfers and ends at tick four. The original `LocalPlayerBolt.tickAutoBolt` requests cycling independently of the attack key. `LivingEntityBolt` checks cooldown and reload or cycle state. The port applies that order on the server for M1897. Cycling moves one loaded round and uses no reserve. Holding attack requests the next shot after cycling. Releasing attack stops repeat requests. The equipped gun can still start or finish its cycle after release.

Empty reload fills the chamber first, then inserts one round at a time. On a 20-tick clock the pinned Lua with a modeled API commits at 31, 48, 59, 69, 80 and 90 ticks. Tactical reload first commits at 15 ticks and also inserts individually. An empty chamber with a loaded tube uses the tactical branch. Non-operator Paper 26.4 survival and Fabric 26.4 singleplayer survival crafted 12g and used loose and boxed rounds. They checked output space, missing ingredients, duplicates, cancellation before and after feeding, and slot changes during cycling.

Disconnecting before cycle feed preserved five in the tube, an empty chamber and 26 rounds in the box. Re-equipping after reconnect began a fresh cycle. Disconnecting after the next completed cycle preserved three in the tube, one chambered and 26 in the box. Disconnecting after the first tactical insertion preserved four in the tube, one chambered and 25 in the box. Removing and restoring the server and display packs preserved the equipment ID, counts and AUTO mode.

Fabric reads the local base model, iron sights and cycle and reload clips. Current Fabric uses the optional M1897 motion channel and previous clients receive standard snapshots. Automated checks covered aim, the HUD and clips. The same Java 21 Paper JAR passed 12 M1897 PDC cases on Paper 1.21.4. The 26.4 mcuse target was unavailable. First-person pixels, physical input and upstream Forge gameplay remain unverified. Rare animations, additional refits, unloading and other effects remain outside this pass.

### SPAS-12 base crafting, individual shell loading and mode-specific cycling

The pinned `tacz:spas_12` recipe produces one gun from 110 iron ingots, 20 gold ingots, two diamonds and five lapis lazuli. The result contains no attachment. It starts in SEMI and switches to BURST. The base capacity is five `tacz:12g` rounds in the tube plus one in the chamber. In `spas_12_gun_logic.lua` the BURST branch calls `shootOnce` once, then moves at most one round from the tube to the chamber. SEMI uses a separate cycle. The isolated upstream Lua probe observed the cycle transfer at 300 ms and completion at 530 ms. With the same input clock, the first empty feeds were ticks 33 and 21 in SEMI and BURST. The first partial feed was tick 22 in both modes. The port keeps mode selection locked while the SPAS-12 is busy.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival verified crafting and stale, duplicate, shortage and space checks through the server workbench. Each test used one loose crafted round and 35 crafted rounds in the iron ammo box. The samples covered empty and partial reloads in both modes, rejected held requests, pre-feed and post-feed cancellation, slot changes and session exits before and after reload and cycle transfers. Both restorations kept the same ID, BURST, four rounds in the tube, one chambered and 20 rounds in the iron ammo box. A fresh cycle after re-equipping could move one already-loaded round while preserving reserve. Reopening with the authoritative pack missing blocked use and preserved the saved inventory. Restoring the pack recovered the same item in both environments. The preceding Fabric build connected to Paper and retained the saved item, with SPAS-12 mode display still unverified on that build.

Fabric automation checked the local base model, slot icon, iron-sight transform, mapped mode-specific clips and the `5/5 + 1` HUD. A negotiated motion channel carries the shooter’s cycle and reload phases. The Java 21 Paper JAR passed 24 SPAS-12 PDC round trips on Paper 1.21.4, including both modes and the five-round tube limit. Server-console and integrated-server requests exercised the product approval paths. First-person pixels, physical controls and fixed Forge gameplay remain unverified. The base verification left the 6/7/8 extensions for the pass below. Mode-switch animations, special effects and unloading remain open.

### SPAS-12 shotgun extensions and shared mode clips

The fixed allow-list `#tacz:shotgun_extended_mag` uses the same three part IDs as AA-12. The SPAS-12 retains its own five-round base and 6/7/8-round expanded tube with a separate chamber. The recipes produce one part each. Level 1 takes ten iron ingots. Level 2 takes 16 iron ingots and two gold ingots. Level 3 takes 24 iron ingots, five gold ingots and eight lapis lazuli. All levels use the same single-shell timings within each mode. The first empty feeds were at tick 33 in SEMI and tick 21 in BURST. The first partial feed was at tick 22 in both modes. The local model has one base and three expanded branches. The Lua state machine shares each mode's empty and partial clips across the levels. There is no auxiliary magazine for this model.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival verified 32 combinations across the base and three extensions, both modes and empty and partial reloads. Crafting, 1→2→3→1 exchange and detach reused the existing inventory transaction. Swapping preserved the chamber and returned every tube round. A full inventory blocked detachment. The level-3 exchange in a full inventory returned all eight rounds as one world stack, which was recovered. The game checks covered duplicate and stale requests, shortages, incompatible part families, preserved part name, lore and tags, cancel before and after feed and slot interruption. Disconnecting before the first partial feed preserved 7+1. Disconnecting after that feed restored 8+1 with the same ID, BURST and level-3 part, and 21 rounds in the iron ammo box. Removing both packs preserved the item and inventory, which were read again after the packs returned.

The same Java 21 Paper JAR passed 36 expanded and four base SPAS-12 PDC round trips in Paper 1.21.4. Existing AA-12 32-round, M1897, M870 and DB Short behavior was covered by PDC/profile checks and common regressions. The preceding Fabric decoder accepts up to five rounds and rejects six or more, while the updated SPAS-12 state and motion decoders accept up to eight. Automated checks covered the local models, shared mode clips and end poses, iron sights and HUD. The matrix uses the final installed product JARs and isolated server requests. Physical controls, in-game first-person pixels and fixed Forge gameplay remain unverified.

### M1866 base crafting, individual .45 ACP loading and aim-dependent cycling

The fixed `tacz:m1866` recipe uses 24 iron ingots, ten copper ingots and eight logs. It produces one gun without a fitted part. The gun uses fixed AUTO and manual action, with a five-round tube and a separate chamber. It shares `tacz:45acp` with M1911, UMP45 and Vector. The official ammo recipe produces 30 rounds from ten copper ingots and two gunpowder. The ammo stack limit is 60. The port's existing iron ammo box does not accept .45 ACP.

The fixed `m1866_gun_logic.lua` reads aim progress on every cycle tick. Below 0.5, the 50 ms tick probe transferred and finished at ticks 4 and 5. At 0.5 or above, it transferred and finished at ticks 7 and 9. The port follows the same branch order and step boundaries on the server. Changing aim mid-cycle altered the applicable deadline and preserved any already-settled transfer. The render branch selects its bolt clip when the motion begins, as the fixed display state machine does. The empty reload probe inserted rounds at ticks 17, 27, 38, 48 and 59. It moved one loaded round into the chamber at tick 81, then finished at tick 87. From a completely empty gun with sufficient ammo this leaves four in the tube and one chambered. Cancelling after an insertion still allows the empty ending to move an already-loaded round. An interruption before the first insertion has nothing to move.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival verified crafting both products, shortages, space, stale and repeated requests, fixed AUTO, empty and partial loading, aim increases and decreases during cycling, and slot and session interruptions. A 12g iron ammo box and spare 9mm rounds were preserved in each trial. The last saved state in each environment had the same gun ID, four in the tube, one chambered, AUTO and 16 loose .45 ACP rounds in reserve. Removing the authoritative and local packs preserved the item and inventory. Restoring them recovered the same saved values. The preceding Fabric build connected and preserved the item. Automatic input handling and dedicated M1866 motion on that build remain unverified. The same Java 21 Paper JAR passed 12 M1866 PDC cases in 1.21.4, with stored .45 ACP and representative SPAS-12 base/8+1 and M1897 checks.

The local base model, both cycle clips, empty and partial reload phases, iron sight transform and HUD were checked with automated display probes. Survival checks used isolated server requests. Physical controls, first-person pixels and live upstream Forge gameplay remain unverified. The four singleplayer exit samples are in the supplemented base evidence ZIP.

### M1866 light extensions

The official `#tacz:light_extended_mag` tag allows `tacz:light_extended_mag_1`, `tacz:light_extended_mag_2` and `tacz:light_extended_mag_3`. The recipes use eight iron ingots, 12 iron ingots and eight lapis lazuli, and 16 iron ingots, eight lapis lazuli and four quartz, respectively. The tube limits are 7, 9 and 11 with a separate chamber. All tiers keep the same single-round insertion and empty-ending chamber transfer. The local model provides `mag_extended_1/2/3` alongside the native base geometry. The state machine uses common reload clips and chooses the first, intermediate and last loop using the fitted capacity. The model has no secondary magazine branch. The display probes exercised all four branches, both cycle clips, iron sights, the HUD caps and missing-model, missing-branch, missing-animation and no-local-pack paths.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival passed 16 empty and partial reload combinations using the final installed JARs. Fully empty reloads ended at 4/6/8/10 in the tube plus one chambered. Partial reloads reached 5/7/9/11 plus one chambered. Both environments exercised the 1→2→3→1 exchange, removal, refund, preserved attachment metadata, a full inventory, other part families, repeated requests, cancellation and slot changes. All tiers passed the lowered and aimed cycle checks, with an additional aim change during an active tier-three cycle. Four normal exit samples covered immediately before and after the cycle transfer and reload insertion. The last restored state had the original ID, AUTO, the tier-three part, 10+1 and 35 loose .45 ACP rounds. The 12g box and 9mm control stacks were preserved.

Removing the local and authority packs preserved each saved inventory. Reconnecting after restoration returned the same inventory in each environment, including when Paper used the previous Fabric client. The Java 21 Paper JAR passed 12 base and 18 extension PDC round trips on Paper 1.21.4, including rejected counts above each fitted tier. The previous Fabric build accepts the existing owner state and motion at five rounds and rejects six or more. The current build accepts up to eleven for M1866 and rejects twelve without changing the payload shape. Fabric 26.4 had no supported mcuse target. The console and integrated-server samples, display probes and SHA-256 manifest are in the light-extension evidence ZIP. First-person frames and other refits remain unverified.

### Springfield 1873 and LoneTrail

| Gun | Official recipe | Ammo and stack | Empty feed / ready | Factory scope |
| --- | --- | --- | --- | --- |
| Springfield 1873 | Ten `minecraft:logs` and three iron ingots | `tacz:45_70`, 36 per craft, stack limit 48 | 42 / 50 ticks | None |
| LoneTrail | 20 lapis lazuli, four gold ingots and 40 iron ingots | `tacz:30_06`, 32 per craft, stack limit 36 | 30 / 38 ticks | `tacz:scope_contender` |

Both use fixed SEMI, one loaded round and an open bolt with no separate chamber count. In the fixed upstream source, `LivingEntityReload` calls `ModernKineticGunItem.defaultTickReload` through the normal item reload path. Leaving empty feeding consumes the missing round and open-bolt logic skips the separate chamber transfer. The port reuses the existing request and interruption paths and rejects loaded counts above one. The new IDs have no supported expansion parts.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival verified both item and ammo recipes, a mixed ten-log input, planks rejected as logs, empty/no-reserve/full reloads, SEMI and rejected repeat requests, interruption, slot changes and save/restore around feeding. Both final inventories held one loaded round per gun with the same IDs and original factory scope configuration. The final reserves were 32 rounds of `tacz:45_70` and 28 of `tacz:30_06`. The same Java 21 Paper JAR passed the empty and loaded PDC round trips for both items and rejected two loaded rounds or a chambered round. HCAR's shared ammo identity, existing factory Contender IDs and M1866 stage three were checked through the catalog and PDC probes.

Removing and restoring the local and authoritative packs preserved both inventories. The preceding Fabric build connected to the new Paper server and preserved the saved items. Its own catalog has neither profile. The final Fabric build resolved the local icon, model, sights, HUD and empty reload clips in automated checks. The server samples used the console and integrated-server test entry point. Physical controls, live first-person frames and upstream Forge gameplay remain unverified.

### Taurus 500

The fixed pack's `tacz:taurus500` recipe uses eight diamonds, 65 gold ingots, 85 iron ingots and four blaze rods. The matching `tacz:500mag` recipe uses 40 copper ingots, ten gunpowder and five lapis lazuli for 32 rounds. The stack limit is 42. The gun is fixed SEMI with an open-bolt count of five and no separate chamber. Both reload variants commit at tick 46 and finish at tick 55 in the port. No expansion part is enabled.

Upstream `ShootKey` gates a second SEMI shot until release, and `LocalPlayerShoot` adds or decays 0.1 charge per tick. Taurus 500 reaches its 0.5 cap after five eligible ticks and its shot interval is ten ticks. Rhino 357 retains three charge ticks and a six-tick shot interval. The automated input probes cover short release and repress, holding after a shot, cooldown, and charge cancellation. The port's shot request carries no charge value. Server-console and integrated-server trials verify the authoritative request, inventory and cooldown path separately from the client input probes.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival verified multi-stack crafting, shortage, lack of output space for ammo, previous and repeated requests, empty and partial reloads, cancellation, slot changes, and session exits around feeding. The restored inventory kept the original ID, fixed SEMI, five loaded rounds, 23 loose `tacz:500mag` and the separate three-round 9mm stock. The same Java 21 Paper JAR confirmed PDC for 0, 1, 4 and 5 loaded rounds, and rejected six rounds or a separate chamber flag. Rhino 357, Springfield 1873, LoneTrail and reserve item round trips were checked separately.

Removing and restoring the local and authoritative packs preserved both inventories. The preceding Fabric build connected to the new Paper server and preserved the saved item. Its own catalog has no Taurus 500 profile. The final Fabric build resolved the local model, ammunition and weapon icons, iron sights, HUD count and the `charge_in`, `charge_out`, empty and partial reload clips automatically. The port uses its static fallback for the missing item-specific draw clip. Physical input, live first-person frames and upstream Forge gameplay remain unverified.

### Taurus 943

The pinned `tacz:taurus943` recipe uses nine iron ingots, four `#minecraft:planks` and three `#forge:rods/wooden`. The port uses the vanilla planks tag and sticks. Ten copper ingots and two gunpowder produce 100 `tacz:22wmr` in stacks of 64 and 36. The gun is fixed SEMI with eight loaded rounds and no separate chamber.

The pinned Lua and Forge's `LivingEntityReload`, `AbstractGunItem.canReload`, and `GunAmmoUnloadHelper` determine the supported path. Reload requires spare ammo and fewer than eight loaded rounds. It returns the remaining loaded rounds once at tick 16 and inserts one round every nine ticks from tick 31. The last insertion of a full reload is at tick 94 and the action completes at tick 116. Cancellation preserves committed rounds and starts the 15-tick ending. Overflow returns to the world when inventory is full. The existing iron box does not support this caliber.

Paper 26.4 non-operator and Fabric 26.4 singleplayer survival checks covered crafting, single shots, interruption around return and insertion, slot changes and normal session exits. Rejoining restored the same ID, loaded count and reserve. Removing and restoring the authoritative pack preserved the item data. The preceding Fabric client rejoined current Paper without a local pack and preserved the item. Its prior catalog lacks the Taurus 943 charge and reload presentation. The same Java 21 Paper plugin passed 1.21.4 PDC for 0, 1, 7 and 8 and rejected a ninth round or a chamber flag. Automation covered two-tick charge, the six-tick shot cooldown, short input, release and cancellation. It also covered the local model and count-dependent poses, ADS, HUD, reload clips and their fallbacks. The official 26.4 mcuse target was unavailable. Live first-person capture, physical input and upstream Forge gameplay remain unverified.

### HK Mk23

The pinned `tacz:hk_mk23` recipe uses four gold ingots, 36 iron ingots and two lapis lazuli. Ten copper ingots and two gunpowder produce 30 `tacz:45acp`, shared with existing guns and limited to 60 per stack. The base magazine holds 12 plus a separate chamber. The selector cycles SEMI→BURST. Both modes approve one round per new request. BURST has no held repeat.

The pinned `hk_mk23_logic.lua` uses `empty_pump` in SEMI and `empty` in BURST, with one shared tactical branch. At 20 TPS the port feeds and completes at 36/44 ticks, 31/42 ticks, and 22/36 ticks respectively. An empty reload consumes 12 rounds to leave 11 in the magazine and one chambered. A tactical reload preserves the chamber. Forge's `ModernKineticGunItem.shoot`, `LivingEntityBolt`, and ammo settlement API use the ordinary closed-bolt path for this gun. The pump presentation has no manual cycle requirement.

The three light magazines raise capacity to 16, 20 and 24. They use the existing light-magazine recipes and item exchange, preserving a chambered round and returning the full magazine contents. The two modes share tactical timing per tier. The official logic shares tier 2 timing and reload clips with tier 3. Their first-person magazine branches are distinct. Automatic checks read the four model branches, the `additional_magazine` anchor and each mode's selected clip and HUD. The original client chooses the BURST shot clip from the magazine count before settlement. With a post-shot state of 0+1 the port selects `shoot`. At 0+0 it selects `shoot_last`. SEMI uses `shoot_pump`.

| Magazine | SEMI empty feed/ready | BURST empty feed/ready | Shared tactical feed/ready |
| --- | --- | --- | --- |
| Base (12) | 36/44 | 31/42 | 22/36 |
| Light 1 (16) | 42/50 | 36/46 | 32/45 |
| Light 2 (20) | 46/54 | 40/51 | 36/49 |
| Light 3 (24) | 46/54 | 40/51 | 36/49 |

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival covered all 32 tier, mode and reload combinations through their server handlers. Tests checked crafting, 1→2→3→1 exchange and removal, the 24-round refund with the chamber retained, part metadata, duplicate and stale requests, inventory limits, shot settlement and cancellation. In both environments, exiting before feed preserved 23+1 and 25 in reserve. Exiting just after feed preserved 24+1 and 24 in reserve. The item ID, BURST mode, serialized part and inventory matched the second save after pack removal and restoration. The previous Fabric client connected to current Paper during the restoration check. The same Java 21 plugin passed Paper 1.21.4 PDC round trips and rejected one round over each tier limit. The older Fabric state decoder still accepts the 12-round base state and rejects expanded counts. The current decoder accepts 24 and rejects 25. The official 26.4 mcuse target was unavailable. First-person footage, physical input and pinned Forge gameplay remain unverified. Additional refits remain open.

### Default-pack 12g pellets

Each loaded shell traces eight pellets on M1014, nine on M870, ten on AA-12, twelve on DB Long, sixteen on DB Short, eight on M1897 and eight on SPAS-12. The server applies the fixed Forge shell debit and distance-based body damage distribution, including the SPAS-12 BURST damage and spread changes. Each pellet checks its own first block or target along the existing 32-block instantaneous trace. Traces stop before unavailable chunks and world boundaries. Paper respects world PvP settings and player visibility. The Fabric integrated server excludes players from pellet targets. Individual travel and drop, the original armor split and head zones, and dedicated impact visuals were outside this verification.

Both isolated survival servers verified damage to a single target and two separate targets, cover, damage cancellation and the border. The samples covered DB Short with two, one and zero loaded shells, both SPAS-12 modes, M1897 cycling, AA-12 at 32→31 and reconnection. LoneTrail retained its ordinary hit and M320/RPG7 retained their separate projectile paths. Current visual checks used automation.

First-person 12g shells eject on an approved M1014 shot and when the M870 cycles or begins an empty reload. That pass identified separate casing frames for M1014 in singleplayer, confirmed Paper render submissions and captured the port's M870 cycle and empty reload entry. It did not isolate an M870 casing in the fixed Forge empty reload footage. The first-person ejection paths were retained in the pellet pass.

### M320 and RPG7

The fixed pack defines a single loaded round, no separate chamber and SEMI for both guns. M320 uses `tacz:40mm`, with six per craft. RPG7 uses `tacz:rpg_rocket`, with three per craft. Both reserve items stack to six. M320 has only empty reload values, with feed/ready at 36/60 ticks. RPG7 supplies empty and tactical values of 53/64 ticks. A loaded one-round gun rejects further reloads. Neither recipe issues a part. Springfield 1873 and LoneTrail retain their existing single-round profiles.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival verified the gun and ammo recipes, separated reserve counts, one approved shot, replay and held-auto rejection, cancellation and slot changes before and after feed. A full inventory rejected the M320 and both ammo recipes when no output slot could be freed. RPG7 consumed 70 iron ingots across stacks and used a freed slot in the full-inventory sample. Exiting before feed preserved zero loaded and three reserve. Exiting after feed preserved one loaded and two reserve. Pack removal and restoration retained IDs and inventory, and the previous Fabric build connected during the restore check. The same Java 21 plugin passed Paper 1.21.4 PDC for both guns and ammo identities, rejecting two loaded rounds and a separate chamber. HK Mk23 tier 3 and earlier one-round profiles passed representative regression checks.

The Fabric checks exercised local models, slot icons, ADS transforms, basic clips, HUD and missing model, clip and pack fallback. The official 26.4 mcuse target was unavailable. Physical controls, live first-person frames and fixed Forge gameplay remain unverified. An approved shot starts one server-owned projectile with a swept collision check and a vanilla particle trail. The fixed Forge rules apply direct impact and distance- and cover-dependent blast damage. M320 preserves blocks. RPG7 can break blocks with mob griefing enabled and applicable protections satisfied. The shot expires if it does not hit, and flights are removed on disconnect or a dimension change. Custom projectile models, exact Forge knockback and unloading remain open. The two isolated survival servers verified matching direct and nearby target health, the two block rules, boundary cleanup and no extra debit for repeated or empty requests. Cancelling the impact on Paper prevented both direct and blast damage. On Fabric, denying damage to one target protected that target while nearby targets still took blast damage.

### Minigun

Only `tacz:minigun` uses the fixed pack's inventory feed path. The recipe consumes 40 diamonds, 80 gold ingots, 10 netherite ingots, 320 iron ingots and 10 blaze rods. The gun has no magazine or separate chamber. Every approved round takes one compatible `tacz:308` from inventory. The common .308 recipe still gives 60 per craft, with 48 per stack. The port's current ammo boxes do not provide .308.

The fixed pack starts in AUTO and selects continuous BURST in groups of up to six. Releasing the input stops new groups while the approved group can finish. Switching mode preserves that approved group, while changing the equipped slot or leaving the session cancels it. Heat rises by two units per spent round and locks new requests at 500. Held cooling begins 2.5 seconds after the last accepted request when locked and unlocks at zero. An item in another inventory slot cools by 3.25 units per tick. Item data stores heat, lock and mode. Inventory retains the reserve. Pending shots are session state.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival verified all five ingredients, split iron and gold stacks, a missing iron ingot, stale and duplicate requests and a result slot freed by crafting. Both rejected the .308 craft with no output space. The firing matrix verified direct debit, release, three held BURST groups, switching, heat lock, both forms of cooling, resumption, exhaustion and a normal exit during a pending group. Paper restored the same item in BURST with 59 .308. The integrated server completed one more approved round during shutdown and restored 58. Both preserved the separate 40mm and neither resumed pending shots after reconnect. Removing the pack preserved the item and reserve. Restoring it enabled cooling without resuming queued shots. The previous Fabric client connected during the restore check. The identical Java 21 Paper plugin passed six Minigun PDC round trips and rejected magazine, chamber or out-of-range heat values. The follow-up tracks warm inventory slots from inventory changes on both platforms. Two warm items, a move to the offhand and transfer to a second player each retained the 3.25-per-tick stowed cooling rule. Unowned or cold items incur no per-tick cooling scan.

The local model, icon, ADS, basic clips and inventory HUD were checked by automation. Server approval runs on the port's 20-tick loop. Heat-dependent sub-tick cadence, spread changes, animated barrel spin, the original heat track and live first-person or physical-input testing remain open. The official Fabric 26.4 mcuse target was unavailable.

The REAP-IR passed crafting, exchange, recovery and reconnect checks on all 44 official direct hosts in both survival environments. The two saved views use 2.5× and 4× magnification, verified by both-hand CPU projection. White-hot thermal compositing is unsupported, and live GPU output remains unverified.

The XM157 passed crafting, exchange, recovery and reconnect checks on all 44 official direct hosts in both survival environments. Both-hand CPU projection and the 512-block range readout were verified. Each physical scope retains its 4.25× or 8.25× view. Impact prediction is unsupported, and live GPU output remains unverified.

The AMG 10 passed crafting, exchange, exact recovery and reconnect checks on all 44 official direct hosts in both survival environments. Both-hand CPU projection checked the 7.25×, 4.25× and 1.25× views. Each physical scope retains its selected view. Live GPU output and additional upstream lens effects remain unverified.

Vudu passed crafting, exchange, exact recovery and reconnect checks on all 44 official direct hosts in both survival environments. Each physical scope stores its 6.5× or 1.35× view, with 30° or 60° hand-model FOV. Both-hand CPU projection checked the lens boundary and central mark. Live GPU output and upstream lens compositing remain unverified.

LPVO passed crafting, exchange, exact recovery and reconnect checks on all 44 official direct hosts in both survival environments. Each physical scope stores its 4.25× or 1.25× view, with 40° or 60° hand-model FOV. Both-hand CPU projection checked the lens boundary and central mark. Live GPU output and upstream lens compositing remain unverified.

HAMR passed crafting, exchange, exact recovery and reconnect checks on all 44 official direct hosts in both survival environments. Each physical scope stores its 4.25× or 1.25× view, with 40° or 60° hand-model FOV. Both-hand CPU projection checked the lens boundary and central mark. Live GPU output and upstream lens compositing remain unverified.

ELCAN passed crafting, exchange, exact recovery and reconnect checks on all 44 official direct hosts in both survival environments. Each physical scope stores its 4.25× or 1.25× view, with 35° or 55° hand-model FOV. Both-hand CPU projection checked the lens boundary and central mark. Live GPU output and upstream lens compositing remain unverified.

XL50 passed crafting, exchange, recovery and restoration on all 18 official direct hosts. Its physical part stores the 6× or 10× view. The optical reticle and rangefinder were checked with CPU probes. Thermal compositing and live GPU output are outside the verified scope.

MK5HD passed crafting, exchange, recovery and restoration on all 18 official direct hosts. The physical part retains the 5×, 25× or 1.25× selection. Both-hand ocular rendering was checked by CPU projection.

The pinned pack indexes 128 attachments with 104 official recipe results. All 104 official result IDs and quantities match the final attachment workbench. Crafting, refit and restoration were checked across both survival environments. EXP3, 552 and T2 each cover all 49 official direct hosts. Both environments verified exchange and exact recovery across all 69 new pairs and their persistence through reconnect and pack restoration. Fabric clips these first-person reticles at the ocular alpha boundary. Both-hand idle, walk, recoil and partial overlap were checked with CPU projection. Live GPU output remains unverified. The 1P87, Coyote, OKP-7 and SRS-02 each cover all 49 official direct hosts, with exchange, exact recovery and restoration on 92 new pairs in each survival environment. Attachments cover 2,552 direct pairs overall. Fabric clips the four first-person reticles to the upstream ocular alpha boundary. Across 6,272 matched poses and 29,792 additional edge cases, both-hand CPU projection found zero outside pixels, inside losses, additions, colour changes or foreground occlusion changes. The APM4s and UH-1 support all 49 official direct hosts each. Both survival environments verified 46 new pairs each, with exchange, exact recovery, reconnect and pack restoration. The Fabric ocular clip retains APM4s depth and height adjustment and UH-1 ammo and two-tick range readouts. CPU checks cover both hands, both depth ranges and movement and recoil. The attachment audit records the subpixel alpha-edge samples and the limits of the GPU comparison. ACOG TA31, C79 and QMK152 each support all 44 upstream direct hosts. Both environments checked 66 new exchanges and exact recoveries and reloaded one fitted sample per new host across reconnect and pack restoration. TA31, C79 and QMK152 clip first-person reticles at the ocular boundary, and TA31 and QMK152 correct occlusion by the port’s ocular depth pass. These changes were checked with both-hand CPU projection. MK4ERT and Scout passed crafting, exchange and restoration on all 18 and 19 official direct hosts respectively. P90 only accepts Scout of the two and restores the local built-in sight after removal. The 4.5× and 10× selections follow physical Scout parts, with transfer and reconnection verified on AI AWP and M700 in both survival environments. Retro 2X is the craftable M16A1 optic. SVD uses the built-in PSO-1 display when its physical scope slot is empty. The M1866 and Springfield 1873 each have a dedicated craftable and recoverable scope. The four Retro, PSO-1, M1866 and Springfield optics clip first-person markings at the authored ocular boundary and respect the opaque ring depth before the stencil. Both-hand movement and partial-overlap checks used 896 CPU poses. The attachment audit distinguishes the immediate division depth check from the default compositor. The follow-up tests also distinguish a Forge fan projected onto a Fabric pose from the fan on a reconstructed Forge pose. The four requested reconstructed poses preserved every selected mark pixel admitted by the preceding stencil. A matched input timeline reproduced a Springfield 1873 center occlusion while lowering the scope. The Fabric Springfield scope uses the fixed pack’s vertical ADS curve and preserves the full-aim pose. The first-person clocks include the fixed pack’s ADS addends for installed Retro, M1866 and Springfield scopes. The SVD’s displayed PSO-1 uses the base gun time. The attachment audit separates submission, occlusion and remaining Forge timing differences. A stroke-level CPU check recovered the M1866 cross intersection and built-in PSO-1 upper chevron in cited release frames by matching the fixed pack's vertical and horizontal positioning curves respectively. RMR, SRO and the pistol versions of ACRO, DeltaPoint, FastFire and PK-06, and the InfiTac FMP13 were each verified on six pack guns and the built-in Glock 17 and B93R. The T1 was verified for direct refit and restoration on the Desert Eagle, Golden Desert Eagle and Taurus 500 in both environments. Contender has 24 verified direct refit hosts, covering all official direct hosts. The existing six factory payloads can all be recovered and reinstalled. The first-person aperture and behind-lens occlusion were checked with CPU projection on all 24 hosts. A separate CPU comparison checked the AUG cross, P90 inner dot and 98k center mark. Fabric clips the AUG and 98k markings to their authored ocular alpha during motion. The fitted 98k scope adds 30 ms to Fabric first-person aiming. The built-in P90 keeps its 180 ms clock and uses its authored vertical ADS curve, restoring the innermost dot in the cited reversal sample. The attachment audit records the 120 fps housing and alpha-edge checks and the remaining recoil differences after replaying the built JAR's approval, clip and hand pose. The follow-up applies the fixed Forge firing-track lifetime and the preceding hand render's camera sample in CPU comparisons. A sustained-aim control separates track end from reticle submission. A 98k walking follow-up compared 42,240 CPU poses with the pinned 240 ms Forge shot cooldown. The center visible in the Forge reconstruction returned in all 210 same-time stationary controls. The CPU comparison documented the interaction between bobbing and the reference pose, and the production renderer remains unchanged. Live GPU output and upstream lens compositing remain unverified. [Attachment IDs and compatibility coverage](ATTACHMENT-COVERAGE.md)

## Remaining blockers

- Refit and factory attachments. General stock support, additional scope items and adapters remain open. Refit has been verified for EXP3, Contender and the Kar98 scope. Check the base reload and the extended-magazine path separately for `tacz:xmag_reload_logic`.
- Controls. Verify manual cycling and open-bolt behavior for the remaining pack guns, and the Minigun's heat-dependent sub-tick cadence, spread and animated heat and spin tracks. The verified selector profiles now include the AUTO-first AK-12 and AK-74M and the SEMI-first Mk14. Other indexed automatic and burst profiles still need individual checks.
- Workbench. All fixed-pack gun IDs are listed. The original `tacz:misc/blood_strike_1` recipe uses a custom result to produce a Minecraft painting.

## Guns

| Full ID | Status | Official recipe ID | Boundary or dependency |
| --- | --- | --- | --- |
| `tacz:aa12` | Craft, equip, load, switch modes, trade magazines and restore on both · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/aa12` | Open bolt · 8/16/24/32 rounds · Loose or boxed `tacz:12g` · SEMI → AUTO · Tiered model and shared reload clip automation · 10 pellets per shell |
| `tacz:ai_awp` | Craft, equip, aim, load, cycle and restore on both · Verified Scout and MK4ERT refit · Factory Contender recovery and reinstallation · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/ai_awp` | Base manual action · Factory `tacz:scope_contender` · Crafted `tacz:338` · Sniper extensions 6/7/8 · Four first-person magazine branches and shared reload clips |
| `tacz:ak12` | Craft, equip, load, use both modes and restore on both · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/ak12` | AUTO → SEMI · Crafted `tacz:545x39` · `tacz:xmag_reload_logic` levels 0–3 · First-person magazine meshes and reloads checked · other script behavior remains open · Ten compatible stocks |
| `tacz:ak47` | Craft, equip, reload empty/partial, use AUTO/SEMI and restore on both · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/ak47` | `tacz:762x39` · Base 30, extended 34/37/40 · Shared local extended mesh and reload clips · OEM display remains open |
| `tacz:ak74m` | Craft, equip, load, use both modes and restore on both · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/ak74m` | AUTO → SEMI · Crafted `tacz:545x39` · `tacz:xmag_reload_logic` levels 0–3 · First-person magazine meshes and reloads checked · No selected OEM stock |
| `tacz:aug` | Craft, equip, switch AUTO/SEMI, fire, load and restore on both · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/aug` | `tacz:556x45` · AUTO first · No attachment in the recipe result · Built-in optic display verified · Extended magazines and other attachment effects remain open · Standard extensions 1–3 |
| `tacz:b93r` | Built-in workbench entry with verified RMR, SRO, ACRO pistol, DeltaPoint pistol, FastFire pistol, PK-06 pistol and InfiTac FMP13 refits | `tacz:gun/b93r` | Upstream script `tacz:xmag_reload_logic` · Light magazine tiers 1–3 |
| `tacz:cz75` | Craft, equip, reload and restore on both | `tacz:gun/cz75` | Fixed AUTO · 9mm · Base 16 · Extended magazines at levels 1–3 |
| `tacz:db_long` | Craft, equip, reload, fire and restore on both | `tacz:gun/db_long` | Open bolt · Two rounds · Chamber zero · Loose or boxed 12g · SEMI · 12 pellets per shell |
| `tacz:db_short` | Craft, equip, reload, switch modes and restore on both | `tacz:gun/db_short` | Open bolt · Two rounds · Chamber zero · BURST→SEMI · Same-request settlement for 2/1/0 loaded · 16 pellets per shell |
| `tacz:deagle` | Built-in workbench entry · Verified T1 refit and restoration · Verified Contender refit and restoration · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery | `tacz:gun/deagle` | Upstream script `tacz:xmag_reload_logic` · Light magazine tiers 1–3 |
| `tacz:deagle_golden` | Craft, equip, aim, reload, fire and restore on both · Verified T1 refit and restoration | `tacz:gun/deagle_golden` | `tacz:357mag` · Base 9 · SEMI · Light magazines 12/15/17 · `xmag_reload_logic` levels 0–3 · First-person magazine and reload rendering verified |
| `tacz:fn_evolys` | Craft, equip, load, fire and restore on both · Verified Scout and MK4ERT refit · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/fn_evolys` | Base 75 / extended 100/125/150 · No chamber count · Fixed AUTO · `tacz:308` · Model, ADS and clip automation · Ten compatible stocks |
| `tacz:fn_fal` | Base magazine, SEMI/AUTO and crafted .308 · Verified Scout refit · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/fn_fal` | `tacz:308` · Base 20 · Extended 25/30/35 · Local first-person magazine branches and clips |
| `tacz:g36k` | Craft, equip, reload empty/partial, use AUTO/SEMI and restore on both · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/g36k` | `tacz:556x45` · Base 30, extended 50/75/100 · Tier-specific first-person meshes and reload clips · Special attachments remain open · Ten compatible stocks |
| `tacz:glock_17` | Built-in workbench entry with verified RMR, SRO, ACRO pistol, DeltaPoint pistol, FastFire pistol, PK-06 pistol and InfiTac FMP13 refits | `tacz:gun/glock_17` | Upstream script `tacz:xmag_reload_logic` · Light magazine tiers 1–3 |
| `tacz:hcar` | Craft, equip, reload and restore on both · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/hcar` | .30-06 · Base 20 · AUTO → BURST · Repeating one-shot groups · Standard extended 30/40/50 · Virtual CTR display on empty stock slot |
| `tacz:hk416d` | Built-in workbench entry · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/hk416d` | Upstream script `tacz:xmag_reload_logic` · Standard extensions 1–3 · Three interchangeable stocks |
| `tacz:hk_g3` | Base magazine, SEMI/AUTO and crafted .308 · Verified Scout refit · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/hk_g3` | `tacz:308` · Base 20 · Extended 30/35/40 · Local first-person magazine branches and clips |
| `tacz:hk_mk23` | Craft, equip, reload, fire in both modes and restore on both | `tacz:gun/hk_mk23` | Closed bolt · 12/16/20/24 plus chamber · Crafted .45 ACP · SEMI→BURST · 32 reload samples · Tier and mode visuals checked by automation |
| `tacz:hk_mp5a5` | Base craft, equip, reload, mode selection and light magazines · Verified Contender refit and restoration · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/hk_mp5a5` | `tacz:9mm` · 30/40/50/60 · AUTO/BURST/SEMI · one burst group per press · virtual unfolded stock |
| `tacz:hk_mp7a1` | Base craft, equip, reload, mode selection and light magazines · Verified Contender refit and restoration · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/hk_mp7a1` | `tacz:46x30` · 20/30/40/60 · AUTO/SEMI · virtual unfolded stock |
| `tacz:hm50b` | Craft, refit, equip, aim, load, cycle and restore on both · Verified Scout and MK4ERT refit · Factory Contender recovery and reinstallation · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/hm50b` | `tacz:50bmg` · Base 10 and sniper extensions 12/15/18 · SEMI · Factory `tacz:scope_contender` · Four magazine branches and shared reload clips |
| `tacz:kar98` | Craft, load, fire, cycle, refit and restore on both | `tacz:gun/kar98` | Four in the magazine plus the chamber · Empty clip with iron sights · Individual insertion and dedicated first-person clips with `tacz:scope_98k` · Unload, inspect, shell effects and remaining Lua behavior are open |
| `tacz:lonetrail` | Craft, equip, load, fire and restore on both · Verified Scout and MK4ERT refit · Factory Contender recovery and reinstallation · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/lonetrail` | Fixed SEMI · One loaded round · `tacz:30_06` · Factory `tacz:scope_contender` |
| `tacz:m1014` | Craft, equip, fire, single-shell reload and restore on both · Tiers 1–3 exchanged, loaded and restored on both | `tacz:gun/m1014` | Crafted `tacz:12g` from loose stacks and iron boxes · First-person single-shell clips · First-person 12g ejection on fire · 8 pellets per shell |
| `tacz:m107` | Crafted, equipped, loaded and restored on both · Verified Scout refit · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified sniper magazines 1–3, both reload types and restoration | `tacz:gun/m107` | Factory Contender recovery and reinstallation, EXP3 replacement · Upstream lens composition unverified |
| `tacz:m16a1` | Craft, equip, load, use both modes and restore on both · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/m16a1` | AUTO → SEMI · Crafted `tacz:556x45` used · OEM grip and other attachments unverified · Standard extensions 1–3 |
| `tacz:m16a4` | Base equipment and extended magazines · Verified Scout and MK4ERT refit · Verified Contender refit and restoration · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/m16a4` | `tacz:556x45` · Base 30 · Extended 33/39/45 · BURST → SEMI · Four first-person model branches; shared reload clips · Ten compatible stocks |
| `tacz:m1866` | Craft, equip, load, cycle in AUTO, exchange light extensions and restore on both | `tacz:gun/m1866` | .45 ACP · Tube 5/7/9/11 plus chamber · Aim threshold 0.5 · Empty reload chambers at the end · Local model and shared clips tested automatically |
| `tacz:m1897` | Craft, equip, reload, cycle and restore on both | `tacz:gun/m1897` | 12g · 5+1 · Fixed AUTO · Equipped manual cycling · Feed and end at tick four · 8 pellets per shell |
| `tacz:m1911` | Game verified on both | `tacz:gun/m1911` | Light magazine tiers 1–3 |
| `tacz:m249` | Craft, equip, load, fire and restore on both · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/m249` | Base 75 / extended 100/150/200 · No chamber count · Fixed AUTO · `tacz:556x45` · Model, ADS and clip automation |
| `tacz:m320` | Craft, equip, load, fire and restore on both | `tacz:gun/m320` | One round · SEMI · `tacz:40mm` · Empty reload 36/60 ticks · Travel, impact and non-destructive blast |
| `tacz:m4a1` | Built-in workbench entry and verified EXP3/552/T2/1P87/Coyote/OKP-7/SRS-02/APM4s/UH-1/TA31/C79/QMK152 refit · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/m4a1` | Upstream script `tacz:xmag_reload_logic` · Standard extensions 1–3 · Three interchangeable stocks |
| `tacz:m700` | Craft, equip, aim, load, cycle and restore on both · Verified Scout and MK4ERT refit · Factory Contender recovery and reinstallation · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/m700` | Base manual action · Factory `tacz:scope_contender` · Crafted `tacz:30_06` · Sniper extensions 6/8/10 · Four first-person magazine branches and shared reload clips |
| `tacz:m870` | Crafted, equipped, fired, cycled, loaded and restored on both · Tiers 1–3 exchanged, loaded and restored on both | `tacz:gun/m870` | Base and tier capacities 5/6/7/8 plus a separate chamber · Individual 12g feed · Base script branch · First-person 12g ejection on cycle and empty reload entry · 9 pellets per shell |
| `tacz:m95` | Craft, refit, equip, aim, load, cycle and restore on both · Verified Scout and MK4ERT refit · Factory Contender recovery and reinstallation · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/m95` | `tacz:50bmg` · Base 5 and sniper extensions 6/8/10 · SEMI · Factory `tacz:scope_contender` · Four magazine branches and shared reload clips |
| `tacz:m9a4` | Game verified on both | `tacz:gun/m9a4` | Light magazine tiers 1–3 |
| `tacz:mcx_spear_lt` | Base and level 1–3 magazines, AUTO/SEMI and crafted .300 BLK · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/mcx_spear_lt` | Capacity 30/40/50/60 · Local Phantom S1 · Four first-person magazine branches and separate extended reload clips checked · Ten compatible stocks |
| `tacz:minigun` | Craft, equip, inventory feed, heat, mode and restore on both | `tacz:gun/minigun` | `tacz:308` loose inventory stacks · AUTO and continuous six-round BURST · Basic display checked by automation · Heat/spin animation pending |
| `tacz:mk14` | Craft, equip, load, use both modes and restore on both · Verified Scout refit · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/mk14` | SEMI → AUTO · Crafted `tacz:308` used · AUTO timing checked · Other mode-dependent effects unverified · Standard extensions 1–3 · Ten compatible stocks |
| `tacz:mk18` | Craft, equip, reload, use both modes and restore on both · Verified Contender refit and restoration · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/mk18` | `tacz:556x45` · AUTO → SEMI · Base magazine 30 plus separate chamber · `xmag_reload_logic` level 0 · Stores the crafted Militech B5 stock · B5 crafting, fitting, removal and replacement verified · Standard extended limits 40/50/60 · Tier-specific first-person models and shared extended reload clips verified · Additional refits remain open · Three interchangeable stocks |
| `tacz:mrad` | Craft, equip, load, cycle and restore on both via server test commands · Verified Scout and MK4ERT refit · Verified Contender refit and restoration · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/mrad` | `tacz:338` · Base 10 · SEMI and manual cycle · No factory attachment or extended magazine · Base render data checked, frames pending |
| `tacz:p320` | Craft, equip, aim, reload, fire and restore on both | `tacz:gun/p320` | `tacz:45acp` · Base 12 · SEMI · Light magazines 14/16/18 · Standard reload timing across all stages · First-person magazine and reload rendering verified |
| `tacz:p90` | Crafted, equipped, loaded, switched AUTO/BURST, fired and restored on both · Verified Scout refit · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/p90` | `tacz:57x28` · AUTO first · Groups of five in BURST · Local built-in sight verified · No attachment awarded by the recipe |
| `tacz:pkm` | Craft, equip, load, fire and restore on both · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/pkm` | Base 75 / extended 100/150/200 · No chamber count · Fixed AUTO · `tacz:762x54` · Model, ADS and clip automation |
| `tacz:qbz_191` | Craft, equip, reload, use AUTO and SEMI, restore on both · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/qbz_191` | `tacz:58x42` · 30/40/50/75 · Local stock · Dedicated extended-magazine visuals and ammo removal remain open · Ten compatible stocks |
| `tacz:qbz_95` | Craft, equip, load, use three modes and restore on both · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/qbz_95` | AUTO → SEMI → BURST · One group per BURST input · Crafted `tacz:58x42` used · Standard extensions 1–3 |
| `tacz:qr_24` | Craft, equip, reload, use all three modes and restore on both · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/qr_24` | AUTO → BURST → SEMI · 5.45×39 · Base 32 · Repeating four-shot burst · Extended magazines at levels 1–3 · Ten compatible stocks |
| `tacz:rhino357` | Crafted, equipped, fired, loaded and restored on both | `tacz:gun/rhino357` | Open-bolt game state · Six loaded rounds · No separate chamber count · Charge animations and physical input unverified |
| `tacz:rpg7` | Craft, equip, load, fire and restore on both | `tacz:gun/rpg7` | One round · SEMI · `tacz:rpg_rocket` · Empty reload 53/64 ticks · Travel, impact and protected block-breaking blast |
| `tacz:rpk` | Craft, equip, reload, use AUTO and SEMI, restore on both · Verified Scout refit · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/rpk` | `tacz:762x39` · 40/50/60/75 · Virtual heavy OEM stock · Dedicated extended-magazine visuals and ammo removal remain open |
| `tacz:scar_h` | Base equipment and extended magazines · Verified Scout refit · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/scar_h` | `tacz:308` · base 20 · SEMI/AUTO · extended 25/30/40 · tier-specific first-person meshes and reload clips · Ten compatible stocks |
| `tacz:scar_l` | Base equipment and extended magazines · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/scar_l` | `tacz:556x45` · base 30 · AUTO/BURST/SEMI · held burst repeat · extended 40/55/70 · tier-specific first-person meshes and reload clips · Ten compatible stocks |
| `tacz:scar_mk20` | Craft, load, fire and restore on both · Verified Scout refit · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/scar_mk20` | Used crafted official `tacz:308` · Upstream script `tacz:xmag_reload_logic` · EXP3 compatibility and recovery verified · Level 1–3 magazine crafting, exchange, reload and restore verified · First-person tier-specific models and eight reload clips verified · Tier-specific observer reload remains open · Ten compatible stocks |
| `tacz:sks_tactical` | Game verified on both · Verified Scout refit · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/sks_tactical` | Upstream script `tacz:xmag_reload_logic` · Standard extensions 1–3 |
| `tacz:spas_12` | Craft, equip, load, use both modes, cycle and restore on both · Verified recovery and restoration of ten shared and two dedicated stocks | `tacz:gun/spas_12` | 12g · 5/6/7/8 in the tube plus a separate chamber · SEMI separate cycle · BURST one shot with immediate transfer · Three extension meshes and shared mode clips verified by automation · 8 pellets per shell · Default stock folds without a loaded optic and extends with one |
| `tacz:spr15hb` | Craft, equip, reload and restore on both · Verified Scout and MK4ERT refit · Verified Contender refit and restoration · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/spr15hb` | 5.56 · Base 15 · SEMI → BURST · Repeating two-shot groups · Standard extended 20/25/30 · Ten compatible stocks |
| `tacz:springfield1873` | Craft, equip, load, fire and restore on both | `tacz:gun/springfield1873` | Fixed SEMI · One loaded round · `tacz:45_70` · Mixed `minecraft:logs` input verified |
| `tacz:svd` | Craft, equip, load, fire and restore on both · 1 per craft · Verified Scout refit · Verified MK5HD refit · Verified XL50 refit and restoration · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/svd` | Five ingredients · The result tooltip shows lapis · Uses `tacz:762x54` |
| `tacz:taurus500` | Craft, equip, load, fire and restore on both · Verified T1 refit and restoration · Verified Contender refit and restoration · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/taurus500` | Open bolt 5 with fixed SEMI · `tacz:500mag` · Five-tick charge and ten-tick cooldown checked automatically |
| `tacz:taurus943` | Craft, equip, reload, fire and restore on both | `tacz:gun/taurus943` | Fixed SEMI · Eight rounds and no chamber count · Crafted 22wmr · Return and individual insertions · Model, ADS and clip automation |
| `tacz:tec_9` | Craft, equip, load, AUTO and restore on both via server test commands | `tacz:gun/tec_9` | `tacz:9mm` · Open bolt, 20/30/40/50 · Scripted timing and clips per light magazine tier · Ten compatible stocks |
| `tacz:timeless50` | Game verified on both | `tacz:gun/timeless50` | Light magazine tiers 1–3 · Upstream script `tacz:xmag_reload_logic` |
| `tacz:type_81` | Base equipment and extended magazines | `tacz:gun/type_81` | `tacz:762x39` · Base 30 · Extended 33/36/40 · AUTO → SEMI · Four first-person model branches; shared reload clips |
| `tacz:ump45` | Base equipment and light extended magazines · Verified Contender refit and restoration · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/ump45` | .45 ACP · Base 25 · Extended 32/40/48 · AUTO → BURST · First-person magazines and reloads checked |
| `tacz:urgi` | Base and level 1–3 magazines, AUTO/SEMI and crafted 5.56 · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/urgi` | Capacity 30/40/50/60 · Local tactical OEM stock · Four first-person magazine branches and shared extended reload clips checked |
| `tacz:uzi` | Craft, equip, load, AUTO and restore on both via server test commands · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration | `tacz:gun/uzi` | `tacz:9mm` · Open bolt, 20/32/40/50 · Shared timing and clips across light magazine tiers · Local unfolded OEM stock |
| `tacz:vector45` | Base equipment and light extended magazines · Verified Contender refit and restoration · TA31/C79/QMK152 direct refit and recovery · EXP3/552/T2 direct refit and recovery · 1P87/Coyote/OKP-7/SRS-02 direct refit and recovery · Verified ELCAN refit and restoration · Verified HAMR refit and restoration · Verified LPVO refit and restoration · Verified Vudu refit and restoration · Verified AMG 10 refit and restoration · Verified XM157 refit and restoration · Verified REAP-IR refit and restoration · Verified refit, recovery and restoration of all ten stocks | `tacz:gun/vector45` | .45 ACP · Base 20 · Extended 30/40/50 · AUTO → BURST → SEMI · First-person magazines and reloads checked |

## Ammunition

The 25 official recipes were exercised in Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival. Each ammo ID passed output-count, stack-limit, partial-stack merge, missing-ingredient and token-replay checks. With full inventories, 24 recipes preserved the inventory without crafting. The .50 BMG recipe placed its output in the slot freed by consuming a copper-ingot stack.

The representative reloads in the table are from this pass. Each used one crafted round and preserved the other ammo stack, including its stored data. All remaining original reserve stacks matched by slot, count and serialized hash at save, reopen with the local display pack removed, reopen with the server-authority pack also removed, and reopen after both packs were restored. The identical Java 21 plugin passed item PDC, amount and stack-limit round trips for all 25 IDs on Paper 1.21.4.

Earlier samples separately exercised empty and tactical reloads of crafted `tacz:300blk` in the MCX Spear LT and used crafted `tacz:50bmg` in the M107, HM50B and M95. The earlier P90 tactical reload used 34 of the 48 crafted `tacz:57x28` rounds. The individual gun sections record the 12g iron ammo box and equipment-specific visual or gameplay checks.

This pass used the Paper console and the Fabric integrated server. It did not include rendered gameplay frames, physical controls or a live upstream Forge comparison.

| Full ID | Official recipe | Craft count / stack limit | Empty inventory stacks | Referencing guns / sampled gun ID |
| --- | --- | ---: | --- | --- |
| `tacz:12g` | `tacz:ammo/12g` | 18 / 36 | 18 | 7 / `tacz:aa12` |
| `tacz:22wmr` | `tacz:ammo/22wmr` | 100 / 64 | 64 + 36 | 1 / `tacz:taurus943` |
| `tacz:300blk` | `tacz:ammo/300blk` | 45 / 50 | 45 | 1 / `tacz:mcx_spear_lt` |
| `tacz:308` | `tacz:ammo/308` | 60 / 48 | 48 + 12 | 7 / `tacz:scar_mk20` |
| `tacz:30_06` | `tacz:ammo/30_06` | 32 / 36 | 32 | 3 / `tacz:lonetrail` |
| `tacz:338` | `tacz:ammo/338` | 18 / 30 | 18 | 2 / `tacz:ai_awp` |
| `tacz:357mag` | `tacz:ammo/357mag` | 48 / 48 | 48 | 2 / `tacz:deagle_golden` |
| `tacz:40mm` | `tacz:ammo/40mm` | 6 / 6 | 6 | 1 / `tacz:m320` |
| `tacz:45_70` | `tacz:ammo/45_70` | 36 / 48 | 36 | 1 / `tacz:springfield1873` |
| `tacz:45acp` | `tacz:ammo/45acp` | 30 / 60 | 30 | 6 / `tacz:p320` |
| `tacz:46x30` | `tacz:ammo/46x30` | 48 / 60 | 48 | 1 / `tacz:hk_mp7a1` |
| `tacz:500mag` | `tacz:ammo/500mag` | 32 / 42 | 32 | 1 / `tacz:taurus500` |
| `tacz:50ae` | `tacz:ammo/50ae` | 36 / 48 | 36 | 2 / `tacz:deagle` |
| `tacz:50bmg` | `tacz:ammo/50bmg` | 24 / 30 | 24 | 3 / `tacz:m107` |
| `tacz:545x39` | `tacz:ammo/545x39` | 45 / 60 | 45 | 3 / `tacz:ak12` |
| `tacz:556x45` | `tacz:ammo/556x45` | 45 / 60 | 45 | 11 / `tacz:urgi` |
| `tacz:57x28` | `tacz:ammo/57x28` | 48 / 60 | 48 | 1 / `tacz:p90` |
| `tacz:58x42` | `tacz:ammo/58x42` | 40 / 60 | 40 | 2 / `tacz:qbz_191` |
| `tacz:68x51fury` | `tacz:ammo/68x51fury` | 40 / 60 | 40 | 0 / N/A |
| `tacz:762x25` | `tacz:ammo/762x25` | 45 / 60 | 45 | 0 / N/A |
| `tacz:762x39` | `tacz:ammo/762x39` | 35 / 60 | 35 | 4 / `tacz:ak47` |
| `tacz:762x54` | `tacz:ammo/762x54` | 60 / 60 | 60 | 2 / `tacz:svd` |
| `tacz:792x57` | `tacz:ammo/792x57` | 48 / 36 | 36 + 12 | 1 / `tacz:kar98` |
| `tacz:9mm` | `tacz:ammo/9mm` | 50 / 60 | 50 | 7 / `tacz:glock_17` |
| `tacz:rpg_rocket` | `tacz:ammo/rpg_rocket` | 3 / 6 | 3 | 1 / `tacz:rpg7` |
