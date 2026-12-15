package app.gymbro

import android.content.Context
import app.gymbro.widget.GymWidget
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * The one copy of your data in the app process, shared by the screens and the home screen widget,
 * so a set logged from the widget shows up in the app right away (and the other way round).
 */
class Store private constructor(context: Context) {
    private val app = context.applicationContext
    private val repo = Repository(app)
    private val saveLock = Mutex()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val loaded = repo.load()
    private val _state = MutableStateFlow(loaded.migrated())
    val state: StateFlow<AppData> = _state.asStateFlow()

    init {
        // Save right away if loading upgraded the data, so the widget and the file agree.
        if (_state.value !== loaded) scope.launch { saveLock.withLock { repo.save(_state.value) } }
    }

    fun update(change: (AppData) -> AppData) {
        val before = _state.value
        _state.update(change)
        if (_state.value === before) return
        scope.launch {
            saveLock.withLock { repo.save(_state.value) }
            runCatching { GymWidget.refresh(app) }
        }
    }

    companion object {
        @Volatile private var instance: Store? = null

        fun get(context: Context): Store =
            instance ?: synchronized(this) { instance ?: Store(context).also { instance = it } }
    }
}
