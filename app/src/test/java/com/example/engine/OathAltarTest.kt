package com.example.engine

import com.example.data.RunSnapshotCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.json.JSONObject
import org.junit.Test

class OathAltarTest {

  @Test
  fun `altar blocks map entry until a valid Oath is committed`() {
    val run = GameEngine.startNewRun(HeroClass.ASHEN_MONK, "OATH-ALTAR").copy(
      endlessMode = true,
      endlessDepth = 1,
      oathAltarPending = true,
    )

    val blocked = GameEngine.execute(run, GameCommand.ChooseNode(GameEngine.availableNodeIds(run).firstOrNull().orEmpty()))
    assertFalse(blocked.accepted)
    assertEquals(CommandRejectionReason.OATH_REQUIRED, blocked.rejectionReason)

    val oath = OathCatalog.offersFor(run).first()
    val command = GameCommand.ChooseEndlessOath(oath)
    val committed = GameEngine.execute(run, command)
    assertTrue(committed.accepted)
    assertEquals(listOf(oath), committed.run.activeOaths)
    assertFalse(committed.run.oathAltarPending)
    assertEquals(command, GameCommand.deserialize(command.serialize()))
    assertNotNull(GameEngine.availableNodeIds(committed.run).firstOrNull())
  }

  @Test
  fun `full Altar exchanges one bound Oath and rejects missing replacement`() {
    val run = GameEngine.startNewRun(HeroClass.ASHEN_MONK, "OATH-EXCHANGE").copy(
      endlessMode = true,
      endlessDepth = 3,
      activeOaths = listOf(OathId.MUTED_HAND, OathId.SEALED_SUPPORTS),
      oathAltarPending = true,
    )
    val newOath = OathCatalog.offersFor(run).first()

    val missingReplacement = GameEngine.execute(run, GameCommand.ChooseEndlessOath(newOath))
    assertFalse(missingReplacement.accepted)
    assertEquals(CommandRejectionReason.OATH_UNAVAILABLE, missingReplacement.rejectionReason)

    val exchanged = GameEngine.execute(
      run,
      GameCommand.ChooseEndlessOath(newOath, OathId.SEALED_SUPPORTS),
    )
    assertTrue(exchanged.accepted)
    assertEquals(listOf(OathId.MUTED_HAND, newOath), exchanged.run.activeOaths)
  }

  @Test
  fun `Cinder tiles are Oath-only and do not advance Spectrum`() {
    val deck = GameCatalog.starterDeckIds(HeroClass.ASHEN_MONK).mapIndexed { index, id ->
      CardInstance(uid = index + 1L, defId = id)
    }
    val standardPaint = BoardPaintDeck.createInitial(deck, SeededRng(41L)).first
    val oathPaint = BoardPaintDeck.createInitial(deck, SeededRng(41L), includeCinder = true).first

    assertFalse(Hue.CINDER in standardPaint.hueWeightsBp)
    assertTrue(Hue.CINDER in oathPaint.hueWeightsBp)
    assertTrue(oathPaint.drawBag.any { it == TileKind.Playable(Hue.CINDER) })

    val (_, resetSpectrum) = BoardEngine.previewSpectrumForPop(
      current = SpectrumState(currentHue = Hue.MOSS, runLength = 2, halfSteps = 4),
      resolvedHue = Hue.CINDER,
      usedPrism = false,
    )
    assertEquals(SpectrumState(), resetSpectrum)

    val board = BoardState(
      rows = 7,
      cols = 7,
      grid = List(7) { row ->
        List(7) { col ->
          Tile(
            id = (row * 7 + col + 1).toLong(),
            kind = if (row == 3 && col in 1..3) TileKind.Playable(Hue.CINDER)
            else TileKind.Playable(Hue.WHEEL_ORDER[(row + col) % Hue.WHEEL_ORDER.size]),
          )
        }
      },
      incomingRow = List(7) { col ->
        Tile(id = 50L + col, kind = TileKind.Playable(Hue.EMBER))
      },
    )
    val match = BoardEngine.resolveBoardMatches(board)
    assertTrue(match.isValid)
    assertEquals(Hue.CINDER, match.primaryHue)

    val run = GameEngine.startNewRun(HeroClass.ASHEN_MONK, "CINDER-MATCH").copy(
      endlessMode = true,
      endlessDepth = 1,
      activeOaths = listOf(OathId.CINDER_TILES),
    )
    val started = GameEngine.execute(run, GameCommand.ChooseNode(GameEngine.availableNodeIds(run).first()))
    val combat = requireNotNull(started.run.combat)
    assertTrue(Hue.CINDER in combat.paintDeck.hueWeightsBp)
    val cinderGrid = combat.board.grid.mapIndexed { row, tiles ->
      tiles.mapIndexed { col, tile ->
        if (row == 3 && col in 2..4) tile.copy(kind = TileKind.Playable(Hue.CINDER)) else tile
      }
    }
    val cinderRun = started.run.copy(
      combat = combat.copy(board = combat.board.copy(grid = cinderGrid)),
    )
    val cinderPop = GameEngine.execute(cinderRun, GameCommand.TapCell(3, 3))
    assertTrue(cinderPop.accepted)
    assertEquals(1, cinderPop.run.combat?.resources?.spark)
  }

  @Test
  fun `Muted Hand grants a fourth move and rejects card casts`() {
    val run = GameEngine.startNewRun(HeroClass.ASHEN_MONK, "MUTED-HAND").copy(
      endlessMode = true,
      endlessDepth = 1,
      activeOaths = listOf(OathId.MUTED_HAND),
    )
    val started = GameEngine.execute(run, GameCommand.ChooseNode(GameEngine.availableNodeIds(run).first()))
    assertTrue(started.accepted)
    assertEquals(4, started.run.combat?.tapsRemaining)

    val castPhase = GameEngine.execute(started.run, GameCommand.ProceedToCast)
    assertTrue(castPhase.accepted)
    val card = castPhase.run.combat!!.combatDeck.hand.first()
    val cast = GameEngine.execute(castPhase.run, GameCommand.CastCard(card.uid))
    assertFalse(cast.accepted)
    assertEquals(CommandRejectionReason.OATH_BOUND, cast.rejectionReason)
  }

  @Test
  fun `Sealed Supports grant Spark and Blood Price scales enemy health`() {
    val run = GameEngine.startNewRun(HeroClass.ASHEN_MONK, "SEALED-SUPPORTS").copy(
      endlessMode = true,
      endlessDepth = 1,
      activeOaths = listOf(OathId.SEALED_SUPPORTS),
    )
    val started = GameEngine.execute(run, GameCommand.ChooseNode(GameEngine.availableNodeIds(run).first()))
    assertTrue(started.accepted)
    assertEquals(2, started.run.combat?.resources?.spark)

    val baseHp = CampaignGenerator.scaledEnemyHp(
      nodeIndex = 8,
      act = 3,
      isElite = false,
      isBoss = false,
      dreadLevel = 0,
      isShade = false,
      shadeDeckSize = 0,
      endlessDepth = 2,
    )
    val bloodPriceHp = CampaignGenerator.scaledEnemyHp(
      nodeIndex = 8,
      act = 3,
      isElite = false,
      isBoss = false,
      dreadLevel = 0,
      isShade = false,
      shadeDeckSize = 0,
      endlessDepth = 2,
      bloodPrice = true,
    )
    assertEquals(baseHp * 1.2, bloodPriceHp.toDouble(), 1.0)
  }
  @Test
  fun `active Oaths and pending Altar survive snapshot round trip`() {
    val run = GameEngine.startNewRun(HeroClass.QUARRY_WITCH, "OATH-SNAPSHOT").copy(
      endlessMode = true,
      endlessDepth = 2,
      activeOaths = listOf(OathId.BLOOD_PRICE, OathId.MUTED_HAND),
      oathAltarPending = true,
    )

    val restored = RunSnapshotCodec.decode(RunSnapshotCodec.encode(run))

    assertEquals(run, restored)
    assertEquals(run.activeOaths, restored.activeOaths)
    assertTrue(restored.oathAltarPending)
  }

  @Test
  fun `v4 Endless region entrance migrates to pending Altar without inventing Oaths`() {
    val legacy = GameEngine.startNewRun(HeroClass.ASHEN_MONK, "OATH-V4-MIGRATION").copy(
      endlessMode = true,
      endlessDepth = 1,
    )
    val v4Snapshot = JSONObject(RunSnapshotCodec.encode(legacy)).apply {
      put("schemaVersion", 4)
      remove("activeOaths")
      remove("oathAltarPending")
    }

    val migrated = RunSnapshotCodec.decode(v4Snapshot.toString())

    assertEquals(RunState.CURRENT_SCHEMA_VERSION, migrated.schemaVersion)
    assertTrue(migrated.endlessMode)
    assertTrue(migrated.oathAltarPending)
    assertTrue(migrated.activeOaths.isEmpty())
  }

  @Test(expected = IllegalArgumentException::class)
  fun `snapshot rejects Oaths attached to a non Endless run`() {
    val invalid = GameEngine.startNewRun(HeroClass.THE_UNLIT, "OATH-INVALID-SNAPSHOT")
      .copy(activeOaths = listOf(OathId.CINDER_TILES))

    RunSnapshotCodec.decode(RunSnapshotCodec.encode(invalid))
  }

}
