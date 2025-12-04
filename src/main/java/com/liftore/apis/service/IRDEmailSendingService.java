package com.liftore.apis.service;

import com.liftore.apis.entity.RDPartner;
import com.liftore.apis.payment.order.RDOrder;
import com.liftore.apis.payment.order.RDOrderShipment;
import com.liftore.apis.payment.order.RDOrderShipmentItem;
import jakarta.mail.MessagingException;
import jakarta.transaction.Transactional;

import java.io.UnsupportedEncodingException;
import java.util.List;

public interface IRDEmailSendingService {

    @Transactional
    void sendRejectOrderMail(List<RDOrderShipmentItem> items, RDOrder order, String[] to) throws MessagingException, UnsupportedEncodingException;

    @Transactional
    void sendConfirmOrderMail(List<RDOrderShipmentItem> items, RDOrder order, String[] to) throws MessagingException, UnsupportedEncodingException;

    @Transactional
    void sendWelcomeMail(String[] to, String partner) throws MessagingException, UnsupportedEncodingException;

    @Transactional
    void sendDeliveredOrderMail(String partner, RDOrderShipment shipment, String[] to) throws MessagingException, UnsupportedEncodingException;

    @Transactional
    void sendOrderArrivalEmailToAdmin(RDOrder order) throws MessagingException, UnsupportedEncodingException;
}
