package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.MedicareDatabase
import com.example.data.local.SessionPreferences
import com.example.data.repository.MedicareRepository
import com.example.data.repository.PredictionOutcome
import com.example.domain.ValidatedDiabetesInput
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Medicare AI", appName)
    }

    @Test
    fun `repository auth onboarding demo prediction and deletion flow`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, MedicareDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = SessionPreferences(context)
        val repo = MedicareRepository(db.userDao(), db.assessmentDao(), prefs)

        try {
            val reg = repo.registerUser(
                email = "patient@example.com",
                password = "Password123",
                securityQuestion = "City?",
                securityAnswer = "Chennai"
            )
            assertTrue(reg.isSuccess)
            val user = reg.getOrThrow()

            val updateRes = repo.updateProfile(
                userId = user.id,
                fullName = "Asha Kumar",
                age = 34,
                gender = "Female",
                heightCm = 162.0,
                weightKg = 64.0,
                knownConditions = "None",
                consentGiven = true,
                markOnboarded = true
            )
            assertTrue(updateRes.isSuccess)

            // Without ML backend configured and Demo Mode off, returns BackendNotConfigured
            val input = ValidatedDiabetesInput(1, 122.0, 74.0, 20.0, 88.0, 24.4, 0.35, 34)
            val unconfigured = repo.runDiabetesPrediction(user.id, input)
            assertTrue(unconfigured is PredictionOutcome.BackendNotConfigured)

            // With Demo Mode explicitly enabled, stores clearly-labelled Demo record with null probability
            repo.setDemoModeEnabled(true)
            val demoOutcome = repo.runDiabetesPrediction(user.id, input)
            assertTrue(demoOutcome is PredictionOutcome.Success)
            val saved = (demoOutcome as PredictionOutcome.Success).assessment
            assertTrue(saved.isDemoMode)
            assertNull(saved.probability)

            val history = repo.observeAssessments(user.id).first()
            assertEquals(1, history.size)

            // Delete account clears user and assessments
            val deleted = repo.deleteAccount(user.id)
            assertTrue(deleted.isSuccess)
            assertNull(db.userDao().getUserById(user.id))
            assertEquals(0, db.assessmentDao().getAssessmentsForUserOnce(user.id).size)
            assertNotNull(prefs)
        } finally {
            db.close()
        }
    }
}
