package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.SeedData
import com.example.data.local.SkillPostEntity
import com.example.data.local.SwapRequestEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.MatchType
import com.example.data.model.SkillCategory
import com.example.data.model.SkillMatch
import com.example.data.model.SwapDirection
import com.example.data.model.SwapStatus
import com.example.data.repository.SkillSwapRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppTab(val route: String) {
    DISCOVER("discover"),
    POST("post"),
    MATCHES("matches"),
    SWAPS("swaps"),
    PROFILE("profile")
}

enum class SwapFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    COMPLETED("Completed")
}

data class SkillSwapUiState(
    val isLoading: Boolean = true,
    val selectedTab: AppTab = AppTab.DISCOVER,
    val searchQuery: String = "",
    val selectedCategory: SkillCategory? = null,
    val selectedSwapFilter: SwapFilter = SwapFilter.ALL,
    val allPosts: List<SkillPostEntity> = emptyList(),
    val filteredPosts: List<SkillPostEntity> = emptyList(),
    val matches: List<SkillMatch> = emptyList(),
    val allSwaps: List<SwapRequestEntity> = emptyList(),
    val filteredSwaps: List<SwapRequestEntity> = emptyList(),
    val profile: UserProfileEntity = SeedData.defaultProfile,
    val activeRequestedPostIds: Set<Long> = emptySet(),
    val swapModalPost: SkillPostEntity? = null
) {
    val pendingIncomingCount: Int
        get() = allSwaps.count {
            SwapStatus.fromName(it.status) == SwapStatus.PENDING &&
                SwapDirection.fromName(it.direction) == SwapDirection.INCOMING
        }

    val perfectMatchCount: Int
        get() = matches.count { it.isPerfectMatch }

    val totalCompletedSwaps: Int
        get() = profile.baseCompletedSwaps + allSwaps.count {
            SwapStatus.fromName(it.status) == SwapStatus.COMPLETED
        }

    val ownPostCount: Int
        get() = allPosts.count { it.isOwnPost }
}

private data class FilterInputs(
    val selectedTab: AppTab,
    val searchQuery: String,
    val selectedCategory: SkillCategory?,
    val selectedSwapFilter: SwapFilter,
    val swapModalPost: SkillPostEntity?
)

class SkillSwapViewModel(
    private val repository: SkillSwapRepository
) : ViewModel() {

    private val selectedTab = MutableStateFlow(AppTab.DISCOVER)
    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<SkillCategory?>(null)
    private val selectedSwapFilter = MutableStateFlow(SwapFilter.ALL)
    private val swapModalPost = MutableStateFlow<SkillPostEntity?>(null)

    private val _toastMessages = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessages: SharedFlow<String> = _toastMessages.asSharedFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val filterInputs = combine(
        selectedTab,
        searchQuery,
        selectedCategory,
        selectedSwapFilter,
        swapModalPost
    ) { tab, query, category, swapFilter, modalPost ->
        FilterInputs(tab, query, category, swapFilter, modalPost)
    }

    val uiState: StateFlow<SkillSwapUiState> = combine(
        repository.allPosts,
        repository.allSwaps,
        repository.userProfile,
        filterInputs
    ) { posts, swaps, profileOrNull, filters ->
        val profile = profileOrNull ?: SeedData.defaultProfile

        val query = filters.searchQuery.trim().lowercase()
        val filteredPosts = posts.filter { post ->
            val categoryMatch = filters.selectedCategory == null ||
                SkillCategory.fromName(post.category) == filters.selectedCategory
            val queryMatch = query.isEmpty() ||
                post.skillOffered.lowercase().contains(query) ||
                post.skillWanted.lowercase().contains(query) ||
                post.studentName.lowercase().contains(query) ||
                post.description.lowercase().contains(query) ||
                post.category.lowercase().contains(query)
            categoryMatch && queryMatch
        }

        val matches = computeMatches(posts = posts, profile = profile)

        val filteredSwaps = swaps.filter { swap ->
            val status = SwapStatus.fromName(swap.status)
            when (filters.selectedSwapFilter) {
                SwapFilter.ALL -> true
                SwapFilter.PENDING -> status == SwapStatus.PENDING
                SwapFilter.ACCEPTED -> status == SwapStatus.ACCEPTED
                SwapFilter.COMPLETED -> status == SwapStatus.COMPLETED
            }
        }

        val activePostIds = swaps
            .filter {
                val st = SwapStatus.fromName(it.status)
                st == SwapStatus.PENDING || st == SwapStatus.ACCEPTED
            }
            .map { it.postId }
            .toSet()

        SkillSwapUiState(
            isLoading = false,
            selectedTab = filters.selectedTab,
            searchQuery = filters.searchQuery,
            selectedCategory = filters.selectedCategory,
            selectedSwapFilter = filters.selectedSwapFilter,
            allPosts = posts,
            filteredPosts = filteredPosts,
            matches = matches,
            allSwaps = swaps,
            filteredSwaps = filteredSwaps,
            profile = profile,
            activeRequestedPostIds = activePostIds,
            swapModalPost = filters.swapModalPost
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = SkillSwapUiState()
    )

    fun selectTab(tab: AppTab) {
        selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun selectCategory(category: SkillCategory?) {
        selectedCategory.value = category
    }

    fun resetDiscoverFilters() {
        searchQuery.value = ""
        selectedCategory.value = null
    }

    fun selectSwapFilter(filter: SwapFilter) {
        selectedSwapFilter.value = filter
    }

    fun openSwapModal(post: SkillPostEntity) {
        swapModalPost.value = post
    }

    fun dismissSwapModal() {
        swapModalPost.value = null
    }

    fun submitSkillPost(
        skillOffered: String,
        skillWanted: String,
        category: SkillCategory,
        description: String,
        availability: String
    ) {
        val offered = skillOffered.trim()
        val wanted = skillWanted.trim()
        val desc = description.trim()
        val avail = availability.trim().ifEmpty { "Flexible schedule" }

        if (offered.isEmpty() || wanted.isEmpty()) return

        viewModelScope.launch {
            val currentProfile = uiState.value.profile
            val post = SkillPostEntity(
                studentName = "${currentProfile.name} (You)",
                collegeCourse = currentProfile.collegeCourse,
                avatarColorIndex = 0,
                skillOffered = offered,
                skillWanted = wanted,
                category = category.displayName,
                description = desc.ifEmpty {
                    "Looking to teach $offered and learn $wanted with a fellow student!"
                },
                availability = avail,
                isOwnPost = true,
                createdAt = System.currentTimeMillis()
            )
            repository.createSkillPost(post)

            // Sync newly posted skills into profile tags if not already listed
            val updatedOffered = addSkillIfMissing(currentProfile.skillsOffered, offered)
            val updatedWanted = addSkillIfMissing(currentProfile.skillsWanted, wanted)
            if (updatedOffered != currentProfile.skillsOffered || updatedWanted != currentProfile.skillsWanted) {
                repository.saveProfile(
                    currentProfile.copy(
                        skillsOfferedCsv = updatedOffered.joinToString("|"),
                        skillsWantedCsv = updatedWanted.joinToString("|")
                    )
                )
            }

            // Clear filters so the new post is immediately visible at top of Discover
            searchQuery.value = ""
            selectedCategory.value = null
            selectedTab.value = AppTab.DISCOVER
            emitToast("Posted \"$offered\" to the Discover feed!")
        }
    }

    fun sendSwapRequest(
        post: SkillPostEntity,
        skillYouOffer: String,
        message: String
    ) {
        val cleanMessage = message.trim().ifEmpty {
            "Hi ${post.studentName}! I'd love to learn ${post.skillOffered} and share ${skillYouOffer.ifBlank { post.skillWanted }} in return."
        }
        val offeredSkill = skillYouOffer.trim().ifEmpty { post.skillWanted }

        viewModelScope.launch {
            repository.createSwapRequest(
                SwapRequestEntity(
                    postId = post.id,
                    partnerName = post.studentName,
                    partnerCollege = post.collegeCourse,
                    partnerAvatarColorIndex = post.avatarColorIndex,
                    skillTheyOffer = post.skillOffered,
                    skillYouOffer = offeredSkill,
                    category = post.category,
                    message = cleanMessage,
                    direction = SwapDirection.OUTGOING.name,
                    status = SwapStatus.PENDING.name,
                    createdAt = System.currentTimeMillis()
                )
            )
            swapModalPost.value = null
            emitToast("Swap request sent to ${post.studentName}!")
        }
    }

    fun acceptSwap(swap: SwapRequestEntity) {
        viewModelScope.launch {
            repository.updateSwapStatus(swap.id, SwapStatus.ACCEPTED)
            emitToast("Accepted swap with ${swap.partnerName}!")
        }
    }

    fun declineSwap(swap: SwapRequestEntity) {
        viewModelScope.launch {
            repository.updateSwapStatus(swap.id, SwapStatus.DECLINED)
            emitToast("Declined swap request from ${swap.partnerName}")
        }
    }

    fun markSwapCompleted(swap: SwapRequestEntity) {
        viewModelScope.launch {
            repository.updateSwapStatus(swap.id, SwapStatus.COMPLETED)
            emitToast("Swap with ${swap.partnerName} marked as completed! 🎉")
        }
    }

    fun cancelOutgoingSwap(swap: SwapRequestEntity) {
        viewModelScope.launch {
            repository.deleteSwapRequest(swap.id)
            emitToast("Cancelled request to ${swap.partnerName}")
        }
    }

    fun updateProfileDetails(name: String, collegeCourse: String, bio: String) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            val current = uiState.value.profile
            repository.saveProfile(
                current.copy(
                    name = cleanName,
                    collegeCourse = collegeCourse.trim().ifEmpty { current.collegeCourse },
                    bio = bio.trim()
                )
            )
            emitToast("Profile updated!")
        }
    }

    fun addOfferedSkill(skill: String) {
        val clean = skill.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val current = uiState.value.profile
            val updated = addSkillIfMissing(current.skillsOffered, clean)
            if (updated.size == current.skillsOffered.size) {
                emitToast("\"$clean\" is already in your offered skills")
                return@launch
            }
            repository.saveProfile(current.copy(skillsOfferedCsv = updated.joinToString("|")))
            emitToast("Added \"$clean\" to skills you offer")
        }
    }

    fun removeOfferedSkill(skill: String) {
        viewModelScope.launch {
            val current = uiState.value.profile
            val updated = current.skillsOffered.filterNot { it.equals(skill, ignoreCase = true) }
            repository.saveProfile(current.copy(skillsOfferedCsv = updated.joinToString("|")))
            emitToast("Removed \"$skill\" from offered skills")
        }
    }

    fun addWantedSkill(skill: String) {
        val clean = skill.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val current = uiState.value.profile
            val updated = addSkillIfMissing(current.skillsWanted, clean)
            if (updated.size == current.skillsWanted.size) {
                emitToast("\"$clean\" is already in your wanted skills")
                return@launch
            }
            repository.saveProfile(current.copy(skillsWantedCsv = updated.joinToString("|")))
            emitToast("Added \"$clean\" to skills you want to learn")
        }
    }

    fun removeWantedSkill(skill: String) {
        viewModelScope.launch {
            val current = uiState.value.profile
            val updated = current.skillsWanted.filterNot { it.equals(skill, ignoreCase = true) }
            repository.saveProfile(current.copy(skillsWantedCsv = updated.joinToString("|")))
            emitToast("Removed \"$skill\" from wanted skills")
        }
    }

    private fun emitToast(message: String) {
        _toastMessages.tryEmit(message)
    }

    private fun addSkillIfMissing(existing: List<String>, newSkill: String): List<String> {
        return if (existing.any { it.equals(newSkill, ignoreCase = true) }) {
            existing
        } else {
            existing + newSkill
        }
    }

    private fun computeMatches(
        posts: List<SkillPostEntity>,
        profile: UserProfileEntity
    ): List<SkillMatch> {
        val ownPosts = posts.filter { it.isOwnPost }
        val myOffered = (profile.skillsOffered + ownPosts.map { it.skillOffered }).distinctBy { it.lowercase() }
        val myWanted = (profile.skillsWanted + ownPosts.map { it.skillWanted }).distinctBy { it.lowercase() }

        if (myOffered.isEmpty() && myWanted.isEmpty()) return emptyList()

        return posts
            .filterNot { it.isOwnPost }
            .mapNotNull { post ->
                val matchedWanted = myWanted.firstOrNull { skillsMatch(it, post.skillOffered) }
                val matchedOffered = myOffered.firstOrNull { skillsMatch(it, post.skillWanted) }

                when {
                    matchedWanted != null && matchedOffered != null -> SkillMatch(
                        post = post,
                        matchType = MatchType.PERFECT_TWO_WAY,
                        matchedYourOfferedSkill = matchedOffered,
                        matchedYourWantedSkill = matchedWanted
                    )
                    matchedWanted != null -> SkillMatch(
                        post = post,
                        matchType = MatchType.THEY_TEACH_YOU_WANT,
                        matchedYourOfferedSkill = null,
                        matchedYourWantedSkill = matchedWanted
                    )
                    matchedOffered != null -> SkillMatch(
                        post = post,
                        matchType = MatchType.THEY_WANT_YOU_TEACH,
                        matchedYourOfferedSkill = matchedOffered,
                        matchedYourWantedSkill = null
                    )
                    else -> null
                }
            }
            .sortedWith(
                compareBy<SkillMatch> {
                    when (it.matchType) {
                        MatchType.PERFECT_TWO_WAY -> 0
                        MatchType.THEY_TEACH_YOU_WANT -> 1
                        MatchType.THEY_WANT_YOU_TEACH -> 2
                    }
                }.thenByDescending { it.post.createdAt }
            )
    }

    private fun skillsMatch(first: String, second: String): Boolean {
        val a = first.trim().lowercase()
        val b = second.trim().lowercase()
        if (a.isEmpty() || b.isEmpty()) return false
        if (a == b) return true
        if (a.length >= 3 && b.contains(a)) return true
        if (b.length >= 3 && a.contains(b)) return true

        val stopWords = setOf(
            "and", "the", "for", "with", "basics", "basic", "intro", "prep",
            "making", "design", "conversation", "skills", "study", "help", "class"
        )
        val tokensA = a.split(Regex("[^a-z0-9+#]+")).filter { it.length >= 3 && it !in stopWords }.toSet()
        val tokensB = b.split(Regex("[^a-z0-9+#]+")).filter { it.length >= 3 && it !in stopWords }.toSet()
        return tokensA.intersect(tokensB).isNotEmpty()
    }

    companion object {
        fun factory(repository: SkillSwapRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return SkillSwapViewModel(repository) as T
                }
            }
    }
}
