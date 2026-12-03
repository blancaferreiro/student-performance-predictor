import unittest

from app.predictor.strategies import (
    BasicStrategy,
    DifficultyStrategy,
    HistoricalStrategy,
    PredictionContext,
    StrategySelector,
    UnknownStrategyError,
)


class BasicStrategyTest(unittest.TestCase):

    def test_uses_only_study_hours(self):
        strategy = BasicStrategy()

        easy = strategy.predict(
            PredictionContext(study_hours=10, difficulty="EASY")
        )
        hard = strategy.predict(
            PredictionContext(study_hours=10, difficulty="HARD")
        )

        self.assertAlmostEqual(easy, hard)
        self.assertAlmostEqual(easy, 1.5)


class DifficultyStrategyTest(unittest.TestCase):

    def test_applies_difficulty_factor(self):
        strategy = DifficultyStrategy()

        medium = strategy.predict(
            PredictionContext(study_hours=5, difficulty="MEDIUM")
        )
        easy = strategy.predict(
            PredictionContext(study_hours=5, difficulty="EASY")
        )

        self.assertAlmostEqual(medium, 0.75)
        self.assertAlmostEqual(easy, 0.9)

    def test_clamps_to_ten(self):
        strategy = DifficultyStrategy()

        result = strategy.predict(
            PredictionContext(study_hours=1000, difficulty="EASY")
        )

        self.assertEqual(result, 10.0)

    def test_invalid_difficulty_raises(self):
        strategy = DifficultyStrategy()

        with self.assertRaises(ValueError):
            strategy.predict(
                PredictionContext(study_hours=5, difficulty="EXTREME")
            )


class HistoricalStrategyTest(unittest.TestCase):

    def test_blends_prediction_with_history(self):
        strategy = HistoricalStrategy()

        result = strategy.predict(
            PredictionContext(
                study_hours=5,
                difficulty="MEDIUM",
                historical_grades=[9.0, 7.0],
            )
        )

        self.assertAlmostEqual(result, 3.65)

    def test_falls_back_without_history(self):
        strategy = HistoricalStrategy()

        result = strategy.predict(
            PredictionContext(
                study_hours=5,
                difficulty="MEDIUM",
                historical_grades=[],
            )
        )

        self.assertAlmostEqual(result, 0.75)

    def test_clamps_to_ten(self):
        strategy = HistoricalStrategy()

        result = strategy.predict(
            PredictionContext(
                study_hours=1000,
                difficulty="EASY",
                historical_grades=[10.0],
            )
        )

        self.assertEqual(result, 10.0)


class StrategySelectorTest(unittest.TestCase):

    def test_default_strategy_is_difficulty(self):
        selector = StrategySelector()

        self.assertEqual(selector.select(None).name, "difficulty")
        self.assertEqual(selector.select("").name, "difficulty")

    def test_predict_returns_strategy_name(self):
        selector = StrategySelector()

        grade, name = selector.predict(
            "basic", PredictionContext(study_hours=10)
        )

        self.assertEqual(name, "basic")
        self.assertAlmostEqual(grade, 1.5)

    def test_unknown_strategy_raises(self):
        selector = StrategySelector()

        with self.assertRaises(UnknownStrategyError):
            selector.select("does-not-exist")


if __name__ == "__main__":
    unittest.main()
