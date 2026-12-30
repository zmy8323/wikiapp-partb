package com.bit235.wikiapp.controller;

import com.bit235.wikiapp.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Login and logout of the admin area. */
@Controller
public class LoginController {

    private final AdminService adminService;

    public LoginController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/login")
    public String showLoginPage(@RequestParam(required = false) String registered, Model model) {
        if (registered != null) {
            model.addAttribute("registered", true);
        }
        return "login";
    }

    /**
     * Checks the submitted credentials and stores the username in the session.
     * Success goes to the admin console, failure returns the form with a message.
     */
    @PostMapping("/login")
    public String handleLogin(@RequestParam(required = false) String username,
                              @RequestParam(required = false) String password,
                              HttpSession session,
                              Model model) {
        if (adminService.login(username, password)) {
            session.setAttribute("adminUsername", username.trim());
            return "redirect:/admin/articles";
        }
        model.addAttribute("errorMessage", "Invalid username or password");
        model.addAttribute("username", username);
        return "login";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
