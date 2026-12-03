from .strategies import DifficultyStrategy, PredictionContext


def calculate_predicted_grade(
    study_hours: float, difficulty: str = "MEDIUM"
) -> float:
    """Calcula una nota ficticia según horas de estudio y dificultad.

    Se mantiene como envoltorio de ``DifficultyStrategy`` por compatibilidad
    con el código anterior.
    """

    return DifficultyStrategy().predict(
        PredictionContext(study_hours=study_hours, difficulty=difficulty)
    )
