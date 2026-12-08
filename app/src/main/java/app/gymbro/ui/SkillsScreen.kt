package app.gymbro.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.gymbro.AppData
import app.gymbro.Skill
import app.gymbro.SkillNode
import app.gymbro.Skills
import app.gymbro.Tier
import app.gymbro.formatValue
import app.gymbro.skillComplete
import app.gymbro.skillDone
import app.gymbro.skillStep

fun SkillNode.criteriaText(): String {
    val v = if (timed) formatValue(target, true) else "$target"
    return "$sets × $v" + if (perSide) " /side" else ""
}

@Composable
fun SkillsScreen(data: AppData, listState: LazyListState, onOpen: (String) -> Unit, onToggleFocus: (String) -> Unit) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.statusBarsPadding(),
    ) {
        item {
            ScreenTitle(
                "Skills",
                "Learn step by step. Star up to two focus skills: they show up in your workouts.",
                Modifier.padding(top = 16.dp),
            )
        }
        Tier.entries.forEach { tier ->
            item(key = "tier-$tier") { SectionHeader(tier.label) }
            Skills.filter { it.tier == tier }.forEach { s ->
                item(key = s.id) { SkillCard(data, s, onClick = { onOpen(s.id) }, onStar = { onToggleFocus(s.id) }) }
            }
        }
        item {
            Text(
                "Not possible with a doorway bar and no foot anchor, so not listed: muscle-ups, dragon flag, Nordic curl, human flag.",
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp),
            )
        }
    }
}

@Composable
private fun SkillCard(data: AppData, s: Skill, onClick: () -> Unit, onStar: () -> Unit) {
    val done = data.skillDone(s.id)
    val complete = data.skillComplete(s.id)
    val focused = s.id in data.focusSkills
    SoftCard(onClick = onClick) {
        Column(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 16.dp, end = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconTile(SkillIcon, tierColor(s.tier))
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(s.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (complete) "All ${s.nodes.size} steps done 🏆" else "Next: ${s.nodes[data.skillStep(s.id)].name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSoft,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(onClick = onStar) {
                    Icon(
                        if (focused) Icons.Filled.Star else Icons.Outlined.StarOutline,
                        if (focused) "Remove from focus" else "Make focus skill",
                        tint = if (focused) Color(0xFFFFB020) else InkSoft,
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 10.dp)) {
                ProgressBar(done.toFloat() / s.nodes.size, tierColor(s.tier), Modifier.weight(1f))
                Spacer(Modifier.width(10.dp))
                Text("$done/${s.nodes.size}", style = MaterialTheme.typography.labelMedium, color = InkSoft)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SkillDetailScreen(
    data: AppData,
    s: Skill,
    onBack: () -> Unit,
    onToggleFocus: () -> Unit,
    onPractice: () -> Unit,
    onTest: () -> Unit,
    onSetDone: (Int) -> Unit,
) {
    val done = data.skillDone(s.id)
    val complete = data.skillComplete(s.id)
    val focused = s.id in data.focusSkills
    var levelAt by remember { mutableStateOf<Int?>(null) }
    val dates = data.unlocks.filter { it.skillId == s.id }.associate { it.node to it.date }

    Box(Modifier.fillMaxSize().background(Cream)) {
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
            modifier = Modifier.statusBarsPadding(),
        ) {
            item {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.padding(start = 0.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onToggleFocus) {
                        Icon(if (focused) Icons.Filled.Star else Icons.Outlined.StarOutline, null, tint = if (focused) Color(0xFFFFB020) else InkSoft)
                        Spacer(Modifier.width(6.dp))
                        Text(if (focused) "Focus skill" else "Make focus skill", color = Ink)
                    }
                }
            }
            item {
                Column(Modifier.padding(horizontal = 4.dp)) {
                    Text(s.name, style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        InfoChip(s.tier.label, tierColor(s.tier))
                        InfoChip("$done of ${s.nodes.size} steps", InkSoft)
                        s.gear.forEach { InfoChip(it.label, Sky) }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(s.summary, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("Before you start: ${s.prerequisites}", style = MaterialTheme.typography.bodySmall, color = InkSoft)
                    Spacer(Modifier.height(16.dp))
                    if (!complete) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            FlameButton("Practice", onPractice, Modifier.weight(1f), icon = Icons.Filled.PlayArrow, color = Lavender)
                            FlameButton("Log a test", onTest, Modifier.weight(1f), icon = Icons.Filled.Check)
                        }
                        Spacer(Modifier.height(20.dp))
                    }
                }
            }
            itemsIndexed(s.nodes) { i, node ->
                NodeRow(
                    index = i,
                    node = node,
                    state = when {
                        i < done -> NodeState.DONE
                        i == done -> NodeState.CURRENT
                        else -> NodeState.LOCKED
                    },
                    date = dates[i],
                    isLast = i == s.nodes.lastIndex,
                    color = tierColor(s.tier),
                    onClick = { levelAt = i },
                )
            }
            item {
                Text(
                    "Tap a step to set your level there, if you can already do the steps before it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSoft,
                    modifier = Modifier.padding(top = 12.dp, start = 4.dp),
                )
            }
        }
    }

    levelAt?.let { i ->
        AlertDialog(
            onDismissRequest = { levelAt = null },
            title = { Text("Start from step ${i + 1}?") },
            text = { Text("Steps 1–$i will be marked as done and \"${s.nodes[i].name}\" becomes your current step.") },
            confirmButton = { TextButton(onClick = { onSetDone(i); levelAt = null }) { Text("Set level") } },
            dismissButton = { TextButton(onClick = { levelAt = null }) { Text("Cancel") } },
        )
    }
}

private enum class NodeState { DONE, CURRENT, LOCKED }

@Composable
private fun NodeRow(index: Int, node: SkillNode, state: NodeState, date: String?, isLast: Boolean, color: Color, onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 72.dp).clickable(onClick = onClick)) {
        Column(Modifier.width(40.dp).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
            val dotColor = when (state) {
                NodeState.DONE -> color
                NodeState.CURRENT -> Flame
                NodeState.LOCKED -> Line
            }
            Box(Modifier.size(32.dp).clip(CircleShape).background(dotColor), contentAlignment = Alignment.Center) {
                when (state) {
                    NodeState.DONE -> Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(18.dp))
                    NodeState.CURRENT -> Text("${index + 1}", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    NodeState.LOCKED -> Icon(Icons.Filled.Lock, null, tint = InkSoft, modifier = Modifier.size(16.dp))
                }
            }
            if (!isLast) Box(Modifier.width(3.dp).height(48.dp).background(if (state == NodeState.DONE) color else Line))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f).padding(top = 4.dp, bottom = 12.dp)) {
            Text(
                node.name,
                style = MaterialTheme.typography.titleSmall,
                color = if (state == NodeState.LOCKED) InkSoft else Ink,
            )
            Text(
                "Goal: ${node.criteriaText()}" + (date?.let { "  ·  done $it" } ?: ""),
                style = MaterialTheme.typography.bodySmall,
                color = InkSoft,
            )
            if (state == NodeState.CURRENT && node.cue.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(node.cue, style = MaterialTheme.typography.bodySmall, color = Ink)
            }
        }
    }
}

/** Enter your sets for the current step. Unlocks the step if all sets reach the goal. */
@Composable
fun SkillTestDialog(s: Skill, step: Int, onSave: (List<Int>) -> Unit, onDismiss: () -> Unit) {
    val node = s.nodes[step]
    val values = remember { mutableStateListOf<String>().apply { repeat(node.sets) { add("") } } }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Test: ${node.name}") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Goal: ${node.criteriaText()}. Enter what you did " + (if (node.timed) "in seconds" else "in reps") +
                        (if (node.perSide) " (your weaker side)" else "") + ". Only count clean sets.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Spacer(Modifier.height(12.dp))
                values.forEachIndexed { i, v ->
                    OutlinedTextField(
                        value = v,
                        onValueChange = { new -> values[i] = new.filter { it.isDigit() }.take(4) },
                        label = { Text("Set ${i + 1}") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(values.map { it.toIntOrNull() ?: 0 }) },
                enabled = values.any { (it.toIntOrNull() ?: 0) > 0 },
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
