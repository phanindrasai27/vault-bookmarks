package dev.vaultbookmarks.app.sync

import android.content.Context
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dev.vaultbookmarks.app.Graph
import dev.vaultbookmarks.app.classify.ClassifyWork
import java.util.concurrent.TimeUnit

class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        var outcome = Graph.vaultSync().sync()
        var rounds = 0
        while (outcome.failed == 0 && Graph.store.pending().isNotEmpty() && rounds < 3) {
            outcome = Graph.vaultSync().sync()
            rounds += 1
        }
        Graph.prefs.lastSync = Graph.vaultSync().stampNow()
        Graph.prefs.lastSyncMessage = outcome.message
        // Whatever the classifier could not settle gets its own worker, timed to its next attempt.
        Graph.classifyQueue.nextWakeAt()?.let { next ->
            ClassifyWork.enqueue(applicationContext, maxOf(0L, next - System.currentTimeMillis()))
        }
        return when {
            outcome.failed > 0 && runAttemptCount < 2 -> Result.retry()
            else -> Result.success()
        }
    }
}

object Sync {
    private const val WORK = "vault-sync"

    fun enqueue(context: Context) {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(WORK, ExistingWorkPolicy.KEEP, request)
    }
}
