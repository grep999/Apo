package com.example.engine

enum class OathId(
  val title: String,
  val cost: String,
  val boon: String,
) {
  CINDER_TILES(
    title = "Cinder in the Wheel",
    cost = "Cinder tiles join the board and break Spectrum streaks.",
    boon = "Matching Cinder grants 1 Spark.",
  ),
  MUTED_HAND(
    title = "The Muted Hand",
    cost = "Card casts are sealed.",
    boon = "Gain 1 additional Weave move each turn.",
  ),
  SEALED_SUPPORTS(
    title = "Sealed Supports",
    cost = "Socketed Supports go dormant; no new Supports are offered.",
    boon = "Begin each combat with 2 Spark.",
  ),
  BLOOD_PRICE(
    title = "The Blood Price",
    cost = "Enemies gain 20% HP.",
    boon = "Gain 30% more Cinders and 20% more Sadhana XP from combat.",
  ),
}

object OathCatalog {
  const val MAX_ACTIVE_OATHS = 2
  const val OFFER_COUNT = 3

  fun offersFor(run: RunState): List<OathId> {
    val unbound = OathId.entries.filterNot { it in run.activeOaths }
    if (unbound.size <= OFFER_COUNT) return unbound
    val offset = (run.endlessDepth - 1).coerceAtLeast(0) % unbound.size
    return List(OFFER_COUNT) { index -> unbound[(offset + index) % unbound.size] }
  }
}
