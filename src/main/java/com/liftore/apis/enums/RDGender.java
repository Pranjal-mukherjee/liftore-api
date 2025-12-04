package com.liftore.apis.enums;

public enum RDGender {

    MALE("Male"), FEMALE("Female"), UNISEX("Unisex"), OTHER("Other"), KIDS("Kids"), KID("Kid"), NONE("None");

    private String displayName;

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    RDGender(String displayName) {
        this.displayName = displayName;
    }
}
