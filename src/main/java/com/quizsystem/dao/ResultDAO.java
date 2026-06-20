package com.quizsystem.dao;

import com.quizsystem.config.DatabaseConfig;
import com.quizsystem.model.QuizResult;
import com.quizsystem.service.AnswerReview;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class ResultDAO {
    public int saveResult(QuizResult result, List<AnswerReview> reviews) throws SQLException {
        String resultSql = """
                INSERT INTO quiz_results (username, total_questions, correct_answers, wrong_answers, percentage, status, attempted_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;
        String reviewSql = """
                INSERT INTO answer_reviews (result_id, question_text, selected_answer, correct_answer, is_correct)
                VALUES (?, ?, ?, ?, ?)
                """;
        try (Connection connection = DatabaseConfig.getConnection()) {
            connection.setAutoCommit(false);
            try (PreparedStatement resultPs = connection.prepareStatement(resultSql, Statement.RETURN_GENERATED_KEYS)) {
                resultPs.setString(1, result.getUsername());
                resultPs.setInt(2, result.getTotalQuestions());
                resultPs.setInt(3, result.getCorrectAnswers());
                resultPs.setInt(4, result.getWrongAnswers());
                resultPs.setDouble(5, result.getPercentage());
                resultPs.setString(6, result.getStatus());
                resultPs.setTimestamp(7, Timestamp.valueOf(result.getAttemptedAt()));
                resultPs.executeUpdate();
                int resultId = readGeneratedId(resultPs);
                try (PreparedStatement reviewPs = connection.prepareStatement(reviewSql)) {
                    for (AnswerReview review : reviews) {
                        reviewPs.setInt(1, resultId);
                        reviewPs.setString(2, review.question().getQuestionText());
                        if (review.selectedAnswer() == '-') {
                            reviewPs.setNull(3, java.sql.Types.CHAR);
                        } else {
                            reviewPs.setString(3, String.valueOf(review.selectedAnswer()));
                        }
                        reviewPs.setString(4, String.valueOf(review.question().getCorrectAnswer()));
                        reviewPs.setBoolean(5, review.isCorrect());
                        reviewPs.addBatch();
                    }
                    reviewPs.executeBatch();
                }
                connection.commit();
                return resultId;
            } catch (SQLException ex) {
                connection.rollback();
                throw ex;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public List<QuizResult> findAll() throws SQLException {
        List<QuizResult> results = new ArrayList<>();
        String sql = """
                SELECT id, username, total_questions, correct_answers, wrong_answers, percentage, status, attempted_at
                FROM quiz_results
                ORDER BY attempted_at DESC, id DESC
                """;
        try (Connection connection = DatabaseConfig.getConnection();
             Statement statement = connection.createStatement();
             ResultSet rs = statement.executeQuery(sql)) {
            while (rs.next()) {
                results.add(new QuizResult(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getInt("total_questions"),
                        rs.getInt("correct_answers"),
                        rs.getInt("wrong_answers"),
                        rs.getDouble("percentage"),
                        rs.getString("status"),
                        rs.getTimestamp("attempted_at").toLocalDateTime()
                ));
            }
        }
        return results;
    }

    private int readGeneratedId(PreparedStatement ps) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getInt(1);
            }
        }
        throw new SQLException("Unable to read generated result ID.");
    }
}
