ALTER TABLE `liftore`.`rdes_partner_product`
ADD INDEX `FK_Partner_idx` (`partner_id` ASC),
ADD INDEX `FK_Product_idx` (`product_id` ASC);
ALTER TABLE `liftore`.`rdes_partner_product`
ADD CONSTRAINT `FK_Partner`
FOREIGN KEY (`partner_id`)
REFERENCES `liftore`.`rdes_partner` (`id`)
ON DELETE NO ACTION
ON UPDATE NO ACTION,
ADD CONSTRAINT `FK_Product`
FOREIGN KEY (`product_id`)
REFERENCES `liftore`.`rdes_product` (`id`)
ON DELETE NO ACTION
ON UPDATE NO ACTION;



ALTER TABLE rdes_product_seller
ADD CONSTRAINT fk_seller
FOREIGN KEY (seller_id) REFERENCES rdes_seller(id);

ALTER TABLE rdes_product_seller
ADD CONSTRAINT fk_partner_seller
FOREIGN KEY (product_id) REFERENCES rdes_product(id);