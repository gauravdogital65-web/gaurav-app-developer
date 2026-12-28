package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.MessageEntity
import com.example.data.model.MessageType
import com.example.data.model.ProfileEntity
import com.example.data.model.SafetyReportEntity
import com.example.data.model.SwipeAction
import com.example.data.model.UserIntent

@Database(
    entities = [ProfileEntity::class, MessageEntity::class, SafetyReportEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class MilapDatabase : RoomDatabase() {
    abstract fun milapDao(): MilapDao

    companion object {
        @Volatile
        private var INSTANCE: MilapDatabase? = null

        fun getDatabase(context: Context): MilapDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MilapDatabase::class.java,
                    "milap_local_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }

        val initialProfiles: List<ProfileEntity> = listOf(
            ProfileEntity(
                id = "p_ananya",
                name = "Ananya",
                age = 24,
                gender = "Woman",
                city = "Mumbai",
                distanceKm = 3,
                bio = "Product designer chasing filter coffee, monsoon drives & indie gigs around Bandra. Always down for genuine chats!",
                interestsCsv = "Coffee,Music,Travel,Photography",
                intent = UserIntent.BOTH.name,
                photoResKey = "ananya",
                isVerified = true,
                isOnline = true,
                swipeAction = SwipeAction.NONE.name,
                isMatch = false,
                isIncomingRequest = true,
                promptQuestion = "Ideal Sunday plan?",
                promptAnswer = "Late brunch, bookstore browsing & sunset by Carter Road.",
            ),
            ProfileEntity(
                id = "p_rohan",
                name = "Rohan",
                age = 26,
                gender = "Man",
                city = "Bengaluru",
                distanceKm = 6,
                bio = "Software engineer by day, weekend trekker & aspiring chef by night. Looking for friends or someone fun to explore cafes with.",
                interestsCsv = "Trekking,Cooking,Coffee,Startups",
                intent = UserIntent.FRIENDS.name,
                photoResKey = "rohan",
                isVerified = true,
                isOnline = true,
                swipeAction = SwipeAction.NONE.name,
                isMatch = false,
                promptQuestion = "Best way to win me over",
                promptAnswer = "Good playlist recommendations and honest chai opinions.",
            ),
            ProfileEntity(
                id = "p_meera",
                name = "Meera",
                age = 25,
                gender = "Woman",
                city = "Pune",
                distanceKm = 9,
                bio = "Illustrator & ceramic hobbyist. Love quiet art studios, mystery novels, and dogs that run straight to say hi.",
                interestsCsv = "Art,Books,Pets,Chai",
                intent = UserIntent.DATING.name,
                photoResKey = "meera",
                isVerified = true,
                isOnline = false,
                swipeAction = SwipeAction.LIKED.name,
                isMatch = true,
                matchedAt = System.currentTimeMillis() - 1000L * 60 * 45,
                promptQuestion = "Two truths and a lie",
                promptAnswer = "I own 14 plants, met my favorite author, hate samosas.",
            ),
            ProfileEntity(
                id = "p_kabir",
                name = "Kabir",
                age = 27,
                gender = "Man",
                city = "Delhi NCR",
                distanceKm = 12,
                bio = "Rooftop jazz lover, marathon rookie, and film buff. Here to meet grounded people who enjoy real conversations.",
                interestsCsv = "Movies,Fitness,Road Trips,Music",
                intent = UserIntent.DATING.name,
                photoResKey = "kabir",
                isVerified = false,
                isOnline = true,
                swipeAction = SwipeAction.NONE.name,
                isMatch = false,
                isIncomingRequest = true,
                promptQuestion = "A green flag I look for",
                promptAnswer = "Being kind to waiters and laughing at terrible puns.",
            ),
        )

        val initialMessages: List<MessageEntity> = listOf(
            MessageEntity(
                profileId = "p_meera",
                isFromMe = false,
                type = MessageType.TEXT.name,
                text = "Hey! Loved seeing your interests — what are you listening to these days?",
                timestamp = System.currentTimeMillis() - 1000L * 60 * 42,
                isSeen = true,
            ),
            MessageEntity(
                profileId = "p_meera",
                isFromMe = false,
                type = MessageType.GIF.name,
                gifTag = "coffee",
                text = "Coffee soon?",
                timestamp = System.currentTimeMillis() - 1000L * 60 * 40,
                isSeen = true,
            ),
        )
    }
}
