package com.example.engine

/**
 * Deterministic automated campaign simulator for playtesting balance, progression, and invariants.
 * Strictly exercises the authoritative Match-3 swap combat contract (`SwapCells`) and reports
 * honest terminal completion counts versus stalled/incomplete runs.
 */
import java.util.concurrent.Callable
import java.util.concurrent.Executors

enum class SimulationPersona(val label: String) {
  CASUAL_EXPLORER("Casual explorer"),
  MATCH_HUNTER("Combo hunter"),
  SPECTRUM_PLANNER("Wheel planner"),
  SURVIVALIST("Survivalist"),
  BUILD_CRAFTER("Build crafter"),
}

data class BalanceMetrics(
  val runsAttempted: Int,
  val runsCompleted: Int,
  val incompleteRuns: Int,
  val wins: Int,
  val hpDefeats: Int,
  val zeroFlaskCollapses: Int,
  val turnCapHits: Int,
  val nodeCapHits: Int,
  val avgTurnsPerRun: Double,
  val avgActReached: Double,
  val avgFinalLevel: Double,
  val avgPassiveNodesUnlocked: Double,
  val avgSupportLinks: Double,
  val avgArtifacts: Double,
  val avgEnemiesSlain: Double,
  val avgWallOverflows: Double,
  val avgFinalHpPercent: Double,
)

data class PersonaBalanceSummary(
  val persona: SimulationPersona,
  val overall: BalanceMetrics,
  val perClass: Map<HeroClass, BalanceMetrics>,
)

data class PersonaBalanceStudyReport(
  val requestedRuns: Int,
  val dreadLevel: Int,
  val engineVersion: Int,
  val contentVersion: Int,
  val perPersona: Map<SimulationPersona, PersonaBalanceSummary>,
) {
  val runsAttempted: Int
    get() = perPersona.values.sumOf { it.overall.runsAttempted }
}

data class ClassSimulationStats(
  val runsAttempted: Int,
  val runsCompleted: Int,
  val incompleteRuns: Int,
  val wins: Int,
  val hpDefeats: Int,
  val zeroFlaskCollapses: Int,
  val avgTurnsPerRun: Double,
  val avgActReached: Double,
)

data class SimulationReport(
  val runsAttempted: Int,
  val runsCompleted: Int,
  val incompleteRuns: Int,
  val turnCapHits: Int,
  val nodeCapHits: Int,
  val wins: Int,
  val hpDefeats: Int,
  val zeroFlaskCollapses: Int,
  val avgTurnsPerRun: Double,
  val avgActReached: Double,
  val perClassBreakdown: Map<HeroClass, ClassSimulationStats> = emptyMap(),
)

data class SingleRunSimulationOutcome(
  val finalRun: RunState,
  val completed: Boolean,
  val hitTurnCap: Boolean,
  val hitNodeCap: Boolean,
)

object SimulationRunner {

  const val MAX_NODES_PER_RUN = 60
  const val MAX_TURNS_PER_COMBAT = 45

  /** Deterministic event policy: never select an option the player cannot currently afford. */
  fun firstAffordableEventChoice(run: RunState): EventChoiceDef? =
    run.activeEvent?.choices?.firstOrNull { choice ->
      run.cinders >= choice.minCindersRequired &&
        run.hp >= choice.minHpRequired &&
        run.flasks >= choice.minFlasksRequired
    }

  fun simulateFullRunWithOutcome(
    heroClass: HeroClass,
    seedText: String,
    previousRunDeckIds: List<String> = emptyList(),
    dreadLevel: Int = 0,
    persona: SimulationPersona? = null,
  ): SingleRunSimulationOutcome {
    var run = GameEngine.startNewRun(
      heroClass = heroClass,
      seedText = seedText,
      previousRunDeckIds = previousRunDeckIds,
      dreadLevel = dreadLevel,
    )
    var nodeSafety = 0
    var hitTurnCap = false
    var hitNodeCap = false

    while (run.gameOverReason == null && !run.runWon && nodeSafety < MAX_NODES_PER_RUN) {
      nodeSafety++
      val available = GameEngine.availableNodeIds(run)
      if (available.isEmpty()) break

      val preferredNode = available
        .mapNotNull { id -> run.actMap.nodes.firstOrNull { it.id == id } }
        .minByOrNull { node -> nodePriority(run, node, persona) } ?: break

      run = GameEngine.enterNode(run, preferredNode.id)

      when {
        run.combat != null -> {
          val (afterCombat, combatHitTurnCap) = playCombatBotWithStatus(run, persona)
          run = afterCombat
          if (combatHitTurnCap) {
            hitTurnCap = true
            break
          }
          if (run.runWon || run.gameOverReason != null) break
          if (run.combat?.phase == TurnPhase.COMBAT_WON) {
            run = resolveRewardsBot(run, persona)
          } else if (run.combat != null) {
            // Combat exited neither won nor terminated — stop cleanly so we never misreport completion.
            break
          }
        }
        run.pendingReward != null -> {
          run = resolveRewardsBot(run, persona)
        }
        run.activeEvent != null -> {
          val choice = firstAffordableEventChoice(run)
          if (choice == null) break
          val chosen = GameEngine.execute(run, GameCommand.ChooseEventOption(choice.id))
          if (!chosen.accepted) break
          run = chosen.run
          val left = GameEngine.execute(run, GameCommand.LeaveNode)
          if (!left.accepted) break
          run = left.run
        }
        run.shopStock != null -> {
          val stock = run.shopStock
          if (run.flasks < run.maxFlasks && !stock.flaskPurchased && run.cinders >= stock.flaskPrice) {
            run = GameEngine.shopBuyFlask(run)
          }
          val affordableRelics = run.shopStock?.relicIds
            ?.filter { id -> GameCatalog.relicById(id).price <= run.cinders }
            .orEmpty()
          val buyRelicId = preferredRelic(run, affordableRelics, persona)
          if (buyRelicId != null) {
            val res = GameEngine.execute(run, GameCommand.ShopBuyRelic(buyRelicId))
            if (res.accepted) run = res.run
          }
          val buyCardId = run.shopStock?.cardIds?.let { preferredCard(run, it, persona) }
          if (buyCardId != null && run.masterDeck.size < 18) {
            val res = GameEngine.execute(run, GameCommand.ShopBuyCard(buyCardId))
            if (res.accepted) run = res.run
          }
          run = GameEngine.leaveNonCombatNode(run)
        }
        run.inNonCombatNode -> {
          val shouldRest = when (persona) {
            SimulationPersona.CASUAL_EXPLORER -> run.hp < run.maxHp * 0.58f || run.flasks <= 1
            SimulationPersona.MATCH_HUNTER -> run.hp < run.maxHp * 0.38f || run.flasks == 0
            SimulationPersona.SPECTRUM_PLANNER -> run.hp < run.maxHp * 0.58f || run.flasks <= 1
            SimulationPersona.SURVIVALIST -> run.hp < run.maxHp * 0.78f || run.flasks <= 2
            SimulationPersona.BUILD_CRAFTER -> run.hp < run.maxHp * 0.52f || run.flasks <= 1
            null -> run.hp < run.maxHp * 0.75f || run.flasks < run.maxFlasks
          }
          if (shouldRest) {
            run = GameEngine.campfireRest(run)
          } else {
            val unupgraded = preferredUpgrade(run, persona)
            run = if (unupgraded != null) {
              GameEngine.campfireUpgradeCard(run, unupgraded.uid)
            } else {
              GameEngine.campfireRest(run)
            }
          }
          run = GameEngine.leaveNonCombatNode(run)
        }
      }
    }

    val isTerminal = run.runWon || run.gameOverReason != null
    if (!isTerminal && nodeSafety >= MAX_NODES_PER_RUN) {
      hitNodeCap = true
    }

    return SingleRunSimulationOutcome(
      finalRun = run,
      completed = isTerminal,
      hitTurnCap = hitTurnCap,
      hitNodeCap = hitNodeCap,
    )
  }

  fun simulateFullRun(
    heroClass: HeroClass,
    seedText: String,
    previousRunDeckIds: List<String> = emptyList(),
    dreadLevel: Int = 0,
    persona: SimulationPersona? = null,
  ): RunState = simulateFullRunWithOutcome(
    heroClass = heroClass,
    seedText = seedText,
    previousRunDeckIds = previousRunDeckIds,
    dreadLevel = dreadLevel,
    persona = persona,
  ).finalRun

  private fun resolveRewardsBot(
    initialRun: RunState,
    persona: SimulationPersona? = null,
  ): RunState {
    var run = initialRun
    if (run.combat?.phase == TurnPhase.COMBAT_WON) {
      run = GameEngine.openRewardsScreen(run)
    }

    // Allocate available Upaya passive points along unlocked branches
    var passiveGuard = 0
    while (run.growth.unspentPassivePoints > 0 && passiveGuard < 6) {
      passiveGuard++
      val nextNode = ProgressionCatalog.passiveNodes
        .filter { run.growth.canUnlockPassive(it.id) }
        .minByOrNull { passivePriority(run, it, persona) } ?: break
      val res = GameEngine.execute(run, GameCommand.UnlockPassiveNode(nextNode.id))
      if (!res.accepted) break
      run = res.run
    }

    val reward = run.pendingReward ?: return run
    if (reward.relicRewardId != null && !reward.relicPicked) {
      run = GameEngine.claimRewardRelic(run)
    }

    val afterRelic = run.pendingReward
    if (afterRelic != null && afterRelic.supportChoices.isNotEmpty() && !afterRelic.supportPicked) {
      val pick = preferredSupport(run, afterRelic.supportChoices, persona)
      val replaceSlot = if (run.growth.socketedSupportIds.size >= run.growth.maxSockets) 0 else -1
      val socketRes = GameEngine.execute(run, GameCommand.SocketSupport(pick, replaceSlot))
      run = if (socketRes.accepted) socketRes.run else GameEngine.execute(run, GameCommand.SkipSupportChoice).run
    }

    val afterSupport = run.pendingReward
    if (afterSupport != null && afterSupport.artifactChoices.isNotEmpty() && !afterSupport.artifactPicked) {
      val pick = preferredArtifact(run, afterSupport.artifactChoices, persona)
      val bindRes = GameEngine.execute(run, GameCommand.BindArtifact(pick))
      run = if (bindRes.accepted) bindRes.run else GameEngine.execute(run, GameCommand.SkipArtifactChoice).run
    }

    val afterArtifact = run.pendingReward
    if (afterArtifact != null && afterArtifact.cardChoices.isNotEmpty() && !afterArtifact.cardPicked) {
      run = if (run.masterDeck.size < 16) {
        GameEngine.pickRewardCard(run, preferredCard(run, afterArtifact.cardChoices, persona))
      } else {
        GameEngine.skipRewardCard(run)
      }
    }

    return GameEngine.finishRewardsAndAdvanceIfBoss(run)
  }

  private fun playCombatBotWithStatus(
    initialRun: RunState,
    persona: SimulationPersona? = null,
  ): Pair<RunState, Boolean> {
    var run = initialRun
    var turnGuard = 0

    while (
      run.combat != null &&
      run.combat.phase != TurnPhase.COMBAT_WON &&
      run.combat.phase != TurnPhase.GAME_OVER &&
      run.gameOverReason == null &&
      turnGuard < MAX_TURNS_PER_COMBAT
    ) {
      turnGuard++

      // Emergency flask if low HP and >1 flask remaining
      if (run.hp < run.maxHp * flaskUseThreshold(persona) && run.flasks > 1) {
        run = GameEngine.useFlask(run)
        if (run.gameOverReason != null) break
      }

      // Witness Mind Illusion once per turn while illusion veil remains active
      val preWeaveCombat = run.combat
      if (persona != SimulationPersona.CASUAL_EXPLORER &&
        preWeaveCombat != null && !preWeaveCombat.mindIllusion.shattered &&
        !preWeaveCombat.mindIllusion.witnessUsedThisTurn
      ) {
        val wit = GameEngine.execute(run, GameCommand.WitnessIllusion)
        if (wit.accepted) run = wit.run
        if (run.combat?.phase == TurnPhase.COMBAT_WON || run.gameOverReason != null) break
      }

      // WEAVE phase: strictly authoritative Match-3 SwapCells (no legacy TapCell fallback)
      var moveGuard = 0
      while (run.combat?.phase == TurnPhase.WEAVE && run.combat.tapsRemaining > 0 && moveGuard < 8) {
        moveGuard++
        val combat = run.combat
        if (combat.player.overdriveCharge >= PlayerCombatState.MAX_OVERDRIVE) {
          val ult = GameEngine.execute(run, GameCommand.TriggerOverdrive)
          if (ult.accepted) {
            run = ult.run
            if (run.combat?.phase == TurnPhase.COMBAT_WON || run.gameOverReason != null) break
            continue
          }
        }
        val bestSwap = chooseBoardSwap(run, combat, persona, moveGuard) ?: break
        val swapRes = GameEngine.execute(
          run,
          GameCommand.SwapCells(bestSwap.from.row, bestSwap.from.col, bestSwap.to.row, bestSwap.to.col),
        )
        if (!swapRes.accepted) break
        run = swapRes.run
        if (run.combat?.phase == TurnPhase.COMBAT_WON || run.gameOverReason != null) break
      }
      if (run.combat?.phase == TurnPhase.COMBAT_WON || run.gameOverReason != null) break

      // Move to CAST phase
      if (run.combat?.phase == TurnPhase.WEAVE) {
        run = GameEngine.proceedToCast(run)
      }

      // Fire Signature Overdrive if charged during WEAVE
      if (run.combat?.phase == TurnPhase.CAST &&
        run.combat.player.overdriveCharge >= PlayerCombatState.MAX_OVERDRIVE
      ) {
        val ult = GameEngine.execute(run, GameCommand.TriggerOverdrive)
        if (ult.accepted) run = ult.run
        if (run.combat?.phase == TurnPhase.COMBAT_WON || run.gameOverReason != null) break
      }

      // CAST phase: greedily play affordable cards, prioritizing defense if enemy attacks hard
      var castSafety = 0
      while (run.combat?.phase == TurnPhase.CAST && castSafety < 8) {
        castSafety++
        val combat = run.combat
        val incomingAtk = intentDamage(combat.enemy.slot1Intent) + intentDamage(combat.enemy.slot2Intent)
        val needDefense = incomingAtk > combat.player.guardBlock + 6
        val playableCards = combat.combatDeck.hand.mapNotNull { inst ->
          val def = GameCatalog.cardById(inst.defId)
          if (combat.player.vigil >= def.vigilCost &&
            GameEngine.tryPayCardCost(combat.resources, def, inst.upgraded) != null
          ) inst to def else null
        }
        val playable = chooseCombatCard(playableCards, run, combat, persona, needDefense)?.first ?: break

        val castResult = GameEngine.execute(run, GameCommand.CastCard(playable.uid))
        if (!castResult.accepted) break
        run = castResult.run
        if (run.combat?.phase == TurnPhase.COMBAT_WON || run.gameOverReason != null) break
      }

      if (run.combat?.phase == TurnPhase.COMBAT_WON || run.gameOverReason != null) break
      run = GameEngine.endTurn(run)
    }

    val finalCombat = run.combat
    val stillUnfinished = finalCombat != null &&
      finalCombat.phase != TurnPhase.COMBAT_WON &&
      finalCombat.phase != TurnPhase.GAME_OVER &&
      run.gameOverReason == null &&
      !run.runWon

    return run to (stillUnfinished && turnGuard >= MAX_TURNS_PER_COMBAT)
  }

  private fun intentDamage(intent: EnemyIntent): Int = when (intent) {
    is EnemyIntent.Attack -> intent.damage * intent.hits
    is EnemyIntent.SiphonFlask -> intent.damage
    is EnemyIntent.InflictBrand -> intent.damage
    is EnemyIntent.InflictFog -> intent.damage
    is EnemyIntent.SealColumn -> intent.damage
    else -> 0
  }

  private fun nodePriority(run: RunState, node: MapNode, persona: SimulationPersona?): Int {
    val hpRatio = run.hp.toFloat() / run.maxHp.coerceAtLeast(1)
    return when (persona) {
      null -> when (node.type) {
        MapNodeType.CAMPFIRE -> if (hpRatio < 0.65f || run.flasks <= 1) 0 else 4
        MapNodeType.TREASURE -> 1
        MapNodeType.EVENT -> 2
        MapNodeType.MERCHANT -> if (run.cinders >= 70) 2 else 5
        MapNodeType.COMBAT -> 3
        MapNodeType.SHADE -> 4
        MapNodeType.ELITE -> if (hpRatio > 0.72f) 4 else 6
        MapNodeType.BOSS -> 7
      }
      SimulationPersona.CASUAL_EXPLORER -> when (node.type) {
        MapNodeType.COMBAT -> 0
        MapNodeType.TREASURE -> 1
        MapNodeType.EVENT -> 2
        MapNodeType.CAMPFIRE -> if (hpRatio < 0.58f) 1 else 4
        MapNodeType.MERCHANT -> 5
        MapNodeType.SHADE -> 5
        MapNodeType.ELITE -> 7
        MapNodeType.BOSS -> 8
      }
      SimulationPersona.MATCH_HUNTER -> when (node.type) {
        MapNodeType.ELITE -> if (hpRatio > 0.68f) 0 else 5
        MapNodeType.COMBAT -> 1
        MapNodeType.SHADE -> 2
        MapNodeType.TREASURE -> 3
        MapNodeType.EVENT -> 4
        MapNodeType.CAMPFIRE -> if (hpRatio < 0.45f) 2 else 5
        MapNodeType.MERCHANT -> 5
        MapNodeType.BOSS -> 8
      }
      SimulationPersona.SPECTRUM_PLANNER -> when (node.type) {
        MapNodeType.COMBAT -> 0
        MapNodeType.TREASURE -> 1
        MapNodeType.EVENT -> 2
        MapNodeType.MERCHANT -> if (run.cinders >= 70) 2 else 5
        MapNodeType.CAMPFIRE -> if (hpRatio < 0.6f || run.flasks <= 1) 2 else 4
        MapNodeType.SHADE -> 3
        MapNodeType.ELITE -> if (hpRatio > 0.72f) 4 else 6
        MapNodeType.BOSS -> 8
      }
      SimulationPersona.SURVIVALIST -> when (node.type) {
        MapNodeType.CAMPFIRE -> if (hpRatio < 0.78f || run.flasks <= 2) 0 else 3
        MapNodeType.TREASURE -> 1
        MapNodeType.EVENT -> 2
        MapNodeType.MERCHANT -> if (run.cinders >= 50 && run.flasks < run.maxFlasks) 2 else 4
        MapNodeType.COMBAT -> 3
        MapNodeType.SHADE -> 5
        MapNodeType.ELITE -> 7
        MapNodeType.BOSS -> 8
      }
      SimulationPersona.BUILD_CRAFTER -> when (node.type) {
        MapNodeType.TREASURE -> 0
        MapNodeType.EVENT -> 1
        MapNodeType.CAMPFIRE -> if (hpRatio < 0.55f || run.flasks <= 1) 2 else 4
        MapNodeType.MERCHANT -> if (run.cinders >= 70) 2 else 5
        MapNodeType.COMBAT -> 3
        MapNodeType.SHADE -> 4
        MapNodeType.ELITE -> if (hpRatio > 0.72f) 4 else 6
        MapNodeType.BOSS -> 8
      }
    }
  }

  private fun passivePriority(
    run: RunState,
    node: PassiveNodeDef,
    persona: SimulationPersona?,
  ): Int {
    if (persona == null) return ProgressionCatalog.passiveNodes.indexOf(node)
    val preferredBranch = when (persona) {
      SimulationPersona.CASUAL_EXPLORER -> null
      SimulationPersona.MATCH_HUNTER -> PassiveBranch.FOUNDRY
      SimulationPersona.SPECTRUM_PLANNER -> PassiveBranch.ESCAPEMENT
      SimulationPersona.SURVIVALIST -> PassiveBranch.IRON
      SimulationPersona.BUILD_CRAFTER -> when (run.heroClass) {
        HeroClass.ASHEN_MONK -> PassiveBranch.FOUNDRY
        HeroClass.QUARRY_WITCH -> PassiveBranch.ESCAPEMENT
        HeroClass.THE_UNLIT -> PassiveBranch.IRON
      }
    }
    if (persona == SimulationPersona.CASUAL_EXPLORER) {
      return deterministicIndex(run, "passive-${run.growth.unspentPassivePoints}", 10) +
        node.tier * 10
    }
    return (if (node.branch == preferredBranch) 0 else 100) + node.tier
  }

  private fun preferredSupport(
    run: RunState,
    choices: List<String>,
    persona: SimulationPersona?,
  ): String = preferredByOrder(
    run,
    choices,
    persona,
    "support-${run.growth.socketedSupportIds.size}",
    when (persona) {
      SimulationPersona.MATCH_HUNTER -> listOf(
        "sup_echo_strike", "sup_blood_kiln", "sup_chain_cascade", "sup_hue_resonance",
      )
      SimulationPersona.SPECTRUM_PLANNER -> listOf(
        "sup_hue_resonance", "sup_chain_cascade", "sup_prism_forge", "sup_echo_strike",
      )
      SimulationPersona.SURVIVALIST -> listOf(
        "sup_tempered_guard", "sup_shatter_wave", "sup_soot_eater", "sup_echo_strike",
      )
      SimulationPersona.BUILD_CRAFTER -> listOf(
        "sup_echo_strike", "sup_prism_forge", "sup_hue_resonance", "sup_chain_cascade",
      )
      else -> emptyList()
    },
  )

  private fun preferredArtifact(
    run: RunState,
    choices: List<String>,
    persona: SimulationPersona?,
  ): String = preferredByOrder(
    run,
    choices,
    persona,
    "artifact-${run.growth.tantricArtifactIds.size}",
    when (persona) {
      SimulationPersona.MATCH_HUNTER -> listOf(
        "art_tamra_yantra", "art_rudraksha_mala", "art_nada_damaru", "art_bhasma_casket",
      )
      SimulationPersona.SPECTRUM_PLANNER -> listOf(
        "art_sphatika_mala", "art_nada_damaru", "art_tamra_yantra", "art_kashmiri_darpana",
      )
      SimulationPersona.SURVIVALIST -> listOf(
        "art_bhasma_casket", "art_kapala_bowl", "art_kashmiri_darpana", "art_sphatika_mala",
      )
      SimulationPersona.BUILD_CRAFTER -> listOf(
        "art_tantraloka_folio", "art_tamra_yantra", "art_sphatika_mala", "art_kapala_bowl",
      )
      else -> emptyList()
    },
  )

  private fun preferredRelic(
    run: RunState,
    choices: List<String>,
    persona: SimulationPersona?,
  ): String? {
    if (choices.isEmpty()) return null
    return preferredByOrder(run, choices, persona, "shop-relic", when (persona) {
      SimulationPersona.MATCH_HUNTER -> listOf("relic_ember_whetstone", "relic_quarry_signet", "relic_refracting_lens")
      SimulationPersona.SPECTRUM_PLANNER -> listOf("relic_refracting_lens", "relic_spectrum_astrolabe", "relic_moss_talisman")
      SimulationPersona.SURVIVALIST -> listOf("relic_sovereign_seal", "relic_hermetic_stopper", "relic_ashen_hourglass")
      SimulationPersona.BUILD_CRAFTER -> listOf("relic_ashen_hourglass", "relic_spectrum_astrolabe", "relic_cinder_tongs")
      else -> emptyList()
    })
  }

  private fun preferredCard(
    run: RunState,
    choices: List<String>,
    persona: SimulationPersona?,
  ): String {
    require(choices.isNotEmpty()) { "Cannot select a card from an empty list" }
    if (persona == null) return choices.first()
    if (persona == SimulationPersona.CASUAL_EXPLORER) {
      return choices[deterministicIndex(run, "card-${choices.size}", choices.size)]
    }
    return choices.maxByOrNull { id ->
      val card = GameCatalog.cardById(id)
      when (persona) {
        SimulationPersona.CASUAL_EXPLORER -> 0
        SimulationPersona.MATCH_HUNTER ->
          card.damage * 5 + card.vigilBurnMax * card.damagePerBurnedVigil +
            card.paintCount + card.spawnPrisms * 4
        SimulationPersona.SPECTRUM_PLANNER ->
          card.damage * 2 + card.drawCards * 5 + card.inkGainAmount * 6 +
            card.sparkGain * 4 + if (card.frameHue == run.heroClass.primaryHue) 12 else 0
        SimulationPersona.SURVIVALIST ->
          card.blockGain * 6 + card.gainFlasks * 40 + (if (card.skipWallRise) 30 else 0) +
            card.shatterStoneCount * 8 + card.damage
        SimulationPersona.BUILD_CRAFTER ->
          card.drawCards * 10 + card.paintCount * 3 + card.inkGainAmount * 5 +
            card.sparkGain * 5 + card.spawnPrisms * 7 + card.damage + card.blockGain
      }
    } ?: choices.first()
  }

  private fun preferredUpgrade(run: RunState, persona: SimulationPersona?): CardInstance? {
    val candidates = run.masterDeck.filterNot { it.upgraded }
    if (candidates.isEmpty()) return null
    val selectedId = preferredCard(run, candidates.map { it.defId }, persona)
    return candidates.firstOrNull { it.defId == selectedId } ?: candidates.first()
  }

  private fun preferredByOrder(
    run: RunState,
    choices: List<String>,
    persona: SimulationPersona?,
    salt: String,
    preference: List<String>,
  ): String {
    require(choices.isNotEmpty()) { "Cannot select from an empty list" }
    if (persona == null) return choices.first()
    if (persona == SimulationPersona.CASUAL_EXPLORER) {
      return choices[deterministicIndex(run, salt, choices.size)]
    }
    return choices.minByOrNull { id ->
      val rank = preference.indexOf(id)
      if (rank < 0) preference.size + 1 else rank
    } ?: choices.first()
  }

  private fun deterministicIndex(run: RunState, salt: String, size: Int): Int {
    require(size > 0) { "Choice size must be positive" }
    val turnBits = run.stats.turnsTaken.toLong() shl 32
    val seed = run.runSeed xor (salt.hashCode().toLong() * -7046029254386353131L) xor turnBits
    return Math.floorMod(seed, size.toLong()).toInt()
  }

  private fun flaskUseThreshold(persona: SimulationPersona?): Float = when (persona) {
    SimulationPersona.CASUAL_EXPLORER -> 0.30f
    SimulationPersona.MATCH_HUNTER -> 0.28f
    SimulationPersona.SPECTRUM_PLANNER -> 0.42f
    SimulationPersona.SURVIVALIST -> 0.62f
    SimulationPersona.BUILD_CRAFTER -> 0.45f
    null -> 0.42f
  }

  private fun chooseBoardSwap(
    run: RunState,
    combat: CombatState,
    persona: SimulationPersona?,
    moveIndex: Int,
  ): ValidSwapOption? {
    val options = BoardEngine.findValidSwaps(combat.board, combat.spectrum)
    if (options.isEmpty()) return null
    if (persona == null) return options.first()
    if (persona == SimulationPersona.CASUAL_EXPLORER) {
      return options[deterministicIndex(run, "swap-$moveIndex", options.size)]
    }
    return options.maxByOrNull { option ->
      val preview = option.preview
      when (persona) {
        SimulationPersona.CASUAL_EXPLORER -> 0
        SimulationPersona.MATCH_HUNTER ->
          preview.coords.size * 1_000 + option.previewDamage * 10 + preview.shatteredStone.size * 80
        SimulationPersona.SPECTRUM_PLANNER ->
          (if (option.advancesWheel) 100_000 else 0) +
            option.effectiveHalfSteps * 1_000 + preview.totalInkAmount * 100 +
            option.previewDamage * 10 + preview.coords.size
        SimulationPersona.SURVIVALIST ->
          preview.stoneDefenseBonus * 400 + preview.shatteredStone.size * 250 +
            preview.clearedAsh.size * 100 + preview.ashChipDamage * 20 +
            option.previewDamage * 5 + preview.coords.size
        SimulationPersona.BUILD_CRAFTER ->
          preview.totalInkAmount * 500 + preview.prismCount * 200 +
            (if (option.advancesWheel) 100 else 0) +
            option.previewDamage * 10 + preview.coords.size
      }
    } ?: options.first()
  }

  private fun chooseCombatCard(
    playable: List<Pair<CardInstance, CardDef>>,
    run: RunState,
    combat: CombatState,
    persona: SimulationPersona?,
    needDefense: Boolean,
  ): Pair<CardInstance, CardDef>? {
    if (playable.isEmpty()) return null
    if (persona == null) {
      return playable.firstOrNull { (_, def) ->
        !needDefense || def.blockGain > 0 || def.skipWallRise || def.damage >= 8
      } ?: playable.first()
    }
    if (persona == SimulationPersona.CASUAL_EXPLORER) {
      return playable[deterministicIndex(
        run = run,
        salt = "cast-${combat.turn.turnNumber}-${playable.size}",
        size = playable.size,
      )]
    }
    return playable.maxByOrNull { (_, card) ->
      when (persona) {
        SimulationPersona.CASUAL_EXPLORER -> 0
        SimulationPersona.MATCH_HUNTER ->
          card.damage * 6 + card.vigilBurnMax * card.damagePerBurnedVigil +
            (if (needDefense) {
              card.blockGain * 8 + (if (card.skipWallRise) 60 else 0)
            } else {
              card.blockGain
            })
        SimulationPersona.SPECTRUM_PLANNER ->
          card.damage * 2 + card.drawCards * 8 + card.inkGainAmount * 8 +
            card.sparkGain * 6 + if (card.frameHue == combat.spectrum.currentHue) 16 else 0
        SimulationPersona.SURVIVALIST ->
          card.blockGain * 10 + (if (card.skipWallRise) 80 else 0) +
            card.gainFlasks * 100 + card.shatterStoneCount * 8 + card.damage
        SimulationPersona.BUILD_CRAFTER ->
          card.drawCards * 12 + card.paintCount * 4 + card.inkGainAmount * 8 +
            card.sparkGain * 8 + card.spawnPrisms * 10 + card.damage + card.blockGain
      }
    } ?: playable.first()
  }

  fun runBatchSimulation(
    seedsPerClass: Int = 3,
    dreadLevel: Int = 0,
  ): SimulationReport {
    require(seedsPerClass >= 0) { "seedsPerClass must be non-negative" }
    require(dreadLevel in 0..3) { "dreadLevel must be between 0 and 3" }
    var attempted = 0
    var completed = 0
    var incomplete = 0
    var turnCapHits = 0
    var nodeCapHits = 0
    var wins = 0
    var hpDefeats = 0
    var flaskDefeats = 0
    var totalTurns = 0
    var totalAct = 0
    var shadePriorDeck: List<String> = emptyList()
    val perClass = LinkedHashMap<HeroClass, ClassSimulationStats>()

    for (hero in HeroClass.entries) {
      var cAttempted = 0
      var cCompleted = 0
      var cIncomplete = 0
      var cWins = 0
      var cHpDefeats = 0
      var cFlaskDefeats = 0
      var cTurns = 0
      var cAct = 0

      for (i in 1..seedsPerClass) {
        val outcome = simulateFullRunWithOutcome(
          heroClass = hero,
          seedText = "SIM-${hero.name}-$i-D$dreadLevel",
          previousRunDeckIds = shadePriorDeck,
          dreadLevel = dreadLevel,
        )
        val finalRun = outcome.finalRun
        // EFB-006: Only defeated runs overwrite the persistent Shade deck snapshot
        if (finalRun.gameOverReason != null) {
          shadePriorDeck = finalRun.masterDeck.map { it.defId }
        }
        attempted++
        cAttempted++
        if (outcome.hitTurnCap) turnCapHits++
        if (outcome.hitNodeCap) nodeCapHits++

        if (outcome.completed) {
          completed++
          cCompleted++
          when {
            finalRun.runWon -> {
              wins++
              cWins++
            }
            finalRun.gameOverReason == GameOverReason.ZERO_FLASKS -> {
              flaskDefeats++
              cFlaskDefeats++
            }
            else -> {
              hpDefeats++
              cHpDefeats++
            }
          }
        } else {
          incomplete++
          cIncomplete++
        }
        totalTurns += finalRun.stats.turnsTaken
        totalAct += finalRun.currentAct
        cTurns += finalRun.stats.turnsTaken
        cAct += finalRun.currentAct
      }

      perClass[hero] = ClassSimulationStats(
        runsAttempted = cAttempted,
        runsCompleted = cCompleted,
        incompleteRuns = cIncomplete,
        wins = cWins,
        hpDefeats = cHpDefeats,
        zeroFlaskCollapses = cFlaskDefeats,
        avgTurnsPerRun = if (cAttempted == 0) 0.0 else cTurns.toDouble() / cAttempted,
        avgActReached = if (cAttempted == 0) 0.0 else cAct.toDouble() / cAttempted,
      )
    }

    // These are accounting invariants, not presentation estimates.
    check(attempted == completed + incomplete) {
      "Simulation accounting mismatch: attempted=$attempted completed=$completed incomplete=$incomplete"
    }
    check(turnCapHits <= incomplete) { "A turn-capped simulation cannot be counted as completed" }
    check(nodeCapHits <= incomplete) { "A node-capped simulation cannot be counted as completed" }
    check(perClass.values.sumOf { it.runsAttempted } == attempted)
    check(perClass.values.sumOf { it.runsCompleted } == completed)
    check(perClass.values.sumOf { it.incompleteRuns } == incomplete)

    return SimulationReport(
      runsAttempted = attempted,
      runsCompleted = completed,
      incompleteRuns = incomplete,
      turnCapHits = turnCapHits,
      nodeCapHits = nodeCapHits,
      wins = wins,
      hpDefeats = hpDefeats,
      zeroFlaskCollapses = flaskDefeats,
      avgTurnsPerRun = if (attempted == 0) 0.0 else totalTurns.toDouble() / attempted,
      avgActReached = if (attempted == 0) 0.0 else totalAct.toDouble() / attempted,
      perClassBreakdown = perClass,
    )
  }

  fun runPersonaStudy(
    totalRuns: Int = 10_000,
    dreadLevel: Int = 0,
    parallelism: Int = Runtime.getRuntime().availableProcessors().coerceAtMost(4),
  ): PersonaBalanceStudyReport {
    require(totalRuns >= SimulationPersona.entries.size) {
      "totalRuns must provide at least one run per persona"
    }
    require(dreadLevel in 0..3) { "dreadLevel must be between 0 and 3" }
    require(parallelism > 0) { "parallelism must be positive" }

    val personas = SimulationPersona.entries
    val heroClasses = HeroClass.entries
    val executor = Executors.newFixedThreadPool(parallelism.coerceAtMost(personas.size))
    try {
      val futures = personas.mapIndexed { personaIndex, persona ->
        executor.submit(Callable {
          val overall = BalanceAccumulator()
          val byClass = heroClasses.associateWith { BalanceAccumulator() }
          val classSeedCounts = heroClasses.associateWith { 0 }.toMutableMap()
          val personaRuns = totalRuns / personas.size +
            if (personaIndex < totalRuns % personas.size) 1 else 0

          repeat(personaRuns) { runIndex ->
            val heroClass = heroClasses[(runIndex + personaIndex) % heroClasses.size]
            val classSeedIndex = classSeedCounts.getValue(heroClass)
            classSeedCounts[heroClass] = classSeedIndex + 1
            val seedText = "PERSONA-${persona.name}-${heroClass.name}-$classSeedIndex-D$dreadLevel"
            val outcome = simulateFullRunWithOutcome(
              heroClass = heroClass,
              seedText = seedText,
              dreadLevel = dreadLevel,
              persona = persona,
            )
            overall.add(outcome)
            byClass.getValue(heroClass).add(outcome)
          }

          PersonaBalanceSummary(
            persona = persona,
            overall = overall.toMetrics(),
            perClass = byClass.mapValues { (_, stats) -> stats.toMetrics() },
          )
        })
      }

      val summaries = futures.map { it.get() }.associateByTo(LinkedHashMap()) { it.persona }
      check(summaries.values.sumOf { it.overall.runsAttempted } == totalRuns)
      check(summaries.values.all { summary ->
        summary.overall.runsAttempted ==
          summary.overall.runsCompleted + summary.overall.incompleteRuns
      })
      return PersonaBalanceStudyReport(
        requestedRuns = totalRuns,
        dreadLevel = dreadLevel,
        engineVersion = RunState.CURRENT_ENGINE_VERSION,
        contentVersion = RunState.CURRENT_CONTENT_VERSION,
        perPersona = summaries,
      )
    } finally {
      executor.shutdown()
    }
  }

  private class BalanceAccumulator {
    private var attempted = 0
    private var completed = 0
    private var incomplete = 0
    private var wins = 0
    private var hpDefeats = 0
    private var zeroFlask = 0
    private var turnCapHits = 0
    private var nodeCapHits = 0
    private var turns = 0
    private var act = 0
    private var level = 0
    private var passiveNodes = 0
    private var supportLinks = 0
    private var artifacts = 0
    private var enemiesSlain = 0
    private var wallOverflows = 0
    private var finalHpPercent = 0.0

    fun add(outcome: SingleRunSimulationOutcome) {
      val run = outcome.finalRun
      attempted++
      if (outcome.completed) completed++ else incomplete++
      if (run.runWon) wins++
      if (run.gameOverReason == GameOverReason.ZERO_FLASKS) {
        zeroFlask++
      } else if (run.gameOverReason != null) {
        hpDefeats++
      }
      if (outcome.hitTurnCap) turnCapHits++
      if (outcome.hitNodeCap) nodeCapHits++
      turns += run.stats.turnsTaken
      act += run.currentAct
      level += run.growth.level
      passiveNodes += run.growth.unlockedPassiveIds.size
      supportLinks += run.growth.socketedSupportIds.size
      artifacts += run.growth.tantricArtifactIds.size
      enemiesSlain += run.stats.enemiesSlain
      wallOverflows += run.stats.wallOverflowsTriggered
      finalHpPercent += run.hp.toDouble() * 100.0 / run.maxHp.coerceAtLeast(1)
    }

    fun toMetrics(): BalanceMetrics {
      fun average(value: Int): Double = if (attempted == 0) 0.0 else value.toDouble() / attempted
      return BalanceMetrics(
        runsAttempted = attempted,
        runsCompleted = completed,
        incompleteRuns = incomplete,
        wins = wins,
        hpDefeats = hpDefeats,
        zeroFlaskCollapses = zeroFlask,
        turnCapHits = turnCapHits,
        nodeCapHits = nodeCapHits,
        avgTurnsPerRun = average(turns),
        avgActReached = average(act),
        avgFinalLevel = average(level),
        avgPassiveNodesUnlocked = average(passiveNodes),
        avgSupportLinks = average(supportLinks),
        avgArtifacts = average(artifacts),
        avgEnemiesSlain = average(enemiesSlain),
        avgWallOverflows = average(wallOverflows),
        avgFinalHpPercent = if (attempted == 0) 0.0 else finalHpPercent / attempted,
      )
    }
  }
}
