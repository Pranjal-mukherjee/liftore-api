package com.liftore.apis.common;

import com.liftore.apis.exception.RDBaseException;
import org.json.JSONArray;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.client.WebClient;

public class CommonAPIs {
    private static final WebClient webClient = WebClient.create();
    private static final String postalURL = "https://api.postalpincode.in/pincode/";
    private static final Logger logger = LoggerFactory.getLogger(CommonAPIs.class);

    public static String getValidStateFromPincode(String userPinCode) {
        try {
            Integer userPin = CommonUtils.getInteger(userPinCode);
            String userURL = postalURL + userPin;

            String response = webClient.get().
                    uri(userURL)
                    .retrieve()
                    .bodyToMono(String.class).block();
            if (response != null) {
                JSONArray jsonArray = new JSONArray(response);
                JSONObject jsonObject = jsonArray.getJSONObject(0);
                if ("Success".equals(jsonObject.get("Status"))) {
                    jsonArray = jsonObject.getJSONArray("PostOffice");
                    jsonObject = jsonArray.getJSONObject(0);
                    return jsonObject.get("State").toString();
                }
                throw new RDBaseException("Pincode Invalid !", HttpStatus.BAD_REQUEST.value());
            }
        } catch (Exception e) {
            logger.error("Error in getValidStateFromPincode ",e);
        }
        return null;
    }
}
