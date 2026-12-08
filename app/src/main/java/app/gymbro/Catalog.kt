package app.gymbro

/** Movement patterns, used for library filters and the push/pull balance check. */
enum class Pattern(val label: String) {
    PUSH("Push"),
    OVERHEAD("Overhead & dips"),
    PULL("Pull-ups"),
    ROW("Rows"),
    CORE("Core"),
    LEGS("Legs"),
    CARDIO("Cardio"),
    MOBILITY("Mobility"),
    SKILL("Skills"),
}

enum class Gear(val code: Char, val label: String) {
    BAR('b', "Pull-up bar"),
    RINGS('r', "Rings"),
    PARALLETTES('p', "Parallettes"),
    MAT('m', "Mat"),
    WALL('w', "Wall"),
    ROPE('j', "Jump rope"),
}

data class Exercise(
    val id: String,
    val name: String,
    val pattern: Pattern,
    val difficulty: Int,
    /** Holds are logged in seconds, everything else in reps. */
    val timed: Boolean,
    /** Values are per side (left and right each do the number). */
    val perSide: Boolean,
    val gear: List<Gear>,
    val cues: String,
)

/** An ordered list of exercises from easiest to hardest. Programs ask for "your step" on a chain. */
data class Chain(val id: String, val name: String, val pattern: Pattern, val steps: List<String>)

private fun e(
    id: String,
    name: String,
    pattern: Pattern,
    d: Int,
    gear: String = "",
    cues: String = "",
    time: Boolean = false,
    side: Boolean = false,
) = Exercise(id, name, pattern, d, time, side, gear.mapNotNull { c -> Gear.entries.firstOrNull { it.code == c } }, cues)

private val P = Pattern.PUSH
private val O = Pattern.OVERHEAD
private val U = Pattern.PULL
private val R = Pattern.ROW
private val C = Pattern.CORE
private val L = Pattern.LEGS
private val K = Pattern.CARDIO
private val M = Pattern.MOBILITY

/** Everything that works with a doorway bar, rings, low parallettes, a mat, a wall and a jump rope. */
internal val BaseExercises: List<Exercise> = listOf(
    // ---- Push ----
    e("push.incline-high", "Incline push-up (rings at hip height)", P, 1, "r", "Body straight like a plank. Rings under your shoulders. Lower the rings to make it harder."),
    e("push.incline-low", "Incline push-up (rings at knee height)", P, 2, "r", "Squeeze glutes and abs so your hips don't sag."),
    e("push.knee", "Knee push-up", P, 2, "m", "Hips stay in line with knees and shoulders. Chest to the floor."),
    e("push.pushup", "Push-up", P, 3, "", "Elbows about 45° from your body. Chest touches the floor, push the floor away at the top."),
    e("push.pb-deep", "Deep parallette push-up", P, 4, "p", "Let your chest sink below your hands. Control the bottom."),
    e("push.diamond", "Diamond push-up", P, 4, "", "Hands together under your chest. Elbows brush your ribs."),
    e("push.ring", "Ring push-up", P, 5, "r", "Rings at floor height. Keep them close to your body and turn them out at the top."),
    e("push.decline", "Decline push-up (feet on parallettes)", P, 5, "p", "Feet up, body straight. More shoulder and upper chest."),
    e("push.archer", "Archer push-up", P, 6, "", "Wide hands. Lower toward one hand while the other arm stays straight.", side = true),
    e("push.rto", "RTO ring push-up", P, 6, "r", "Rings turned out the whole rep, thumbs pointing away from your body."),
    e("push.pppu", "Pseudo-planche push-up", P, 7, "p", "Hands by your waist, lean forward until shoulders pass your hands. Keep the lean through every rep."),
    e("push.ring-archer", "Ring archer push-up", P, 7, "r", "One arm works, the other slides out straight on its ring.", side = true),
    e("push.ring-pppu", "Ring pseudo-planche push-up", P, 8, "r", "Rings by your hips, big forward lean, turn the rings out at the top."),
    e("push.tuck-planche-pu", "Tuck planche push-up", P, 9, "p", "From a tuck planche, lower and press back up without touching the floor."),
    e("push.oa-incline-high", "Incline one-arm push-up (ring high)", P, 5, "r", "Wide stance, hips square to the floor, free hand behind your back.", side = true),
    e("push.oa-incline-low", "Incline one-arm push-up (ring low)", P, 6, "r", "Lower the ring a notch at a time.", side = true),
    e("push.oa-assisted", "Assisted one-arm push-up", P, 7, "p", "Working hand on the floor, assisting hand on a parallette. Push mostly with the working arm.", side = true),
    e("push.oa-negative", "One-arm push-up negative", P, 7, "", "Lower for 3–5 seconds on one arm, reset on two.", side = true),
    e("push.oa", "One-arm push-up", P, 8, "", "Feet wide, body tight, chest to fist height.", side = true),
    e("push.oa-feet-together", "One-arm push-up, feet together", P, 9, "", "No wide base: fight the twist with your whole body.", side = true),
    e("push.wide", "Wide push-up", P, 3, "", "Hands wider than shoulders. More chest."),
    e("push.scap", "Scapular push-up", P, 1, "", "Arms straight. Let your chest sink between your shoulder blades, then push them apart."),
    e("push.plyo", "Clap push-up", P, 6, "m", "Explode up, clap, land with soft elbows."),
    e("push.typewriter", "Typewriter push-up", P, 7, "", "At the bottom, slide side to side over each hand.", side = true),
    e("push.ring-fly", "Ring fly", P, 6, "r", "Arms nearly straight, open slowly, squeeze back together. Rings higher = easier."),
    e("push.ring-triceps", "Ring triceps extension", P, 4, "r", "Lean into the rings, bend only at the elbows, forehead toward the rings."),
    e("push.bottom-hold", "Push-up bottom hold", P, 2, "", "Hold an inch above the floor, elbows tucked.", time = true),

    // ---- Overhead & dips ----
    e("oh.pike", "Pike push-up", O, 3, "", "Hips high. Lower your head in front of your hands to make a triangle."),
    e("oh.pb-pike", "Parallette pike push-up", O, 4, "p", "Hands on parallettes so your head can go below hand height."),
    e("oh.elevated-pike", "Elevated pike push-up (feet on parallettes)", O, 5, "p", "Feet up, hips stacked over shoulders."),
    e("oh.wall-pike-hold", "Wall pike hold", O, 5, "w", "Walk your feet up the wall into an L-shape. Shoulders over hands, push tall.", time = true),
    e("oh.wall-pike", "Wall pike push-up", O, 6, "w", "Feet on the wall, body in an L. Almost a handstand push-up."),
    e("oh.hspu-negative", "Wall handstand push-up negative", O, 6, "w", "Kick up to the wall, lower for 3–5 seconds, come down and repeat."),
    e("oh.hspu-partial", "Wall handstand push-up (partial)", O, 6, "w", "Lower to a folded towel or cushion, press back up."),
    e("oh.hspu", "Wall handstand push-up", O, 7, "w", "Head lightly touches the mat. Keep the elbows in front, not flared."),
    e("oh.hspu-deficit", "Deficit wall handstand push-up", O, 8, "wp", "Hands on parallettes, lower until shoulders reach hand height."),
    e("oh.hspu-free", "Freestanding handstand push-up", O, 9, "m", "No wall. Balance while you lower and press."),
    e("oh.pb-support", "Parallette support hold", O, 1, "p", "Arms locked, shoulders pushed down away from your ears.", time = true),
    e("oh.bench-dip-bent", "Parallette dip (knees bent)", O, 2, "p", "Hands on parallettes behind you, feet on the floor. Lower until elbows reach 90°."),
    e("oh.bench-dip", "Parallette dip (legs straight)", O, 3, "p", "Same as bent-knee, but legs straight out."),
    e("oh.ring-support", "Ring support hold", O, 3, "r", "Arms locked, rings pressed to your sides, body still.", time = true),
    e("oh.ring-dip-negative", "Ring dip negative", O, 4, "r", "Start at the top, lower for 3–5 seconds."),
    e("oh.ring-dip-assisted", "Feet-assisted ring dip", O, 4, "r", "Rings low, feet on the floor helping as little as possible."),
    e("oh.ring-dip", "Ring dip", O, 6, "r", "Shoulders go below elbows. Keep the rings close to your body."),
    e("oh.rto-support", "RTO ring support hold", O, 6, "r", "Rings turned out 45° or more.", time = true),
    e("oh.rto-dip", "RTO ring dip", O, 7, "r", "Turn the rings out at the top of every rep."),
    e("oh.bulgarian-dip", "Bulgarian ring dip", O, 8, "r", "Let the rings go wide at the bottom, then press them back in."),
    e("oh.lsit-dip", "Ring L-sit dip", O, 8, "r", "Dip while holding your legs in an L."),

    // ---- Pull-ups ----
    e("pull.dead-hang", "Dead hang", U, 1, "b", "Relaxed, full grip. Great for grip and shoulders.", time = true),
    e("pull.active-hang", "Active hang", U, 1, "b", "Arms straight, pull your shoulders down away from your ears.", time = true),
    e("pull.scap", "Scapular pull-up", U, 2, "b", "Arms stay straight. Pull shoulders down and back, lift your body a few cm."),
    e("pull.ring-assisted", "Ring-assisted pull-up", U, 2, "r", "Rings low, feet on the floor. Pull with your arms, legs only help."),
    e("pull.flexed-hang", "Flexed-arm hang", U, 3, "b", "Chin over the bar, hold.", time = true),
    e("pull.negative", "Pull-up negative", U, 3, "b", "Jump to the top, lower for 5 seconds to a dead hang."),
    e("pull.chin", "Chin-up", U, 4, "b", "Palms toward you. Chin over the bar, full hang at the bottom."),
    e("pull.pullup", "Pull-up", U, 5, "b", "Palms away. Start from a dead hang, chin over the bar."),
    e("pull.ring", "Ring pull-up", U, 5, "r", "Start with palms facing each other, let the rings rotate. Easy on the elbows."),
    e("pull.c2b", "Chest-to-bar pull-up", U, 6, "b", "Pull until your chest touches. Your bar sticks out a bit, so watch your head on the frame."),
    e("pull.wide", "Wide pull-up", U, 6, "b", "Hands well outside shoulders."),
    e("pull.lsit", "L-sit pull-up", U, 7, "b", "Hold your legs in an L for the whole set."),
    e("pull.archer", "Archer pull-up", U, 7, "b", "Pull toward one hand, the other arm goes straight.", side = true),
    e("pull.typewriter", "Typewriter pull-up", U, 8, "b", "At the top, slide side to side along the bar.", side = true),
    e("pull.oa-hang", "One-arm dead hang", U, 4, "b", "Other hand ready to catch. Shoulder engaged, not hanging off the joint.", time = true, side = true),
    e("pull.oa-scap", "One-arm scapular pull", U, 5, "b", "Straight arm, pull your shoulder down.", side = true),
    e("pull.oa-assisted", "Assisted one-arm pull-up", U, 8, "br", "One hand on the bar, the other on a ring that helps. Lower the ring over time.", side = true),
    e("pull.oa-flexed", "One-arm flexed hang", U, 8, "b", "Hold at the top on one arm.", time = true, side = true),
    e("pull.oa-negative", "One-arm pull-up negative", U, 8, "b", "Lower for 5 seconds on one arm.", side = true),
    e("pull.oa", "One-arm chin-up", U, 10, "b", "The big one.", side = true),
    e("pull.commando", "Commando pull-up", U, 6, "b", "Hands close and staggered, head goes to alternate sides.", side = true),
    e("pull.explosive", "Explosive ring pull-up", U, 7, "r", "Pull as high and fast as you can. On rings so you don't hit the door frame."),
    e("pull.false-grip-hang", "False-grip hang", U, 4, "r", "Wrist over the ring, palm on top.", time = true),
    e("pull.false-grip", "False-grip pull-up", U, 6, "r", "Keep the false grip, rings to your sternum."),
    e("pull.face-pull", "Ring face pull", U, 3, "r", "Lean back, pull the rings to your forehead, elbows high."),
    e("pull.curl", "Ring biceps curl", U, 3, "r", "Elbows stay up and still, curl the rings to your forehead."),
    e("pull.shrug", "Hanging scapular shrug", U, 2, "b", "Small, slow reps."),

    // ---- Rows ----
    e("row.45", "Ring row (45°, knees bent)", R, 1, "r", "Body straight from head to knees, pull rings to your ribs."),
    e("row.30", "Ring row (30°, legs straight)", R, 2, "r", "Walk your feet forward to get more horizontal."),
    e("row.flat", "Ring row (horizontal)", R, 3, "r", "Body parallel to the floor, chest to the rings."),
    e("row.elevated", "Ring row (feet on parallettes)", R, 4, "rp", "Feet up, body flat."),
    e("row.wide", "Wide ring row", R, 4, "r", "Elbows out, pull to your chest. Upper back and rear delts."),
    e("row.archer", "Archer ring row", R, 6, "r", "One arm pulls, the other stays straight out to the side.", side = true),
    e("row.tuck-fl", "Tuck front lever row", R, 6, "b", "Hold a tuck front lever and row your hips to the bar."),
    e("row.oa", "One-arm ring row", R, 7, "r", "Don't let your body twist.", side = true),
    e("row.adv-tuck-fl", "Advanced tuck front lever row", R, 7, "b", "Back flat in the advanced tuck, pull to the bar."),
    e("row.straddle-fl", "Straddle front lever row", R, 9, "b", "Legs wide, body flat."),

    // ---- Core ----
    e("core.dead-bug", "Dead bug", C, 1, "m", "Lower back glued to the mat. Opposite arm and leg go out.", side = true),
    e("core.tuck-hollow", "Tuck hollow hold", C, 1, "m", "Knees to chest, shoulders and feet off the mat, back flat.", time = true),
    e("core.one-leg-hollow", "One-leg hollow hold", C, 2, "m", "One leg straight and low, the other tucked.", time = true),
    e("core.hollow", "Hollow body hold", C, 3, "m", "Arms overhead, legs straight and low, lower back pressed into the mat.", time = true),
    e("core.hollow-rocks", "Hollow rocks", C, 4, "m", "Rock in a hollow shape without losing it."),
    e("core.ring-fallout", "Ring fallout", C, 5, "r", "Rings low, arms straight, let them drift forward, pull back with your abs."),
    e("core.body-saw", "Ring body saw", C, 6, "r", "Feet in rings, forearm plank, rock forward and back."),
    e("core.knee-raise", "Hanging knee raise", C, 2, "b", "No swinging. Knees to hip height."),
    e("core.tuck-raise", "Hanging tuck raise", C, 3, "b", "Knees to chest, curl the pelvis up."),
    e("core.leg-raise", "Hanging leg raise", C, 5, "b", "Straight legs to 90°."),
    e("core.t2b", "Toes-to-bar", C, 6, "b", "Strict, toes touch the bar. Mind the door frame."),
    e("core.hanging-l", "Hanging L-hold", C, 6, "b", "Hang with straight legs at 90°.", time = true),
    e("core.t2r", "Toes-to-rings (slow lower)", C, 7, "r", "Toes to the rings, lower for 3 seconds."),
    e("core.skin-the-cat", "Skin the cat", C, 5, "r", "Tuck and roll back through the rings until you hang behind, then return. Slow."),
    e("core.compression", "Seated pike compression lift", C, 2, "m", "Hands beside your knees, lift your heels with straight legs."),
    e("core.foot-l", "Foot-supported L-sit", C, 2, "p", "Heels on the floor, hips lifted, arms locked.", time = true),
    e("core.tuck-l", "Tuck L-sit", C, 3, "p", "Knees to chest, hips off the floor.", time = true),
    e("core.one-leg-l", "One-leg L-sit", C, 4, "p", "One leg straight, one tucked. Switch.", time = true, side = true),
    e("core.l-sit", "L-sit", C, 5, "p", "Legs straight and level, toes pointed, shoulders down.", time = true),
    e("core.ring-l", "Ring L-sit", C, 6, "r", "L-sit on rings, rings by your hips.", time = true),
    e("core.v-sit", "V-sit", C, 8, "p", "Feet above your hips. Push tall and lean back.", time = true),
    e("core.plank", "Plank", C, 1, "m", "Straight line from head to heels, squeeze glutes.", time = true),
    e("core.side-plank", "Side plank", C, 2, "m", "Hips high, body in one line.", time = true, side = true),
    e("core.arch", "Arch hold (superman)", C, 2, "m", "Lie face down, lift arms, chest and legs.", time = true),
    e("core.arch-rocks", "Arch rocks", C, 3, "m", "Rock in the arch shape."),
    e("core.v-up", "V-up", C, 4, "m", "Touch hands to feet at the top."),
    e("core.ring-plank", "Ring plank", C, 4, "r", "Straight-arm plank on low rings. Don't let them wobble.", time = true),
    e("core.ring-tuck", "Ring knee tuck", C, 4, "r", "Feet in rings, plank, pull knees to chest."),
    e("core.ring-pike", "Ring pike", C, 6, "r", "Feet in rings, plank, pike hips up with straight legs."),

    // ---- Legs ----
    e("legs.ring-squat", "Ring-assisted squat", L, 1, "r", "Hold the rings for balance, sit deep."),
    e("legs.squat", "Bodyweight squat", L, 2, "", "Knees track over toes, hips below knees."),
    e("legs.pause-squat", "Pause squat", L, 3, "", "3-second pause at the bottom."),
    e("legs.split-squat", "Split squat", L, 3, "", "Back knee to the floor, front shin vertical.", side = true),
    e("legs.cossack", "Cossack squat", L, 4, "", "Wide stance, sit into one leg, other leg straight.", side = true),
    e("legs.ring-bulgarian", "Ring Bulgarian split squat", L, 5, "r", "Back foot in a low ring. Sink straight down.", side = true),
    e("legs.ring-pistol", "Ring-assisted pistol", L, 5, "r", "Hold rings, one leg out front, use arms as little as possible.", side = true),
    e("legs.pistol-box", "Pistol to stacked parallettes", L, 6, "p", "Sit to the parallettes on one leg, stand back up.", side = true),
    e("legs.pistol", "Pistol squat", L, 7, "", "Full depth on one leg, other leg straight in front.", side = true),
    e("legs.pistol-pause", "Paused pistol", L, 8, "", "3 seconds at the bottom.", side = true),
    e("legs.jump-pistol", "Jumping pistol", L, 9, "", "Explode up from the bottom of a pistol.", side = true),
    e("legs.ring-reverse-lunge", "Ring-assisted reverse lunge", L, 2, "r", "Hold the rings, step back, knee to the mat.", side = true),
    e("legs.shrimp-beginner", "Beginner shrimp squat", L, 4, "m", "Back knee to the mat, hands help with balance.", side = true),
    e("legs.shrimp", "Shrimp squat", L, 6, "m", "Hold your back foot, knee touches the mat.", side = true),
    e("legs.shrimp-adv", "Advanced shrimp squat", L, 8, "m", "Knee touches without the toes touching.", side = true),
    e("legs.glute-bridge", "Glute bridge", L, 1, "m", "Push through heels, squeeze glutes at the top."),
    e("legs.sl-bridge", "Single-leg glute bridge", L, 2, "m", "One leg up, hips stay level.", side = true),
    e("legs.hip-thrust", "Hip thrust (shoulders on parallettes)", L, 3, "p", "Shoulders on parallettes, drive hips up."),
    e("legs.sl-hip-thrust", "Single-leg hip thrust", L, 4, "p", "One leg, hips level.", side = true),
    e("legs.ring-curl", "Ring hamstring curl", L, 5, "r", "Heels in rings, hips up, pull heels to your butt."),
    e("legs.ring-curl-slow", "Ring hamstring curl (slow lower)", L, 6, "r", "Curl in, then 4 seconds to straighten."),
    e("legs.sl-ring-curl", "Single-leg ring curl", L, 7, "r", "One heel in both rings or one ring, hips stay up.", side = true),
    e("legs.sl-ring-curl-slow", "Single-leg ring curl (slow lower)", L, 8, "r", "4-second lowering on one leg.", side = true),
    e("legs.lunge", "Reverse lunge", L, 2, "", "Step back, knee to the floor.", side = true),
    e("legs.jump-squat", "Jump squat", L, 4, "", "Land soft and go straight into the next rep."),
    e("legs.skater", "Skater squat", L, 6, "", "Back knee touches the floor behind you.", side = true),
    e("legs.sissy", "Ring sissy squat", L, 5, "r", "Hold the rings, knees forward, lean back."),
    e("legs.wall-sit", "Wall sit", L, 2, "w", "Thighs parallel to the floor, back flat on the wall.", time = true),
    e("legs.calf", "Calf raise", L, 2, "p", "Balls of feet on a parallette, full stretch and squeeze."),
    e("legs.sl-calf", "Single-leg calf raise", L, 4, "p", "One foot on a parallette, hold the wall for balance.", side = true),
    e("legs.tib-raise", "Tibialis raise", L, 2, "w", "Back against the wall, feet forward, lift your toes."),
    e("legs.copenhagen", "Copenhagen plank", L, 5, "r", "Top foot in a low ring, side plank, bottom leg off the floor.", time = true, side = true),
    e("legs.squat-hold", "Deep squat hold", L, 1, "", "Heels down, chest up, relax at the bottom.", time = true),

    // ---- Cardio ----
    e("rope.basic", "Jump rope: basic bounce", K, 1, "j", "Small hops, turn the rope with your wrists.", time = true),
    e("rope.alt", "Jump rope: alternate foot", K, 2, "j", "Running step over the rope.", time = true),
    e("rope.boxer", "Jump rope: boxer skip", K, 2, "j", "Shift weight side to side. Good for long rounds.", time = true),
    e("rope.high-knees", "Jump rope: high knees", K, 3, "j", "Drive the knees to hip height.", time = true),
    e("rope.side", "Jump rope: side-to-side", K, 3, "j", "Hop left and right over an imaginary line.", time = true),
    e("rope.single-leg", "Jump rope: single-leg hops", K, 5, "j", "Calves and ankles.", time = true, side = true),
    e("rope.criss-cross", "Jump rope: criss-cross", K, 5, "j", "Cross your arms on every other jump."),
    e("rope.double-under", "Jump rope: double-under", K, 6, "j", "Jump a bit higher, flick the wrists fast: two turns per jump."),
    e("rope.triple-under", "Jump rope: triple-under", K, 9, "j", "Three turns per jump."),
    e("cardio.burpee", "Burpee", K, 4, "", "Chest to the floor, jump and clap overhead."),
    e("cardio.burpee-pullup", "Burpee pull-up", K, 6, "b", "Burpee, then jump straight up into a pull-up."),
    e("cardio.climber", "Mountain climber", K, 2, "", "Hips low, fast knees.", time = true),
    e("cardio.bear-crawl", "Bear crawl", K, 3, "m", "Knees an inch off the floor, crawl forward and back.", time = true),
    e("cardio.crab", "Crab walk", K, 2, "m", "Hips up, walk on hands and feet.", time = true),
    e("cardio.jacks", "Jumping jacks", K, 1, "", "Easy pace to warm up.", time = true),
    e("cardio.squat-thrust", "Squat thrust", K, 3, "", "Burpee without the push-up and jump."),

    // ---- Mobility ----
    e("mob.wrists", "Wrist prep", M, 1, "m", "Circles, then rock on palms, fingers and the backs of your hands. Do it before any push day.", time = true),
    e("mob.dislocates", "Towel shoulder dislocates", M, 1, "", "Wide grip on a towel, arms straight, over your head and behind."),
    e("mob.german-hang", "German hang", M, 3, "r", "From skin the cat, hang behind the rings. Feel the stretch in your shoulders.", time = true),
    e("mob.cat-cow", "Cat-cow", M, 1, "m", "Slow, move one vertebra at a time."),
    e("mob.t-spine", "Thoracic rotation (open book)", M, 1, "m", "Lying on your side, open the top arm to the other side.", side = true),
    e("mob.bridge", "Bridge", M, 3, "m", "Push through hands and feet, open the shoulders.", time = true),
    e("mob.pike-stretch", "Pike stretch", M, 1, "m", "Seated, legs straight, fold from the hips.", time = true),
    e("mob.pancake", "Pancake stretch", M, 2, "m", "Legs wide, fold forward with a flat back.", time = true),
    e("mob.couch", "Couch stretch", M, 2, "w", "Back knee on the mat, shin up the wall. Hip flexors.", time = true, side = true),
    e("mob.90-90", "90/90 hip switches", M, 1, "m", "Sit tall, rotate both knees side to side."),
    e("mob.passive-hang", "Passive hang", M, 1, "b", "Fully relax and let your spine decompress.", time = true),
    e("mob.external-rotation", "Ring external rotation", M, 2, "r", "Face pull, then rotate the hands up. Rotator cuff."),
    e("mob.lat-stretch", "Lat stretch on parallettes", M, 1, "pm", "Kneel, hands on parallettes, sink your chest.", time = true),
)

/** The progression chains. Index 0 is easiest. */
val Chains: List<Chain> = listOf(
    Chain("push", "Push-ups", P, listOf(
        "push.incline-high", "push.incline-low", "push.knee", "push.pushup", "push.pb-deep", "push.diamond", "push.ring",
        "push.decline", "push.archer", "push.rto", "push.pppu", "push.ring-archer", "push.ring-pppu", "push.tuck-planche-pu",
    )),
    Chain("oapush", "One-arm push-up", P, listOf(
        "push.oa-incline-high", "push.oa-incline-low", "push.archer", "push.oa-assisted", "push.oa-negative", "push.oa", "push.oa-feet-together",
    )),
    Chain("pike", "Pike → handstand push-up", O, listOf(
        "oh.pike", "oh.pb-pike", "oh.elevated-pike", "oh.wall-pike", "oh.hspu-negative", "oh.hspu-partial", "oh.hspu", "oh.hspu-deficit", "oh.hspu-free",
    )),
    Chain("dip", "Dips", O, listOf(
        "oh.bench-dip-bent", "oh.bench-dip", "oh.ring-dip-negative", "oh.ring-dip-assisted", "oh.ring-dip", "oh.rto-dip", "oh.bulgarian-dip", "oh.lsit-dip",
    )),
    Chain("pullup", "Pull-ups", U, listOf(
        "pull.scap", "pull.ring-assisted", "pull.negative", "pull.chin", "pull.pullup", "pull.c2b", "pull.lsit", "pull.archer", "pull.typewriter",
    )),
    Chain("oapull", "One-arm pull-up", U, listOf(
        "pull.oa-scap", "pull.archer", "pull.typewriter", "pull.oa-assisted", "pull.oa-negative", "pull.oa",
    )),
    Chain("row", "Rows", R, listOf(
        "row.45", "row.30", "row.flat", "row.elevated", "row.wide", "row.archer", "row.tuck-fl", "row.oa", "row.adv-tuck-fl", "row.straddle-fl",
    )),
    Chain("hollow", "Hollow body", C, listOf(
        "core.tuck-hollow", "core.one-leg-hollow", "core.hollow", "core.hollow-rocks", "core.ring-fallout", "core.body-saw",
    )),
    Chain("hanging", "Hanging core", C, listOf(
        "core.knee-raise", "core.tuck-raise", "core.leg-raise", "core.t2b", "core.t2r",
    )),
    Chain("lsit", "L-sit", C, listOf(
        "core.foot-l", "core.tuck-l", "core.one-leg-l", "core.l-sit", "core.ring-l", "core.v-sit",
    )),
    Chain("squat", "Squat → pistol", L, listOf(
        "legs.ring-squat", "legs.squat", "legs.pause-squat", "legs.split-squat", "legs.cossack", "legs.ring-bulgarian",
        "legs.ring-pistol", "legs.pistol-box", "legs.pistol", "legs.pistol-pause", "legs.jump-pistol",
    )),
    Chain("shrimp", "Shrimp squat", L, listOf(
        "legs.ring-reverse-lunge", "legs.shrimp-beginner", "legs.shrimp", "legs.shrimp-adv",
    )),
    Chain("hinge", "Hamstrings & glutes", L, listOf(
        "legs.glute-bridge", "legs.sl-bridge", "legs.hip-thrust", "legs.sl-hip-thrust", "legs.ring-curl", "legs.ring-curl-slow",
        "legs.sl-ring-curl", "legs.sl-ring-curl-slow",
    )),
    Chain("rope", "Jump rope", K, listOf(
        "rope.basic", "rope.alt", "rope.boxer", "rope.high-knees", "rope.side", "rope.single-leg",
    )),
)

/** Base exercises plus one exercise per skill step that isn't already in the library. */
val Exercises: List<Exercise> by lazy {
    BaseExercises + Skills.flatMap { skill ->
    skill.nodes.mapIndexedNotNull { i, node ->
        if (node.exerciseId != null) null
        else Exercise(
            id = skillNodeId(skill.id, i),
            name = node.name,
            pattern = Pattern.SKILL,
            difficulty = (skill.tier.baseDifficulty + i * 6 / skill.nodes.size).coerceIn(1, 10),
            timed = node.timed,
            perSide = node.perSide,
            gear = skill.gear,
            cues = node.cue.ifBlank { skill.summary },
        )
    }
    }
}

private val exerciseMap: Map<String, Exercise> by lazy { Exercises.associateBy { it.id } }
private val chainMap: Map<String, Chain> by lazy { Chains.associateBy { it.id } }

fun exercise(id: String): Exercise? = exerciseMap[id]
fun chain(id: String): Chain? = chainMap[id]

/** Chains this exercise is a step of. */
fun chainsOf(exerciseId: String): List<Chain> = Chains.filter { exerciseId in it.steps }
