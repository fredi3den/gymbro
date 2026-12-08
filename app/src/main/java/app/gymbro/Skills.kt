package app.gymbro

enum class Tier(val label: String, val baseDifficulty: Int) {
    FOUNDATION("Foundation", 2),
    INTERMEDIATE("Intermediate", 4),
    ADVANCED("Advanced", 6),
}

/** One step of a skill. Unlocks when you do [sets] clean sets of at least [target] reps or seconds. */
data class SkillNode(
    val name: String,
    val sets: Int,
    val target: Int,
    val timed: Boolean,
    val perSide: Boolean = false,
    /** A library exercise this step uses, or null for a step that only exists in the skill. */
    val exerciseId: String? = null,
    val cue: String = "",
)

data class Skill(
    val id: String,
    val name: String,
    val tier: Tier,
    val gear: List<Gear>,
    val summary: String,
    val prerequisites: String,
    val nodes: List<SkillNode>,
)

fun skillNodeId(skillId: String, index: Int) = "skill.$skillId.$index"

/** The exercise logged for a skill step. */
fun Skill.exerciseIdAt(index: Int): String = nodes[index].exerciseId ?: skillNodeId(id, index)

private fun hold(name: String, sets: Int, secs: Int, cue: String = "", side: Boolean = false) =
    SkillNode(name, sets, secs, timed = true, perSide = side, cue = cue)

private fun reps(name: String, sets: Int, reps: Int, cue: String = "", side: Boolean = false) =
    SkillNode(name, sets, reps, timed = false, perSide = side, cue = cue)

/** A step that is a library exercise. */
private fun ex(id: String, sets: Int, target: Int): SkillNode {
    val e = BaseExercises.first { it.id == id }
    return SkillNode(e.name, sets, target, e.timed, e.perSide, exerciseId = id, cue = e.cues)
}

private val g = { codes: String -> codes.mapNotNull { c -> Gear.entries.firstOrNull { it.code == c } } }

val Skills: List<Skill> = listOf(
    Skill(
        "handstand", "Handstand", Tier.FOUNDATION, g("mw"),
        "Balance upside down on your hands. The base for every overhead skill.",
        "Pike push-up 3×8, hollow hold 3×30s. Always warm up your wrists.",
        listOf(
            hold("Wall plank (feet on wall, 45°)", 3, 30, "Walk your feet up the wall until your body is at 45°. Push tall."),
            hold("Chest-to-wall handstand", 3, 30, "Walk up the wall facing it, hands close to the wall, body straight."),
            reps("Chest-to-wall shoulder taps", 3, 5, "Shift your weight to one hand and tap your shoulder.", side = true),
            hold("Back-to-wall heel pulls", 3, 5, "Kick up with your back to the wall, pull your heels off and balance."),
            reps("Kick-up + cartwheel bail", 1, 10, "Learn to bail first: turn a hand and step out to the side."),
            hold("Freestanding handstand", 3, 10, "Balance with your fingers. Ribs in, squeeze glutes."),
            hold("Freestanding handstand (long)", 3, 30, "Same, longer. Film yourself to check the line."),
            hold("Parallette handstand", 3, 20, "Balance comes from wrists now, not fingers."),
            reps("Tuck press to handstand", 3, 1, "From a tuck on the floor, lean and lift into a handstand without jumping."),
        ),
    ),
    Skill(
        "hspu", "Handstand push-up", Tier.INTERMEDIATE, g("mwp"),
        "Full press in a handstand, first against the wall, then freestanding.",
        "Chest-to-wall handstand 3×30s, pike push-up 3×10.",
        listOf(
            ex("oh.wall-pike", 3, 10),
            ex("oh.hspu-negative", 3, 5),
            ex("oh.hspu-partial", 3, 5),
            ex("oh.hspu", 3, 5),
            ex("oh.hspu-deficit", 3, 5),
            ex("oh.hspu-free", 3, 3),
        ),
    ),
    Skill(
        "lsit", "L-sit → V-sit", Tier.FOUNDATION, g("pr"),
        "Hold your body up on straight arms with legs straight out. Builds compression and shoulder strength.",
        "None. A great first skill.",
        listOf(
            ex("oh.pb-support", 3, 30),
            ex("core.foot-l", 3, 20),
            ex("core.tuck-l", 3, 15),
            ex("core.one-leg-l", 3, 10),
            ex("core.l-sit", 3, 10),
            hold("L-sit (long)", 3, 30, "Legs level, toes pointed, shoulders down."),
            ex("core.ring-l", 3, 15),
            hold("V-sit (45°)", 3, 5, "Lift your feet above hip height. Push tall and lean back."),
            ex("core.v-sit", 3, 5),
        ),
    ),
    Skill(
        "crow", "Crow → elbow lever", Tier.FOUNDATION, g("mp"),
        "Your first arm balances. Teaches you to lean over your hands, which planche needs later.",
        "Push-up 3×10.",
        listOf(
            hold("Frog stand", 3, 20, "Knees resting on your elbows, lean forward until your feet lift."),
            hold("Crow pose", 3, 20, "Knees on the backs of your upper arms, arms straighter."),
            hold("Elbow lever, one leg tucked", 3, 10, "Elbows in your hips, lean forward, body horizontal."),
            hold("Elbow lever on parallettes", 3, 15, "Both legs straight, body like a plank."),
            hold("One-hand elbow lever", 3, 5, side = true),
        ),
    ),
    Skill(
        "frontlever", "Front lever", Tier.INTERMEDIATE, g("b"),
        "Hang horizontal under the bar, face up. Your doorway works: your body extends through it.",
        "8 pull-ups, hollow hold 3×30s.",
        listOf(
            ex("pull.scap", 3, 10),
            hold("Tuck front lever", 3, 15, "Knees to chest, back rounded, arms straight, hips level with your head."),
            hold("Advanced tuck front lever", 3, 15, "Back flat, hips at 90°, knees in front of hips."),
            hold("One-leg front lever", 3, 10, "One leg straight, one tucked. Switch every set.", side = true),
            hold("Straddle front lever", 3, 10, "Legs wide and straight, body flat."),
            hold("Half-lay front lever", 3, 8, "Hips open, knees bent, feet behind you."),
            hold("Full front lever", 3, 5, "Legs together, one straight line from shoulders to toes."),
            hold("Full front lever (long)", 3, 15),
        ),
    ),
    Skill(
        "backlever", "Back lever", Tier.INTERMEDIATE, g("r"),
        "Hang horizontal face down. Use the rings: they hang low enough for your legs to pass through the doorway.",
        "Skin the cat 3×3. Build up slowly: your biceps tendons need time.",
        listOf(
            ex("core.skin-the-cat", 3, 5),
            ex("mob.german-hang", 3, 30),
            hold("Tuck back lever", 3, 15, "From German hang, lift your hips until your back is horizontal."),
            hold("Advanced tuck back lever", 3, 15, "Back flat, hips open to 90°."),
            hold("One-leg back lever", 3, 10, side = true),
            hold("Straddle back lever", 3, 10),
            hold("Half-lay back lever", 3, 10),
            hold("Full back lever", 3, 10, "Body straight, squeeze glutes, look forward."),
        ),
    ),
    Skill(
        "planche", "Planche", Tier.ADVANCED, g("pm"),
        "Hold your body horizontal on straight arms, feet off the floor. Use parallettes to save your wrists.",
        "30 push-ups, 10 dips, crow 3×20s. Straight arms always: bent arms don't count.",
        listOf(
            hold("Planche lean", 3, 30, "Push-up position, lean forward until shoulders are well past your hands."),
            hold("Frog stand (straight arms)", 3, 10, "Knees on elbows but arms locked."),
            hold("Tuck planche", 3, 10, "Knees tucked, back rounded, feet off the floor."),
            hold("Advanced tuck planche", 3, 10, "Back flat, hips level with shoulders."),
            hold("One-leg planche", 3, 8, side = true),
            hold("Straddle planche", 3, 8, "Legs wide and straight."),
            hold("Full planche", 3, 5, "Legs together. The big one."),
        ),
    ),
    Skill(
        "oapull", "One-arm pull-up", Tier.ADVANCED, g("br"),
        "A full chin-up on one arm.",
        "15 pull-ups, archer pull-up 3×5 per side.",
        listOf(
            ex("pull.oa-hang", 3, 15),
            ex("pull.archer", 3, 5),
            ex("pull.typewriter", 3, 3),
            reps("Assisted one-arm pull-up (ring at chest)", 3, 3, "The other hand holds a ring at chest height.", side = true),
            reps("Assisted one-arm pull-up (ring at waist)", 3, 3, "Ring lower = less help.", side = true),
            ex("pull.oa-flexed", 3, 10),
            ex("pull.oa-negative", 3, 3),
            reps("One-arm chin-up", 1, 1, side = true),
            reps("One-arm chin-up (sets)", 3, 3, side = true),
        ),
    ),
    Skill(
        "oapush", "One-arm push-up", Tier.INTERMEDIATE, g("r"),
        "A full push-up on one arm.",
        "25 push-ups, archer push-up 3×8 per side.",
        listOf(
            ex("push.oa-incline-high", 3, 8),
            ex("push.oa-incline-low", 3, 8),
            ex("push.oa-negative", 3, 5),
            ex("push.oa", 3, 5),
            ex("push.oa-feet-together", 3, 5),
        ),
    ),
    Skill(
        "pistol", "Pistol squat", Tier.FOUNDATION, g("r"),
        "A full squat on one leg.",
        "20 bodyweight squats.",
        listOf(
            ex("legs.squat-hold", 3, 60),
            ex("legs.cossack", 3, 8),
            ex("legs.ring-pistol", 3, 8),
            ex("legs.pistol-box", 3, 5),
            ex("legs.pistol", 3, 5),
            reps("Pistol squat (10)", 3, 10, side = true),
            ex("legs.shrimp", 3, 5),
        ),
    ),
    Skill(
        "bridge", "Bridge", Tier.FOUNDATION, g("mw"),
        "A full back bend on straight arms. Great for shoulders and spine health.",
        "None.",
        listOf(
            hold("Glute bridge hold", 3, 30),
            hold("Table-top", 3, 30, "Hands behind you, lift hips until your body is flat like a table."),
            hold("Head bridge", 3, 15, "Bridge with the top of your head lightly on the mat."),
            hold("Full bridge", 3, 15, "Push up onto hands and feet."),
            hold("Full bridge, straight arms and legs", 3, 30),
            reps("Wall walk down to bridge", 3, 3, "Back to the wall, walk your hands down it into a bridge."),
        ),
    ),
    Skill(
        "rope", "Jump rope", Tier.FOUNDATION, g("j"),
        "Rope skills and conditioning. Doesn't compete with strength skills.",
        "None. Check your ceiling height.",
        listOf(
            ex("rope.basic", 3, 60),
            ex("rope.alt", 3, 60),
            hold("Continuous skipping", 1, 600, "10 minutes without stopping, any style."),
            ex("rope.criss-cross", 3, 10),
            reps("Double-unders (in a row)", 1, 10, "Count consecutive double-unders."),
            reps("Double-unders (30 unbroken)", 1, 30),
            reps("Double-unders (100 unbroken)", 1, 100),
            ex("rope.triple-under", 1, 5),
        ),
    ),
    Skill(
        "rings", "Ring support", Tier.INTERMEDIATE, g("r"),
        "Strength and stability on the rings.",
        "Parallette support 3×30s.",
        listOf(
            ex("oh.ring-support", 3, 30),
            ex("oh.rto-support", 3, 30),
            ex("oh.ring-dip", 3, 10),
            ex("oh.rto-dip", 3, 8),
            ex("core.ring-l", 3, 15),
            ex("oh.bulgarian-dip", 3, 5),
        ),
    ),
)

private val skillMap by lazy { Skills.associateBy { it.id } }

fun skill(id: String): Skill? = skillMap[id]
