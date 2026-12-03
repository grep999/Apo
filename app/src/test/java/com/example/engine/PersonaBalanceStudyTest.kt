package com.example.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Test

class PersonaBalanceStudyTest {

  @Test
  fun `persona study stratifies runs and reports progression`() {
    val report = SimulationRunner.runPersonaStudy(totalRuns = 5, parallelism = 1)

    assertEquals(5, report.runsAttempted)
    assertEquals(5, report.perPersona.size)
    report.perPersona.values.forEach { summary ->
      assertEquals(1, summary.overall.runsAttempted)
      assertEquals(
        summary.overall.runsAttempted,
        summary.perClass.values.sumOf { it.runsAttempted },
      )
      assertEquals(
        summary.overall.runsAttempted,
        summary.overall.runsCompleted + summary.overall.incompleteRuns,
      )
    }
  }

  @Test
  fun `configured persona study covers standard and maximum Dread across all classes`() {
    val requestedRuns = System.getenv("EMBERFALL_BALANCE_STUDY_RUNS")?.toIntOrNull()
    assumeTrue("Set EMBERFALL_BALANCE_STUDY_RUNS to run the long-form study", requestedRuns != null)
    val dreadLevels = System.getenv("EMBERFALL_BALANCE_STUDY_DREAD_LEVELS")
      ?.split(',')
      ?.mapNotNull { it.trim().toIntOrNull() }
      ?.distinct()
      ?: listOf(0)
    require(dreadLevels.isNotEmpty()) { "At least one Dread level must be configured." }

    for (dreadLevel in dreadLevels) {
      val report = SimulationRunner.runPersonaStudy(
        totalRuns = requireNotNull(requestedRuns),
        dreadLevel = dreadLevel,
        parallelism = 4,
      )
      assertEquals(requestedRuns, report.runsAttempted)
      assertEquals(dreadLevel, report.dreadLevel)
      report.perPersona.values.forEach { summary ->
        assertEquals(
          summary.overall.runsAttempted,
          summary.overall.runsCompleted + summary.overall.incompleteRuns,
        )
        assertEquals("Incomplete runs for ${summary.persona} at Dread $dreadLevel", 0, summary.overall.incompleteRuns)
        assertEquals("Turn-cap hits for ${summary.persona} at Dread $dreadLevel", 0, summary.overall.turnCapHits)
        assertEquals("Node-cap hits for ${summary.persona} at Dread $dreadLevel", 0, summary.overall.nodeCapHits)
        assertEquals(
          summary.overall.runsAttempted,
          summary.perClass.values.sumOf { it.runsAttempted },
        )
        summary.perClass.forEach { (heroClass, metrics) ->
          assertEquals(
            "Class run accounting for ${summary.persona}/$heroClass at Dread $dreadLevel",
            metrics.runsAttempted,
            metrics.runsCompleted + metrics.incompleteRuns,
          )
          assertEquals("Incomplete class runs for ${summary.persona}/$heroClass at Dread $dreadLevel", 0, metrics.incompleteRuns)
          printMetrics("dread$dreadLevel:${summary.persona.name}:${heroClass.name}", metrics)
        }
        printMetrics("dread$dreadLevel:overall:${summary.persona.name}", summary.overall)
      }
    }
  }

  private fun printMetrics(label: String, metrics: BalanceMetrics) {
    System.err.println(
      "BALANCE_STUDY,$label,${metrics.runsAttempted},${metrics.runsCompleted}," +
        "${metrics.incompleteRuns},${metrics.wins},${metrics.hpDefeats}," +
        "${metrics.zeroFlaskCollapses},${metrics.avgTurnsPerRun},${metrics.avgActReached}," +
        "${metrics.avgFinalLevel},${metrics.avgPassiveNodesUnlocked},${metrics.avgSupportLinks}," +
        "${metrics.avgArtifacts},${metrics.avgEnemiesSlain},${metrics.avgWallOverflows}," +
        "${metrics.avgFinalHpPercent}",
    )
  }
}
