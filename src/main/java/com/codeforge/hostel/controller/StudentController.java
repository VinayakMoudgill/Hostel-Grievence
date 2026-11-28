package com.codeforge.hostel.controller;

import com.codeforge.hostel.dto.ComplaintForm;
import com.codeforge.hostel.model.Complaint;
import com.codeforge.hostel.model.User;
import com.codeforge.hostel.service.ComplaintService;
import com.codeforge.hostel.service.CurrentUser;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final ComplaintService complaintService;
    private final CurrentUser currentUser;

    public StudentController(ComplaintService complaintService, CurrentUser currentUser) {
        this.complaintService = complaintService;
        this.currentUser = currentUser;
    }

    @GetMapping("/complaints")
    public String myComplaints(Model model) {
        model.addAttribute("complaints", complaintService.forStudent(currentUser.get()));
        return "student/complaints";
    }

    @GetMapping("/complaints/new")
    public String newComplaint(Model model) {
        model.addAttribute("form", new ComplaintForm());
        return "student/new-complaint";
    }

    @PostMapping("/complaints/new")
    public String submit(@Valid @ModelAttribute("form") ComplaintForm form, BindingResult result,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return "student/new-complaint";
        }
        User me = currentUser.get();
        Complaint c = complaintService.create(form, me);
        redirect.addFlashAttribute("success", "Complaint #" + c.getId() + " submitted successfully.");
        return "redirect:/complaints/" + c.getId();
    }
}
