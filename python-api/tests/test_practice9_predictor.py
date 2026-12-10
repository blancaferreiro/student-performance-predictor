import pytest

from app.predictor.strategies import (
    BasicStrategy,
    DifficultyStrategy,
    HistoricalStrategy,
    PredictionContext,
    StrategySelector,
    UnknownStrategyError,
)


def test_basic_prediction_with_zero_study_hours():
    predicted_grade = BasicStrategy().predict(
        PredictionContext(study_hours=0)
    )

    assert predicted_grade == 0


def test_basic_prediction_with_one_study_hour():
    predicted_grade = BasicStrategy().predict(
        PredictionContext(study_hours=1)
    )

    assert predicted_grade == pytest.approx(0.15)


def test_basic_prediction_with_decimal_study_hours():
    predicted_grade = BasicStrategy().predict(
        PredictionContext(study_hours=2.5)
    )

    assert predicted_grade == pytest.approx(0.375)


@pytest.mark.parametrize(
    "study_hours, expected_grade",
    [(2.5, 0.375), (5, 0.75), (6.5, 0.975), (70, 10)],
)
def test_basic_prediction_with_positive_study_hours(
    study_hours, expected_grade
):
    predicted_grade = BasicStrategy().predict(
        PredictionContext(study_hours=study_hours)
    )

    assert predicted_grade == pytest.approx(expected_grade)


def test_basic_prediction_never_exceeds_maximum_grade():
    predicted_grade = BasicStrategy().predict(
        PredictionContext(study_hours=1000)
    )

    assert predicted_grade == 10.0


def test_basic_prediction_rejects_negative_study_hours():
    with pytest.raises(ValueError):
        BasicStrategy().predict(PredictionContext(study_hours=-1))


def test_basic_prediction_ignores_difficulty():
    easy = BasicStrategy().predict(
        PredictionContext(study_hours=10, difficulty="EASY")
    )
    hard = BasicStrategy().predict(
        PredictionContext(study_hours=10, difficulty="HARD")
    )

    assert easy == pytest.approx(hard)


def test_basic_prediction_ignores_academic_history():
    without_history = BasicStrategy().predict(
        PredictionContext(study_hours=10)
    )
    with_history = BasicStrategy().predict(
        PredictionContext(
            study_hours=10,
            historical_grades=[9.0, 8.0],
        )
    )

    assert without_history == pytest.approx(with_history)


def test_difficulty_prediction_with_easy_subject():
    predicted_grade = DifficultyStrategy().predict(
        PredictionContext(study_hours=10, difficulty="EASY")
    )

    assert predicted_grade == pytest.approx(1.8)


def test_difficulty_prediction_with_medium_subject():
    predicted_grade = DifficultyStrategy().predict(
        PredictionContext(study_hours=10, difficulty="MEDIUM")
    )

    assert predicted_grade == pytest.approx(1.5)


def test_difficulty_prediction_with_hard_subject():
    predicted_grade = DifficultyStrategy().predict(
        PredictionContext(study_hours=10, difficulty="HARD")
    )

    assert predicted_grade == pytest.approx(1.2)


@pytest.mark.parametrize("difficulty", ["EASY", "MEDIUM", "HARD"])
def test_difficulty_prediction_with_zero_study_hours(difficulty):
    predicted_grade = DifficultyStrategy().predict(
        PredictionContext(study_hours=0, difficulty=difficulty)
    )

    assert predicted_grade == 0


def test_difficulty_prediction_never_exceeds_maximum_grade():
    predicted_grade = DifficultyStrategy().predict(
        PredictionContext(study_hours=1000, difficulty="EASY")
    )

    assert predicted_grade == 10.0


def test_difficulty_prediction_rejects_invalid_difficulty():
    with pytest.raises(ValueError):
        DifficultyStrategy().predict(
            PredictionContext(study_hours=5, difficulty="EXTREME")
        )


def test_difficulty_prediction_rejects_null_difficulty():
    with pytest.raises(ValueError):
        DifficultyStrategy().predict(
            PredictionContext(study_hours=5, difficulty=None)
        )


def test_difficulty_prediction_rejects_negative_study_hours():
    with pytest.raises(ValueError):
        DifficultyStrategy().predict(
            PredictionContext(study_hours=-1, difficulty="MEDIUM")
        )


def test_historical_prediction_with_valid_academic_history():
    predicted_grade = HistoricalStrategy().predict(
        PredictionContext(
            study_hours=10,
            difficulty="MEDIUM",
            historical_grades=[8.0, 6.0],
        )
    )

    assert predicted_grade == pytest.approx(3.7)


def test_historical_prediction_with_empty_academic_history():
    predicted_grade = HistoricalStrategy().predict(
        PredictionContext(
            study_hours=10,
            difficulty="MEDIUM",
            historical_grades=[],
        )
    )

    assert predicted_grade == pytest.approx(1.5)


def test_historical_prediction_ignores_missing_grades():
    predicted_grade = HistoricalStrategy().predict(
        PredictionContext(
            study_hours=10,
            difficulty="MEDIUM",
            historical_grades=[None, 8.0],
        )
    )

    assert predicted_grade == pytest.approx(4.1)


def test_historical_prediction_respects_grade_limits():
    predicted_grade = HistoricalStrategy().predict(
        PredictionContext(
            study_hours=1000,
            difficulty="EASY",
            historical_grades=[10.0],
        )
    )

    assert predicted_grade == 10.0


def test_strategy_selector_returns_basic_strategy():
    selector = StrategySelector()

    assert isinstance(selector.select("basic"), BasicStrategy)


def test_strategy_selector_returns_difficulty_strategy():
    selector = StrategySelector()

    assert isinstance(selector.select("difficulty"), DifficultyStrategy)


def test_strategy_selector_returns_historical_strategy():
    selector = StrategySelector()

    assert isinstance(selector.select("historical"), HistoricalStrategy)


def test_strategy_selector_uses_default_strategy():
    selector = StrategySelector()

    strategy = selector.select(None)

    assert isinstance(strategy, DifficultyStrategy)
    assert strategy.name == "difficulty"


def test_strategy_selector_rejects_unknown_strategy():
    selector = StrategySelector()

    with pytest.raises(UnknownStrategyError):
        selector.select("does-not-exist")
