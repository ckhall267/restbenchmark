-- Data initialization script for performance benchmark
-- Categories: 2000 rows (CAT0001..CAT2000)
-- Items: 100000 rows, ~50 items per category

-- Insert Categories
INSERT INTO category (code, name, updated_at)
SELECT 
    'CAT' || LPAD(CAST(series AS VARCHAR), 4, '0') AS code,
    'Category ' || LPAD(CAST(series AS VARCHAR), 4, '0') AS name,
    NOW() AS updated_at
FROM generate_series(1, 2000) AS series;

-- Insert Items (100000 items, ~50 per category)
-- Distribute items across categories
INSERT INTO item (sku, name, price, stock, category_id, updated_at)
SELECT 
    'SKU-' || LPAD(CAST(series AS VARCHAR), 8, '0') AS sku,
    'Item ' || LPAD(CAST(series AS VARCHAR), 8, '0') AS name,
    (RANDOM() * 1000 + 10)::NUMERIC(10,2) AS price,
    FLOOR(RANDOM() * 1000)::INT AS stock,
    (FLOOR((series - 1) / 50) % 2000 + 1) AS category_id,
    NOW() AS updated_at
FROM generate_series(1, 100000) AS series;

