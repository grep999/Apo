# Emberfall Balance Study — Current Findings

## Status

The requested 10,000-campaign study did **not** complete. Its first Gradle invocation reported the test as `UP-TO-DATE`, so it did not run the requested sample. A forced rerun compiled successfully and entered the test, but it was stopped at the user's request while still running. No 10,000-run results should be inferred.

The completed pilot contains 100 full campaigns: 20 per synthetic policy, spread across Ashen Monk, Quarry Witch, and The Unlit at Dread 0. All 100 won; none were incomplete, defeated, or stopped by a simulation cap. Average completion reached Act III, with about 26–30 turns, 26–29 enemies defeated, and 98–99% HP remaining. Runs generally acquired all 12 passive nodes, 3 support links, and 8 artifacts.

## Interpretation

This is a strong signal that the current default campaign may offer too little pressure **for these bot policies**, not evidence that human players will find it easy or fun. The five policies—Casual Explorer, Match Hunter, Spectrum Planner, Survivalist, and Build Crafter—are synthetic heuristics, not recruited users. Even the casual policy chooses among valid swaps; the simulator does not model misclicks, hesitation, learning, attention, or a player's subjective sense of mastery.

The pilot shows abundant mechanical progression, but cannot tell whether upgrades feel impactful. Do not tune enemy values from this sample alone. A small playtest with new and experienced players should record encounter turns, damage taken, skill use, deaths, and player-rated challenge and mastery after each act. If players progress mechanically without feeling stronger, prioritize clearer upgrade feedback and visible milestones before adding more rewards.

## Research basis

- Sweetser and Wyeth's *GameFlow* model identifies challenge, player skills, clear goals, and feedback among eight elements associated with enjoyment. Its initial evaluation used expert reviews of two real-time strategy games, so it is a useful design lens—not direct validation for Emberfall or a universal target win rate. [DOI: 10.1145/1077246.1077253](https://doi.org/10.1145/1077246.1077253)
- Hunicke, LeBlanc, and Zubek's *MDA* framework separates mechanics, the dynamics they produce, and the resulting player experience. For Emberfall, campaign win rate is only a mechanics-level signal; playtests are needed to judge whether combat choices and progression produce satisfying experiences. [Paper](https://users.cs.northwestern.edu/~hunicke/MDA.pdf)

## Build and device

The debug APK contains the distinct faceless-armored Unlit portrait (`ef_class_the_unlit_armor.webp`), rather than the Witch portrait recolored gold. The phone was not connected when installation was attempted, so this APK was not installed on-device. No gameplay balance numbers were changed.
