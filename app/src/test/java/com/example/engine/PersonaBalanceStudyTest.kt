package com.example.engine

import org.junit.Assert.assertEquals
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
  fun `configured large persona study runs from an explicit environment request`() {
    val requestedRuns = System.getenv("EMBERFALL_BALANCE_STUDY_RUNS")?.toIntOrNull()
    assumeTrue("Set EMBERFALL_BALANCE_STUDY_RUNS to run the long-form study", requestedRuns != null)

    val report = SimulationRunner.runPersonaStudy(
      totalRuns = requireNotNull(requestedRuns),
      parallelism = 4,
    )
    report.perPersona.values.forEach { summary ->
      printMetrics("overall:${summary.persona.name}", summary.overall)
      summary.perClass.forEach { (heroClass, metrics) ->
        if (metrics.runsAttempted > 0) printMetrics("${summary.persona.name}:${heroClass.name}", metrics)
      }
    }
    assertEquals(requestedRuns, report.runsAttempted)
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
