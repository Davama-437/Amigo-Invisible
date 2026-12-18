package com.example.model

import androidx.compose.ui.graphics.Color

enum class AlbumType(
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val totalCards: Int = 18
) {
    ONE_PIECE(
        title = "One Piece · Grand Line",
        shortTitle = "One Piece",
        subtitle = "Piratas, Frutas del Diablo y Emperadores"
    ),
    JOJO(
        title = "JoJo's · Bizarre Stand",
        shortTitle = "JoJo's",
        subtitle = "Usuarios de Stand y Linaje Joestar"
    );

    companion object {
        fun fromRaw(raw: String?): AlbumType =
            entries.firstOrNull { it.name == raw } ?: ONE_PIECE
    }
}

enum class Rarity(
    val labelEs: String,
    val code: String,
    val probabilityPercent: Double,
    val weight: Int,
    val stars: Int,
    val duplicateCoins: Long,
    val primaryColor: Color,
    val secondaryColor: Color,
    val hasFoilShimmer: Boolean
) {
    COMMON(
        labelEs = "Común",
        code = "C",
        probabilityPercent = 50.0,
        weight = 500,
        stars = 1,
        duplicateCoins = 15L,
        primaryColor = Color(0xFF94A3B8),
        secondaryColor = Color(0xFF475569),
        hasFoilShimmer = false
    ),
    UNCOMMON(
        labelEs = "Poco Común",
        code = "U",
        probabilityPercent = 28.0,
        weight = 280,
        stars = 2,
        duplicateCoins = 30L,
        primaryColor = Color(0xFF10B981),
        secondaryColor = Color(0xFF047857),
        hasFoilShimmer = false
    ),
    RARE(
        labelEs = "Rara",
        code = "R",
        probabilityPercent = 14.0,
        weight = 140,
        stars = 3,
        duplicateCoins = 60L,
        primaryColor = Color(0xFF38BDF8),
        secondaryColor = Color(0xFF1D4ED8),
        hasFoilShimmer = true
    ),
    EPIC(
        labelEs = "Épica",
        code = "SR",
        probabilityPercent = 6.0,
        weight = 60,
        stars = 4,
        duplicateCoins = 150L,
        primaryColor = Color(0xFFC084FC),
        secondaryColor = Color(0xFF7E22CE),
        hasFoilShimmer = true
    ),
    LEGENDARY(
        labelEs = "Legendaria",
        code = "UR",
        probabilityPercent = 2.0,
        weight = 20,
        stars = 5,
        duplicateCoins = 400L,
        primaryColor = Color(0xFFFFD166),
        secondaryColor = Color(0xFFEF4444),
        hasFoilShimmer = true
    );

    val isHighQuality: Boolean
        get() = this == EPIC || this == LEGENDARY

    companion object {
        fun fromRaw(raw: String?): Rarity =
            entries.firstOrNull { it.name == raw } ?: COMMON
    }
}

enum class PackType(
    val title: String,
    val subtitle: String,
    val badge: String,
    val coinCost: Long = 100L,
    val cardsPerPack: Int = 5
) {
    MIXED(
        title = "Sobre Crossover",
        subtitle = "Cartas aleatorias de One Piece y JoJo's en el mismo sobre",
        badge = "MIXTO"
    ),
    ONE_PIECE(
        title = "Sobre Grand Line",
        subtitle = "5 cartas exclusivas del álbum de One Piece",
        badge = "ONE PIECE"
    ),
    JOJO(
        title = "Sobre Bizarre Stand",
        subtitle = "5 cartas exclusivas del álbum de JoJo's",
        badge = "JOJO'S"
    );

    companion object {
        fun fromRaw(raw: String?): PackType =
            entries.firstOrNull { it.name == raw } ?: MIXED
    }
}

enum class CardEmblem {
    STRAW_HAT,
    TRIPLE_SWORDS,
    DEVIL_FRUIT,
    FLAME_FIST,
    SURGEON_ROOM,
    LIGHTNING_CROWN,
    JOESTAR_STAR,
    STAND_CLOCK,
    GOLD_ARROW,
    KILLER_SKULL,
    CRAZY_HEART,
    STEEL_BALL
}

data class CardDefinition(
    val id: String,
    val album: AlbumType,
    val number: Int,
    val name: String,
    val subtitle: String,
    val rarity: Rarity,
    val faction: String,
    val power: Int,
    val defense: Int,
    val quote: String,
    val emblem: CardEmblem,
    val accentColor: Color,
    val secondaryColor: Color,
    val anilistId: Int? = null,
    val anilistNames: List<String> = emptyList()
) {
    val formattedNumber: String
        get() = "#%02d/18".format(number)
}

data class PulledCardResult(
    val card: CardDefinition,
    val isNewCard: Boolean,
    val newTotalCount: Long,
    val bonusCoins: Long
)

data class PackOpenSummary(
    val packType: PackType,
    val packCount: Int = 1,
    val cards: List<PulledCardResult>,
    val totalBonusCoins: Long,
    val newCardsCount: Int,
    val bonusFreePacksEarned: Int
)

enum class MissionKind {
    ALL_PACKS,
    MIXED_PACKS,
    ONE_PIECE_PACKS,
    JOJO_PACKS,
    REPEATABLE_PACKS
}

data class MissionDefinition(
    val id: String,
    val title: String,
    val description: String,
    val kind: MissionKind,
    val targetPacks: Long,
    val rewardFreePacks: Int,
    val isRepeatable: Boolean = false
)

data class MissionUiItem(
    val definition: MissionDefinition,
    val currentProgress: Long,
    val isClaimed: Boolean,
    val canClaim: Boolean
)

data class UserProfile(
    val displayName: String = "Coleccionista",
    val coins: Long = 1000L,
    val freePacks: Long = 5L,
    val packsOpened: Long = 0L,
    val mixedPacksOpened: Long = 0L,
    val onePiecePacksOpened: Long = 0L,
    val jojoPacksOpened: Long = 0L,
    val onePieceUniqueCount: Long = 0L,
    val jojoUniqueCount: Long = 0L,
    val claimedMissions: List<String> = emptyList(),
    val repeatableClaims: Long = 0L
)

data class CollectedCard(
    val cardId: String = "",
    val album: String = AlbumType.ONE_PIECE.name,
    val rarity: String = Rarity.COMMON.name,
    val count: Long = 1L
)

data class PackOpeningRecord(
    val id: String = "",
    val packType: String = PackType.MIXED.name,
    val cardIds: List<String> = emptyList(),
    val coinsEarned: Long = 0L
)
