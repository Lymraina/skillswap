package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "skill_posts")
data class SkillPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val studentName: String,
    val collegeCourse: String,
    val avatarColorIndex: Int,
    val skillOffered: String,
    val skillWanted: String,
    val category: String,
    val description: String,
    val availability: String,
    val isOwnPost: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "swap_requests")
data class SwapRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val postId: Long,
    val partnerName: String,
    val partnerCollege: String,
    val partnerAvatarColorIndex: Int,
    val skillTheyOffer: String,
    val skillYouOffer: String,
    val category: String,
    val message: String,
    val direction: String, // "INCOMING" or "OUTGOING"
    val status: String,    // "PENDING", "ACCEPTED", "COMPLETED", "DECLINED"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val collegeCourse: String,
    val bio: String,
    val skillsOfferedCsv: String,
    val skillsWantedCsv: String,
    val baseCompletedSwaps: Int = 3,
    val rating: Double = 4.9
) {
    val skillsOffered: List<String>
        get() = skillsOfferedCsv
            .split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    val skillsWanted: List<String>
        get() = skillsWantedCsv
            .split("|")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
}
