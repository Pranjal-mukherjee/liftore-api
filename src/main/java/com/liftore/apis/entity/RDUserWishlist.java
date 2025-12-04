package com.liftore.apis.entity;

import com.liftore.apis.base.RDBaseEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "rdes_wishlist")
public class RDUserWishlist extends RDBaseEntity {
    @ManyToOne
    @JoinColumn(name = "user_id")
    private RDUser user;
    private Long productId;
    private String partner;

    public RDUser getUser() {
        return user;
    }

    public void setUser(RDUser user) {
        this.user = user;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

}
