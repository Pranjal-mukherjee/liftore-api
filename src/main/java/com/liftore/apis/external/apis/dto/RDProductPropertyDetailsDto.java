package com.liftore.apis.external.apis.dto;

public class RDProductPropertyDetailsDto {
    private Double shippingWeight;
    private String packageDimensions;
    private String postalCode;

    public RDProductPropertyDetailsDto(Double shippingWeight, String packageDimensions, String postalCode) {
        this.shippingWeight = shippingWeight;
        this.packageDimensions = packageDimensions;
        this.postalCode = postalCode;
    }

    public Double getShippingWeight() {
        return shippingWeight;
    }

    public void setShippingWeight(Double shippingWeight) {
        this.shippingWeight = shippingWeight;
    }

    public String getPackageDimensions() {
        return packageDimensions;
    }

    public void setPackageDimensions(String packageDimensions) {
        this.packageDimensions = packageDimensions;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }
}
