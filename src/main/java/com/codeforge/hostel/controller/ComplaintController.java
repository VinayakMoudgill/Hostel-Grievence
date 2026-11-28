package com.codeforge.hostel.controller;

import com.codeforge.hostel.model.Complaint;
import com.codeforge.hostel.model.ComplaintStatus;
import com.codeforge.hostel.model.Role;
import com.codeforge.hostel.model.User;
import com.codeforge.hostel.service.ComplaintService;
import com.codeforge.hostel.service.CurrentUser;
import com.codeforge.hostel.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Complaint detail page and actions shared by all roles (access is checked in the service). */
@Controller
@RequestMapping("/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;
    private final UserService userService;
    private final CurrentUser currentUser;

    public ComplaintController(ComplaintService complaintService, UserService userService, CurrentUser currentUser) {
        this.complaintService = complaintService;
        this.userService = userService;
        this.currentUser = currentUser;
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        User me = currentUser.get();
        Complaint c = complaintService.getForViewer(id, me);
        model.addAttribute("c", c);
        model.addAttribute("history", complaintService.history(c));
        if (me.getRole() == Role.WARDEN) {
            model.addAttribute("staffList", userService.getAllStaff());
        }
        return "complaint/detail";
    }

    @PostMapping("/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam ComplaintStatus status,
                               @RequestParam(required = false) String remark, RedirectAttributes redirect) {
        try {
            complaintService.changeStatus(id, status, remark, currentUser.get());
            redirect.addFlashAttribute("success", "Status changed to " + status.getLabel() + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/complaints/" + id;
    }

    @PostMapping("/{id}/comment")
    public String comment(@PathVariable Long id, @RequestParam String message, RedirectAttributes redirect) {
        try {
            complaintService.addComment(id, message, currentUser.get());
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/complaints/" + id;
    }
}
