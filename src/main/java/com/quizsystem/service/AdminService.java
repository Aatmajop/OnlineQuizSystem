package com.quizsystem.service;

import com.quizsystem.dao.AdminDAO;
import com.quizsystem.dao.QuestionDAO;
import com.quizsystem.dao.ResultDAO;
import com.quizsystem.model.Admin;
import com.quizsystem.model.Question;
import com.quizsystem.model.QuizResult;
import com.quizsystem.util.InputValidator;
import com.quizsystem.util.TimedInput;

import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

public class AdminService {
    private final AdminDAO adminDAO;
    private final QuestionDAO questionDAO;
    private final ResultDAO resultDAO;

    public AdminService(AdminDAO adminDAO, QuestionDAO questionDAO, ResultDAO resultDAO) {
        this.adminDAO = adminDAO;
        this.questionDAO = questionDAO;
        this.resultDAO = resultDAO;
    }

    public Optional<Admin> login(TimedInput input) {
        System.out.println("\n--- Admin Login ---");
        String username = InputValidator.readRequiredText(input, "Username: ");
        String password = InputValidator.readRequiredText(input, "Password: ");
        Optional<Admin> admin = adminDAO.authenticate(username, password);
        if (admin.isEmpty()) {
            System.out.println("Invalid admin credentials.");
        }
        return admin;
    }

    public void showDashboard(TimedInput input, Admin admin) {
        while (true) {
            System.out.printf("%n--- Admin Dashboard (%s) ---%n", admin.getUsername());
            System.out.println("1. Add MCQ Question");
            System.out.println("2. View All Questions");
            System.out.println("3. Remove Question");
            System.out.println("4. View Result History");
            System.out.println("5. Logout");
            int choice = InputValidator.readInt(input, "Choose option: ", 1, 5);
            switch (choice) {
                case 1 -> addQuestion(input);
                case 2 -> viewQuestions();
                case 3 -> removeQuestion(input);
                case 4 -> viewResultHistory();
                case 5 -> {
                    System.out.println("Admin logged out.");
                    return;
                }
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private void addQuestion(TimedInput input) {
        System.out.println("\n--- Add New Question ---");
        String text = InputValidator.readRequiredText(input, "Question text: ");
        String optionA = InputValidator.readRequiredText(input, "Option A: ");
        String optionB = InputValidator.readRequiredText(input, "Option B: ");
        String optionC = InputValidator.readRequiredText(input, "Option C: ");
        String optionD = InputValidator.readRequiredText(input, "Option D: ");
        char answer = InputValidator.readOption(input, "Correct answer (A/B/C/D): ");
        try {
            questionDAO.addQuestion(new Question(text, optionA, optionB, optionC, optionD, answer));
            System.out.println("Question saved successfully.");
        } catch (SQLException ex) {
            System.out.println("Unable to save question: " + ex.getMessage());
        }
    }

    private void viewQuestions() {
        try {
            List<Question> questions = questionDAO.findAll();
            if (questions.isEmpty()) {
                System.out.println("No questions available.");
                return;
            }
            System.out.println("\n--- Question Bank ---");
            for (Question question : questions) {
                printQuestion(question, true);
            }
        } catch (SQLException ex) {
            System.out.println("Unable to load questions: " + ex.getMessage());
        }
    }

    private void removeQuestion(TimedInput input) {
        viewQuestions();
        int id = InputValidator.readInt(input, "Enter question ID to remove: ", 1, Integer.MAX_VALUE);
        if (!InputValidator.confirm(input, "Are you sure you want to delete this question?")) {
            System.out.println("Deletion cancelled.");
            return;
        }
        try {
            boolean deleted = questionDAO.deleteById(id);
            System.out.println(deleted ? "Question removed successfully." : "Question ID not found.");
        } catch (SQLException ex) {
            System.out.println("Unable to delete question: " + ex.getMessage());
        }
    }

    private void viewResultHistory() {
        try {
            List<QuizResult> results = resultDAO.findAll();
            if (results.isEmpty()) {
                System.out.println("No result history found.");
                return;
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
            System.out.println("\n--- Result History ---");
            System.out.printf("%-5s %-15s %-7s %-8s %-7s %-10s %-8s %-20s%n", "ID", "User", "Total", "Correct", "Wrong", "Percent", "Status", "Attempted At");
            for (QuizResult result : results) {
                System.out.printf("%-5d %-15s %-7d %-8d %-7d %-10.2f %-8s %-20s%n",
                        result.getId(),
                        result.getUsername(),
                        result.getTotalQuestions(),
                        result.getCorrectAnswers(),
                        result.getWrongAnswers(),
                        result.getPercentage(),
                        result.getStatus(),
                        result.getAttemptedAt().format(formatter));
            }
        } catch (SQLException ex) {
            System.out.println("Unable to load results: " + ex.getMessage());
        }
    }

    private void printQuestion(Question question, boolean showAnswer) {
        System.out.printf("%nID: %d%n", question.getId());
        System.out.println("Q. " + question.getQuestionText());
        System.out.println("A. " + question.getOptionA());
        System.out.println("B. " + question.getOptionB());
        System.out.println("C. " + question.getOptionC());
        System.out.println("D. " + question.getOptionD());
        if (showAnswer) {
            System.out.println("Correct Answer: " + question.getCorrectAnswer());
        }
    }
}
