package com.voting.controller;

import com.voting.database.DatabaseManager;
import com.voting.model.Candidate;
import com.voting.model.User;
import com.voting.util.SessionManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
public class WebController {

    @GetMapping("/")
    public String index() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam String username, @RequestParam String password, 
                            HttpSession session, RedirectAttributes redirectAttributes) {
        User user = DatabaseManager.authenticateUser(username, password);
        if (user != null) {
            session.setAttribute("user", user);
            return user.getRole().equals("ADMIN") ? "redirect:/admin" : "redirect:/voter";
        }
        redirectAttributes.addFlashAttribute("error", "Invalid credentials");
        return "redirect:/login";
    }

    @GetMapping("/admin")
    public String adminDashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        model.addAttribute("candidates", DatabaseManager.getAllCandidates());
        model.addAttribute("voters", DatabaseManager.getAllVoters());
        return "admin";
    }

    @GetMapping("/voter")
    public String voterDashboard(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.getRole().equals("VOTER")) {
            return "redirect:/login";
        }
        model.addAttribute("user", user);
        model.addAttribute("candidates", DatabaseManager.getAllCandidates());
        return "voter";
    }

    @PostMapping("/admin/add-candidate")
    public String addCandidate(@RequestParam String name, @RequestParam String party, 
                             @RequestParam String description, RedirectAttributes redirectAttributes) {
        Candidate candidate = new Candidate(name, party, description);
        if (DatabaseManager.addCandidate(candidate)) {
            redirectAttributes.addFlashAttribute("success", "Candidate added successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to add candidate");
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/add-voter")
    public String addVoter(@RequestParam String fullName, @RequestParam String username, 
                         @RequestParam String password, RedirectAttributes redirectAttributes) {
        User voter = new User(username, password, "VOTER", fullName);
        if (DatabaseManager.addVoter(voter)) {
            redirectAttributes.addFlashAttribute("success", "Voter added successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to add voter");
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/delete-candidate")
    public String deleteCandidate(@RequestParam int candidateId, RedirectAttributes redirectAttributes) {
        if (DatabaseManager.deleteCandidate(candidateId)) {
            redirectAttributes.addFlashAttribute("success", "Candidate deleted successfully");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to delete candidate");
        }
        return "redirect:/admin";
    }

    @PostMapping("/vote")
    public String castVote(@RequestParam int candidateId, HttpSession session, RedirectAttributes redirectAttributes) {
        User user = (User) session.getAttribute("user");
        if (user == null || user.isHasVoted()) {
            return "redirect:/voter";
        }
        
        if (DatabaseManager.castVote(user.getId(), candidateId)) {
            user.setHasVoted(true);
            session.setAttribute("user", user);
            redirectAttributes.addFlashAttribute("success", "Vote cast successfully!");
        } else {
            redirectAttributes.addFlashAttribute("error", "Failed to cast vote");
        }
        return "redirect:/voter";
    }

    @GetMapping("/results")
    public String results(Model model, HttpSession session) {
        User user = (User) session.getAttribute("user");
        if (user == null || !user.getRole().equals("ADMIN")) {
            return "redirect:/login";
        }
        model.addAttribute("candidates", DatabaseManager.getAllCandidates());
        return "results";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}