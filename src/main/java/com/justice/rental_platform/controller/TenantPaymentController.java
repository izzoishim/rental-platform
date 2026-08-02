package com.justice.rental_platform.controller;

import com.justice.rental_platform.model.Payment;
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

import java.util.ArrayList;
import java.util.List;

@Controller
@RequestMapping("/tenant/payments")
public class TenantPaymentController {

    private final PaymentService paymentService;
    private final TenancyService tenancyService;
    private final UserRepository userRepository;

    @Autowired
    public TenantPaymentController(PaymentService paymentService, TenancyService tenancyService,
            UserRepository userRepository) {
        this.paymentService = paymentService;
        this.tenancyService = tenancyService;
        this.userRepository = userRepository;
    }

    @GetMapping
    public String myPayments(Authentication authentication, Model model) {
        User tenant = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Logged in user not found"));

        List<Payment> allPayments = new ArrayList<>();
        tenancyService.getTenanciesByTenant(tenant.getId())
                .forEach(t -> allPayments.addAll(paymentService.getPaymentsByTenancy(t.getId())));

        model.addAttribute("payments", allPayments);
        return "tenant-payments";
    }
}
