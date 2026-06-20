package com.quizsystem.web.controller;

import com.quizsystem.dao.AdminDAO;
import com.quizsystem.dao.QuestionDAO;
import com.quizsystem.dao.ResultDAO;
import com.quizsystem.model.Admin;
import com.quizsystem.web.dto.QuestionForm;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.sql.SQLException;
import java.util.Optional;

@Controller
public class AdminWebController {
    private final AdminDAO adminDAO = new AdminDAO();
    private final QuestionDAO questionDAO = new QuestionDAO();
    private final ResultDAO resultDAO = new ResultDAO();

    @GetMapping("/admin/login")
    public String loginPage() {
        return "admin/login";
    }

    @PostMapping("/admin/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        RedirectAttributes redirectAttributes) {
        Optional<Admin> admin = adminDAO.authenticate(username, password);
        if (admin.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Invalid admin username or password.");
            return "redirect:/admin/login";
        }
        session.setAttribute("admin", admin.get());
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String dashboard(HttpSession session, Model model) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        try {
            model.addAttribute("questions", questionDAO.findAll());
            model.addAttribute("results", resultDAO.findAll());
            model.addAttribute("questionForm", new QuestionForm());
        } catch (SQLException ex) {
            model.addAttribute("error", "Unable to load dashboard data: " + ex.getMessage());
        }
        return "admin/dashboard";
    }

    @PostMapping("/admin/questions")
    public String addQuestion(@ModelAttribute QuestionForm questionForm,
                              HttpSession session,
                              RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        if (!questionForm.isValid()) {
            redirectAttributes.addFlashAttribute("error", "All fields are required and correct answer must be A, B, C, or D.");
            return "redirect:/admin/dashboard";
        }
        try {
            questionDAO.addQuestion(questionForm.toQuestion());
            redirectAttributes.addFlashAttribute("success", "Question added successfully.");
        } catch (SQLException ex) {
            redirectAttributes.addFlashAttribute("error", "Unable to add question: " + ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/questions/{id}/delete")
    public String deleteQuestion(@PathVariable int id,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (!isLoggedIn(session)) {
            return "redirect:/admin/login";
        }
        try {
            boolean deleted = questionDAO.deleteById(id);
            redirectAttributes.addFlashAttribute(deleted ? "success" : "error",
                    deleted ? "Question deleted successfully." : "Question not found.");
        } catch (SQLException ex) {
            redirectAttributes.addFlashAttribute("error", "Unable to delete question: " + ex.getMessage());
        }
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }

    private boolean isLoggedIn(HttpSession session) {
        return session.getAttribute("admin") instanceof Admin;
    }
}
