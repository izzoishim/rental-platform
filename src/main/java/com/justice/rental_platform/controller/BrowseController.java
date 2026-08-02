package com.justice.rental_platform.controller;

import com.justice.rental_platform.model.Image;
import com.justice.rental_platform.model.Property;
import com.justice.rental_platform.model.PropertyType;
import com.justice.rental_platform.repository.ImageRepository;
import com.justice.rental_platform.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/tenant/browse")
public class BrowseController {

    private final PropertyService propertyService;
    private final ImageRepository imageRepository;

    @Autowired
    public BrowseController(PropertyService propertyService, ImageRepository imageRepository) {
        this.propertyService = propertyService;
        this.imageRepository = imageRepository;
    }

    @GetMapping
    public String browseProperties(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) PropertyType type,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            Model model) {

        List<Property> properties = propertyService.searchProperties(location, type, minPrice, maxPrice);

        Map<Long, List<Image>> imagesByProperty = new HashMap<>();
        for (Property p : properties) {
            imagesByProperty.put(p.getId(), imageRepository.findByPropertyId(p.getId()));
        }

        model.addAttribute("properties", properties);
        model.addAttribute("imagesByProperty", imagesByProperty);
        model.addAttribute("propertyTypes", PropertyType.values());
        model.addAttribute("selectedLocation", location);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedMinPrice", minPrice);
        model.addAttribute("selectedMaxPrice", maxPrice);

        return "browse-properties";
    }
}