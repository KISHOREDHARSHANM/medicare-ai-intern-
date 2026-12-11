package com.example.domain

/**
 * Transparent, clearly labelled Demo Mode screening helper used ONLY when the user explicitly
 * enables Demo Mode while no FastAPI ML backend is connected.
 *
 * IMPORTANT: Never generates random numbers, fake probabilities, or invented accuracy metrics.
 * Probability remains null so the UI accurately displays "N/A (Demo Mode — No ML Model Connected)".
 */
object DemoScreeningEvaluator {

    data class DemoEvaluation(
        val riskCategory: String,
        val summaryText: String,
        val recommendations: List<String>
    )

    fun evaluateDiabetes(input: ValidatedDiabetesInput): DemoEvaluation {
        val flaggedFactors = mutableListOf<String>()
        if (input.glucose >= 140.0) {
            flaggedFactors.add("2-hour glucose (${input.glucose.toInt()} mg/dL) is above typical post-load reference range (140 mg/dL).")
        }
        if (input.bmi >= 30.0) {
            flaggedFactors.add("BMI (${String.format("%.1f", input.bmi)} kg/m²) falls in the elevated weight category (≥ 30.0).")
        } else if (input.bmi >= 25.0) {
            flaggedFactors.add("BMI (${String.format("%.1f", input.bmi)} kg/m²) is in the overweight range (25.0–29.9).")
        }
        if (input.bloodPressure >= 90.0) {
            flaggedFactors.add("Diastolic blood pressure (${input.bloodPressure.toInt()} mm Hg) is elevated (≥ 90 mm Hg).")
        }
        if (input.diabetesPedigree >= 0.80) {
            flaggedFactors.add("Family history index (${String.format("%.2f", input.diabetesPedigree)}) indicates notable hereditary factor.")
        }

        val category = when {
            input.glucose >= 200.0 || flaggedFactors.size >= 3 -> "Demo Preview: Multiple Risk Factors Noted"
            flaggedFactors.isNotEmpty() -> "Demo Preview: Some Factors Outside Reference Range"
            else -> "Demo Preview: Parameters Within Typical Reference Range"
        }

        val summary = buildString {
            append("DEMO MODE (Offline Educational Check — Not a Trained ML Model): ")
            if (flaggedFactors.isEmpty()) {
                append("Your entered glucose, blood pressure, and BMI values fall within standard general reference intervals. ")
            } else {
                append(flaggedFactors.joinToString(" "))
                append(" ")
            }
            append("Connect the FastAPI Scikit-learn backend in Settings to run the trained Pima Diabetes classification model.")
        }

        val recs = listOf(
            "Discuss fasting glucose and HbA1c lab testing with a qualified clinician.",
            "Maintain balanced meals rich in fiber and whole foods while limiting refined sugars.",
            "Aim for regular physical activity as cleared by your healthcare provider.",
            "Connect the FastAPI ML service in Profile & Settings for validated model probability scoring."
        )

        return DemoEvaluation(category, summary, recs)
    }

    fun evaluateHeart(input: ValidatedHeartInput): DemoEvaluation {
        val flaggedFactors = mutableListOf<String>()
        if (input.trestbps >= 140.0) {
            flaggedFactors.add("Resting systolic BP (${input.trestbps.toInt()} mm Hg) is elevated (≥ 140 mm Hg).")
        }
        if (input.chol >= 240.0) {
            flaggedFactors.add("Total cholesterol (${input.chol.toInt()} mg/dL) is above 240 mg/dL.")
        }
        if (input.exang == 1) {
            flaggedFactors.add("Exercise-induced angina was reported.")
        }
        if (input.oldpeak >= 2.0) {
            flaggedFactors.add("ST depression (${String.format("%.1f", input.oldpeak)} mm) warrants clinical review.")
        }
        if (input.fbs == 1) {
            flaggedFactors.add("Fasting blood sugar > 120 mg/dL noted.")
        }

        val category = when {
            input.exang == 1 && input.oldpeak >= 2.0 -> "Demo Preview: Urgent Clinical Follow-Up Advised"
            flaggedFactors.size >= 2 -> "Demo Preview: Multiple Cardiovascular Factors Noted"
            flaggedFactors.size == 1 -> "Demo Preview: One Factor Outside Reference Range"
            else -> "Demo Preview: Parameters Within Typical Reference Range"
        }

        val summary = buildString {
            append("DEMO MODE (Offline Educational Check — Not a Trained ML Model): ")
            if (flaggedFactors.isEmpty()) {
                append("Entered resting blood pressure, cholesterol, and exercise inputs did not cross standard screening flags. ")
            } else {
                append(flaggedFactors.joinToString(" "))
                append(" ")
            }
            append("Connect the FastAPI Scikit-learn backend in Settings to run the trained UCI Heart Disease classification model.")
        }

        val recs = listOf(
            "Schedule a comprehensive cardiovascular checkup and lipid panel with a physician.",
            "Monitor blood pressure regularly using a validated upper-arm cuff.",
            "Seek urgent medical care immediately if you experience chest pain, shortness of breath, dizziness, or pain radiating to the arm or jaw.",
            "Connect the FastAPI ML service in Profile & Settings for validated model probability scoring."
        )

        return DemoEvaluation(category, summary, recs)
    }
}
