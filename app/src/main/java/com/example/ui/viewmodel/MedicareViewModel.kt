package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppPreferences
import com.example.data.local.AssessmentEntity
import com.example.data.local.UserEntity
import com.example.data.remote.HealthResponse
import com.example.data.remote.ModelsInfoResponse
import com.example.data.repository.MedicareRepository
import com.example.data.repository.PredictionOutcome
import com.example.domain.DiabetesFormState
import com.example.domain.FormValidators
import com.example.domain.HeartFormState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AuthEntryState {
    data object Loading : AuthEntryState
    data object Splash : AuthEntryState
    data object Unauthenticated : AuthEntryState
    data class NeedsOnboarding(val user: UserEntity) : AuthEntryState
    data class Authenticated(val user: UserEntity) : AuthEntryState
}

data class BackendConnectionState(
    val isTesting: Boolean = false,
    val isConnected: Boolean = false,
    val statusMessage: String = "Not tested",
    val health: HealthResponse? = null,
    val modelsInfo: ModelsInfoResponse? = null
)

data class PredictionUiState(
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val needsBackendConfig: Boolean = false,
    val completedAssessmentId: String? = null
)

class MedicareViewModel(
    private val repository: MedicareRepository
) : ViewModel() {

    val preferences: StateFlow<AppPreferences> = repository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = AppPreferences()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentUser: StateFlow<UserEntity?> = preferences
        .map { it.activeUserId }
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(null) else repository.observeUser(uid)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val assessments: StateFlow<List<AssessmentEntity>> = preferences
        .map { it.activeUserId }
        .flatMapLatest { uid ->
            if (uid.isNullOrBlank()) flowOf(emptyList()) else repository.observeAssessments(uid)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authBusy = MutableStateFlow(false)
    val authBusy: StateFlow<Boolean> = _authBusy.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _backendState = MutableStateFlow(BackendConnectionState())
    val backendState: StateFlow<BackendConnectionState> = _backendState.asStateFlow()

    private val _diabetesForm = MutableStateFlow(DiabetesFormState())
    val diabetesForm: StateFlow<DiabetesFormState> = _diabetesForm.asStateFlow()

    private val _diabetesErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val diabetesErrors: StateFlow<Map<String, String>> = _diabetesErrors.asStateFlow()

    private val _heartForm = MutableStateFlow(HeartFormState())
    val heartForm: StateFlow<HeartFormState> = _heartForm.asStateFlow()

    private val _heartErrors = MutableStateFlow<Map<String, String>>(emptyMap())
    val heartErrors: StateFlow<Map<String, String>> = _heartErrors.asStateFlow()

    private val _predictionUiState = MutableStateFlow(PredictionUiState())
    val predictionUiState: StateFlow<PredictionUiState> = _predictionUiState.asStateFlow()

    private val _sessionInitialized = MutableStateFlow(false)
    val sessionInitialized: StateFlow<Boolean> = _sessionInitialized.asStateFlow()

    init {
        viewModelScope.launch {
            val prefs = repository.preferencesFlow.collect {
                if (!_sessionInitialized.value) {
                    _sessionInitialized.value = true
                }
            }
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun clearAuthError() {
        _authError.value = null
    }

    fun completeSplash() {
        viewModelScope.launch {
            repository.setSplashSeen()
        }
    }

    fun login(email: String, password: String) {
        val emailErr = FormValidators.validateEmail(email)
        if (emailErr != null) {
            _authError.value = emailErr
            return
        }
        if (password.isBlank()) {
            _authError.value = "Password is required."
            return
        }
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            repository.loginUser(email, password)
                .onFailure { _authError.value = it.message ?: "Login failed." }
            _authBusy.value = false
        }
    }

    fun signUp(
        email: String,
        password: String,
        confirmPassword: String,
        securityQuestion: String,
        securityAnswer: String
    ) {
        val emailErr = FormValidators.validateEmail(email)
        if (emailErr != null) {
            _authError.value = emailErr
            return
        }
        val pwdErr = FormValidators.validatePassword(password)
        if (pwdErr != null) {
            _authError.value = pwdErr
            return
        }
        if (password != confirmPassword) {
            _authError.value = "Passwords do not match."
            return
        }
        if (securityAnswer.trim().length < 2) {
            _authError.value = "Enter a recovery answer (at least 2 characters)."
            return
        }
        viewModelScope.launch {
            _authBusy.value = true
            _authError.value = null
            repository.registerUser(email, password, securityQuestion, securityAnswer)
                .onFailure { _authError.value = it.message ?: "Registration failed." }
            _authBusy.value = false
        }
    }

    suspend fun lookupRecoveryQuestion(email: String): Result<String> {
        val emailErr = FormValidators.validateEmail(email)
        if (emailErr != null) return Result.failure(IllegalArgumentException(emailErr))
        return repository.getRecoveryQuestionForEmail(email)
    }

    suspend fun resetPassword(email: String, answer: String, newPassword: String): Result<Unit> {
        val pwdErr = FormValidators.validatePassword(newPassword)
        if (pwdErr != null) return Result.failure(IllegalArgumentException(pwdErr))
        return repository.resetPasswordWithRecoveryAnswer(email, answer, newPassword)
    }

    fun saveOnboarding(
        fullName: String,
        age: Int,
        gender: String,
        heightCm: Double?,
        weightKg: Double?,
        knownConditions: String,
        consentGiven: Boolean
    ) {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.updateProfile(
                userId = uid,
                fullName = fullName,
                age = age,
                gender = gender,
                heightCm = heightCm,
                weightKg = weightKg,
                knownConditions = knownConditions,
                consentGiven = consentGiven,
                markOnboarded = true
            ).onSuccess {
                _snackbarMessage.value = "Profile saved. Welcome to Medicare AI."
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Unable to save profile."
            }
        }
    }

    fun updateProfileDetails(
        fullName: String,
        age: Int,
        gender: String,
        heightCm: Double?,
        weightKg: Double?,
        knownConditions: String,
        consentGiven: Boolean
    ) {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.updateProfile(
                userId = uid,
                fullName = fullName,
                age = age,
                gender = gender,
                heightCm = heightCm,
                weightKg = weightKg,
                knownConditions = knownConditions,
                consentGiven = consentGiven,
                markOnboarded = false
            ).onSuccess {
                _snackbarMessage.value = "Profile updated."
            }.onFailure {
                _snackbarMessage.value = it.message ?: "Failed to update profile."
            }
        }
    }

    fun updateConsent(consentGiven: Boolean) {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.updateConsent(uid, consentGiven)
            _snackbarMessage.value = if (consentGiven) {
                "Health-data processing consent enabled."
            } else {
                "Consent withdrawn. New assessments require active consent."
            }
        }
    }

    fun changePassword(currentPwd: String, newPwd: String, onDone: (Result<Unit>) -> Unit) {
        val uid = currentUser.value?.id ?: return
        val pwdErr = FormValidators.validatePassword(newPwd)
        if (pwdErr != null) {
            onDone(Result.failure(IllegalArgumentException(pwdErr)))
            return
        }
        viewModelScope.launch {
            val res = repository.changePassword(uid, currentPwd, newPwd)
            onDone(res)
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            resetDiabetesForm()
            resetHeartForm()
            _predictionUiState.value = PredictionUiState()
        }
    }

    fun deleteAccount(onComplete: () -> Unit) {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.deleteAccount(uid)
                .onSuccess {
                    resetDiabetesForm()
                    resetHeartForm()
                    onComplete()
                }
                .onFailure {
                    _snackbarMessage.value = it.message ?: "Failed to delete account."
                }
        }
    }

    fun deleteAssessment(assessmentId: String) {
        val uid = currentUser.value?.id ?: return
        viewModelScope.launch {
            repository.deleteAssessment(uid, assessmentId)
                .onSuccess { _snackbarMessage.value = "Assessment deleted." }
                .onFailure { _snackbarMessage.value = it.message ?: "Could not delete assessment." }
        }
    }

    fun saveAndTestMlBackend(url: String, demoModeEnabled: Boolean) {
        viewModelScope.launch {
            repository.saveMlBackendConfig(url, demoModeEnabled)
            if (url.isBlank()) {
                _backendState.value = BackendConnectionState(
                    isTesting = false,
                    isConnected = false,
                    statusMessage = if (demoModeEnabled) {
                        "No backend URL configured. Demo Mode active."
                    } else {
                        "No ML backend URL configured."
                    }
                )
                return@launch
            }
            _backendState.update { it.copy(isTesting = true, statusMessage = "Testing FastAPI connection...") }
            repository.testMlConnection(url)
                .onSuccess { (health, info) ->
                    _backendState.value = BackendConnectionState(
                        isTesting = false,
                        isConnected = health.status == "ok",
                        statusMessage = "Connected (${health.status})",
                        health = health,
                        modelsInfo = info
                    )
                    _snackbarMessage.value = "Connected to FastAPI ML service."
                }
                .onFailure { err ->
                    _backendState.value = BackendConnectionState(
                        isTesting = false,
                        isConnected = false,
                        statusMessage = err.message ?: "Connection failed"
                    )
                }
        }
    }

    fun setDemoModeEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDemoModeEnabled(enabled)
            _snackbarMessage.value = if (enabled) {
                "Demo Mode enabled (offline educational check only)."
            } else {
                "Demo Mode disabled."
            }
        }
    }

    fun updateDiabetesForm(transform: (DiabetesFormState) -> DiabetesFormState) {
        _diabetesForm.update(transform)
    }

    fun prefillDiabetesFromProfile() {
        val user = currentUser.value ?: return
        val bmiVal = if (user.heightCm != null && user.heightCm > 0 && user.weightKg != null && user.weightKg > 0) {
            val hMeters = user.heightCm / 100.0
            String.format("%.1f", user.weightKg / (hMeters * hMeters))
        } else null
        _diabetesForm.update { state ->
            state.copy(
                age = state.age.ifBlank { user.age?.toString() ?: "" },
                bmi = state.bmi.ifBlank { bmiVal ?: "" }
            )
        }
    }

    fun resetDiabetesForm() {
        _diabetesForm.value = DiabetesFormState()
        _diabetesErrors.value = emptyMap()
    }

    fun submitDiabetesForm() {
        val user = currentUser.value ?: return
        if (!user.consentGiven) {
            _predictionUiState.value = PredictionUiState(
                errorMessage = "Health-data processing consent is required. Enable it in Profile & Settings."
            )
            return
        }
        val (errors, validated) = FormValidators.validateDiabetesForm(_diabetesForm.value)
        _diabetesErrors.value = errors
        if (validated == null) return

        viewModelScope.launch {
            _predictionUiState.value = PredictionUiState(isSubmitting = true)
            when (val outcome = repository.runDiabetesPrediction(user.id, validated)) {
                is PredictionOutcome.Success -> {
                    _predictionUiState.value = PredictionUiState(completedAssessmentId = outcome.assessment.id)
                }
                is PredictionOutcome.BackendNotConfigured -> {
                    _predictionUiState.value = PredictionUiState(
                        needsBackendConfig = true,
                        errorMessage = outcome.message
                    )
                }
                is PredictionOutcome.Error -> {
                    _predictionUiState.value = PredictionUiState(errorMessage = outcome.message)
                }
            }
        }
    }

    fun updateHeartForm(transform: (HeartFormState) -> HeartFormState) {
        _heartForm.update(transform)
    }

    fun prefillHeartFromProfile() {
        val user = currentUser.value ?: return
        val inferredSex = when (user.gender) {
            "Male" -> 1
            "Female" -> 0
            else -> null
        }
        _heartForm.update { state ->
            state.copy(
                age = state.age.ifBlank { user.age?.toString() ?: "" },
                sex = state.sex ?: inferredSex
            )
        }
    }

    fun resetHeartForm() {
        _heartForm.value = HeartFormState()
        _heartErrors.value = emptyMap()
    }

    fun submitHeartForm() {
        val user = currentUser.value ?: return
        if (!user.consentGiven) {
            _predictionUiState.value = PredictionUiState(
                errorMessage = "Health-data processing consent is required. Enable it in Profile & Settings."
            )
            return
        }
        val (errors, validated) = FormValidators.validateHeartForm(_heartForm.value)
        _heartErrors.value = errors
        if (validated == null) return

        viewModelScope.launch {
            _predictionUiState.value = PredictionUiState(isSubmitting = true)
            when (val outcome = repository.runHeartPrediction(user.id, validated)) {
                is PredictionOutcome.Success -> {
                    _predictionUiState.value = PredictionUiState(completedAssessmentId = outcome.assessment.id)
                }
                is PredictionOutcome.BackendNotConfigured -> {
                    _predictionUiState.value = PredictionUiState(
                        needsBackendConfig = true,
                        errorMessage = outcome.message
                    )
                }
                is PredictionOutcome.Error -> {
                    _predictionUiState.value = PredictionUiState(errorMessage = outcome.message)
                }
            }
        }
    }

    fun clearPredictionNavigation() {
        _predictionUiState.update { it.copy(completedAssessmentId = null, errorMessage = null, needsBackendConfig = false) }
    }

    suspend fun exportJsonForCurrentUser(): Result<String> {
        val uid = currentUser.value?.id ?: return Result.failure(IllegalStateException("Not signed in."))
        return repository.exportUserDataJson(uid)
    }

    class Factory(private val repository: MedicareRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MedicareViewModel(repository) as T
        }
    }
}
