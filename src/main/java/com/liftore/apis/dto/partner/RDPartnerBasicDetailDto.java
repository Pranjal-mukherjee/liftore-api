package com.liftore.apis.dto.partner;

public class RDPartnerBasicDetailDto {
    private String partner;
    private RDPartnerDetailBasicResponseDto partnerDetail;

    public String getPartner() {
        return partner;
    }

    public void setPartner(String partner) {
        this.partner = partner;
    }

    public RDPartnerDetailBasicResponseDto getPartnerDetail() {
        return partnerDetail;
    }

    public void setPartnerDetail(RDPartnerDetailBasicResponseDto partnerDetail) {
        this.partnerDetail = partnerDetail;
    }
}
