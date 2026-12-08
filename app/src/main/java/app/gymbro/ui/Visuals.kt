package app.gymbro.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material.icons.filled.SportsMartialArts
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.gymbro.Goal
import app.gymbro.Pattern
import app.gymbro.Tier

fun patternColor(p: Pattern): Color = when (p) {
    Pattern.PUSH -> Flame
    Pattern.OVERHEAD -> Color(0xFFFB923C)
    Pattern.PULL -> Teal
    Pattern.ROW -> Sky
    Pattern.CORE -> Color(0xFFFFC233)
    Pattern.LEGS -> Color(0xFF6BCB77)
    Pattern.CARDIO -> Color(0xFFF472B6)
    Pattern.MOBILITY -> Color(0xFF94A3B8)
    Pattern.SKILL -> Lavender
}

fun patternIcon(p: Pattern): ImageVector = when (p) {
    Pattern.PUSH -> Icons.Filled.FitnessCenter
    Pattern.OVERHEAD -> Icons.Filled.ArrowUpward
    Pattern.PULL -> Icons.Filled.AccessibilityNew
    Pattern.ROW -> Icons.Filled.SwapVert
    Pattern.CORE -> Icons.Filled.Accessibility
    Pattern.LEGS -> Icons.Filled.DirectionsRun
    Pattern.CARDIO -> Icons.Filled.LocalFireDepartment
    Pattern.MOBILITY -> Icons.Filled.SelfImprovement
    Pattern.SKILL -> Icons.Filled.SportsGymnastics
}

fun tierColor(t: Tier): Color = when (t) {
    Tier.FOUNDATION -> Teal
    Tier.INTERMEDIATE -> Color(0xFFFFB020)
    Tier.ADVANCED -> Flame
}

fun goalColor(g: Goal): Color = when (g) {
    Goal.FOUNDATION -> Teal
    Goal.STRENGTH -> Flame
    Goal.MUSCLE -> Color(0xFFFB923C)
    Goal.SKILLS -> Lavender
    Goal.CONDITIONING -> Color(0xFFF472B6)
    Goal.ENDURANCE -> Sky
    Goal.MOBILITY -> Color(0xFF94A3B8)
}

fun goalIcon(g: Goal): ImageVector = when (g) {
    Goal.FOUNDATION -> Icons.Filled.Star
    Goal.STRENGTH -> Icons.Filled.FitnessCenter
    Goal.MUSCLE -> Icons.Filled.TrendingUp
    Goal.SKILLS -> Icons.Filled.SportsGymnastics
    Goal.CONDITIONING -> Icons.Filled.LocalFireDepartment
    Goal.ENDURANCE -> Icons.Filled.Timer
    Goal.MOBILITY -> Icons.Filled.SelfImprovement
}

val SkillIcon: ImageVector = Icons.Filled.SportsMartialArts

/** Rounded progress bar that animates to [fraction]. */
@Composable
fun ProgressBar(fraction: Float, color: Color, modifier: Modifier = Modifier, height: Dp = 8.dp, track: Color = Line) {
    val f by animateFloatAsState(fraction.coerceIn(0f, 1f), tween(600), label = "bar")
    Box(modifier.fillMaxWidth().height(height).clip(CircleShape).background(track)) {
        if (f > 0f) Box(Modifier.fillMaxWidth(f).fillMaxHeight().clip(CircleShape).background(color))
    }
}

/** Big − value + stepper for logging reps or seconds. */
@Composable
fun Stepper(
    value: Int,
    onChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    step: Int = 1,
    label: String? = null,
    format: (Int) -> String = { it.toString() },
) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        RoundIconButton(Icons.Filled.Remove, "Less") { onChange((value - step).coerceAtLeast(0)) }
        androidx.compose.foundation.layout.Column(
            Modifier.widthIn(min = 96.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(format(value), style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            if (label != null) Text(label, style = MaterialTheme.typography.labelMedium, color = InkSoft)
        }
        RoundIconButton(Icons.Filled.Add, "More") { onChange(value + step) }
    }
}

@Composable
fun RoundIconButton(icon: ImageVector, description: String, size: Dp = 52.dp, color: Color = Color.White, onClick: () -> Unit) {
    Box(
        Modifier.size(size).clip(RoundedCornerShape(18.dp)).background(color).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, description, tint = contentOn(color))
    }
}
