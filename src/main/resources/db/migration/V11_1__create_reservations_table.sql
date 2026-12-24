CREATE TABLE `reservations` (
                                `id` int(11) NOT NULL AUTO_INCREMENT,
                                `user_id` int(11) NOT NULL,
                                `representation_id` int(11) NOT NULL,
                                `places` int(11) NOT NULL,
                                PRIMARY KEY(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE `reservations`
    ADD KEY `reservations_user_id_fk_users_id` (`user_id`);

ALTER TABLE `reservations`
    ADD KEY `reservations_representation_id_fk_representations_id` (`representation_id`);

ALTER TABLE `reservations`
    ADD CONSTRAINT `reservations_user_id_fk_users_id` FOREIGN KEY (`user_id`) REFERENCES `users` (`id`) ON UPDATE CASCADE ON DELETE RESTRICT;

ALTER TABLE `reservations`
    ADD CONSTRAINT `reservations_representation_id_fk_representations_id` FOREIGN KEY (`representation_id`) REFERENCES `representations` (`id`) ON UPDATE CASCADE ON DELETE RESTRICT;