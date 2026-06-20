package com.quizsystem.web.dto;

import java.util.HashMap;
import java.util.Map;

public class QuizSubmission {
    private String username;
    private Map<Integer, Character> answers = new HashMap<>();

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Map<Integer, Character> getAnswers() {
        return answers;
    }

    public void setAnswers(Map<Integer, Character> answers) {
        this.answers = answers;
    }
}
