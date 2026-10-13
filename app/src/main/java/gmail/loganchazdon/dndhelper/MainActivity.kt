package gmail.loganchazdon.dndhelper

//import androidx.datastore.kt.core.DataStore
//import androidx.datastore.kt.preferences.core.Preferences
//import androidx.datastore.kt.preferences.preferencesDataStore
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import model.sync.PullSyncManager
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject
import ui.RootView
import ui.theme.DnDHelperTheme


@ExperimentalComposeUiApi
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalFoundationApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            DnDHelperTheme(settingsViewModel = koinViewModel()) {
                RootView()
            }

            // Start the pull sync.
            val pullSyncManager = koinInject<PullSyncManager>()
            LaunchedEffect(null) {
                pullSyncManager.sync()
            }
        }
    }
}



@OptIn(ExperimentalFoundationApi::class)
@ExperimentalComposeUiApi
@Composable
fun DefaultPreview() {
    DnDHelperTheme {
        RootView()
    }
}