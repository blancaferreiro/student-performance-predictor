from typing import Annotated, Literal

from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

from .predictor import (
    DEFAULT_STRATEGY,
    PredictionContext,
    StrategySelector,
    UnknownStrategyError,
)


app = FastAPI(title="Student Prediction Service")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_methods=["*"],
    allow_headers=["*"],
)

selector = StrategySelector()

Grade = Annotated[float, Field(ge=0, le=10)]


class PredictionRequest(BaseModel):
    study_hours: float = Field(ge=0)
    difficulty: Literal["EASY", "MEDIUM", "HARD"] = "MEDIUM"
    strategy: str | None = None
    historical_grades: list[Grade] = Field(default_factory=list)


class PredictionResponse(BaseModel):
    predicted_grade: float
    strategy_used: str


@app.get("/strategies")
def list_strategies() -> dict:
    """Devuelve las estrategias disponibles y la predeterminada."""
    return {
        "strategies": selector.available,
        "default": DEFAULT_STRATEGY,
    }


@app.post("/predict", response_model=PredictionResponse)
def predict_grade(request: PredictionRequest) -> PredictionResponse:
    """Calcula una predicción usando la estrategia solicitada."""
    context = PredictionContext(
        study_hours=request.study_hours,
        difficulty=request.difficulty,
        historical_grades=request.historical_grades,
    )

    try:
        predicted_grade, strategy_used = selector.predict(
            request.strategy, context
        )
    except UnknownStrategyError as error:
        raise HTTPException(status_code=400, detail=str(error))

    return PredictionResponse(
        predicted_grade=round(predicted_grade, 2),
        strategy_used=strategy_used,
    )
