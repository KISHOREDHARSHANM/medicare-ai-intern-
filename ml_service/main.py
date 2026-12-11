"""
MEDICARE AI - FastAPI ML Inference Service
Serves validated Scikit-learn classification pipelines for Diabetes and Heart Disease.
"""

import json
from pathlib import Path
from typing import Any, Dict, Optional

import joblib
import pandas as pd
from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

ARTIFACTS_DIR = Path(__file__).parent / "artifacts"
DIABETES_MODEL_PATH = ARTIFACTS_DIR / "diabetes_pipeline.joblib"
HEART_MODEL_PATH = ARTIFACTS_DIR / "heart_pipeline.joblib"
METADATA_PATH = ARTIFACTS_DIR / "model_metadata.json"

DISCLAIMER = (
    "MEDICARE AI provides educational health-risk assessments and is not a substitute "
    "for professional medical advice, diagnosis or treatment. Consult a qualified "
    "healthcare professional for medical decisions."
)

app = FastAPI(
    title="MEDICARE AI ML Inference Service",
    version="1.0.0",
    description="Scikit-learn prediction API for Diabetes and Heart Disease screening.",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["GET", "POST"],
    allow_headers=["*"],
)


class DiabetesInput(BaseModel):
    pregnancies: int = Field(..., ge=0, le=20)
    glucose: float = Field(..., ge=40.0, le=600.0)
    blood_pressure: float = Field(..., ge=30.0, le=180.0)
    skin_thickness: float = Field(..., ge=5.0, le=99.0)
    insulin: float = Field(..., ge=10.0, le=900.0)
    bmi: float = Field(..., ge=10.0, le=70.0)
    diabetes_pedigree_function: float = Field(..., ge=0.05, le=2.50)
    age: int = Field(..., ge=18, le=120)


class HeartInput(BaseModel):
    age: int = Field(..., ge=18, le=120)
    sex: int = Field(..., ge=0, le=1)
    cp: int = Field(..., ge=0, le=3)
    trestbps: float = Field(..., ge=70.0, le=250.0)
    chol: float = Field(..., ge=100.0, le=600.0)
    fbs: int = Field(..., ge=0, le=1)
    restecg: int = Field(..., ge=0, le=2)
    thalach: float = Field(..., ge=50.0, le=230.0)
    exang: int = Field(..., ge=0, le=1)
    oldpeak: float = Field(..., ge=0.0, le=8.0)
    slope: int = Field(..., ge=0, le=2)


def load_artifacts() -> Dict[str, Any]:
    state: Dict[str, Any] = {
        "diabetes_model": None,
        "heart_model": None,
        "metadata": None,
    }
    if DIABETES_MODEL_PATH.exists():
        state["diabetes_model"] = joblib.load(DIABETES_MODEL_PATH)
    if HEART_MODEL_PATH.exists():
        state["heart_model"] = joblib.load(HEART_MODEL_PATH)
    if METADATA_PATH.exists():
        with open(METADATA_PATH, "r", encoding="utf-8") as f:
            state["metadata"] = json.load(f)
    return state


MODEL_STATE = load_artifacts()


def classify_probability(prob: float) -> str:
    if prob < 0.35:
        return "Lower Estimated Risk"
    if prob < 0.65:
        return "Moderate Estimated Risk"
    return "Elevated Estimated Risk"


@app.get("/health")
def health() -> Dict[str, Any]:
    return {
        "status": "ok",
        "diabetes_model_loaded": MODEL_STATE["diabetes_model"] is not None,
        "heart_model_loaded": MODEL_STATE["heart_model"] is not None,
    }


@app.get("/models/info")
def models_info() -> Dict[str, Any]:
    if MODEL_STATE["metadata"] is None:
        raise HTTPException(
            status_code=503,
            detail="Trained model metadata not found. Run train_models.py first.",
        )
    return MODEL_STATE["metadata"]


@app.post("/predict/diabetes")
def predict_diabetes(payload: DiabetesInput) -> Dict[str, Any]:
    model = MODEL_STATE["diabetes_model"]
    if model is None:
        raise HTTPException(
            status_code=503,
            detail="Diabetes model not loaded. Run train_models.py first.",
        )
    frame = pd.DataFrame([payload.model_dump()])
    prob = float(model.predict_proba(frame)[0][1])
    pred_class = int(model.predict(frame)[0])
    meta = (MODEL_STATE["metadata"] or {}).get("diabetes", {})
    return {
        "disease": "Diabetes",
        "prediction_class": pred_class,
        "probability": round(prob, 4),
        "risk_category": classify_probability(prob),
        "model_name": meta.get("selected_model", "Scikit-learn Pipeline"),
        "dataset": meta.get("dataset", "Pima Indians Diabetes Dataset"),
        "test_roc_auc": meta.get("selected_metrics", {}).get("test_roc_auc"),
        "disclaimer": DISCLAIMER,
    }


@app.post("/predict/heart")
def predict_heart(payload: HeartInput) -> Dict[str, Any]:
    model = MODEL_STATE["heart_model"]
    if model is None:
        raise HTTPException(
            status_code=503,
            detail="Heart disease model not loaded. Run train_models.py first.",
        )
    frame = pd.DataFrame([payload.model_dump()])
    prob = float(model.predict_proba(frame)[0][1])
    pred_class = int(model.predict(frame)[0])
    meta = (MODEL_STATE["metadata"] or {}).get("heart_disease", {})
    return {
        "disease": "Heart Disease",
        "prediction_class": pred_class,
        "probability": round(prob, 4),
        "risk_category": classify_probability(prob),
        "model_name": meta.get("selected_model", "Scikit-learn Pipeline"),
        "dataset": meta.get("dataset", "UCI Cleveland Heart Disease Dataset"),
        "test_roc_auc": meta.get("selected_metrics", {}).get("test_roc_auc"),
        "disclaimer": DISCLAIMER,
    }
