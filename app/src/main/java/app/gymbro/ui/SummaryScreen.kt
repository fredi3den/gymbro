package app.gymbro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.gymbro.Promotion
import app.gymbro.Summary
import app.gymbro.chain
import app.gymbro.durationMin
import app.gymbro.exercise
import app.gymbro.skill
import app.gymbro.totalSets

@Composable
fun SummaryScreen(summary: Summary, onAccept: (Promotion) -> Unit, onDecline: (Promotion) -> Unit, onDone: () -> Unit) {
    val s = summary.session
    val reps = s.entries.filter { !it.timed }.sumOf { e -> e.sets.sumOf { it.value } }
    val holds = s.entries.filter { it.timed }.sumOf { e -> e.sets.sumOf { it.value } }
    Box(Modifier.fillMaxSize().background(Cream)) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp).navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(24.dp))
            Text("💪", style = MaterialTheme.typography.displayMedium)
            Text("Workout done!", style = MaterialTheme.typography.headlineMedium)
            Text(s.title, style = MaterialTheme.typography.bodyMedium, color = InkSoft)
            Spacer(Modifier.height(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniStat("${s.durationMin()}", "minutes", Modifier.weight(1f))
                MiniStat("${s.totalSets()}", "sets", Modifier.weight(1f))
                MiniStat(if (reps > 0) "$reps" else formatClock(holds), if (reps > 0) "reps" else "hold time", Modifier.weight(1f))
            }

            summary.unlocks.forEach { u ->
                val sk = skill(u.skillId) ?: return@forEach
                Spacer(Modifier.height(14.dp))
                SoftCard(color = Lavender, modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconTile(Icons.Filled.EmojiEvents, Sunny)
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text("Skill step unlocked!", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                            Text("${sk.name}: ${sk.nodes[u.node].name}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            val next = sk.nodes.getOrNull(u.node + 1)
                            Text(
                                if (next != null) "Next up: ${next.name}" else "You finished this skill tree! 🏆",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f),
                            )
                        }
                    }
                }
            }

            summary.promotions.forEach { p ->
                val c = chain(p.chainId) ?: return@forEach
                val from = exercise(c.steps[p.from])
                val to = exercise(c.steps[p.to])
                Spacer(Modifier.height(14.dp))
                SoftCard(modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconTile(Icons.Filled.ArrowUpward, Flame)
                            Spacer(Modifier.width(14.dp))
                            Column {
                                Text("Ready for the next step · ${c.name}", style = MaterialTheme.typography.labelMedium, color = InkSoft)
                                Text(to?.name ?: "", style = MaterialTheme.typography.titleMedium)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "You hit the top of the range on ${from?.name ?: "this exercise"} two workouts in a row. Move up?",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSoft,
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = { onDecline(p) }) { Text("Not yet", color = InkSoft) }
                            TextButton(onClick = { onAccept(p) }) { Text("Level up", color = Flame) }
                        }
                    }
                }
            }

            Spacer(Modifier.height(28.dp))
            FlameButton("Done", onDone, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun MiniStat(value: String, label: String, modifier: Modifier) {
    SoftCard(modifier = modifier) {
        Column(Modifier.fillMaxWidth().padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Text(label, style = MaterialTheme.typography.labelMedium, color = InkSoft)
        }
    }
}
