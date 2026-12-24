INSERT INTO `reservations` (`user_id`, `representation_id`, `places`)
SELECT `id`, 1, 3 FROM `users` WHERE `login` = 'anna';

INSERT INTO `reservations` (`user_id`, `representation_id`, `places`)
SELECT `id`, 2, 5 FROM `users` WHERE `login` = 'anna';