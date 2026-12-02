package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.SkillCategory
import com.example.data.model.SwapDirection
import com.example.data.model.SwapStatus

@Database(
    entities = [
        SkillPostEntity::class,
        SwapRequestEntity::class,
        UserProfileEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SkillSwapDatabase : RoomDatabase() {
    abstract fun skillPostDao(): SkillPostDao
    abstract fun swapRequestDao(): SwapRequestDao
    abstract fun userProfileDao(): UserProfileDao

    companion object {
        @Volatile
        private var INSTANCE: SkillSwapDatabase? = null

        fun getInstance(context: Context): SkillSwapDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SkillSwapDatabase::class.java,
                    "skillswap_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object SeedData {
    val defaultProfile = UserProfileEntity(
        id = 1,
        name = "Alex Rivera",
        collegeCourse = "Computer Science • Class of '27",
        bio = "CS junior who loves building apps, editing short films, and jamming on campus. Always excited to trade tech skills for music, languages, and creative arts!",
        skillsOfferedCsv = listOf("Python", "Figma & UI Design", "Video Editing").joinToString("|"),
        skillsWantedCsv = listOf("Acoustic Guitar", "Spanish", "Photoshop").joinToString("|"),
        baseCompletedSwaps = 3,
        rating = 4.9
    )

    fun initialSkillPosts(now: Long = System.currentTimeMillis()): List<SkillPostEntity> {
        val hour = 3_600_000L
        return listOf(
            SkillPostEntity(
                studentName = "Maya Lin",
                collegeCourse = "Music Performance • Junior",
                avatarColorIndex = 1,
                skillOffered = "Acoustic Guitar",
                skillWanted = "Python",
                category = SkillCategory.MUSIC.displayName,
                description = "Played fingerstyle and indie acoustic for 6 years! Happy to teach chord progressions, strumming patterns, or your favorite songs in exchange for Python help.",
                availability = "Weekends & Wed evenings",
                createdAt = now - 1 * hour
            ),
            SkillPostEntity(
                studentName = "Carlos Mendez",
                collegeCourse = "International Studies • Senior",
                avatarColorIndex = 4,
                skillOffered = "Spanish Conversation",
                skillWanted = "Figma & UI Design",
                category = SkillCategory.LANGUAGE.displayName,
                description = "Native speaker from Madrid. Let's grab campus coffee and practice real-world conversational Spanish while you show me Figma auto-layout and prototyping!",
                availability = "Tue & Thu afternoons",
                createdAt = now - 2 * hour
            ),
            SkillPostEntity(
                studentName = "Priya Patel",
                collegeCourse = "Visual Communication • Sophomore",
                avatarColorIndex = 5,
                skillOffered = "Photoshop & Retouching",
                skillWanted = "Video Editing",
                category = SkillCategory.ART.displayName,
                description = "Can teach layer masks, color grading, poster design, and clean portrait retouching in Photoshop. Looking to level up my short-form video editing workflow.",
                availability = "Weekday evenings",
                createdAt = now - 3 * hour
            ),
            SkillPostEntity(
                studentName = "Jordan Brooks",
                collegeCourse = "Data Science • Grad Student",
                avatarColorIndex = 0,
                skillOffered = "Python & Machine Learning",
                skillWanted = "Acoustic Guitar",
                category = SkillCategory.TECH.displayName,
                description = "Teaching clean Python, Pandas, and starter ML models from scratch. Would love someone patient to guide me through basic guitar chords.",
                availability = "Sat & Sun mornings",
                createdAt = now - 4 * hour
            ),
            SkillPostEntity(
                studentName = "Sofia Rossi",
                collegeCourse = "Fine Arts • Junior",
                avatarColorIndex = 2,
                skillOffered = "Watercolor Sketching",
                skillWanted = "Python",
                category = SkillCategory.ART.displayName,
                description = "Bring a notebook and I'll bring extra brushes! Learn loose botanical and urban watercolor sketching. Hoping to learn Python basics for creative coding.",
                availability = "Fri afternoons & Weekends",
                createdAt = now - 5 * hour
            ),
            SkillPostEntity(
                studentName = "Liam O'Connor",
                collegeCourse = "Applied Mathematics • Senior",
                avatarColorIndex = 3,
                skillOffered = "Calculus II & Linear Algebra",
                skillWanted = "Public Speaking",
                category = SkillCategory.ACADEMICS.displayName,
                description = "Peer math tutor for 3 semesters — I make integration, eigenvectors, and exam prep click quickly. Want to get more confident presenting my capstone.",
                availability = "Mon, Wed, Fri evenings",
                createdAt = now - 6 * hour
            ),
            SkillPostEntity(
                studentName = "Aisha Khan",
                collegeCourse = "Kinesiology • Sophomore",
                avatarColorIndex = 6,
                skillOffered = "Tennis Serves & Footwork",
                skillWanted = "Figma & UI Design",
                category = SkillCategory.SPORTS.displayName,
                description = "Varsity club player happy to coach beginners or intermediates at the campus courts on topspin forehands and serves. Looking to design a clean portfolio in Figma.",
                availability = "Weekends 9am–12pm",
                createdAt = now - 7 * hour
            ),
            SkillPostEntity(
                studentName = "Noah Kim",
                collegeCourse = "Audio Engineering • Junior",
                avatarColorIndex = 7,
                skillOffered = "Beat Making in Ableton",
                skillWanted = "Japanese",
                category = SkillCategory.MUSIC.displayName,
                description = "Learn sampling, lo-fi drum grooves, and mixing in Ableton Live. Preparing for a study abroad semester in Tokyo and eager to practice Japanese!",
                availability = "Thu evenings & Sundays",
                createdAt = now - 8 * hour
            ),
            SkillPostEntity(
                studentName = "Elena Volkov",
                collegeCourse = "Comparative Literature • Senior",
                avatarColorIndex = 2,
                skillOffered = "French Pronunciation",
                skillWanted = "Photography",
                category = SkillCategory.LANGUAGE.displayName,
                description = "C1 French speaker who loves cinema and reading groups. I can help you sound natural in French if you teach me manual camera settings and street framing.",
                availability = "Flexible weekday afternoons",
                createdAt = now - 9 * hour
            ),
            SkillPostEntity(
                studentName = "Marcus Wright",
                collegeCourse = "Economics & Strategy • Senior",
                avatarColorIndex = 0,
                skillOffered = "Resume & Interview Prep",
                skillWanted = "Photoshop",
                category = SkillCategory.OTHER.displayName,
                description = "Landed two summer internships and love running mock behavioral interviews + resume teardowns. Want to learn Photoshop basics for club event flyers.",
                availability = "Evenings after 6pm",
                createdAt = now - 10 * hour
            )
        )
    }

    fun initialSwaps(now: Long = System.currentTimeMillis()): List<SwapRequestEntity> {
        val hour = 3_600_000L
        return listOf(
            SwapRequestEntity(
                postId = 1L,
                partnerName = "Maya Lin",
                partnerCollege = "Music Performance • Junior",
                partnerAvatarColorIndex = 1,
                skillTheyOffer = "Acoustic Guitar",
                skillYouOffer = "Python",
                category = SkillCategory.MUSIC.displayName,
                message = "Hey Alex! Looks like we're a perfect match — I'd love to trade a 1-hour acoustic guitar jam for help getting started with Python scripts this weekend!",
                direction = SwapDirection.INCOMING.name,
                status = SwapStatus.PENDING.name,
                createdAt = now - 1 * hour
            ),
            SwapRequestEntity(
                postId = 5L,
                partnerName = "Sofia Rossi",
                partnerCollege = "Fine Arts • Junior",
                partnerAvatarColorIndex = 2,
                skillTheyOffer = "Watercolor Sketching",
                skillYouOffer = "Python",
                category = SkillCategory.ART.displayName,
                message = "Hi! Would you be up for trading a watercolor session on the quad for a beginner Python walkthrough?",
                direction = SwapDirection.INCOMING.name,
                status = SwapStatus.PENDING.name,
                createdAt = now - 4 * hour
            ),
            SwapRequestEntity(
                postId = 2L,
                partnerName = "Carlos Mendez",
                partnerCollege = "International Studies • Senior",
                partnerAvatarColorIndex = 4,
                skillTheyOffer = "Spanish Conversation",
                skillYouOffer = "Figma & UI Design",
                category = SkillCategory.LANGUAGE.displayName,
                message = "Awesome! Let's meet at the library café Thursday at 3pm for 30 mins of Spanish and 30 mins of Figma prototyping.",
                direction = SwapDirection.OUTGOING.name,
                status = SwapStatus.ACCEPTED.name,
                createdAt = now - 18 * hour
            ),
            SwapRequestEntity(
                postId = 10L,
                partnerName = "Marcus Wright",
                partnerCollege = "Economics & Strategy • Senior",
                partnerAvatarColorIndex = 0,
                skillTheyOffer = "Resume & Interview Prep",
                skillYouOffer = "Video Editing",
                category = SkillCategory.OTHER.displayName,
                message = "Thanks for the super helpful CapCut & Premiere tips! Hope the mock interview feedback helps for your internship hunt.",
                direction = SwapDirection.OUTGOING.name,
                status = SwapStatus.COMPLETED.name,
                createdAt = now - 72 * hour
            )
        )
    }
}
