package com.liftore.apis.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.liftore.apis.exception.RDBaseException;
import org.springframework.http.HttpStatus;

public enum RDTheme {

    // Specific Themes
    URBAN_THREADS("Urban Threads - Modern clothing shops"),
    RUSTIC_CHARM("Rustic Charm - Handmade or artisanal products"),
    TECH_ESSENTIALS("Tech Essentials - Electronics and gadgets"),
    GREEN_HAVEN("Green Haven - Eco-friendly and organic products"),
    GLAM_AVENUE("Glam Avenue - Beauty and luxury items"),
    PLAYFUL_NOOK("Playful Nook - Toys and children's products"),

    // Generic Themes
    INSPIRE("Inspire - A versatile and elegant theme"),
    VERSA("Versa - Flexible for various shop types"),
    CANVAS("Canvas - Clean and customizable"),
    ELEVATE("Elevate - Modern and minimalist design"),
    SPARK("Spark - Vibrant and eye-catching"),
    HORIZON("Horizon - Sleek and professional"),
    NOVA("Nova - Trendy and innovative design"),
    ELEMENT("Element - Simple and functional"),
    PRIME("Prime - Premium and polished");

    private final String displayValue;

    RDTheme(String displayValue) {
        this.displayValue = displayValue;
    }

    public String getDisplayValue() {
        return displayValue;
    }

    @JsonCreator
    public static RDTheme fromString(String value) {
        try {
            return RDTheme.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RDBaseException("Theme '"+value+"' not found", HttpStatus.NOT_FOUND.value());
        }
    }
}
