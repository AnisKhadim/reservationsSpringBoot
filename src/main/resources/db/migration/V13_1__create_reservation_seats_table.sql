CREATE TABLE `reservation_seats` (
                                     `id` int(11) NOT NULL AUTO_INCREMENT,
                                     `reservation_id` int(11) NOT NULL,
                                     `representation_id` int(11) NOT NULL,
                                     `seat` varchar(4) COLLATE utf8mb4_unicode_ci NOT NULL,
                                     PRIMARY KEY(id),
                                     UNIQUE KEY `reservation_seats_representation_id_seat` (`representation_id`, `seat`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

ALTER TABLE `reservation_seats`
    ADD KEY `reservation_seats_reservation_id_fk_reservations_id` (`reservation_id`);

ALTER TABLE `reservation_seats`
    ADD CONSTRAINT `reservation_seats_reservation_id_fk_reservations_id` FOREIGN KEY (`reservation_id`) REFERENCES `reservations` (`id`) ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE `reservation_seats`
    ADD CONSTRAINT `reservation_seats_representation_id_fk_representations_id` FOREIGN KEY (`representation_id`) REFERENCES `representations` (`id`) ON UPDATE CASCADE ON DELETE RESTRICT;