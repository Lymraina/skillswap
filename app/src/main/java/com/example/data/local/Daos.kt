package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SkillPostDao {
    @Query("SELECT * FROM skill_posts ORDER BY createdAt DESC")
    fun observeAllPosts(): Flow<List<SkillPostEntity>>

    @Query("SELECT COUNT(*) FROM skill_posts")
    suspend fun getPostCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: SkillPostEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(posts: List<SkillPostEntity>)

    @Query("DELETE FROM skill_posts WHERE id = :postId")
    suspend fun deletePost(postId: Long)
}

@Dao
interface SwapRequestDao {
    @Query("SELECT * FROM swap_requests ORDER BY createdAt DESC")
    fun observeAllSwaps(): Flow<List<SwapRequestEntity>>

    @Query("SELECT COUNT(*) FROM swap_requests")
    suspend fun getSwapCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSwap(swap: SwapRequestEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(swaps: List<SwapRequestEntity>)

    @Query("UPDATE swap_requests SET status = :newStatus WHERE id = :swapId")
    suspend fun updateStatus(swapId: Long, newStatus: String)

    @Query("DELETE FROM swap_requests WHERE id = :swapId")
    suspend fun deleteSwap(swapId: Long)
}

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity)

    @Update
    suspend fun updateProfile(profile: UserProfileEntity)
}
