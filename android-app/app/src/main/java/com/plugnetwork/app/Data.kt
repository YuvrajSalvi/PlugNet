package com.plugnetwork.app

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity data class Contact(@PrimaryKey val id: String, val name: String, val publicKey: String)
@Entity data class Message(
    @PrimaryKey(autoGenerate = true) val seq: Long = 0,
    val contactId: String, val text: String, val time: Long
)

@Dao interface PlugDao {
    @Query("SELECT * FROM Contact ORDER BY name") fun contacts(): Flow<List<Contact>>
    @Upsert suspend fun save(c: Contact)
    @Query("DELETE FROM Contact WHERE id = :id") suspend fun deleteContact(id: String)
    @Query("SELECT * FROM Message WHERE contactId = :id ORDER BY seq") fun messages(id: String): Flow<List<Message>>
    @Insert suspend fun add(m: Message)
    @Query("DELETE FROM Message WHERE contactId = :id") suspend fun deleteMessages(id: String)
}

@SkipQueryVerification
@Database(entities = [Contact::class, Message::class], version = 1, exportSchema = false)
abstract class PlugDb : RoomDatabase() {
    abstract fun dao(): PlugDao
    companion object {
        @Volatile private var db: PlugDb? = null
        fun get(c: Context): PlugDb = db ?: synchronized(this) {
            db ?: Room.databaseBuilder(c.applicationContext, PlugDb::class.java, "plug.db").build().also { db = it }
        }
    }
}
