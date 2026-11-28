package com.codeforge.hostel.controller;

import com.codeforge.hostel.dto.StaffForm;
import com.codeforge.hostel.model.Category;
import com.codeforge.hostel.model.ComplaintStatus;
import com.codeforge.hostel.model.User;
import com.codeforge.hostel.service.ComplaintService;
import com.codeforge.hostel.service.CurrentUser;
import com.codeforge.hostel.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/warden")
public class WardenController {

    private final ComplaintService complaintService;
    private final UserService userService;
    private final CurrentUser currentUser;

    public WardenController(ComplaintService complaintService, UserService userService, CurrentUser currentUser) {
        this.complaintService = complaintService;
        this.userService = userService;
        this.currentUser = currentUser;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(required = false) ComplaintStatus status,
                            @RequestParam(required = false) Category category,
                            @RequestParam(required = false) String q,
                            Model model) {
        model.addAttribute("statusCounts", complaintService.countsByStatus());
        model.addAttribute("categoryCounts", complaintService.countsByCategory());
        model.addAttribute("total", complaintService.total());
        model.addAttribute("studentCount", userService.countStudents());
        model.addAttribute("complaints", complaintService.search(status, category, q));
        model.addAttribute("fStatus", status);
        model.addAttribute("fCategory", category);
        model.addAttribute("q", q);
        return "warden/dashboard";
    }

    @PostMapping("/complaints/{id}/assign")
    public String assign(@PathVariable Long id, @RequestParam Long staffId, RedirectAttributes redirect) {
        try {
            User staff = userService.getById(staffId);
            complaintService.assign(id, staff, currentUser.get());
            redirect.addFlashAttribute("success", "Assigned to " + staff.getName() + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/complaints/" + id;
    }

    @GetMapping("/staff")
    public String staff(Model model) {
        model.addAttribute("form", new StaffForm());
        addStaffList(model);
        return "warden/staff";
    }

    @PostMapping("/staff")
    public String addStaff(@Valid @ModelAttribute("form") StaffForm form, BindingResult result,
                           Model model, RedirectAttributes redirect) {
        if (form.getEmail() != null && !form.getEmail().isBlank() && userService.emailTaken(form.getEmail())) {
            result.rejectValue("email", "taken", "An account with this email already exists");
        }
        if (result.hasErrors()) {
            addStaffList(model);
            return "warden/staff";
        }
        userService.createStaff(form);
        redirect.addFlashAttribute("success", "Staff account created for " + form.getName() + ".");
        return "redirect:/warden/staff";
    }

    private void addStaffList(Model model) {
        List<User> staff = userService.getAllStaff();
        Map<Long, Long> activeLoad = new LinkedHashMap<>();
        for (User s : staff) {
            activeLoad.put(s.getId(), complaintService.openCountFor(s));
        }
        model.addAttribute("staffList", staff);
        model.addAttribute("activeLoad", activeLoad);
    }
}
