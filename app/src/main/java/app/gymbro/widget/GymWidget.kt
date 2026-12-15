package app.gymbro.widget

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.Button
import androidx.glance.ButtonDefaults
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.action.ActionParameters
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.LinearProgressIndicator
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.getAppWidgetState
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.appwidget.updateAll
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.ColumnScope
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import app.gymbro.AppData
import app.gymbro.Entry
import app.gymbro.MainActivity
import app.gymbro.Session
import app.gymbro.SetLog
import app.gymbro.Store
import app.gymbro.currentEntry
import app.gymbro.formatValue
import app.gymbro.nextTemplate
import app.gymbro.suggestedValue
import app.gymbro.targetText
import app.gymbro.trainedDaysThisWeek
import app.gymbro.weekStreak
import java.time.LocalDate

private val Cream = Color(0xFFF7F5F0)
private val Flame = Color(0xFFFF6B35)
private val Teal = Color(0xFF2EC4B6)
private val Ink = Color(0xFF22252B)
private val InkSoft = Color(0xFF868A93)
private val Line = Color(0xFFE6E2DA)

private fun c(color: Color) = ColorProvider(color)

/** Per-widget "−/+" adjustment of the next set's value, tied to one set so it resets when you move on. */
private val AdjustKey = intPreferencesKey("adjust")
private val AdjustForKey = stringPreferencesKey("adjust_for")
private val DeltaKey = ActionParameters.Key<Int>("delta")

private fun setTag(e: Entry) = "${e.id}:${e.sets.size}"

private fun valueToLog(data: AppData, s: Session, e: Entry, prefs: Preferences): Int {
    val adjust = if (prefs[AdjustForKey] == setTag(e)) prefs[AdjustKey] ?: 0 else 0
    return (data.suggestedValue(s, e) + adjust).coerceAtLeast(0)
}

/** Home screen widget: follow and log your workout, or see what's up next and your week. */
class GymWidget : GlanceAppWidget() {
    override val stateDefinition = PreferencesGlanceStateDefinition

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val store = Store.get(context)
        provideContent {
            val data by store.state.collectAsState()
            val prefs = currentState<Preferences>()
            Content(context, data, prefs)
        }
    }

    companion object {
        suspend fun refresh(context: Context) = GymWidget().updateAll(context)

        const val ACTION_OPEN_WORKOUT = "app.gymbro.OPEN_WORKOUT"
        const val ACTION_START_NEXT = "app.gymbro.START_NEXT"
    }
}

class GymWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = GymWidget()
}

private fun openIntent(context: Context, action: String?) = Intent(context, MainActivity::class.java).apply {
    if (action != null) this.action = action
    addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP)
}

@Composable
private fun Content(context: Context, data: AppData, prefs: Preferences) {
    val active = data.active
    Column(
        GlanceModifier.fillMaxSize().cornerRadius(24.dp).background(c(Cream)).padding(14.dp)
            .clickable(actionStartActivity(openIntent(context, if (active != null) GymWidget.ACTION_OPEN_WORKOUT else null))),
    ) {
        if (active != null) ActiveContent(context, data, active, prefs) else IdleContent(context, data)
    }
}

@Composable
private fun ColumnScope.ActiveContent(context: Context, data: AppData, s: Session, prefs: Preferences) {
    val target = s.entries.sumOf { maxOf(it.targetSets, it.sets.size) }.coerceAtLeast(1)
    val done = s.entries.sumOf { minOf(it.sets.size, maxOf(it.targetSets, it.sets.size)) }
    val e = s.currentEntry()
    Text(
        "WORKOUT · ${s.title.uppercase()}",
        style = TextStyle(color = c(Flame), fontSize = 11.sp, fontWeight = FontWeight.Bold),
        maxLines = 1,
    )
    Spacer(GlanceModifier.height(4.dp))
    if (e == null) {
        Text("All sets done 💪", style = TextStyle(color = c(Ink), fontSize = 18.sp, fontWeight = FontWeight.Bold))
        Text("$done sets logged. Finish in the app.", style = TextStyle(color = c(InkSoft), fontSize = 12.sp))
        Spacer(GlanceModifier.defaultWeight())
        Button(
            "Open workout",
            actionStartActivity(openIntent(context, GymWidget.ACTION_OPEN_WORKOUT)),
            colors = ButtonDefaults.buttonColors(c(Ink), c(Color.White)),
            modifier = GlanceModifier.fillMaxWidth(),
        )
        return
    }
    Text(e.name, style = TextStyle(color = c(Ink), fontSize = 16.sp, fontWeight = FontWeight.Bold), maxLines = 1)
    Text(
        "Set ${e.sets.size + 1} of ${e.targetSets} · ${e.targetText()}",
        style = TextStyle(color = c(InkSoft), fontSize = 12.sp),
        maxLines = 1,
    )
    Spacer(GlanceModifier.height(6.dp))
    LinearProgressIndicator(
        progress = done.toFloat() / target,
        modifier = GlanceModifier.fillMaxWidth().height(6.dp),
        color = c(Flame),
        backgroundColor = c(Line),
    )
    Spacer(GlanceModifier.defaultWeight())
    val value = valueToLog(data, s, e, prefs)
    val step = if (e.timed) 5 else 1
    Row(GlanceModifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Button(
            "−",
            actionRunCallback<AdjustAction>(actionParametersOf(DeltaKey to -step)),
            colors = ButtonDefaults.buttonColors(c(Line), c(Ink)),
            modifier = GlanceModifier.size(44.dp),
        )
        Spacer(GlanceModifier.width(6.dp))
        Button(
            "Log ${formatValue(value, e.timed)}" + if (e.perSide) " /side" else "",
            actionRunCallback<LogSetAction>(),
            colors = ButtonDefaults.buttonColors(c(Flame), c(Color.White)),
            modifier = GlanceModifier.defaultWeight().height(44.dp),
        )
        Spacer(GlanceModifier.width(6.dp))
        Button(
            "+",
            actionRunCallback<AdjustAction>(actionParametersOf(DeltaKey to step)),
            colors = ButtonDefaults.buttonColors(c(Line), c(Ink)),
            modifier = GlanceModifier.size(44.dp),
        )
    }
}

@Composable
private fun ColumnScope.IdleContent(context: Context, data: AppData) {
    val today = LocalDate.now()
    val next = data.nextTemplate()
    val days = data.trainedDaysThisWeek(today)
    Text("GYMBRO", style = TextStyle(color = c(Flame), fontSize = 11.sp, fontWeight = FontWeight.Bold))
    Spacer(GlanceModifier.height(2.dp))
    Text(
        next?.let { "Up next: ${it.name}" } ?: "No workouts yet",
        style = TextStyle(color = c(Ink), fontSize = 16.sp, fontWeight = FontWeight.Bold),
        maxLines = 1,
    )
    Text(
        "${days.size} this week · ${data.weekStreak(today)} week streak",
        style = TextStyle(color = c(InkSoft), fontSize = 12.sp),
        maxLines = 1,
    )
    Spacer(GlanceModifier.height(8.dp))
    Row(GlanceModifier.fillMaxWidth()) {
        listOf("M", "T", "W", "T", "F", "S", "S").forEachIndexed { i, label ->
            val day = i + 1
            val trained = day in days
            val isToday = day == today.dayOfWeek.value
            Box(
                GlanceModifier.defaultWeight().height(26.dp).padding(horizontal = 2.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    GlanceModifier.fillMaxSize().cornerRadius(8.dp)
                        .background(c(if (trained) Teal else if (isToday) Line else Color(0xFFEEEBE5))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        label,
                        style = TextStyle(
                            color = c(if (trained) Color.White else if (isToday) Ink else InkSoft),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                }
            }
        }
    }
    Spacer(GlanceModifier.defaultWeight())
    Button(
        if (next != null) "Start ${next.name}" else "Create a workout",
        actionStartActivity(openIntent(context, if (next != null && next.items.isNotEmpty()) GymWidget.ACTION_START_NEXT else null)),
        colors = ButtonDefaults.buttonColors(c(Flame), c(Color.White)),
        modifier = GlanceModifier.fillMaxWidth(),
        maxLines = 1,
    )
}

/** "−" / "+" on the widget: changes the number the Log button will save. */
class AdjustAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val delta = parameters[DeltaKey] ?: return
        val data = Store.get(context).state.value
        val s = data.active ?: return
        val e = s.currentEntry() ?: return
        val base = data.suggestedValue(s, e)
        updateAppWidgetState(context, glanceId) { prefs ->
            val current = if (prefs[AdjustForKey] == setTag(e)) prefs[AdjustKey] ?: 0 else 0
            prefs[AdjustKey] = (current + delta).coerceAtLeast(-base)
            prefs[AdjustForKey] = setTag(e)
        }
        GymWidget().update(context, glanceId)
    }
}

/** "Log" on the widget: saves the set to the current exercise, exactly as if you'd logged it in the app. */
class LogSetAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        val store = Store.get(context)
        val prefs = getAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId)
        store.update { d ->
            val s = d.active ?: return@update d
            val e = s.currentEntry() ?: return@update d
            val value = valueToLog(d, s, e, prefs)
            val logged = e.copy(sets = e.sets + SetLog(value, System.currentTimeMillis()))
            d.copy(active = s.copy(entries = s.entries.map { if (it.id == e.id) logged else it }))
        }
        updateAppWidgetState(context, glanceId) { it.remove(AdjustKey); it.remove(AdjustForKey) }
        GymWidget().update(context, glanceId)
    }
}
