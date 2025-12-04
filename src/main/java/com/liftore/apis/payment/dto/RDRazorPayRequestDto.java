package com.liftore.apis.payment.dto;

public class RDRazorPayRequestDto {

    private double amount;
    private RDRazorPayPrefill prefill;
    private String name;
    private String currency;
    private RDRazorPayTheme theme;
    private String orderId;
    private String key;
    private String requestDomain;
    private String cancelDomain;

    // Getters and Setters
    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public RDRazorPayPrefill getPrefill() {
        return prefill;
    }

    public void setPrefill(RDRazorPayPrefill RDRazorPayPrefill) {
        this.prefill = RDRazorPayPrefill;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public RDRazorPayTheme getTheme() {
        return theme;
    }

    public void setTheme(RDRazorPayTheme RDRazorPayTheme) {
        this.theme = RDRazorPayTheme;
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getRequestDomain() {
        return requestDomain;
    }

    public void setRequestDomain(String requestDomain) {
        this.requestDomain = requestDomain;
    }

    public String getCancelDomain() {
        return cancelDomain;
    }

    public void setCancelDomain(String cancelDomain) {
        this.cancelDomain = cancelDomain;
    }

    // Nested Prefill Class
    public static class RDRazorPayPrefill {
        private String contact;
        private String name;
        private String email;

        // Getters and Setters
        public String getContact() {
            return contact;
        }

        public void setContact(String contact) {
            this.contact = contact;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public String getEmail() {
            return email;
        }

        public void setEmail(String email) {
            this.email = email;
        }
    }

    // Nested Theme Class
    public static class RDRazorPayTheme {
        private String color;

        // Getters and Setters
        public String getColor() {
            return color;
        }

        public void setColor(String color) {
            this.color = color;
        }
    }
}