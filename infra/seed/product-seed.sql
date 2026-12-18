INSERT INTO product_db.product_category (id, category_name)
SELECT id, category_name FROM `ecommerce-db`.product_category;

INSERT INTO product_db.product
  (id, category_id, sku, name, description, unit_price, image_url, active, units_in_stock, date_created, last_updated)
SELECT id, category_id, sku, name, description, unit_price, image_url, active, units_in_stock, date_created, last_updated
FROM `ecommerce-db`.product;
