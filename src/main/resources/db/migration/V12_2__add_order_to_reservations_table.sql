ALTER TABLE `reservations`
    ADD `order_id` int(11) DEFAULT NULL;

ALTER TABLE `reservations`
    ADD KEY `reservations_order_id_fk_orders_id` (`order_id`);

ALTER TABLE `reservations`
    ADD CONSTRAINT `reservations_order_id_fk_orders_id` FOREIGN KEY (`order_id`) REFERENCES `orders` (`id`) ON UPDATE CASCADE ON DELETE RESTRICT;