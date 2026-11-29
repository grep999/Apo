# Emberfall External-Standards Review

## Scope and confidence

This is a provisional review of the current worktree (branch `feat/emberfall-group-pop-playable`, based on `e361094`), using the implemented screens and engine, the completed 100-run simulation pilot, and the player's earlier report that skill gains did not feel like progress. The requested 10,000-run study was stopped before completion. No phone was connected, so this is not a hands-on usability or visual test.

GameFlow, MDA, and self-determination research are design/evaluation frameworks, not a standardized numeric certification scale. The 1–5 scores below are a transparent working rubric: 1 = major weakness, 3 = mixed/adequate, 5 = strong and validated with players. This overall rating is an informed static assessment, not a research result.

## GameFlow assessment

| Dimension | Rating | Current evidence |
|---|---:|---|
| Concentration | 2.5/5 | Combat provides a responsive 7×7 board, but also stacks enemy intents, HP/status, five ink pools, skill/progression indicators, move hints, a card row, and utility controls. Many compact labels are 7–11sp. This may compete for attention on a phone; it needs device and player testing. |
| Challenge | 2/5 | In the 100-run Dread 0 pilot, every synthetic policy won, generally reaching Act III with 98–99% HP. This is a warning about bot-facing pressure, not a human win-rate estimate. |
| Player skills | 3/5 | Match-3 choices interact with spectrum, ink, cards, skills, supports, and route/build choices. However, the player's reported lack of felt improvement and the pilot's high completion/progression leave mastery and strategic learning unverified. |
| Control | 4/5 | Legal-swap chips, drag and tap-based swaps, optional one-tap play, tactical hints, and selectable routes give players multiple ways to act and understand choices. |
| Clear goals | 3/5 | Enemy intents are telegraphed, phase prompts explain the next action, class selection previews starting tools, and a rules guide exists. The guide is inside Settings, while the combat loop has several phases and resource terms to learn. |
| Feedback | 3.5/5 | Damage previews, enemy intent badges, match/cascade effects, combat callouts, XP, level-up messages, and unlock prompts provide frequent feedback. Upgrade feedback still appears to emphasize XP/points and labels more than a clear before/after effect on the player's build. |
| Immersion | 3.5/5 | The forge/ember visual language, enemy portraits, ambient effects, and soundtrack are coherent. This is based on implementation, not player-reported immersion. |
| Social interaction | N/A | Emberfall is currently a single-player game; this GameFlow dimension is not a target for this review. |

**Working overall rating: 3.1/5, low confidence.** This is the unweighted mean of the seven applicable GameFlow dimensions above; the rubric and mean are ours, not GameFlow's published scoring system.

## Related research and application

- **GameFlow:** Sweetser and Wyeth identify concentration, challenge, skills, control, clear goals, feedback, immersion, and social interaction as elements associated with game enjoyment. Their initial evaluation used expert reviews of two real-time strategy games, so these criteria are useful prompts—not a validated match-3 score or a universal difficulty target. [Sweetser & Wyeth, 2005](https://doi.org/10.1145/1077246.1077253)
- **MDA:** Mechanics should be judged by the dynamics they create and the experience players get from those dynamics. Emberfall has considerable mechanical breadth; the available evidence does not establish that its build choices create a felt sense of mastery. [Hunicke, LeBlanc & Zubek, 2004](https://users.cs.northwestern.edu/~hunicke/MDA.pdf)
- **Self-determination theory:** Ryan, Rigby, and Przybylski's game research focuses on autonomy, competence, and relatedness as needs relevant to motivation. Emberfall supports autonomy through class, route, seed, Dread, and build choices. Competence is the concern: progression exists, but the player's report suggests it may not communicate improvement. Relatedness is not a requirement for this single-player design. [Ryan et al., 2006](https://doi.org/10.1007/s11031-006-9051-8)
- **Accessibility guidance:** WCAG 2.2 is a W3C Recommendation with testable criteria, including guidance relevant to mobile use; it is not, by itself, a native Android conformance test. The app already has color-glyph support, tactical hints, fast animations, multiple board input modes, and TalkBack semantics on board tiles and map nodes. Compact 7–11sp status text and untested screen-reader, text-scaling, contrast, and touch-target behavior remain risks. [W3C WCAG 2.2](https://www.w3.org/TR/WCAG22/)

## Highest-value next steps

1. Make the first combat teach the actual loop in context—swap to match, gain ink, cast, and respond to a telegraphed enemy action—rather than relying primarily on a rules guide in Settings.
2. Make each progression choice visibly change the build: show a concrete before/after effect and the next meaningful milestone. This directly addresses the reported “gaining skills but not improving” feeling.
3. Before changing enemy numbers, playtest with new and experienced players. Record turns per encounter, HP/flask loss, skill/card use, completion, and short challenge/mastery ratings after each act. The 100 bot runs do not establish human fun or difficulty.
4. Run TalkBack, enlarged-text, contrast, and touch-target checks on a connected device; the source review cannot establish accessibility conformance.

No gameplay balance values were changed as part of this review.
