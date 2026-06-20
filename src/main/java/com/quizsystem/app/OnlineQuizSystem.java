package com.quizsystem.app;

import com.quizsystem.dao.AdminDAO;
import com.quizsystem.dao.QuestionDAO;
import com.quizsystem.dao.ResultDAO;
import com.quizsystem.model.Admin;
import com.quizsystem.service.AdminService;
import com.quizsystem.service.QuizService;
import com.quizsystem.util.DatabaseInitializer;
import com.quizsystem.util.InputValidator;
import com.quizsystem.util.TimedInput;

import java.util.Optional;

public class OnlineQuizSystem {
    public static void main(String[] args) {
        try {
            DatabaseInitializer.initialize();
        } catch (IllegalStateException ex) {
            System.out.println(ex.getMessage());
            if (ex.getCause() != null) {
                System.out.println("Reason: " + ex.getCause().getMessage());
            }
            return;
        }

        QuestionDAO questionDAO = new QuestionDAO();
        ResultDAO resultDAO = new ResultDAO();
        AdminService adminService = new AdminService(new AdminDAO(), questionDAO, resultDAO);
        QuizService quizService = new QuizService(questionDAO, resultDAO);

        try (TimedInput input = new TimedInput()) {
            while (true) {
                printMainMenu();
                int choice = InputValidator.readInt(input, "Choose option: ", 1, 3);
                switch (choice) {
                    case 1 -> {
                        Optional<Admin> admin = adminService.login(input);
                        admin.ifPresent(value -> adminService.showDashboard(input, value));
                    }
                    case 2 -> quizService.startQuiz(input);
                    case 3 -> {
                        System.out.println("Thank you for using Online Quiz System.");
                        return;
                    }
                    default -> System.out.println("Invalid choice.");
                }
            }
        }
    }

    private static void printMainMenu() {
        System.out.println("\n==============================");
        System.out.println("      ONLINE QUIZ SYSTEM      ");
        System.out.println("==============================");
        System.out.println("1. Admin Login");
        System.out.println("2. Start Quiz");
        System.out.println("3. Exit");
    }
}
