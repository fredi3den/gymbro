package app.gymbro

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneOffset

class CatalogTest {
    @Test
    fun exerciseIdsAreUnique() {
        val dupes = Exercises.groupBy { it.id }.filterValues { it.size > 1 }.keys
        assertTrue("Duplicate ids: $dupes", dupes.isEmpty())
    }

    @Test
    fun chainStepsExist() {
        for (c in Chains) for (id in c.steps) assertNotNull("${c.id} -> $id", exercise(id))
    }

    @Test
    fun chainsGetHarder() {
        for (c in Chains) {
            val d = c.steps.map { exercise(it)!!.difficulty }
            assertEquals("${c.id} difficulty should not go down: $d", d.sorted(), d)
        }
    }

    @Test
    fun everyChainResolvesAsAWorkoutLine() {
        val data = AppData()
        for (c in Chains) assertNotNull(c.id, data.entryFor(TemplateItem("x", chainId = c.id), "x"))
        assertNotNull(data.entryFor(TemplateItem("x", focus = 0), "x"))
        assertEquals(null, data.copy(focusSkills = emptyList()).entryFor(TemplateItem("x", focus = 0), "x"))
    }

    @Test
    fun skillStepsResolve() {
        for (s in Skills) {
            assertTrue(s.nodes.isNotEmpty())
            s.nodes.forEachIndexed { i, n ->
                assertNotNull("${s.id}/$i", exercise(s.exerciseIdAt(i)))
                assertTrue("${s.id}/$i target", n.target > 0 && n.sets > 0)
            }
        }
        for (f in AppData().focusSkills) assertNotNull(skill(f))
    }

    @Test
    fun nothingNeedsMissingGear() {
        // Doorway bar, rings, parallettes, mat, wall and rope only: no muscle-ups, nordics or dragon flags.
        val banned = listOf("muscle", "nordic", "dragon", "windshield", "kipping", "straight-bar")
        for (e in Exercises) for (b in banned) assertFalse(e.name, Regex("\\b$b").containsMatchIn(e.name.lowercase()))
    }
}

class ProgressionTest {
    private val day = 24 * 3600_000L

    private fun session(id: String, daysAgo: Int, vararg entries: Entry) =
        Session(id, System.currentTimeMillis() - daysAgo * day, entries = entries.toList())

    private fun pushups(vararg reps: Int) = Entry(
        id = "e", exerciseId = "push.pushup", name = "Push-up", chainId = "push",
        targetSets = 3, lo = 5, hi = 8, sets = reps.map { SetLog(it) },
    )

    private val atPushups = AppData(levels = mapOf("push" to 3))

    @Test
    fun noPromotionAfterOneGoodSession() {
        val now = session("now", 0, pushups(8, 8, 8))
        assertTrue(atPushups.promotions(now).isEmpty())
    }

    @Test
    fun promotionAfterTwoGoodSessionsInARow() {
        val data = atPushups.copy(sessions = listOf(session("before", 2, pushups(8, 9, 8))))
        val now = session("now", 0, pushups(8, 8, 10))
        assertEquals(listOf(Promotion("push", 3, 4)), data.promotions(now))
    }

    @Test
    fun noPromotionIfOneSetFellShort() {
        val data = atPushups.copy(sessions = listOf(session("before", 2, pushups(8, 8, 7))))
        assertTrue(data.promotions(session("now", 0, pushups(8, 8, 8))).isEmpty())
    }

    @Test
    fun noPromotionWhenDoingAnotherStep() {
        // Swapped to an easier variation: that doesn't move your level.
        val easier = pushups(20, 20, 20).copy(exerciseId = "push.knee")
        val data = atPushups.copy(sessions = listOf(session("before", 2, easier)))
        assertTrue(data.promotions(session("now", 0, easier)).isEmpty())
    }

    @Test
    fun skillStepUnlocks() {
        val s = skill("lsit")!!
        val entry = skillEntry(s, 0, "e").copy(sets = listOf(SetLog(30), SetLog(32), SetLog(30)))
        val data = AppData()
        val passes = data.skillPasses(Session("s", 0, entries = listOf(entry)))
        assertEquals(listOf(Unlock("lsit", 0)), passes)
        val after = data.withUnlock(passes.first(), LocalDate.of(2026, 12, 8))
        assertEquals(1, after.skillStep("lsit"))
        // Unlocking the same step twice does nothing.
        assertEquals(after, after.withUnlock(passes.first(), LocalDate.of(2026, 12, 9)))
    }

    @Test
    fun skillStepNeedsEverySet() {
        val s = skill("lsit")!!
        val entry = skillEntry(s, 0, "e").copy(sets = listOf(SetLog(30), SetLog(29), SetLog(30)))
        assertTrue(AppData().skillPasses(Session("s", 0, entries = listOf(entry))).isEmpty())
    }

    @Test
    fun shiftMovesAlongTheChain() {
        val harder = pushups(8).shifted(1)!!
        assertEquals("push.pb-deep", harder.exerciseId)
        assertTrue(harder.sets.isEmpty())
        assertEquals(null, pushups().copy(exerciseId = "push.incline-high").shifted(-1))
    }

    @Test
    fun placement() {
        val levels = Placement(pushups = 20, pullups = 0, dips = 6, hollowSecs = 35, squats = 50).levels()
        assertEquals("push.pb-deep", chain("push")!!.steps[levels.getValue("push")])
        assertEquals("pull.negative", chain("pullup")!!.steps[levels.getValue("pullup")])
        assertEquals("oh.ring-dip", chain("dip")!!.steps[levels.getValue("dip")])
        assertEquals("core.hollow", chain("hollow")!!.steps[levels.getValue("hollow")])
    }

    @Test
    fun weekStreak() {
        val zone = ZoneOffset.UTC
        val today = LocalDate.of(2026, 12, 9) // Wednesday
        fun on(d: LocalDate) = Session(d.toString(), d.atTime(18, 0).toInstant(zone).toEpochMilli())
        val data = AppData(sessions = listOf(on(today.minusWeeks(1)), on(today.minusWeeks(2)), on(today.minusWeeks(4))))
        assertEquals(2, data.weekStreak(today, zone))
        assertEquals(3, data.copy(sessions = data.sessions + on(today)).weekStreak(today, zone))
    }

    private fun template(id: String, vararg items: TemplateItem) = WorkoutTemplate(id, id.uppercase(), items = items.toList())

    @Test
    fun workoutLinesUseTheRightRange() {
        val data = AppData(levels = mapOf("lsit" to 3, "push" to 3))
        val hold = data.entryFor(TemplateItem("a", chainId = "lsit", repLo = 5, repHi = 8, secLo = 10, secHi = 20), "a")!!
        assertTrue(hold.timed)
        assertEquals(10 to 20, hold.lo to hold.hi)
        val reps = data.entryFor(TemplateItem("b", chainId = "push", repLo = 5, repHi = 8), "b")!!
        assertEquals("push.pushup", reps.exerciseId)
        assertEquals(5 to 8, reps.lo to reps.hi)
    }

    @Test
    fun workoutsRotate() {
        val a = template("a", TemplateItem("1", chainId = "push"))
        val b = template("b", TemplateItem("2", chainId = "pullup"))
        val c = template("c", TemplateItem("3", exerciseId = "core.plank"))
        var data = AppData(templates = listOf(a, b, c))
        assertEquals(a, data.nextTemplate())
        val s = data.buildSession(a, 0) { "id" }
        assertEquals("a", s.templateId)
        assertEquals("A", s.title)
        data = data.advancedPast("a")
        assertEquals(b, data.nextTemplate())
        // Doing c out of order makes a (the one after c) next.
        data = data.advancedPast("c")
        assertEquals(a, data.nextTemplate())
        // A session not from a workout leaves the rotation alone.
        assertEquals(data, data.advancedPast(null))
    }

    @Test
    fun currentEntryAndSuggestion() {
        val e1 = pushups(8, 8, 8)
        val e2 = pushups(10).copy(id = "e2", exerciseId = "push.knee")
        val s = Session("now", 0, entries = listOf(e1, e2))
        assertEquals("e2", s.currentEntry()!!.id)
        val data = AppData(sessions = listOf(session("before", 2, e2.copy(sets = listOf(SetLog(12), SetLog(11))))))
        // Second set: last time's second set.
        assertEquals(11, data.suggestedValue(s, e2))
        // Nothing from before: repeat today's last set, else the low end.
        assertEquals(10, AppData().suggestedValue(s, e2))
        assertEquals(5, AppData().suggestedValue(s, e2.copy(sets = emptyList())))
    }

    @Test
    fun sixDayProgramIsAddedOnce() {
        val fresh = AppData().migrated()
        assertEquals(listOf("Push A", "Pull A", "Legs A", "Push B", "Pull B", "Legs B"), fresh.templates.map { it.name })
        assertEquals(listOf("handstand", "frontlever"), fresh.focusSkills)
        assertEquals(DATA_VERSION, fresh.version)
        assertTrue(fresh.migrated() === fresh)
        // Every line resolves to something to train, and a whole workout is about 6 lines.
        for (t in fresh.templates) {
            assertEquals(t.name, 6, t.items.size)
            for (item in t.items) assertNotNull("${t.name}/${item.id}", fresh.entryFor(item, "x"))
        }
        assertEquals(fresh.templates.flatMap { it.items }.map { it.id }.distinct().size, fresh.templates.sumOf { it.items.size })

        // Workouts you made stay first, a name you already have isn't added twice, and the first added one is up next.
        val mine = WorkoutTemplate("m1", "Push A")
        val other = WorkoutTemplate("m2", "Stretch")
        val upgraded = AppData(templates = listOf(mine, other), nextWorkout = 1).migrated()
        assertEquals(listOf("Push A", "Stretch", "Pull A", "Legs A", "Push B", "Pull B", "Legs B"), upgraded.templates.map { it.name })
        assertEquals(2, upgraded.nextWorkout)
    }
}
