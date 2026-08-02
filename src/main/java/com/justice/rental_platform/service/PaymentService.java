package com.justice.rental_platform.service;

import com.justice.rental_platform.model.Payment;
import com.justice.rental_platform.model.PaymentStatus;
import com.justice.rental_platform.model.Tenancy;
import com.justice.rental_platform.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    @Autowired
    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public Payment createFirstPayment(Tenancy tenancy) {
        Payment payment = new Payment(tenancy, tenancy.getMonthlyRent(), tenancy.getStartDate());
        return paymentRepository.save(payment);
    }

    public List<Payment> getPaymentsByTenancy(Long tenancyId) {
        List<Payment> payments = paymentRepository.findByTenancyId(tenancyId);
        payments.forEach(this::updateOverdueStatus);
        return payments;
    }

    public Payment markAsPaid(Long paymentId) {
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidDate(LocalDate.now());
        return paymentRepository.save(payment);
    }

    public List<Payment> getOverduePayments() {
        return paymentRepository.findByDueDateBeforeAndStatus(LocalDate.now(), PaymentStatus.PENDING);
    }

    private void updateOverdueStatus(Payment payment) {
        if (payment.getStatus() == PaymentStatus.PENDING && payment.getDueDate().isBefore(LocalDate.now())) {
            payment.setStatus(PaymentStatus.OVERDUE);
            paymentRepository.save(payment);
        }
    }
}