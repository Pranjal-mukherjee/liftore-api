package com.liftore.apis.ai.serviceimp;

import com.liftore.apis.ai.service.IRDAIProductService;
import com.liftore.apis.dto.partnerproduct.RDPartnerProductAISuggestionDto;
import com.liftore.apis.entity.RDProduct;
import com.liftore.apis.entity.RDProductVariant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class RDAIProductService implements IRDAIProductService {
    private final Logger logger = LoggerFactory.getLogger(this.getClass());


    private final RestTemplate restTemplate;

    public RDAIProductService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public void save(RDPartnerProductAISuggestionDto productAISuggestion, String partnerName) {
        logger.info("save product " + productAISuggestion + " to " + partnerName);

        try {
            final String apiURL = "http://product.blinkcms.ai/save_product/";

            //set header
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJTaG9wcGVyY2UiLCJpYXQiOjE3MDE3Njc2NjZ9.JH4tE6Q9YlC2w5xLvwK2MjdgkZsL3JpftXyIjc7GfOY");
            headers.setAccept(Collections.singletonList(MediaType.TEXT_PLAIN));
            //set body

            RDProduct product = productAISuggestion.getProduct();

            long partnerProductId = productAISuggestion.getPartnerProductId();
            long productId = product.getId();
            String category = product.getMainCategory().getDisplayName();


            StringBuilder description = new StringBuilder();
            StringBuilder productFeatures = new StringBuilder();
            Map<Integer, String> featureMap = new HashMap<>();
            String tempDescription = null;
            int i = 1;
            for (RDProductVariant variant : product.getVariants()) {
                if (tempDescription == null) {
                    tempDescription = variant.getDescription();
                    description.append(variant.getDescription()).append(" ");
                } else if (!tempDescription.equals(variant.getDescription())) {
                    description.append(variant.getDescription()).append(" ");
                }

                int j = 1;
                j = j * i;
                for (String variantFeature : variant.getVariantFeatures()) {
                    if (!featureMap.containsValue(variantFeature)) {
                        featureMap.put(j, variantFeature);
                        productFeatures.append(variantFeature).append(" ");
                    }
                    j++;
                }
                i++;
            }

            // Creating a JSON-compatible request body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("vector_id", partnerProductId);
            requestBody.put("product_id", productId);
            requestBody.put("category", category);
            requestBody.put("description", description.toString().trim());
            requestBody.put("product_features", productFeatures);
            requestBody.put("partner", partnerName);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            //calling api with data
            logger.info("AI Product RDAIProductService save: data requestEntity: {} ", requestEntity);
            String responseEntity = restTemplate.postForObject(apiURL, requestEntity, String.class);
            logger.info("AI Product RDAIProductService save: response entity: {}", responseEntity);
        } catch (Exception e) {
            logger.error("Exception in RDAIProductService save", e);
        }
    }

    @Override
    public void delete(Long partnerProductId, String partnerName) {
        logger.info("Deleting partnerProductId {} for {}", partnerProductId, partnerName);

        try {
            final String apiURL = "http://product.blinkcms.ai/delete_product/?vector_id=" + partnerProductId;
            // Set headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJTaG9wcGVyY2UiLCJpYXQiOjE3MDE3Njc2NjZ9.JH4tE6Q9YlC2w5xLvwK2MjdgkZsL3JpftXyIjc7GfOY");

            // Create request entity with headers
            HttpEntity<String> requestEntity = new HttpEntity<>(headers);

            // Make GET request using exchange
            ResponseEntity<String> responseEntity = restTemplate.exchange(apiURL, HttpMethod.DELETE, requestEntity, String.class);

            logger.info("Delete API response: {}", responseEntity.getBody());
        } catch (Exception e) {
            logger.error("Exception in RDAIProductService delete", e);
        }
    }

    @Override
    public List<Long> getSuggestedProductIds(long productId, String partnerName) {
        try {
            final String apiURL = "http://product.blinkcms.ai/get_product/";

            //set header
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJTaG9wcGVyY2UiLCJpYXQiOjE3MDE3Njc2NjZ9.JH4tE6Q9YlC2w5xLvwK2MjdgkZsL3JpftXyIjc7GfOY");

            //set body
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("product_id", productId);
            requestBody.put("partner", partnerName);

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);
            //calling api with data
            logger.info("AI Product getSuggestedProductIds: data requestEntity: {} ", requestEntity);
            List<Long> responseEntity = restTemplate.postForObject(apiURL, requestEntity, List.class);
            logger.info("AI Product getSuggestedProductIds: response entity: {}", responseEntity);
            return responseEntity;
        } catch (Exception e) {
            logger.error("Exception in RDAIProductService getSuggestedProductIds", e);
        }
        return List.of();
    }
}
