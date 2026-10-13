package model.sync

import android.content.Context
import androidx.work.*
import com.google.gson.Gson
import services.PreferenceCookiesStorage
import java.util.concurrent.TimeUnit

/**Handles enqueuing push sync jobs.
 * @param cookieStorage Used to check the user is signed in.
 *  */
abstract class SyncManager(
    val context: Context,
    protected val cookieStorage: PreferenceCookiesStorage
) {
    protected val workManager =  WorkManager.getInstance(context)
    protected val gson = Gson()

    protected val syncConstraints
        get() = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()


    protected suspend inline fun <reified W: ListenableWorker> pushSync(json: String) {
        // If the user has at authenticated on the server.
        if(cookieStorage.hasUserSession()) {
            workManager.enqueue(
                OneTimeWorkRequestBuilder<W>()
                    .setBackoffCriteria(
                        BackoffPolicy.EXPONENTIAL,
                        60,
                        TimeUnit.SECONDS
                    )
                    .setInputData(
                        Data.Builder().putString("json", json).build()
                    )
                    .setConstraints(syncConstraints)
                    .build()
            )
        }
    }
}