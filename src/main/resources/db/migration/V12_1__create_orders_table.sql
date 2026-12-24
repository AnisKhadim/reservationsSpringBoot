CREATE TABLE `orders` (
                          `id` int(11) NOT NULL AUTO_INCREMENT,
                          `user_id` int(11) NOT NULL,
                          `delivery` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
                          `payment` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
                          `status` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL,
                          `created_at` datetime(6) NOT NULL,
                          PRIMARY KEY(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE `orders`
    ADD KEY `orders_user_id_fk_users_id` (`user_id`);

ALTER TABLE `orders`
    ADD CONSTRAINT `orders_user_id_fk_users_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON UPDATE CASCADE ON DELETE RESTRICT;