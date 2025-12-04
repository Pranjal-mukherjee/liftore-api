ALTER TABLE `liftore`.`rdes_partner_product_variant_seller`
DROP
COLUMN `shopperce_profit_amount`,
    DROP
COLUMN `shop_profit_amount`,
    DROP
COLUMN `delivery_bearable_amount`,
    DROP
COLUMN `payment_gateway_charge_amount`;

ALTER TABLE `liftore`.`rdes_order_shipment_item`
DROP
COLUMN `actual_delivery_cost`;
ALTER TABLE `liftore`.`rdes_order_shipment_item` CHANGE COLUMN `item_completed` `item_completed` TINYINT(1) NULL DEFAULT 0;

alter table rdes_order_shipment_item modify column amount_paid_to_seller VARCHAR (255) DEFAULT 'UNPAID';
update rdes_order_shipment_item
set amount_paid_to_seller = 'UNPAID'
where amount_paid_to_seller is NULL;

ALTER TABLE rdes_order_shipment_item
    MODIFY COLUMN shipment_item_status ENUM(
    'CANCELLED',
    'DELIVERED',
    'DISPATCHED',
    'IN_CART',
    'PAYMENT_CONFIRMED',
    'PAYMENT_FAILED',
    'PAYMENT_PENDING',
    'PRODUCT_CONFIRMED',
    'PRODUCT_REJECTED',
    'REFUNDED',
    'RETURNED',
    'OUT_FOR_PICKUP',
    'PICKED_UP',
    'OUT_FOR_DELIVERY',
    'PICKUP_SCHEDULED'
    ) NOT NULL;

ALTER TABLE rdes_partner_page_layout
    DROP CONSTRAINT rdes_partner_page_layout_chk_1,
    DROP CONSTRAINT rdes_partner_page_layout_chk_2;

ALTER TABLE rdes_partner_page_layout
    ADD CONSTRAINT rdes_partner_page_layout_chk_1
        CHECK (page IN ('CART_PAGE', 'CATEGORY_PAGE', 'CHECKOUT_PAGE', 'DETAILS_PAGE', 'HOMEPAGE', 'LISTING_PAGE', 'SEARCH_RESULTS_PAGE', 'WISHLIST_PAGE'));

ALTER TABLE rdes_partner_page_layout
    ADD CONSTRAINT rdes_partner_page_layout_chk_2
        CHECK (section IN ('BOX_CATEGORIES', 'CATEGORY_PRODUCTS', 'CIRCULAR_CATEGORIES_LIST', 'CIRCULAR_CATEGORIES_GRID', 'FRAME', 'HERO', 'PRODUCT_DETAILS', 'PRODUCT_GRID', 'PRODUCT_LIST', 'PRODUCT_OVERVIEW', 'PRODUCT_REVIEWS', 'SERVICES'));

ALTER TABLE rdes_partner_page_layout
    CHANGE COLUMN section section ENUM(
        'FRAME',
        'HERO',
        'CIRCULAR_CATEGORIES_LIST',
        'CIRCULAR_CATEGORIES_GRID',
        'PRODUCT_LIST',
        'BOX_CATEGORIES',
        'SERVICES',
        'PRODUCT_DETAILS',
        'PRODUCT_GRID',
        'PRODUCT_REVIEWS',
        'PRODUCT_OVERVIEW',
        'CATEGORY_PRODUCTS'
        ) NULL DEFAULT NULL;

UPDATE rdes_page_layout
    SET section = NULL WHERE section = "CIRCULAR_CATEGORIES";

ALTER TABLE rdes_page_layout
    CHANGE COLUMN section section ENUM(
        'FRAME',
        'HERO',
        'CIRCULAR_CATEGORIES_LIST',
        'CIRCULAR_CATEGORIES_GRID',
        'PRODUCT_LIST',
        'BOX_CATEGORIES',
        'SERVICES',
        'PRODUCT_DETAILS',
        'PRODUCT_GRID',
        'PRODUCT_REVIEWS',
        'PRODUCT_OVERVIEW',
        'CATEGORY_PRODUCTS'
        ) NULL DEFAULT NULL;

UPDATE rdes_page_layout
    SET section = "CIRCULAR_CATEGORIES_LIST" WHERE section IS NULL;

ALTER TABLE rdes_otp
    MODIFY COLUMN type ENUM(
        'CHANGE_NUMBER',
        'FORGET_PASSWORD',
        'ORDER_CONFIRMATION',
        'ORDER_CONFIRMATION_PENDING',
        'REGISTER',
        'MOBILE_NUMBER_VERIFICATION'
        ) NOT NULL;