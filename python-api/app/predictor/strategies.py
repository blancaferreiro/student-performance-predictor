"""Patrón Strategy para los algoritmos de predicción académica.

Cada estrategia implementa el mismo contrato (``PredictionStrategy``) y el
``StrategySelector`` se encarga de elegir la adecuada según el nombre recibido,
sin que el punto de entrada conozca las implementaciones concretas.
"""

from abc import ABC, abstractmethod
from dataclasses import dataclass, field
from statistics import mean

BASE_FACTOR = 0.15

DIFFICULTY_FACTORS = {
    "EASY": 1.2,
    "MEDIUM": 1.0,
    "HARD": 0.8,
}

DEFAULT_STRATEGY = "difficulty"

DIFFICULTY_WEIGHT = 0.6
HISTORY_WEIGHT = 0.4


class UnknownStrategyError(ValueError):
    """Se lanza cuando se solicita una estrategia no registrada."""


@dataclass
class PredictionContext:
    """Información de entrada común a todas las estrategias."""

    study_hours: float
    difficulty: str = "MEDIUM"
    historical_grades: list[float] = field(default_factory=list)

    def __post_init__(self) -> None:
        if self.study_hours is None or self.study_hours < 0:
            raise ValueError("Study hours must be a non-negative number")


def _clamp(value: float) -> float:
    return max(0.0, min(value, 10.0))


def _difficulty_factor(difficulty: str) -> float:
    if difficulty not in DIFFICULTY_FACTORS:
        raise ValueError("Difficulty must be EASY, MEDIUM or HARD")

    return DIFFICULTY_FACTORS[difficulty]


class PredictionStrategy(ABC):
    """Contrato común para los algoritmos de predicción."""

    name: str

    @abstractmethod
    def predict(self, context: PredictionContext) -> float:
        """Calcula la nota predicha a partir del contexto recibido."""


class BasicStrategy(PredictionStrategy):
    """Predicción básica: solo tiene en cuenta las horas de estudio."""

    name = "basic"

    def predict(self, context: PredictionContext) -> float:
        return _clamp(context.study_hours * BASE_FACTOR)


class DifficultyStrategy(PredictionStrategy):
    """Predicción ajustada por dificultad (comportamiento original)."""

    name = "difficulty"

    def predict(self, context: PredictionContext) -> float:
        factor = _difficulty_factor(context.difficulty)
        return _clamp(context.study_hours * BASE_FACTOR * factor)


class HistoricalStrategy(PredictionStrategy):
    """Predicción basada en horas, dificultad e historial académico."""

    name = "historical"

    def predict(self, context: PredictionContext) -> float:
        base = context.study_hours * BASE_FACTOR * _difficulty_factor(
            context.difficulty
        )

        grades = [
            grade for grade in context.historical_grades if grade is not None
        ]

        if not grades:
            return _clamp(base)

        blended = DIFFICULTY_WEIGHT * base + HISTORY_WEIGHT * mean(grades)
        return _clamp(blended)


class StrategySelector:
    """Selecciona y ejecuta la estrategia solicitada.

    La lógica de selección queda separada de los algoritmos de predicción.
    """

    def __init__(self, strategies: list[PredictionStrategy] | None = None):
        strategies = strategies or [
            BasicStrategy(),
            DifficultyStrategy(),
            HistoricalStrategy(),
        ]
        self._strategies = {strategy.name: strategy for strategy in strategies}

    @property
    def available(self) -> list[str]:
        return list(self._strategies.keys())

    def select(self, name: str | None = None) -> PredictionStrategy:
        key = (name or DEFAULT_STRATEGY).strip().lower()

        try:
            return self._strategies[key]
        except KeyError:
            raise UnknownStrategyError(
                "Unknown prediction strategy: " + str(name)
            )

    def predict(
        self, name: str | None, context: PredictionContext
    ) -> tuple[float, str]:
        strategy = self.select(name)
        return strategy.predict(context), strategy.name
