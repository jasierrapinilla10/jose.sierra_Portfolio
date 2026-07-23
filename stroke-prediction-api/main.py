from fastapi import FastAPI, HTTPException
from fastapi.responses import FileResponse
from pydantic import BaseModel, Field
import joblib
import pandas as pd
import numpy as np

app = FastAPI(
    title="Stroke Prediction API",
    description="API para predecir la probabilidad de derrame cerebral",
    version="1.0.0"
)

modelo = joblib.load("stroke_model.pkl")

COLUMNAS = [
    'gender', 'age', 'hypertension', 'heart_disease', 'ever_married',
    'Residence_type', 'avg_glucose_level', 'bmi',
    'work_type_Never_worked', 'work_type_Private',
    'work_type_Self-employed', 'work_type_children',
    'smoking_status_formerly smoked', 'smoking_status_never smoked',
    'smoking_status_smokes'
]

class StrokeInput(BaseModel):
    gender: int = Field(..., ge=0, le=1, description="0=Male, 1=Female")
    age: float = Field(..., ge=0, le=120, description="Edad en años")
    hypertension: int = Field(..., ge=0, le=1, description="0=No, 1=Sí")
    heart_disease: int = Field(..., ge=0, le=1, description="0=No, 1=Sí")
    ever_married: int = Field(..., ge=0, le=1, description="0=No, 1=Sí")
    Residence_type: int = Field(..., ge=0, le=1, description="0=Rural, 1=Urban")
    avg_glucose_level: float = Field(..., gt=0, description="Glucosa promedio mg/dL")
    bmi: float = Field(..., gt=0, description="Índice de Masa Corporal")
    work_type_Never_worked: int = Field(0, ge=0, le=1)
    work_type_Private: int = Field(0, ge=0, le=1)
    work_type_Self_employed: int = Field(0, ge=0, le=1)
    work_type_children: int = Field(0, ge=0, le=1)
    smoking_status_formerly_smoked: int = Field(0, ge=0, le=1)
    smoking_status_never_smoked: int = Field(0, ge=0, le=1)
    smoking_status_smokes: int = Field(0, ge=0, le=1)

@app.get("/")
def home():
    return FileResponse("stroke_demo.html")

@app.post("/predict")
def predict(data: StrokeInput):
    try:
        input_dict = data.model_dump()
        input_dict['work_type_Self-employed'] = input_dict.pop('work_type_Self_employed')
        input_dict['smoking_status_formerly smoked'] = input_dict.pop('smoking_status_formerly_smoked')
        input_dict['smoking_status_never smoked'] = input_dict.pop('smoking_status_never_smoked')
        input_dict['smoking_status_smokes'] = input_dict.pop('smoking_status_smokes')

        df_input = pd.DataFrame([input_dict])[COLUMNAS]
        prediccion = int(modelo.predict(df_input)[0])
        probabilidad = float(modelo.predict_proba(df_input)[0][1])

        return {
            "resultado": "Stroke" if prediccion == 1 else "No Stroke",
            "probabilidad_stroke": round(probabilidad, 4),
            "prediccion_binaria": prediccion
        }
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))