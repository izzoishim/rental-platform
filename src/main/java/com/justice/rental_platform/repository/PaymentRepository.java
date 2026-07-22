package com.justice.rental_platform.repository;

import com.justice.rental_platform.model.Payment;
import com.justice.rental_platform.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.time.LocalDate;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByTenancyId(Long tenancyId);
    List<Payment> findByStatus(PaymentStatus status);
    List<Payment> findByDueDateBeforeAndStatus(LocalDate date, PaymentStatus status);
}