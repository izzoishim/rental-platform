package com.justice.rental_platform.service;

import com.justice.rental_platform.model.Property;
import com.justice.rental_platform.model.PropertyType;
import com.justice.rental_platform.repository.PropertyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class PropertyService {

    private final PropertyRepository propertyRepository;

    @Autowired
    public PropertyService(PropertyRepository propertyRepository) {
        this.propertyRepository = propertyRepository;
    }

    public Property createProperty(Property property) {
        return propertyRepository.save(property);
    }

    public List<Property> getPropertiesByLandlord(Long landlordId) {
        return propertyRepository.findByLandlordId(landlordId);
    }

    public List<Property> getAvailableProperties() {
        return propertyRepository.findByAvailableTrue();
    }

    public Property getPropertyById(Long id) {
        return propertyRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Property not found"));
    }

    public List<Property> searchProperties(String location, PropertyType type,
            BigDecimal minPrice, BigDecimal maxPrice) {
        return propertyRepository.searchAvailable(location, type, minPrice, maxPrice);
    }

    public List<Property> getAllProperties() {
        return propertyRepository.findAll();
    }

    public Property setAvailability(Long propertyId, boolean available) {
        Property property = getPropertyById(propertyId);
        property.setAvailable(available);
        return propertyRepository.save(property);
    }
}
