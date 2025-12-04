package com.liftore.apis.dto.partner;

import com.liftore.apis.payment.order.RDOrderShipmentItemDto;

import java.util.List;

public class RDPartnerOrderDetailsDto extends RDPartnerBriefDetailsDto{
    private List<RDOrderShipmentItemDto> items;
    private String userName;

    public List<RDOrderShipmentItemDto> getItems() {
        return items;
    }

    public void setItems(List<RDOrderShipmentItemDto> items) {
        this.items = items;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
