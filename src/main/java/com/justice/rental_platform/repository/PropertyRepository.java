package com.justice.rental_platform.repository;

import com.justice.rental_platform.model.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PropertyRepository extends JpaRepository<Property, Long> {
    List<Property> findByAvailableTrue();
    List<Property> findByLandlordId(Long landlordId);
}