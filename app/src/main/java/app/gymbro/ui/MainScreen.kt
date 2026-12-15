package app.gymbro.ui

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.InsertChart
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.InsertChart
import androidx.compose.material.icons.outlined.SportsGymnastics
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.gymbro.GymViewModel
import app.gymbro.exercise
import app.gymbro.WorkoutTemplate
import app.gymbro.skill
import app.gymbro.skillStep
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

private enum class Tab(val label: String, val icon: ImageVector, val selectedIcon: ImageVector) {
    TODAY("Today", Icons.Outlined.Home, Icons.Filled.Home),
    WORKOUTS("Workouts", Icons.Outlined.Checklist, Icons.Filled.Checklist),
    SKILLS("Skills", Icons.Outlined.SportsGymnastics, Icons.Filled.SportsGymnastics),
    LIBRARY("Library", Icons.Outlined.FitnessCenter, Icons.Filled.FitnessCenter),
    PROGRESS("Progress", Icons.Outlined.InsertChart, Icons.Filled.InsertChart),
}

@Composable
fun MainScreen(vm: GymViewModel) {
    val data by vm.state.collectAsStateWithLifecycle()
    val rest by vm.rest.collectAsStateWithLifecycle()
    val summary by vm.summary.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    var tab by rememberSaveable { mutableStateOf(Tab.TODAY) }
    val lists = Tab.entries.associateWith { rememberLazyListState() }
    var showWorkout by rememberSaveable { mutableStateOf(false) }
    var showTimer by rememberSaveable { mutableStateOf(false) }
    var openSkillId by rememberSaveable { mutableStateOf<String?>(null) }
    var openExerciseId by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<WorkoutTemplate?>(null) }
    var openSessionId by remember { mutableStateOf<String?>(null) }
    var testSkillId by remember { mutableStateOf<String?>(null) }
    var showPlacement by remember { mutableStateOf(false) }
    var confetti by remember { mutableIntStateOf(0) }

    // Rest timer alarm, wherever you are in the app.
    LaunchedEffect(rest) {
        val r = rest ?: return@LaunchedEffect
        val wait = r.endsAt - System.currentTimeMillis()
        if (wait > 0) delay(wait)
        Feedback.done(context, data.sound)
        vm.stopRest()
    }
    // A finished workout closes the workout screen; celebrate unlocks and level-ups.
    LaunchedEffect(summary) {
        val s = summary ?: return@LaunchedEffect
        showWorkout = false
        if (s.unlocks.isNotEmpty() || s.promotions.isNotEmpty()) confetti++
    }
    // Opened from the widget: show the workout.
    val openRequest by vm.openWorkout.collectAsStateWithLifecycle()
    LaunchedEffect(openRequest) {
        if (openRequest > 0 && vm.state.value.active != null) {
            openSkillId = null
            showTimer = false
            showWorkout = true
        }
    }
    LaunchedEffect(data.active == null) {
        if (data.active == null) showWorkout = false
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            val ok = vm.exportTo(uri)
            Toast.makeText(context, if (ok) "Backup saved" else "Backup failed", Toast.LENGTH_SHORT).show()
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val ok = vm.importFrom(uri)
            Toast.makeText(context, if (ok) "Backup restored" else "This file is not a Gymbro backup", Toast.LENGTH_LONG).show()
        }
    }
    val menu = MenuActions(
        onExport = { exportLauncher.launch("gymbro-backup-${LocalDate.now()}.json") },
        onImport = { importLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain")) },
        onPlacement = { showPlacement = true },
        onToggleSound = { vm.setSound(!data.sound) },
    )

    fun open(start: () -> Unit) {
        start()
        showWorkout = true
    }

    fun deleteTemplate(t: WorkoutTemplate) {
        val index = vm.deleteTemplate(t.id)
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val r = snackbar.showSnackbar("\"${t.name}\" deleted", "Undo", duration = SnackbarDuration.Short)
            if (r == SnackbarResult.ActionPerformed) vm.restoreTemplate(t, index)
        }
    }

    fun toggleFocus(id: String) {
        val adding = id !in data.focusSkills
        val dropped = if (adding && data.focusSkills.size >= 2) data.focusSkills.first() else null
        vm.toggleFocus(id)
        if (dropped != null) scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar("Max two focus skills: ${skill(dropped)?.name} was removed", duration = SnackbarDuration.Short)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Cream,
            bottomBar = {
                Column {
                    val active = data.active
                    if (active != null && !showWorkout) {
                        Row(
                            Modifier.fillMaxWidth().background(Flame).clickable { showWorkout = true }.padding(horizontal = 20.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.PlayArrow, null, tint = Color.White)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "${active.title} in progress · tap to continue",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                    NavigationBar(containerColor = Color.White, tonalElevation = 0.dp, modifier = Modifier.softShadow(RoundedCornerShape(0.dp), 16.dp)) {
                        Tab.entries.forEach { t ->
                            NavigationBarItem(
                                selected = tab == t,
                                onClick = {
                                    if (tab == t) scope.launch { lists.getValue(t).animateScrollToItem(0) }
                                    tab = t
                                },
                                icon = { Icon(if (tab == t) t.selectedIcon else t.icon, contentDescription = null) },
                                label = { Text(t.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Flame,
                                    selectedTextColor = Flame,
                                    indicatorColor = FlameSoft,
                                    unselectedIconColor = InkSoft,
                                    unselectedTextColor = InkSoft,
                                ),
                            )
                        }
                    }
                }
            },
        ) { padding ->
            AnimatedContent(
                targetState = tab,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    (slideInHorizontally(tween(300)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(300)))
                        .togetherWith(slideOutHorizontally(tween(300)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(200)))
                },
                label = "tabs",
                modifier = Modifier.padding(bottom = padding.calculateBottomPadding()),
            ) { current ->
                val list = lists.getValue(current)
                when (current) {
                    Tab.TODAY -> TodayScreen(
                        data = data,
                        listState = list,
                        menu = menu,
                        onStartNext = { open(vm::startNext) },
                        onContinue = { showWorkout = true },
                        onFreestyle = { open(vm::startFreestyle) },
                        onTimer = { showTimer = true },
                        onPractice = { id -> open { vm.practiceSkill(id) } },
                        onOpenSkill = { openSkillId = it },
                        onCreateWorkout = { editing = WorkoutTemplate("", "") },
                        onAllWorkouts = { tab = Tab.WORKOUTS },
                        onPlacement = { showPlacement = true },
                    )
                    Tab.WORKOUTS -> WorkoutsScreen(
                        data = data,
                        listState = list,
                        onNew = { editing = WorkoutTemplate("", "") },
                        onEdit = { editing = it },
                        onStart = { t ->
                            if (data.active == null) open { vm.startTemplate(t.id) }
                            else scope.launch { snackbar.showSnackbar("Finish your current workout first") }
                        },
                        onMove = { t, d -> vm.moveTemplate(t.id, d) },
                        onMakeNext = { vm.setNext(it.id) },
                        onDuplicate = { t ->
                            vm.saveTemplate(t.copy(id = "", name = "${t.name} (copy)".take(40), items = t.items.map { it.copy(id = vm.newItemId()) }))
                        },
                        onDelete = { t -> deleteTemplate(t) },
                        onLevel = vm::setLevel,
                        onPlacement = { showPlacement = true },
                    )
                    Tab.SKILLS -> SkillsScreen(data, list, onOpen = { openSkillId = it }, onToggleFocus = ::toggleFocus)
                    Tab.LIBRARY -> LibraryScreen(data, list, onOpen = { openExerciseId = it.id })
                    Tab.PROGRESS -> ProgressScreen(data, list, onOpenSession = { openSessionId = it.id })
                }
            }
        }

        // Skill detail slides in over the tabs.
        val openSkill = openSkillId?.let { skill(it) }
        AnimatedVisibility(
            visible = openSkill != null,
            enter = slideInHorizontally(spring(stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(),
            exit = slideOutHorizontally(tween(250)) { it } + fadeOut(tween(250)),
        ) {
            var shown by remember { mutableStateOf(openSkill) }
            if (openSkill != null) shown = openSkill
            shown?.let { s ->
                SkillDetailScreen(
                    data = data,
                    s = s,
                    onBack = { openSkillId = null },
                    onToggleFocus = { toggleFocus(s.id) },
                    onPractice = { openSkillId = null; open { vm.practiceSkill(s.id) } },
                    onTest = { testSkillId = s.id },
                    onSetDone = { vm.setSkillLevel(s.id, it) },
                )
            }
        }
        BackHandler(enabled = openSkill != null && !showWorkout) { openSkillId = null }

        // The workout covers everything while it's open.
        val active = data.active
        AnimatedVisibility(
            visible = showWorkout && active != null,
            enter = slideInVertically(spring(stiffness = Spring.StiffnessMediumLow)) { it } + fadeIn(),
            exit = slideOutVertically(tween(250)) { it } + fadeOut(tween(250)),
        ) {
            var shown by remember { mutableStateOf(active) }
            if (active != null) shown = active
            shown?.let { s -> WorkoutScreen(data, s, rest, vm, onMinimize = { showWorkout = false }) }
        }
        BackHandler(enabled = showWorkout && active != null) { showWorkout = false }

        editing?.let { t ->
            WorkoutEditorScreen(
                data = data,
                initial = t,
                newItemId = vm::newItemId,
                onSave = { vm.saveTemplate(it); editing = null; tab = Tab.WORKOUTS },
                onDelete = if (t.id.isBlank()) null else ({ editing = null; deleteTemplate(t) }),
                onClose = { editing = null },
            )
        }

        if (showTimer) {
            TimerScreen(
                sound = data.sound,
                onBack = { showTimer = false },
                onLog = { id, rounds, work, started ->
                    vm.logIntervals(id, rounds, work, started)
                    Toast.makeText(context, "Saved to your history", Toast.LENGTH_SHORT).show()
                },
            )
        }

        summary?.let { s ->
            SummaryScreen(s, onAccept = vm::acceptPromotion, onDecline = vm::declinePromotion, onDone = vm::dismissSummary)
            BackHandler { vm.dismissSummary() }
        }

        Confetti(confetti)
        SnackbarHost(
            snackbar,
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(bottom = 88.dp),
        )
    }

    openExerciseId?.let { exercise(it) }?.let { e ->
        ExerciseSheet(
            data = data,
            e = e,
            canAdd = data.active != null,
            onAdd = {
                openExerciseId = null
                open { vm.addExercise(e.id) }
            },
            onSetLevel = { chainId, index ->
                vm.setLevel(chainId, index)
                scope.launch {
                    snackbar.currentSnackbarData?.dismiss()
                    snackbar.showSnackbar("Level set: ${e.name}", duration = SnackbarDuration.Short)
                }
            },
            onDismiss = { openExerciseId = null },
        )
    }
    openSessionId?.let { id -> data.sessions.firstOrNull { it.id == id } }?.let { s ->
        SessionSheet(
            s = s,
            onSaveAsWorkout = {
                openSessionId = null
                val id = vm.saveSessionAsTemplate(s, s.title)
                editing = vm.state.value.templates.firstOrNull { it.id == id }
            },
            onDelete = {
                openSessionId = null
                val index = vm.deleteSession(s.id)
                scope.launch {
                    snackbar.currentSnackbarData?.dismiss()
                    val r = snackbar.showSnackbar("Workout deleted", "Undo", duration = SnackbarDuration.Short)
                    if (r == SnackbarResult.ActionPerformed) vm.restoreSession(s, index)
                }
            },
            onDismiss = { openSessionId = null },
        )
    }
    testSkillId?.let { skill(it) }?.let { s ->
        SkillTestDialog(
            s = s,
            step = data.skillStep(s.id),
            onSave = { values ->
                testSkillId = null
                val passed = vm.logSkillTest(s.id, values)
                if (passed) confetti++
                scope.launch {
                    snackbar.currentSnackbarData?.dismiss()
                    snackbar.showSnackbar(
                        if (passed) "🎉 Step unlocked! On to the next one." else "Saved. Not quite there yet: keep practising!",
                        duration = SnackbarDuration.Short,
                    )
                }
            },
            onDismiss = { testSkillId = null },
        )
    }
    if (showPlacement) {
        PlacementDialog(
            onSave = {
                vm.applyPlacement(it)
                showPlacement = false
                scope.launch { snackbar.showSnackbar("Levels set! Check them in the Workouts tab.", duration = SnackbarDuration.Short) }
            },
            onSkip = { vm.skipPlacement(); showPlacement = false },
            onDismiss = { showPlacement = false },
        )
    }
}
