package com.liftore.apis.scheduler;

import com.liftore.apis.common.CommonUtils;
import com.liftore.apis.dto.product.RDGoogleProductVariantFeedDto;
import com.liftore.apis.entity.RDPartner;
import com.liftore.apis.entity.RDProduct;
import com.liftore.apis.entity.RDProductVariant;
import com.liftore.apis.enums.RDGender;
import com.liftore.apis.exception.RDBaseException;
import com.liftore.apis.repository.RDPartnerRepository;
import com.liftore.apis.repository.RDProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

@Service
public class RDGoogleFeedScheduler {

    @Value("${file.upload.feeds.path}")
    private String FEED_DIRECTORY;
    private final Logger logger = LoggerFactory.getLogger(RDGoogleFeedScheduler.class);

    private final RDProductRepository productRepository;
    private final RDPartnerRepository partnerRepository;

    public RDGoogleFeedScheduler(RDProductRepository productRepository, RDPartnerRepository partnerRepository) {
        this.productRepository = productRepository;
        this.partnerRepository = partnerRepository;
    }

    @Scheduled(cron = "00 00 03 * * ?", zone = "Asia/Kolkata") // Runs at 3 AM IST daily
    public void productsFeedScheduler() {
        logger.info("Scheduler logs: Start product feed scheduler");
        try {
            List<RDGoogleProductVariantFeedDto> productVariantFeeds = productRepository.findAllPartnersProducts();
            if (productVariantFeeds != null && !productVariantFeeds.isEmpty()) {
                logger.info("Scheduler logs: product variants size {}", productVariantFeeds.size());
                Map<String, List<RDProductVariant>> productPartnerMap = productVariantFeeds.stream()
                        .collect(Collectors.groupingBy(
                                RDGoogleProductVariantFeedDto::getPartnerName,  // Group by partnerName
                                Collectors.mapping(RDGoogleProductVariantFeedDto::getProductVariant, Collectors.toList()) // Extract RDProduct
                        ));

                if (!productPartnerMap.isEmpty()) {
                    productPartnerMap.forEach(this::createGoogleProductFeeds);
                }
            } else {
                logger.info("Scheduler logs: product variants size are empty");
            }
        } catch (Exception e) {
            logger.error("Scheduler Exception: productsFeedScheduler ", e);
        }
    }

    private void createGoogleProductFeeds(String partnerName, List<RDProductVariant> productVariants) {
        try {
            if (productVariants != null && !productVariants.isEmpty()) {
                try {
                    logger.info("Scheduler logs: Creating product feed for {}", partnerName);
                    RDPartner partner = partnerRepository.findByPartner(partnerName);
                    if (partner != null) {

                        // Initialize Document
                        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
                        DocumentBuilder builder = factory.newDocumentBuilder();
                        Document documentElement = builder.newDocument();

                        // Create RSS Root
                        Element rss = documentElement.createElement("rss");
                        rss.setAttribute("xmlns:g", "http://base.google.com/ns/1.0");
                        rss.setAttribute("version", "2.0");
                        documentElement.appendChild(rss);

                        // Create Channel Element
                        Element channel = documentElement.createElement("channel");
                        rss.appendChild(channel);
                        String path = null;
                        if (partner.getPartnerDetail() != null && CommonUtils.isValidString(partner.getPartnerDetail().getTitle())) {
                            // Add Channel Metadata
                            Element titleElement = documentElement.createElement("title");
                            titleElement.appendChild(documentElement.createTextNode(partner.getPartnerDetail().getTitle()));
                            channel.appendChild(titleElement);
                        }

                        if (CommonUtils.isValidString(partner.getDomain())) {
                            Element linkElement = documentElement.createElement("link");
                            linkElement.appendChild(documentElement.createTextNode(partner.getDomain()));
                            channel.appendChild(linkElement);
                            List<String> domain = Arrays.stream(partner.getDomain().split("\\.")).toList();
                            String domainName = null;
                            if(domain.size() < 3){
                                domainName = domain.getFirst();
                            }
                            else{
                                if(domain.contains("shopperce")){
                                    domainName = domain.getFirst();
                                }
                                else{
                                    domainName = domain.get(domain.size()-2);
                                }
                            }
                            if (domainName != null) {
                                path = FEED_DIRECTORY + "google" + File.separator + domainName;
                            }

                        }

                        if (partner.getPartnerDetail() != null && CommonUtils.isValidString(partner.getPartnerDetail().getPartnerDescription())) {
                            Element descriptionElement = documentElement.createElement("description");
                            descriptionElement.appendChild(documentElement.createTextNode(partner.getPartnerDetail().getPartnerDescription()));
                            channel.appendChild(descriptionElement);
                        }

                        productVariants.forEach(variant -> {
                            RDProduct product = variant.getProduct();
                            createXMLItem(variant, partner, product, documentElement, channel);
                        });

                        // Write to File
                        TransformerFactory transformerFactory = TransformerFactory.newInstance();
                        Transformer transformer = transformerFactory.newTransformer();
                        DOMSource domSource = new DOMSource(documentElement);

                        // Ensure the directory exists
                        String fileName = "products.xml";

                        if(path != null){
                            File directory = new File(path);
                            if (!directory.exists()) {
                                directory.mkdirs();
                            }
                            // Save XML file to server
                            String filePath = path + File.separator + fileName;

                            StreamResult streamResult = new StreamResult(new File(filePath));

                            transformer.transform(domSource, streamResult);
                            logger.info("Scheduler logs: product feed scheduler completed for partner {} and file path {}", partnerName, filePath);
                        }
                        else{
                            throw new RDBaseException("Domain Not Set For Partner", HttpStatus.BAD_REQUEST.value());
                        }

                    }
                } catch (Exception e) {
                    logger.error("Scheduler Exception: createGoogleProductFeeds ", e);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error generating XML feed", e);
        }
    }

    private static void createXMLItem(RDProductVariant variant, RDPartner partner, RDProduct product, Document documentElement, Element channel) {
        Double shippingWeight = variant.getShippingWeight();

        //shipping weight is mandatory
        if (shippingWeight != null) {

            String url = partner.getDomain() + "/product-details/" + product.getProductCode() + "?variantId=" + variant.getId();
            String imageUrl = "https://shopperce.ai" + variant.getMainImage().getFirst().getUrl();
            long quantity = variant.getSellers().getFirst().getQuantity();
            String stock = quantity != 0 ? "in_stock" : "out_of_stock";
            String productCondition = !product.isRefurbished() ? "new" : "refurbished";

            String brandName = product.getBrand() != null && !product.getBrand().isEmpty() ? product.getBrand().getFirst().getName() : "";
            String categoryName = product.getMainCategory().getDisplayName();

            String id = "Product_Variant_" + variant.getId();
            String description = CommonUtils.isValidString(variant.getDescription()) ? variant.getDescription() : "";
            double price = variant.getPrice();
            String title = variant.getTitle();
            RDGender gender = product.getGender();

            Element item = documentElement.createElement("item");

            if (CommonUtils.isValidString(id)) {
                appendElement(documentElement, item, "g:id", id);
            }
            if (CommonUtils.isValidString(title)) {
                appendElement(documentElement, item, "g:title", title);
            }
            if (CommonUtils.isValidString(description)) {
                description = CommonUtils.removeInvalidXMLChars(description);
                appendElement(documentElement, item, "g:description", description);
            }
            if (CommonUtils.isValidString(url)) {
                appendElement(documentElement, item, "g:link", url);
            }
            if (CommonUtils.isValidString(imageUrl)) {
                appendElement(documentElement, item, "g:image_link", imageUrl);
            }
            if (CommonUtils.isValidString(productCondition)) {
                appendElement(documentElement, item, "g:condition", productCondition);
            }
            if (CommonUtils.isValidString(stock)) {
                appendElement(documentElement, item, "g:availability", stock);
            }
            if (price != 0) {
                appendElement(documentElement, item, "g:price", price + " INR");
            }
            if (CommonUtils.isValidString(brandName)) {
                appendElement(documentElement, item, "g:brand", brandName);
            }
            if (CommonUtils.isValidString(categoryName)) {
                appendElement(documentElement, item, "g:google_product_category", categoryName);
            }

            if (gender != null && gender == RDGender.MALE || gender == RDGender.FEMALE || gender == RDGender.UNISEX) {
                appendElement(documentElement, item, "g:gender", gender.getDisplayName());
            }
            channel.appendChild(item);

            appendElement(documentElement, item, "g:shipping_weight", shippingWeight + " kg");
        }
    }

    private static void appendElement(Document doc, Element parent, String name, String value) {
        if (value != null && !value.isEmpty()) {
            Element element = doc.createElement(name);
            element.appendChild(doc.createTextNode(value));
            parent.appendChild(element);
        }
    }
}
