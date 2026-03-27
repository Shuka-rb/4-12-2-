package org.example.models.interfaces;

import java.time.LocalDate;

public interface Trainable {
    void addTrainingSession(LocalDate date, int durationMinutes, String type);
    int getTotalTrainingMinutes();
    double getAverageTrainingDuration();
    void resetTrainingLog();
    int getTrainingSessionsCount();
}
