package dev.wifisecuritylab.app.data.history

import android.content.Context
import androidx.room.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.wifisecuritylab.app.domain.history.*
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

@Entity(tableName = "scan_summaries")
data class SummaryRow(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @Embedded val summary: ScanSummary,
)

@Entity(tableName = "history_options")
data class HistoryOption(@PrimaryKey val id: Int = 1, val enabled: Boolean)

@Dao
abstract class HistoryDao {
    @Query("SELECT EXISTS(SELECT 1 FROM history_options WHERE id = 1 AND enabled = 1)")
    abstract fun observeEnabled(): Flow<Boolean>

    @Query("SELECT * FROM scan_summaries ORDER BY id DESC")
    abstract fun observeRows(): Flow<List<SummaryRow>>

    @Query("SELECT EXISTS(SELECT 1 FROM history_options WHERE id = 1 AND enabled = 1)")
    protected abstract suspend fun enabled(): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun saveOption(option: HistoryOption)

    @Insert
    protected abstract suspend fun insert(row: SummaryRow)

    @Query("DELETE FROM scan_summaries WHERE id NOT IN (SELECT id FROM scan_summaries ORDER BY id DESC LIMIT :limit)")
    protected abstract suspend fun trim(limit: Int)

    @Query("DELETE FROM scan_summaries")
    abstract suspend fun clear()

    @Query("DELETE FROM scan_summaries WHERE id = :id")
    abstract suspend fun delete(id: Long)

    @Transaction
    open suspend fun setEnabled(enabled: Boolean) {
        saveOption(HistoryOption(enabled = enabled))
        if (!enabled) clear()
    }

    @Transaction
    open suspend fun record(summary: ScanSummary) {
        // Recheck consent inside the write transaction to serialize with disabling history.
        if (!enabled()) return
        insert(SummaryRow(summary = summary))
        trim(HISTORY_LIMIT)
    }
}

@Database(entities = [HistoryOption::class, SummaryRow::class], version = 1)
abstract class HistoryDatabase : RoomDatabase() {
    abstract fun dao(): HistoryDao
}

class LocalHistory(private val dao: HistoryDao) : ScanHistory {
    override val history = combine(dao.observeEnabled(), dao.observeRows()) { enabled, rows ->
        if (enabled) History(true, rows.map { SavedScan(it.id, it.summary) }) else History()
    }

    override suspend fun record(summary: ScanSummary) = dao.record(summary)
    override suspend fun setEnabled(enabled: Boolean) = dao.setEnabled(enabled)
    override suspend fun clear() = dao.clear()
    override suspend fun delete(id: Long) = dao.delete(id)
}

@Module
@InstallIn(SingletonComponent::class)
object HistoryModule {
    @Provides
    @Singleton
    fun history(@ApplicationContext context: Context): ScanHistory {
        val db = Room.databaseBuilder(context, HistoryDatabase::class.java, "history.db").build()
        return LocalHistory(db.dao())
    }
}
