INSERT INTO country (id,code,name) VALUES (1,'IN','India'),(2,'US','United States');
INSERT INTO state (name,country_id) VALUES ('Telangana',1),('Karnataka',1),('Maharashtra',1),('California',2),('Texas',2);
INSERT INTO product_category (id,category_name) VALUES (1,'Books'),(2,'Laptops'),(3,'Mobiles'),(4,'Men Fashion'),(5,'Women Fashion');

INSERT INTO product (category_id,sku,name,description,unit_price,image_url,active,units_in_stock,date_created,last_updated)
WITH RECURSIVE n(i) AS (SELECT 0 UNION ALL SELECT i+1 FROM n WHERE i<9),
c(id,label,folder,base,ext,price) AS (
  SELECT 1,'Book','books/book-',1000,'.jpg',499
  UNION ALL SELECT 2,'Laptop','laptops/laptop-',1000,'.jpeg',45999
  UNION ALL SELECT 3,'Mobile','mobiles/mobile-',1000,'.jpeg',14999
  UNION ALL SELECT 4,'Men Outfit','men fashion/men-',1,'.jpeg',1299
  UNION ALL SELECT 5,'Women Outfit','women fashion/women-',1,'.jpeg',1499
)
SELECT id, CONCAT('SKU-',id,'-',i), CONCAT(label,' ',i+1), 'Sample product', price+i*100,
       CONCAT('assets/images/products/',folder,base+i,ext), 1, 100, NOW(), NOW()
FROM c CROSS JOIN n;