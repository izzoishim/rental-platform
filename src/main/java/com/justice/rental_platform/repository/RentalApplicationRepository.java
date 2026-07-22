package com.justice.rental_platform.repository;

import com.justice.rental_platform.model.RentalApplication;
import com.justice.rental_platform.model.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RentalApplicationRepository extends JpaRepository<RentalApplication, Long> {
    List<RentalApplication> findByTenantId(Long tenantId);
    List<RentalApplication> findByPropertyId(Long propertyId);
    List<RentalApplication> findByStatus(ApplicationStatus status);
}
