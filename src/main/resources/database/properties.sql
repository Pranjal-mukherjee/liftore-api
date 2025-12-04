-- Insert attribute properties
INSERT INTO `rdes_attribute_property` (`id`, `created_at`, `updated_at`, `visibility`, `name`, `attribute_id`,`type`) VALUES
-- Common Colors
(1, NOW(), NOW(), TRUE, 'RED', 1,"ALL"),
(2, NOW(), NOW(), TRUE, 'GREEN', 1,"ALL"),
(3, NOW(), NOW(), TRUE, 'BLUE', 1,"ALL"),
(4, NOW(), NOW(), TRUE, 'BLACK', 1,"ALL"),
(5, NOW(), NOW(), TRUE, 'WHITE', 1,"ALL"),
(6, NOW(), NOW(), TRUE, 'YELLOW', 1,"ALL"),
(7, NOW(), NOW(), TRUE, 'ORANGE', 1,"ALL"),
(8, NOW(), NOW(), TRUE, 'PURPLE', 1,"ALL"),
(9, NOW(), NOW(), TRUE, 'PINK', 1,"ALL"),
(10, NOW(), NOW(), TRUE, 'GRAY', 1,"ALL"),

-- Neutral Colors
(11, NOW(), NOW(), TRUE, 'BROWN', 1,"ALL"),
(12, NOW(), NOW(), TRUE, 'BEIGE', 1,"ALL"),
(13, NOW(), NOW(), TRUE, 'IVORY', 1,"ALL"),
(14, NOW(), NOW(), TRUE, 'TAUPE', 1,"ALL"),
(15, NOW(), NOW(), TRUE, 'NAVY', 1,"ALL"),

-- Metallic and Shimmering Colors
(16, NOW(), NOW(), TRUE, 'GOLD', 1,"ALL"),
(17, NOW(), NOW(), TRUE, 'SILVER', 1,"ALL"),
(18, NOW(), NOW(), TRUE, 'ROSE_GOLD', 1,"ALL"),
(19, NOW(), NOW(), TRUE, 'BRONZE', 1,"ALL"),
(20, NOW(), NOW(), TRUE, 'COPPER', 1,"ALL"),

-- Pastel Shades (Popular in Fashion and Home Decor)
(21, NOW(), NOW(), TRUE, 'PASTEL_PINK', 1,"ALL"),
(22, NOW(), NOW(), TRUE, 'PASTEL_BLUE', 1,"ALL"),
(23, NOW(), NOW(), TRUE, 'MINT_GREEN', 1,"ALL"),
(24, NOW(), NOW(), TRUE, 'LAVENDER', 1,"ALL"),
(25, NOW(), NOW(), TRUE, 'PEACH', 1,"ALL"),

-- Earthy and Natural Tones
(26, NOW(), NOW(), TRUE, 'OLIVE', 1,"ALL"),
(27, NOW(), NOW(), TRUE, 'MUSTARD', 1,"ALL"),
(28, NOW(), NOW(), TRUE, 'RUST', 1,"ALL"),
(29, NOW(), NOW(), TRUE, 'CHARCOAL', 1,"ALL"),
(30, NOW(), NOW(), TRUE, 'SAND', 1,"ALL"),

-- Jewel Tones (Popular for Accessories and Evening Wear)
(31, NOW(), NOW(), TRUE, 'EMERALD', 1,"ALL"),
(32, NOW(), NOW(), TRUE, 'RUBY', 1,"ALL"),
(33, NOW(), NOW(), TRUE, 'SAPPHIRE', 1,"ALL"),
(34, NOW(), NOW(), TRUE, 'AMETHYST', 1,"ALL"),
(35, NOW(), NOW(), TRUE, 'TURQUOISE', 1,"ALL"),

-- Trend Colors (Fashion-forward options)
(36, NOW(), NOW(), TRUE, 'NEON_GREEN', 1,"ALL"),
(37, NOW(), NOW(), TRUE, 'NEON_PINK', 1,"ALL"),
(38, NOW(), NOW(), TRUE, 'COBALT_BLUE', 1,"ALL"),
(39, NOW(), NOW(), TRUE, 'FUCHSIA', 1,"ALL"),
(40, NOW(), NOW(), TRUE, 'WINE', 1,"ALL"),

-- Shades of White and Off-Whites
(41, NOW(), NOW(), TRUE, 'CREAM', 1,"ALL"),
(42, NOW(), NOW(), TRUE, 'OFF_WHITE', 1,"ALL"),
(43, NOW(), NOW(), TRUE, 'PEARL', 1,"ALL"),
(44, NOW(), NOW(), TRUE, 'SNOW', 1,"ALL"),

-- Shades of Black and Dark Colors
(45, NOW(), NOW(), TRUE, 'JET_BLACK', 1,"ALL"),
(46, NOW(), NOW(), TRUE, 'INK', 1,"ALL"),
(47, NOW(), NOW(), TRUE, 'MIDNIGHT_BLUE', 1,"ALL"),
(48, NOW(), NOW(), TRUE, 'DARK_OLIVE', 1,"ALL"),

-- Shades of Gray
(49, NOW(), NOW(), TRUE, 'LIGHT_GRAY', 1,"ALL"),
(50, NOW(), NOW(), TRUE, 'DARK_GRAY', 1,"ALL"),
(51, NOW(), NOW(), TRUE, 'SLATE_GRAY', 1,"ALL"),
(52, NOW(), NOW(), TRUE, 'SMOKE', 1,"ALL"),

-- Lower Clothing Sizes
(53, NOW(), NOW(), TRUE, '28', 2,"ALL"),
(54, NOW(), NOW(), TRUE, '30', 2,"ALL"),
(55, NOW(), NOW(), TRUE, '32', 2,"ALL"),
(56, NOW(), NOW(), TRUE, '34', 2,"ALL"),
(57, NOW(), NOW(), TRUE, '36', 2,"ALL"),
(58, NOW(), NOW(), TRUE, '38', 2,"ALL"),
(59, NOW(), NOW(), TRUE, '40', 2,"ALL"),
(60, NOW(), NOW(), TRUE, '42', 2,"ALL"),

-- Upper Clothing Sizes
(61, NOW(), NOW(), TRUE, 'XS', 2,"ALL"),
(62, NOW(), NOW(), TRUE, 'S', 2,"ALL"),
(63, NOW(), NOW(), TRUE, 'M', 2,"ALL"),
(64, NOW(), NOW(), TRUE, 'L', 2,"ALL"),
(65, NOW(), NOW(), TRUE, 'XL', 2,"ALL"),
(66, NOW(), NOW(), TRUE, 'XXL', 2,"ALL"),
(67, NOW(), NOW(), TRUE, 'XXXL', 2,"ALL"),
(68, NOW(), NOW(), TRUE, 'EU 36', 2,"ALL"),
(69, NOW(), NOW(), TRUE, 'EU 38', 2,"ALL"),
(70, NOW(), NOW(), TRUE, 'EU 40', 2,"ALL"),
(71, NOW(), NOW(), TRUE, 'EU 42', 2,"ALL"),
(72, NOW(), NOW(), TRUE, 'UK 8', 2,"ALL"),
(73, NOW(), NOW(), TRUE, 'UK 10', 2,"ALL"),
(74, NOW(), NOW(), TRUE, 'UK 12', 2,"ALL"),

-- Bed Sizes
(75, NOW(), NOW(), TRUE, 'QUEEN', 2,"ALL"),
(76, NOW(), NOW(), TRUE, 'KING', 2,"ALL"),
(77, NOW(), NOW(), TRUE, 'CALIFORNIA KING', 2,"ALL"),
(78, NOW(), NOW(), TRUE, 'TWIN', 2,"ALL"),
(79, NOW(), NOW(), TRUE, 'FULL', 2,"ALL"),

-- Watch Strap Sizes (in mm)
(80, NOW(), NOW(), TRUE, '18MM', 2,"ALL"),
(81, NOW(), NOW(), TRUE, '20MM', 2,"ALL"),
(82, NOW(), NOW(), TRUE, '22MM', 2,"ALL"),
(83, NOW(), NOW(), TRUE, '24MM', 2,"ALL"),

-- Shoe Sizes (US)
(84, NOW(), NOW(), TRUE, '6', 2,"ALL"),
(85, NOW(), NOW(), TRUE, '7', 2,"ALL"),
(86, NOW(), NOW(), TRUE, '8', 2,"ALL"),
(87, NOW(), NOW(), TRUE, '9', 2,"ALL"),
(88, NOW(), NOW(), TRUE, '10', 2,"ALL"),
(89, NOW(), NOW(), TRUE, '11', 2,"ALL"),
(90, NOW(), NOW(), TRUE, '12', 2,"ALL"),

-- Wallet Sizes (Standard)
(91, NOW(), NOW(), TRUE, 'EXTRA SMALL', 2,"ALL"),
(92, NOW(), NOW(), TRUE, 'SLIM', 2,"ALL"),
(93, NOW(), NOW(), TRUE, 'SMALL', 2,"ALL"),
(94, NOW(), NOW(), TRUE, 'LARGE', 2,"ALL"),

-- Glasses Frame Sizes
(95, NOW(), NOW(), TRUE, 'EXTRA LARGE', 2,"ALL"),
(96, NOW(), NOW(), TRUE, 'WIDE', 2,"ALL");
