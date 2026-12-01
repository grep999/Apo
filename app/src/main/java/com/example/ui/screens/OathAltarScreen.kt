package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.OathCatalog
import com.example.engine.OathId
import com.example.engine.RunState
import com.example.ui.components.EmberfallTopBar
import com.example.ui.components.RunResourceBanner
import com.example.ui.theme.GildedBrass
import com.example.ui.theme.MoltenEmber
import com.example.ui.theme.MutedAsh
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SlateStone
import com.example.ui.theme.SmokedBorder
import com.example.ui.theme.WarmParchment

@Composable
fun OathAltarScreen(
  run: RunState,
  onChooseOath: (OathId, OathId?) -> Unit,
) {
  var selectedOath by remember(run.activeOaths, run.endlessDepth) { mutableStateOf<OathId?>(null) }
  val offers = OathCatalog.offersFor(run)
  val mustReplace = run.activeOaths.size >= OathCatalog.MAX_ACTIVE_OATHS

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(ObsidianVoid)
      .windowInsetsPadding(WindowInsets.safeDrawing),
  ) {
    EmberfallTopBar(
      title = "Oath Altar",
      subtitle = "Endless Region ${run.endlessDepth} • Bind your terms",
    )
    RunResourceBanner(run = run, modifier = Modifier.padding(horizontal = 16.dp))
    Text(
      text = if (mustReplace) {
        "Choose a new Oath, then exchange one of your bound vows. Two Oaths may remain active."
      } else {
        "Choose a commitment. It remains active until you exchange it at a later Altar."
      },
      color = MutedAsh,
      style = MaterialTheme.typography.bodyMedium,
      modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
    )

    if (run.activeOaths.isNotEmpty()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text("BOUND OATHS", color = GildedBrass, style = MaterialTheme.typography.labelMedium)
        run.activeOaths.forEach { oath ->
          Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(oath.title, color = WarmParchment, style = MaterialTheme.typography.bodySmall)
            Text("Cost: ${oath.cost}  |  Gain: ${oath.boon}", color = MutedAsh, style = MaterialTheme.typography.labelSmall)
          }
        }
      }
    }

    LazyColumn(
      modifier = Modifier
        .weight(1f)
        .padding(horizontal = 16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      items(offers, key = { it.name }) { oath ->
        Surface(
          onClick = {
            if (mustReplace) selectedOath = oath
            else onChooseOath(oath, null)
          },
          color = SlateStone,
          shape = RoundedCornerShape(14.dp),
          border = BorderStroke(
            width = 1.5.dp,
            color = if (selectedOath == oath) GildedBrass else SmokedBorder,
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("oath_offer_${oath.name.lowercase()}"),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Text(oath.title, color = WarmParchment, style = MaterialTheme.typography.titleMedium)
            Text("COST  •  ${oath.cost}", color = MoltenEmber, style = MaterialTheme.typography.bodyMedium)
            Text("GAIN  •  ${oath.boon}", color = GildedBrass, style = MaterialTheme.typography.bodyMedium)
            if (mustReplace && selectedOath == oath) {
              Text("Selected — choose a bound Oath to exchange below.", color = MutedAsh)
            }
          }
        }
      }

      if (mustReplace && selectedOath != null) {
        item {
          Spacer(Modifier.height(4.dp))
          Text("EXCHANGE WHICH OATH?", color = GildedBrass, style = MaterialTheme.typography.labelMedium)
        }
        items(run.activeOaths, key = { "replace_${it.name}" }) { oldOath ->
          OutlinedButton(
            onClick = { selectedOath?.let { onChooseOath(it, oldOath) } },
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("oath_replace_${oldOath.name.lowercase()}"),
            border = BorderStroke(1.dp, GildedBrass),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = GildedBrass),
          ) {
            Text(
              "Exchange ${oldOath.title}",
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }
    Spacer(Modifier.height(12.dp))
  }
}
