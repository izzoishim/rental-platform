package com.justice.rental_platform.controller;

import com.justice.rental_platform.model.Property;
import com.justice.rental_platform.model.User;
import com.justice.rental_platform.repository.UserRepository;
import com.justice.rental_platform.service.PropertyService;
import com.justice.rental_platform.service.RentalApplicationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/tenant/applications")
public class TenantApplicationController {

    private final RentalApplicationService applicationService;
    private final PropertyService propertyService;
    private final UserRepository userRepository;

    @Autowired
    public TenantApplicationController(RentalApplicationService applicationService,
            PropertyService propertyService,
            UserRepository userRepository) {
        this.applicationService = applicationService;
        this.propertyService = propertyService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String myApplications(Authentication authentication, Model model) {
        User tenant = getCurrentUser(authentication);
        model.addAttribute("applications", applicationService.getApplicationsByTenant(tenant.getId()));
        return "tenant-applications";
    }

    @PostMapping("/apply/{propertyId}")
    public String apply(@PathVariable Long propertyId, Authentication authentication, Model model) {
        User tenant = getCurrentUser(authentication);
        Property property = propertyService.getPropertyById(propertyId);

        try {
            applicationService.submitApplication(property, tenant);
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
        }

        return "redirect:/tenant/applications";
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Logged in user not found"));
    }
}