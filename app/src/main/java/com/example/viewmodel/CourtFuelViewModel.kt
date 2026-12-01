package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.CourtFuelAiRepository
import com.example.data.AthleteFirestoreRepository
import com.example.data.NutritionEngine
import com.example.model.*
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

private const val TAG = "CourtFuelViewModel"

sealed interface AiUiState {
    data object Idle : AiUiState
    data object Loading : AiUiState
    data class Streaming(val text: String) : AiUiState
    data class Success(val text: String) : AiUiState
    data class Error(val message: String) : AiUiState
}

sealed interface SessionUiState {
    data object Loading : SessionUiState
    data class NeedsOnboarding(
        val language: AppLanguage,
        val isSaving: Boolean,
        val errorMessage: String?
    ) : SessionUiState
    data class Ready(val content: CourtFuelUiState) : SessionUiState
    data class Error(val message: String) : SessionUiState
}

data class CourtFuelUiState(
    val currentTab: AppTab = AppTab.DASHBOARD,
    val selectedMatchStage: MatchTimelineStage = MatchTimelineStage.T_MINUS_4H,
    val profile: AthleteProfile = AthleteProfile(),
    val trainingLoad: TrainingLoadType = TrainingLoadType.SINGLE_TECHNICAL,
    val language: AppLanguage = AppLanguage.IT,
    val delayMinutes: Int = 0,
    val checkedMealIds: Set<String> = emptySet(),
    val swappedMealIds: Set<String> = emptySet(),
    val checkedSupplementIds: Set<String> = emptySet(),
    val targets: MetabolicTargets = NutritionEngine.calculateTargets(AthleteProfile(), TrainingLoadType.SINGLE_TECHNICAL, 0),
    val dailyMeals: List<MealPlanItem> = emptyList(),
    val matchTimelineMeals: List<MealPlanItem> = emptyList(),
    val isotonicFormula: IsotonicBottleFormula = NutritionEngine.buildIsotonicFormula(AthleteProfile()),
    val delayBridge: DelayBridgeProtocol = NutritionEngine.computeDelayBridge(AthleteProfile(), 0),
    val supplements: List<SupplementItem> = emptyList(),
    val isAiSheetOpen: Boolean = false,
    val activeAiMode: AiPromptMode = AiPromptMode.MATCH_D1_PROTOCOL,
    val aiState: AiUiState = AiUiState.Idle,
    val toastMessage: String? = null
)

class CourtFuelViewModel(
    private val repository: AthleteFirestoreRepository,
    private val aiRepo: CourtFuelAiRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    private val _selectedStage = MutableStateFlow(MatchTimelineStage.T_MINUS_4H)
    private val _isAiSheetOpen = MutableStateFlow(false)
    private val _activeAiMode = MutableStateFlow(AiPromptMode.MATCH_D1_PROTOCOL)
    private val _aiState = MutableStateFlow<AiUiState>(AiUiState.Idle)
    private val _toastMessage = MutableStateFlow<String?>(null)
    private val _onboardingLang = MutableStateFlow(AppLanguage.IT)
    private val _isSavingOnboarding = MutableStateFlow(false)
    private val _onboardingError = MutableStateFlow<String?>(null)

    private var aiJob: Job? = null

    private sealed interface DocStreamResult {
        data object Loading : DocStreamResult
        data class Loaded(val doc: AthleteUserDocument?) : DocStreamResult
        data class Failed(val message: String) : DocStreamResult
    }

    private val userDocStream: Flow<DocStreamResult> = repository.observeAthleteProfile(currentUserId)
        .map<AthleteUserDocument?, DocStreamResult> { DocStreamResult.Loaded(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing athlete profile", rootError)
            emit(DocStreamResult.Failed(rootError.message ?: "Impossibile caricare il profilo atleta."))
        }

    val sessionState: StateFlow<SessionUiState> = combine(
        userDocStream,
        _currentTab,
        _selectedStage,
        _isAiSheetOpen,
        _activeAiMode,
        _aiState,
        _toastMessage,
        _onboardingLang,
        _isSavingOnboarding,
        _onboardingError
    ) { values ->
        val docResult = values[0] as DocStreamResult
        val tab = values[1] as AppTab
        val stage = values[2] as MatchTimelineStage
        val sheetOpen = values[3] as Boolean
        val aiMode = values[4] as AiPromptMode
        val aiState = values[5] as AiUiState
        val toast = values[6] as String?
        val onboardingLang = values[7] as AppLanguage
        val isSaving = values[8] as Boolean
        val onboardingErr = values[9] as String?

        when (docResult) {
            DocStreamResult.Loading -> SessionUiState.Loading
            is DocStreamResult.Failed -> SessionUiState.Error(docResult.message)
            is DocStreamResult.Loaded -> {
                val doc = docResult.doc
                if (doc == null) {
                    SessionUiState.NeedsOnboarding(
                        language = onboardingLang,
                        isSaving = isSaving,
                        errorMessage = onboardingErr
                    )
                } else {
                    val profile = doc.toProfile()
                    val load = doc.resolvedTrainingLoad()
                    val delay = doc.resolvedDelayMinutes()
                    val lang = doc.resolvedLanguage()
                    val targets = NutritionEngine.calculateTargets(profile, load, delay)

                    SessionUiState.Ready(
                        CourtFuelUiState(
                            currentTab = tab,
                            selectedMatchStage = stage,
                            profile = profile,
                            trainingLoad = load,
                            language = lang,
                            delayMinutes = delay,
                            checkedMealIds = doc.checkedMealIds.toSet(),
                            swappedMealIds = doc.swappedMealIds.toSet(),
                            checkedSupplementIds = doc.checkedSupplementIds.toSet(),
                            targets = targets,
                            dailyMeals = NutritionEngine.buildDailyPeriodizedMeals(profile, load, targets),
                            matchTimelineMeals = NutritionEngine.buildMatchTimelineMeals(profile, delay),
                            isotonicFormula = NutritionEngine.buildIsotonicFormula(profile),
                            delayBridge = NutritionEngine.computeDelayBridge(profile, delay),
                            supplements = NutritionEngine.buildSupplementStack(profile, delay),
                            isAiSheetOpen = sheetOpen,
                            activeAiMode = aiMode,
                            aiState = aiState,
                            toastMessage = toast
                        )
                    )
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = SessionUiState.Loading
    )

    private fun currentReady(): CourtFuelUiState? = (sessionState.value as? SessionUiState.Ready)?.content

    fun toggleOnboardingLanguage() {
        _onboardingLang.value = if (_onboardingLang.value == AppLanguage.IT) AppLanguage.EN else AppLanguage.IT
    }

    fun submitOnboarding(profile: AthleteProfile, load: TrainingLoadType) {
        viewModelScope.launch {
            _isSavingOnboarding.value = true
            _onboardingError.value = null
            val res = repository.createAthleteProfile(
                userId = currentUserId,
                profile = profile,
                trainingLoad = load,
                language = _onboardingLang.value
            )
            _isSavingOnboarding.value = false
            res.onFailure { err ->
                _onboardingError.value = err.localizedMessage ?: "Errore salvataggio profilo."
            }
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun selectMatchStage(stage: MatchTimelineStage) {
        _selectedStage.value = stage
    }

    fun toggleLanguage() {
        val ready = currentReady() ?: return
        val next = if (ready.language == AppLanguage.IT) AppLanguage.EN else AppLanguage.IT
        viewModelScope.launch {
            val res = repository.updatePartialFields(currentUserId, mapOf("language" to next.name))
            res.onSuccess {
                showToast(if (next == AppLanguage.IT) "Lingua impostata: Italiano" else "Language switched: English")
            }.onFailure {
                showToast(it.localizedMessage ?: "Errore aggiornamento lingua")
            }
        }
    }

    fun selectTrainingLoad(load: TrainingLoadType) {
        val ready = currentReady() ?: return
        viewModelScope.launch {
            val res = repository.updatePartialFields(currentUserId, mapOf("trainingLoad" to load.name))
            res.onSuccess {
                showToast(if (ready.language == AppLanguage.IT) "Carico aggiornato: ${load.shortIt}" else "Load updated: ${load.shortEn}")
            }.onFailure {
                showToast(it.localizedMessage ?: "Errore aggiornamento carico")
            }
        }
    }

    fun setDelayMinutes(minutes: Int) {
        val ready = currentReady() ?: return
        val validDelay = if (minutes in setOf(0, 45, 90, 120)) minutes else 0
        viewModelScope.launch {
            val res = repository.updatePartialFields(currentUserId, mapOf("delayMinutes" to validDelay))
            res.onSuccess {
                val msg = when {
                    validDelay == 0 && ready.language == AppLanguage.IT -> "Orario match ripristinato"
                    validDelay == 0 -> "Match time restored"
                    ready.language == AppLanguage.IT -> "Ritardo +${validDelay}m applicato: caffeina e micro-carbo ricalcolati"
                    else -> "Delay +${validDelay}m applied: caffeine & micro-carbs recalculated"
                }
                showToast(msg)
            }.onFailure {
                showToast(it.localizedMessage ?: "Errore aggiornamento ritardo")
            }
        }
    }

    fun adjustMatchTimeBy(deltaMinutes: Int) {
        val ready = currentReady() ?: return
        val p = ready.profile
        val total = (((p.matchHour * 60 + p.matchMinute + deltaMinutes) % 1440) + 1440) % 1440
        updateProfile(p.copy(matchHour = total / 60, matchMinute = total % 60))
    }

    fun updateProfile(updated: AthleteProfile) {
        viewModelScope.launch {
            val res = repository.updateProfile(currentUserId, updated)
            res.onFailure {
                showToast(it.localizedMessage ?: "Errore salvataggio profilo")
            }
        }
    }

    fun toggleMealChecked(id: String) {
        val ready = currentReady() ?: return
        val current = ready.checkedMealIds
        val updated = if (id in current) current - id else current + id
        viewModelScope.launch {
            repository.updatePartialFields(currentUserId, mapOf("checkedMealIds" to updated.take(30)))
                .onFailure { showToast(it.localizedMessage ?: "Errore aggiornamento pasto") }
        }
    }

    fun toggleMealSwapped(id: String) {
        val ready = currentReady() ?: return
        val current = ready.swappedMealIds
        val updated = if (id in current) current - id else current + id
        viewModelScope.launch {
            repository.updatePartialFields(currentUserId, mapOf("swappedMealIds" to updated.take(30)))
                .onSuccess {
                    showToast(if (ready.language == AppLanguage.IT) "Alternativa clinica sostituita" else "Clinical meal swap applied")
                }
                .onFailure { showToast(it.localizedMessage ?: "Errore sostituzione pasto") }
        }
    }

    fun toggleSupplementChecked(id: String) {
        val ready = currentReady() ?: return
        val current = ready.checkedSupplementIds
        val updated = if (id in current) current - id else current + id
        viewModelScope.launch {
            repository.updatePartialFields(currentUserId, mapOf("checkedSupplementIds" to updated.take(30)))
                .onFailure { showToast(it.localizedMessage ?: "Errore aggiornamento integratore") }
        }
    }

    fun deleteCloudProfile(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteAthleteProfile(currentUserId)
                .onSuccess { onDeleted() }
                .onFailure { showToast(it.localizedMessage ?: "Errore eliminazione dati") }
        }
    }

    fun openAiAssistant(mode: AiPromptMode, autoRun: Boolean = true) {
        _activeAiMode.value = mode
        _isAiSheetOpen.value = true
        if (autoRun) {
            runAiGeneration(mode, customQuery = null)
        }
    }

    fun closeAiAssistant() {
        _isAiSheetOpen.value = false
    }

    fun runAiGeneration(mode: AiPromptMode, customQuery: String? = null) {
        val snapshot = currentReady() ?: return
        aiJob?.cancel()
        _activeAiMode.value = mode
        aiJob = viewModelScope.launch {
            _aiState.value = AiUiState.Loading
            try {
                var finalResult = ""
                aiRepo.streamPerformanceGuidance(
                    mode = mode,
                    profile = snapshot.profile,
                    load = snapshot.trainingLoad,
                    targets = snapshot.targets,
                    delayMinutes = snapshot.delayMinutes,
                    language = snapshot.language,
                    customUserQuery = customQuery
                ).collect { streamed ->
                    finalResult = streamed
                    _aiState.value = AiUiState.Streaming(streamed)
                }
                if (finalResult.isNotBlank()) {
                    _aiState.value = AiUiState.Success(finalResult)
                } else {
                    _aiState.value = AiUiState.Error(
                        if (snapshot.language == AppLanguage.IT) "Risposta vuota dal modello." else "Model returned an empty response."
                    )
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI generation timed out", e)
                _aiState.value = AiUiState.Error(
                    if (snapshot.language == AppLanguage.IT) {
                        "Timeout dopo 60s durante la generazione del protocollo. Riprova."
                    } else {
                        "Protocol generation timed out after 60s. Please retry."
                    }
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                _aiState.value = AiUiState.Error(
                    e.localizedMessage ?: "Firebase AI generation failed."
                )
            }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun showToast(message: String) {
        _toastMessage.value = message
    }
}
