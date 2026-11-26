package com.kanban.app.data.repo

import com.kanban.app.data.db.entity.CardEntity
import com.kanban.app.domain.Column
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CardRepositoryCleanupTest {
    @Test
    fun overdueUndoneCardPersists() {
        val card = CardEntity(
            id = "overdue",
            title = "Still needs doing",
            startUtc = 10_000L,
            durationMin = 30,
            column = Column.TODO,
        )

        assertFalse(card.shouldClearAsDone(now = 86_400_000L))
    }

    @Test
    fun completedCardIsCleared() {
        val card = CardEntity(
            id = "done",
            title = "Finished",
            column = Column.DONE,
        )

        assertTrue(card.shouldClearAsDone(now = 86_400_000L))
    }
}
