package app.gymbro

import kotlinx.serialization.Serializable

/**
 * One line of a workout you made. Exactly one of [chainId], [exerciseId] or [focus] is set:
 * - chainId: your current step on that progression, so it gets harder as you level up
 * - exerciseId: always this exercise
 * - focus: your focus skill (0 = first, 1 = second) at its current step, with that step's own goal
 * The rep range is used for rep exercises and the seconds range for holds.
 */
@Serializable
data class TemplateItem(
    val id: String,
    val chainId: String? = null,
    val exerciseId: String? = null,
    val focus: Int? = null,
    val sets: Int = 3,
    val repLo: Int = 8,
    val repHi: Int = 12,
    val secLo: Int = 20,
    val secHi: Int = 30,
    val rest: Int = 90,
)

/** A workout you made. Your workouts run in order: finishing one makes the next one "up next". */
@Serializable
data class WorkoutTemplate(
    val id: String,
    val name: String,
    val note: String = "",
    val items: List<TemplateItem> = emptyList(),
)

const val WARM_UP = "Warm up first (5–8 min): 2 min easy jump rope, wrist prep, arm and hip circles, 10 scapular push-ups, 10 scapular pull-ups."
