# Emberfall Endless Endgame: Research and Engagement Formula

**Research date:** 2026-11-29
**Status:** Evidence-informed design; the first route-variation, voluntary-retirement, and Oath Altar slices are implemented, but the broader novelty system and player experience are not yet validated.

## Executive decision

Endless should be an **unbounded endgame mode**, not a second campaign that makes players clear Acts I-III every time. The campaign is completed once to unlock it. The first transition carries the Act III winning build into Frontier Region 1. Later visits should enter the frontier directly with a calibrated class-specific endgame loadout; the loadout rule still needs a balance decision.

An Endless expedition has no final region. A particular run ends only on defeat or when the player chooses to retire. Every region boundary must be a save/stop point with a plain **Continue / Retire** choice. “Playable for hours” means the run can sustain several meaningful cycles and resume safely; it must not mean the player is pressured to play for hours without a break.

The proposed engagement loop is:

> **Test mastery → make a consequential route/build choice → see the choice pay off → encounter a changed tactical situation → recover or take an optional risk → record progress → choose whether to continue.**

This is a design heuristic, not a validated psychological equation. Research supports its ingredients as useful design/evaluation lenses; it does not supply a magic engagement score, ideal session length, or proof that long play is fun.

## Research findings and transfer limits

| Evidence | What it says | What Emberfall can take from it | What it does not prove |
|---|---|---|---|
| The official Tetris mobile product description distinguishes Marathon (“endless rounds” to master skills and improve a high score) from Quick Play for short sessions [1]. | An endless mode can be framed around repeatable skill expression and a personal record, while short play remains a valid choice. | Give Endless both a durable depth/score record and an easy save/return path. Do not equate time played with success. | This is publisher product copy, not a controlled study of retention, enjoyment, or multi-hour play. |
| Tetris Effect: Connected advertises many single-player modes and stages; its stages evolve audio/visual presentation. Its Zone mechanic can pause falling pieces to recover or pursue a score opportunity. The connected mode adds a sequence of increasingly challenging bosses [2, 3]. | The same core puzzle can be refreshed through context, a skillful defensive/offensive tool, and changes in challenge—not merely larger numbers. | Keep match-3 mastery central, rotate region themes and tactical rules, and make recovery tools legible choices. Use a recognizable cadence rather than unstructured random modifiers. | These are product descriptions, not evidence that a specific cadence causes long engagement. Tetris' real-time placement pressure is not equivalent to Emberfall's turn-based RPG economy. |
| GameFlow organizes enjoyment evaluation around factors including challenge/skill fit, control, clear goals, and feedback [4]. | Evaluate whether players understand the next goal, can act intentionally, and can see the effect of improved skill. | Give every region a visible destination and risk/reward preview; show build effects and combat mastery after they occur. | GameFlow is a broad evaluation framework, not an endless-mode recipe or a numerical target. |
| Self-determination theory has been applied to game motivation, with autonomy and competence central to the analysis [5]. | Choice and a felt sense of capability are appropriate design questions, not just reward volume. | Let players choose routes, optional pressure, and retirement; make mastery visible without requiring permanent power grind. | It does not show that players should be kept playing longer, nor prescribe how rewards or difficulty should scale. |
| A 2026-version systematic-review preprint screened 23 empirically evaluated “complete-loop” adaptation studies from 2015-2025. Within its specific affect/PCG search scope, complete-loop systems were relatively uncommon; telemetry and interpretable rule/heuristic methods were prominent [6]. | Experience-driven adaptation has evidence and integration limits; a transparent, testable ruleset is a reasonable starting point when data are sparse. | Tune from gameplay telemetry and human feedback with explicit, inspectable rules. Do not ship opaque real-time DDA as if it were proven. | This is a preprint with a focused search scope, not a review of every commercial game or a test of Emberfall. It does not validate our formula. |
| MDA treats mechanics, dynamics, and aesthetics as connected layers to reason about game experience [7]. | A procedural map or stat curve matters only insofar as it creates a better play dynamic. | Test route decisions, combat tension/release, and mastery—not just seed counts or map appearance. | MDA is a design lens, not empirical evidence that a specific mechanic will be fun. |

### Research conclusion

The strongest transferable lesson is **not** “make difficulty rise forever.” Official Tetris product descriptions pair endless play with mastery/high-score goals and a short-play alternative; Tetris Effect adds variation and a recovery/agency mechanic. The research frameworks suggest challenge/skill fit, clear goals, feedback, and autonomy as questions to test. None establishes that an endless mode should maximize time-on-task.

Therefore Emberfall should support long voluntary runs with a stable core challenge, evolving situations, meaningful choices, visible skill feedback, and easy stopping. It should not use infinite HP inflation, mandatory daily streaks, lost progress for leaving, or hidden difficulty manipulation as substitutes for engaging play.

## Proposed play structure

### Entry contract

1. **First unlock:** complete Act III; on its victory screen choose **Continue with this build** or **Finish campaign**. Continue preserves the exact winning deck, growth, resources, and seed lineage.
2. **Later entry:** launch directly into the Endless frontier, not through another Act I-III replay. Start from a class-balanced “frontier kit” or another explicitly power-budgeted loadout. This product rule is a recommendation; current fresh Endless entry starts at Act I and must change if this recommendation is accepted.
3. **Run end:** defeat or explicit **Retire**. Retiring keeps the unlocked mode and records the run; it must not erase the player's account-level progress or punish them for stopping.
4. **Resume:** save at every node and expose **Continue / Retire** after a region guardian. The application must also resume safely after an interruption.

### Three nested loops

| Loop | Player experience | Emberfall design |
|---|---|---|
| **Encounter** | Read the board and intent, solve a tactical puzzle, use a build skill, receive immediate feedback. | Preserve match-3 as the main skill expression. Enemy intent and board rules must ask different decisions, not simply grant more HP. |
| **Region** | Explore, choose a route, manage resources, reach a guardian, get a clear result. | Keep the 15-row route as a prototype unit, but make biome, landmark, enemy family, and one legible regional rule vary under constraints. At the guardian reward, save and offer Continue/Retire. |
| **Frontier circuit** | Pursue a larger milestone, experience tension and relief, then choose a new challenge. | Repeat a four-region rhythm: **Reveal → Disrupt → Recover/Tempt → Crest**. Each region can retain its own boss; the fourth is the visible circuit capstone with a distinct but previewed challenge and a retire/continue decision. Cycle biome and encounter grammar without repeating the same local combination. |

The four-region rhythm is a **prototype hypothesis**, not a research-derived optimum. The existing map has one campfire at rows 6 and 14; the generator should preserve at least one reachable recovery opportunity on every route and ensure a high-pressure region is not followed by another unavoidable high-pressure stretch.

## How to make it feel limitless

“Limitless” cannot mean an infinite supply of hand-authored maps, enemies, and story. It should mean **the player keeps facing fresh, understandable decisions from a finite library of authored parts**. Pure randomization produces lots of seeds, not necessarily lots of meaning. A coherent region needs a place, a tactical identity, a route dilemma, and a payoff; the generator's job is to recombine those things without breaking their relationships.

### Build a novelty engine, not a random-map button

Treat a region as a compatible bundle of independent content axes:

| Axis | What varies | Must change the play, not just the picture |
|---|---|---|
| **World identity** | Biome palette, landmark, route direction, entrance/exit seam. | Route shape and available places should make the location legible; a palette swap alone does not count as a new region. |
| **Route grammar** | Branch pattern, risk/recovery placement, event and reward sequence. | The player chooses between meaningfully different costs/rewards, such as a safer recovery path versus a riskier elite/reward path. |
| **Enemy ecology** | A curated pair/group of enemy roles and their compatible encounter templates. | Roles interact: one creates a pressure the other exploits, so target order, match choice, or resource timing changes. Avoid “same enemies, more HP.” |
| **Battle rule** | A visible board, arena, or enemy rule selected from supported mechanics. | It changes a tactical decision and has a readable counterplay. Teach it before combining it with another unfamiliar rule. |
| **Guardian pattern** | A curated boss behavior, phase order, or response to the player's demonstrated actions. | The boss tests known skills in a new combination; it should not introduce an untelegraphed exception at the end of a long region. |
| **Run objective** | A mandatory player-selected Oath at each Endless region entrance; optional mastery contracts may sit alongside it. | It changes the run's mechanics through a clearly previewed cost/gain, not a required grind currency. |

Use the **Frontier Director** at region boundaries:

1. Select a coherent region bundle from curated, compatible content, not independent random picks.
2. Read a small bounded history: the last four region bundles plus the last few picks on each axis. Avoid immediate repeats; prefer changing at least one tactical axis and one contextual axis when alternatives exist. This is enough memory to reduce repetition without storing the full run's content history.
3. Keep most of each encounter recognizable. Introduce at most one unfamiliar battle rule in a circuit; later regions may remix rules the player has already seen.
4. Validate the candidate route: reachable guardian, a recovery option, no compulsory chain of high-pressure nodes, fair counterplay, legal rewards, and no incompatible modifier pair.
5. Show the player the region identity, expected threat, route costs, and rule before commitment. The surprise should be *how they solve it*, not what the rules secretly are.
6. If generation fails its constraints, use a known-valid authored fallback and log the fallback. Never silently produce a broken route or loop retries indefinitely.
7. Save the selected content IDs, run seed, recent-history window, and generator version. Resume and replay must reproduce the same world.

This is controlled novelty: familiar rules give the player competence; a changed combination creates discovery; choice lets the player express their build. The generator should prefer *legible contrast* over maximum entropy. A 20-region run should not be 20 unrelated gimmicks, nor 20 recolors of one map.

Before shipping a circuit, apply this **renewal check**:

- It has one clear tactical question the previous circuit did not ask in the same way.
- At least one known skill or build tool is useful, so novelty tests mastery rather than replacing the game's rules.
- Its route contains a real tradeoff and a reachable recovery option.
- The guardian tests rules taught earlier in the circuit.
- Its summary tells the player what changed and what their build accomplished.

This is a qualitative content gate, not a player-enjoyment score. If a circuit fails it, add or revise a content atom rather than raising enemy stats.

### A worked four-region circuit

This is an illustrative template, not a locked content plan:

| Region | Purpose | Concrete player question |
|---|---|---|
| **1. Reveal** | Establish a new biome and one enemy interaction. Give the player a preview and a safe route into the circuit. | “What is this frontier's rule, and which of my build tools answers it?” |
| **2. Disrupt** | Change route topology or enemy pairing; reuse the known rule in a new context. Offer a visible high-risk/high-reward branch. | “Do I preserve resources or cash in my build advantage now?” |
| **3. Recover / Tempt** | Guarantee recovery and present an optional detour, elite, or contract. Let the player correct a weak build or gamble on a stronger reward. | “What does my run need most, and what am I willing to risk?” |
| **4. Crest** | Guardian combines familiar pressures and tests mastery; do not spring a new rule here. Resolve the circuit, record the run ledger, and offer Retire/Continue. | “Can I apply what I learned, and do I want another circuit?” |

At **each Endless region entrance**, the player must bind one offered Oath before entering the map. Each Oath states its cost and compensating gain. Up to two Oaths may remain active; once both slots are bound, each new commitment replaces one of them. Existing Oaths persist until exchanged, so the player shapes the run with a bounded combination rather than accumulating unlimited modifiers. The offer is mandatory, but the selection is the player's; there is no hidden penalty or score-only bait.

The current four-pact prototype is:

| Oath | Cost | Gain |
|---|---|---|
| Cinder in the Wheel | Adds Cinder tiles that break Spectrum streaks. | Each Cinder match grants 1 Spark. |
| The Muted Hand | Seals card casts. | Adds one Weave move each turn. |
| Sealed Supports | Makes socketed Supports dormant and removes new Support offers. | Starts each combat with 2 Spark. |
| The Blood Price | Adds 20% enemy HP. | Adds 30% Cinders and 20% Sadhana XP from combat. |

These are real engine effects, not descriptive-only modifiers. The two-active cap is a complexity and power-budget guardrail, not a research-derived optimum. The offers, numerical exchanges, readability, and long-run class balance still require simulation and human playtesting. Optional contracts may be added separately; they must not replace the required Oath decision.

### Example: what changes between two circuits

These are content-design examples, not current game features:

**Ash Orchard circuit.** The region identity is an ember-choked grove, with a branching map around a landmark. The first fight teaches a paired enemy behavior: one foe protects the other while the protected foe charges a telegraphed attack. One route reaches a campfire before the guardian; the other offers an elite fight and a stronger build reward. The second region reuses that enemy relationship with a different route and one known battle rule. The third gives a guaranteed recovery choice. The guardian tests target priority and skill timing using only familiar tells. A player choosing the elite route has a different story and build state, not just a larger number.

**Glass Wastes circuit.** The route turns through a different terrain silhouette, swaps the enemy ecology, and gives a new battle rule a safe introduction in Region 1. Later regions remix the rule with familiar enemies; the guardian combines known pressures. At the crest the player can retire with a record, continue at the same capped baseline, or choose an Oath that makes one known enemy behavior more common for the next circuit. The run feels different because its choices and tactical pattern changed; the unchosen Oath does not make the baseline feel incomplete.

The shared board/match-3 core remains recognizable across both circuits. Region identity is expressed through tactical behavior, route tradeoffs, and consequences—not merely names and palette swaps.

### Three kinds of progression, with separate jobs

The earlier report called out a key player feeling: gaining skills but not feeling they are going anywhere. Endless should give that feeling three different answers:

1. **Immediate mastery:** within a fight or two, the new passive/support/artifact changes a recognizable match or decision. The UI shows the trigger and its result, not just a level-up.
2. **Run identity:** over a circuit, reward choices make the build develop a distinct strategy. Keep a bounded number of build-defining choices and favor conditional synergies/tradeoffs over stacking an unlimited percentage bonus. At the crest, summarize “what this build became” with concrete actions it enabled.
3. **Account mastery:** between runs, record deepest region, best circuit score, class-specific feats, and discovered world entries. Unlock breadth—new route grammars, enemy variants, cosmetics, or optional challenges—not permanent damage/health that invalidates the baseline curve.

Give each expedition one optional player-chosen contract from a small set of skill goals (for example, clear an elite route, trigger a specific class mechanic several times, or finish a circuit under a resource constraint). It should score or record mastery, not gate access to the next region. Rotate contracts without timers or streaks. This creates a reason to return after content discovery is complete: “Can I solve this differently?” rather than “How many hours must I grind?”

### The sources of longevity

Endless has four durable engines, and none should carry the whole mode alone:

- **Expression:** different classes and build synergies let players solve the same known threat in different ways.
- **Optimization:** score rewards skillful play, efficient resource use, and chosen route risk—not merely time survived or maximum HP.
- **Variation:** the Frontier Director remixes verified route/enemy/rule/boss bundles and remembers recent combinations.
- **Self-directed challenge:** Oaths let players choose the cost/gain profile of each region; optional contracts can provide additional mastery goals.

If a player has seen every authored component, the system can still offer recombination and personal mastery, but it cannot promise permanent novelty. Measure when players start recognizing the same tactical pattern; add new atoms or change the grammar based on that evidence. Never claim “infinite content” just because the seed is an integer.

### Balance must converge while variety continues

The normal enemy-stat curve should converge to a stable cap. At that point, difficulty comes from better compositions, route decisions, and the player's bounded Oath loadout—not endless HP, damage, or heal denial. This creates a fair comparison across records and prevents late-run fights from becoming long solely because numbers grew.

Keep the four progression values separate in code and UI:

```text
depth             = how far the player travelled (unbounded record)
baselinePressure  = bounded automatic stat band
chosenPressure    = up to two active Oaths, selected and previewed by the player
masteryScore      = efficiency + skill expression + route risk, not elapsed time
```

Do not let depth silently increase chosen pressure. A player at Region 40 should face a readable, capped baseline encounter shaped by at most two visible Oaths; a player can retire at Region 4 and still have a complete, respected run.

### Reward and record rules

- Keep **deepest region**, **circuit score**, and **build/class mastery** as separate records. Do not make survival time the only measure of success.
- At each crest, show a short ledger: best combo/spectrum, skill or artifact triggers, damage avoided/dealt, route risk taken, and a concise explanation of what the build did well. The ledger should teach the player something useful for the next run.
- A score concept can combine depth reached, tactical efficiency, skill expression, and chosen route/Oath risk. Weights and anti-exploit rules require simulation and playtests; do not reward idle time or endless HP accumulation.
- Recognize account milestones with atlas discoveries, class mastery marks, and cosmetic titles. Unlock horizontal variety—new route grammars, enemy variants, cosmetics, or optional challenges—not permanent damage/health that invalidates the baseline curve.
- Keep each region's rewards within a bounded power budget and make them interesting tradeoffs. Do not let power stack forever; baseline pressure must remain stable after its cap.
- Require one transparent, player-selected Oath at each region entrance. Oaths are replaceable, capped at two active, and never silently stacked; separate optional contracts may recognize expert play.
- Do not add a final victory screen for depth. A run can continue indefinitely; a personal best, chosen retirement, or defeat is the session outcome.

## Testable difficulty and content formula

Let `d` be the one-based Endless region depth. The following is an initial engineering hypothesis, not a research result:

```text
BaseEnemyHp(d) = ActIIIEnemyHp * (1 + 0.05 * clamp(d - 1, 0, 8))
CircuitPhase(d) = (d - 1) mod 4
CircuitPhase = 0: Reveal
CircuitPhase = 1: Disrupt
CircuitPhase = 2: Recover / Tempt
CircuitPhase = 3: Crest
```

The engine now uses this curve: Region 1 begins at Act III baseline and automatic HP growth caps at **+40% from Region 9 onward**. This is still a tuning hypothesis, not a balance result. The cap is deliberate: after it is reached, the mode should not rely on an unbounded stat race.

At and beyond the cap, variation comes from a **bounded threat budget** rather than a larger health multiplier:

```text
EncounterPressure = capped stat band
                  + one previewed region/circuit mechanic
                  + visible route risk
                  + up to two player-selected Oaths
```

The terms are categories to budget, not calibrated numeric weights. The generator should:

- Add at most one unfamiliar tactical rule in a circuit; combine only rules players have already seen.
- Rotate curated enemy families, boss behaviors, terrain, and route skeletons; avoid immediate repeats and guarantee counterplay/recovery.
- Keep Dread as its own difficulty axis until a separate study shows how it combines with Endless.
- Make randomness deterministic and versioned so a seed, save, and replay resolve to the same route.
- Use telemetry for offline balancing. Do not secretly weaken or strengthen the player based on an unvalidated “engagement” estimate.

The design's “formula” is thus a **rhythm**: bounded automatic pressure + patterned novelty + player-chosen optional pressure + visible mastery + fair recovery + voluntary stopping. It supports depth without pretending that one numeric curve can produce fun by itself.

## Current implementation gaps that matter for hour-scale play

Observed in the current repository:

1. Endless guardian rewards now offer **Continue to Oath Altar** or **Retire** in both the full spoils screen and inline spoils overlay. Retiring is recorded in run history with its region depth and does not overwrite Shade memory.
2. `generateEndlessMap` still reuses Act III's 15-row node grammar, but now cycles through four deterministic route-width profiles. The route silhouettes differ; enemy ecology, guardian scripts, and region-specific tactical rules are not yet directed as a coherent novelty bundle.
3. Endless enemy HP now starts at Act III baseline in Region 1, rises by 5% per subsequent region, and caps at +40% from Region 9 onward. The guardian transition still heals up to 15 HP. These remain unvalidated pacing choices.
4. Selecting a fresh Endless run currently starts a new Act I run before entering Endless after Act III. This conflicts with the direct endgame-entry recommendation above.
5. Every accepted engine command is appended to `RunState.commandLog`, the whole log is serialized into the active snapshot, and active-run writes are FIFO. A multi-hour run can therefore make each later snapshot larger; bound or segment replay history before claiming long-run save reliability.
6. `SimulationRunner.MAX_NODES_PER_RUN` is 60. The runtime loop is not capped there, but the current simulator only covers roughly four 15-row regions. Any depth study must raise the horizon and report cap-hit runs as incomplete/right-censored, never as completed.
7. Fresh title-screen entry still starts at Act I; direct frontier entry and a balanced starting kit remain unresolved. The current map variation is a first slice, not the full Frontier Director described above.
8. The Oath Altar now appears before the first Endless region and at each later region entrance. Four implemented Oaths trade a disclosed mechanical cost for a benefit; at most two remain active, and a new commitment replaces one when both slots are full. The Oath set is bounded, but numerical balance and player comprehension are unvalidated.

These are not reasons to abandon the prototype. They are the work required to make “endless” mean a deep, resumable, varied endgame rather than a repeated map that happens to keep generating.

## Validation plan: mechanical longevity versus human enjoyment

### Automated balance and reliability

- Run **10,000 seeded Endless simulations** across the five existing bot personas and all three classes. Stratify results by class/persona; do not let an aggregate conceal one class collapsing or dominating.
- Evaluate at least **240 chosen nodes (16 regions)** per run to cover the +40% cap and multiple circuit cycles. Add a smaller 600-node stress horizon if runtime permits. Treat any simulator cap hit as incomplete/right-censored.
- Record depth reached, region/guardian win rate, HP/flask/resource change, healing/reward economy, route/recovery availability, skill use, build dominance, and death/retirement outcome. Bot results test mechanical outliers and invariants; they do not measure fun.
- Generate long region sequences across many seeds and record the repeat interval for biome, route skeleton, enemy ecology, battle rule, and boss pattern. Test deterministic snapshots, unique IDs, legal combinations, reachable guardians, guaranteed recovery, and absence of an unavoidable route. Enforce no immediate duplicate region bundle when alternatives exist, at most one unfamiliar rule per circuit, and no new guardian rule.
- Load/save after every region and simulate interruption/resume across multi-region runs. Measure active snapshot size and serialization/write latency as command history grows.

### Human playtests

- Recruit both first-time players and experienced match-3/deck-builder players. Let them pause, save, and stop at any point; do not require a multi-hour uninterrupted lab session.
- Run voluntary sessions that span multiple regions. Ask after each region about challenge/skill fit, agency, perceived mastery, novelty, fatigue, and whether they want to continue; record *why* they stop or continue.
- After the first baseline, invite a subset to an optional 90-minute multi-circuit session with a break and a save/resume. Ask them to name what changed tactically between regions; compare that answer to the director's recorded content axes.
- Conduct a follow-up session after a break. A mode is not “hours playable” if it only works as one uninterrupted sitting.
- Compare the repeated Act III map/HP-only prototype against the Frontier Director and four-region rhythm. Use matched seeds where possible; report sample size, uncertainty, tactical repeat interval, and qualitative findings.
- Pre-register success thresholds after the first baseline cohort. Do not invent a universal acceptable win rate, session duration, or “fun score” before observing Emberfall players.

### Falsification signals

- Players reach later regions but cannot name a new tactical decision: the procedural variation is cosmetic.
- Players continue only because they fear losing progress, or feel punished for stopping: the checkpoint contract failed.
- Most defeats cluster at a new hidden rule or unavoidable recovery gap: the threat grammar is unfair.
- Depth increases while self-reported mastery, agency, or desire to return does not: survival time is not evidence of engagement.
- Players report the same build choices and fights after the first circuit: content grammar needs more contrast, not more HP.
- A class or persona dominates the 10k mechanical study: tune the applicable build/encounter interaction before expanding content.

## Source notes

1. The Tetris Company, [Tetris mobile product page](https://tetris.com/products/video-game/tetris), released 2024-11-14; its product description contrasts Marathon's endless rounds and high-score/skill mastery with Quick Play for short sessions. Product copy is precedent, not causal research.
2. The Tetris Company, [Tetris Effect: Connected product page](https://tetris.com/products/video-game/tetris-effect-connected), released 2021-08-18; describes diverse single-player modes and evolving stages.
3. Nintendo, [Tetris Effect: Connected Switch listing](https://www.nintendo.com/us/store/products/tetris-effect-connected-switch/); describes 30+ stages, 10+ modes, the time-stopping Zone mechanic, and increasingly challenging Connected bosses. Publisher feature copy, not a controlled evaluation.
4. Sweetser, P. & Wyeth, P. “GameFlow: A Model for Evaluating Player Enjoyment in Games.” *Computers in Entertainment* 3(3), 2005. [https://doi.org/10.1145/1077246.1077253](https://doi.org/10.1145/1077246.1077253)
5. Ryan, R. M., Rigby, C. S. & Przybylski, A. “The Motivational Pull of Video Games: A Self-Determination Theory Approach.” *Motivation and Emotion* 30, 2006. [https://doi.org/10.1007/s11031-006-9051-8](https://doi.org/10.1007/s11031-006-9051-8)
6. Lopes, P., Fachada, N. & Fonseca, M. “Closing the Loop in Affect-Driven Game Adaptation: A Systematic Review.” arXiv:2505.01351v2, revised 2026-06-03. [https://arxiv.org/abs/2505.01351](https://arxiv.org/abs/2505.01351). Preprint; its eligibility criteria and search focus limit transfer to commercial endless games.
7. Hunicke, R., LeBlanc, M. & Zubek, R. “MDA: A Formal Approach to Game Design and Game Research,” 2004. [https://users.cs.northwestern.edu/~hunicke/MDA.pdf](https://users.cs.northwestern.edu/~hunicke/MDA.pdf)
8. Hendrikx, M. et al. “Procedural Content Generation for Games: A Survey.” *ACM Transactions on Multimedia Computing, Communications, and Applications* 9(1), 2013. [https://doi.org/10.1145/2422956.2422957](https://doi.org/10.1145/2422956.2422957)
9. Togelius, J. et al. “Search-Based Procedural Content Generation: A Taxonomy and Survey.” *IEEE Transactions on Computational Intelligence and AI in Games* 3(3), 2011. [https://doi.org/10.1109/TCIAIG.2011.2148116](https://doi.org/10.1109/TCIAIG.2011.2148116)

**Evidence boundary:** No source above establishes an optimal endless-mode duration, four-region cycle, HP percentage, Oath count/slot cap, or guaranteed player enjoyment. Those values must be treated as Emberfall hypotheses and validated with simulation plus human play.
