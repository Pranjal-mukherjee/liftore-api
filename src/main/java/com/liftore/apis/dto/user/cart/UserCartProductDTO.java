package com.liftore.apis.dto.user.cart;

public class UserCartProductDTO {

    private Long cartId;
    private Integer quantity;
    private Long productId;
    private Long variantId;
    private Double price;

    public UserCartProductDTO(Long cartId, Integer quantity, Long productId, Long variantId, Double price) {
        this.cartId = cartId;
        this.quantity = quantity;
        this.productId = productId;
        this.variantId = variantId;
        this.price = price;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    // Getters and Setters
    public Long getCartId() {
        return cartId;
    }

    public void setCartId(Long cartId) {
        this.cartId = cartId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Long getProductId() {
        return productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }
}