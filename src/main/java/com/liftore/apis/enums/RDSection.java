package com.liftore.apis.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.liftore.apis.exception.RDBaseException;
import org.springframework.http.HttpStatus;

public enum RDSection {

    FRAME("Frame"),
    HERO("Herobar"),
    CIRCULAR_CATEGORIES("Circular Categories"),
    PRODUCT_LIST("Product List"),
    BOX_CATEGORIES("Box Categories"),
    SERVICES("Services"),
    PRODUCT_DETAILS("Product Details"),
    PRODUCT_GRID("Product Grid"),
    PRODUCT_REVIEWS("Product Reviews"),
    PRODUCT_OVERVIEW("Product Overview"),
    CATEGORY_PRODUCTS("Category Products");

    private final String description;

    RDSection(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @JsonCreator
    public static RDSection fromString(String value) {
        try {
            return RDSection.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RDBaseException("Section '" + value + "' not found", HttpStatus.NOT_FOUND.value());
        }
    }
}
