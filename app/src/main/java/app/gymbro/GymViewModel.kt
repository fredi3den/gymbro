package app.gymbro

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.UUID

data class RestTimer(val endsAt: Long, val total: Int)

/** What happened in a finished workout, shown on the summary screen. */
data class Summary(val session: Session, val promotions: List<Promotion>, val unlocks: List<Unlock>)

class GymViewModel(app: Application) : AndroidViewModel(app) {
    private val store = Store.get(app)
    val state: StateFlow<AppData> = store.state
    private val _state get() = store.state

    private val _rest = MutableStateFlow<RestTimer?>(null)
    val rest: StateFlow<RestTimer?> = _rest.asStateFlow()

    private val _summary = MutableStateFlow<Summary?>(null)
    val summary: StateFlow<Summary?> = _summary.asStateFlow()

    private fun newId() = UUID.randomUUID().toString()

    private fun update(change: (AppData) -> AppData) = store.update(change)

    /** Set when the app is opened from the widget, so the workout screen opens. */
    private val _openWorkout = MutableStateFlow(0)
    val openWorkout: StateFlow<Int> = _openWorkout.asStateFlow()

    fun requestOpenWorkout() {
        _openWorkout.update { it + 1 }
    }

    // ---- Starting workouts ----

    fun startNext() {
        _state.value.nextTemplate()?.let { startTemplate(it.id) }
    }

    fun startTemplate(templateId: String) = update { d ->
        val t = d.templates.firstOrNull { it.id == templateId }
        if (d.active != null || t == null) d
        else d.copy(active = d.buildSession(t, System.currentTimeMillis(), ::newId))
    }

    fun startFreestyle() = update {
        if (it.active != null) it
        else it.copy(active = Session(newId(), System.currentTimeMillis(), title = "Freestyle"))
    }

    /** Starts (or adds to) a workout with practice of one skill's current step. */
    fun practiceSkill(skillId: String) {
        val s = skill(skillId) ?: return
        update { data ->
            val entry = skillEntry(s, data.skillStep(skillId), newId())
            val active = data.active ?: Session(newId(), System.currentTimeMillis(), title = "${s.name} practice")
            data.copy(active = active.copy(entries = active.entries + entry))
        }
    }

    // ---- During a workout ----

    private fun updateActive(change: (Session) -> Session) = update { data ->
        data.active?.let { data.copy(active = change(it)) } ?: data
    }

    private fun updateEntry(entryId: String, change: (Entry) -> Entry) = updateActive { s ->
        s.copy(entries = s.entries.map { if (it.id == entryId) change(it) else it })
    }

    fun addExercise(exerciseId: String) {
        val ex = exercise(exerciseId) ?: return
        update { data ->
            val active = data.active ?: Session(newId(), System.currentTimeMillis(), title = "Freestyle")
            val chainId = chainsOf(ex.id).firstOrNull { data.currentExercise(it.id)?.id == ex.id }?.id
            data.copy(active = active.copy(entries = active.entries + freeEntry(ex, newId(), chainId)))
        }
    }

    fun removeEntry(entryId: String) = updateActive { s -> s.copy(entries = s.entries.filterNot { it.id == entryId }) }

    fun moveEntry(entryId: String, delta: Int) = updateActive { s ->
        val i = s.entries.indexOfFirst { it.id == entryId }
        val j = i + delta
        if (i < 0 || j !in s.entries.indices) s
        else s.copy(entries = s.entries.toMutableList().also { list -> list.add(j, list.removeAt(i)) })
    }

    fun logSet(entryId: String, value: Int) {
        val entry = _state.value.active?.entries?.firstOrNull { it.id == entryId } ?: return
        updateEntry(entryId) { it.copy(sets = it.sets + SetLog(value.coerceAtLeast(0), System.currentTimeMillis())) }
        if (entry.rest > 0) startRest(entry.rest)
    }

    fun removeSet(entryId: String, index: Int) = updateEntry(entryId) { e ->
        e.copy(sets = e.sets.filterIndexed { i, _ -> i != index })
    }

    fun setTargetSets(entryId: String, sets: Int) = updateEntry(entryId) { it.copy(targetSets = sets.coerceIn(1, 20)) }

    /** Swap to the easier (-1) or harder (+1) step on the chain for this workout only. */
    fun shiftEntry(entryId: String, delta: Int) = updateEntry(entryId) { it.shifted(delta) ?: it }

    fun startRest(seconds: Int) {
        _rest.value = RestTimer(System.currentTimeMillis() + seconds * 1000L, seconds)
    }

    fun addRest(seconds: Int) {
        _rest.update { r -> r?.copy(endsAt = r.endsAt + seconds * 1000L, total = r.total + seconds) }
    }

    fun stopRest() {
        _rest.value = null
    }

    fun finishWorkout() {
        val data = _state.value
        val active = data.active ?: return
        _rest.value = null
        val done = active.copy(
            endedAt = System.currentTimeMillis(),
            entries = active.entries.filter { it.sets.isNotEmpty() },
        )
        if (done.entries.isEmpty()) {
            update { it.copy(active = null) }
            return
        }
        val promotions = data.promotions(done)
        val unlocks = data.skillPasses(done)
        update { d -> d.copy(active = null, sessions = d.sessions + done).advancedPast(done.templateId) }
        // Skill steps unlock right away: you met the target. Chain promotions are offered on the summary.
        val today = LocalDate.now()
        if (unlocks.isNotEmpty()) update { d -> unlocks.fold(d) { acc, u -> acc.withUnlock(u, today) } }
        _summary.value = Summary(done, promotions, unlocks)
    }

    fun discardWorkout() {
        _rest.value = null
        update { it.copy(active = null) }
    }

    fun dismissSummary() {
        _summary.value = null
    }

    fun acceptPromotion(p: Promotion) {
        update { it.copy(levels = it.levels + (p.chainId to p.to)) }
        _summary.update { s -> s?.copy(promotions = s.promotions - p) }
    }

    fun declinePromotion(p: Promotion) {
        _summary.update { s -> s?.copy(promotions = s.promotions - p) }
    }

    // ---- Levels, skills and programs ----

    fun setLevel(chainId: String, index: Int) {
        val c = chain(chainId) ?: return
        update { it.copy(levels = it.levels + (chainId to index.coerceIn(0, c.steps.lastIndex))) }
    }

    fun applyPlacement(p: Placement) = update { it.copy(levels = it.levels + p.levels(), placed = true) }

    fun skipPlacement() = update { it.copy(placed = true) }

    /** Marks skill steps up to (not including) [doneCount] as achieved. Used to set your level by hand. */
    fun setSkillLevel(skillId: String, doneCount: Int) {
        val s = skill(skillId) ?: return
        update { it.copy(skillLevels = it.skillLevels + (skillId to doneCount.coerceIn(0, s.nodes.size))) }
    }

    /** Logs a skill test outside a workout. Returns true if the step was passed and unlocked. */
    fun logSkillTest(skillId: String, values: List<Int>): Boolean {
        val s = skill(skillId) ?: return false
        val data = _state.value
        if (data.skillComplete(skillId)) return false
        val step = data.skillStep(skillId)
        val now = System.currentTimeMillis()
        val entry = skillEntry(s, step, newId(), rest = 0).copy(sets = values.filter { it > 0 }.map { SetLog(it, now) })
        if (entry.sets.isEmpty()) return false
        val session = Session(newId(), now, now, title = "${s.name} test", entries = listOf(entry))
        val passed = entry.passedSkill()
        update { d ->
            val withSession = d.copy(sessions = d.sessions + session)
            if (passed) withSession.withUnlock(Unlock(skillId, step), LocalDate.now()) else withSession
        }
        return passed
    }

    fun toggleFocus(skillId: String) = update { d ->
        val list = d.focusSkills
        when {
            skillId in list -> d.copy(focusSkills = list - skillId)
            list.size >= 2 -> d.copy(focusSkills = listOf(list.last(), skillId))
            else -> d.copy(focusSkills = list + skillId)
        }
    }

    // ---- Your workouts ----

    fun newItemId() = newId()

    /** Saves a new (blank id) or edited workout. Returns its id. */
    fun saveTemplate(t: WorkoutTemplate): String {
        val saved = if (t.id.isBlank()) t.copy(id = newId()) else t
        update { d ->
            if (d.templates.any { it.id == saved.id }) d.copy(templates = d.templates.map { if (it.id == saved.id) saved else it })
            else d.copy(templates = d.templates + saved)
        }
        return saved.id
    }

    /** Returns the position it had, for undo. */
    fun deleteTemplate(id: String): Int {
        val index = _state.value.templates.indexOfFirst { it.id == id }
        update { d ->
            val list = d.templates.filterNot { it.id == id }
            val next = if (index in 0 until d.nextWorkout) d.nextWorkout - 1 else d.nextWorkout
            d.copy(templates = list, nextWorkout = if (list.isEmpty()) 0 else next.mod(list.size))
        }
        return index
    }

    fun restoreTemplate(t: WorkoutTemplate, index: Int) = update { d ->
        val list = d.templates.toMutableList()
        list.add(index.coerceIn(0, list.size), t)
        d.copy(templates = list)
    }

    fun moveTemplate(id: String, delta: Int) = update { d ->
        val i = d.templates.indexOfFirst { it.id == id }
        val j = i + delta
        if (i < 0 || j !in d.templates.indices) return@update d
        val nextId = d.nextTemplate()?.id
        val list = d.templates.toMutableList().also { it.add(j, it.removeAt(i)) }
        d.copy(templates = list, nextWorkout = list.indexOfFirst { it.id == nextId }.coerceAtLeast(0))
    }

    fun setNext(id: String) = update { d ->
        val i = d.templates.indexOfFirst { it.id == id }
        if (i < 0) d else d.copy(nextWorkout = i)
    }

    /** Turns a workout you did into one of your workouts, keeping the progressions it followed. */
    fun saveSessionAsTemplate(s: Session, name: String): String = saveTemplate(
        WorkoutTemplate(
            id = "",
            name = name.ifBlank { s.title },
            items = s.entries.map { e ->
                TemplateItem(
                    id = newId(),
                    chainId = if (e.skillId == null) e.chainId else null,
                    exerciseId = if (e.skillId == null && e.chainId == null) e.exerciseId else null,
                    focus = e.skillId?.let { sid -> _state.value.focusSkills.indexOf(sid).takeIf { it >= 0 } },
                    sets = maxOf(e.targetSets, e.sets.size),
                    repLo = if (e.timed) 8 else e.lo, repHi = if (e.timed) 12 else e.hi,
                    secLo = if (e.timed) e.lo else 20, secHi = if (e.timed) e.hi else 30,
                    rest = e.rest,
                )
            }.filter { it.chainId != null || it.exerciseId != null || it.focus != null },
        )
    )

    fun setSound(on: Boolean) = update { it.copy(sound = on) }

    // ---- History ----

    /** Returns the position the session had, for undo. */
    fun deleteSession(id: String): Int {
        val index = _state.value.sessions.indexOfFirst { it.id == id }
        update { d -> d.copy(sessions = d.sessions.filterNot { it.id == id }) }
        return index
    }

    fun restoreSession(session: Session, index: Int) = update { d ->
        val list = d.sessions.toMutableList()
        list.add(index.coerceIn(0, list.size), session)
        d.copy(sessions = list)
    }

    /** Saves a finished interval timer run as a workout. */
    fun logIntervals(exerciseId: String, rounds: Int, workSecs: Int, startedAt: Long) {
        val ex = exercise(exerciseId) ?: return
        if (rounds <= 0) return
        val now = System.currentTimeMillis()
        val entry = Entry(
            id = newId(),
            exerciseId = ex.id,
            name = ex.name,
            timed = true,
            targetSets = rounds,
            lo = workSecs,
            hi = workSecs,
            rest = 0,
            sets = List(rounds) { SetLog(workSecs, now) },
        )
        update { d -> d.copy(sessions = d.sessions + Session(newId(), startedAt, now, title = "Intervals", entries = listOf(entry))) }
    }

    // ---- Backup ----

    suspend fun exportTo(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            getApplication<Application>().contentResolver.openOutputStream(uri, "wt")!!.use {
                Repository.export(_state.value, it)
            }
        }.isSuccess
    }

    suspend fun importFrom(uri: Uri): Boolean {
        val imported = withContext(Dispatchers.IO) {
            runCatching {
                getApplication<Application>().contentResolver.openInputStream(uri)!!.use { Repository.import(it) }
            }.getOrNull()
        } ?: return false
        _rest.value = null
        update { imported.migrated() }
        return true
    }
}
