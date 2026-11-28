package com.codeforge.hostel.controller;

import com.codeforge.hostel.dto.RegisterForm;
import com.codeforge.hostel.model.User;
import com.codeforge.hostel.service.CurrentUser;
import com.codeforge.hostel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;
    private final CurrentUser currentUser;

    public AuthController(UserService userService, CurrentUser currentUser) {
        this.userService = userService;
        this.currentUser = currentUser;
    }

    @GetMapping("/")
    public String home() {
        return currentUser.get() == null ? "redirect:/login" : "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return currentUser.get() == null ? "login" : "redirect:/dashboard";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        return "register";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("form") RegisterForm form, BindingResult result,
                           RedirectAttributes redirect) {
        if (form.getPassword() != null && !form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "mismatch", "Passwords do not match");
        }
        if (form.getEmail() != null && !form.getEmail().isBlank() && userService.emailTaken(form.getEmail())) {
            result.rejectValue("email", "taken", "An account with this email already exists");
        }
        if (result.hasErrors()) {
            return "register";
        }
        userService.registerStudent(form);
        redirect.addFlashAttribute("success", "Account created. Please log in.");
        return "redirect:/login";
    }

    /** Sends each role to its own home page after login. */
    @GetMapping("/dashboard")
    public String dashboard() {
        User me = currentUser.get();
        return switch (me.getRole()) {
            case STUDENT -> "redirect:/student/complaints";
            case WARDEN -> "redirect:/warden/dashboard";
            case STAFF -> "redirect:/staff/complaints";
        };
    }
}
