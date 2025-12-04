package com.liftore.apis.enums;

public enum RDMessageTemplateType {
    REGISTER("Registration"),
    FORGET_PASSWORD("Forget Password"),
    CHANGE_NUMBER("Change Number"),
    ORDER_CONFIRMATION_PENDING("Order Confirmation Pending"),
    ORDER_CONFIRMATION("Order Confirmation"),
    MOBILE_NUMBER_VERIFICATION("Mobile Number Confirmation");

    private final String displayName;

    RDMessageTemplateType(String displayName){
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
