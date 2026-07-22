package com.justice.rental_platform.repository;

import com.justice.rental_platform.model.Tenancy;
import com.justice.rental_platform.model.TenancyStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TenancyRepository extends JpaRepository<Tenancy, Long> {
    List<Tenancy> findByTenantId(Long tenantId);
    List<Tenancy> findByProperty_LandlordId(Long landlordId);
    List<Tenancy> findByStatus(TenancyStatus status);
}
