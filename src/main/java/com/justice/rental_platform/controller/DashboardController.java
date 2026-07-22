package com.justice.rental_platform.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    @GetMapping("/tenant/dashboard")
    public String tenantDashboard() {
        return "tenant-dashboard";
    }

    @GetMapping("/landlord/dashboard")
    public String landlordDashboard() {
        return "landlord-dashboard";
    }

    @GetMapping("/admin/dashboard")
    public String adminDashboard() {
        return "admin-dashboard";
    }
}