package com.codeforge.hostel.controller;

import com.codeforge.hostel.model.Category;
import com.codeforge.hostel.model.ComplaintStatus;
import com.codeforge.hostel.model.Priority;
import com.codeforge.hostel.model.User;
import com.codeforge.hostel.service.CurrentUser;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/** Values every page template can use. */
@ControllerAdvice
public class GlobalModelAdvice {

    private final CurrentUser currentUser;

    public GlobalModelAdvice(CurrentUser currentUser) {
        this.currentUser = currentUser;
    }

    @ModelAttribute("me")
    public User me() {
        return currentUser.get();
    }

    @ModelAttribute("categories")
    public Category[] categories() {
        return Category.values();
    }

    @ModelAttribute("priorities")
    public Priority[] priorities() {
        return Priority.values();
    }

    @ModelAttribute("statuses")
    public ComplaintStatus[] statuses() {
        return ComplaintStatus.values();
    }
}
