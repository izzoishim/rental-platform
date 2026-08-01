package com.justice.rental_platform.controller;

import com.justice.rental_platform.model.User;
import com.justice.rental_platform.repository.UserRepository;
import com.justice.rental_platform.service.PaymentService;
import com.justice.rental_platform.service.TenancyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/tenant/tenancies")
public class TenantTenancyController {

    private final TenancyService tenancyService;
    private final PaymentService paymentService;
    private final UserRepository userRepository;

    @Autowired
    public TenantTenancyController(TenancyService tenancyService, PaymentService paymentService,
            UserRepository userRepository) {
        this.tenancyService = tenancyService;
        this.paymentService = paymentService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String myTenancies(Authentication authentication, Model model) {
        User tenant = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Logged in user not found"));
        model.addAttribute("tenancies", tenancyService.getTenanciesByTenant(tenant.getId()));
        return "tenant-tenancies";
    }
}