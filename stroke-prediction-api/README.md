# Stroke Prediction API

API REST para predecir la probabilidad de derrame cerebral (stroke) usando un modelo de Machine Learning, desarrollada como proyecto final para la materia de Gestión de la Información en UTP.

## Descripción

El proyecto cubre el ciclo completo de un producto de datos: desde la limpieza y preparación del dataset, el entrenamiento del modelo, hasta su despliegue como una API REST containerizada, con un dashboard de storytelling para presentar los hallazgos.

## Componentes del proyecto

- **Modelo de ML**: Regresión Logística entrenada sobre el [Stroke Prediction Dataset](https://www.kaggle.com/) de Kaggle, usando `class_weight='balanced'` para manejar el desbalance de clases. Serializado con `joblib` (`stroke_model.pkl`).
- **API REST**: construida con FastAPI, expone un endpoint `/predict` que recibe variables clínicas y demográficas y devuelve el resultado de la predicción.
- **Demo HTML**: página de demostración (`stroke_demo.html`) para probar el API desde el navegador sin necesidad de Postman/curl.
- **Docker**: la API está containerizada para facilitar su despliegue.
- **Dashboard en Tableau**: storytelling de los datos y hallazgos del análisis ([`docs/Dashboard Tableau.twbx`](./docs/Dashboard%20Tableau.twbx)).

## Tecnologías

- Python 3.11+
- FastAPI, Uvicorn
- scikit-learn, pandas, numpy, joblib
- Pydantic
- Docker
- Tableau

## Cómo correrlo localmente

```bash
pip install -r requirements.txt
uvicorn main:app --reload
```

Luego abre `http://localhost:8000/docs` para la documentación interactiva (Swagger).

## Con Docker

```bash
docker build -t stroke-api .
docker run -p 8000:8000 stroke-api
```

## Ejemplo de uso

```bash
curl -X POST "http://localhost:8000/predict" \
-H "Content-Type: application/json" \
-d '{
  "gender": 1,
  "age": 67,
  "hypertension": 1,
  "heart_disease": 1,
  "ever_married": 1,
  "Residence_type": 1,
  "avg_glucose_level": 228.69,
  "bmi": 36.6,
  "work_type_Private": 1,
  "smoking_status_formerly_smoked": 1
}'
```

## Documentación

El informe completo del proyecto está disponible en [`docs/Informe del Proyecto.pdf`](./docs/Informe%20del%20Proyecto.pdf).
