package com.kanban.app.widget

import com.kanban.app.data.db.dao.CardDao
import com.kanban.app.data.db.entity.CardEntity
import com.kanban.app.util.Time
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WidgetRepository @Inject constructor(
    private val cardDao: CardDao,
) {
    suspend fun todayCards(): List<CardEntity> =
        cardDao.todayWindowSnapshot(Time.startOfToday(), Time.endOfToday())

    /** All non-deleted cards; the widget buckets/sorts them by clock time itself. */
    suspend fun allCards(): List<CardEntity> = cardDao.allSnapshot()
}
