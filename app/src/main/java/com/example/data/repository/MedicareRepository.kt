package com.example.data.repository

import com.example.data.local.AppPreferences
import com.example.data.local.AssessmentDao
import com.example.data.local.AssessmentEntity
import com.example.data.local.SessionPreferences
import com.example.data.local.UserDao
import com.example.data.local.UserEntity
import com.example.data.remote.DiabetesPredictRequest
import com.example.data.remote.HealthResponse
import com.example.data.remote.HeartPredictRequest
import com.example.data.remote.MlClientProvider
import com.example.data.remote.ModelsInfoResponse
import com.example.data.security.PasswordHasher
import com.example.domain.DemoScreeningEvaluator
import com.example.domain.ValidatedDiabetesInput
import com.example.domain.ValidatedHeartInput
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

sealed interface PredictionOutcome {
    data class Success(val assessment: AssessmentEntity) : PredictionOutcome
    data class BackendNotConfigured(val message: String) : PredictionOutcome
    data class Error(val message: String) : PredictionOutcome
}

class MedicareRepository(
    private val userDao: UserDao,
    private val assessmentDao: AssessmentDao,
    private val sessionPreferences: SessionPreferences
) {
    val preferencesFlow: Flow<AppPreferences> = sessionPreferences.preferencesFlow

    fun observeUser(userId: String): Flow<UserEntity?> = userDao.observeUser(userId)

    fun observeAssessments(userId: String): Flow<List<AssessmentEntity>> =
        assessmentDao.observeAssessmentsForUser(userId)

    fun observeAssessment(userId: String, assessmentId: String): Flow<AssessmentEntity?> =
        assessmentDao.observeAssessmentById(userId, assessmentId)

    suspend fun setSplashSeen() {
        sessionPreferences.setSplashSeen(true)
    }

    suspend fun registerUser(
        email: String,
        password: String,
        securityQuestion: String,
        securityAnswer: String
    ): Result<UserEntity> {
        return try {
            val cleanEmail = email.trim().lowercase()
            if (userDao.getUserByEmail(cleanEmail) != null) {
                return Result.failure(IllegalArgumentException("An account with this email already exists."))
            }
            if (securityAnswer.trim().length < 2) {
                return Result.failure(IllegalArgumentException("Please enter a recovery answer (at least 2 characters)."))
            }
            val pwdHash = PasswordHasher.hash(password)
            val ansHash = PasswordHasher.hash(securityAnswer.trim().lowercase())
            val now = System.currentTimeMillis()
            val user = UserEntity(
                id = UUID.randomUUID().toString(),
                email = cleanEmail,
                passwordHash = pwdHash.hashBase64,
                passwordSalt = pwdHash.saltBase64,
                securityQuestion = securityQuestion.trim(),
                securityAnswerHash = ansHash.hashBase64,
                securityAnswerSalt = ansHash.saltBase64,
                createdAt = now,
                updatedAt = now
            )
            userDao.insertUser(user)
            sessionPreferences.setActiveUserId(user.id)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginUser(email: String, password: String): Result<UserEntity> {
        return try {
            val cleanEmail = email.trim().lowercase()
            val user = userDao.getUserByEmail(cleanEmail)
                ?: return Result.failure(IllegalArgumentException("No account found for that email address."))
            val valid = PasswordHasher.verify(password, user.passwordHash, user.passwordSalt)
            if (!valid) {
                return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
            }
            sessionPreferences.setActiveUserId(user.id)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getRecoveryQuestionForEmail(email: String): Result<String> {
        val user = userDao.getUserByEmail(email.trim().lowercase())
            ?: return Result.failure(IllegalArgumentException("No local account matches that email."))
        return Result.success(user.securityQuestion)
    }

    suspend fun resetPasswordWithRecoveryAnswer(
        email: String,
        recoveryAnswer: String,
        newPassword: String
    ): Result<Unit> {
        return try {
            val user = userDao.getUserByEmail(email.trim().lowercase())
                ?: return Result.failure(IllegalArgumentException("Account not found."))
            val ok = PasswordHasher.verify(
                recoveryAnswer.trim().lowercase(),
                user.securityAnswerHash,
                user.securityAnswerSalt
            )
            if (!ok) {
                return Result.failure(IllegalArgumentException("Recovery answer does not match."))
            }
            val newHash = PasswordHasher.hash(newPassword)
            userDao.updateUser(
                user.copy(
                    passwordHash = newHash.hashBase64,
                    passwordSalt = newHash.saltBase64,
                    updatedAt = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun changePassword(userId: String, currentPassword: String, newPassword: String): Result<Unit> {
        return try {
            val user = userDao.getUserById(userId)
                ?: return Result.failure(IllegalStateException("User not found."))
            if (!PasswordHasher.verify(currentPassword, user.passwordHash, user.passwordSalt)) {
                return Result.failure(IllegalArgumentException("Current password is incorrect."))
            }
            val newHash = PasswordHasher.hash(newPassword)
            userDao.updateUser(
                user.copy(
                    passwordHash = newHash.hashBase64,
                    passwordSalt = newHash.saltBase64,
                    updatedAt = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateProfile(
        userId: String,
        fullName: String,
        age: Int,
        gender: String,
        heightCm: Double?,
        weightKg: Double?,
        knownConditions: String,
        consentGiven: Boolean,
        markOnboarded: Boolean
    ): Result<Unit> {
        return try {
            val existing = userDao.getUserById(userId)
                ?: return Result.failure(IllegalStateException("User not found."))
            userDao.updateUser(
                existing.copy(
                    fullName = fullName.trim(),
                    age = age,
                    gender = gender,
                    heightCm = heightCm,
                    weightKg = weightKg,
                    knownConditions = knownConditions.trim(),
                    consentGiven = consentGiven,
                    onboardingCompleted = existing.onboardingCompleted || markOnboarded,
                    updatedAt = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateConsent(userId: String, consentGiven: Boolean): Result<Unit> {
        return try {
            val existing = userDao.getUserById(userId)
                ?: return Result.failure(IllegalStateException("User not found."))
            userDao.updateUser(
                existing.copy(
                    consentGiven = consentGiven,
                    updatedAt = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        sessionPreferences.clearUserSession()
    }

    suspend fun deleteAccount(userId: String): Result<Unit> {
        return try {
            assessmentDao.deleteAllForUser(userId)
            userDao.deleteUserById(userId)
            sessionPreferences.clearUserSession()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAssessment(userId: String, assessmentId: String): Result<Unit> {
        return try {
            assessmentDao.deleteAssessment(userId, assessmentId)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveMlBackendConfig(url: String, demoModeEnabled: Boolean) {
        sessionPreferences.setMlBackendUrl(url)
        sessionPreferences.setDemoModeEnabled(demoModeEnabled)
    }

    suspend fun setDemoModeEnabled(enabled: Boolean) {
        sessionPreferences.setDemoModeEnabled(enabled)
    }

    suspend fun testMlConnection(url: String): Result<Pair<HealthResponse, ModelsInfoResponse?>> {
        val service = MlClientProvider.createService(url)
            ?: return Result.failure(IllegalArgumentException("Enter a valid http:// or https:// URL (e.g., http://10.0.2.2:8000)."))
        return try {
            val health = service.getHealth()
            val modelsInfo = runCatching { service.getModelsInfo() }.getOrNull()
            Result.success(health to modelsInfo)
        } catch (e: Exception) {
            Result.failure(Exception("Unable to reach ML backend: ${e.localizedMessage ?: "Network error"}"))
        }
    }

    suspend fun runDiabetesPrediction(userId: String, input: ValidatedDiabetesInput): PredictionOutcome {
        val prefs = sessionPreferences.preferencesFlow.first()
        val inputsJson = JSONObject().apply {
            put("Pregnancies", "${input.pregnancies} count")
            put("Glucose (2h Plasma)", "${input.glucose} mg/dL")
            put("Diastolic Blood Pressure", "${input.bloodPressure} mm Hg")
            put("Triceps Skin Thickness", "${input.skinThickness} mm")
            put("2-Hour Serum Insulin", "${input.insulin} µU/mL")
            put("BMI", "${String.format("%.1f", input.bmi)} kg/m²")
            put("Diabetes Pedigree Function", String.format("%.2f", input.diabetesPedigree))
            put("Age", "${input.age} years")
        }.toString()

        val service = MlClientProvider.createService(prefs.mlBackendUrl)
        if (service != null) {
            return try {
                val res = service.predictDiabetes(
                    DiabetesPredictRequest(
                        pregnancies = input.pregnancies,
                        glucose = input.glucose,
                        bloodPressure = input.bloodPressure,
                        skinThickness = input.skinThickness,
                        insulin = input.insulin,
                        bmi = input.bmi,
                        diabetesPedigreeFunction = input.diabetesPedigree,
                        age = input.age
                    )
                )
                val recommendations = buildDiabetesRecommendations(res.riskCategory)
                val entity = AssessmentEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    type = "DIABETES",
                    riskCategory = res.riskCategory,
                    probability = res.probability,
                    isDemoMode = false,
                    modelName = res.modelName,
                    datasetName = res.dataset,
                    testRocAuc = res.testRocAuc,
                    inputsJson = inputsJson,
                    summaryText = "Trained ${res.modelName} evaluated your entered parameters and estimated a ${(res.probability * 100).toInt()}% statistical probability score (${res.riskCategory}). This is an educational risk estimate, not a medical diagnosis.",
                    recommendationsJson = JSONArray(recommendations).toString()
                )
                assessmentDao.insertAssessment(entity)
                PredictionOutcome.Success(entity)
            } catch (e: Exception) {
                if (prefs.demoModeEnabled) {
                    saveDemoDiabetes(userId, input, inputsJson)
                } else {
                    PredictionOutcome.Error("ML backend call failed: ${e.localizedMessage ?: "Unable to connect"}. Check your FastAPI server URL in Profile & Settings, or enable clearly-labelled Demo Mode.")
                }
            }
        }

        return if (prefs.demoModeEnabled) {
            saveDemoDiabetes(userId, input, inputsJson)
        } else {
            PredictionOutcome.BackendNotConfigured(
                "No FastAPI ML backend is currently connected. Configure your FastAPI endpoint in Profile & Settings, or enable clearly-labelled Demo Mode for an offline parameter check."
            )
        }
    }

    private suspend fun saveDemoDiabetes(
        userId: String,
        input: ValidatedDiabetesInput,
        inputsJson: String
    ): PredictionOutcome {
        val eval = DemoScreeningEvaluator.evaluateDiabetes(input)
        val entity = AssessmentEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            type = "DIABETES",
            riskCategory = eval.riskCategory,
            probability = null,
            isDemoMode = true,
            modelName = "Demo Mode (Offline Parameter Check — No ML Model)",
            datasetName = "Pima Indians Diabetes Schema (Reference Range Screening Only)",
            testRocAuc = null,
            inputsJson = inputsJson,
            summaryText = eval.summaryText,
            recommendationsJson = JSONArray(eval.recommendations).toString()
        )
        assessmentDao.insertAssessment(entity)
        return PredictionOutcome.Success(entity)
    }

    suspend fun runHeartPrediction(userId: String, input: ValidatedHeartInput): PredictionOutcome {
        val prefs = sessionPreferences.preferencesFlow.first()
        val cpLabel = when (input.cp) {
            0 -> "Typical Angina"
            1 -> "Atypical Angina"
            2 -> "Non-Anginal Pain"
            else -> "Asymptomatic"
        }
        val ecgLabel = when (input.restecg) {
            0 -> "Normal"
            1 -> "ST-T Wave Abnormality"
            else -> "Left Ventricular Hypertrophy"
        }
        val slopeLabel = when (input.slope) {
            0 -> "Upsloping"
            1 -> "Flat"
            else -> "Downsloping"
        }

        val inputsJson = JSONObject().apply {
            put("Age", "${input.age} years")
            put("Sex", if (input.sex == 1) "Male" else "Female")
            put("Chest Pain Type", cpLabel)
            put("Resting Blood Pressure", "${input.trestbps.toInt()} mm Hg")
            put("Serum Cholesterol", "${input.chol.toInt()} mg/dL")
            put("Fasting Blood Sugar > 120", if (input.fbs == 1) "Yes" else "No")
            put("Resting ECG", ecgLabel)
            put("Max Heart Rate", "${input.thalach.toInt()} bpm")
            put("Exercise-Induced Angina", if (input.exang == 1) "Yes" else "No")
            put("ST Depression (Oldpeak)", "${String.format("%.1f", input.oldpeak)} mm")
            put("Peak Exercise ST Slope", slopeLabel)
        }.toString()

        val service = MlClientProvider.createService(prefs.mlBackendUrl)
        if (service != null) {
            return try {
                val res = service.predictHeart(
                    HeartPredictRequest(
                        age = input.age,
                        sex = input.sex,
                        cp = input.cp,
                        trestbps = input.trestbps,
                        chol = input.chol,
                        fbs = input.fbs,
                        restecg = input.restecg,
                        thalach = input.thalach,
                        exang = input.exang,
                        oldpeak = input.oldpeak,
                        slope = input.slope
                    )
                )
                val recommendations = buildHeartRecommendations(res.riskCategory)
                val entity = AssessmentEntity(
                    id = UUID.randomUUID().toString(),
                    userId = userId,
                    type = "HEART_DISEASE",
                    riskCategory = res.riskCategory,
                    probability = res.probability,
                    isDemoMode = false,
                    modelName = res.modelName,
                    datasetName = res.dataset,
                    testRocAuc = res.testRocAuc,
                    inputsJson = inputsJson,
                    summaryText = "Trained ${res.modelName} evaluated your entered clinical features and estimated a ${(res.probability * 100).toInt()}% statistical probability score (${res.riskCategory}). This is an educational risk estimate, not a medical diagnosis.",
                    recommendationsJson = JSONArray(recommendations).toString()
                )
                assessmentDao.insertAssessment(entity)
                PredictionOutcome.Success(entity)
            } catch (e: Exception) {
                if (prefs.demoModeEnabled) {
                    saveDemoHeart(userId, input, inputsJson)
                } else {
                    PredictionOutcome.Error("ML backend call failed: ${e.localizedMessage ?: "Unable to connect"}. Check your FastAPI server URL in Profile & Settings, or enable clearly-labelled Demo Mode.")
                }
            }
        }

        return if (prefs.demoModeEnabled) {
            saveDemoHeart(userId, input, inputsJson)
        } else {
            PredictionOutcome.BackendNotConfigured(
                "No FastAPI ML backend is currently connected. Configure your FastAPI endpoint in Profile & Settings, or enable clearly-labelled Demo Mode for an offline parameter check."
            )
        }
    }

    private suspend fun saveDemoHeart(
        userId: String,
        input: ValidatedHeartInput,
        inputsJson: String
    ): PredictionOutcome {
        val eval = DemoScreeningEvaluator.evaluateHeart(input)
        val entity = AssessmentEntity(
            id = UUID.randomUUID().toString(),
            userId = userId,
            type = "HEART_DISEASE",
            riskCategory = eval.riskCategory,
            probability = null,
            isDemoMode = true,
            modelName = "Demo Mode (Offline Parameter Check — No ML Model)",
            datasetName = "UCI Cleveland Heart Disease Schema (Reference Range Screening Only)",
            testRocAuc = null,
            inputsJson = inputsJson,
            summaryText = eval.summaryText,
            recommendationsJson = JSONArray(eval.recommendations).toString()
        )
        assessmentDao.insertAssessment(entity)
        return PredictionOutcome.Success(entity)
    }

    suspend fun exportUserDataJson(userId: String): Result<String> {
        return try {
            val user = userDao.getUserById(userId)
                ?: return Result.failure(IllegalStateException("User not found."))
            val assessments = assessmentDao.getAssessmentsForUserOnce(userId)
            val root = JSONObject().apply {
                put("exported_at_epoch_ms", System.currentTimeMillis())
                put("user_profile", JSONObject().apply {
                    put("full_name", user.fullName)
                    put("email", user.email)
                    put("age", user.age)
                    put("gender", user.gender)
                    put("height_cm", user.heightCm)
                    put("weight_kg", user.weightKg)
                    put("known_conditions", user.knownConditions)
                    put("consent_given", user.consentGiven)
                })
                val arr = JSONArray()
                assessments.forEach { a ->
                    arr.put(JSONObject().apply {
                        put("id", a.id)
                        put("type", a.type)
                        put("risk_category", a.riskCategory)
                        put("probability", a.probability ?: JSONObject.NULL)
                        put("is_demo_mode", a.isDemoMode)
                        put("model_name", a.modelName)
                        put("dataset_name", a.datasetName)
                        put("inputs", JSONObject(a.inputsJson))
                        put("summary", a.summaryText)
                        put("created_at_epoch_ms", a.createdAt)
                    })
                }
                put("assessments", arr)
            }
            Result.success(root.toString(2))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun buildDiabetesRecommendations(riskCategory: String): List<String> = listOf(
        "Share these values ($riskCategory) with your primary care physician for formal lab testing (fasting glucose / HbA1c).",
        "Do not start, stop, or alter any prescribed medication based on a software screening estimate.",
        "Focus on balanced nutrition, adequate hydration, and regular physical activity appropriate for your fitness level.",
        "Seek prompt medical attention if you experience severe thirst, frequent urination, unexplained weight loss, or blurred vision."
    )

    private fun buildHeartRecommendations(riskCategory: String): List<String> = listOf(
        "Review this screening summary ($riskCategory) with a healthcare professional or cardiologist.",
        "Never discontinue prescribed cardiovascular medications based on an educational risk score.",
        "Maintain blood pressure and lipid monitoring through routine clinical visits.",
        "Seek emergency medical care immediately if you develop chest pressure, shortness of breath, cold sweats, or radiating pain."
    )
}
