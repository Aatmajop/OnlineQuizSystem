package com.quizsystem.service;

import com.quizsystem.model.Question;

public record AnswerReview(Question question, char selectedAnswer, boolean isCorrect) {
    public String selectedAnswerDisplay() {
        return selectedAnswer == '-' ? "Not answered" : String.valueOf(selectedAnswer);
    }

    public String resultLabel() {
        return isCorrect ? "Correct" : "Incorrect";
    }
}
