package id.riicode.catatin.data

import android.content.Context
import androidx.room.*
import java.util.concurrent.Executors
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val body: String = "",
    val pinned: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY pinned DESC, updatedAt DESC")
    fun all(): Flow<List<Note>>
    @Insert suspend fun insert(note: Note): Long
    @Update suspend fun update(note: Note)
    @Delete suspend fun delete(note: Note)
}

@Database(entities = [Note::class], version = 1, exportSchema = false)
abstract class Db : RoomDatabase() {
    abstract fun notes(): NoteDao
    companion object {
        @Volatile private var instance: Db? = null
        fun get(context: Context) = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, Db::class.java, "catatin.db")
                // satu thread supaya simpan otomatis tidak saling mendahului
                .setQueryExecutor(Executors.newSingleThreadExecutor())
                .build().also { instance = it }
        }
    }
}
