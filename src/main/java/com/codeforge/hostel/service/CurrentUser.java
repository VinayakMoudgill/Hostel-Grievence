package com.codeforge.hostel.service;

import com.codeforge.hostel.config.AppUserDetails;
import com.codeforge.hostel.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Gives controllers the logged-in {@link User} entity. */
@Component
public class CurrentUser {

    private final UserService userService;

    public CurrentUser(UserService userService) {
        this.userService = userService;
    }

    public User get() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AppUserDetails details)) {
            return null;
        }
        return userService.getById(details.getId());
    }
}
