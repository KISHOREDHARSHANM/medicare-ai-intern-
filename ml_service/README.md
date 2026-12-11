# MEDICARE AI — FastAPI ML Inference Service

This directory contains the deployable Python Scikit-learn + FastAPI backend for **MEDICARE AI** disease risk prediction.

## 1. Install Dependencies & Train Models

```bash
cd ml_service
python3 -m venv .venv
source .venv/bin/activate
pip install -r requirements.txt
python3 train_models.py
```

`train_models.py` loads the Pima Indians Diabetes Dataset and the UCI Cleveland Heart Disease Dataset, prevents data leakage by fitting `SimpleImputer(strategy="median")` and `StandardScaler()` strictly inside Scikit-learn `Pipeline` objects on the training split, evaluates Logistic Regression, Random Forest, and Support Vector Machine on a held-out 20% stratified test split, and writes the winning pipelines and test metrics to `artifacts/`.

## 2. Run the FastAPI Server

```bash
uvicorn main:app --host 0.0.0.0 --port 8000
```

## 3. Connect from Android

- When testing on an Android Emulator on the same host machine, enter `http://10.0.2.2:8000` in **Profile & Settings -> ML Backend Configuration** inside the MEDICARE AI app.
- For production deployment (Cloud Run, Render, Fly.io, etc.), deploy over HTTPS and enter your `https://...` URL in the app.
