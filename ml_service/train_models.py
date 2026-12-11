"""
MEDICARE AI - Machine Learning Training & Validation Pipeline
Trains and evaluates Logistic Regression, Random Forest, and SVM models
on the Pima Indians Diabetes Dataset and UCI Heart Disease Dataset.

Prevents data leakage by placing median imputation and scaling inside
Scikit-learn Pipelines fitted exclusively on the training split.
"""

import json
from pathlib import Path
from typing import Any, Dict, Tuple

import joblib
import numpy as np
import pandas as pd
from sklearn.datasets import fetch_openml
from sklearn.impute import SimpleImputer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import (
    accuracy_score,
    confusion_matrix,
    f1_score,
    precision_score,
    recall_score,
    roc_auc_score,
)
from sklearn.model_selection import StratifiedKFold, cross_val_score, train_test_split
from sklearn.pipeline import Pipeline
from sklearn.preprocessing import StandardScaler
from sklearn.ensemble import RandomForestClassifier
from sklearn.svm import SVC

ARTIFACTS_DIR = Path(__file__).parent / "artifacts"
ARTIFACTS_DIR.mkdir(parents=True, exist_ok=True)


def load_pima_diabetes() -> Tuple[pd.DataFrame, pd.Series]:
    """Load Pima Indians Diabetes dataset and clean biologically impossible zeros."""
    dataset = fetch_openml(name="diabetes", version=1, as_frame=True)
    df = dataset.frame.copy()

    # Standardize column names to match Pima schema
    col_map = {
        "preg": "pregnancies",
        "plas": "glucose",
        "pres": "blood_pressure",
        "skin": "skin_thickness",
        "insu": "insulin",
        "mass": "bmi",
        "pedi": "diabetes_pedigree_function",
        "age": "age",
        "class": "outcome",
    }
    df = df.rename(columns=col_map)
    y = (df["outcome"] == "tested_positive").astype(int)
    X = df[
        [
            "pregnancies",
            "glucose",
            "blood_pressure",
            "skin_thickness",
            "insulin",
            "bmi",
            "diabetes_pedigree_function",
            "age",
        ]
    ].astype(float)

    # Zero is physiologically impossible for these measurements; mark as NaN
    # so SimpleImputer inside the training Pipeline imputes from training median only.
    zero_invalid_cols = ["glucose", "blood_pressure", "skin_thickness", "insulin", "bmi"]
    for col in zero_invalid_cols:
        X.loc[X[col] == 0, col] = np.nan

    return X, y


def load_uci_heart() -> Tuple[pd.DataFrame, pd.Series]:
    """
    Load UCI Heart Disease (Cleveland) dataset mapped to the 11 clinical features:
    age, sex, cp, trestbps, chol, fbs, restecg, thalach, exang, oldpeak, slope.
    """
    url = "https://archive.ics.uci.edu/ml/machine-learning-databases/heart-disease/processed.cleveland.data"
    cols = [
        "age", "sex", "cp", "trestbps", "chol", "fbs", "restecg",
        "thalach", "exang", "oldpeak", "slope", "ca", "thal", "num"
    ]
    df = pd.read_csv(url, names=cols, na_values="?")

    # Convert UCI cp (1..4) to 0..3 and slope (1..3) to 0..2
    df["cp"] = df["cp"] - 1
    df["slope"] = df["slope"] - 1

    feature_cols = [
        "age", "sex", "cp", "trestbps", "chol", "fbs",
        "restecg", "thalach", "exang", "oldpeak", "slope"
    ]
    X = df[feature_cols].astype(float)
    y = (df["num"] > 0).astype(int)
    return X, y


def evaluate_and_select_model(
    X: pd.DataFrame,
    y: pd.Series,
    task_name: str,
) -> Tuple[Pipeline, Dict[str, Any]]:
    X_train, X_test, y_train, y_test = train_test_split(
        X, y, test_size=0.20, random_state=42, stratify=y
    )

    candidates = {
        "Logistic Regression": LogisticRegression(max_iter=1000, random_state=42, class_weight="balanced"),
        "Random Forest": RandomForestClassifier(n_estimators=200, max_depth=6, random_state=42, class_weight="balanced"),
        "Support Vector Machine": SVC(kernel="rbf", probability=True, random_state=42, class_weight="balanced"),
    }

    cv = StratifiedKFold(n_splits=5, shuffle=True, random_state=42)
    best_name = ""
    best_pipeline = None
    best_roc_auc = -1.0
    all_results = {}

    for name, clf in candidates.items():
        pipe = Pipeline(
            steps=[
                ("imputer", SimpleImputer(strategy="median")),
                ("scaler", StandardScaler()),
                ("classifier", clf),
            ]
        )
        cv_scores = cross_val_score(pipe, X_train, y_train, cv=cv, scoring="roc_auc")
        pipe.fit(X_train, y_train)

        y_pred = pipe.predict(X_test)
        y_prob = pipe.predict_proba(X_test)[:, 1]
        roc_auc = float(roc_auc_score(y_test, y_prob))

        metrics = {
            "cv_roc_auc_mean": round(float(cv_scores.mean()), 4),
            "test_accuracy": round(float(accuracy_score(y_test, y_pred)), 4),
            "test_precision": round(float(precision_score(y_test, y_pred, zero_division=0)), 4),
            "test_recall": round(float(recall_score(y_test, y_pred, zero_division=0)), 4),
            "test_f1": round(float(f1_score(y_test, y_pred, zero_division=0)), 4),
            "test_roc_auc": round(roc_auc, 4),
            "confusion_matrix": confusion_matrix(y_test, y_pred).tolist(),
        }
        all_results[name] = metrics
        print(f"[{task_name}] {name}: {metrics}")

        if roc_auc > best_roc_auc:
            best_roc_auc = roc_auc
            best_name = name
            best_pipeline = pipe

    assert best_pipeline is not None
    summary = {
        "selected_model": best_name,
        "train_samples": int(len(X_train)),
        "test_samples": int(len(X_test)),
        "selected_metrics": all_results[best_name],
        "candidate_comparison": all_results,
    }
    return best_pipeline, summary


def main() -> None:
    print("Training Diabetes model (Pima Indians Diabetes Dataset)...")
    X_diab, y_diab = load_pima_diabetes()
    diab_pipe, diab_meta = evaluate_and_select_model(X_diab, y_diab, "Diabetes")
    diab_meta["dataset"] = "Pima Indians Diabetes Dataset (768 samples, female patients >= 21y)"
    diab_meta["limitations"] = (
        "Trained on a historical cohort of female Pima Indian patients aged 21+; "
        "may not generalize across all demographics or clinical settings."
    )
    joblib.dump(diab_pipe, ARTIFACTS_DIR / "diabetes_pipeline.joblib")

    print("Training Heart Disease model (UCI Cleveland Heart Disease Dataset)...")
    X_heart, y_heart = load_uci_heart()
    heart_pipe, heart_meta = evaluate_and_select_model(X_heart, y_heart, "Heart Disease")
    heart_meta["dataset"] = "UCI Cleveland Heart Disease Dataset (303 samples, 11 clinical features)"
    heart_meta["limitations"] = (
        "Small historical clinical cohort (303 patients); "
        "probabilistic estimates require external clinical validation."
    )
    joblib.dump(heart_pipe, ARTIFACTS_DIR / "heart_pipeline.joblib")

    metadata = {
        "diabetes": diab_meta,
        "heart_disease": heart_meta,
    }
    with open(ARTIFACTS_DIR / "model_metadata.json", "w", encoding="utf-8") as f:
        json.dump(metadata, f, indent=2)

    print("Saved trained pipelines and metadata to", ARTIFACTS_DIR)


if __name__ == "__main__":
    main()
