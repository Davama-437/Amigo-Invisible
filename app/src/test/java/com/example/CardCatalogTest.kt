package com.example

import com.example.data.CardCatalog
import com.example.data.CharacterImageRemoteSource
import com.example.data.MissionCatalog
import com.example.data.RemoteCharacterCandidate
import com.example.model.AlbumType
import com.example.model.PackType
import com.example.model.Rarity
import com.example.model.UserProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class CardCatalogTest {
    @Test
    fun catalogHas18CardsPerAlbumAndExactRarityDistribution() {
        assertEquals(18, CardCatalog.onePieceCards.size)
        assertEquals(18, CardCatalog.jojoCards.size)
        assertEquals(36, CardCatalog.allCards.size)
        assertTrue(CardCatalog.allCards.all { it.anilistNames.isNotEmpty() })

        val sumWeights = Rarity.entries.sumOf { it.weight }
        assertEquals(1000, sumWeights)

        val sumPercents = Rarity.entries.sumOf { it.probabilityPercent }
        assertEquals(100.0, sumPercents, 0.001)
    }

    @Test
    fun packsGenerateFiveCardsFromExpectedAlbums() {
        val rng = Random(42)
        val opPack = CardCatalog.rollPack(PackType.ONE_PIECE, rng)
        assertEquals(5, opPack.size)
        assertTrue(opPack.all { it.album == AlbumType.ONE_PIECE })

        val jojoPack = CardCatalog.rollPack(PackType.JOJO, rng)
        assertEquals(5, jojoPack.size)
        assertTrue(jojoPack.all { it.album == AlbumType.JOJO })

        val mixedPack = CardCatalog.rollPack(PackType.MIXED, rng)
        assertEquals(5, mixedPack.size)
        assertTrue(mixedPack.any { it.album == AlbumType.ONE_PIECE })
        assertTrue(mixedPack.any { it.album == AlbumType.JOJO })
    }

    @Test
    fun highQualityRaritiesTriggerImpactAndMissionsProgressByOpeningPacks() {
        assertTrue(Rarity.EPIC.isHighQuality)
        assertTrue(Rarity.LEGENDARY.isHighQuality)
        assertFalse(Rarity.COMMON.isHighQuality)
        assertFalse(Rarity.UNCOMMON.isHighQuality)
        assertFalse(Rarity.RARE.isHighQuality)

        val initialProfile = UserProfile(freePacks = 5L)
        assertEquals(5L, initialProfile.freePacks)
        val initialMissions = MissionCatalog.evaluateMissions(initialProfile)
        assertTrue(initialMissions.none { it.canClaim })

        val progressedProfile = initialProfile.copy(
            packsOpened = 3L,
            onePiecePacksOpened = 3L
        )
        val evaluated = MissionCatalog.evaluateMissions(progressedProfile)
        val repeatable = evaluated.first { it.definition.id == MissionCatalog.REPEATABLE_MISSION_ID }
        val open1 = evaluated.first { it.definition.id == "mission_open_1" }
        val op3 = evaluated.first { it.definition.id == "mission_op_3" }
        assertTrue(repeatable.canClaim)
        assertTrue(open1.canClaim)
        assertTrue(op3.canClaim)
    }

    @Test
    fun characterImageMatcherResolvesByIdAndNormalizedVariants() {
        val candidates = listOf(
            RemoteCharacterCandidate(
                anilistId = 40,
                names = listOf("Monkey D. Luffy"),
                imageUrl = "https://s4.anilist.co/file/anilistcdn/character/large/b40-luffy.png",
                albumHint = AlbumType.ONE_PIECE
            ),
            RemoteCharacterCandidate(
                anilistId = null,
                names = listOf("Jean-Pierre Polnareff"),
                imageUrl = "https://s4.anilist.co/file/anilistcdn/character/large/polnareff.png",
                albumHint = AlbumType.JOJO
            ),
            RemoteCharacterCandidate(
                anilistId = null,
                names = listOf("Buggy"),
                imageUrl = "https://cdn.myanimelist.net/images/characters/buggy.jpg",
                albumHint = AlbumType.ONE_PIECE
            )
        )
        val subset = listOf(
            CardCatalog.findById("OP-001")!!,
            CardCatalog.findById("JJ-012")!!,
            CardCatalog.findById("OP-018")!!
        )
        val matched = CharacterImageRemoteSource.matchCardsFromCandidates(subset, candidates)
        assertEquals(3, matched.size)
        assertTrue(matched["OP-001"]!!.contains("luffy"))
        assertTrue(matched["JJ-012"]!!.contains("polnareff"))
        assertTrue(matched["OP-018"]!!.contains("buggy"))
    }
}
