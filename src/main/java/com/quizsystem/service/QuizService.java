package com.quizsystem.service;

import com.quizsystem.dao.QuestionDAO;
import com.quizsystem.dao.ResultDAO;
import com.quizsystem.model.Question;
import com.quizsystem.model.QuizResult;
import com.quizsystem.model.User;
import com.quizsystem.util.InputValidator;
import com.quizsystem.util.TimedInput;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;

public class QuizService {
    private static final int SECONDS_PER_QUESTION = 45;
    private static final double PASS_PERCENTAGE = 40.0;

    private final QuestionDAO questionDAO;
    private final ResultDAO resultDAO;

    public QuizService(QuestionDAO questionDAO, ResultDAO resultDAO) {
        this.questionDAO = questionDAO;
        this.resultDAO = resultDAO;
    }

    public void startQuiz(TimedInput input) {
        String username = InputValidator.readRequiredText(input, "\nEnter your name: ");
        User user = new User(username);
        List<Question> questions = loadQuestions();
        if (questions.isEmpty()) {
            System.out.println("No questions are available. Please ask admin to add questions.");
            return;
        }

        int totalSeconds = Math.max(60, questions.size() * SECONDS_PER_QUESTION);
        long deadlineMillis = System.currentTimeMillis() + (totalSeconds * 1000L);
        Map<Integer, Character> selectedAnswers = new HashMap<>();
        AtomicBoolean timerRunning = new AtomicBoolean(true);
        Thread timerThread = createTimerDisplayThread(deadlineMillis, timerRunning);
        timerThread.start();

        System.out.printf("%nQuiz started. Total Questions: %d | Total Time: %s%n", questions.size(), formatDuration(totalSeconds));
        System.out.println("Type A/B/C/D to answer, N for next, P for previous, S to submit.");

        int currentIndex = 0;
        boolean submittedByUser = false;
        while (System.currentTimeMillis() < deadlineMillis) {
            Question question = questions.get(currentIndex);
            printQuestion(question, currentIndex, questions.size(), selectedAnswers.get(question.getId()), deadlineMillis);
            System.out.print("Your choice: ");
            String choice = input.readLineUntil(deadlineMillis);
            if (choice == null) {
                break;
            }
            choice = choice.trim().toUpperCase();
            if (choice.matches("[ABCD]")) {
                selectedAnswers.put(question.getId(), choice.charAt(0));
                System.out.println("Answer saved.");
            } else if ("N".equals(choice)) {
                currentIndex = Math.min(currentIndex + 1, questions.size() - 1);
            } else if ("P".equals(choice)) {
                currentIndex = Math.max(currentIndex - 1, 0);
            } else if ("S".equals(choice)) {
                submittedByUser = true;
                break;
            } else {
                System.out.println("Invalid choice. Enter A/B/C/D, N, P, or S.");
            }
        }

        timerRunning.set(false);
        System.out.println();
        if (!submittedByUser && System.currentTimeMillis() >= deadlineMillis) {
            System.out.println("Time is over. Quiz submitted automatically.");
        }
        submitQuiz(user, questions, selectedAnswers);
    }

    private List<Question> loadQuestions() {
        try {
            return questionDAO.findAll();
        } catch (SQLException ex) {
            System.out.println("Unable to load quiz questions: " + ex.getMessage());
            return new ArrayList<>();
        }
    }

    private Thread createTimerDisplayThread(long deadlineMillis, AtomicBoolean running) {
        Thread thread = new Thread(() -> {
            while (running.get()) {
                long secondsLeft = Math.max(0, (deadlineMillis - System.currentTimeMillis()) / 1000);
                System.out.print("\rRemaining Time: " + formatDuration((int) secondsLeft) + "   ");
                if (secondsLeft <= 0) {
                    break;
                }
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }, "quiz-countdown-timer");
        thread.setDaemon(true);
        return thread;
    }

    private void printQuestion(Question question, int currentIndex, int total, Character selectedAnswer, long deadlineMillis) {
        long secondsLeft = Math.max(0, (deadlineMillis - System.currentTimeMillis()) / 1000);
        System.out.printf("%n%nQuestion %d of %d | Remaining Time: %s%n", currentIndex + 1, total, formatDuration((int) secondsLeft));
        System.out.println("Q. " + question.getQuestionText());
        System.out.println("A. " + question.getOptionA());
        System.out.println("B. " + question.getOptionB());
        System.out.println("C. " + question.getOptionC());
        System.out.println("D. " + question.getOptionD());
        System.out.println("Selected Answer: " + (selectedAnswer == null ? "Not answered" : selectedAnswer));
    }

    private void submitQuiz(User user, List<Question> questions, Map<Integer, Character> selectedAnswers) {
        List<AnswerReview> reviews = new ArrayList<>();
        int correct = 0;
        for (Question question : questions) {
            char selected = selectedAnswers.getOrDefault(question.getId(), '-');
            boolean isCorrect = selected == question.getCorrectAnswer();
            if (isCorrect) {
                correct++;
            }
            reviews.add(new AnswerReview(question, selected, isCorrect));
        }
        int total = questions.size();
        int wrong = total - correct;
        double percentage = total == 0 ? 0.0 : (correct * 100.0) / total;
        String status = percentage >= PASS_PERCENTAGE ? "PASS" : "FAIL";
        QuizResult result = new QuizResult(user.getUsername(), total, correct, wrong, percentage, status, LocalDateTime.now());

        try {
            int resultId = resultDAO.saveResult(result, reviews);
            showResult(resultId, result, reviews);
        } catch (SQLException ex) {
            System.out.println("Unable to save result: " + ex.getMessage());
            showResult(0, result, reviews);
        }
    }

    private void showResult(int resultId, QuizResult result, List<AnswerReview> reviews) {
        System.out.println("\n--- Final Result ---");
        if (resultId > 0) {
            System.out.println("Result ID: " + resultId);
        }
        System.out.println("User: " + result.getUsername());
        System.out.println("Total Questions: " + result.getTotalQuestions());
        System.out.println("Correct Answers: " + result.getCorrectAnswers());
        System.out.println("Wrong Answers: " + result.getWrongAnswers());
        System.out.printf("Percentage: %.2f%%%n", result.getPercentage());
        System.out.println("Status: " + result.getStatus());
        System.out.println("Attempted At: " + result.getAttemptedAt());

        System.out.println("\n--- Answer Review ---");
        int index = 1;
        for (AnswerReview review : reviews) {
            Question question = review.question();
            System.out.printf("%n%d. %s%n", index++, question.getQuestionText());
            System.out.println("Your Answer: " + (review.selectedAnswer() == '-' ? "Not answered" : review.selectedAnswer()));
            System.out.println("Correct Answer: " + question.getCorrectAnswer() + " - " + question.getCorrectOptionText());
            System.out.println("Result: " + (review.isCorrect() ? "Correct" : "Incorrect"));
        }
    }

    private String formatDuration(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}
