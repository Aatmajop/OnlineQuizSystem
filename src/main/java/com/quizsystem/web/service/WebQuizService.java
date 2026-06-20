package com.quizsystem.web.service;

import com.quizsystem.dao.QuestionDAO;
import com.quizsystem.dao.ResultDAO;
import com.quizsystem.model.Question;
import com.quizsystem.model.QuizResult;
import com.quizsystem.service.AnswerReview;
import com.quizsystem.web.dto.QuizResultView;
import org.springframework.stereotype.Service;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class WebQuizService {
    private static final double PASS_PERCENTAGE = 40.0;

    private final QuestionDAO questionDAO = new QuestionDAO();
    private final ResultDAO resultDAO = new ResultDAO();

    public List<Question> getQuestions() throws SQLException {
        return questionDAO.findAll();
    }

    public QuizResultView evaluateAndSave(String username, Map<Integer, Character> answers) throws SQLException {
        List<Question> questions = questionDAO.findAll();
        List<AnswerReview> reviews = new ArrayList<>();
        int correct = 0;

        for (Question question : questions) {
            char selected = answers.getOrDefault(question.getId(), '-');
            boolean isCorrect = selected == question.getCorrectAnswer();
            if (isCorrect) {
                correct++;
            }
            reviews.add(new AnswerReview(question, selected, isCorrect));
        }

        int total = questions.size();
        int wrong = total - correct;
        double percentage = total == 0 ? 0.0 : correct * 100.0 / total;
        String status = percentage >= PASS_PERCENTAGE ? "PASS" : "FAIL";
        String safeUsername = username == null || username.trim().isEmpty() ? "Guest" : username.trim();
        QuizResult result = new QuizResult(safeUsername, total, correct, wrong, percentage, status, LocalDateTime.now());
        int resultId = resultDAO.saveResult(result, reviews);
        return new QuizResultView(resultId, result, reviews);
    }
}
