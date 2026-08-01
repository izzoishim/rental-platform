package com.justice.rental_platform.controller;

import com.justice.rental_platform.model.User;
import com.justice.rental_platform.repository.UserRepository;
import com.justice.rental_platform.service.RentalApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/landlord/applications")
public class LandlordApplicationController {

    private final RentalApplicationService applicationService;
    private final UserRepository userRepository;

    @Autowired
    public LandlordApplicationController(RentalApplicationService applicationService,
            UserRepository userRepository) {
        this.applicationService = applicationService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String reviewApplications(Authentication authentication, Model model) {
        User landlord = getCurrentUser(authentication);
        model.addAttribute("applications",
                applicationService.getApplicationsForLandlordProperties(landlord.getId()));
        return "landlord-applications";
    }

    @PostMapping("/{id}/approve")
    public String approve(@PathVariable Long id) {
        applicationService.approve(id);
        return "redirect:/landlord/applications";
    }

    @PostMapping("/{id}/reject")
    public String reject(@PathVariable Long id) {
        applicationService.reject(id);
        return "redirect:/landlord/applications";
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Logged in user not found"));
    }
}