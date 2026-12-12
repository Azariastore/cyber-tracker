package com.example.cybertracker
import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "posts")
data class Post(@PrimaryKey(autoGenerate = true) val id: Int = 0, val date: String, val content: String)

@Dao
interface PostDao {
    @Query("SELECT * FROM posts ORDER BY id DESC") fun getAll(): Flow<List<Post>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insert(post: Post)
}

@Database(entities = [Post::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun postDao(): PostDao
    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null
        fun getDatabase(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "cyber_db").build().also { INSTANCE = it }
            }
    }
}
