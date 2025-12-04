package com.liftore.apis.enums;

public enum RDDeliveryServices {
    SHIPROCKET("shiprocket"),
    DELHIVERY("delhivery");
    private final String displayName;
    RDDeliveryServices(String displayName) {
        this.displayName = displayName;
    }
    public String getDisplayName() {
        return displayName;
    }
}
