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
    fun programSlotsResolve() {
        val data = AppData()
        for (p in Programs + Program("quick", "Quick", Goal.FOUNDATION, "", 1, "", QuickSessions)) for (day in p.days) for (slot in day.slots) {
            val set = listOfNotNull(slot.chain, slot.exercise, slot.focus).size
            assertEquals("${p.id}/${day.name}: exactly one of chain/exercise/focus", 1, set)
            slot.chain?.let { assertNotNull("${p.id}: chain $it", chain(it)) }
            slot.exercise?.let { assertNotNull("${p.id}: exercise $it", exercise(it)) }
            assertNotNull("${p.id}/${day.name}", data.entryFor(slot, "x"))
        }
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

    @Test
    fun programAdvances() {
        val data = AppData(programId = "strength", programDay = 3)
        assertEquals("Lower + core", data.nextDay()!!.name)
        val s = data.buildSession(data.nextDay()!!, "strength", 0) { "id" }
        assertTrue(s.entries.isNotEmpty())
    }
}
