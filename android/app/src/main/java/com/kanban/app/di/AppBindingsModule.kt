package com.kanban.app.di

import com.kanban.app.sync.SyncTrigger
import com.kanban.app.sync.WorkManagerSyncTrigger
import com.kanban.app.widget.GlanceWidgetUpdater
import com.kanban.app.widget.WidgetUpdater
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppBindingsModule {

    @Binds @Singleton
    abstract fun bindSyncTrigger(impl: WorkManagerSyncTrigger): SyncTrigger

    @Binds @Singleton
    abstract fun bindWidgetUpdater(impl: GlanceWidgetUpdater): WidgetUpdater
}

// GlanceWidgetUpdater is also @Inject'd directly elsewhere (Settings VM) without the interface binding.
