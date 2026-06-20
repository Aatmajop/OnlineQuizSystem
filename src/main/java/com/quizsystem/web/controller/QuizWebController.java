package com.quizsystem.web.controller;

import com.quizsystem.model.Question;
import com.quizsystem.web.dto.QuizResultView;
import com.quizsystem.web.service.WebQuizService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
public class QuizWebController {
    private static final int SECONDS_PER_QUESTION = 45;

    private final WebQuizService webQuizService;

    public QuizWebController(WebQuizService webQuizService) {
        this.webQuizService = webQuizService;
    }

    @GetMapping("/quiz/start")
    public String startPage() {
        return "quiz/start";
    }

    @PostMapping("/quiz")
    public String quiz(@RequestParam String username, Model model) {
        try {
            List<Question> questions = webQuizService.getQuestions();
            if (questions.isEmpty()) {
                model.addAttribute("error", "No questions are available. Please ask the admin to add questions.");
                return "quiz/start";
            }
            model.addAttribute("username", username == null || username.trim().isEmpty() ? "Guest" : username.trim());
            model.addAttribute("questions", questions);
            model.addAttribute("totalSeconds", Math.max(60, questions.size() * SECONDS_PER_QUESTION));
            return "quiz/take";
        } catch (SQLException ex) {
            model.addAttribute("error", "Unable to load questions: " + ex.getMessage());
            return "quiz/start";
        }
    }

    @PostMapping("/quiz/submit")
    public String submit(@RequestParam Map<String, String> requestParams, Model model) {
        String username = requestParams.getOrDefault("username", "Guest");
        Map<Integer, Character> answers = parseAnswers(requestParams);
        try {
            QuizResultView resultView = webQuizService.evaluateAndSave(username, answers);
            model.addAttribute("resultView", resultView);
            return "quiz/result";
        } catch (SQLException ex) {
            model.addAttribute("error", "Unable to save quiz result: " + ex.getMessage());
            return "quiz/start";
        }
    }

    private Map<Integer, Character> parseAnswers(Map<String, String> requestParams) {
        Map<Integer, Character> answers = new HashMap<>();
        for (Map.Entry<String, String> entry : requestParams.entrySet()) {
            String key = entry.getKey();
            String value = entry.getValue();
            if (key.startsWith("answer_") && value != null && value.trim().toUpperCase().matches("[ABCD]")) {
                int questionId = Integer.parseInt(key.substring("answer_".length()));
                answers.put(questionId, value.trim().toUpperCase().charAt(0));
            }
        }
        return answers;
    }
}
