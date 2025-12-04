package com.liftore.apis.base;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ModelAttribute;

public class RDBasePartnerController {
    @ModelAttribute("partner")
    public String getPartnerHeader(HttpServletRequest request) {
        return request.getHeader("partner");
    }
}
