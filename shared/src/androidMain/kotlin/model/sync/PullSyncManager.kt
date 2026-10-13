package model.sync

import android.content.Context
import androidx.work.*
import model.sync.workers.PullSyncWorker
import services.PreferenceCookiesStorage
import java.util.concurrent.TimeUnit

class PullSyncManager(
    context: Context,
    private val cookieStorage: PreferenceCookiesStorage
) {
    private val workManager =  WorkManager.getInstance(context)

    private val syncConstraints
        get() = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)

            .build()

    suspend fun sync(pushLocal: Boolean = false) {
        if(cookieStorage.hasUserSession()) {
            workManager.enqueueUniqueWork(
                "PullSync",
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<PullSyncWorker>()
                    .setInputData(Data.Builder().putBoolean("pushLocal", pushLocal).build())
                    .setConstraints(syncConstraints)
                    .setBackoffCriteria(
                        BackoffPolicy.EXPONENTIAL,
                        60,
                        TimeUnit.SECONDS
                    )
                    .build()
            )
        }
    }
}