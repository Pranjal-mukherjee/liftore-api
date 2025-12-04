package com.liftore.apis.authentication.dto;

public class RDUserVerificationNumberResponseDto {
    private String mobileNumber;
    private boolean isNumberVerified;

    public RDUserVerificationNumberResponseDto() {
    }

    public RDUserVerificationNumberResponseDto(String mobileNumber, boolean isNumberVerified) {
        this.mobileNumber = mobileNumber;
        this.isNumberVerified = isNumberVerified;
    }

    public String getMobileNumber() {
        return mobileNumber;
    }

    public void setMobileNumber(String mobileNumber) {
        this.mobileNumber = mobileNumber;
    }

    public boolean isNumberVerified() {
        return isNumberVerified;
    }

    public void setNumberVerified(boolean numberVerified) {
        isNumberVerified = numberVerified;
    }
}
