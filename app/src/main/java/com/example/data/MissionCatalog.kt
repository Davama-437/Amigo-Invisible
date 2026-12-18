package com.example.data

import com.example.model.MissionDefinition
import com.example.model.MissionKind
import com.example.model.MissionUiItem
import com.example.model.UserProfile

object MissionCatalog {

    const val REPEATABLE_MISSION_ID = "mission_repeatable_3"
    const val REPEATABLE_TARGET_PACKS = 3L
    const val REPEATABLE_REWARD_PACKS = 2

    val missions: List<MissionDefinition> = listOf(
        MissionDefinition(
            id = REPEATABLE_MISSION_ID,
            title = "Ciclo Infinito de Sobres",
            description = "Abre 3 sobres de cualquier tipo (repetible sin límite)",
            kind = MissionKind.REPEATABLE_PACKS,
            targetPacks = REPEATABLE_TARGET_PACKS,
            rewardFreePacks = REPEATABLE_REWARD_PACKS,
            isRepeatable = true
        ),
        MissionDefinition(
            id = "mission_open_1",
            title = "Primer Despegue",
            description = "Abre tu primer sobre en la bóveda",
            kind = MissionKind.ALL_PACKS,
            targetPacks = 1L,
            rewardFreePacks = 1
        ),
        MissionDefinition(
            id = "mission_open_3",
            title = "Racha de Coleccionista",
            description = "Abre 3 sobres de cualquier colección",
            kind = MissionKind.ALL_PACKS,
            targetPacks = 3L,
            rewardFreePacks = 2
        ),
        MissionDefinition(
            id = "mission_op_3",
            title = "Rumbo al Grand Line",
            description = "Abre 3 sobres de One Piece",
            kind = MissionKind.ONE_PIECE_PACKS,
            targetPacks = 3L,
            rewardFreePacks = 2
        ),
        MissionDefinition(
            id = "mission_jojo_3",
            title = "Despertar del Stand",
            description = "Abre 3 sobres de JoJo's Bizarre Adventure",
            kind = MissionKind.JOJO_PACKS,
            targetPacks = 3L,
            rewardFreePacks = 2
        ),
        MissionDefinition(
            id = "mission_mix_3",
            title = "Choque Dimensional",
            description = "Abre 3 sobres Crossover (Mixto)",
            kind = MissionKind.MIXED_PACKS,
            targetPacks = 3L,
            rewardFreePacks = 2
        ),
        MissionDefinition(
            id = "mission_open_8",
            title = "Cazador de Cartas",
            description = "Abre 8 sobres en total",
            kind = MissionKind.ALL_PACKS,
            targetPacks = 8L,
            rewardFreePacks = 3
        ),
        MissionDefinition(
            id = "mission_open_15",
            title = "Maestro de la Bóveda",
            description = "Abre 15 sobres en total",
            kind = MissionKind.ALL_PACKS,
            targetPacks = 15L,
            rewardFreePacks = 4
        ),
        MissionDefinition(
            id = "mission_open_30",
            title = "Leyenda del Sobre",
            description = "Abre 30 sobres en total",
            kind = MissionKind.ALL_PACKS,
            targetPacks = 30L,
            rewardFreePacks = 6
        )
    )

    fun findById(id: String): MissionDefinition? = missions.firstOrNull { it.id == id }

    fun evaluateMissions(profile: UserProfile?): List<MissionUiItem> {
        val safeProfile = profile ?: UserProfile()
        return missions.map { def ->
            when (def.kind) {
                MissionKind.REPEATABLE_PACKS -> {
                    val used = safeProfile.repeatableClaims * def.targetPacks
                    val current = (safeProfile.packsOpened - used).coerceAtLeast(0L)
                    MissionUiItem(
                        definition = def,
                        currentProgress = current.coerceAtMost(def.targetPacks),
                        isClaimed = false,
                        canClaim = current >= def.targetPacks
                    )
                }

                MissionKind.ALL_PACKS -> {
                    val claimed = def.id in safeProfile.claimedMissions
                    val progress = safeProfile.packsOpened.coerceAtMost(def.targetPacks)
                    MissionUiItem(
                        definition = def,
                        currentProgress = progress,
                        isClaimed = claimed,
                        canClaim = !claimed && safeProfile.packsOpened >= def.targetPacks
                    )
                }

                MissionKind.MIXED_PACKS -> {
                    val claimed = def.id in safeProfile.claimedMissions
                    val progress = safeProfile.mixedPacksOpened.coerceAtMost(def.targetPacks)
                    MissionUiItem(
                        definition = def,
                        currentProgress = progress,
                        isClaimed = claimed,
                        canClaim = !claimed && safeProfile.mixedPacksOpened >= def.targetPacks
                    )
                }

                MissionKind.ONE_PIECE_PACKS -> {
                    val claimed = def.id in safeProfile.claimedMissions
                    val progress = safeProfile.onePiecePacksOpened.coerceAtMost(def.targetPacks)
                    MissionUiItem(
                        definition = def,
                        currentProgress = progress,
                        isClaimed = claimed,
                        canClaim = !claimed && safeProfile.onePiecePacksOpened >= def.targetPacks
                    )
                }

                MissionKind.JOJO_PACKS -> {
                    val claimed = def.id in safeProfile.claimedMissions
                    val progress = safeProfile.jojoPacksOpened.coerceAtMost(def.targetPacks)
                    MissionUiItem(
                        definition = def,
                        currentProgress = progress,
                        isClaimed = claimed,
                        canClaim = !claimed && safeProfile.jojoPacksOpened >= def.targetPacks
                    )
                }
            }
        }
    }
}
