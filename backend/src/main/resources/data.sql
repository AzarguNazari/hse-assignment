INSERT INTO categories (name, description, parent_id)
SELECT 'Electronics', 'Phones, computers, audio and cameras', NULL
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Electronics');

INSERT INTO categories (name, description, parent_id)
SELECT 'Computers', 'Laptops, desktops and accessories', (SELECT id FROM categories WHERE name = 'Electronics' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Computers');

INSERT INTO categories (name, description, parent_id)
SELECT 'Laptops', 'Portable computers for work and play', (SELECT id FROM categories WHERE name = 'Computers' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Laptops');

INSERT INTO categories (name, description, parent_id)
SELECT 'Desktops', 'Powerful machines for the desk', (SELECT id FROM categories WHERE name = 'Computers' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Desktops');

INSERT INTO categories (name, description, parent_id)
SELECT 'Phones', 'Smartphones and mobile accessories', (SELECT id FROM categories WHERE name = 'Electronics' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Phones');

INSERT INTO categories (name, description, parent_id)
SELECT 'Audio', 'Headphones, speakers and microphones', (SELECT id FROM categories WHERE name = 'Electronics' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Audio');

INSERT INTO categories (name, description, parent_id)
SELECT 'Cameras', 'Mirrorless cameras, lenses and drones', (SELECT id FROM categories WHERE name = 'Electronics' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Cameras');

INSERT INTO categories (name, description, parent_id)
SELECT 'Home & Kitchen', 'Everything for a comfortable home', NULL
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Home & Kitchen');

INSERT INTO categories (name, description, parent_id)
SELECT 'Kitchen', 'Cookware and small appliances', (SELECT id FROM categories WHERE name = 'Home & Kitchen' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Kitchen');

INSERT INTO categories (name, description, parent_id)
SELECT 'Furniture', 'Tables, chairs and storage', (SELECT id FROM categories WHERE name = 'Home & Kitchen' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Furniture');

INSERT INTO categories (name, description, parent_id)
SELECT 'Sports & Outdoors', 'Training, hiking and camping gear', NULL
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Sports & Outdoors');

INSERT INTO categories (name, description, parent_id)
SELECT 'Fitness', 'Wearables and training equipment', (SELECT id FROM categories WHERE name = 'Sports & Outdoors' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Fitness');

INSERT INTO categories (name, description, parent_id)
SELECT 'Camping', 'Tents, backpacks and trail essentials', (SELECT id FROM categories WHERE name = 'Sports & Outdoors' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM categories WHERE name = 'Camping');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'Atlas Pro 14 Laptop',
       'A lightweight 14-inch laptop with a 3K display, 32 GB of memory and all-day battery life. Built for developers and creative professionals.',
       2499.00, 18, 'LAP-ATLAS-14', NULL,
       (SELECT id FROM categories WHERE name = 'Laptops' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'LAP-ATLAS-14');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'Atlas Studio Desktop',
       'Compact workstation with a 16-core processor, 64 GB of memory and a 2 TB NVMe drive.',
       3199.00, 7, 'DSK-ATLAS-01', NULL,
       (SELECT id FROM categories WHERE name = 'Desktops' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'DSK-ATLAS-01');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'Aero Mechanical Keyboard',
       'Low-profile mechanical keyboard with hot-swappable switches and USB-C connectivity.',
       149.00, 64, 'ACC-KEY-01', NULL,
       (SELECT id FROM categories WHERE name = 'Computers' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'ACC-KEY-01');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'Nova X Smartphone',
       '6.7-inch OLED smartphone with a triple camera system, 5G and 256 GB of storage.',
       899.00, 42, 'PHN-NOVA-X', NULL,
       (SELECT id FROM categories WHERE name = 'Phones' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'PHN-NOVA-X');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'EchoBuds Wireless Earbuds',
       'Active noise cancelling earbuds with spatial audio and 30 hours of total playback.',
       199.00, 120, 'AUD-ECHO-01', NULL,
       (SELECT id FROM categories WHERE name = 'Audio' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'AUD-ECHO-01');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'Studio Headphones',
       'Over-ear reference headphones with a detachable cable and replaceable ear pads.',
       279.00, 35, 'AUD-STUDIO-02', NULL,
       (SELECT id FROM categories WHERE name = 'Audio' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'AUD-STUDIO-02');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'Lumen Mirrorless Camera',
       '24 MP full-frame mirrorless camera with 4K video, in-body stabilisation and dual card slots.',
       1899.00, 11, 'CAM-LUMEN-01', NULL,
       (SELECT id FROM categories WHERE name = 'Cameras' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'CAM-LUMEN-01');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'Terra Ceramic Cookware Set',
       'Eight-piece non-stick ceramic cookware set that is oven safe and induction compatible.',
       249.00, 22, 'KIT-TERRA-08', NULL,
       (SELECT id FROM categories WHERE name = 'Kitchen' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'KIT-TERRA-08');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'Brew Precision Coffee Maker',
       'Pour-over style coffee maker with temperature control and a built-in precision scale.',
       179.00, 30, 'KIT-BREW-01', NULL,
       (SELECT id FROM categories WHERE name = 'Kitchen' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'KIT-BREW-01');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'Haven Oak Desk',
       'Solid oak standing desk with a quiet dual-motor frame and cable management tray.',
       799.00, 9, 'FUR-HAVEN-01', NULL,
       (SELECT id FROM categories WHERE name = 'Furniture' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'FUR-HAVEN-01');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'Pulse Fitness Watch',
       'GPS fitness watch with heart-rate tracking, sleep insights and a 12-day battery.',
       269.00, 48, 'SPT-PULSE-02', NULL,
       (SELECT id FROM categories WHERE name = 'Fitness' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'SPT-PULSE-02');

INSERT INTO products (name, description, price, stock, sku, image_url, category_id, created_at, updated_at)
SELECT 'Summit 40L Backpack',
       'Weatherproof 40-litre hiking backpack with a ventilated back panel and hydration sleeve.',
       159.00, 26, 'OUT-SUMMIT-40', NULL,
       (SELECT id FROM categories WHERE name = 'Camping' LIMIT 1),
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM products WHERE sku = 'OUT-SUMMIT-40');
