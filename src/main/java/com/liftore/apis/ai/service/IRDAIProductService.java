package com.liftore.apis.ai.service;

import com.liftore.apis.dto.partnerproduct.RDPartnerProductAISuggestionDto;

import java.util.List;

public interface IRDAIProductService {

    void save(RDPartnerProductAISuggestionDto productAISuggestion, String partnerName);

    void delete(Long partnerProductId, String partnerName);

    List<Long> getSuggestedProductIds(long productId, String partnerName);
}
