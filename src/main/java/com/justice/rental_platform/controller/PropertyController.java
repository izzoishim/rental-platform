package com.justice.rental_platform.controller;

import com.justice.rental_platform.model.Image;
import com.justice.rental_platform.model.Property;
import com.justice.rental_platform.model.PropertyType;
import com.justice.rental_platform.model.User;
import com.justice.rental_platform.repository.UserRepository;
import com.justice.rental_platform.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import com.justice.rental_platform.repository.ImageRepository;
import com.justice.rental_platform.service.FileStorageService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/landlord/properties")
public class PropertyController {

    private final PropertyService propertyService;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final ImageRepository imageRepository;

    @Autowired
    public PropertyController(PropertyService propertyService, UserRepository userRepository,
            FileStorageService fileStorageService, ImageRepository imageRepository) {
        this.propertyService = propertyService;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
        this.imageRepository = imageRepository;
    }

    @GetMapping
    public String listMyProperties(Authentication authentication, Model model) {
        User landlord = getCurrentUser(authentication);
        List<Property> properties = propertyService.getPropertiesByLandlord(landlord.getId());

        Map<Long, List<Image>> imagesByProperty = new HashMap<>();
        for (Property p : properties) {
            imagesByProperty.put(p.getId(), imageRepository.findByPropertyId(p.getId()));
        }

        model.addAttribute("properties", properties);
        model.addAttribute("imagesByProperty", imagesByProperty);
        return "landlord-properties";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("propertyTypes", PropertyType.values());
        return "property-form";
    }

    @PostMapping("/new")
    public String createProperty(@RequestParam String title,
            @RequestParam String description,
            @RequestParam String location,
            @RequestParam PropertyType type,
            @RequestParam BigDecimal price,
            @RequestParam(required = false) List<MultipartFile> images,
            Authentication authentication) {
        User landlord = getCurrentUser(authentication);
        Property property = new Property(title, description, location, type, price, landlord);
        Property savedProperty = propertyService.createProperty(property);

        if (images != null) {
            for (MultipartFile image : images) {
                if (!image.isEmpty()) {
                    String storedFilename = fileStorageService.store(image);
                    imageRepository.save(new Image(storedFilename, savedProperty));
                }
            }
        }

        return "redirect:/landlord/properties";
    }

    private User getCurrentUser(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Logged in user not found"));
    }
}
