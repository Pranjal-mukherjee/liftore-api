package com.liftore.apis.dto.xmlfeed;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

@XmlRootElement(name = "item")
@XmlAccessorType(XmlAccessType.FIELD)
public class RDProductGoogleFeed {

    @XmlElement(name = "id")
    private String id;

    @XmlElement(name = "title")
    private String title;

    @XmlElement(name = "description")
    private String description;

    @XmlElement(name = "link")
    private String link;

    @XmlElement(name = "imageLink")
    private String imageLink;

    @XmlElement(name = "availability")
    private String availability;

    @XmlElement(name = "price")
    private Double price;

    @XmlElement(name = "currency")
    private String currency;

    @XmlElement(name = "condition")
    private String condition;

    @XmlElement(name = "brand")
    private String brand;

    @XmlElement(name = "productCategory")
    private String productCategory;

    public RDProductGoogleFeed() {
    }


    public RDProductGoogleFeed(String id, String title, String description, String link, String imageLink,
                               String availability, Double price, String currency, String condition,
                               String productCategory, String brand) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.link = link;
        this.imageLink = imageLink;
        this.availability = availability;
        this.price = price;
        this.currency = currency;
        this.condition = condition;
        this.productCategory = productCategory;
        this.brand = brand;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLink() {
        return link;
    }

    public void setLink(String link) {
        this.link = link;
    }

    public String getImageLink() {
        return imageLink;
    }

    public void setImageLink(String imageLink) {
        this.imageLink = imageLink;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getCondition() {
        return condition;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getProductCategory() {
        return productCategory;
    }

    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }
}
