package edu.example.studentperformance;

import java.io.IOException;

public interface PredictionProvider {

    PredictionResult predict(
            int studentId,
            long subjectId,
            int courseId,
            String strategy) throws IOException, InterruptedException;
}
