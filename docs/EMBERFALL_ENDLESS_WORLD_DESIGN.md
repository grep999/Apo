# Emberfall: Endless Pilgrimage — Research and World Design

**Status:** Research/design record for the world and route-generation direction. The player-facing product is now **Oath Altar** (internal project/package names remain Emberfall). The engine contains a v5 Endless prototype; see `docs/EMBERFALL_ENDLESS_ENDGAME_FORMULA.md` for the hour-scale endgame proposal and remaining gaps.
**Direction:** Keep the existing three-Act campaign finite. Completing Act III unlocks Endless Mode; the post-victory offer continues into Endless with the player's current build. Endless has no final region and should offer clear, optional stopping points. Each Endless region begins with an Oath choice. Exact encounter counts, depth scaling, and new content remain unvalidated.

## Design thesis

Endless should mean **a post-campaign world with new horizons**, not one route repeated forever or a pressure loop that tries to keep players playing. The core Act I–III campaign remains a complete, finite experience. Only after its successful completion does the game unlock Endless; the player may carry the current build forward or stop at the campaign ending. The Endless extension remains pauseable, saveable, and finishable by choice at regular milestones. The generator should create authored-feeling routes from curated building blocks, while world geography makes each route feel like a journey through a place.

**Recommended run loop**

`Start → complete Acts I–III → unlock Endless → choose “Continue with this build” or finish → route through postgame regions → guardian → continue deeper or retire`

Death remains a natural Endless run end. Act III completion persistently unlocks Endless; at the campaign victory, offer **Continue with this build** or **Finish campaign**. The first choice carries the winning build into the new frontier rather than extending the canonical Act count; the second ends the run without revoking the unlock. At each later guardian checkpoint, offer an equally clear **Continue** or **Retire** choice. Retirement closes the run and records its depth/build summary in local history; stopping should carry no penalty beyond ending that expedition. Do not invent a meta-currency to reward continuation.

For later visits after unlock, direct entry into the frontier is recommended instead of replaying Acts I–III. The fresh-entry loadout is still a product/balance decision; the current prototype starts a fresh run at Act I.

## Research findings and design implications

| Research / evidence | What it supports | Application to Emberfall |
|---|---|---|
| Hendrikx et al.'s PCG survey covers content from spaces and levels to systems and scenarios, and notes that generators must satisfy creator constraints while producing interesting instances [1]. | “Random” is not a quality criterion. Define what a generated route must accomplish and evaluate outputs. | Use seeded, constrained region grammars and curated route patterns. Track route quality, not just seed count. |
| Togelius et al. classify search-based PCG by what content is generated, how it is represented, and how its quality/fitness is evaluated [2]. | A generator can reliably produce maps that are valid yet repetitive, trivial, or uninteresting. | Validate reachability and route composition mechanically, then playtest whether route decisions feel distinct and fair. |
| GameFlow treats challenge, player skill, concentration, clear goals, control, and feedback as related parts of enjoyment; it does not prescribe one universal difficulty curve [3]. | An endless mode needs readable goals and a challenge curve that follows player capability, not merely larger numbers. | Add region and depth milestones, visible threats/rewards, and controlled difficulty budgets. Test challenge against people. |
| MDA asks designers to connect mechanics to the play dynamics and experience they produce [4]. | A prettier map alone will not make the run feel like a world or make it engaging for longer. | Test route choices, discovery, pressure, and relief as a loop; use map art to clarify and reinforce those decisions. |
| Self-determination research emphasizes autonomy and competence as motivational factors in games [5]. | Route choice and visible mastery can support engagement, but endless duration by itself does not establish fun. | Give routes meaningful tradeoffs and show how the current build has changed; preserve the player's choice to stop. |

These are design frameworks and broad PCG findings, **not** experiments proving that endless runs or procedural maps are inherently more fun. No cited study compares Emberfall's current map with the proposed atlas; that visual direction is a product hypothesis. Route lengths and checkpoint cadence below are hypotheses to test, not research-derived constants.

## Current Emberfall baseline

**Observed in source:** `CampaignGenerator.generateActMap` creates a deterministic, 15-row DAG. Row widths and many node categories are fixed by row; seeds affect node choices and branches, but not the overall climb-shaped structure. `validateMap` enforces reachability and a specific Act's route composition. `ActMapScreen` already has an illustrated parchment backdrop, region labels, winding Canvas trails, landmark medallions, inspectable nodes, and a next-route strip. It is not a plain list.

The gap is primarily **world structure and replay depth**, not missing ornament: the parchment is a static backdrop for an abstract vertical ladder, not a changing, geographically continuous world. The v5 prototype adds `endlessMode`, `endlessDepth`, and persisted Oath state while keeping `currentAct` within I–III; `RunSnapshotCodec` chains v2→v3→v4→v5 migrations. `generateEndlessMap` now cycles through four deterministic route-width profiles, but still reuses Act III's 15-row graph and node categories. Endless guardian rewards offer Continue to the Oath Altar or Retire, and Room migration 4→5 records Endless depth in run history. Enemy HP starts at Act III baseline in Region 1, rises by 5% per later region, and caps at +40%; this remains provisional pacing. The fresh title-screen entry still starts at Act I.

## Oath Altar contract

The first Endless region begins with an Oath choice immediately after the player carries an Act III build forward. Every later region also begins at an Oath Altar. The player cannot enter the region without committing to one offered rule change and its stated compensating gain. A selected Oath stays active until exchanged at a later Altar; at most two may be active. When both slots are occupied, the player selects a new Oath and chooses which existing one to replace. This creates a bounded run identity without allowing restrictions to stack without limit.

The first implementation has four real pacts: **Cinder in the Wheel** adds a Spectrum-disrupting sixth board hue that pays 1 Spark per match; **The Muted Hand** disables card casts but grants a fourth Weave move; **Sealed Supports** suppresses socket effects and future Support offers but grants 2 opening Spark each combat; **The Blood Price** adds 20% enemy HP but improves combat Cinders by 30% and Sadhana XP by 20%. These are initial balance hypotheses, not researched values. Additions should alter the board, cards, sockets, or another core rule only when the tradeoff and gain are visible and the engine actually enforces both sides.

`SimulationRunner` retains a 60-node safety cap, roughly four current regions. This is a simulator limit, not a runtime end condition, but it is too short to validate an hour-scale loop. Every cap-hit run must remain labeled incomplete. Also audit long-run persistence: `RunState.commandLog` is unbounded and each active snapshot serializes the full log. The current slice proves route-shape variation and voluntary retirement, not a full novelty director, long-run performance, or fun. See `docs/EMBERFALL_ENDLESS_ENDGAME_FORMULA.md` for the proposed circuit, bounded-pressure hypothesis, and validation plan.

**Evidence limitation:** the documented balance pilot was only 100 simulated Dread 0 campaigns; the requested 10,000-run study did not complete, and synthetic policies cannot establish human enjoyment or endless-mode balance. See `docs/EMBERFALL_BALANCE_STUDY.md`.

Keep `currentAct` within I–III: enemy/event selection and the terminal-boss path assume the existing Act I–III catalog. Continue to route Endless progression through explicit `endlessMode` and `endlessDepth`; evolve content selection separately from the canonical Act catalog.

Relevant implementation: `engine/CampaignGenerator.kt`, `engine/EngineModels.kt`, `engine/GameEngine.kt`, `engine/GameCatalog.kt`, `engine/SimulationRunner.kt`, `data/RunSnapshotCodec.kt`, and `ui/screens/ActMapScreen.kt`.

## Three world-map concepts

### A. The Living Ember Atlas — recommended

A portrait-friendly, illustrated atlas where routes cross actual terrain. The finite campaign uses the current Scorched Threshold, Obsidian Crucible, and Ember Throne identities. After the Act III victory, the horizon opens into an Endless frontier assembled from curated biome palettes, landmarks, and encounter families.

- Draw coastlines, crater rims, ash forests, glass fields, rivers of cooled slag, passes, and settlements as geography. Routes bend around or through those features rather than being arranged as interchangeable horizontal rows.
- Place node medallions on the landscape. The visible path is an ember trace: travelled links cool to charcoal; reachable choices use a high-contrast highlight; distant terrain is lightly veiled.
- Let a region's silhouette, palette, and landmark placement vary by seed, while keeping readable routes and familiar iconography.
- Keep map interaction simple on phones: auto-frame the current region and next choices, retain the bottom quick-choice strip, and make optional pan/zoom supplementary rather than required.
- Use a small set of handcrafted biome backdrops with deterministic terrain overlays and landmark placement. Do not generate a fresh full-screen image per seed; consistency, loading time, accessibility, and offline operation matter more than novelty for novelty's sake.

**Recommended portrait screen composition:** a compact header names the frontier and shows depth/health; the center is the illustrated map, showing the player's location, completed trail, available routes, and the next landmark; tapping a reachable landmark opens a plain-language risk/reward preview; a bottom dock keeps the next route choices immediately tappable. This preserves the current screen's useful quick-choice strip while making the geography—not a row counter—the main visual.

### B. The Cartographer's Table

The expedition is shown as a living map laid across a field table. Each cleared region becomes a resolved chart fragment, and the next frontier is revealed at the table's edge. This makes save/resume and the route's history legible, and gives each milestone a tactile reveal. It is a strong presentation layer for the Living Atlas, but should not require a separate table-management mechanic.

### C. The Spiral Frontier

The player descends or travels around a vast volcanic world in expanding loops. Each ring is a depth band; a guardian marks its boundary. This communicates “there is always farther to go” immediately and can make milestone progress easy to read. Its risk is looking like a score/progression wheel rather than a place, and repeated circles may amplify the feeling of repetition.

**Recommendation:** Use the Living Ember Atlas as the actual map; borrow the Cartographer's Table as the transition/reveal treatment. Avoid a purely abstract spiral as the primary route view.

## Procedural world and route model

Use two connected scales:

1. **World frontier:** a deterministic sequence of regions with a coherent biome identity, named landmark, threat band, and exit/entry seam. Only the current region and a small amount of horizon need to be materialized; infinite scrolling is unnecessary.
2. **Regional route:** a directed graph embedded in geographic coordinates. It contains multiple viable routes and recognizable places—combat, elite, campfire, merchant, event, treasure, and guardian—using existing encounter types first.

The route should not always climb north. Give each region a distinctive shape and travel direction, then visibly join its exit landmark to the next region's entrance. Depth is expressed by expedition milestones and the changing frontier, not an endlessly growing `ROW 487` label.

Generate maps from a **seeded grammar**, not unrestricted randomness:

- Select a curated route skeleton and terrain profile for the region, then place node types and optional branches within a budget.
- Guarantee a reachable guardian, no orphaned mandatory nodes, more than one meaningful route at key junctions, and minimum recovery/opportunity coverage. Keep risk and reward visible at every immediate decision.
- Allow deterministic recomposition of authored encounter templates, enemy families, arena twists, and environment features. Prefer a small number of legible variations over many noisy modifiers.
- Keep map RNG separate from combat, reward, and board RNG. A map art or layout change must not perturb combat outcomes for the same run seed.
- Give every generated region and node a unique stable identity incorporating run seed, world depth, and generation version. This protects saved runs, arena twists, event selection, and replay.
- Preserve the seed and generator version in the run snapshot. Old v3 saves should migrate explicitly or remain playable in their existing finite-map format; never silently regenerate a saved route on load.

The current 15-row generator and its validator are a useful reliable baseline, but their exact row-count and node-count constraints cannot define an endless world. First prove continuation with the existing graph; then evolve the regional grammar and map coordinates in a separately testable step.

## Pacing, progression, and the “endless” promise

- **Keep the campaign ending recognizable.** Preserve the current three Acts, their bosses, Act I Shade encounter, class kits, and existing route node types. Act III remains the campaign finale and unlock condition. From its victory, let the player continue into Endless with the current build or finish the campaign.
- **Make checkpoints humane.** At each region boundary, let the player save, inspect the build, retire with a run summary, or continue. Never require a long uninterrupted session or penalize a player for leaving.
- **Do not scale enemy HP exponentially forever.** Introduce explicit depth bands with bounded stat scaling. After the initial bands, increase challenge through curated encounter composition and limited region modifiers, not an unbounded health race. Dread remains a separate player-selected challenge axis unless future evidence justifies a deliberate redesign.
- **Budget the whole run economy.** Endless play can compound healing, card upgrades, artifacts, and support effects. Audit how rewards and recovery scale, and ensure the generator cannot create unavoidable low-recovery stretches. Avoid adding permanent/meta-currency as a shortcut to make continued play feel valuable.
- **Avoid repetition masquerading as infinity.** Rotate distinct environment grammars and enemy families; limit immediate repeats; give each region one memorable landmark or rule. New bespoke art/content can arrive incrementally, but the prototype must not imply an unlimited catalog.
- **No retention pressure.** No daily streaks, expiring routes, forced auto-continue, or punishment for retiring. A personal best by depth/build is enough to recognize achievement without making “longest session” the only success.

Prototype route length is an open test variable. Compare the current 15-row climb with shorter regional routes and measure time to first recovery point, guardian, and voluntary stopping point. Do not lock a number until the first-time and experienced-player sessions reveal where the route feels purposeful rather than padded.

## Architecture and implementation sequence

| Step | Deliverable | Acceptance evidence |
|---|---|---|
| **1. Lock the product rule** | Confirm successful Act III completion as the Endless unlock condition and carry the winning build into the first Endless region when the player chooses Continue. Define how unlocked Endless is entered on later sessions, plus retirement behavior at later checkpoints. Update the controlling design record before changing engine rules. | A concise rules contract defines campaign completion, unlock persistence, the carry-forward transition, later entry, checkpoint, continue, retire, and death behavior. |
| **2. Add post-campaign continuation without a map redesign** | Preserve the Act III campaign victory. Record the Endless unlock and offer **Continue with this build** or **Finish campaign**. If chosen, retain the deck, growth, resources, seed lineage, and stats needed for a fair continuation, then generate the first postgame region. Retain the current map UI for this slice and add snapshot migration. | Deterministic engine tests cover Act III victory/unlock, carry-forward invariants, both choices, later region transitions, death, save/load, and old finite snapshots. No node-cap stop is misreported as a completed run. |
| **3. Make regional generation world-shaped** | Introduce versioned region profiles and constrained route skeletons; add stable world coordinates and region IDs. Generalize validation from exactly 15 rows and exact Act composition to reachability, route choice, guardian, and recovery guarantees. | Large deterministic seed sweep verifies invariants; route statistics report lengths, branch choice counts, node mix, and recovery gaps. Human review confirms route diversity rather than just graph validity. |
| **4. Build the atlas presentation** | Render terrain and routes together; show current region, completed path, reachable choices, and upcoming horizon. Preserve inspection tooltips, quick choices, color-independent icons, screen-reader descriptions, and usable portrait layout. | UI tests cover available/unavailable nodes and region boundaries; manual tests cover small screens, large text, TalkBack, and contrast. Players can identify the next goal and route tradeoff. |
| **5. Tune endless difficulty and stopping points** | Measure depth, run duration, region-to-region attrition, healing/card economy, class survival, and why/when players retire. Adapt the simulation harness to a documented finite evaluation horizon and include incomplete/cap outcomes. | Human playtests include first-time and experienced players; bot runs are used for mechanical outlier detection only. Players report continuing from interest, not confusion or pressure. |

Do not combine all five steps into a single rewrite. The current standard finite run, deterministic replay, local save contract, and map tests are valuable; each should remain recoverable until the endless path is verified.

## Scope boundaries

**In scope:** preserving the finite Act I–III campaign; unlocking Endless only after Act III completion; post-victory carry-forward; optional retirement checkpoints; procedural regional graphs and geographic presentation; deterministic save/replay; bounded depth scaling; and balancing/UX evidence for this loop.

**Out of scope without a separate product decision:** multiplayer, online/shared worlds, live-service seasons, daily rewards/streaks, monetization, permanent power progression, an unbounded authored-content promise, changing the three canonical classes or match-3 rules, or replacing the existing first three region identities.

## Research references

1. Hendrikx, M. et al. “Procedural Content Generation for Games: A Survey.” *ACM Transactions on Multimedia Computing, Communications, and Applications* 9(1), 2013, pp. 1–22. [https://doi.org/10.1145/2422956.2422957](https://doi.org/10.1145/2422956.2422957)
2. Togelius, J. et al. “Search-Based Procedural Content Generation: A Taxonomy and Survey.” *IEEE Transactions on Computational Intelligence and AI in Games* 3(3), 2011. [https://doi.org/10.1109/TCIAIG.2011.2148116](https://doi.org/10.1109/TCIAIG.2011.2148116)
3. Sweetser, P. & Wyeth, P. “GameFlow: A Model for Evaluating Player Enjoyment in Games.” *Computers in Entertainment* 3(3), 2005. [https://doi.org/10.1145/1077246.1077253](https://doi.org/10.1145/1077246.1077253)
4. Hunicke, R., LeBlanc, M. & Zubek, R. “MDA: A Formal Approach to Game Design and Game Research.” 2004. [https://users.cs.northwestern.edu/~hunicke/MDA.pdf](https://users.cs.northwestern.edu/~hunicke/MDA.pdf)
5. Ryan, R. M., Rigby, C. S. & Przybylski, A. “The Motivational Pull of Video Games: A Self-Determination Theory Approach.” *Motivation and Emotion* 30, 2006. [https://doi.org/10.1007/s11031-006-9051-8](https://doi.org/10.1007/s11031-006-9051-8)

The cited frameworks inform evaluation and design questions; none establishes that endless modes maximize enjoyment or prescribes a specific Emberfall route length.
