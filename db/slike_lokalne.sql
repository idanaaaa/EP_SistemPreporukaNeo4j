-- Slike iz src/main/resources/static/slike/ (pokrenuti nakon seed.sql)
USE shop_db;
UPDATE proizvod SET slika_url = CONCAT('/slike/', id, '.jpg') WHERE id BETWEEN 1 AND 14;
