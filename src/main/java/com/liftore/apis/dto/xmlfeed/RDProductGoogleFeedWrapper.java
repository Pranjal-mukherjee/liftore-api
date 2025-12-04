package com.liftore.apis.dto.xmlfeed;

import jakarta.xml.bind.annotation.XmlElement;

import java.util.List;

public class RDProductGoogleFeedWrapper {

    @XmlElement(name = "product")
    private List<RDProductGoogleFeed> productGoogleFeeds;

    public RDProductGoogleFeedWrapper() {
    }

    public RDProductGoogleFeedWrapper(List<RDProductGoogleFeed> productGoogleFeeds) {
        this.productGoogleFeeds = productGoogleFeeds;
    }

    public List<RDProductGoogleFeed> getProductGoogleFeeds() {
        return productGoogleFeeds;
    }

    public void setProductGoogleFeeds(List<RDProductGoogleFeed> productGoogleFeeds) {
        this.productGoogleFeeds = productGoogleFeeds;
    }
}
