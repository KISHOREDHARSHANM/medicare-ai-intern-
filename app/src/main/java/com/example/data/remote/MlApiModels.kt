package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class HealthResponse(
    val status: String,
    @Json(name = "diabetes_model_loaded") val diabetesModelLoaded: Boolean = false,
    @Json(name = "heart_model_loaded") val heartModelLoaded: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ModelMetricsDto(
    @Json(name = "cv_roc_auc_mean") val cvRocAucMean: Double? = null,
    @Json(name = "test_accuracy") val testAccuracy: Double? = null,
    @Json(name = "test_precision") val testPrecision: Double? = null,
    @Json(name = "test_recall") val testRecall: Double? = null,
    @Json(name = "test_f1") val testF1: Double? = null,
    @Json(name = "test_roc_auc") val testRocAuc: Double? = null
)

@JsonClass(generateAdapter = true)
data class DiseaseModelInfoDto(
    @Json(name = "selected_model") val selectedModel: String = "",
    @Json(name = "train_samples") val trainSamples: Int = 0,
    @Json(name = "test_samples") val testSamples: Int = 0,
    @Json(name = "selected_metrics") val selectedMetrics: ModelMetricsDto? = null,
    val dataset: String = "",
    val limitations: String = ""
)

@JsonClass(generateAdapter = true)
data class ModelsInfoResponse(
    val diabetes: DiseaseModelInfoDto? = null,
    @Json(name = "heart_disease") val heartDisease: DiseaseModelInfoDto? = null
)

@JsonClass(generateAdapter = true)
data class DiabetesPredictRequest(
    val pregnancies: Int,
    val glucose: Double,
    @Json(name = "blood_pressure") val bloodPressure: Double,
    @Json(name = "skin_thickness") val skinThickness: Double,
    val insulin: Double,
    val bmi: Double,
    @Json(name = "diabetes_pedigree_function") val diabetesPedigreeFunction: Double,
    val age: Int
)

@JsonClass(generateAdapter = true)
data class HeartPredictRequest(
    val age: Int,
    val sex: Int,
    val cp: Int,
    val trestbps: Double,
    val chol: Double,
    val fbs: Int,
    val restecg: Int,
    val thalach: Double,
    val exang: Int,
    val oldpeak: Double,
    val slope: Int
)

@JsonClass(generateAdapter = true)
data class PredictionResponse(
    val disease: String,
    @Json(name = "prediction_class") val predictionClass: Int,
    val probability: Double,
    @Json(name = "risk_category") val riskCategory: String,
    @Json(name = "model_name") val modelName: String,
    val dataset: String,
    @Json(name = "test_roc_auc") val testRocAuc: Double? = null,
    val disclaimer: String = ""
)
