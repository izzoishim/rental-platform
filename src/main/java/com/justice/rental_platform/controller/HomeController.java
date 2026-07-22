package com.justice.rental_platform.controller;

import org.springframework.stereotype.Controller;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home(Authentication authentication) {
        boolean isLandlord = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_LANDLORD"));
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));

        if (isAdmin) {
            return "redirect:/admin/dashboard";
        } else if (isLandlord) {
            return "redirect:/landlord/dashboard";
        } else {
            return "redirect:/tenant/dashboard";
        }
    }
}