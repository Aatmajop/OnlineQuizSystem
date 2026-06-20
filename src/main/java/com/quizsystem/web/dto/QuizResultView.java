package com.quizsystem.web.dto;

import com.quizsystem.model.QuizResult;
import com.quizsystem.service.AnswerReview;

import java.util.List;

public class QuizResultView {
    private final int resultId;
    private final QuizResult result;
    private final List<AnswerReview> reviews;

    public QuizResultView(int resultId, QuizResult result, List<AnswerReview> reviews) {
        this.resultId = resultId;
        this.result = result;
        this.reviews = reviews;
    }

    public int getResultId() {
        return resultId;
    }

    public QuizResult getResult() {
        return result;
    }

    public List<AnswerReview> getReviews() {
        return reviews;
    }
}
