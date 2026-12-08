package app.gymbro

enum class Goal(val label: String) {
    FOUNDATION("Foundation"),
    STRENGTH("Strength"),
    MUSCLE("Build muscle"),
    SKILLS("Skills"),
    CONDITIONING("Conditioning"),
    ENDURANCE("Endurance"),
    MOBILITY("Mobility"),
}

/**
 * One line of a workout. Exactly one of [chain], [exercise] or [focus] is set:
 * - chain: your current step on that progression chain
 * - exercise: always this exercise
 * - focus: your focus skill (0 = first, 1 = second) at its current step, with the step's own target
 * [reps] is used for rep exercises and [secs] for holds.
 */
data class Slot(
    val chain: String? = null,
    val exercise: String? = null,
    val focus: Int? = null,
    val sets: Int = 3,
    val reps: IntRange = 8..12,
    val secs: IntRange = 20..30,
    val rest: Int = 90,
)

data class Day(val name: String, val slots: List<Slot>, val note: String = "")

data class Program(
    val id: String,
    val name: String,
    val goal: Goal,
    val level: String,
    val perWeek: Int,
    val summary: String,
    val days: List<Day>,
)

private fun c(chain: String, sets: Int, reps: IntRange, secs: IntRange = 15..30, rest: Int = 90) =
    Slot(chain = chain, sets = sets, reps = reps, secs = secs, rest = rest)

private fun x(exercise: String, sets: Int, reps: IntRange = 8..12, secs: IntRange = 20..30, rest: Int = 60) =
    Slot(exercise = exercise, sets = sets, reps = reps, secs = secs, rest = rest)

private fun focus(index: Int, rest: Int = 90) = Slot(focus = index, rest = rest)

const val WARM_UP = "Warm up first (5–8 min): 2 min easy jump rope, wrist prep, arm and hip circles, 10 scapular push-ups, 10 scapular pull-ups."

val Programs: List<Program> = listOf(
    Program(
        "foundation", "Foundation", Goal.FOUNDATION, "Beginner", 3,
        "Full body, 3 days a week. Builds toward your first pull-ups, 20 push-ups and a solid hollow body. Run it for 8 weeks.",
        listOf(
            Day(
                "Full body",
                listOf(
                    focus(0),
                    c("pullup", 3, 5..8),
                    c("dip", 3, 5..8),
                    c("squat", 3, 8..12),
                    c("row", 3, 8..12),
                    c("hinge", 3, 8..12),
                    c("push", 3, 5..8),
                    c("hollow", 3, 8..12, 20..30, rest = 60),
                    c("hanging", 3, 8..12, rest = 60),
                    x("core.arch", 3, secs = 20..30),
                    x("pull.dead-hang", 1, secs = 30..60),
                ),
                "Pairs (pull-ups + dips, squats + rows, hinge + push-ups) can be done as supersets: one set of each, then rest.",
            ),
        ),
    ),
    Program(
        "strength", "Strength", Goal.STRENGTH, "Intermediate", 4,
        "Upper / lower split with low reps and long rests. Moves you up the harder progressions.",
        listOf(
            Day(
                "Upper A · pull focus",
                listOf(
                    focus(1, rest = 120),
                    c("pullup", 5, 3..5, rest = 180),
                    c("pike", 4, 3..6, rest = 150),
                    c("row", 3, 5..8, rest = 120),
                    x("pull.curl", 2, 8..12),
                    x("push.ring-triceps", 2, 8..12),
                ),
            ),
            Day(
                "Lower + core",
                listOf(
                    c("squat", 4, 4..6, rest = 120),
                    c("hinge", 4, 5..8, rest = 120),
                    x("legs.ring-bulgarian", 3, 8..10, rest = 90),
                    c("lsit", 4, 5..8, 10..20),
                    c("hanging", 3, 5..8),
                ),
            ),
            Day(
                "Upper B · push focus",
                listOf(
                    focus(0, rest = 120),
                    c("dip", 5, 3..5, rest = 180),
                    c("row", 4, 4..6, rest = 120),
                    c("push", 4, 4..6, rest = 120),
                    x("pull.face-pull", 2, 12..15),
                ),
            ),
            Day(
                "Lower + core",
                listOf(
                    c("shrimp", 4, 4..6, rest = 120),
                    c("hinge", 4, 5..8, rest = 120),
                    x("legs.sl-calf", 3, 12..15),
                    c("hollow", 4, 8..12, 20..40),
                    c("hanging", 3, 5..8),
                ),
            ),
        ),
    ),
    Program(
        "muscle", "Build muscle", Goal.MUSCLE, "Intermediate", 5,
        "Push / pull / legs / upper / lower. Higher volume, 8–15 reps close to failure. Lower slowly (3 s) on every rep.",
        listOf(
            Day(
                "Push",
                listOf(
                    c("dip", 4, 8..12),
                    c("pike", 3, 8..12),
                    x("push.ring", 3, 10..15),
                    x("push.ring-fly", 3, 10..15),
                    x("push.ring-triceps", 3, 10..15),
                    x("push.pushup", 1, 15..50),
                ),
                "Last exercise: one set of push-ups to failure.",
            ),
            Day(
                "Pull",
                listOf(
                    c("pullup", 4, 6..10),
                    c("row", 4, 8..12),
                    x("pull.chin", 3, 6..10),
                    x("pull.face-pull", 3, 12..15),
                    x("pull.curl", 3, 10..15),
                    x("pull.dead-hang", 2, secs = 30..60),
                ),
            ),
            Day(
                "Legs",
                listOf(
                    x("legs.ring-bulgarian", 4, 10..15),
                    c("squat", 3, 8..12),
                    c("hinge", 4, 10..15),
                    x("legs.sl-hip-thrust", 3, 12..15),
                    x("legs.sissy", 3, 10..15),
                    x("legs.sl-calf", 4, 12..20),
                ),
            ),
            Day(
                "Upper",
                listOf(
                    c("pullup", 3, 6..10),
                    c("dip", 3, 8..12),
                    c("row", 3, 8..12),
                    c("push", 3, 10..15),
                    x("pull.curl", 2, 10..15),
                    x("push.ring-triceps", 2, 10..15),
                ),
            ),
            Day(
                "Lower",
                listOf(
                    c("shrimp", 3, 6..10),
                    c("hinge", 3, 10..15),
                    x("legs.cossack", 3, 8..12),
                    x("legs.wall-sit", 2, secs = 45..90),
                    c("hanging", 3, 8..12),
                ),
            ),
        ),
    ),
    Program(
        "skills", "Skill focus", Goal.SKILLS, "Intermediate", 4,
        "Your two focus skills first, while you're fresh, then supporting strength. Stop a skill block when form breaks down.",
        listOf(
            Day(
                "Skill day A",
                listOf(
                    focus(0, rest = 120),
                    focus(1, rest = 120),
                    c("pullup", 4, 5..5, rest = 150),
                    c("dip", 4, 5..5, rest = 150),
                    c("lsit", 3, 5..8, 10..20),
                    c("hollow", 3, 10..15, 30..45),
                    x("mob.pike-stretch", 2, secs = 45..60, rest = 30),
                    x("mob.pancake", 2, secs = 45..60, rest = 30),
                ),
            ),
            Day(
                "Skill day B",
                listOf(
                    focus(0, rest = 120),
                    focus(1, rest = 120),
                    c("row", 4, 6..6, rest = 120),
                    c("pike", 4, 5..5, rest = 150),
                    c("squat", 3, 8..8),
                    c("hinge", 3, 8..8),
                    x("mob.bridge", 3, secs = 20..30, rest = 30),
                    x("mob.german-hang", 3, secs = 20..30, rest = 30),
                    x("mob.wrists", 1, secs = 60..120, rest = 0),
                ),
            ),
        ),
    ),
    Program(
        "conditioning", "Conditioning", Goal.CONDITIONING, "All levels", 4,
        "Circuits and jump rope for fitness and fat loss. Do the exercises one after another, rest only after each round.",
        listOf(
            Day(
                "Circuit A · 5 rounds",
                listOf(
                    c("pullup", 5, 3..5, rest = 0),
                    c("push", 5, 8..12, rest = 0),
                    x("legs.squat", 5, 15..15, rest = 0),
                    x("rope.basic", 5, secs = 30..30, rest = 60),
                ),
                "Circuit: one set of each exercise in a row, rest 60 s, repeat 5 rounds.",
            ),
            Day(
                "Circuit B · EMOM 16",
                listOf(
                    x("rope.alt", 4, secs = 40..40, rest = 20),
                    c("row", 4, 8..12, rest = 20),
                    x("legs.lunge", 4, 10..10, rest = 20),
                    x("cardio.burpee", 4, 10..10, rest = 20),
                ),
                "Every minute on the minute: minute 1 rope, 2 rows, 3 lunges, 4 burpees. Repeat 4 times.",
            ),
            Day(
                "Rope intervals",
                listOf(
                    x("rope.boxer", 1, secs = 300..300, rest = 60),
                    x("rope.basic", 10, secs = 40..40, rest = 20),
                    x("rope.high-knees", 4, secs = 20..20, rest = 10),
                    c("hollow", 3, 10..15, 30..30, rest = 30),
                ),
                "Easy 5 min, then 10 fast rounds, then a short burst finisher. Tip: use the interval timer.",
            ),
            Day(
                "Circuit C · Tabata",
                listOf(
                    x("rope.basic", 8, secs = 20..20, rest = 10),
                    x("push.pushup", 8, 5..15, rest = 10),
                    x("core.knee-raise", 8, 5..10, rest = 10),
                    x("legs.jump-squat", 8, 5..15, rest = 10),
                ),
                "20 s work, 10 s rest, 8 rounds per exercise, 1 min between exercises.",
            ),
        ),
    ),
    Program(
        "endurance", "Rep goals", Goal.ENDURANCE, "All levels", 3,
        "Push your max reps: ladders, a max set and density work. Re-test your max every 2 weeks.",
        listOf(
            Day(
                "Pull-up volume",
                listOf(
                    c("pullup", 1, 1..50, rest = 180),
                    c("pullup", 8, 3..5, rest = 60),
                    c("row", 3, 12..20, rest = 60),
                    x("pull.dead-hang", 2, secs = 45..90),
                ),
                "First set is a max-effort test. Then many easy sets at about half your max.",
            ),
            Day(
                "Push-up & dip volume",
                listOf(
                    c("push", 1, 1..100, rest = 180),
                    c("push", 6, 8..12, rest = 60),
                    c("dip", 1, 1..50, rest = 180),
                    c("dip", 5, 4..6, rest = 60),
                ),
                "Max set first, then easy volume.",
            ),
            Day(
                "Mixed ladders",
                listOf(
                    c("pullup", 5, 1..5, rest = 30),
                    c("push", 5, 2..10, rest = 30),
                    c("squat", 3, 15..25, rest = 60),
                    x("rope.boxer", 1, secs = 300..600, rest = 0),
                ),
                "Ladders: 1, 2, 3, 4, 5 reps with 30 s between rungs.",
            ),
        ),
    ),
    Program(
        "mobility", "Mobility & recovery", Goal.MOBILITY, "All levels", 2,
        "Active rest days: wrists, shoulders, hips and the flexibility your skills need.",
        listOf(
            Day(
                "Mobility flow",
                listOf(
                    x("mob.wrists", 1, secs = 120..180, rest = 0),
                    x("mob.cat-cow", 2, 10..10, rest = 15),
                    x("mob.t-spine", 2, 8..10, rest = 15),
                    x("mob.german-hang", 3, secs = 20..30, rest = 30),
                    x("core.skin-the-cat", 2, 3..3, rest = 60),
                    x("mob.pike-stretch", 3, secs = 45..45, rest = 15),
                    x("mob.pancake", 3, secs = 45..45, rest = 15),
                    x("mob.bridge", 3, secs = 20..30, rest = 30),
                    x("legs.squat-hold", 2, secs = 60..60, rest = 15),
                    x("mob.couch", 2, secs = 45..45, rest = 15),
                    x("mob.passive-hang", 2, secs = 30..60, rest = 30),
                ),
            ),
        ),
    ),
)

/** Short sessions for busy days. */
val QuickSessions: List<Day> = listOf(
    Day("Pull 15", listOf(c("pullup", 5, 3..6, rest = 30), c("row", 5, 8..10, rest = 30), c("hanging", 5, 6..8, rest = 30)), "5 rounds, one set of each."),
    Day("Push 15", listOf(c("dip", 5, 3..6, rest = 30), c("pike", 5, 6..8, rest = 30), c("hollow", 5, 8..10, 20..20, rest = 30)), "5 rounds, one set of each."),
    Day("Legs 12", listOf(x("legs.ring-pistol", 4, 5..5, rest = 20), x("legs.ring-curl", 4, 10..10, rest = 20), x("legs.jump-squat", 4, 10..10, rest = 30)), "4 rounds."),
    Day("Skill snack 10", listOf(focus(0, rest = 60)), "10 minutes on your first focus skill."),
    Day("Hang & hollow 8", listOf(x("pull.dead-hang", 4, secs = 30..30, rest = 15), x("core.hollow", 4, secs = 30..30, rest = 30)), "4 rounds."),
)

private val programMap by lazy { Programs.associateBy { it.id } }

fun program(id: String?): Program? = id?.let { programMap[it] }
