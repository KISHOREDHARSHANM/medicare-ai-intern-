package com.example.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface MlPredictionService {
    @GET("health")
    suspend fun getHealth(): HealthResponse

    @GET("models/info")
    suspend fun getModelsInfo(): ModelsInfoResponse

    @POST("predict/diabetes")
    suspend fun predictDiabetes(@Body request: DiabetesPredictRequest): PredictionResponse

    @POST("predict/heart")
    suspend fun predictHeart(@Body request: HeartPredictRequest): PredictionResponse
}
