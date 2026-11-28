package com.codeforge.hostel.controller;

import com.codeforge.hostel.service.ComplaintService;
import com.codeforge.hostel.service.CurrentUser;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/staff")
public class StaffController {

    private final ComplaintService complaintService;
    private final CurrentUser currentUser;

    public StaffController(ComplaintService complaintService, CurrentUser currentUser) {
        this.complaintService = complaintService;
        this.currentUser = currentUser;
    }

    @GetMapping("/complaints")
    public String assigned(Model model) {
        model.addAttribute("complaints", complaintService.forStaff(currentUser.get()));
        return "staff/complaints";
    }
}
