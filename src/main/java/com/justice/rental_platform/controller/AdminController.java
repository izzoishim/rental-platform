package com.justice.rental_platform.controller;

import com.justice.rental_platform.model.Role;
import com.justice.rental_platform.service.PropertyService;
import com.justice.rental_platform.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final PropertyService propertyService;

    @Autowired
    public AdminController(UserService userService, PropertyService propertyService) {
        this.userService = userService;
        this.propertyService = propertyService;
    }

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        model.addAttribute("roles", Role.values());
        return "admin-users";
    }

    @PostMapping("/users/{id}/role")
    public String updateRole(@PathVariable Long id, @RequestParam Role role) {
        userService.updateRole(id, role);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/toggle-enabled")
    public String toggleEnabled(@PathVariable Long id, @RequestParam boolean enabled) {
        userService.setEnabled(id, enabled);
        return "redirect:/admin/users";
    }

    @GetMapping("/properties")
    public String listProperties(Model model) {
        model.addAttribute("properties", propertyService.getAllProperties());
        return "admin-properties";
    }

    @PostMapping("/properties/{id}/toggle-availability")
    public String toggleAvailability(@PathVariable Long id, @RequestParam boolean available) {
        propertyService.setAvailability(id, available);
        return "redirect:/admin/properties";
    }
}