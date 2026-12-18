package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.CharacterImageRemoteSource
import com.example.data.CollectionRepository
import com.example.data.local.CollectorDatabase
import com.example.model.PackType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertTrue("Expected non-blank app_name", appName.isNotBlank())
    }

    @Test
    fun `local repository initializes 5 packs and awards bonus packs without login`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, CollectorDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val repo = CollectionRepository(db)
            assertTrue(repo.ensureUserProfile().isSuccess)

            val initial = repo.observeUserProfile().first()!!
            assertEquals(5L, initial.freePacks)
            assertEquals(0L, initial.packsOpened)

            val openResult = repo.openBoosterPack(PackType.MIXED)
            assertTrue(openResult.isSuccess)
            val summary = openResult.getOrThrow()
            assertEquals(5, summary.cards.size)
            assertEquals(summary.newCardsCount, summary.bonusFreePacksEarned)

            val afterOpen = repo.observeUserProfile().first()!!
            assertEquals(1L, afterOpen.packsOpened)
            assertEquals(5L - 1L + summary.newCardsCount.toLong(), afterOpen.freePacks)

            val claimResult = repo.claimMission("mission_open_1")
            assertTrue(claimResult.isSuccess)

            assertTrue(repo.resetCollection().isSuccess)
            val resetProfile = repo.observeUserProfile().first()!!
            assertEquals(5L, resetProfile.freePacks)
            assertEquals(0L, resetProfile.packsOpened)

            val fivePacksResult = repo.openBoosterPack(PackType.MIXED, packCount = 5)
            assertTrue(fivePacksResult.isSuccess)
            val fiveSummary = fivePacksResult.getOrThrow()
            assertEquals(5, fiveSummary.packCount)
            assertEquals(25, fiveSummary.cards.size)

            val afterFive = repo.observeUserProfile().first()!!
            assertEquals(5L, afterFive.packsOpened)
            assertEquals(fiveSummary.newCardsCount.toLong(), afterFive.freePacks)
        } finally {
            db.close()
        }
    }

    @Test
    fun `official logos parser extracts One Piece and JoJo logo URLs`() {
        val sampleJson = """
            {
              "query": {
                "pages": {
                  "100": {
                    "title": "File:One piece logo.svg",
                    "imageinfo": [{ "thumburl": "https://upload.wikimedia.org/wikipedia/commons/thumb/one_piece_logo.png" }]
                  },
                  "101": {
                    "title": "File:JoJo's Bizarre Adventure logo English.svg",
                    "imageinfo": [{ "thumburl": "https://upload.wikimedia.org/wikipedia/commons/thumb/jojo_en_logo.png" }]
                  }
                }
              }
            }
        """.trimIndent()

        val logos = CharacterImageRemoteSource.parseWikimediaLogoResponse(sampleJson)
        assertEquals(2, logos.size)
        assertTrue(logos[CharacterImageRemoteSource.LOGO_ONE_PIECE_KEY]!!.contains("one_piece_logo.png"))
        assertTrue(logos[CharacterImageRemoteSource.LOGO_JOJO_KEY]!!.contains("jojo_en_logo.png"))
    }
}
