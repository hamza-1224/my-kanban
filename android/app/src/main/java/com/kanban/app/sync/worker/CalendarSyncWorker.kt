package com.kanban.app.sync.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kanban.app.sync.auth.TokenStore
import com.kanban.app.sync.engine.SyncEngine
import com.kanban.app.widget.WidgetUpdater
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class CalendarSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val engine: SyncEngine,
    private val widget: WidgetUpdater,
    private val tokenStore: TokenStore,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        if (!tokenStore.isConfigured()) return Result.success()
        val outcome = engine.runOnce()
        widget.refreshNow()
        return if (outcome.isSuccess) Result.success() else Result.retry()
    }
}
