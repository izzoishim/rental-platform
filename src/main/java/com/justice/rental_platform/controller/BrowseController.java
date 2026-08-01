package com.justice.rental_platform.controller;

import com.justice.rental_platform.model.PropertyType;
import com.justice.rental_platform.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;

@Controller
@RequestMapping("/tenant/browse")
public class BrowseController {

    private final PropertyService propertyService;

    @Autowired
    public BrowseController(PropertyService propertyService) {
        this.propertyService = propertyService;
    }

    @GetMapping
    public String browseProperties(
            @RequestParam(required = false) String location,
            @RequestParam(required = false) PropertyType type,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            Model model) {

        model.addAttribute("properties",
                propertyService.searchProperties(location, type, minPrice, maxPrice));
        model.addAttribute("propertyTypes", PropertyType.values());
        model.addAttribute("selectedLocation", location);
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedMinPrice", minPrice);
        model.addAttribute("selectedMaxPrice", maxPrice);

        return "browse-properties";
    }
}