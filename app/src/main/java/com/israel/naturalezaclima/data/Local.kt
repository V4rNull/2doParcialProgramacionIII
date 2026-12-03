package com.israel.naturalezaclima.data

import android.content.Context
import androidx.room.*

@Entity(tableName = "weather")
data class WeatherEntity(
    @PrimaryKey val id: Int = 1,
    val temperature: Double,
    val humidity: Int,
    val wind: Double,
    val temperatureUnit: String,
    val humidityUnit: String,
    val windUnit: String,
    val observedAt: String,
    val savedAt: Long
)

@Entity(tableName = "breeds")
data class BreedEntity(@PrimaryKey val name: String, val savedAt: Long)

@Entity(
    tableName = "sub_breeds",
    primaryKeys = ["breedName", "name"],
    foreignKeys = [ForeignKey(
        entity = BreedEntity::class,
        parentColumns = ["name"],
        childColumns = ["breedName"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("breedName")]
)
data class SubBreedEntity(val breedName: String, val name: String)

data class BreedWithSubBreeds(
    @Embedded val breed: BreedEntity,
    @Relation(parentColumn = "name", entityColumn = "breedName")
    val subBreeds: List<SubBreedEntity>
)

@Entity(tableName = "cat_facts")
data class CatFactEntity(
    @PrimaryKey val position: Int,
    val fact: String,
    val length: Int,
    val savedAt: Long
)

@Dao
interface WeatherDao {
    @Query("SELECT * FROM weather WHERE id = 1")
    suspend fun get(): WeatherEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(item: WeatherEntity)
}

@Dao
interface BreedDao {
    @Transaction
    @Query("SELECT * FROM breeds ORDER BY name")
    suspend fun get(): List<BreedWithSubBreeds>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBreeds(items: List<BreedEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubBreeds(items: List<SubBreedEntity>)

    @Query("DELETE FROM breeds")
    suspend fun clear()
}

@Dao
interface CatFactDao {
    @Query("SELECT * FROM cat_facts ORDER BY position")
    suspend fun get(): List<CatFactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(items: List<CatFactEntity>)

    @Query("DELETE FROM cat_facts")
    suspend fun clear()
}

@Database(
    entities = [WeatherEntity::class, BreedEntity::class, SubBreedEntity::class, CatFactEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NatureDatabase : RoomDatabase() {
    abstract fun weather(): WeatherDao
    abstract fun breeds(): BreedDao
    abstract fun cats(): CatFactDao

    companion object {
        @Volatile private var instance: NatureDatabase? = null

        fun get(context: Context): NatureDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                NatureDatabase::class.java,
                "nature.db"
            ).build().also { instance = it }
        }
    }
}
