package com.example

import com.example.data.remote.MlClientProvider
import com.example.domain.DemoScreeningEvaluator
import com.example.domain.DiabetesFormState
import com.example.domain.FormValidators
import com.example.domain.HeartFormState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MedicareValidationTest {

    @Test
    fun diabetesValidation_rejectsZerosForPhysiologicalFields() {
        val form = DiabetesFormState(
            pregnancies = "1",
            glucose = "0",
            bloodPressure = "0",
            skinThickness = "0",
            insulin = "0",
            bmi = "0",
            diabetesPedigree = "0.5",
            age = "35"
        )
        val (errors, validated) = FormValidators.validateDiabetesForm(form)
        assertNull(validated)
        assertTrue(errors.containsKey("glucose"))
        assertTrue(errors.containsKey("bloodPressure"))
        assertTrue(errors.containsKey("skinThickness"))
        assertTrue(errors.containsKey("insulin"))
        assertTrue(errors.containsKey("bmi"))
    }

    @Test
    fun diabetesValidation_acceptsValidPimaInputs() {
        val form = DiabetesFormState(
            pregnancies = "2",
            glucose = "128",
            bloodPressure = "74",
            skinThickness = "22",
            insulin = "90",
            bmi = "26.5",
            diabetesPedigree = "0.42",
            age = "38"
        )
        val (errors, validated) = FormValidators.validateDiabetesForm(form)
        assertTrue(errors.isEmpty())
        assertNotNull(validated)
        assertEquals(2, validated!!.pregnancies)
        assertEquals(128.0, validated.glucose, 0.001)
    }

    @Test
    fun heartValidation_requiresAllElevenUciFeatures() {
        val incomplete = HeartFormState(age = "52")
        val (errors, validated) = FormValidators.validateHeartForm(incomplete)
        assertNull(validated)
        assertTrue(errors.containsKey("sex"))
        assertTrue(errors.containsKey("chestPainType"))
        assertTrue(errors.containsKey("restingBp"))
        assertTrue(errors.containsKey("cholesterol"))
        assertTrue(errors.containsKey("stSlope"))
    }

    @Test
    fun heartValidation_acceptsValidUciInputs() {
        val valid = HeartFormState(
            age = "56",
            sex = 1,
            chestPainType = 2,
            restingBp = "132",
            cholesterol = "224",
            fastingBloodSugarHigh = 0,
            restingEcg = 1,
            maxHeartRate = "152",
            exerciseAngina = 0,
            stDepression = "1.1",
            stSlope = 1
        )
        val (errors, validated) = FormValidators.validateHeartForm(valid)
        assertTrue(errors.isEmpty())
        assertNotNull(validated)
        assertEquals(56, validated!!.age)
        assertEquals(1.1, validated.oldpeak, 0.001)
    }

    @Test
    fun demoEvaluator_producesTransparentNonMlSummary() {
        val (_, validated) = FormValidators.validateDiabetesForm(
            DiabetesFormState("0", "160", "92", "25", "110", "31.2", "0.9", "45")
        )
        val eval = DemoScreeningEvaluator.evaluateDiabetes(validated!!)
        assertTrue(eval.riskCategory.startsWith("Demo Preview"))
        assertTrue(eval.summaryText.contains("Not a Trained ML Model"))
    }

    @Test
    fun mlUrlNormalizer_rejectsInvalidSchemes() {
        assertNull(MlClientProvider.normalizeBaseUrl(""))
        assertNull(MlClientProvider.normalizeBaseUrl("ftp://example.com"))
        assertEquals("http://10.0.2.2:8000/", MlClientProvider.normalizeBaseUrl("http://10.0.2.2:8000"))
    }
}
