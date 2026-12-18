package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "Coleccionista",
    val coins: Long = 1000L,
    val freePacks: Long = 5L,
    val packsOpened: Long = 0L,
    val mixedPacksOpened: Long = 0L,
    val onePiecePacksOpened: Long = 0L,
    val jojoPacksOpened: Long = 0L,
    val onePieceUniqueCount: Long = 0L,
    val jojoUniqueCount: Long = 0L,
    val claimedMissionsCsv: String = "",
    val repeatableClaims: Long = 0L,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "collected_cards")
data class CollectedCardEntity(
    @PrimaryKey val cardId: String,
    val album: String,
    val rarity: String,
    val count: Long,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)

@Entity(tableName = "pack_history")
data class PackOpeningRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val packType: String,
    val cardIdsCsv: String,
    val coinsEarned: Long,
    val createdAtMillis: Long
)

@Entity(tableName = "character_images")
data class CharacterImageEntity(
    @PrimaryKey val cardId: String,
    val imageUrl: String,
    val updatedAtMillis: Long
)

@Dao
interface CollectorDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Query("SELECT * FROM collected_cards")
    fun observeCollectedCards(): Flow<List<CollectedCardEntity>>

    @Query("SELECT * FROM collected_cards WHERE cardId = :cardId LIMIT 1")
    suspend fun getCardOnce(cardId: String): CollectedCardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCards(cards: List<CollectedCardEntity>)

    @Query("SELECT * FROM pack_history ORDER BY createdAtMillis DESC, id DESC LIMIT 20")
    fun observePackHistory(): Flow<List<PackOpeningRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackRecord(record: PackOpeningRecordEntity)

    @Query("SELECT * FROM character_images")
    fun observeCharacterImages(): Flow<List<CharacterImageEntity>>

    @Query("SELECT * FROM character_images")
    suspend fun getCharacterImagesOnce(): List<CharacterImageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCharacterImages(items: List<CharacterImageEntity>)

    @Query("DELETE FROM collected_cards")
    suspend fun clearCards()

    @Query("DELETE FROM pack_history")
    suspend fun clearPackHistory()

    @Query("DELETE FROM user_profile")
    suspend fun clearProfile()
}

@Database(
    entities = [
        UserProfileEntity::class,
        CollectedCardEntity::class,
        PackOpeningRecordEntity::class,
        CharacterImageEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class CollectorDatabase : RoomDatabase() {
    abstract fun collectorDao(): CollectorDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS character_images (
                        cardId TEXT NOT NULL PRIMARY KEY,
                        imageUrl TEXT NOT NULL,
                        updatedAtMillis INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        @Volatile
        private var INSTANCE: CollectorDatabase? = null

        fun getInstance(context: Context): CollectorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CollectorDatabase::class.java,
                    "sobres_tcg.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
