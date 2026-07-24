package com.justice.rental_platform.controller;

import com.justice.rental_platform.model.Property;
import com.justice.rental_platform.model.PropertyType;
import com.justice.rental_platform.model.User;
import com.justice.rental_platform.repository.UserRepository;
import com.justice.rental_platform.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@Controller
@RequestMapping("/landlord/properties")
public class PropertyController {

    private final PropertyService propertyService;
    private final UserRepository userRepository;

    @Autowired
    public PropertyController(PropertyService propertyService, UserRepository userRepository) {
        this.propertyService = propertyService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String listMyProperties(Authentication authentication, Model model) {
        User landlord = getCurrentUser(authentication);
        model.addAttribute("properties", propertyService.getPropertiesByLandlord(landlord.getId()));
        return "landlord-properties";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("propertyTypes", PropertyType.values());
        return "property-form";
    }

    @PostMapping("/new")
    public String createProperty(@RequestParam String title,
                                  @RequestParam String description,
                                  @RequestParam String location,
                                  @RequestParam PropertyType type,
                                  @RequestParam BigDecimal price,
                                  Authentication authentication) {
        User landlord = getCurrentUser(authentication);
        Property property = new Property(title, description, location, type, price, landlord);
        propertyService.createProperty(property);
        return "redirect:/landlord/properties";
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Logged in user not found"));
    }
}
