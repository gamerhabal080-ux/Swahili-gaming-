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
import com.example.data.model.CommunityLink
import com.example.data.model.GameItem
import com.example.data.model.GameRequirement
import com.example.data.remote.NetworkModule
import com.squareup.moshi.Types

@Entity(tableName = "cached_games")
data class CachedGameEntity(
    @PrimaryKey val id: String,
    val title: String,
    val platform: String,
    val sizeLabel: String,
    val views: Int,
    val coverUrl: String?,
    val downloadUrl: String,
    val requirementsJson: String,
    val description: String,
    val fallbackArt: String,
    val createdAt: String?,
)

@Entity(tableName = "cached_community_links")
data class CachedCommunityEntity(
    @PrimaryKey val id: String,
    val title: String,
    val description: String,
    val platformKey: String,
    val url: String,
    val sortOrder: Int,
)

@Dao
interface CatalogCacheDao {
    @Query("SELECT * FROM cached_games ORDER BY views DESC")
    suspend fun getAllGames(): List<CachedGameEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGames(games: List<CachedGameEntity>)

    @Query("DELETE FROM cached_games")
    suspend fun clearGames()

    @Query("DELETE FROM cached_games WHERE id = :id")
    suspend fun deleteGameById(id: String)

    @Query("SELECT * FROM cached_community_links ORDER BY sortOrder ASC")
    suspend fun getAllCommunityLinks(): List<CachedCommunityEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCommunityLinks(links: List<CachedCommunityEntity>)

    @Query("DELETE FROM cached_community_links")
    suspend fun clearCommunityLinks()
}

@Database(
    entities = [CachedGameEntity::class, CachedCommunityEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class SwahiliGamesDatabase : RoomDatabase() {
    abstract fun catalogCacheDao(): CatalogCacheDao

    companion object {
        @Volatile
        private var instance: SwahiliGamesDatabase? = null

        fun getInstance(context: Context): SwahiliGamesDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    SwahiliGamesDatabase::class.java,
                    "swahili_games_cache.db",
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}

private val requirementsListType = Types.newParameterizedType(List::class.java, GameRequirement::class.java)
private val requirementsAdapter = NetworkModule.moshi.adapter<List<GameRequirement>>(requirementsListType)

fun GameItem.toEntity(): CachedGameEntity = CachedGameEntity(
    id = id,
    title = title,
    platform = platform,
    sizeLabel = sizeLabel,
    views = views,
    coverUrl = coverUrl,
    downloadUrl = downloadUrl,
    requirementsJson = requirementsAdapter.toJson(requirements),
    description = description,
    fallbackArt = fallbackArt,
    createdAt = createdAt,
)

fun CachedGameEntity.toModel(): GameItem {
    val reqs = try {
        requirementsAdapter.fromJson(requirementsJson).orEmpty()
    } catch (_: Exception) {
        emptyList()
    }
    return GameItem(
        id = id,
        title = title,
        platform = platform,
        sizeLabel = sizeLabel,
        views = views,
        coverUrl = coverUrl,
        downloadUrl = downloadUrl,
        requirements = reqs,
        description = description,
        fallbackArt = fallbackArt,
        createdAt = createdAt,
    )
}

fun CommunityLink.toEntity(): CachedCommunityEntity = CachedCommunityEntity(
    id = id,
    title = title,
    description = description,
    platformKey = platformKey,
    url = url,
    sortOrder = sortOrder,
)

fun CachedCommunityEntity.toModel(): CommunityLink = CommunityLink(
    id = id,
    title = title,
    description = description,
    platformKey = platformKey,
    url = url,
    sortOrder = sortOrder,
)
