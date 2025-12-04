package com.liftore.apis.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.liftore.apis.exception.RDBaseException;
import org.springframework.http.HttpStatus;

public enum RDPage {

    // Public-facing pages that display data
    HOMEPAGE("Homepage - The main entry point of the website"),
    LISTING_PAGE("Listing Page - Displays a list of products or categories"),
    CATEGORY_PAGE("Category Page - Displays products grouped by category"),
    DETAILS_PAGE("Details Page - Provides detailed information about a product"),
    CART_PAGE("Cart Page - Shows items added to the shopping cart"),
    CHECKOUT_PAGE("Checkout Page - Facilitates the purchase process"),
    SEARCH_RESULTS_PAGE("Search Results Page - Displays search results"),
    WISHLIST_PAGE("Wishlist Page - Items saved for later purchase");

    private final String description;

    RDPage(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }

    @JsonCreator
    public static RDPage fromString(String value) {
        try {
            return RDPage.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RDBaseException("Page '"+value+"' not found", HttpStatus.NOT_FOUND.value());
        }
    }
}