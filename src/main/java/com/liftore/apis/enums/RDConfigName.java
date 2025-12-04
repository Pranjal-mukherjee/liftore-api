package com.liftore.apis.enums;

public enum RDConfigName {
    //@Rules:
    // All the name for the boolean values must start with SHOW
    // All name for the display text must be start with GET
    // Every config should belong to a group

    //add for shops/partners
    GET_SHOP_MULTIPLY_PRICE,
    GET_SHOP_PER_ITEM_SHIPPING_COST,
    GET_SHOP_MINIMUM_FREE_SHIPPING_PRICE,
    GET_SHOP_SENDER_NAME,
    GET_SHOP_PAYMENT_CURRENCY,
    GET_SHOP_NAME
    ,

    //add for all
    GET_SHOPPERCE_SMS_SERVICE_USERNAME,
    GET_SHOPPERCE_SMS_SERVICE_PASSWORD,
    GET_SHOPPERCE_SMS_SERVICE_URL,
    GET_SHOPPERCE_SHIPPING_BEARABLE_AMOUNT_FRACTION,
    GET_SHOPPERCE_LAST_CANCELLATION_DAY,
    GET_SHOPPERCE_COURIER_ID,
    GET_SHOPPERCE_ZOHO_MAIL_API_KEY;
}