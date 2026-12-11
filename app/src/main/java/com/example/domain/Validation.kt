package com.example.domain

import android.util.Patterns

data class DiabetesFormState(
    val pregnancies: String = "",
    val glucose: String = "",
    val bloodPressure: String = "",
    val skinThickness: String = "",
    val insulin: String = "",
    val bmi: String = "",
    val diabetesPedigree: String = "",
    val age: String = ""
)

data class ValidatedDiabetesInput(
    val pregnancies: Int,
    val glucose: Double,
    val bloodPressure: Double,
    val skinThickness: Double,
    val insulin: Double,
    val bmi: Double,
    val diabetesPedigree: Double,
    val age: Int
)

data class HeartFormState(
    val age: String = "",
    val sex: Int? = null, // 0 = Female, 1 = Male
    val chestPainType: Int? = null, // 0..3
    val restingBp: String = "",
    val cholesterol: String = "",
    val fastingBloodSugarHigh: Int? = null, // 0 = <=120, 1 = >120
    val restingEcg: Int? = null, // 0..2
    val maxHeartRate: String = "",
    val exerciseAngina: Int? = null, // 0 = No, 1 = Yes
    val stDepression: String = "",
    val stSlope: Int? = null // 0..2
)

data class ValidatedHeartInput(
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

object FormValidators {

    fun validateEmail(email: String): String? {
        val trimmed = email.trim()
        if (trimmed.isEmpty()) return "Email address is required."
        if (!Patterns.EMAIL_ADDRESS.matcher(trimmed).matches()) {
            return "Enter a valid email address."
        }
        return null
    }

    fun validatePassword(password: String): String? {
        if (password.length < 8) return "Password must be at least 8 characters."
        if (!password.any { it.isDigit() } || !password.any { it.isLetter() }) {
            return "Password must include both letters and numbers."
        }
        return null
    }

    fun validateDiabetesForm(form: DiabetesFormState): Pair<Map<String, String>, ValidatedDiabetesInput?> {
        val errors = mutableMapOf<String, String>()

        val preg = form.pregnancies.trim().toIntOrNull()
        if (form.pregnancies.isBlank()) {
            errors["pregnancies"] = "Enter pregnancy count (use 0 if none)."
        } else if (preg == null || preg !in 0..20) {
            errors["pregnancies"] = "Must be a whole number between 0 and 20."
        }

        val glucose = form.glucose.trim().toDoubleOrNull()
        if (form.glucose.isBlank()) {
            errors["glucose"] = "Plasma glucose value is required."
        } else if (glucose == null || glucose == 0.0) {
            errors["glucose"] = "Glucose cannot be 0. Enter a measured reading (40–600 mg/dL)."
        } else if (glucose !in 40.0..600.0) {
            errors["glucose"] = "Enter a physiologically valid glucose level (40–600 mg/dL)."
        }

        val bp = form.bloodPressure.trim().toDoubleOrNull()
        if (form.bloodPressure.isBlank()) {
            errors["bloodPressure"] = "Diastolic blood pressure is required."
        } else if (bp == null || bp == 0.0) {
            errors["bloodPressure"] = "Blood pressure cannot be 0. Enter a reading (30–180 mm Hg)."
        } else if (bp !in 30.0..180.0) {
            errors["bloodPressure"] = "Enter a valid diastolic pressure (30–180 mm Hg)."
        }

        val skin = form.skinThickness.trim().toDoubleOrNull()
        if (form.skinThickness.isBlank()) {
            errors["skinThickness"] = "Triceps skin fold thickness is required."
        } else if (skin == null || skin == 0.0) {
            errors["skinThickness"] = "Skin thickness cannot be 0. Enter a reading (5–99 mm)."
        } else if (skin !in 5.0..99.0) {
            errors["skinThickness"] = "Enter a valid measurement (5–99 mm)."
        }

        val insulin = form.insulin.trim().toDoubleOrNull()
        if (form.insulin.isBlank()) {
            errors["insulin"] = "2-hour serum insulin is required."
        } else if (insulin == null || insulin == 0.0) {
            errors["insulin"] = "Insulin cannot be 0. Enter a lab reading (10–900 µU/mL)."
        } else if (insulin !in 10.0..900.0) {
            errors["insulin"] = "Enter a valid serum insulin value (10–900 µU/mL)."
        }

        val bmi = form.bmi.trim().toDoubleOrNull()
        if (form.bmi.isBlank()) {
            errors["bmi"] = "BMI is required."
        } else if (bmi == null || bmi == 0.0) {
            errors["bmi"] = "BMI cannot be 0. Enter a valid BMI (10.0–70.0 kg/m²)."
        } else if (bmi !in 10.0..70.0) {
            errors["bmi"] = "Enter a valid BMI between 10.0 and 70.0 kg/m²."
        }

        val dpf = form.diabetesPedigree.trim().toDoubleOrNull()
        if (form.diabetesPedigree.isBlank()) {
            errors["diabetesPedigree"] = "Diabetes Pedigree Function score is required."
        } else if (dpf == null || dpf !in 0.05..2.50) {
            errors["diabetesPedigree"] = "Enter a valid score between 0.05 and 2.50."
        }

        val age = form.age.trim().toIntOrNull()
        if (form.age.isBlank()) {
            errors["age"] = "Age is required."
        } else if (age == null || age !in 18..120) {
            errors["age"] = "Age must be between 18 and 120 years."
        }

        if (errors.isNotEmpty()) return errors to null

        return emptyMap<String, String>() to ValidatedDiabetesInput(
            pregnancies = preg!!,
            glucose = glucose!!,
            bloodPressure = bp!!,
            skinThickness = skin!!,
            insulin = insulin!!,
            bmi = bmi!!,
            diabetesPedigree = dpf!!,
            age = age!!
        )
    }

    fun validateHeartForm(form: HeartFormState): Pair<Map<String, String>, ValidatedHeartInput?> {
        val errors = mutableMapOf<String, String>()

        val age = form.age.trim().toIntOrNull()
        if (form.age.isBlank()) {
            errors["age"] = "Age is required."
        } else if (age == null || age !in 18..120) {
            errors["age"] = "Age must be between 18 and 120 years."
        }

        if (form.sex == null) errors["sex"] = "Select biological sex."
        if (form.chestPainType == null) errors["chestPainType"] = "Select chest pain type."

        val bp = form.restingBp.trim().toDoubleOrNull()
        if (form.restingBp.isBlank()) {
            errors["restingBp"] = "Resting blood pressure is required."
        } else if (bp == null || bp !in 70.0..250.0) {
            errors["restingBp"] = "Enter a valid systolic reading (70–250 mm Hg)."
        }

        val chol = form.cholesterol.trim().toDoubleOrNull()
        if (form.cholesterol.isBlank()) {
            errors["cholesterol"] = "Serum cholesterol is required."
        } else if (chol == null || chol !in 100.0..600.0) {
            errors["cholesterol"] = "Enter a valid cholesterol level (100–600 mg/dL)."
        }

        if (form.fastingBloodSugarHigh == null) {
            errors["fastingBloodSugarHigh"] = "Select fasting blood sugar range."
        }
        if (form.restingEcg == null) {
            errors["restingEcg"] = "Select resting ECG finding."
        }

        val maxHr = form.maxHeartRate.trim().toDoubleOrNull()
        if (form.maxHeartRate.isBlank()) {
            errors["maxHeartRate"] = "Maximum heart rate is required."
        } else if (maxHr == null || maxHr !in 50.0..230.0) {
            errors["maxHeartRate"] = "Enter a valid heart rate (50–230 bpm)."
        }

        if (form.exerciseAngina == null) {
            errors["exerciseAngina"] = "Select exercise-induced angina status."
        }

        val oldpeak = form.stDepression.trim().toDoubleOrNull()
        if (form.stDepression.isBlank()) {
            errors["stDepression"] = "ST depression value is required (enter 0.0 if none)."
        } else if (oldpeak == null || oldpeak !in 0.0..8.0) {
            errors["stDepression"] = "Enter a valid ST depression (0.0–8.0 mm)."
        }

        if (form.stSlope == null) {
            errors["stSlope"] = "Select peak exercise ST slope."
        }

        if (errors.isNotEmpty()) return errors to null

        return emptyMap<String, String>() to ValidatedHeartInput(
            age = age!!,
            sex = form.sex!!,
            cp = form.chestPainType!!,
            trestbps = bp!!,
            chol = chol!!,
            fbs = form.fastingBloodSugarHigh!!,
            restecg = form.restingEcg!!,
            thalach = maxHr!!,
            exang = form.exerciseAngina!!,
            oldpeak = oldpeak!!,
            slope = form.stSlope!!
        )
    }
}
