package app.dadsidekick.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ItemDao {
    @Query("SELECT * FROM items ORDER BY dueAt IS NULL, dueAt, createdAt")
    abstract fun observeAll(): Flow<List<Item>>

    @Query("SELECT * FROM items")
    abstract suspend fun all(): List<Item>

    @Query("SELECT * FROM items WHERE id = :id")
    abstract suspend fun get(id: String): Item?

    @Upsert
    abstract suspend fun upsert(item: Item)

    @Query("UPDATE items SET done = :done, doneAt = :doneAt WHERE id = :id")
    abstract suspend fun setDone(id: String, done: Boolean, doneAt: Long?)

    @Query("UPDATE items SET pendingQuestion = :question WHERE id = :id")
    abstract suspend fun setPendingQuestion(id: String, question: String?)

    @Query("UPDATE items SET nudges = nudges + 1, lastNudgeAt = :at WHERE id = :id")
    abstract suspend fun markNudged(id: String, at: Long)

    @Query("UPDATE items SET missedPrompted = 1 WHERE id = :id")
    abstract suspend fun markMissedPrompted(id: String)

    @Query("DELETE FROM items WHERE id = :id")
    abstract suspend fun delete(id: String)

    @Query("DELETE FROM messages WHERE itemId = :itemId")
    abstract suspend fun deleteMessagesFor(itemId: String)

    @Query("SELECT * FROM messages ORDER BY createdAt")
    abstract fun observeMessages(): Flow<List<Message>>

    @Upsert
    abstract suspend fun upsertMessage(message: Message)

    @Query("SELECT * FROM need_to_know ORDER BY sort, label")
    abstract fun observeInfo(): Flow<List<InfoEntry>>

    @Query("SELECT * FROM need_to_know ORDER BY sort, label")
    abstract suspend fun info(): List<InfoEntry>

    @Upsert
    abstract suspend fun upsertInfo(entry: InfoEntry)

    @Query("DELETE FROM need_to_know WHERE id = :id")
    abstract suspend fun deleteInfo(id: String)

    @Transaction
    open suspend fun ask(itemId: String, question: String) {
        upsertMessage(Message(itemId = itemId, fromPlanner = false, text = question))
        setPendingQuestion(itemId, question)
    }

    @Transaction
    open suspend fun answer(itemId: String, reply: String) {
        upsertMessage(Message(itemId = itemId, fromPlanner = true, text = reply))
        setPendingQuestion(itemId, null)
    }

    @Transaction
    open suspend fun deleteWithMessages(id: String) {
        deleteMessagesFor(id)
        delete(id)
    }
}

// Version 2 changes the schema. This is still a prototype, so old test data is simply cleared.
@Database(entities = [Item::class, Message::class, InfoEntry::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun items(): ItemDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "sidekick.db")
                .fallbackToDestructiveMigration()
                .build()
                .also { instance = it }
        }
    }
}

/**
 * Everything the app needs from the shared list. Version 2 keeps it on one phone;
 * the sharing step swaps in a cloud-backed version without touching the screens.
 */
interface ItemRepository {
    fun observeItems(): Flow<List<Item>>
    fun observeMessages(): Flow<List<Message>>
    fun observeInfo(): Flow<List<InfoEntry>>
    suspend fun allItems(): List<Item>
    suspend fun info(): List<InfoEntry>
    suspend fun save(item: Item)
    suspend fun setDone(id: String, done: Boolean)
    suspend fun delete(id: String)
    suspend fun ask(itemId: String, question: String)
    suspend fun answer(itemId: String, reply: String)
    suspend fun markNudged(id: String, at: Long)
    suspend fun markMissedPrompted(id: String)
    suspend fun saveInfo(entry: InfoEntry)
    suspend fun deleteInfo(id: String)
}

class LocalItemRepository(private val dao: ItemDao) : ItemRepository {
    override fun observeItems() = dao.observeAll()
    override fun observeMessages() = dao.observeMessages()
    override fun observeInfo() = dao.observeInfo()
    override suspend fun allItems() = dao.all()
    override suspend fun info() = dao.info()
    override suspend fun save(item: Item) = dao.upsert(item)
    override suspend fun setDone(id: String, done: Boolean) =
        dao.setDone(id, done, if (done) System.currentTimeMillis() else null)
    override suspend fun delete(id: String) = dao.deleteWithMessages(id)
    override suspend fun ask(itemId: String, question: String) = dao.ask(itemId, question)
    override suspend fun answer(itemId: String, reply: String) = dao.answer(itemId, reply)
    override suspend fun markNudged(id: String, at: Long) = dao.markNudged(id, at)
    override suspend fun markMissedPrompted(id: String) = dao.markMissedPrompted(id)
    override suspend fun saveInfo(entry: InfoEntry) = dao.upsertInfo(entry)
    override suspend fun deleteInfo(id: String) = dao.deleteInfo(id)
}
