package com.justice.rental_platform.controller;

import com.justice.rental_platform.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/landlord/payments")
public class LandlordPaymentController {

    private final PaymentService paymentService;

    @Autowired
    public LandlordPaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/tenancy/{tenancyId}")
    public String viewPayments(@PathVariable Long tenancyId, Model model) {
        model.addAttribute("payments", paymentService.getPaymentsByTenancy(tenancyId));
        model.addAttribute("tenancyId", tenancyId);
        return "landlord-payments";
    }

    @PostMapping("/{id}/mark-paid")
    public String markPaid(@PathVariable Long id, @RequestParam Long tenancyId) {
        paymentService.markAsPaid(id);
        return "redirect:/landlord/payments/tenancy/" + tenancyId;
    }
}