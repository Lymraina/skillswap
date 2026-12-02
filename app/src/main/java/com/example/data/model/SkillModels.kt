package com.example.data.model

enum class SkillCategory(
    val displayName: String,
    val emoji: String
) {
    TECH("Tech", "💻"),
    MUSIC("Music", "🎸"),
    ART("Art", "🎨"),
    LANGUAGE("Language", "🌍"),
    ACADEMICS("Academics", "📚"),
    SPORTS("Sports", "🎾"),
    OTHER("Other", "✨");

    companion object {
        fun fromName(name: String): SkillCategory {
            return entries.firstOrNull {
                it.displayName.equals(name, ignoreCase = true) ||
                    it.name.equals(name, ignoreCase = true)
            } ?: OTHER
        }
    }
}

enum class SwapStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    COMPLETED("Completed"),
    DECLINED("Declined");

    companion object {
        fun fromName(name: String): SwapStatus {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: PENDING
        }
    }
}

enum class SwapDirection {
    INCOMING,
    OUTGOING;

    companion object {
        fun fromName(name: String): SwapDirection {
            return entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: OUTGOING
        }
    }
}

enum class MatchType {
    PERFECT_TWO_WAY,
    THEY_TEACH_YOU_WANT,
    THEY_WANT_YOU_TEACH
}

data class SkillMatch(
    val post: com.example.data.local.SkillPostEntity,
    val matchType: MatchType,
    val matchedYourOfferedSkill: String?,
    val matchedYourWantedSkill: String?
) {
    val isPerfectMatch: Boolean get() = matchType == MatchType.PERFECT_TWO_WAY
}

fun extractInitials(name: String): String {
    val cleaned = name.replace("(You)", "", ignoreCase = true).trim()
    val parts = cleaned.split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "U"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts.first().first()}${parts.last().first()}".uppercase()
    }
}
