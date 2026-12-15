package app.gymbro

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import app.gymbro.ui.GymTheme
import app.gymbro.ui.MainScreen
import app.gymbro.widget.GymWidget

class MainActivity : ComponentActivity() {
    private val viewModel: GymViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        // The app always uses its light theme, so system bar icons are always dark.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) handleWidgetIntent(intent)
        setContent {
            GymTheme {
                MainScreen(viewModel)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleWidgetIntent(intent)
    }

    /** Buttons on the home screen widget open the app with one of these actions. */
    private fun handleWidgetIntent(intent: Intent?) {
        when (intent?.action) {
            GymWidget.ACTION_START_NEXT -> {
                viewModel.startNext()
                viewModel.requestOpenWorkout()
            }
            GymWidget.ACTION_OPEN_WORKOUT -> viewModel.requestOpenWorkout()
        }
        intent?.action = null
    }
}
