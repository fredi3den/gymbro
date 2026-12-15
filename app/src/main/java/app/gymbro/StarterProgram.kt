package app.gymbro

/** The current data version. Bump it when [migrated] gains a step. */
const val DATA_VERSION = 2

private const val PROGRAM_NOTE = "Warm-up: 3 min easy rope, wrists, 10 scapular pull-ups. " +
    "Lines 2+3 and 4+5 are pairs: alternate them, 30 s after the first, 90 s after the second."

/**
 * The 6-day hypertrophy + skill week (Push A, Pull A, Legs A, Push B, Pull B, Legs B), about 30 min each.
 * Needs Handstand as focus skill 1 and Front lever as focus skill 2.
 */
fun sixDayProgram(): List<WorkoutTemplate> {
    var n = 0
    fun focus(i: Int) = TemplateItem("p6.${n++}", focus = i, rest = 120)
    // A progression can mix rep and hold steps, so each line carries both ranges.
    fun chain(id: String, sets: Int, reps: IntRange, rest: Int, secs: IntRange = 20..30) = TemplateItem(
        "p6.${n++}", chainId = id, sets = sets, repLo = reps.first, repHi = reps.last,
        secLo = secs.first, secHi = secs.last, rest = rest,
    )
    fun ex(id: String, sets: Int, range: IntRange, rest: Int) = TemplateItem(
        "p6.${n++}", exerciseId = id, sets = sets, repLo = range.first, repHi = range.last,
        secLo = range.first, secHi = range.last, rest = rest,
    )
    fun day(id: String, name: String, vararg items: TemplateItem) =
        WorkoutTemplate("p6.$id", name, PROGRAM_NOTE, items.toList())

    val plancheLean = skill("planche")!!.exerciseIdAt(0)
    return listOf(
        day("pushA", "Push A",
            focus(0),
            chain("dip", 3, 6..10, 30), chain("hanging", 3, 8..12, 90),
            chain("pike", 3, 6..10, 30), ex("legs.sl-calf", 3, 12..20, 90),
            ex("push.ring-triceps", 2, 10..15, 60)),
        day("pullA", "Pull A",
            focus(1),
            chain("pullup", 3, 6..10, 30), chain("hollow", 3, 8..12, 90, secs = 30..45),
            chain("row", 3, 8..12, 30), ex("legs.sl-calf", 3, 12..20, 90),
            ex("pull.curl", 2, 10..15, 60)),
        day("legsA", "Legs A",
            focus(0),
            chain("squat", 3, 6..10, 30), chain("push", 3, 8..12, 90),
            chain("hinge", 3, 8..12, 30), ex("pull.face-pull", 3, 15..20, 90),
            chain("lsit", 3, 8..12, 60, secs = 10..20)),
        day("pushB", "Push B",
            focus(0),
            chain("push", 3, 10..15, 30), chain("hanging", 3, 8..12, 90),
            chain("pike", 3, 8..12, 30), ex("legs.sl-calf", 3, 12..20, 90),
            ex(plancheLean, 3, 15..30, 60)),
        day("pullB", "Pull B",
            focus(1),
            chain("pullup", 3, 8..12, 30), chain("hollow", 3, 8..12, 90, secs = 30..45),
            chain("row", 3, 10..15, 30), ex("legs.copenhagen", 3, 20..30, 90),
            ex("pull.curl", 2, 12..15, 60)),
        day("legsB", "Legs B",
            focus(0),
            chain("shrimp", 3, 6..10, 30), chain("dip", 3, 10..15, 90),
            chain("hinge", 3, 10..15, 30), ex("pull.face-pull", 3, 15..20, 90),
            chain("lsit", 3, 8..12, 60, secs = 10..20)),
    )
}

/**
 * Brings saved data up to [DATA_VERSION].
 * Version 2 adds the 6-day program (skipping any workout you already have by that name),
 * makes Push A up next and sets the focus skills to Handstand and Front lever.
 */
fun AppData.migrated(): AppData {
    var d = this
    if (d.version < 2) {
        val have = d.templates.map { it.name.trim().lowercase() }.toSet()
        val added = sixDayProgram().filter { it.name.lowercase() !in have }
        d = d.copy(
            templates = d.templates + added,
            nextWorkout = if (added.isEmpty()) d.nextWorkout else d.templates.size,
            focusSkills = listOf("handstand", "frontlever"),
            version = 2,
        )
    }
    return d
}
