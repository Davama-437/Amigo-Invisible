package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CardCatalog
import com.example.data.CharacterImageRemoteSource
import com.example.data.CollectionRepository
import com.example.model.AlbumType
import com.example.model.CollectedCard
import com.example.model.PackOpenSummary
import com.example.model.PackOpeningRecord
import com.example.model.PackType
import com.example.model.Rarity
import com.example.model.UserProfile
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface PackStage {
    data object Ready : PackStage
    data class Opening(val packCount: Int = 1) : PackStage
    data class Revealing(
        val summary: PackOpenSummary,
        val currentIndex: Int = 0,
        val currentFlipped: Boolean = false,
        val completed: Boolean = false
    ) : PackStage
}

data class ImpactFrameEvent(
    val id: Long,
    val rarity: Rarity,
    val cardName: String
)

data class CollectorUiMeta(
    val selectedPackType: PackType = PackType.MIXED,
    val selectedAlbum: AlbumType = AlbumType.ONE_PIECE,
    val selectedRarityFilter: Rarity? = null,
    val showOwnedOnly: Boolean = false,
    val packStage: PackStage = PackStage.Ready,
    val showDropRatesSheet: Boolean = false,
    val inspectedCardId: String? = null,
    val claimingMissionId: String? = null,
    val impactEvent: ImpactFrameEvent? = null,
    val feedbackMessage: String? = null
)

class CollectorViewModel(
    private val repository: CollectionRepository
) : ViewModel() {

    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile()
            .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing profile", error)
                emit(UiState.Error(error.localizedMessage ?: "Error al cargar el perfil"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val collectedCardsState: StateFlow<UiState<Map<String, CollectedCard>>> =
        repository.observeCollectedCards()
            .map<List<CollectedCard>, UiState<Map<String, CollectedCard>>> { list ->
                UiState.Success(list.associateBy { it.cardId })
            }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing cards", error)
                emit(UiState.Error(error.localizedMessage ?: "Error al cargar las cartas"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val packHistoryState: StateFlow<UiState<List<PackOpeningRecord>>> =
        repository.observePackHistory()
            .map<List<PackOpeningRecord>, UiState<List<PackOpeningRecord>>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing pack history", error)
                emit(UiState.Error(error.localizedMessage ?: "Error al cargar historial"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val characterImagesState: StateFlow<Map<String, String>> =
        repository.observeCharacterImages()
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, "Error observing character images", error)
                emit(emptyMap())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyMap()
            )

    private val _uiMeta = MutableStateFlow(CollectorUiMeta())
    val uiMeta: StateFlow<CollectorUiMeta> = _uiMeta.asStateFlow()

    private var revealSequenceJob: Job? = null
    private var lastImageRefreshAtMillis: Long = 0L

    init {
        viewModelScope.launch {
            repository.ensureUserProfile()
        }
        ensureImagesLoaded(force = true)
    }

    fun ensureImagesLoaded(force: Boolean = false) {
        val totalExpected = CardCatalog.allCards.size + CharacterImageRemoteSource.ALL_LOGO_KEYS.size
        if (characterImagesState.value.size >= totalExpected) return
        val now = System.currentTimeMillis()
        if (!force && now - lastImageRefreshAtMillis < 10_000L) return
        lastImageRefreshAtMillis = now
        viewModelScope.launch {
            repository.refreshMissingCharacterImages()
        }
    }

    fun selectPackType(packType: PackType) {
        _uiMeta.update { it.copy(selectedPackType = packType) }
    }

    fun selectAlbum(album: AlbumType) {
        _uiMeta.update { it.copy(selectedAlbum = album) }
    }

    fun setRarityFilter(rarity: Rarity?) {
        _uiMeta.update { it.copy(selectedRarityFilter = rarity) }
    }

    fun toggleOwnedOnly() {
        _uiMeta.update { it.copy(showOwnedOnly = !it.showOwnedOnly) }
    }

    fun setShowDropRatesSheet(show: Boolean) {
        _uiMeta.update { it.copy(showDropRatesSheet = show) }
    }

    fun inspectCard(cardId: String?) {
        _uiMeta.update { it.copy(inspectedCardId = cardId) }
    }

    fun clearFeedback() {
        _uiMeta.update { it.copy(feedbackMessage = null) }
    }

    fun dismissImpactEvent() {
        _uiMeta.update { it.copy(impactEvent = null) }
    }

    fun openSelectedPack(packCount: Int = 1) {
        val currentStage = _uiMeta.value.packStage
        if (currentStage is PackStage.Opening || currentStage is PackStage.Revealing) return

        val packType = _uiMeta.value.selectedPackType
        revealSequenceJob?.cancel()
        _uiMeta.update {
            it.copy(
                packStage = PackStage.Opening(packCount = packCount),
                impactEvent = null,
                feedbackMessage = null
            )
        }

        viewModelScope.launch {
            delay(520L)
            val result = repository.openBoosterPack(packType, packCount)
            result.onSuccess { summary ->
                _uiMeta.update {
                    it.copy(
                        packStage = PackStage.Revealing(
                            summary = summary,
                            currentIndex = 0,
                            currentFlipped = false,
                            completed = false
                        ),
                        impactEvent = null
                    )
                }
                scheduleAutoProgression()
            }.onFailure { error ->
                _uiMeta.update {
                    it.copy(
                        packStage = PackStage.Ready,
                        impactEvent = null,
                        feedbackMessage = error.localizedMessage ?: "No se pudo abrir el sobre"
                    )
                }
            }
        }
    }

    fun onCurrentCardAction() {
        val stage = _uiMeta.value.packStage as? PackStage.Revealing ?: return
        if (stage.completed) return
        if (!stage.currentFlipped) {
            flipCurrentCard()
        } else {
            advanceToNextCard()
        }
        scheduleAutoProgression()
    }

    fun skipToSummary() {
        revealSequenceJob?.cancel()
        _uiMeta.update { state ->
            val stage = state.packStage as? PackStage.Revealing ?: return@update state
            state.copy(
                packStage = stage.copy(completed = true),
                impactEvent = null
            )
        }
    }

    fun finishPackOpening() {
        revealSequenceJob?.cancel()
        _uiMeta.update { it.copy(packStage = PackStage.Ready, impactEvent = null) }
    }

    private fun flipCurrentCard() {
        _uiMeta.update { state ->
            val stage = state.packStage as? PackStage.Revealing ?: return@update state
            if (stage.completed || stage.currentFlipped) return@update state
            val pulled = stage.summary.cards.getOrNull(stage.currentIndex)
            val impact = if (pulled != null && pulled.card.rarity.isHighQuality) {
                ImpactFrameEvent(
                    id = System.nanoTime(),
                    rarity = pulled.card.rarity,
                    cardName = pulled.card.name
                )
            } else {
                null
            }
            state.copy(
                packStage = stage.copy(currentFlipped = true),
                impactEvent = impact
            )
        }
    }

    private fun advanceToNextCard() {
        _uiMeta.update { state ->
            val stage = state.packStage as? PackStage.Revealing ?: return@update state
            if (stage.completed) return@update state
            val nextIdx = stage.currentIndex + 1
            if (nextIdx < stage.summary.cards.size) {
                state.copy(
                    packStage = stage.copy(
                        currentIndex = nextIdx,
                        currentFlipped = false
                    ),
                    impactEvent = null
                )
            } else {
                state.copy(
                    packStage = stage.copy(completed = true),
                    impactEvent = null
                )
            }
        }
    }

    private fun scheduleAutoProgression() {
        revealSequenceJob?.cancel()
        revealSequenceJob = viewModelScope.launch {
            while (true) {
                val stage = _uiMeta.value.packStage as? PackStage.Revealing ?: break
                if (stage.completed) break

                if (!stage.currentFlipped) {
                    delay(260L)
                    flipCurrentCard()
                } else {
                    val pulled = stage.summary.cards.getOrNull(stage.currentIndex)
                    val isHigh = pulled?.card?.rarity?.isHighQuality == true
                    delay(if (isHigh) 1150L else 900L)
                    while (_uiMeta.value.impactEvent != null) {
                        delay(100L)
                    }
                    if (isHigh) {
                        delay(550L)
                    }
                    advanceToNextCard()
                }
            }
        }
    }

    fun claimMission(missionId: String) {
        if (_uiMeta.value.claimingMissionId != null) return
        _uiMeta.update { it.copy(claimingMissionId = missionId) }
        viewModelScope.launch {
            val result = repository.claimMission(missionId)
            result.onSuccess { awarded ->
                _uiMeta.update {
                    it.copy(
                        claimingMissionId = null,
                        feedbackMessage = "¡Misión completada! +$awarded ${if (awarded == 1) "sobre gratis" else "sobres gratis"}."
                    )
                }
            }.onFailure { err ->
                _uiMeta.update {
                    it.copy(
                        claimingMissionId = null,
                        feedbackMessage = err.localizedMessage ?: "No se pudo reclamar la misión."
                    )
                }
            }
        }
    }

    fun claimBonusCoins() {
        viewModelScope.launch {
            val result = repository.claimBonusCoins()
            result.onSuccess { bonus ->
                _uiMeta.update {
                    it.copy(feedbackMessage = "¡+$bonus monedas recibidas! Abre más sobres.")
                }
            }.onFailure { err ->
                _uiMeta.update {
                    it.copy(feedbackMessage = err.localizedMessage ?: "No se pudieron reclamar monedas.")
                }
            }
        }
    }

    fun resetCollection() {
        revealSequenceJob?.cancel()
        viewModelScope.launch {
            repository.resetCollection()
                .onSuccess {
                    _uiMeta.update {
                        it.copy(
                            packStage = PackStage.Ready,
                            impactEvent = null,
                            feedbackMessage = "Colección reiniciada. ¡Tienes 5 sobres nuevos!"
                        )
                    }
                }
                .onFailure { err ->
                    _uiMeta.update {
                        it.copy(feedbackMessage = err.localizedMessage ?: "No se pudo reiniciar")
                    }
                }
        }
    }

    private companion object {
        const val TAG = "CollectorVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
