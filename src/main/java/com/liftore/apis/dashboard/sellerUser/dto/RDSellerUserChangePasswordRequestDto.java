package com.liftore.apis.dashboard.sellerUser.dto;

public class RDSellerUserChangePasswordRequestDto {
    private String oldPassword;
    private String newPassword;
    public String getOldPassword() {
        return oldPassword;
    }
    public void setOldPassword(String oldPassword) {
        this.oldPassword = oldPassword;
    }
    public String getNewPassword() {
        return newPassword;
    }
    public void setNewPassword(String newPassword) {
        this.newPassword = newPassword;
    }
}
