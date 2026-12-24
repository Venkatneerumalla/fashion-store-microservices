INSERT INTO inventory_db.stock (product_id, available_quantity, last_updated)
SELECT id, units_in_stock, NOW() FROM product_db.product;
