package com.quizsystem.model;

import java.time.LocalDateTime;

public class QuizResult {
    private int id;
    private String username;
    private int totalQuestions;
    private int correctAnswers;
    private int wrongAnswers;
    private double percentage;
    private String status;
    private LocalDateTime attemptedAt;

    public QuizResult(String username, int totalQuestions, int correctAnswers, int wrongAnswers, double percentage, String status, LocalDateTime attemptedAt) {
        this.username = username;
        this.totalQuestions = totalQuestions;
        this.correctAnswers = correctAnswers;
        this.wrongAnswers = wrongAnswers;
        this.percentage = percentage;
        this.status = status;
        this.attemptedAt = attemptedAt;
    }

    public QuizResult(int id, String username, int totalQuestions, int correctAnswers, int wrongAnswers, double percentage, String status, LocalDateTime attemptedAt) {
        this(username, totalQuestions, correctAnswers, wrongAnswers, percentage, status, attemptedAt);
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public int getTotalQuestions() {
        return totalQuestions;
    }

    public int getCorrectAnswers() {
        return correctAnswers;
    }

    public int getWrongAnswers() {
        return wrongAnswers;
    }

    public double getPercentage() {
        return percentage;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getAttemptedAt() {
        return attemptedAt;
    }
}
