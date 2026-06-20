package com.quizsystem.util;

import com.quizsystem.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private DatabaseInitializer() {
    }

    public static void initialize() {
        try (Connection connection = DatabaseConfig.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS admins (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        username VARCHAR(50) NOT NULL UNIQUE,
                        password_hash VARCHAR(64) NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS questions (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        question_text VARCHAR(1000) NOT NULL,
                        option_a VARCHAR(300) NOT NULL,
                        option_b VARCHAR(300) NOT NULL,
                        option_c VARCHAR(300) NOT NULL,
                        option_d VARCHAR(300) NOT NULL,
                        correct_answer CHAR(1) NOT NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        CHECK (correct_answer IN ('A', 'B', 'C', 'D'))
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS quiz_results (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        username VARCHAR(80) NOT NULL,
                        total_questions INT NOT NULL,
                        correct_answers INT NOT NULL,
                        wrong_answers INT NOT NULL,
                        percentage DECIMAL(5,2) NOT NULL,
                        status VARCHAR(10) NOT NULL,
                        attempted_at DATETIME NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS answer_reviews (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        result_id INT NOT NULL,
                        question_text VARCHAR(1000) NOT NULL,
                        selected_answer CHAR(1),
                        correct_answer CHAR(1) NOT NULL,
                        is_correct BOOLEAN NOT NULL,
                        FOREIGN KEY (result_id) REFERENCES quiz_results(id) ON DELETE CASCADE
                    )
                    """);
            insertDefaultAdmin(connection);
            insertSampleQuestions(connection);
        } catch (SQLException ex) {
            throw new IllegalStateException("Database initialization failed. Check MySQL service, credentials, and connector dependency.", ex);
        }
    }

    private static void insertDefaultAdmin(Connection connection) throws SQLException {
        String sql = "INSERT IGNORE INTO admins (username, password_hash) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, "admin");
            ps.setString(2, PasswordUtil.sha256("admin123"));
            ps.executeUpdate();
        }
    }

    private static void insertSampleQuestions(Connection connection) throws SQLException {
        if (countQuestions(connection) > 0) {
            return;
        }
        String sql = """
                INSERT INTO questions (question_text, option_a, option_b, option_c, option_d, correct_answer)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            addQuestion(ps, "Which keyword is used to inherit a class in Java?", "this", "extends", "implements", "super", "B");
            addQuestion(ps, "Which collection class stores dynamic ordered elements?", "HashMap", "ArrayList", "TreeSet", "Properties", "B");
            addQuestion(ps, "Which method is the entry point of a Java application?", "start()", "run()", "main()", "execute()", "C");
            addQuestion(ps, "Which JDBC interface is used to execute parameterized SQL?", "Statement", "PreparedStatement", "ResultSet", "Driver", "B");
            addQuestion(ps, "Which exception is checked in Java?", "NullPointerException", "ArithmeticException", "SQLException", "ArrayIndexOutOfBoundsException", "C");
            ps.executeBatch();
        }
    }

    private static int countQuestions(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM questions")) {
            return resultSet.next() ? resultSet.getInt(1) : 0;
        }
    }

    private static void addQuestion(PreparedStatement ps, String text, String optionA, String optionB, String optionC, String optionD, String answer) throws SQLException {
        ps.setString(1, text);
        ps.setString(2, optionA);
        ps.setString(3, optionB);
        ps.setString(4, optionC);
        ps.setString(5, optionD);
        ps.setString(6, answer);
        ps.addBatch();
    }
}
