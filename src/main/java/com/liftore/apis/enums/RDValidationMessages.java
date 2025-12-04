package com.liftore.apis.enums;

public enum RDValidationMessages {

    FIELD_REQUIRED_ID("This field is required. Please ensure it is filled out."),
    // Blank Field Validation
    FIELD_BLANK("This field cannot be blank. Please enter a value."),
    
    // Required Field Validation
    FIELD_REQUIRED("This field is required. Please ensure it is filled out."),
    
    // Missing Image Validation
    IMAGE_REQUIRED("Image is required. Please upload a valid image file."),
    
    // Image Size Constraint Validation
    IMAGE_SIZE_EXCEEDED("The image file size exceeds the allowed limit. Please upload a smaller image."),
    
    // Length Constraint Validation
    LENGTH_CONSTRAINT("The length must be between {min} and {max} characters."),
    USERNAME_LENGTH("The username must be between 5 and 20 characters long."),
    
    // Invalid Number Format Validation
    INVALID_NUMBER("Please enter a valid number."),
    NUMBER_RANGE("The quantity must be between 1 and 100."),
    
    // Email Validation
    INVALID_EMAIL("Please enter a valid email address."),
    
    // Pattern Matching Validation
    INVALID_PATTERN("Please enter a valid format for this field."),
    INVALID_PHONE_NUMBER("Phone number must be in the format +1234567890.");

    private final String message;

    RDValidationMessages(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}