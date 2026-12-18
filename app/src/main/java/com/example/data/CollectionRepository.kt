package com.example.data

import android.content.Context
import androidx.room.withTransaction
import com.example.data.local.CharacterImageEntity
import com.example.data.local.CollectedCardEntity
import com.example.data.local.CollectorDatabase
import com.example.data.local.PackOpeningRecordEntity
import com.example.data.local.UserProfileEntity
import com.example.model.AlbumType
import com.example.model.CollectedCard
import com.example.model.MissionKind
import com.example.model.PackOpenSummary
import com.example.model.PackOpeningRecord
import com.example.model.PackType
import com.example.model.PulledCardResult
import com.example.model.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CollectionRepository(
    private val db: CollectorDatabase,
    private val imageRemoteSource: CharacterImageRemoteSource = CharacterImageRemoteSource()
) {
    constructor(context: Context) : this(CollectorDatabase.getInstance(context))

    private val dao = db.collectorDao()

    fun observeUserProfile(): Flow<UserProfile?> =
        dao.observeProfile().map { entity ->
            entity?.toDomain()
        }

    fun observeCollectedCards(): Flow<List<CollectedCard>> =
        dao.observeCollectedCards().map { list ->
            list.map {
                CollectedCard(
                    cardId = it.cardId,
                    album = it.album,
                    rarity = it.rarity,
                    count = it.count
                )
            }
        }

    fun observePackHistory(): Flow<List<PackOpeningRecord>> =
        dao.observePackHistory().map { list ->
            list.map {
                PackOpeningRecord(
                    id = it.id.toString(),
                    packType = it.packType,
                    cardIds = it.cardIdsCsv.split(",").filter { id -> id.isNotBlank() },
                    coinsEarned = it.coinsEarned
                )
            }
        }

    fun observeCharacterImages(): Flow<Map<String, String>> =
        dao.observeCharacterImages().map { list ->
            list.associate { it.cardId to it.imageUrl }
        }

    suspend fun refreshMissingCharacterImages(): Result<Int> = try {
        val existing = dao.getCharacterImagesOnce().associateBy { it.cardId }
        val missingCards = CardCatalog.allCards.filter { it.id !in existing }
        val missingLogos = CharacterImageRemoteSource.ALL_LOGO_KEYS.filter { it !in existing }.toSet()

        if (missingCards.isEmpty() && missingLogos.isEmpty()) {
            Result.success(0)
        } else {
            val fetched = buildMap {
                if (missingCards.isNotEmpty()) {
                    putAll(imageRemoteSource.fetchMissingCharacterImages(missingCards))
                }
                if (missingLogos.isNotEmpty()) {
                    putAll(imageRemoteSource.fetchOfficialLogos(missingLogos))
                }
            }
            if (fetched.isNotEmpty()) {
                val now = System.currentTimeMillis()
                dao.upsertCharacterImages(
                    fetched.map { (cardId, url) ->
                        CharacterImageEntity(
                            cardId = cardId,
                            imageUrl = url,
                            updatedAtMillis = now
                        )
                    }
                )
            }
            Result.success(fetched.size)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun ensureUserProfile(): Result<Unit> = try {
        db.withTransaction {
            if (dao.getProfileOnce() == null) {
                dao.upsertProfile(UserProfileEntity())
            }
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun claimBonusCoins(): Result<Long> = try {
        val bonusAmount = 300L
        db.withTransaction {
            val current = dao.getProfileOnce() ?: UserProfileEntity()
            val nextCoins = (current.coins + bonusAmount).coerceAtMost(10_000_000L)
            dao.upsertProfile(
                current.copy(
                    coins = nextCoins,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
        Result.success(bonusAmount)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun claimMission(missionId: String): Result<Int> = try {
        val mission = MissionCatalog.findById(missionId)
            ?: throw IllegalArgumentException("Misión no encontrada.")

        val awardedPacks = db.withTransaction {
            val current = dao.getProfileOnce() ?: UserProfileEntity()
            val claimed = current.claimedMissionsList()

            if (mission.isRepeatable) {
                val availableProgress = current.packsOpened - current.repeatableClaims * mission.targetPacks
                if (availableProgress < mission.targetPacks) {
                    throw IllegalStateException("Aún te faltan sobres por abrir para esta misión.")
                }
                val nextFreePacks = (current.freePacks + mission.rewardFreePacks).coerceAtMost(9999L)
                dao.upsertProfile(
                    current.copy(
                        freePacks = nextFreePacks,
                        repeatableClaims = current.repeatableClaims + 1L,
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            } else {
                if (mission.id in claimed) {
                    throw IllegalStateException("Esta misión ya fue reclamada.")
                }
                val progress = when (mission.kind) {
                    MissionKind.ALL_PACKS -> current.packsOpened
                    MissionKind.MIXED_PACKS -> current.mixedPacksOpened
                    MissionKind.ONE_PIECE_PACKS -> current.onePiecePacksOpened
                    MissionKind.JOJO_PACKS -> current.jojoPacksOpened
                    MissionKind.REPEATABLE_PACKS -> current.packsOpened
                }
                if (progress < mission.targetPacks) {
                    throw IllegalStateException("Aún te faltan sobres por abrir para completar esta misión.")
                }
                val nextClaimed = (claimed + mission.id).distinct()
                val nextFreePacks = (current.freePacks + mission.rewardFreePacks).coerceAtMost(9999L)
                dao.upsertProfile(
                    current.copy(
                        freePacks = nextFreePacks,
                        claimedMissionsCsv = nextClaimed.joinToString(","),
                        updatedAtMillis = System.currentTimeMillis()
                    )
                )
            }
            mission.rewardFreePacks
        }
        Result.success(awardedPacks)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun openBoosterPack(
        packType: PackType,
        packCount: Int = 1
    ): Result<PackOpenSummary> = try {
        require(packCount in 1..5) { "Cantidad de sobres inválida." }
        val rolledCards = List(packCount) { CardCatalog.rollPack(packType) }.flatten()
        val distinctCardIds = rolledCards.map { it.id }.distinct()
        val now = System.currentTimeMillis()

        val summary = db.withTransaction {
            val profile = dao.getProfileOnce() ?: UserProfileEntity()
            val freePacksUsed = minOf(profile.freePacks, packCount.toLong())
            val paidPacksNeeded = packCount.toLong() - freePacksUsed
            val spentCoins = paidPacksNeeded * packType.coinCost
            if (profile.coins < spentCoins) {
                val missing = spentCoins - profile.coins
                throw IllegalStateException("Te faltan $missing monedas para abrir $packCount sobres.")
            }

            val existingMap = mutableMapOf<String, CollectedCardEntity>()
            for (cardId in distinctCardIds) {
                dao.getCardOnce(cardId)?.let { existingMap[cardId] = it }
            }

            val runningCounts = existingMap.mapValues { it.value.count }.toMutableMap()
            val newlyUnlockedIds = mutableSetOf<String>()
            var addedOnePieceUnique = 0L
            var addedJojoUnique = 0L
            var totalBonusCoins = 0L

            val pulledResults = rolledCards.map { card ->
                val prevCount = runningCounts[card.id] ?: 0L
                val isNew = prevCount == 0L
                val nextCount = prevCount + 1L
                runningCounts[card.id] = nextCount

                val bonusCoins = if (isNew) {
                    newlyUnlockedIds.add(card.id)
                    when (card.album) {
                        AlbumType.ONE_PIECE -> addedOnePieceUnique += 1L
                        AlbumType.JOJO -> addedJojoUnique += 1L
                    }
                    0L
                } else {
                    card.rarity.duplicateCoins
                }
                totalBonusCoins += bonusCoins

                PulledCardResult(
                    card = card,
                    isNewCard = isNew,
                    newTotalCount = nextCount,
                    bonusCoins = bonusCoins
                )
            }

            val cardsToUpsert = distinctCardIds.map { cardId ->
                val existing = existingMap[cardId]
                val finalCount = runningCounts.getValue(cardId).coerceAtMost(99_999L)
                if (existing != null) {
                    existing.copy(
                        count = finalCount,
                        updatedAtMillis = now
                    )
                } else {
                    val def = CardCatalog.findById(cardId) ?: error("Carta desconocida: $cardId")
                    CollectedCardEntity(
                        cardId = def.id,
                        album = def.album.name,
                        rarity = def.rarity.name,
                        count = finalCount,
                        createdAtMillis = now,
                        updatedAtMillis = now
                    )
                }
            }
            dao.upsertCards(cardsToUpsert)

            // +1 sobre gratis por cada nuevo personaje desbloqueado
            val bonusPacksForNewCharacters = newlyUnlockedIds.size.toLong()
            val nextFreePacks = (
                profile.freePacks - freePacksUsed + bonusPacksForNewCharacters
            ).coerceIn(0L, 9999L)

            val nextCoins = (profile.coins - spentCoins + totalBonusCoins).coerceIn(0L, 10_000_000L)
            val countLong = packCount.toLong()

            dao.upsertProfile(
                profile.copy(
                    coins = nextCoins,
                    freePacks = nextFreePacks,
                    packsOpened = profile.packsOpened + countLong,
                    mixedPacksOpened = profile.mixedPacksOpened + (if (packType == PackType.MIXED) countLong else 0L),
                    onePiecePacksOpened = profile.onePiecePacksOpened + (if (packType == PackType.ONE_PIECE) countLong else 0L),
                    jojoPacksOpened = profile.jojoPacksOpened + (if (packType == PackType.JOJO) countLong else 0L),
                    onePieceUniqueCount = (profile.onePieceUniqueCount + addedOnePieceUnique).coerceIn(0L, 18L),
                    jojoUniqueCount = (profile.jojoUniqueCount + addedJojoUnique).coerceIn(0L, 18L),
                    updatedAtMillis = now
                )
            )

            dao.insertPackRecord(
                PackOpeningRecordEntity(
                    packType = packType.name,
                    cardIdsCsv = rolledCards.joinToString(",") { it.id },
                    coinsEarned = totalBonusCoins,
                    createdAtMillis = now
                )
            )

            PackOpenSummary(
                packType = packType,
                packCount = packCount,
                cards = pulledResults,
                totalBonusCoins = totalBonusCoins,
                newCardsCount = newlyUnlockedIds.size,
                bonusFreePacksEarned = newlyUnlockedIds.size
            )
        }
        Result.success(summary)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun resetCollection(): Result<Unit> = try {
        db.withTransaction {
            dao.clearCards()
            dao.clearPackHistory()
            dao.clearProfile()
            dao.upsertProfile(UserProfileEntity())
        }
        Result.success(Unit)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private fun UserProfileEntity.claimedMissionsList(): List<String> =
        claimedMissionsCsv.split(",").filter { it.isNotBlank() }

    private fun UserProfileEntity.toDomain(): UserProfile = UserProfile(
        displayName = displayName,
        coins = coins,
        freePacks = freePacks,
        packsOpened = packsOpened,
        mixedPacksOpened = mixedPacksOpened,
        onePiecePacksOpened = onePiecePacksOpened,
        jojoPacksOpened = jojoPacksOpened,
        onePieceUniqueCount = onePieceUniqueCount,
        jojoUniqueCount = jojoUniqueCount,
        claimedMissions = claimedMissionsList(),
        repeatableClaims = repeatableClaims
    )
}
