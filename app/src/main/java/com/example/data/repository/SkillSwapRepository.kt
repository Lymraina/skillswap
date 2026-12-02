package com.example.data.repository

import com.example.data.local.SeedData
import com.example.data.local.SkillPostDao
import com.example.data.local.SkillPostEntity
import com.example.data.local.SwapRequestDao
import com.example.data.local.SwapRequestEntity
import com.example.data.local.UserProfileDao
import com.example.data.local.UserProfileEntity
import com.example.data.model.SwapStatus
import kotlinx.coroutines.flow.Flow

class SkillSwapRepository(
    private val skillPostDao: SkillPostDao,
    private val swapRequestDao: SwapRequestDao,
    private val userProfileDao: UserProfileDao
) {
    val allPosts: Flow<List<SkillPostEntity>> = skillPostDao.observeAllPosts()
    val allSwaps: Flow<List<SwapRequestEntity>> = swapRequestDao.observeAllSwaps()
    val userProfile: Flow<UserProfileEntity?> = userProfileDao.observeProfile()

    suspend fun ensureSeeded() {
        if (userProfileDao.getProfileOnce() == null) {
            userProfileDao.upsertProfile(SeedData.defaultProfile)
        }
        if (skillPostDao.getPostCount() == 0) {
            skillPostDao.insertAll(SeedData.initialSkillPosts())
        }
        if (swapRequestDao.getSwapCount() == 0) {
            swapRequestDao.insertAll(SeedData.initialSwaps())
        }
    }

    suspend fun createSkillPost(post: SkillPostEntity): Long {
        return skillPostDao.insertPost(post)
    }

    suspend fun deleteSkillPost(postId: Long) {
        skillPostDao.deletePost(postId)
    }

    suspend fun createSwapRequest(request: SwapRequestEntity): Long {
        return swapRequestDao.insertSwap(request)
    }

    suspend fun updateSwapStatus(swapId: Long, status: SwapStatus) {
        swapRequestDao.updateStatus(swapId, status.name)
    }

    suspend fun deleteSwapRequest(swapId: Long) {
        swapRequestDao.deleteSwap(swapId)
    }

    suspend fun saveProfile(profile: UserProfileEntity) {
        userProfileDao.upsertProfile(profile)
    }
}
