package com.justice.rental_platform.service;

import com.justice.rental_platform.model.*;
import com.justice.rental_platform.repository.TenancyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class TenancyService {

    private final TenancyRepository tenancyRepository;

    @Autowired
    public TenancyService(TenancyRepository tenancyRepository) {
        this.tenancyRepository = tenancyRepository;
    }

    public Tenancy createFromApplication(RentalApplication application, LocalDate startDate, LocalDate endDate) {
        Tenancy tenancy = new Tenancy(
                application,
                application.getProperty(),
                application.getTenant(),
                startDate,
                endDate,
                application.getProperty().getPrice());
        return tenancyRepository.save(tenancy);
    }

    public List<Tenancy> getTenanciesByTenant(Long tenantId) {
        return tenancyRepository.findByTenantId(tenantId);
    }

    public List<Tenancy> getTenanciesByLandlord(Long landlordId) {
        return tenancyRepository.findByProperty_LandlordId(landlordId);
    }
}