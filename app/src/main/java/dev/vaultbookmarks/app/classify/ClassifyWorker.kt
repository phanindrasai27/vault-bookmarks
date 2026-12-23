package dev.vaultbookmarks.app.classify

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import dev.vaultbookmarks.app.Graph
import java.util.concurrent.TimeUnit

/**
 * The queue worker: the thing that makes "categorized later" true rather than a promise.
 *
 * It runs the ladder again over every item that is due - which means a phone that had no key
 * yesterday classifies its backlog the moment a key is saved, and a phone that had no signal
 * classifies the moment it has one. When something is still waiting afterwards, it schedules itself
 * for the earliest next attempt, so nothing depends on the app being opened.
 */
class ClassifyWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val queue = Graph.classifyQueue
        val runner = Graph.classify()
        for (bookmark in runner.drain(Graph.store.all())) {
            Graph.store.upsert(bookmark)
        }
        val next = queue.nextWakeAt()
        if (next != null) {
            ClassifyWork.enqueue(applicationContext, maxOf(0L, next - System.currentTimeMillis()))
        }
        return Result.success()
    }
}

object ClassifyWork {

    private const val WORK = "vault-classify"

    /**
     * A drain now, or at [delayMillis] from now. This is the Retry path too: it needs no repository and
     * no sync, so retrying never depends on GitHub being set up. Unique, so a burst of saves is one run.
     */
    fun enqueue(context: Context, delayMillis: Long = 0L) {
        val request = OneTimeWorkRequestBuilder<ClassifyWorker>()
            // The offline tier needs nothing, so the work is allowed to run without a connection: it
            // can still learn from the text the enricher already stored.
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.NOT_REQUIRED).build())
            .setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(WORK, ExistingWorkPolicy.REPLACE, request)
    }
}
