-- Migracija sigurnosti: dodaje kolone za prijavu u tabelu kupac.
-- Pokrenuti nakon schema.sql, a prije seed.sql.
ALTER TABLE kupac
    ADD COLUMN lozinka VARCHAR(100) NULL,
    ADD COLUMN uloga   VARCHAR(20)  NOT NULL DEFAULT 'KUPAC';