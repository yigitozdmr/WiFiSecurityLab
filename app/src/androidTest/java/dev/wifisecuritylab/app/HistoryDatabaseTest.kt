package dev.wifisecuritylab.app

import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import dev.wifisecuritylab.app.data.history.*
import dev.wifisecuritylab.app.domain.history.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test
import java.util.UUID

class HistoryDatabaseTest {
    @Test fun consentRetentionReopenAndDeletion() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val name = "history-test-${UUID.randomUUID()}.db"
        fun open() = Room.databaseBuilder(context, HistoryDatabase::class.java, name).build()
        val sample = ScanSummary(1L, 3, 1, 2, 0)
        var db = open()
        try {
            val history = LocalHistory(db.dao())
            assertEquals(History(), history.history.first())
            history.record(sample)
            history.setEnabled(true)
            assertTrue(history.history.first().scans.isEmpty())
            repeat(31) { history.record(sample.copy(scannedAt = it.toLong())) }
            db.close()
            db = open()
            val reopened = LocalHistory(db.dao())
            val results = reopened.history.first()
            assertTrue(results.enabled)
            assertEquals((30L downTo 1L).toList(), results.scans.map { it.summary.scannedAt })
            reopened.delete(results.scans.first().id)
            assertEquals(29, reopened.history.first().scans.size)
            reopened.clear()
            assertEquals(History(enabled = true), reopened.history.first())
            reopened.record(sample)
            reopened.setEnabled(false)
            reopened.record(sample)
            assertEquals(History(), reopened.history.first())
            reopened.setEnabled(true)
            assertTrue(reopened.history.first().scans.isEmpty())
        } finally {
            db.close()
            context.deleteDatabase(name)
        }
        Unit
    }
}
