# Fixed default pack attachment audit

**EN** / [한국어](ATTACHMENT-COVERAGE.ko.md)

This audit compares 128 attachment indexes, 104 official recipe results and 70 guns in the pinned TaCZ `1.2.0-hotfix-forge-mc1.20.1` pack with public main `bcfb8dc`. The port workbench offers **58** attachments, including standalone Contender, 552, T2, 1P87, Coyote, OKP-7, SRS-02, APM4s, UH-1, TA31, C79, QMK152, MK4ERT, MK5HD, XL50, ELCAN, HAMR, LPVO, Vudu, AMG 10, XM157, REAP-IR, Scout, Retro and the M1866 and Springfield scopes, RMR, SRO and the pistol versions of ACRO, DeltaPoint, FastFire and PK-06, the InfiTac FMP13 and the T1. All 58 passed crafting, refit and restoration on both survival servers across the test passes. `tacz:misc/blood_strike_1` is a Minecraft painting recipe excluded from the attachment totals.

[Compatibility for all 70 guns](ATTACHMENT-COMPATIBILITY.tsv) · [Default pack audit](DEFAULT-PACK-COVERAGE.md) · [Earlier visual and runtime evidence](VERIFICATION.md)

## Counts

| Official slot type | Official indexes | Official recipes | Port crafting verified on both |
| --- | ---: | ---: | ---: |
| `scope` | 47 | 36 | 36 |
| `stock` | 18 | 12 | 10 |
| `extended_mag` | 18 | 18 | 12 |
| `muzzle` | 22 | 20 | 0 |
| `grip` | 16 | 13 | 0 |
| `laser` | 7 | 5 | 0 |
| Total | 128 | 104 | 58 |

## Official eligibility and port refit

The Forge JAR’s `AbstractGunItem.allowAttachment`, `SlotAdapterHelper` and `AllowAttachmentTagMatcher` were compared with the pack’s `allow_attachment_types` and nested tags. **2,856 pairs** match both a native host slot and a direct allow rule. Selecting a scope adapter makes 941 pairs eligible, including 343 outside the direct set. The six adapters have separate indexes. The TSV separates selected-adapter rules, factory payloads, virtual built-ins and per-host effect overrides. These are pack and code-derived counts.

The product’s `GunPackCatalog` and the Paper and Fabric refit paths expose **1,476 direct pairs covering 58 part IDs**. Sixty-two guns can open refit and have an accepted part. The official `tacz:scope_contender` recipe makes one from ten iron ingots and two amethyst shards. All six guns that receive it at crafting also accept it in refit, and all 24 official direct hosts accept it. Both survival environments verified first recovery, exchange and reinstallation on AI AWP, M700, HM50B, M95 and LoneTrail separately from the existing M107. Including three factory stocks, nine guns receive an item attachment at crafting. The Desert Eagle, MP5A5, MP7A1, M16A4, MK18, MRAD, SPR-15 HB, Taurus 500, UMP45 and Vector have the official scope slot and direct scope_lowsight tag. MRAD starts with an empty optic slot and MK18 retains its factory B5. Both survival refit tests used server console or integrated server hooks. The 4.25× view, 36° model FOV, both-hand projection and depth were checked with CPU probes.

## The 24 entries without recipes

- Seventeen are referenced by gun data as virtual choices, defaults or dedicated display entries. These include the AUG and P90 built-in optics, SVD PSO-1, HM50B PSG stock and OEM options.
- `sight_acro_rifle`, `sight_deltapoint_rifle`, `sight_fastfire_rifle` and `sight_pk06_rifle` are rifle-form indexes with their own display and compatibility tags. A standalone recipe or survival acquisition route for those IDs is unverified. The `deltapoint_rifle_data` adapter-variant definition and the `sight_deltapoint_rifle` attachment index are distinct.
- `grip_cqr` and `laser_peq15` are hidden indexes referenced by tags. `oem_stock_removed` has tag references and no built-in or factory reference was found. Ordinary survival acquisition and use of these three are unverified.

## Display, effects and runtime samples

At the earlier baseline, Paper 26.4 non-operator survival and Fabric 26.4 singleplayer each crafted all 17 supported parts. Ingredient shortage, full inventory, incompatible parts and token replays preserved inventory. Seventeen representative refits per environment preserved gun IDs and full part names, lore and tags through installing, exchanging and recovering. EXP3 followed its existing remove-before-replace rule. Each reopen restored 17 loose parts and 17 fitted guns. The identical Java 21 Paper JAR passed 17 attachment PDC round trips on Paper 1.21.4.

Earlier automated Fabric checks decoded 17 icons and exercised representative optics and stock meshes, magazine tiers and empty reload clips, and the no-pack icon fallback. Contender, AUG and P90 optic resources were sampled separately. Earlier verification records include actual captures of icons, aiming and selected reloads. This pass used the console and integrated server. Rendered gameplay, physical input and the live Forge refit screen remain unverified in this pass.

The four extended-magazine families apply capacity and reload profiles to supported hosts. The six ammo modifiers under the same official slot type need a separate behavior path. Optic zoom and aim appearance, stock models and selected OEM branches use existing renderer paths. General effect composition for recoil, aim time, damage and sound, functioning lasers and bipods, and selectable slot adapters remain open.

### Standalone Contender

The official attachment recipe was added on public main baseline `8b443d5`. Both survival tests crafted the standalone part, then installed, exchanged and recovered it on all nine refit hosts. Five factory-only hosts refused the standalone part, as did the EXP3 and 98k control hosts. The M107 returned a standard part on its first factory removal and accepted it again. Insufficient ingredients, no room and stale or duplicate requests preserved inventory. Reopen, removal of the authoritative and display packs, and restoration preserved the part, names, lore, tags, gun IDs, mode and ammo. The prior Fabric build connected to the new Paper server and the server accepted the existing-format craft request. The same Java 21 JAR passed loose and fitted PDC checks on Paper 1.21.4.

Automated checks verified the preview ID, local icon, model alignment and the 4.25× definition for all nine hosts. The no-pack case used the display fallback and missing or incompatible model resources were rejected. The earlier upstream lens-composition limit remains. This pass did not verify rendered gameplay or physical input.

In first person, Contender clips the reticle to the four authored ocular faces and uses the same atlas alpha for the depth pass behind the lens. The rim and nearer gun surfaces keep their depth test. CPU projection across 24 hosts, both hands and depth ranges, aim at 0.85 and 1.0, standing, walking, recoil and partial overlap produced 3,840 samples. After the fix, the samples had no reticle outside the aperture, no gun pixels showing from behind the lens and no lost in-lens marks. One extra boundary point was sampled. The optic retains 4.25× magnification and a 36° model FOV. Forge lens compositing and live GPU output remain unverified.

### Standalone 552 crafting and exchange

The official `tacz:sight_552` recipe produces one from 12 iron ingots, five gold ingots, six redstone dust and four glass blocks. EXP3, 552 and T2 each support their 49 official direct hosts, subject to the scope slot and each part’s own direct tag. Paper non-operator survival and Fabric singleplayer survival each checked all 69 added combinations for installation of crafted parts, exchange, exact recovery and persistence after reconnect and pack restoration. The Fabric first-person reticles use the ocular alpha boundary as the pinned Forge stencil does. Across 4,704 matched poses covering both hands and depth ranges, outside-lens pixels dropped from 23,120 to zero. Another 22,344 edge and recoil samples had zero outside pixels, inside losses, additions, colour changes or foreground occlusion changes. Folder and official JAR ZIP loading matched, with one image decode per loaded model and fallback for missing resources. These are CPU projection results. Live GPU output remains unverified. The M4A1 keeps its legacy EXP3 slot and stores the complete 552 item under its full ID. Its refit menu requires removing an installed optic before installing another. Factory payloads and adapter rules keep their existing scope.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival covered installation, exchange with EXP3, recovery, material and space shortages, incompatible parts and stale or duplicate requests. Part names, lore and tags, equipment IDs, modes and ammunition survived pack removal and restoration. Checks covered six factory Contender hosts, existing EXP3 and 98k items, the existing-format server craft request with the prior Fabric build connected, and the identical Java 21 JAR on Paper 1.21.4.

On baseline `2433fe1`, both survival environments verified the M4A1 with legacy EXP3, bare and 552 configurations. Detach-first exchange, full inventory, stale and duplicate tokens, slot changes, same-ID offers and incompatible parts kept the gun and both parts intact. The installed 552 and its metadata survived pack loss, restoration and reconnect. The preceding Fabric build connected to Paper and the server accepted the existing refit request format.

Automated Fabric checks verified the local icon, alignment and 1.5× zoom with 35° model FOV for all 26 hosts. Contender, EXP3, 98k and built-in AUG and P90 optics retained their resource paths and fallback behavior. Upstream weight, aim-time and spread modifiers, gameplay frames and physical input remain outside this verification.

### T2 standalone crafting and exchange

The official `tacz:sight_t2` recipe produces one from six iron ingots, one redstone dust and one glass block. The port checks the full T2 ID against its own direct allow tags and supports all 49 official direct hosts, the same set as the 552.

In both survival environments, we crafted the T2, fitted it to 25 pack guns, exchanged it with the 552 and recovered the original items. The M4A1 keeps its EXP3 storage and requires detaching the current sight before fitting another. T2 and 552 keep their own IDs and original items. Inventory shortage, incompatible items and stale or duplicate requests preserved equipment IDs, modes, ammunition, stocks and the recovered item metadata. Restart and missing-pack recovery preserved the fitted items. The previous Fabric client connected and the server accepted its existing recipe and refit request formats. The same Java 21 Paper JAR passed 1.21.4 PDC checks.

Fabric automation checked local T2 icons, model alignment, 1.5× zoom and 35° model FOV on all 26 hosts. It also checked missing resources and earlier optics. Live gameplay frames and physical input remain unverified.

### 1P87 and Coyote crafting and exchange

Each official recipe produces one sight from eight iron ingots, four redstone dust and two glass blocks. The port associates each full ID with its own recipe, preview, request and local display. Each sight supports all 49 official direct hosts, subject to its own slot and direct allow tags.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival verified distinct outputs, exchange, recovery and restoration for all 52 host/sight combinations. Both rejected a previous selection's token when the ingredients could also craft the current selection. M4A1 requires detaching the current sight first, and existing EXP3, 552 and T2 state retained its identity. The test with only the 1P87 definition removed preserved the fitted 1P87 and verified Coyote crafting, recovery and reinstallation. Automated catalog tests also checked the reverse tag boundary and a malformed Coyote recipe.

Fabric automation checked separate icons and model resources, 1.5× zoom, 40° model FOV and missing-resource behavior. The same Java 21 Paper JAR passed the Paper 1.21.4 PDC checks. A previous Fabric build connected and the server accepted existing-format crafting and refit requests. Live gameplay frames and physical input remain unverified.

### OKP-7 and SRS-02 crafting and exchange

The OKP-7 recipe produces one sight from four iron ingots, four redstone dust and two glass blocks. The SRS-02 recipe produces one from six iron ingots, two redstone dust and two glass blocks. The port checks each full ID, recipe, preview, token and direct allow tags independently. Each sight supports all 49 official direct hosts, subject to its own slot and direct allow tags.

Both survival environments verified the 52 host/sight combinations, refit recovery and restart. Tokens issued for a previous selection and the other sight's ingredient set were rejected. Existing 552, T2, 1P87 and Coyote items retained distinct identities during exchange. M4A1 retains the legacy EXP3 slot and detaches the fitted sight before installing another. Removing only the OKP-7 index preserved fitted OKP-7 items and allowed SRS-02 crafting, recovery and reinstallation.

Fabric automation checked separate icons, missing-resource behavior, 1.5× zoom and model FOV of 45° for the OKP-7 and 40° for the SRS-02. The same Java 21 Paper JAR passed Paper 1.21.4 PDC checks. A previous Fabric build connected and the server processed the existing crafting and refit request formats. Live gameplay frames and physical input remain unverified.

The 1P87, Coyote, OKP-7 and SRS-02 now cover the same 49 official direct hosts each. Both survival environments checked all 92 new pairs for exchange, exact recovery and persistence through reconnect and pack restoration. Each sight also passed installation and recovery on the M4A1, P90 and HK416D with only the EXP3 index removed. CPU projection checked the 1.5× zoom and model FOVs of 40°, 40°, 45° and 40° respectively, both hands and idle, walking, recoil and edge poses. Fabric first-person reticles now clip to the upstream ocular alpha boundary. Outside-lens pixels dropped from 31,224 to zero in the same 6,272 CPU samples, and the additional 29,792 edge and recoil samples had no outside pixels. Both sets had zero inside losses, additions, colour changes or foreground occlusion changes. Folder and official JAR ZIP results matched, with one image decode per load and fallback for missing, invalid and oversized resources. Live GPU output remains unverified.

### APM4s crafting and magnified display

The APM4s recipe produces one sight from six iron ingots, two redstone dust and two glass blocks, the same quantities as the SRS-02 recipe. Both survival environments verified distinct previews, tokens and item IDs, exchange, recovery and restoration on all 49 official direct hosts, including 23 additional hosts. This includes the M4A1's detach-first workflow and legacy EXP3 storage. When the APM4s authority index was missing, the installed item was preserved and SRS-02 crafting and refit still worked.

The fixed pack declares the APM4s as a magnified scope with 2× zoom, 38° model FOV and a 0.5-model-unit idle height adjustment. The original first-person positioning code fades that offset with ADS height progress. Fabric CPU checks confirmed the offset at idle, half aim, 0.85 and full aim on all 49 hosts, the mounted objective lens, eyepiece ring and illuminated center reticle. From 0.85 aim progress, the authored ocular geometry masks the hand model. The APM4s center reticle is submitted closer along the same viewing rays, preserving its projected position and size. Automated checks used the 26.4 hand projection and submitted geometry for both hands. The original stencil, separate lens compositing and refit camera transitions remain outside this rendering path. Live gameplay frames and physical input remain unverified.

### UH-1 crafting and in-sight readouts

One UH-1 uses 15 iron ingots, six gold ingots, eight redstone dust, four glass blocks, two observers and one eye of ender. The result tooltip lists the last two ingredients. All 49 upstream direct hosts are supported. Both survival environments verified independent crafting and 23 new replacement, recovery and restoration pairs for each optic, including the built-in Desert Eagle and HK416D. Each optic remained usable without the EXP3 index. M4A1 preserves its detach-first rule and legacy EXP3 storage.

Fabric loads the local icon and ocular geometry with 1.75? zoom and 35? model FOV. It draws the illuminated reticle and the two text_show anchors. Ammo is the server's magazine count plus any chambered round. At 0.9 aim progress the rangefinder samples every two client ticks, up to 256 blocks. It displays the nearest block or tracked entity on the loaded ray as a three-digit distance, with --- m for a miss. Impact prediction is disabled. Automated checks covered both hands' submitted reticle and text positions, depth, a block hit and the unloaded boundary. Forge stencil and lens composition, its corrected entity hitboxes, live frames and physical input remain unverified.

Follow-up UH-1 automated checks exercised the nearest eligible entity, cover, same-vehicle and spectator exclusion, the 0.9 aim threshold, the two-tick cadence and resets after releasing aim or switching gear. Targets also require a loaded origin chunk when their expanded bounds overlap the loaded ray. These checks supply controlled world and entity doubles. The installed client tick path displayed 200 for a 200-round magazine with no chambered round and 101 for 100 plus one chambered round, excluding reserve ammo.

Fabric clips APM4s and UH-1 division geometry against the authored ocular alpha boundary. The APM4s clip retains the small depth offsets of its seven overlapping faces. Its existing illuminated dot depth and height adjustment remain in effect. The UH-1 division contains the ring reticle and textured indicators. Its ammo and range glyphs belong to the separate text branch of the scope body and keep their own submission and depth. In 3,136 matching CPU poses across both hands and both depth ranges, the exterior pixels dropped to zero. In a further 14,896 edge and recoil poses, one UH-1 sample per depth range fell within 0.00020 pixel of a sampled ocular alpha edge. The CPU comparisons found no missing or added interior pixels, color changes or changes to normal occlusion. Live GPU output and upstream lens compositing remain unverified.

### ACOG TA31 crafting and magnified display

The official recipe uses ten iron ingots, three amethyst shards and eight redstone dust for one sight. All 44 upstream direct hosts are supported. Both survival environments passed crafting, exchange, recovery, restoration and the M4A1 detach-first and EXP3 compatibility cases. Golden Desert Eagle, M1014, Rhino 357 and SPAS-12 rejected TA31 installation.

Fabric reads the local model and icon, with 2.5× zoom, 30° model FOV and a 0.5-model-unit idle height adjustment. The authored ocular masks foreground geometry. The illuminated reticle renders closer along the same viewing rays and its side marks use texture coordinates cropped to the ocular width. Automated checks covered both hands, projected depth and the idle height fade. Upstream lens distortion, aberration, edges, vignette and tint composition are unsupported. Live first-person frames and physical input remain unverified.

### C79 crafting and magnified display

C79 and TA31 each use ten iron ingots, three amethyst shards and eight redstone dust. The workbench uses each full ID for its preview, craft token and output. C79 and TA31 support the same 44 upstream direct hosts. Both survival environments passed replacement, recovery, restoration and rejection on Golden Desert Eagle, M1014, Rhino 357 and SPAS-12. M4A1 preserves detach-first and legacy EXP3 storage. With either definition absent, installed parts survived and the remaining sight could still be crafted and refitted.

Fabric uses the local C79 icon, 3.75× zoom, 36° model FOV and a 1.25-model-unit idle height adjustment that fades to zero with ADS. Automated checks examined the authored ocular and illuminated sight line in both hands. Upstream lens distortion, chromatic aberration, vignette and tint composition are unsupported. Live first-person frames and physical input remain unverified.

Each sight checks its own direct tag and the scope slot on the same 44 upstream hosts. Adapter routes are excluded. Paper non-operator and Fabric singleplayer survival each covered 66 added refits, exchanges and exact recoveries. Each environment reloaded a fitted sample from all 22 new hosts and the three loose sights across reconnect and pack recovery. The three first-person reticles are clipped to the projected ocular boundary. TA31 and QMK152 retain the same screen rays and move forward only where the port’s ocular depth pass would hide the line itself. Housing and gun depth tests are preserved. Across 5,088 CPU projection samples using all 44 hosts, both hands, two depth ranges and idle, walking, recoil and edge inputs, no reticle pixels remained outside the aperture. The changes recovered 4,364 TA31 and 10,940 QMK152 pixels previously hidden by the ocular depth pass. TA31 lost eight previously visible pixels at the boundary and sampled a different color at six pixels. C79 and QMK152 had no additional or missing pixels in the previously visible region. Folder and ZIP renders matched. Live GPU and upstream lens compositing remain unverified.

### QMK152 crafting and magnified display

QMK152 makes one from twelve iron ingots, eight amethyst shards and ten redstone dust. Both survival environments verified distinct previews, craft tokens, quantities and item IDs for QMK152, C79 and TA31. QMK152 passed refit and exact recovery on all 44 upstream direct hosts. Persistence was verified across the earlier and expanded reconnect samples. Golden Desert Eagle, M1014, Rhino 357 and SPAS-12 rejected installation. The M4A1 kept its detach-first rule and original EXP3 data. Removing one QMK152 or C79 definition preserved saved parts and left the other optics available.

Fabric reads the local optic, with 3.25× zoom, 50° model FOV and an idle height adjustment of 0.5 that reaches zero at full ADS. Upstream’s views array selects view 2 and falls back to the sole authored scope_view. The port uses the authored ocular and illuminated reticle. Both hands passed automated projection and depth checks. Local index, model, texture and icon availability was tested separately. Ocular clipping during movement was checked with CPU projection. Upstream’s separate lens composition remains unsupported. Live first-person frames and physical input remain unverified.

### M1014 and M870 shotgun extensions

All four official hosts now accept the three existing shotgun extension parts. The M1014 holds 6, 8, 10 or 12 rounds in the tube, and the M870 holds 5, 6, 7 or 8. Each has a separate chamber. The M1014 retains the port's single-shell branch (D-065). The original two-shell branch remains outside this support. The M870 keeps its independent cycle, which moves one round from tube to chamber without consuming reserve.

Both survival environments verified base and all three extension levels in empty and tactical reloads. Refit returns the rounds in the tube, keeps the chambered round and restores the original part with its metadata. Folder and ZIP model checks use each tier's tube geometry and the same single-shell clips across tiers. Display evidence is CPU-based. Live GPU output and physical input remain unverified.

### AUG, M16A1, Mk14, QBZ-95 and SKS Tactical standard magazines

These five guns complete the 29 official direct hosts for each standard extended magazine. AUG, M16A1, Mk14 and QBZ-95 share their base reload timing and clips across all three extensions. SKS Tactical uses the official script timing for the base magazine and each tier, and tier-specific extended reload clips. The separate chamber and original firing modes apply. The new QBZ-95 client receive limit is 75. Its previous client used the generic 64-round limit. Both survival environments covered 40 reload combinations and 30 exchanges or removals. Shutdowns on either side of feed and pack restoration on QBZ-95 tier 3 preserved 74 magazine rounds, one chambered round and 34 reserve rounds after feed.

### M4A1, HK416D and MK18 stock exchanges

M4A1, HK416D and MK18 each accept the three craftable stocks: M4SS, HK Slim Line and Militech B5. The first recovery of an ID-only factory stock returns one standard item. Swaps and later recovery retain the installed item, including its name, lore and tags. M4A1 retains its empty slot and virtual stock choices. An empty HK416D slot leaves the receiver visible, and MK18 returns to its virtual tactical stock. Both survival environments checked all nine pairs through the server refit path and reloaded each rifle with its third-stage magazine and a cross-mounted stock. Folder and ZIP stock geometry matched in CPU checks. Missing attachment assets use the base model. GPU first-person output remains unverified. Stock-specific numeric modifiers are outside current support.

### Three physical stocks on thirteen additional guns

AK-12, FN EVOLYS, G36K, M16A4, MCX Spear LT, Mk14, QBZ-191, QR-24, SCAR-H, SCAR-L, SCAR Mk20, SPR-15 HB and TEC-9 accept M4SS, HK Slim Line and Militech B5. These 39 direct pairs use an empty stock slot until a physical item is mounted. The default mesh does not yield a part. Both survival environments verified mounting, exchange, exact item recovery and the existing nine pairs through the game server. CPU checks covered both folder and ZIP resources, the stock_default branch, the matching adapter and base fallback when the attachment display is unavailable. GPU output remains unverified. Stock-specific numeric effects are outside current support.

AK-47, AK-74M, HCAR, HK G3, MP5A5, HM50B, RPK, SKS Tactical, SPAS-12, URGI and Vector add 33 official direct pairs. Paper 26.4 non-operator survival and Fabric 26.4 integrated survival each verified all 33 new and 48 existing mounts, exchanges and exact recoveries. Each environment reloaded one fitted sample per host through reconnect, a missing definition, and whole server pack removal and recovery. The older Fabric client reconnected to Paper. Forge specifies a factory-time virtual selection for nine guns. AK-74M and SPAS-12 list choices without a selected default. Removing a physical part in the port restores the seven selected model branches, the display-only CTR on HCAR or PSG on HM50B, or the base geometry on AK-74M and SPAS-12. The visual defaults create no stored or recoverable items. The three stocks now cover 27 official hosts each, for 81 direct pairs. Folder and ZIP CPU checks agreed on mounted geometry and missing-model fallbacks. GPU output and stat modifiers remain outside this verification.

### CTR stock direct refit

The CTR stock recipe yields one item from 18 iron ingots, four gold ingots and four leather. It uses the official stock slot and direct tag on 27 hosts. Paper 26.4 non-operator survival and Fabric 26.4 integrated survival each verified mounting, exchange and exact recovery across the 27 CTR pairs and the 81 existing stock pairs. The HCAR's virtual CTR is a display on an empty saved slot. Removing it yields nothing, while an installed item returns exactly one original with its name, lore and tags. After removal the default display returns. Folder and ZIP CPU checks found one identical CTR mesh in either state. If that shared model is missing, both states use the base gun geometry and any saved physical item remains intact. Reconnect, missing CTR data, whole server pack removal and restoration, and an older Fabric client on Paper were checked. The four stocks cover 108 direct pairs. Live GPU output and stat effects were not verified.

### Six more craftable stocks

AK-12, Carbon Bone C5, MOE, RipStock, SBA3 and Tactical AR (Magpul CTR) use the fixed pack's stock slot and direct rule on the same 27 hosts. AK-12 and SBA3 each use 14 iron ingots and five leather, MOE and RipStock each use 12 iron ingots and five leather, and Carbon Bone C5 uses 12 iron ingots and three leather. Tactical AR and the existing Heavy CTR each use 18 iron ingots, four gold ingots and four leather. Preview, token, output, icon and saved IDs stayed distinct across the three equal-material groups. Paper 26.4 non-operator survival and Fabric 26.4 integrated survival each verified mounting, exchange and exact recovery on 162 new and 108 existing pairs. The tests covered one stored sample per host, a missing Carbon Bone C5 definition, whole server pack removal and restoration, and an older Fabric client on Paper. The shared catalog separately rejected the correct recipe and 27 pairs for each missing definition. Folder and ZIP CPU checks compared models, adapters, icons and missing-model fallbacks. Factory parts and the HCAR's virtual CTR remain intact. Ten craftable stocks cover 270 direct pairs. The SPAS-12-specific parts, stat modifiers and live GPU output are outside this verification.

### M4A1 and HK416D standard extended magazines

The built-in M4A1 and HK416D use the three standard extensions and share the existing 5.56 ammunition. The M4A1 holds 40/50/60 with an extension, while HK416D holds 40/50/100. Both keep their separate chamber, AUTO and SEMI modes, storage IDs, scope and stock fields and the existing request and state formats. The current client accepts magazine counts up to 60 and 100, respectively. The previous Fabric client accepts up to the base limit of 30. Both survival environments covered 16 reload combinations and 12 exchanges or removals. Following shutdown on either side of feed and pack restoration, the tier-3 HK416D retained 99 rounds in the magazine, one chambered round, 84 rounds in reserve, its mode and its attachments.

### Glock 17, B93R and Desert Eagle light magazines

The three built-in guns complete the 17 official direct hosts for each light magazine. Glock 17 and B93R share 9mm. The regular Desert Eagle uses .50 AE and has independent capacity and timing from the Golden Desert Eagle. Usual fire modes and separate chambers are preserved. The state channels and item storage identifiers are unchanged. The current client accepts counts up to the official third tier. Older clients retain their original receive limits. Both survival environments checked 24 reload combinations and 18 magazine exchanges or removals. The Desert Eagle tier-3 sample retained 11 rounds in the magazine, one chambered round and 56 reserve rounds after shutdown and reconnect.

### M1911, M9A4 and Timeless 50 light magazines

These three guns use the existing three light magazine recipes and accept only the light family. The official magazine capacities, including each base value, are 7/9/12/14 for M1911 (.45 ACP), 17/20/25/30 for M9A4 (9mm), and 8/9/11/13 for Timeless 50 (.50 AE). Their separate chamber and SEMI mode are unchanged. Refit returns magazine rounds and keeps the chambered round and the original attachments. Both survival environments covered part crafting, exchange, removal and full-inventory refusal. Model and HUD checks used CPU probes.

### M107 sniper extended magazines

The M107 accepts levels 1–3 of the existing sniper magazines, completing the five official direct hosts for each part. Base and extended capacities are 10, 12, 14 and 20 rounds, with the chamber counted separately. All four levels use the same clock. Empty reloads feed at tick 86 and end at 105. Tactical reloads feed at tick 66 and end at 87.

Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival each covered eight reload combinations, ammunition returns, preservation of original parts, Contender and REAP-IR exchange, and pre/post-feed reconnects. The Fabric model selects four magazine branches. Base and level 1 share the default clips, and levels 2 and 3 share each `_xmag` variant. The HUD and mesh submission were checked on the CPU. Live GPU output and physical input remain unverified.

### REAP-IR crafting and two saved views

The REAP-IR 2-4x Thermal Scope uses 16 iron ingots, 12 copper ingots, three amethyst shards, 16 redstone dust, 12 glowstone dust and six shroomlights. Its scope slot and direct tags select the same 44 hosts as the XM157. Both survival environments verified crafting, exchange, exact recovery and restoration.

The 2.5× and 4× views share the original aiming locator and a 30° hand-model FOV. The 0.5-unit idle height and 1.1× aiming duration multiplier follow the pinned definition. The reticle is visible inside the authored aperture with the regular Fabric scene. The usual reticle depth compression put this short scope’s reticle in front of the hand near plane. The port uses its existing closer-optic depth path for the REAP-IR, preserving the projected sight line and foreground occlusion. Across 1,056 both-hand CPU projections, the central mark matched the reference without outside pixels or colour changes. Strict pixel-centre and UV checks attributed the remaining candidate pixels to foreground depth or agreement at the pixel centre. Forge's white-hot scene compositing is unsupported. The original REAP-IR definition has no rangefinder. Live GPU output remains unverified.

### XM157 4-8x Fire Control Optic

The XM157 makes one attachment from 24 iron ingots, 12 amethyst shards, eight glowstone dust, 16 redstone dust, three diamonds, two observers and one eye of ender. Its own official direct tags and scope slot checks select the same 44 hosts as the AMG 10. Both survival paths verified crafting, exchange, exact recovery, reconnect and pack restoration.

The 4.25× and 8.25× views share one aiming locator, with hand-model FOVs of 45° and 25°. Each part retains its selected view. The port uses the authored reticle, a 0.75-unit idle height and a 0.13-second installed aiming addend. The yellow range readout samples visible blocks and eligible entities up to 512 blocks away every two ticks while aiming. It stops at unloaded chunks. In 1,056 both-hand CPU projections the central mark matched and no reticle pixels remained outside the aperture. Strict pixel and UV checks separated foreground depth from subpixel edges. The ballistic impact prediction marker is unsupported. Live GPU output remains unverified.

### Vortex AMG 10 Scope crafting and three views

The AMG 10 uses 18 iron ingots and eight each of amethyst shards, glowstone dust and redstone dust. The workbench distinguishes it from the Scout by its attachment ID and selection token. Its own official direct tags and scope-slot checks match the 44 Vudu hosts. Both survival server paths verified crafting, exchange, exact recovery, reconnect and pack restoration on those hosts.

The 7.25× and 4.25× views share the magnified locator, with hand-model FOVs of 25° and 40°. The top-mounted 1.25× sight uses the second locator and 60°. The port uses the authored reticles and apertures, the 0.75-unit idle height and the 0.03-second installed aiming addend. Each physical part stores its own view. The 1,584 CPU projections cover both hands, both depth ranges and movement. The central mark matched at each sampled pose, with no visible pixels outside the aperture or reticle colour changes. Strict checks isolated one matching subpixel triangle/UV edge at the same G36K pose in each depth range. Live GPU output and Forge’s additional lens effects remain unverified.

### Vudu crafting and two separate views

Vudu makes one attachment from 14 iron ingots, four amethyst shards, eight glowstone dust and six redstone dust. LPVO uses the same ingredients. The workbench selects the recipe by its own attachment ID and token. The 44 official direct hosts match LPVO and require Vudu’s own direct allow tag and a scope slot. Both survival server paths verified exchange, exact recovery and reconnect on all 44 hosts.

The 6.5× scope uses the straight locator and 30° hand-model FOV. The 1.35× sight uses the canted locator and 60°. Each view uses its authored aperture and reticle. The port applies the 0.75-unit idle height and 0.015-second installed aiming addend. The selected view is stored on the physical part. On 1,056 CPU samples across both hands and depth ranges, the selected reticle left no visible pixels outside the aperture. Strict pixel-center and UV checks attributed the apparent differences to foreground depth and sampling at geometry or texel edges. Central-mark counts matched at the tested poses. Live GPU output and Forge’s full lens compositor remain unverified.

### LPVO crafting and three views on one locator

The pinned recipe makes one LPVO from 14 iron ingots, four amethyst shards, eight glowstone dust and six redstone dust. The 44 official direct hosts match HAMR. The port verifies the LPVO recipe, scope slot and direct allow tags independently. Both survival server paths verified exchange, exact part recovery and reconnect on all 44 hosts.

The views cycle from 6.25× to 3.25× to 1.25× and back, with 30°, 45° and 60° hand-model FOV. All request view 2 and use Forge’s fallback to the only authored locator. The installed part keeps its selection. Requests with outdated revisions, duplicates and values outside the attached optic’s supported views are rejected. The original idle offset of 0.75 model units and the installed aiming addend of 0.03 seconds are retained. In 1,584 both-hand CPU poses, the LPVO reticle kept its authored centre. Moving the reticle depth to the ocular plane preserved the foreground ring?s occlusion. The strict check found two pixels at the SVD ring per depth range before the fix and none after it. The six other reported exterior candidates per depth range fell outside the rendered triangle under strict pixel-centre testing. Live GPU output and the full Forge lens compositor remain unverified.

### HAMR crafting and separate scope and sight views

The pinned recipe makes one HAMR from 18 iron ingots, four amethyst shards and ten redstone dust. All 44 official direct hosts also accept ELCAN. The recipe, scope slot and direct HAMR tags are checked independently. Both survival server paths checked exchange, exact recovery and reconnection on all 44 hosts. The physical part keeps its selected 3.25× or 1.25× view.

The 3.25× scope uses the lower locator and 40° hand-model FOV. The 1.25× reflex sight uses the upper locator and 60°. Each uses its authored aperture and reticle. The port applies the 0.75-unit idle height and 0.015-second installed aiming addend. Both-hand CPU checks covered 1,056 steady and moving poses at two depth ranges. They found zero outside pixels, lost or added inside pixels, colour changes, or foreground overrides. The verified display covers the selected aperture and reticle. Live GPU output and Forge’s full lens compositing remain unverified.

### ELCAN crafting and two saved views

The pinned recipe makes one `tacz:scope_elcan_4x` from 16 iron ingots, five amethyst shards and ten redstone dust. Its 44 official direct hosts match TA31. The port independently checks the scope slot and ELCAN’s own direct tags. Both survival server paths verified exchange, exact part recovery and reconnection on all 44 hosts. The selected 4.25× or 1.25× view follows the physical part through recovery and transfer.

Both views use the single authored scope locator, with 35° and 55° hand-model FOV respectively. The scope uses the pinned 0.75-unit idle height and 0.05-second installed aiming addend. Both views use the magnified path. CPU projection tested 1,056 poses across both hands, two depth ranges and idle or moving poses. At each depth range the initial sweep found six apparent outside pixels and one inside loss and addition. Independent pixel-center and UV sampling found no exterior reticle and no loss or addition at those coordinates. The illuminated central mark kept its pixel count throughout the matrix. Live GPU output and the upstream lens compositor remain unverified.

### XL50 crafting, two saved views and rangefinder

The pinned recipe makes one `tacz:scope_xl50` from 24 iron ingots, 16 copper ingots, 12 amethyst shards, 24 redstone dust, 16 glowstone dust, eight shroomlights, two observers and one eye of ender. Part of the recipe is shown in the result tooltip. All 18 official direct hosts match MK5HD and MK4ERT and exclude adapter-only mounts. The 6× or 10× selection follows the physical scope through exchange, recovery and reconnect. Both views use the same scope locator and 20° model FOV, 0.75 model-unit idle height and a 0.15-second installed ADS addend.

The Fabric scope uses the authored ocular mask and illuminated reticle. The range display samples every two ticks while aiming, up to 256 blocks, with no impact prediction. Its local ray stops at blocks and unloaded boundaries, and tests only on-ray entity hitboxes. The fixed Forge build also uses a scene-depth thermal mask for `THERMAL_WHITE_HOT`; the port supports the ordinary optical view and range display. Thermal rendering, lens compositing and live GPU output are outside the verified scope.

The 288 CPU samples covered both hands and depth conventions. Full stationary aim had no visible outside pixels. The synthetic moving poses at 0.85 aim had 80 outside pixels across both conventions. The coordinates traced in one convention were within 0.0065 pixel of the ocular alpha boundary. There were no foreground occlusion overrides. The audit records inside differences against the unclipped projection. The MK5HD three-view regression, including the MRAD 25× boundary samples, matched the earlier results in both depth conventions.

The follow-up traced the 584 previously reported inside losses. The original CPU tolerance admitted 580 samples just outside the source triangles. The remaining four losses and all eight additions remained visible on both paths under strict sampling near a texel boundary. At 0.85 aim, the Mk14 had 44 left-hand and 39 right-hand samples outside the source marks at each zoom and depth convention. Both center strokes remained visible. Across 32 neighboring samples, the same left-hand Mk14 coordinate at 0.86 aim crossed an alpha boundary by about 0.0000191 texel in both views and depth conventions. These samples established no foreground-rim difference or loss of a reticle stroke, so the renderer remains unchanged. The reference evaluates the authored ocular alpha, depth and fan on the matched pose. Live Forge GPU composition remains unverified.

### MK5HD crafting and three saved views

The pinned recipe produces one `tacz:scope_mk5hd` from 24 iron ingots, 10 amethyst shards, eight glowstone dust and eight redstone dust. Its 18 direct scope hosts exactly match the MK4ERT set. Both survival environments checked all 18, including exact exchanges, recovery and restoration. Six factory Contender scopes could be recovered and reinstalled. The SVD returns to its built-in PSO-1 when the physical slot is empty. P90 accepts Scout and rejects MK5HD.

The selected view belongs to the physical part and follows it through exchange, removal, transfer and rejoin. The existing optional view channel preserves its byte layout. The server validates the full installed ID, current equipment, slot, aim and attachment revision. The order is 5×, 25×, 1.25× with 27°, 10°, 60° model FOV. Both magnified views use the authored `scope_view_2` and its division; 1.25× uses the separate reflex view, division and ocular surface. Fabric reads the 1.25 model-unit idle height, the installed part's 0.13-second ADS addend, and the active AMMO label and magazine-plus-chamber count. The fixed pack's rangefinder example is commented out. The renderer approximates the selected view with the local ocular alpha and foreground depth; upstream dual-lens background composition and live GPU output were not verified. CPU checks covered both hands and two depth conventions. Paper 1.21.4 passed the fitted item round trips using the same Java 21-compatible plugin build.

The 432 CPU samples left zero visible reticle pixels outside the ocular boundary. The moving MRAD samples at 25× differed by four pixels on triangle edges. Storage was checked after joining with an older Fabric build. Local switching without the optional channel was exercised in an isolated JVM.

### MK4ERT crafting and 8× sight display

MK4ERT makes one from sixteen iron ingots, eight amethyst shards, eight glowstone dust and eight redstone dust. Both survival environments verified crafting, exchange, exact recovery and restoration on all 18 official direct hosts. AI AWP, FN EVOLYS, HM50B, LoneTrail, M16A4, M700, M95, MRAD and SPR-15 HB join the original nine. P90 and M4A1 rejected MK4ERT. The M107's factory Contender and the M4A1's stored EXP3 retained their existing recovery and persistence rules.

Fabric reads the local icon and first scope view. It uses 8× zoom, 25° model FOV and an idle height offset of 0.5 that fades to zero at full ADS. Automated checks covered projection, ocular depth and near-plane clipping in both hands, with separate missing-index, model, texture and icon checks. Upstream lens composition and stencil masking are unsupported. Live first-person frames and physical input remain unverified.

A CPU raster check of the 18 MK4ERT hosts covered both hands and depth ranges, 0.85 and full aim, standing, walking, synthetic movement, recoil and partial aperture overlap (2,736 samples). It accounted for texture alpha, face orientation, gun and rim depth, and the fixed Forge ocular stencil. The first-person reticle now clips to the two authored ocular planes, including transparent corners and the hand near plane. Across the samples, visible pixels outside the aperture dropped from 2,971,672 to zero. Of 6,578,600 previously visible inside pixels, 128 were absent and 42 additional pixels appeared at sampling boundaries. Pixels retained inside kept the same sampled color, and no pixel hidden by the previous depth checks was exposed. The old centroid counts cannot determine visibility. These are CPU projection results. Live GPU rendering and the original separate lens compositing remain unverified. The MK4ERT loader checks the existing PNG header and 1024 px limit before decoding. It uses the same decoded pixels for the ocular mask and texture upload. The stock atlas and a 1024 px sample produced identical pixels in folder and ZIP packs. Oversized, damaged and missing textures fell back through the same asset path in both formats.

### M16A1 Retro and the built-in SVD PSO-1

The workbench makes one Retro 2X from eight iron ingots and one amethyst shard. Only M16A1 accepts it in direct refit. Paper 26.4 non-operator survival and Fabric singleplayer survival covered exchange with QMK152, exact part recovery and persistence. Fabric uses the fixed pack's 3.25× zoom, 45° model FOV and idle height adjustment of 0.5.

Forge initializes the SVD with a virtual PSO-1 selection and returns no part when a real optic replaces it. In the port, an empty physical slot displays the local pack's default PSO-1 again. It adds no recipe, inventory item or physical attachment data. Both survival environments recovered the original MK4ERT, QMK152 and Contender items. The compatibility table's port_builtin_optic column records default display separately from physical refit and factory item payloads.

The PSO-1 uses 8.25× zoom, 13° model FOV and an idle height adjustment of 1. Its requested second view falls back to the sole authored scope_view. Both optics hide the gun's mount branch when displayed. Both first-person reticles now clip against the authored ocular alpha and depth, including the hand near plane. The Retro and PSO-1 retain their selected marking layers and their mount visibility. The automated selection check confirmed that removing the physical optic restores the SVD default PSO-1.

### Dedicated M1866 and Springfield 1873 scopes

Each recipe makes one scope from 16 copper ingots, four iron ingots and four glass. Previews, crafting tokens, outputs and persistence use the full attachment IDs. Direct refit pairs `tacz:scope_1866_4x` with M1866 and `tacz:scope_1873_6x` with Springfield 1873. Paper 26.4 non-operator survival and Fabric singleplayer survival verified crafting, installation, exact recovery and restoration for both pairs.

Both environments also exercised M1866 individual insertion and cycling and the Springfield's one-round reload with the scopes fitted. M1866 retained the tier-three light magazine.

The local official pack supplies both icons and models. Zoom is 3.25× and 6× respectively, with a 33° model FOV for both. Both crosshairs retain their authored lengths and are clipped against the moving ocular planes. This restores stretches of the crosshair that the fixed trim removed inside the aperture.

The four scopes were compared in 896 CPU poses across both hands and depth ranges, 0.85 and full aim, standing, walking, recoil and partial overlap. The fixed Forge scope path draws the division through an ocular stencil and has separate surround and lens passes. The port handles the selected lines. The comparison found four exterior PSO-1 pixels within 0.00012 pixel of the sampled ocular edge and 106 interior samples within 0.00204 pixel of an ocular or authored line edge. It found no extra interior pixels, sampled color changes or newly exposed depth-masked pixels. Actual GPU output and upstream lens compositing and background layers remain unverified.

A follow-up applied the depth test against the opaque ring before the ocular stencil. The previous outside count covered ocular alpha alone. Forge submits the ring first, so parts of those alpha-covered regions never enter the stencil. Fabric now moves the four reticles back to the ocular depth where needed, retaining their screen coordinates, UVs and previous near-plane clipping. In the four original comparison poses, ring-rejected reticle pixels went from 627, 918, 334 and 3 to zero. Across the same 896 poses the total fell from 217,388 to zero, with no sampled color changes on shared visible lines. Folder and ZIP output matched. Forge’s immediate division fallback applies a second depth test at the authored line depth. The default compositor reuses the stencil and disables depth during its later reticle draw. This distinction is measured separately from the shared ring occlusion. The actual GPU, lens compositing and authored division backgrounds remain outside the CPU check.

The circular inversion reference must use Forge’s own attachment pose. Applying the Forge fan formula to Fabric’s linear positioning and bobbing reproduces 121,104 outside samples across 224 of 896 poses. That count describes a mixed-pose diagnostic. At raw aim 0.85, the fixed pack uses eased X, Y, Z and rotation channels, a separate hand FOV curve, and the rifle walk_aiming track. Reconstructing the four requested walking poses on the Forge side with settled aim and FOV put every mark pixel eligible at the preceding stencil inside the fan. The SVD sample kept 5,972 eligible pixels. An independent ray-plane intersection matched the original proxy raster on all 896 poses, so the scope code was kept. This CPU comparison does not establish the correspondence of live animation times, shader output or the exact composition of scope backgrounds.

A time-based CPU check uses identical input edges, a 20 Hz client tick, matching walk distance and simulated Fabric acknowledgement delays of 0 and 50 ms. Fixed Forge reads the ADS modifier cache from real attachment slots. Retro, M1866 and Springfield 1873 use 220 + 20, 190 + 130 and 220 + 150 ms. The displayed PSO-1 on an empty SVD slot uses the gun's 250 ms; its 120 ms attachment value was incorrectly applied by the previous reference. Forge smooths the hand pose and hand field of view separately and uses raw progress in its scope stencil.

Fabric now uses the three confirmed addends for those exact first-person combinations. Hand pose, hand FOV and reticle submission share that progress. Reversal, switching or removing the optic and loading an optic while aiming start from the current pose. Slot or equipment changes start from the new equipment state. The Springfield height curve and the ocular depth order still apply. The 6,688 matched 60 fps samples and additional 30/120 fps samples distinguish when Fabric submits the markings from when the center is visible. The Fabric 0.85 gate remains and the two implementations still differ in display timing. CPU results cover modeled ticks, the two acknowledgement delays and the projected markings. Live scheduling, GPU output and Forge lens compositing remain unverified.

A stroke-level check separates the horizontal and vertical facets of the M1866 cross and checks their projected intersection. The built-in PSO-1 uses the opaque upper chevron from the `division0` atlas region. The earlier count could report a visible center when only some of a nearby stroke was visible. The fixed pack's `renew` path confirms the vertical smoothstep through 0.85 used for M1866 and the horizontal ease-out cubic used for the built-in PSO-1 in Fabric first person. The cited release frames recovered the M1866 intersection and the PSO-1 chevron while the existing ocular and foreground depth checks continued to apply. These are CPU projection results. The earlier time at which Fabric stops submitting the reticle is tracked separately.

### AUG and P90 built-in optics and the Kar98 98k scope

The fixed AUG division has a fine cross at its center, the P90 illuminated dot has a separate inner mark, and the 98k division has a small rotated central face. The CPU comparison checks those features and the surrounding strokes separately. Fabric clips the AUG and 98k first-person markings against the authored ocular alpha at the actual hand pose. The AUG no longer shortens its arms at a fixed rest pose. The 98k retains the existing surround and hand-depth pass. Its alpha clip applies to the marks. The P90 keeps its existing sight path.

Each depth convention used 5,928 time samples, including 1,326 full-footprint checks. The AUG and 98k outside counts fell from 81,459 and 784,632 pixels to zero. The AUG count on top of the front rim fell from 19,002 to zero. The 98k preserved the 16,579 modeled pixels rejected by foreground depth. It had one remaining sampled stroke pixel inside the aperture absent from the submitted markings. No admitted central mark was entirely lost. The P90 showed no outside pixels or lost admitted centers. Five samples had the P90 center rejected by the port pose's ocular and foreground coverage while it remained visible in the reconstructed Forge pose. These are CPU sight and scope projections. Their recoil pose and end-of-submission comparisons do not establish live GPU output or Forge lens compositing.

The follow-up rechecked the same 21 Kar98 and five P90 center losses per depth convention. All 21 Kar98 cases involved recoil and 13 were still at full aim. In 16 of the 21, the central face had previously been visible outside the authored aperture, before clipping. Isolating the sampled `shoot_scope` clip restored the cited full-aim sample. Removing only Fabric's camera-like kick or walking transform did not restore that sample. The Forge reconstruction used the animated constraint, a sampled hand-camera quaternion and P90's opaque body after the mark. The body did not cover the center in any of the five original P90 cases. Forge's live camera recoil spline, animation blending and pose timing are still approximations. The Kar98 21 cases and four full-aim P90 recoil cases remain CPU differences, so the product recoil poses were kept.

Forge's ADS modifier reads the physically fitted 98k scope's 30 ms addend. Fabric first person now uses 230 ms instead of the gun's base 200 ms while that scope is fitted. At 100 ms the smoothed progress went from 0.500000 to 0.402729. Release, reversal, refit, slot reset and resource fallback were checked. The corresponding world aiming clock and fully aimed pose were unchanged. The built-in P90 remains at 180 ms and now uses the fixed pack's vertical `renew` ADS curve, easing to its final height by progress 0.85. At the cited reversal at 216.667 ms, two inner-dot pixels returned through the existing housing at the unchanged 0.90 progress.

The two-hand CPU comparison covered 34,656 matched frames at 30, 60 and 120 fps in the two depth conventions. Kar98 and P90 added no outside pixels. The Kar98's one stroke pixel was within 0.000006 pixel of a submitted triangle edge and over 23 pixels from the ocular face boundary, so it was counted as triangle raster tolerance. The 120 fps control also reproduced two pre-existing AUG exterior pixels per depth convention with identical before and after output. Folder and ZIP resources gave the same sampled pose and single decode. Live GPU, upstream lens composition and physical input remain unverified.

The next CPU pass replayed the built JAR's shot approval, owner state decoding, local View updates, clip sampling, vanilla hand bob and model submission. The earlier recoil comparator used the 230 ms hand-kick interval to stop the authored clip as well. In the product, the kick reaches zero independently while the clip can continue. Kar98 selects `shoot_scope` for a fitted scope and `shoot` after removal. An accepted subsequent `kar98_motion` receipt switches to `bolt_scope` or `bolt` and ends the shot kick. The fixed Forge script selects these clips by physical scope presence and blends the shot and bolt on separate tracks. Compared with the reconstructed Forge pose, the same 21 Kar98 and four P90 recoil losses per depth convention remained in the product replay. Live client/server timing, the Forge camera and track blend, and GPU output were outside the CPU check.

At 120 fps the opaque front housing covered all four inner-dot pixels in each of the cited three P90 reversal poses. The housing was ahead of the ocular in depth, with no gun mesh or other mask at those pixels. The matched right-hand control retained two pixels at the same ADS progress. The modeled Forge poses left all four center pixels visible. Adding the other authored ADS curves alone restored three pixels in one case and left the other two covered. The AUG's two mirrored exterior pixel samples land within 0.000105 pixel of the ocular geometry boundary, at the atlas transition from alpha 255 to 0. They are CPU sampling tolerance. The separate AUG recoil sample omitted the center with no outside pixel. This follow-up changes the comparison and its documentation only.

A follow-up corrected the Forge comparator. The fixed JAR reads and clears the per-model camera cache at the head of the hand pass. First-person animation updates subsequently write the next value. For continuous rendering of the same model the comparison now uses the preceding render sample, at 33.333, 16.667, or 8.333 ms on the CPU fixture. The former comparator used 16.667 ms at every frame rate. The pinned Lua and animation runner were executed in isolation with a deterministic clock. The Kar98, P90 and AUG firing tracks lasted 800, about 1,133.3 and 625 ms. An explicit Kar98 bolt input starts a separate track and can overlap firing in Forge, whereas the Fabric display switches clips on the accepted cycle signal.

The existing release timeline was replayed in 34,656 matched frames, with 16,896 additional frames holding aim through track end and the Kar98 cycle. At and after 230 ms the original release fixture had already stopped Fabric reticle submissions. All five tested Forge comparison modes retained the 21 Kar98 and four P90 submitted-center differences per depth convention at 60 fps. These occurred before the old cut and the duration-only correction did not change earlier results. The 30 and 120 fps camera choices changed some center pixel counts. Those differences are recorded separately from track lifetime. The product was kept. The reconstruction and isolated runner leave live Forge composition, world camera, hardware input and GPU output unverified.

A sustained-aim 98k follow-up crossed four walking phases and three bolt timings at 30, 60 and 120 fps, with both hands and both depth ranges. The pinned Forge Kar98 shot cooldown is 240 ms at 250 RPM. The updated isolated Lua and track replay and final Fabric JAR were compared in 42,240 CPU poses. Walking phase 1 reproduced the previous after-kick central occlusion counts per depth range: 8 without and 8 with cycling at 30 fps, 16 and 13 at 60 fps, and 30 and 30 at 120 fps. All 210 matched samples showed the center at the same time while stationary and in the isolation test that removed only the Fabric bob contribution. At 1,033.333 ms, right-handed 60 fps product walking showed 0 center pixels, the stationary control showed 5 and the reconstructed Forge walk showed 6. Forge's constraint and independent shot and bolt tracks changed the reference pose. Adding the Fabric bob transform to the reconstructed Forge pose also left the center visible in all 210 cases. The difference begins in the pose before masking. The evidence leaves the isolated pose adjustment unresolved, so the production renderer remains unchanged. Live GPU output and Forge hand and camera compositing remain unverified.

For a Kar98 with a physical 98k scope, disabling view bob keeps the optic?s hand pose and its joint, walking, shot and bolt tracks. The option gates the hand-camera correction, which blends for 50 ms when switched. An isolated JVM replayed the 26.4 option branch with the built JAR hooks for both hands in folder and ZIP packs. It also covered a skipped hand submission, unscoped Kar98, P90 and missing shared tracks. The option-on CPU replay preserved the central marker and aperture results across 210 earlier restored cases, 11,552 release samples and eight poses per depth convention. Subpixel rounding and individual edge pixels are tracked separately. GPU output and in-game option switching remain unverified.

A later P90 check emitted the fixed Forge JAR’s actual optic and gun vertices and replayed its shot, movement, camera cache and joint constraint in an isolated JVM. The port’s additional hand recoil covered the built-in sight’s center in four submitted firing poses at 60 fps. For the P90’s built-in sight and authored shot clip, that extra recoil now fades with ADS while the shot track continues. The center returned in all four poses in both depth conventions. Three non-firing 120 fps transition poses still show different occlusion with view bob on: the Fabric housing covers the center, which was visible in the Forge pose. The view-bob-off control showed the center. This result does not justify dropping the existing walk motion or changing occlusion. Attached T2, return to the built-in sight, missing assets, and Kar98 display checks were verified with the built JAR. Live hand input and GPU output were not measured.

The follow-up found that replacing the overlapping vanilla hand bob with the local rifle walk restores all three P90 transition poses. For the built-in sight during forward ground movement, Fabric samples the pack’s walk and aiming tracks and uses the P90 joint constraint to compute the difference between the same pose with and without walking. That difference moves the gun and optic together. The hand option still controls vanilla bob, and the local track keeps running under either setting. T2 and packs missing the shared tracks use the existing path. CPU comparisons at 30, 60 and 120 fps covered option switching, both hands, the 588 earlier samples and the four D-193 firing poses. The earlier 98k checks were repeated. GPU output remains unverified.

The built-in P90 walk now receives the latest approved local shot through Fabric's owner state receiver. The official pack uses the idle movement track during the post-shot wait: 70 ms for AUTO and 600 ms for BURST. Fabric measures from receipt; Forge starts its timer locally before sending the shot. Isolated JVM replay exercised the actual receiver and checked single presses, automatic follow-up shots, burst shots, refreshes and equipment changes. The 588-sample CPU replay preserved visibility in all four D-193 firing poses and all three restored transition poses. At 175 and 225 ms, the horizontal differences against the fixed Forge CPU reference were respectively +11.59/+8.81 pixels for the right hand and −11.59/−8.81 for the left.

The follow-up applies the official `renew` horizontal curve to the built-in P90 hand pose. With the same aim progress and FOV, the absolute horizontal differences in the stationary samples fell from 22.33/16.39 pixels to 0.032/0.004 pixels. For the original moving samples at 175/225 ms, the right-hand differences are +1.63/−1.15 pixels, and the left-hand differences are −1.63/+1.15. The original 225 ms row modeled a 50 ms Fabric acknowledgement delay only; a separate comparison with a 50 ms delay in both input models leaves ±1.55 pixels. Fabric uses its existing smoothing, FOV, movement and occlusion rules. These figures come from isolated JVM replay. Live latency and GPU output remain unverified.

**AUG recoil (858.333 ms).** The held-shot replay checks the reticle intersection separately from its arms. At the original 120 fps walking sample, removing the duplicate common pitch on top of the authored AUG firing clip restored two center pixels in the left hand. This is the D-196 recoil correction.

**AUG release (866.667 ms).** At equal input times and zero modeled acknowledgement delay, Fabric's reticle submission stopped at ADS progress 0.81139 (below 0.85), while the fixed Forge hand smoother was at 0.99199 and its circular stencil used raw progress 0.92917. Forge's modeled opaque-depth pass retained one intersection pixel in each hand. Opening only the Fabric submission gate in the test JVM kept the left-hand intersection fully behind the opaque front rim (0 of 5), even though 862 surrounding stroke pixels passed. The right hand retained 3 of 3 and the bob-off controls retained 5 of 5 in each hand. Matching Forge hand progress, stencil progress and model FOV to the Fabric sample retained five intersection pixels per hand in the Forge CPU reference. This separates the earlier submission cutoff from the pose-dependent occlusion. It does not establish an isolated release-timing fix for the original left-hand sample. No product code changed in this follow-up. The isolated JVM covered both hands, both depth conventions, walking and still poses, release and re-press, and 30/60/120 fps. Live GPU output, upstream lens compositing and network latency were not measured.

**AUG comparison reproducibility.** The two archived Forge captures at 858.333 ms kept identical clocks, tracks, camera caches and hand placement. Their first logged matrix difference followed the upstream shot sway and joint constraint. Forge uses two unseeded Perlin noise objects for lateral shot displacement and yaw. Pinning both starting states made the old and new render orders produce identical matrices and visual samples. Varying only the yaw seed reproduced the change from two to one intersection pixel. Across 32 fixed seed pairs, each hand showed one intersection pixel 20 times and two 12 times at 858.333 ms. At 866.667 ms the counts were 19 and 13. The single Forge pixel reported above belongs to that archived run. Fabric's repeated receipt-based draw, depth control and D-196 recoil result matched the prior evidence. These counts describe CPU samples, with no estimate of live GPU frequency.

**AUG coupled release trial.** A JVM-only prototype calculated the raw aim input and the smoothed hand pose separately, then applied the local renew curves, walk and shot tracks, joint constraint, preceding hand camera and raw-progress aperture fan together. At 866.667 ms it recovered four intersection pixels per hand. The fixed Forge sample had one per hand and a twelve-seed comparison had one or two. Per depth convention the trial recovered the center in all 244 matched frames where it was visible in Forge and absent in the port. In the 552 Forge-visible frames the trial still differed in core size in 244, with a maximum center-position residual of 8.24 pixels. Changing the modeled tick phase by 25 ms changed center visibility in 12 of 330 cases. The prototype does not implement the GPU aperture fan or synchronize the product's scope window and HUD crosshair. The product and D-196 recoil behavior were retained. These are CPU comparisons of isolated replay.

### RMR and SRO pistol sights

Each recipe makes one sight from four iron ingots and one redstone dust. Previews, selection tokens, outputs and saved parts use each full ID. Direct upstream tags cover eight hosts. The port enables all eight direct hosts. CZ75, HK Mk23, M9A4, P320, TEC-9 and Timeless 50 use the pack refit path. Built-in Glock 17 and B93R keep their existing gun identities and use the same physical sight exchange and persistence keys. The survival matrix covers 16 pairs per environment, including the four new built-in pairs, in Paper 26.4 non-operator survival and Fabric 26.4 singleplayer survival.

Fabric reads each local icon, model and scope_pos/scope_view, with 1.25× zoom and a 45° model FOV. The earlier 38/48 count used reticle quad centers under synthetic motion. Pixel-level tests using the same inputs, perspective-correct UVs, alpha and depth found 12 fully covered and 12 partially visible full-aim synthetic samples out of 24 per depth convention. The blocking surface was the opaque sight housing. Gun geometry, transparent texels and back faces did not account for those losses.

Replaying the port's 26.4 walking transform over eight walk phases left every dot visible at full aim (192 samples per depth convention). At aim progress 0.85, the housing partially covered the dot in 16 of 192 samples. Applying the upstream ocular stencil and later body-draw ordering to the same projected geometry in a CPU comparison found no difference in occlusion inside the lens. The Fabric first-person pass clips only the RMR and SRO reticles to the local ocular mesh, using the final hand pose. It keeps the original depth test and interpolates position and UVs together where the reticle crosses the lens edge. The SRO's overlapping ocular faces are combined once when the model loads.

Across all 12 sight/host pairs, both hands and two clip-depth conventions, the repeated walking/recoil samples had zero visible pixels outside the lens after clipping. Per depth convention, the original full-aim samples showed 6,984 outside pixels across 160 of 192 specimens. At 0.85 aim progress they showed 6,435 across 180 of 192. The CPU comparison found no change to modeled housing occlusion. The slow edge sweep preserved partially visible reticles in all 12 pairs and both hands. Eight sample centers per depth convention differed within 0.00006 pixels of an original reticle edge, where CPU raster edge rounding can change coverage. The four built-in pairs also passed automated 1.25× zoom, 45° model FOV, still, walking, recoil and partial-overlap checks with both hands and both clip-depth conventions. Per depth convention the recoil samples lost all 2,356 out-of-lens pixels at full aim and all 2,258 at 0.85 aim. In-lens coverage and modeled body occlusion were preserved. Live game frames, GPU behavior and physical input remain unverified. Other optics retain their existing render paths.

### ACRO and DeltaPoint pistol sights

The pinned pack makes one of each from four iron ingots and one redstone dust. ACRO, DeltaPoint, RMR and SRO keep distinct selection tokens, preview IDs, outputs and saved parts. Both new sights fit the same eight direct pistol hosts. Each survival environment verified 16 new host/sight pairs, exchanging the original metadata and restoring the stored items. Existing RMR/SRO and M4A1 EXP3 paths passed regression checks.

Fabric uses the local icons, `scope_view`, 1.25× zoom and the 45° model FOV. The aperture clipping follows the front face of the ACRO's spaced ocular surfaces and the DeltaPoint's pitched surface. It preserves the original reticle projection and body depth test. Handedness, partial overlap, walking and recoil were checked by CPU projection. Live GPU output and physical input remain unverified.

Forge's variant selection validates the variant against the installed attachment ID and writes `Variant` to the attachment stack before reinstalling it. The fixed pack has separate raised attachment IDs (ACRO 2× and DeltaPoint 1.5×) without standalone recipes. A DeltaPoint raised display/data pair also exists, with no matching variant index in the fixed pack. Raised entries and variant selection remain outside the port's supported refit range.

### FastFire and PK-06 pistol sights

The official pack makes one of each from four iron ingots and one redstone dust. The workbench distinguishes all six pistol sights by full ID in the selection, preview, craft token, output and persisted item. Paper and Fabric single-player survival each verified 16 new host/sight pairs on the eight official direct hosts, including installation, exchange, recovery, item metadata and save restoration. Rifle variants remain outside the supported workbench and refit sets.

Fabric uses the local icons and aim anchors. FastFire uses 1.25? zoom and PK-06 uses 1.5?, both with a 45? model FOV. CPU projection checked both hands and depth ranges with still, walking, recoil and partial aperture overlap inputs. The shared pistol aperture clipping preserves the in-lens reticle and normal rim occlusion. Live GPU output remains unverified.

### InfiTac FMP13

The official recipe yields one part from six iron ingots, two amethyst shards, eight redstone dust, six glowstone dust and four shroomlights. Both Paper and Fabric single-player survival verified crafting, installation, exchange with existing pistol sights, recovery and save restoration on the eight direct hosts.

Fabric uses the local icon and housing, 1.25× zoom, 45° model FOV, the ocular window and the illuminated dot. CPU projection checked both hands and depth conventions with 19,904 samples. No reticle pixels escaped the aperture. Four TEC-9 samples each lost one pixel within 0.0011 pixels of the projected edge. The pinned pack declares scope=true, sight=false and THERMAL_IRONBOW. The port's basic view keeps the existing world color. Upstream scene-depth thermal compositing, lens post-processing and live GPU output remain outside this verification.

### T1

The official recipe yields one T1 from four iron ingots, one redstone dust and one glass. Its three direct hosts are the Desert Eagle, Golden Desert Eagle and Taurus 500. Both survival environments tested installation, recovery and save restoration. The Golden Desert Eagle exchanged T1 with its existing T2 while keeping its light magazine and original part metadata. The ordinary and Golden Desert Eagles retain their separate `tacz:50ae` and `tacz:357mag` ammunition IDs.

Fabric uses the official local model and ocular at 1.5× zoom and 35° model FOV. CPU projection checked both hands and the reticle at the aperture. Live GPU output remains unverified. Separate catalogue regressions cover missing PK-06 data and a missing FMP13 index.

### Scout

The item index `tacz:scope_standard_8x` resolves to `scope_scout_data` and `scope_scout_display`. Its recipe yields one from eighteen iron ingots and eight each of amethyst shards, glowstone dust and redstone dust. Both survival environments verified crafting, exchange, recovery and restoration on all nineteen direct hosts. P90 accepts Scout and restores its built-in sight when the physical slot is empty. MRAD starts with an empty slot.

Fabric uses 4.5× and 10× with 40° and 25° model FOV. Both view-2 entries fall back to the sole `scope_view` locator, with an idle height adjustment of 1. Pressing `V` while aiming switches magnification. Forge stores the selection in the installed attachment's `ZoomNumber`. The port stores the selected index on the physical Scout item and defaults older items to 4.5×. Current clients and servers use an optional request bound to the current session, equipped item, hotbar slot and attachment revision. Clients connected to older servers keep the previous local selection behavior.

Paper 26.4 and Fabric 26.4 survival fixtures moved Scouts set to 4.5× and 10× between AI AWP and M700, then checked the levels after restarting and restoring a missing pack. Names, descriptions and tags, gun state, magazine parts and reserve ammo survived the exchanges. Paper 1.21.4 on Java 21 round-tripped the stored 10× part on all nineteen hosts.

CPU projection checked the local sight markings and ocular with both hands and magnifications. Upstream lens compositing and live GPU output remain outside this verification.

## Implementation order

1. **Optics and magazines that can reuse existing trades.** Standalone Contender passed verification. The 552 passed the shared pack-optic path and the M4A1’s dedicated refit and display path. Verify the next official optic against the same trade and persistence checks. Extend the four already craftable magazine families to additional hosts after confirming each host’s capacity, reload timing and save behavior.
2. **Stocks and virtual choices.** Keep physical item exchange distinct from virtual appearance toggles. Validate allowed combinations and model changes while preserving factory payloads, integrated covers and folded states. Confirm acquisition paths before exposing variants or hidden IDs.
3. **New slots and gameplay effects.** Verify slot state, server effect composition and local rendering for muzzle, grip, laser, bipod, ammo modifiers and adapters. Stage effects that interact with inventory or world rules behind their own checks.

## All attachment IDs

Official direct counts are hosts that match both the slot and tag rule. Port direct counts are hosts accepted by the current refit catalog. The last column describes the identified port paths.

| Full ID | Slot | Official acquisition evidence | Official / port direct hosts | Port crafting evidence | Display and effect boundary |
| --- | --- | --- | ---: | --- | --- |
| `tacz:ammo_mod_fmj` | `extended_mag` | `tacz:attachments/ammo_mod_fmj` | 65 / 0 | — | Dedicated path unverified |
| `tacz:ammo_mod_he` | `extended_mag` | `tacz:attachments/ammo_mod_he` | 18 / 0 | — | Dedicated path unverified |
| `tacz:ammo_mod_hp` | `extended_mag` | `tacz:attachments/ammo_mod_hp` | 65 / 0 | — | Dedicated path unverified |
| `tacz:ammo_mod_i` | `extended_mag` | `tacz:attachments/ammo_mod_i` | 65 / 0 | — | Dedicated path unverified |
| `tacz:ammo_mod_overpressure_recoil` | `extended_mag` | `tacz:attachments/ammo_mod_overpressure_recoil` | 1 / 0 | — | Dedicated path unverified |
| `tacz:ammo_mod_slug` | `extended_mag` | `tacz:attachments/ammo_mod_slug` | 7 / 0 | — | Dedicated path unverified |
| `tacz:bayonet_6h3` | `muzzle` | `tacz:attachments/bayonet_6h3` | 1 / 0 | — | Dedicated path unverified |
| `tacz:bayonet_m9` | `muzzle` | `tacz:attachments/bayonet_m9` | 6 / 0 | — | Dedicated path unverified |
| `tacz:deagle_golden_long_barrel` | `muzzle` | `tacz:attachments/deagle_golden_long_barrel` | 1 / 0 | — | Dedicated path unverified |
| `tacz:extended_mag_1` | `extended_mag` | `tacz:attachments/extended_mag_1` | 29 / 29 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:extended_mag_2` | `extended_mag` | `tacz:attachments/extended_mag_2` | 29 / 29 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:extended_mag_3` | `extended_mag` | `tacz:attachments/extended_mag_3` | 29 / 29 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:grip_cobra` | `grip` | `tacz:attachments/grip_cobra` | 25 / 0 | — | Dedicated path unverified |
| `tacz:grip_cqr` | `grip` | hidden, tagged | 25 / 0 | — | Dedicated path unverified |
| `tacz:grip_magpul_afg` | `grip` | `tacz:attachments/grip_magpul_afg` | 25 / 0 | — | Dedicated path unverified |
| `tacz:grip_magpul_afg_2` | `grip` | `tacz:attachments/grip_magpul_afg_2` | 25 / 0 | — | Dedicated path unverified |
| `tacz:grip_osovets_black` | `grip` | `tacz:attachments/grip_osovets_black` | 26 / 0 | — | Dedicated path unverified |
| `tacz:grip_rk0` | `grip` | `tacz:attachments/grip_rk0` | 26 / 0 | — | Dedicated path unverified |
| `tacz:grip_rk1_b25u` | `grip` | `tacz:attachments/grip_rk1_b25u` | 26 / 0 | — | Dedicated path unverified |
| `tacz:grip_rk6` | `grip` | `tacz:attachments/grip_rk6` | 26 / 0 | — | Dedicated path unverified |
| `tacz:grip_se_5` | `grip` | `tacz:attachments/grip_se_5` | 25 / 0 | — | Dedicated path unverified |
| `tacz:grip_td` | `grip` | `tacz:attachments/grip_td` | 26 / 0 | — | Dedicated path unverified |
| `tacz:grip_troy` | `grip` | `tacz:attachments/grip_troy` | 25 / 0 | — | Dedicated path unverified |
| `tacz:grip_vertical_military` | `grip` | `tacz:attachments/grip_vertical_military` | 26 / 0 | — | Dedicated path unverified |
| `tacz:grip_vertical_ranger` | `grip` | `tacz:attachments/grip_vertical_ranger` | 26 / 0 | — | Dedicated path unverified |
| `tacz:grip_vertical_talon` | `grip` | `tacz:attachments/grip_vertical_talon` | 26 / 0 | — | Dedicated path unverified |
| `tacz:laser_compact` | `laser` | `tacz:attachments/laser_compact` | 32 / 0 | — | Dedicated path unverified |
| `tacz:laser_lopro` | `laser` | `tacz:attachments/laser_lopro` | 22 / 0 | — | Dedicated path unverified |
| `tacz:laser_ngal` | `laser` | `tacz:attachments/laser_ngal` | 22 / 0 | — | Dedicated path unverified |
| `tacz:laser_nightstick` | `laser` | `tacz:attachments/laser_nightstick` | 32 / 0 | — | Dedicated path unverified |
| `tacz:laser_peq15` | `laser` | hidden, tagged | 22 / 0 | — | Dedicated path unverified |
| `tacz:laser_peq6` | `laser` | `tacz:attachments/laser_peq6` | 1 / 0 | — | Dedicated path unverified |
| `tacz:light_extended_mag_1` | `extended_mag` | `tacz:attachments/light_extended_mag_1` | 17 / 17 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:light_extended_mag_2` | `extended_mag` | `tacz:attachments/light_extended_mag_2` | 17 / 17 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:light_extended_mag_3` | `extended_mag` | `tacz:attachments/light_extended_mag_3` | 17 / 17 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:muzzle_brake_cthulhu` | `muzzle` | `tacz:attachments/muzzle_brake_cthulhu` | 37 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_brake_cyclone_d2` | `muzzle` | `tacz:attachments/muzzle_brake_cyclone_d2` | 37 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_brake_mastiff_sg` | `muzzle` | `tacz:attachments/muzzle_brake_mastiff_sg` | 5 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_brake_pioneer` | `muzzle` | `tacz:attachments/muzzle_brake_pioneer` | 37 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_brake_timeless50` | `muzzle` | `tacz:attachments/muzzle_brake_timeless50` | 1 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_brake_trex` | `muzzle` | `tacz:attachments/muzzle_brake_trex` | 37 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_choke_sg` | `muzzle` | `tacz:attachments/muzzle_choke_sg` | 5 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_compensator_trident` | `muzzle` | `tacz:attachments/muzzle_compensator_trident` | 37 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_silencer_knight_qd` | `muzzle` | `tacz:attachments/muzzle_silencer_knight_qd` | 39 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_silencer_mirage` | `muzzle` | `tacz:attachments/muzzle_silencer_mirage` | 14 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_silencer_phantom_s1` | `muzzle` | `tacz:attachments/muzzle_silencer_phantom_s1` | 40 / 0 | — | Selected built-in appearance |
| `tacz:muzzle_silencer_ptilopsis` | `muzzle` | `tacz:attachments/muzzle_silencer_ptilopsis` | 14 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_silencer_sg` | `muzzle` | `tacz:attachments/muzzle_silencer_sg` | 5 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_silencer_socom_rc1` | `muzzle` | `tacz:attachments/muzzle_silencer_socom_rc1` | 39 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_silencer_ursus` | `muzzle` | `tacz:attachments/muzzle_silencer_ursus` | 39 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_silencer_vulture` | `muzzle` | `tacz:attachments/muzzle_silencer_vulture` | 3 / 0 | — | Dedicated path unverified |
| `tacz:muzzle_silencer_wraith` | `muzzle` | `tacz:attachments/muzzle_silencer_wraith` | 14 / 0 | — | Dedicated path unverified |
| `tacz:oem_barrel_cannon` | `muzzle` | virtual or built-in | 1 / 0 | — | Dedicated path unverified |
| `tacz:oem_grip_cover` | `grip` | virtual or built-in | 4 / 0 | — | Selected built-in appearance |
| `tacz:oem_m16a1_handguard_a2` | `grip` | virtual or built-in | 1 / 0 | — | Dedicated path unverified |
| `tacz:oem_m1897_bayonet` | `muzzle` | virtual or built-in | 1 / 0 | — | Dedicated path unverified |
| `tacz:oem_side_cover` | `laser` | virtual or built-in | 4 / 0 | — | Selected built-in appearance |
| `tacz:oem_sight_1` | `scope` | virtual or built-in | 1 / 0 | — | Dedicated path unverified |
| `tacz:oem_sight_2` | `scope` | virtual or built-in | 1 / 0 | — | Dedicated path unverified |
| `tacz:oem_sight_aug` | `scope` | virtual or built-in | 1 / 0 | — | Dedicated path unverified |
| `tacz:oem_sight_hk` | `scope` | virtual or built-in | 1 / 0 | — | Dedicated path unverified |
| `tacz:oem_stock_heavy` | `stock` | virtual or built-in | 8 / 0 | — | Selected built-in appearance |
| `tacz:oem_stock_light` | `stock` | virtual or built-in | 8 / 0 | — | Selected built-in appearance |
| `tacz:oem_stock_removed` | `stock` | tagged, acquisition unverified | 7 / 0 | — | Dedicated path unverified |
| `tacz:oem_stock_tactical` | `stock` | virtual or built-in | 12 / 0 | — | Selected built-in appearance |
| `tacz:oem_stock_unfolded` | `stock` | virtual or built-in | 3 / 0 | — | Selected built-in appearance |
| `tacz:scope_1866_4x` | `scope` | `tacz:attachments/scope_1866_4x` | 1 / 1 | M1866 craft, recover and restore | 3.25× zoom, 33° model FOV. Authored line length and ocular boundary checked by CPU |
| `tacz:scope_1873_6x` | `scope` | `tacz:attachments/scope_1873_6x` | 1 / 1 | Springfield 1873 craft, recover and restore | 6× zoom, 33° model FOV. Authored line length and ocular boundary checked by CPU |
| `tacz:scope_98k` | `scope` | `tacz:attachments/scope_98k` | 1 / 1 | 1 crafted and restored on both | Aim display and zoom |
| `tacz:scope_acog_ta31` | `scope` | `tacz:attachments/scope_acog_ta31` | 44 / 44 | One crafted, refitted and recovered in both survival environments, with reconnect samples | 2.5× zoom, 30° model FOV, automated reticle and depth checks. Upstream lens composition unsupported |
| `tacz:scope_amg_10` | `scope` | `tacz:attachments/scope_amg_10` | 44 / 44 | — | 7.25×, 4.25× and 1.25× per-part persistence and both-hand CPU projection verified. Live GPU output and lens effects unverified |
| `tacz:scope_aug_default` | `scope` | virtual or built-in | 1 / 0 | — | Integrated aim display and zoom |
| `tacz:scope_c79` | `scope` | `tacz:attachments/scope_c79` | 44 / 44 | One crafted, refitted and recovered in both survival environments, with reconnect samples | 3.75× zoom, 36° model FOV, idle height 1.25→0. Automated reticle and ocular checks |
| `tacz:scope_contender` | `scope` | `tacz:attachments/scope_contender` · factory on 6 | 24 / 24 | One crafted and refit, exchange, recovery and restoration on 24 hosts in both | 4.25×, model FOV 36°, both-hand projection and fallback probes |
| `tacz:scope_elcan_4x` | `scope` | `tacz:attachments/scope_elcan_4x` | 44 / 44 | — | 4.25× and 1.25× per-part persistence and both-hand CPU projection verified. Live GPU output and lens compositing unverified |
| `tacz:scope_hamr` | `scope` | `tacz:attachments/scope_hamr` | 44 / 44 | — | 3.25× and 1.25× per-part persistence and both-hand CPU projection verified. Live GPU output and lens compositing unverified |
| `tacz:scope_lpvo_1_6` | `scope` | `tacz:attachments/scope_lpvo_1_6` | 44 / 44 | — | 6.25×, 3.25× and 1.25× per-part persistence and both-hand CPU projection verified. Live GPU output and lens compositing unverified |
| `tacz:scope_mk4ert` | `scope` | `tacz:attachments/scope_mk4ert` | 18 / 18 | 1 crafted and restored on both | 8× zoom, 25° model FOV, idle height 0.5→0. Automated ocular depth and near-plane checks |
| `tacz:scope_mk5hd` | `scope` | `tacz:attachments/scope_mk5hd` | 18 / 18 | Verified crafting, exchange, recovery and restoration on both | 5×, 25× and 1.25× at model FOV 27°, 10°, 60°, per-item zoom and automated ocular checks |
| `tacz:scope_pso_1` | `scope` | virtual or built-in | 1 / 0 | SVD default display only | 8.25× zoom, 13° model FOV. Ocular boundary and default restoration checked by CPU |
| `tacz:scope_qmk152` | `scope` | `tacz:attachments/scope_qmk152` | 44 / 44 | One crafted, refitted and recovered in both survival environments, with reconnect samples | 3.25× zoom, 50° model FOV, idle height 0.5→0. Animated projection and ocular depth checked automatically |
| `tacz:scope_reap_ir` | `scope` | `tacz:attachments/scope_reap_ir` | 44 / 44 | — | 2.5× and 4× per-part persistence and both-hand CPU projection verified. Thermal compositing unsupported |
| `tacz:scope_retro_2x` | `scope` | `tacz:attachments/scope_retro_2x` | 1 / 1 | M16A1 exchange, recovery and restoration on both | 3.25× zoom, 45° model FOV. Ocular boundary checked by CPU |
| `tacz:scope_standard_8x` | `scope` | `tacz:attachments/scope_standard_8x` | 19 / 19 | Verified exchange, recovery and restoration on all 19 hosts in both environments | 4.5× and 10×, 40° and 25° model FOV, per-item zoom storage and automated reticle checks |
| `tacz:scope_vudu` | `scope` | `tacz:attachments/scope_vudu` | 44 / 44 | — | 6.5× and 1.35× per-part persistence and both-hand CPU projection verified. Live GPU output and lens compositing unverified |
| `tacz:scope_xl50` | `scope` | `tacz:attachments/scope_xl50` | 18 / 18 | — | 6× and 10× per-item persistence, both-hand CPU and rangefinder checks. Thermal vision unimplemented |
| `tacz:scope_xm157` | `scope` | `tacz:attachments/scope_xm157` | 44 / 44 | — | 4.25× and 8.25× per-part persistence, both-hand CPU projection and range readout verified. Impact prediction unsupported |
| `tacz:shotgun_extended_mag_1` | `extended_mag` | `tacz:attachments/shotgun_extended_mag_1` | 4 / 4 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:shotgun_extended_mag_2` | `extended_mag` | `tacz:attachments/shotgun_extended_mag_2` | 4 / 4 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:shotgun_extended_mag_3` | `extended_mag` | `tacz:attachments/shotgun_extended_mag_3` | 4 / 4 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:sight_1p87` | `scope` | `tacz:attachments/sight_1p87` | 49 / 49 | Crafted, exchanged and recovered on both, with reconnect restoration for the new pairs | Aim display and zoom |
| `tacz:sight_552` | `scope` | `tacz:attachments/sight_552` | 49 / 49 | Crafted, exchanged and recovered on both, with reconnect restoration on all new pairs | Aim display and zoom |
| `tacz:sight_acro_pistol` | `scope` | `tacz:attachments/sight_acro_pistol` | 8 / 8 | One crafted; eight hosts exchanged, recovered and restored on both | 1.25x, 45-degree model FOV, automated ocular clipping and occlusion checks |
| `tacz:sight_acro_rifle` | `scope` | rifle variant | 49 / 0 | — | Dedicated path unverified |
| `tacz:sight_apm4s` | `scope` | `tacz:attachments/sight_apm4s` | 49 / 49 | 1 crafted and restored on both | 2× aim, 38° model FOV. Ocular clipping checked by CPU |
| `tacz:sight_coyote` | `scope` | `tacz:attachments/sight_coyote` | 49 / 49 | Crafted, exchanged and recovered on both, with reconnect restoration for the new pairs | Aim display and zoom |
| `tacz:sight_deltapoint_pistol` | `scope` | `tacz:attachments/sight_deltapoint_pistol` | 8 / 8 | One crafted; eight hosts exchanged, recovered and restored on both | 1.25x, 45-degree model FOV, automated ocular clipping and occlusion checks |
| `tacz:sight_deltapoint_rifle` | `scope` | rifle variant | 49 / 0 | — | Dedicated path unverified |
| `tacz:sight_exp3` | `scope` | `tacz:attachments/sight_exp3` | 49 / 49 | Crafted, exchanged and recovered on both, with reconnect restoration on all new pairs | Aim display and zoom |
| `tacz:sight_fastfire_pistol` | `scope` | `tacz:attachments/sight_fastfire_pistol` | 8 / 8 | One crafted; eight hosts exchanged, recovered and restored on both | 1.25x, 45-degree model FOV, automated ocular clipping and occlusion checks |
| `tacz:sight_fastfire_rifle` | `scope` | rifle variant | 49 / 0 | — | Dedicated path unverified |
| `tacz:sight_infitac_fmp13` | `scope` | `tacz:attachments/sight_infitac_fmp13` | 8 / 8 | One crafted; eight hosts exchanged, recovered and restored on both | 1.25× zoom, 45° model FOV and automated ocular/reticle checks. Thermal and lens post-processing unsupported |
| `tacz:sight_okp7` | `scope` | `tacz:attachments/sight_okp7` | 49 / 49 | Crafted, exchanged and recovered on both, with reconnect restoration for the new pairs | Aim display and zoom |
| `tacz:sight_p90` | `scope` | virtual or built-in | 1 / 0 | — | Integrated aim display and zoom |
| `tacz:sight_pk06_pistol` | `scope` | `tacz:attachments/sight_pk06_pistol` | 8 / 8 | One crafted; eight hosts exchanged, recovered and restored on both | 1.5x, 45-degree model FOV, automated ocular clipping and occlusion checks |
| `tacz:sight_pk06_rifle` | `scope` | rifle variant | 49 / 0 | — | Dedicated path unverified |
| `tacz:sight_rmr_dot` | `scope` | `tacz:attachments/sight_rmr_dot` | 8 / 8 | One crafted; eight hosts exchanged, recovered and restored on both | 1.25x, 45-degree model FOV, automated ocular clipping and occlusion checks |
| `tacz:sight_sro_dot` | `scope` | `tacz:attachments/sight_sro_dot` | 8 / 8 | One crafted; eight hosts exchanged, recovered and restored on both | 1.25x, 45-degree model FOV, automated ocular clipping and occlusion checks |
| `tacz:sight_srs_02` | `scope` | `tacz:attachments/sight_srs_02` | 49 / 49 | Crafted, exchanged and recovered on both, with reconnect restoration for the new pairs | Aim display and zoom |
| `tacz:sight_t1` | `scope` | `tacz:attachments/sight_t1` | 3 / 3 | One crafted; three hosts fitted, recovered and restored on both | 1.5× zoom, 35° model FOV, local ocular and reticle projection checks |
| `tacz:sight_t2` | `scope` | `tacz:attachments/sight_t2` | 49 / 49 | Crafted, exchanged and recovered on both, with reconnect restoration on all new pairs | Aim display and zoom |
| `tacz:sight_uh1` | `scope` | `tacz:attachments/sight_uh1` | 49 / 49 | 1 crafted and restored on both | 1.75× zoom, 35° model FOV, clipped reticle and indicators, separate ammo and range. CPU checks |
| `tacz:sniper_extended_mag_1` | `extended_mag` | `tacz:attachments/sniper_extended_mag_1` | 5 / 5 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:sniper_extended_mag_2` | `extended_mag` | `tacz:attachments/sniper_extended_mag_2` | 5 / 5 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:sniper_extended_mag_3` | `extended_mag` | `tacz:attachments/sniper_extended_mag_3` | 5 / 5 | 1 crafted and restored on both | Host-specific tier and reload |
| `tacz:stock_ak12` | `stock` | `tacz:attachments/stock_ak12` | 27 / 27 | Crafted and refitted on 27 hosts in both | Fitted mesh and icon checked with CPU · stat effects open |
| `tacz:stock_carbon_bone_c5` | `stock` | `tacz:attachments/stock_carbon_bone_c5` | 27 / 27 | Crafted and refitted on 27 hosts in both | Fitted mesh and icon checked with CPU · stat effects open |
| `tacz:stock_heavy_ctr` | `stock` | `tacz:attachments/stock_heavy_ctr` | 27 / 27 | Crafted and refitted on 27 hosts in both | HCAR virtual display and physical item distinguished · stat effects open |
| `tacz:stock_heavy_spas_12` | `stock` | `tacz:attachments/stock_heavy_spas_12` | 1 / 0 | — | Dedicated path unverified |
| `tacz:stock_hk_slim_line` | `stock` | `tacz:attachments/stock_hk_slim_line` · factory on 1 | 27 / 27 | 1 crafted and 27 refit hosts on both | Fitted mesh · modifier effects open |
| `tacz:stock_m4ss` | `stock` | `tacz:attachments/stock_m4ss` · factory on 1 | 27 / 27 | 1 crafted and 27 refit hosts on both | Fitted mesh · modifier effects open |
| `tacz:stock_militech_b5` | `stock` | `tacz:attachments/stock_militech_b5` · factory on 1 | 27 / 27 | 1 crafted and 27 refit hosts on both | Fitted mesh · modifier effects open |
| `tacz:stock_moe` | `stock` | `tacz:attachments/stock_moe` | 27 / 27 | Crafted and refitted on 27 hosts in both | Fitted mesh and icon checked with CPU · stat effects open |
| `tacz:stock_psg` | `stock` | virtual or built-in | 5 / 0 | — | Dedicated path unverified |
| `tacz:stock_ripstock` | `stock` | `tacz:attachments/stock_ripstock` | 27 / 27 | Crafted and refitted on 27 hosts in both | Fitted mesh and icon checked with CPU · stat effects open |
| `tacz:stock_sba3` | `stock` | `tacz:attachments/stock_sba3` | 27 / 27 | Crafted and refitted on 27 hosts in both | Fitted mesh and icon checked with CPU · stat effects open |
| `tacz:stock_tactical_ar` | `stock` | `tacz:attachments/stock_tactical_ar` | 27 / 27 | Crafted and refitted on 27 hosts in both | Fitted mesh and icon checked with CPU · stat effects open |
| `tacz:stock_tactical_spas_12` | `stock` | `tacz:attachments/stock_tactical_spas_12` | 1 / 0 | — | Dedicated path unverified |
