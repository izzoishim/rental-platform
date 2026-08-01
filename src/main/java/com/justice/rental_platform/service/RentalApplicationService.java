package com.justice.rental_platform.service;

import com.justice.rental_platform.model.*;
import com.justice.rental_platform.repository.RentalApplicationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RentalApplicationService {

    private final RentalApplicationRepository applicationRepository;

    @Autowired
    public RentalApplicationService(RentalApplicationRepository applicationRepository) {
        this.applicationRepository = applicationRepository;
    }

    public RentalApplication submitApplication(Property property, User tenant) {
        boolean alreadyApplied = applicationRepository.findByTenantId(tenant.getId())
                .stream()
                .anyMatch(app -> app.getProperty().getId().equals(property.getId())
                        && app.getStatus() == ApplicationStatus.PENDING);

        if (alreadyApplied) {
            throw new IllegalStateException("You already have a pending application for this property");
        }

        RentalApplication application = new RentalApplication(property, tenant);
        return applicationRepository.save(application);
    }

    public List<RentalApplication> getApplicationsByTenant(Long tenantId) {
        return applicationRepository.findByTenantId(tenantId);
    }

    public List<RentalApplication> getApplicationsForLandlordProperties(Long landlordId) {
        return applicationRepository.findAll().stream()
                .filter(app -> app.getProperty().getLandlord().getId().equals(landlordId))
                .toList();
    }

    public RentalApplication getById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
    }

    public RentalApplication approve(Long applicationId) {
        RentalApplication app = getById(applicationId);
        app.setStatus(ApplicationStatus.APPROVED);
        app.setReviewedAt(java.time.LocalDateTime.now());
        return applicationRepository.save(app);
    }

    public RentalApplication reject(Long applicationId) {
        RentalApplication app = getById(applicationId);
        app.setStatus(ApplicationStatus.REJECTED);
        app.setReviewedAt(java.time.LocalDateTime.now());
        return applicationRepository.save(app);
    }
}