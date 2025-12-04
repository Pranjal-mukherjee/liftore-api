-- Insert for shopperce Partner
INSERT INTO `liftore`.`rdes_menu_builder`
(`id`, `created_at`, `updated_at`, `visibility`, `category_id`, `display_name`, `menu_type`, `order_index`, `partner`, `url`, `icon_id`)
VALUES
-- Men Category
(1, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 1, 'Men', 'NAVBAR', 1, 'shopperce', '/men', NULL),
(2, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 1, 'Men', 'SIDEBAR', 1, 'shopperce', '/men', NULL),
(3, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 1, 'Men', 'HEROBAR', 1, 'shopperce', '/men', NULL),
(4, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 1, 'Men', 'POPULAR', 1, 'shopperce', '/men', NULL),

-- Women Category
(5, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 2, 'Women', 'NAVBAR', 2, 'shopperce', '/women', NULL),
(6, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 2, 'Women', 'SIDEBAR', 2, 'shopperce', '/women', NULL),
(7, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 2, 'Women', 'HEROBAR', 2, 'shopperce', '/women', NULL),
(8, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 2, 'Women', 'POPULAR', 2, 'shopperce', '/women', NULL),

-- Books Category
(9, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 4, 'Books', 'NAVBAR', 3, 'shopperce', '/books', NULL),
(10, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 4, 'Books', 'SIDEBAR', 3, 'shopperce', '/books', NULL),
(11, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 4, 'Books', 'HEROBAR', 3, 'shopperce', '/books', NULL),
(12, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 4, 'Books', 'POPULAR', 3, 'shopperce', '/books', NULL),

-- Health Category
(13, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 3, 'Health', 'NAVBAR', 4, 'shopperce', '/health', NULL),
(14, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 3, 'Health', 'SIDEBAR', 4, 'shopperce', '/health', NULL),
(15, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 3, 'Health', 'HEROBAR', 4, 'shopperce', '/health', NULL),
(16, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 3, 'Health', 'POPULAR', 4, 'shopperce', '/health', NULL),

-- Insert for liftore Partner (Different Category Order: Women, Men, Health, Books)
-- Women Category
(17, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 2, 'Women', 'NAVBAR', 1, 'liftore', '/women', NULL),
(18, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 2, 'Women', 'SIDEBAR', 1, 'liftore', '/women', NULL),
(19, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 2, 'Women', 'HEROBAR', 1, 'liftore', '/women', NULL),
(20, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 2, 'Women', 'POPULAR', 1, 'liftore', '/women', NULL),

-- Men Category
(21, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 1, 'Men', 'NAVBAR', 2, 'liftore', '/men', NULL),
(22, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 1, 'Men', 'SIDEBAR', 2, 'liftore', '/men', NULL),
(23, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 1, 'Men', 'HEROBAR', 2, 'liftore', '/men', NULL),
(24, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 1, 'Men', 'POPULAR', 2, 'liftore', '/men', NULL),

-- Health Category
(25, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 3, 'Health', 'NAVBAR', 3, 'liftore', '/health', NULL),
(26, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 3, 'Health', 'SIDEBAR', 3, 'liftore', '/health', NULL),
(27, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 3, 'Health', 'HEROBAR', 3, 'liftore', '/health', NULL),
(28, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 3, 'Health', 'POPULAR', 3, 'liftore', '/health', NULL),

-- Books Category
(29, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 4, 'Books', 'NAVBAR', 4, 'liftore', '/books', NULL),
(30, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 4, 'Books', 'SIDEBAR', 4, 'liftore', '/books', NULL),
(31, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 4, 'Books', 'HEROBAR', 4, 'liftore', '/books', NULL),
(32, '2024-09-27 10:59:12.451309', '2024-09-27 10:59:12.451312', TRUE, 4, 'Books', 'POPULAR', 4, 'liftore', '/books', NULL);