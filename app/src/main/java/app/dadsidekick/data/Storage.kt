package app.dadsidekick.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ItemDao {
    @Query("SELECT * FROM items WHERE done = 0 ORDER BY dueAt IS NULL, dueAt, createdAt")
    fun observeOpen(): Flow<List<Item>>

    @Query("SELECT * FROM items WHERE done = 0")
    suspend fun openItems(): List<Item>

    @Upsert
    suspend fun upsert(item: Item)

    @Query("UPDATE items SET done = :done, doneAt = :doneAt WHERE id = :id")
    suspend fun setDone(id: String, done: Boolean, doneAt: Long?)

    @Query("UPDATE items SET alertedAt = :at WHERE id IN (:ids)")
    suspend fun markAlerted(ids: List<String>, at: Long)

    @Query("DELETE FROM items WHERE id = :id")
    suspend fun delete(id: String)
}

@Database(entities = [Item::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun items(): ItemDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "sidekick.db")
                .build()
                .also { instance = it }
        }
    }
}

/**
 * Everything the app needs from the list. The base version keeps it on the phone;
 * the sharing step swaps in a cloud-backed version without touching the screens.
 */
interface ItemRepository {
    fun observeOpen(): Flow<List<Item>>
    suspend fun openItems(): List<Item>
    suspend fun save(item: Item)
    suspend fun setDone(id: String, done: Boolean)
    suspend fun delete(id: String)
    suspend fun markAlerted(ids: List<String>, at: Long)
}

class LocalItemRepository(private val dao: ItemDao) : ItemRepository {
    override fun observeOpen() = dao.observeOpen()
    override suspend fun openItems() = dao.openItems()
    override suspend fun save(item: Item) = dao.upsert(item)
    override suspend fun setDone(id: String, done: Boolean) =
        dao.setDone(id, done, if (done) System.currentTimeMillis() else null)
    override suspend fun delete(id: String) = dao.delete(id)
    override suspend fun markAlerted(ids: List<String>, at: Long) = dao.markAlerted(ids, at)
}
