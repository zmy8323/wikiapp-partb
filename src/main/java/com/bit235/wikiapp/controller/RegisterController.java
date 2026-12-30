package com.bit235.wikiapp.controller;

import com.bit235.wikiapp.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Self sign-up for the wiki admin area.
 *
 * The page is open to visitors without a session. A successful sign-up does not
 * log the person in straight away; it sends them to the login page with a short
 * message, so the credentials just typed are used once and the normal login rule
 * is still the only way into the console.
 */
@Controller
public class RegisterController {

    private final AdminService adminService;

    public RegisterController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/register")
    public String showRegisterPage(HttpSession session) {
        if (session.getAttribute("adminUsername") != null) {
            return "redirect:/admin/articles";
        }
        return "register";
    }

    @PostMapping("/register")
    public String handleRegister(@RequestParam(required = false) String username,
                                 @RequestParam(required = false) String password,
                                 @RequestParam(required = false) String confirmPassword,
                                 Model model) {
        try {
            adminService.register(username, password, confirmPassword);
        } catch (IllegalArgumentException invalid) {
            model.addAttribute("errorMessage", invalid.getMessage());
            model.addAttribute("username", username);
            return "register";
        }
        return "redirect:/login?registered";
    }
}
