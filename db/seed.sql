SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

USE shop_db;
TRUNCATE TABLE stavka_narudzbe;
TRUNCATE TABLE narudzba;
TRUNCATE TABLE profil;
TRUNCATE TABLE kupac;
TRUNCATE TABLE proizvod_kategorija;
TRUNCATE TABLE proizvod;
TRUNCATE TABLE kategorija;

SET FOREIGN_KEY_CHECKS = 1;

-- Categories
INSERT INTO kategorija (id, naziv) VALUES
                                       (1, 'TV, audio i gaming'),
                                       (2, 'Računari i oprema'),
                                       (3, 'Mali kućanski aparati'),
                                       (4, 'Telefoni i tableti'),
                                       (5, 'Smart home, grijanje i hlađenje'),
                                       (6, 'Bijela tehnika');

-- Products (prices in BAM)
INSERT INTO proizvod (id, naziv, opis, cijena, na_stanju) VALUES
                                                              (1,  'Lenovo IdeaPad 5 Laptop', 'Laptop with a 15.6" display, 16 GB RAM and a 512 GB SSD.', 1499.00, 8),
                                                              (2,  'Logitech M185 Wireless Mouse', 'Compact wireless mouse with a USB receiver.', 39.90, 50),
                                                              (3,  'Mechanical Keyboard', 'Keyboard with mechanical switches and a US layout.', 129.00, 20),
                                                              (4,  'Dell 27" Monitor', '27-inch IPS monitor, 2560x1440 resolution.', 449.00, 12),
                                                              (5,  'Samsung Galaxy A55 Smartphone', 'Phone with 128 GB storage and a triple camera.', 799.00, 15),
                                                              (6,  'Espresso Machine', 'Espresso machine with 15 bar pressure and a milk frother.', 349.00, 10),
                                                              (7,  'Bosch Vacuum Cleaner', 'Bagless vacuum cleaner, 700 W.', 259.00, 7),
                                                              (8,  'Električno kuhalo za vodu', 'Kuhalo od 1,7 l s automatskim isključivanjem.', 35.00, 40),
                                                              (9,  'USB-C punjač 25 W', 'Brzi punjač za telefone i tablete.', 25.00, 30),
                                                              (10, 'Powerbank 10000 mAh', 'Prenosiva baterija s dva USB izlaza.', 27.50, 25),
                                                              (11, 'Bluetooth zvučnik', 'Prenosivi zvučnik, do 10 sati reprodukcije.', 45.00, 35),
                                                              (12, 'Gorenje frižider', 'Kombinovani frižider sa zamrzivačem.', 899.00, 5),
                                                              (13, 'Pametna LED sijalica', 'Wi-Fi sijalica, upravljanje preko telefona.', 28.00, 60),
                                                              (14, 'Pametna utičnica', 'Wi-Fi utičnica s tajmerom.', 12.50, 100);

INSERT INTO proizvod_kategorija (proizvod_id, kategorija_id) VALUES
                                                                 (1, 2),
                                                                 (2, 2),
                                                                 (3, 2),
                                                                 (4, 2),
                                                                 (5, 4),
                                                                 (6, 3),
                                                                 (7, 3),
                                                                 (8, 3),
                                                                 (9, 4),
                                                                 (10, 4),
                                                                 (11, 1),
                                                                 (12, 6),
                                                                 (13, 5),
                                                                 (14, 5);
-- Slike proizvoda: Amazon Berkeley Objects (c) Amazon.com, licenca CC BY 4.0
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/e4/e4040789.jpg' WHERE id = 1;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/19/192919bd.jpg' WHERE id = 2;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/dd/dd5960fa.jpg' WHERE id = 3;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/96/96f7dd61.jpg' WHERE id = 4;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/92/92b9fc0d.jpg' WHERE id = 5;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/d5/d591852d.jpg' WHERE id = 6;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/5c/5cffa7f5.jpg' WHERE id = 7;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/b2/b23ed696.jpg' WHERE id = 8;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/70/708ddf40.jpg' WHERE id = 9;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/aa/aa7cc2a8.jpg' WHERE id = 10;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/b4/b4ff14f2.jpg' WHERE id = 11;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/5e/5edf3a45.jpg' WHERE id = 12;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/50/50d1f9d4.jpg' WHERE id = 13;
UPDATE proizvod SET slika_url = 'https://amazon-berkeley-objects.s3.amazonaws.com/images/original/d3/d3737f6d.jpg' WHERE id = 14;
-- Customers
INSERT INTO kupac (id, ime, email, ulica, grad, postanski_broj, kreirano) VALUES
                                                                              (1, 'Amra Hodzic',      'amra.hodzic@example.com',      '12 Zmaja od Bosne St', 'Sarajevo',   '71000', '2026-06-10 09:15:00'),
                                                                              (2, 'Emir Begovic',     'emir.begovic@example.com',     '45 Marsala Tita St',   'Mostar',     '88000', '2026-06-22 14:30:00'),
                                                                              (3, 'Lejla Mujic',      'lejla.mujic@example.com',      '8 Turalibegova St',    'Tuzla',      '75000', '2026-07-03 11:00:00'),
                                                                              (4, 'Adnan Kovacevic',  'adnan.kovacevic@example.com',  '20 Masarykova St',     'Zenica',     '72000', '2026-07-18 16:45:00'),
                                                                              (5, 'Selma Hadzic',     'selma.hadzic@example.com',     '15 Kralja Petra I St', 'Banja Luka', '78000', '2026-08-01 10:20:00'),
                                                                              (6, 'Haris Delic',      'haris.delic@example.com',      '3 Bosanska St',        'Bihac',      '77000', '2026-09-12 18:05:00');

-- Profiles (customer 6 has no profile yet)
INSERT INTO profil (id, kupac_id, telefon, rodjen) VALUES
                                                       (1, 1, '+387 61 123 456', '1995-03-14'),
                                                       (2, 2, '+387 62 234 567', '1988-11-02'),
                                                       (3, 3, '+387 61 345 678', '2000-07-21'),
                                                       (4, 4, '+387 63 456 789', '1992-01-30'),
                                                       (5, 5, '+387 65 567 890', '1997-09-09');

-- Orders (ukupno = sum of order items)
-- Status values stay in Bosnian to match the application default ('NOVA' in Narudzba.java)
INSERT INTO narudzba (id, kupac_id, status, ukupno, kreirano) VALUES
                                                                  (1, 1, 'ISPORUCENA', 1538.90, '2026-09-02 10:12:00'),
                                                                  (2, 2, 'POSLANA',      77.50, '2026-09-15 13:40:00'),
                                                                  (3, 3, 'NOVA',        399.00, '2026-10-20 08:55:00'),
                                                                  (4, 1, 'U_OBRADI',    119.00, '2026-10-18 19:30:00'),
                                                                  (5, 4, 'ISPORUCENA',  989.00, '2026-08-25 12:00:00'),
                                                                  (6, 5, 'OTKAZANA',    799.00, '2026-10-05 15:25:00'),
                                                                  (7, 6, 'NOVA',        578.00, '2026-10-22 21:10:00'),
                                                                  -- Dodatne narudžbe: isti proizvodi u više narudžbi, da preporuke imaju podatke
                                                                  (8, 2, 'ISPORUCENA', 1538.90, '2026-10-25 10:00:00'),
                                                                  (9, 3, 'POSLANA',      74.90, '2026-10-26 11:00:00'),
                                                                  (10, 4, 'ISPORUCENA', 1527.00, '2026-10-27 12:00:00'),
                                                                  (11, 6, 'NOVA',         64.90, '2026-10-28 13:00:00');

-- Order items (cijena = product price at the time of purchase)
INSERT INTO stavka_narudzbe (id, narudzba_id, proizvod_id, kolicina, cijena) VALUES
                                                                                 (1,  1, 1,  1, 1499.00),
                                                                                 (2,  1, 2,  1,   39.90),
                                                                                 (3,  2, 9,  2,   25.00),
                                                                                 (4,  2, 10, 1,   27.50),
                                                                                 (5,  3, 6,  1,  349.00),
                                                                                 (6,  3, 14, 4,   12.50),
                                                                                 (7,  4, 13, 3,   28.00),
                                                                                 (8,  4, 8,  1,   35.00),
                                                                                 (9,  5, 12, 1,  899.00),
                                                                                 (10, 5, 11, 2,   45.00),
                                                                                 (11, 6, 5,  1,  799.00),
                                                                                 (12, 7, 3,  1,  129.00),
                                                                                 (13, 7, 4,  1,  449.00),
                                                                                 (14, 8,  1, 1, 1499.00),
                                                                                 (15, 8,  2, 1,   39.90),
                                                                                 (16, 9,  2, 1,   39.90),
                                                                                 (17, 9,  8, 1,   35.00),
                                                                                 (18, 10, 1, 1, 1499.00),
                                                                                 (19, 10, 13, 1,  28.00),
                                                                                 (20, 11, 9, 1,   25.00),
                                                                                 (21, 11, 2, 1,   39.90);

-- Demo nalozi (BCrypt hash): svi kupci imaju lozinku lozinka123, a admin@epshop.ba lozinku admin1234
UPDATE kupac SET lozinka = '$2a$10$r8Cu0GbSPlsoNnlxRncGj.KcZ6O9xbo6wJh/1QGbBXDXC72hKusVC';
INSERT INTO kupac (id, ime, email, lozinka, uloga, kreirano) VALUES
    (7, 'Administrator', 'admin@epshop.ba', '$2a$10$P9s8L2NbTMbsxQYNmMyzKe/PUNCTmXP9Y7tST4QRCFSsRIDg4Hl4K', 'ADMIN', '2026-06-01 08:00:00');
