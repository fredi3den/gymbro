package app.gymbro

import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.WeekFields
import java.util.Locale

/** One logged set: reps, or seconds for holds. Per-side exercises log the number for each side. */
@Serializable
data class SetLog(val value: Int, val at: Long = 0)

/** One exercise inside a workout, with its target and the sets done. */
@Serializable
data class Entry(
    val id: String,
    val exerciseId: String,
    val name: String,
    val timed: Boolean = false,
    val perSide: Boolean = false,
    val chainId: String? = null,
    val skillId: String? = null,
    val skillNode: Int? = null,
    val targetSets: Int = 3,
    val lo: Int = 8,
    val hi: Int = 12,
    val rest: Int = 90,
    val sets: List<SetLog> = emptyList(),
)

@Serializable
data class Session(
    val id: String,
    val startedAt: Long,
    val endedAt: Long? = null,
    val programId: String? = null,
    val title: String = "Workout",
    val note: String = "",
    val entries: List<Entry> = emptyList(),
)

@Serializable
data class SkillUnlock(val skillId: String, val node: Int, val date: String)

@Serializable
data class AppData(
    val version: Int = 1,
    /** Current step index on each progression chain. */
    val levels: Map<String, Int> = emptyMap(),
    /** Number of steps achieved per skill; the current step is this index. */
    val skillLevels: Map<String, Int> = emptyMap(),
    val unlocks: List<SkillUnlock> = emptyList(),
    val focusSkills: List<String> = listOf("lsit", "handstand"),
    val programId: String? = null,
    val programDay: Int = 0,
    val sessions: List<Session> = emptyList(),
    val active: Session? = null,
    val placed: Boolean = false,
    val sound: Boolean = true,
)

// ---------------------------------------------------------------- levels

fun AppData.levelOf(chainId: String): Int {
    val c = chain(chainId) ?: return 0
    return (levels[chainId] ?: 0).coerceIn(0, c.steps.lastIndex)
}

fun AppData.currentExercise(chainId: String): Exercise? =
    chain(chainId)?.let { exercise(it.steps[levelOf(chainId)]) }

/** Current step index of a skill (equal to the number of steps achieved, capped at the last). */
fun AppData.skillStep(skillId: String): Int {
    val s = skill(skillId) ?: return 0
    return (skillLevels[skillId] ?: 0).coerceIn(0, s.nodes.lastIndex)
}

fun AppData.skillDone(skillId: String): Int = (skillLevels[skillId] ?: 0).coerceAtLeast(0)

fun AppData.skillComplete(skillId: String): Boolean = skill(skillId)?.let { skillDone(skillId) >= it.nodes.size } ?: false

// ---------------------------------------------------------------- building workouts

fun AppData.entryFor(slot: Slot, id: String): Entry? {
    slot.focus?.let { idx ->
        val skillId = focusSkills.getOrNull(idx) ?: return null
        val s = skill(skillId) ?: return null
        val step = skillStep(skillId)
        return skillEntry(s, step, id, slot.rest)
    }
    val exId = slot.exercise ?: slot.chain?.let { currentExercise(it)?.id } ?: return null
    val ex = exercise(exId) ?: return null
    val range = if (ex.timed) slot.secs else slot.reps
    return Entry(
        id = id,
        exerciseId = ex.id,
        name = ex.name,
        timed = ex.timed,
        perSide = ex.perSide,
        chainId = slot.chain,
        targetSets = slot.sets,
        lo = range.first,
        hi = range.last,
        rest = slot.rest,
    )
}

fun skillEntry(s: Skill, step: Int, id: String, rest: Int = 90): Entry {
    val node = s.nodes[step]
    return Entry(
        id = id,
        exerciseId = s.exerciseIdAt(step),
        name = node.name,
        timed = node.timed,
        perSide = node.perSide,
        skillId = s.id,
        skillNode = step,
        targetSets = node.sets,
        lo = node.target,
        hi = node.target,
        rest = rest,
    )
}

/** A free exercise added by hand: 3 sets with a sensible default target. */
fun freeEntry(ex: Exercise, id: String, chainId: String? = null): Entry = Entry(
    id = id,
    exerciseId = ex.id,
    name = ex.name,
    timed = ex.timed,
    perSide = ex.perSide,
    chainId = chainId,
    targetSets = 3,
    lo = if (ex.timed) 20 else 8,
    hi = if (ex.timed) 30 else 12,
    rest = 90,
)

fun AppData.buildSession(day: Day, programId: String?, now: Long, newId: () -> String): Session = Session(
    id = newId(),
    startedAt = now,
    programId = programId,
    title = day.name,
    note = day.note,
    entries = day.slots.mapNotNull { entryFor(it, newId()) },
)

/** The next day of the active program, if there is one. */
fun AppData.nextDay(): Day? {
    val p = program(programId) ?: return null
    return p.days[programDay.mod(p.days.size)]
}

/** Moves an entry one step easier (-1) or harder (+1) along its chain. Doesn't change your level. */
fun Entry.shifted(delta: Int): Entry? {
    val c = chainId?.let { chain(it) } ?: chainsOf(exerciseId).firstOrNull() ?: return null
    val i = c.steps.indexOf(exerciseId)
    val j = i + delta
    if (i < 0 || j !in c.steps.indices) return null
    val ex = exercise(c.steps[j]) ?: return null
    val (lo2, hi2) = if (ex.timed == timed) lo to hi else if (ex.timed) 20 to 30 else 5 to 8
    return copy(exerciseId = ex.id, name = ex.name, timed = ex.timed, perSide = ex.perSide, chainId = c.id, lo = lo2, hi = hi2, sets = emptyList())
}

// ---------------------------------------------------------------- progression

/** All target sets reached the top of the range. */
fun Entry.hitTop(): Boolean = hi > 0 && sets.count { it.value >= hi } >= targetSets

/** For a skill step: enough sets at or above the target. */
fun Entry.passedSkill(): Boolean = skillId != null && lo > 0 && sets.count { it.value >= lo } >= targetSets

data class Promotion(val chainId: String, val from: Int, val to: Int)

/** Sessions needed in a row at the top of the range before suggesting the next step. */
const val SESSIONS_TO_PROGRESS = 2

/**
 * Chains you're ready to move up on after [session]: you did your current step and hit the top
 * of the range for all sets in this session and the previous one(s) with the same exercise.
 */
fun AppData.promotions(session: Session): List<Promotion> {
    val result = mutableListOf<Promotion>()
    for (entry in session.entries) {
        val chainId = entry.chainId ?: continue
        val c = chain(chainId) ?: continue
        val level = levelOf(chainId)
        if (c.steps[level] != entry.exerciseId || level == c.steps.lastIndex) continue
        if (result.any { it.chainId == chainId }) continue
        val history = listOf(entry) + previousEntries(entry.exerciseId, session.id).take(SESSIONS_TO_PROGRESS - 1)
        if (history.size >= SESSIONS_TO_PROGRESS && history.all { it.hitTop() }) {
            result += Promotion(chainId, level, level + 1)
        }
    }
    return result
}

/** How many of the last sessions (up to [SESSIONS_TO_PROGRESS]) hit the top of the range, including [entry]. */
fun AppData.streakAtTop(entry: Entry, sessionId: String): Int {
    var n = 0
    for (e in listOf(entry) + previousEntries(entry.exerciseId, sessionId).take(SESSIONS_TO_PROGRESS - 1)) {
        if (e.hitTop()) n++ else break
    }
    return n
}

data class Unlock(val skillId: String, val node: Int)

/** Skill steps passed in [session] (only the current step of each skill counts). */
fun AppData.skillPasses(session: Session): List<Unlock> = session.entries
    .filter { it.skillId != null && it.skillNode == skillStep(it.skillId) && !skillComplete(it.skillId) && it.passedSkill() }
    .map { Unlock(it.skillId!!, it.skillNode!!) }
    .distinctBy { it.skillId }

fun AppData.withUnlock(u: Unlock, today: LocalDate): AppData {
    if (skillDone(u.skillId) != u.node) return this
    return copy(
        skillLevels = skillLevels + (u.skillId to u.node + 1),
        unlocks = unlocks + SkillUnlock(u.skillId, u.node, today.toString()),
    )
}

// ---------------------------------------------------------------- history

/** Entries of this exercise in finished sessions, newest first, excluding [excludeSessionId]. */
fun AppData.previousEntries(exerciseId: String, excludeSessionId: String? = null): List<Entry> = sessions
    .asSequence()
    .filter { it.id != excludeSessionId }
    .sortedByDescending { it.startedAt }
    .mapNotNull { s -> s.entries.firstOrNull { it.exerciseId == exerciseId && it.sets.isNotEmpty() } }
    .toList()

/** Best single set ever for this exercise. */
fun AppData.best(exerciseId: String): Int? = sessions
    .flatMap { s -> s.entries.filter { it.exerciseId == exerciseId }.flatMap { it.sets } }
    .maxOfOrNull { it.value }

data class PersonalBest(val exercise: Exercise, val value: Int, val date: LocalDate)

/** Best set per exercise, newest records first. */
fun AppData.personalBests(zone: ZoneId = ZoneId.systemDefault()): List<PersonalBest> {
    val best = mutableMapOf<String, Pair<Int, Long>>()
    for (s in sessions) for (e in s.entries) for (set in e.sets) {
        val cur = best[e.exerciseId]
        if (cur == null || set.value > cur.first) best[e.exerciseId] = set.value to s.startedAt
    }
    return best.mapNotNull { (id, v) ->
        exercise(id)?.let { PersonalBest(it, v.first, Instant.ofEpochMilli(v.second).atZone(zone).toLocalDate()) }
    }.sortedByDescending { it.date }
}

fun Session.date(zone: ZoneId = ZoneId.systemDefault()): LocalDate = Instant.ofEpochMilli(startedAt).atZone(zone).toLocalDate()

fun Session.totalSets(): Int = entries.sumOf { it.sets.size }

fun Session.durationMin(): Int = endedAt?.let { ((it - startedAt) / 60_000).toInt() } ?: 0

private val weekFields = WeekFields.of(Locale.GERMANY) // Monday-based weeks

fun LocalDate.weekStart(): LocalDate = with(weekFields.dayOfWeek(), 1)

/** Workouts per week for the last [weeks] weeks, oldest first. */
fun AppData.weeklyCounts(today: LocalDate, weeks: Int = 8, zone: ZoneId = ZoneId.systemDefault()): List<Pair<LocalDate, Int>> {
    val thisWeek = today.weekStart()
    val counts = sessions.groupingBy { it.date(zone).weekStart() }.eachCount()
    return (weeks - 1 downTo 0).map { back ->
        val w = thisWeek.minusWeeks(back.toLong())
        w to (counts[w] ?: 0)
    }
}

/** Weeks in a row with at least one workout, counting this week only if it already has one. */
fun AppData.weekStreak(today: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Int {
    val weeks = sessions.map { it.date(zone).weekStart() }.toSet()
    var w = today.weekStart()
    if (w !in weeks) w = w.minusWeeks(1)
    var n = 0
    while (w in weeks) {
        n++
        w = w.minusWeeks(1)
    }
    return n
}

data class Balance(val pushSets: Int, val pullSets: Int)

/** Push vs pull sets in the last 28 days. */
fun AppData.balance(today: LocalDate, zone: ZoneId = ZoneId.systemDefault()): Balance {
    var push = 0
    var pull = 0
    for (s in sessions) {
        if (ChronoUnit.DAYS.between(s.date(zone), today) >= 28) continue
        for (e in s.entries) {
            when (exercise(e.exerciseId)?.pattern) {
                Pattern.PUSH, Pattern.OVERHEAD -> push += e.sets.size
                Pattern.PULL, Pattern.ROW -> pull += e.sets.size
                else -> {}
            }
        }
    }
    return Balance(push, pull)
}

// ---------------------------------------------------------------- placement

data class Placement(val pushups: Int, val pullups: Int, val dips: Int, val hollowSecs: Int, val squats: Int)

/** Sets starting levels from a quick max-reps test. */
fun Placement.levels(): Map<String, Int> {
    fun step(v: Int, vararg thresholds: Pair<Int, Int>): Int = thresholds.lastOrNull { v >= it.first }?.second ?: 0
    return mapOf(
        "push" to step(pushups, 0 to 1, 1 to 2, 5 to 3, 15 to 4, 25 to 6, 40 to 8),
        "pike" to step(pushups, 10 to 1, 25 to 2, 40 to 3),
        "pullup" to step(pullups, 0 to 2, 1 to 3, 4 to 4, 8 to 5, 12 to 6),
        "row" to step(pullups, 0 to 1, 1 to 2, 5 to 3, 10 to 5),
        "hanging" to step(pullups, 3 to 1, 8 to 2),
        "dip" to step(dips, 0 to 1, 1 to 2, 5 to 4, 10 to 5),
        "hollow" to step(hollowSecs, 15 to 1, 30 to 2, 45 to 3),
        "lsit" to step(dips, 5 to 1),
        "squat" to step(squats, 0 to 1, 20 to 3, 40 to 5),
        "shrimp" to step(squats, 30 to 1),
        "hinge" to step(squats, 20 to 2, 40 to 4),
    )
}

/** "3 × 8–12", "3 × 20 s", "3 × 5 /side". */
fun Entry.targetText(): String {
    val unit = if (timed) " s" else ""
    val range = if (lo == hi) "$lo$unit" else "$lo–$hi$unit"
    return "$targetSets × $range" + if (perSide) " /side" else ""
}

fun formatValue(value: Int, timed: Boolean): String =
    if (!timed) "$value" else if (value >= 60) "%d:%02d".format(value / 60, value % 60) else "${value}s"
