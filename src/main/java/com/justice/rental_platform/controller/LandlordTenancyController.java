package com.justice.rental_platform.controller;

import com.justice.rental_platform.model.User;
import com.justice.rental_platform.repository.UserRepository;
import com.justice.rental_platform.service.TenancyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/landlord/tenancies")
public class LandlordTenancyController {

    private final TenancyService tenancyService;
    private final UserRepository userRepository;

    @Autowired
    public LandlordTenancyController(TenancyService tenancyService, UserRepository userRepository) {
        this.tenancyService = tenancyService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String myTenants(Authentication authentication, Model model) {
        User landlord = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Logged in user not found"));
        model.addAttribute("tenancies", tenancyService.getTenanciesByLandlord(landlord.getId()));
        return "landlord-tenancies";
    }
}