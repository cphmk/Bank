-- Kagerupsømagle Andelskasse – DDL + Seed Data
-- Kører automatisk ved første docker-compose up

SET NAMES utf8mb4;
USE bankapp;

-- ══════════════════════════════════════
-- DDL
-- ══════════════════════════════════════

CREATE TABLE IF NOT EXISTS users (
    id       BIGINT AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role     ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER'
);

CREATE TABLE IF NOT EXISTS accounts (
    id      BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    balance DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE IF NOT EXISTS transactions (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    account_id  BIGINT NOT NULL,
    type        ENUM('DEPOSIT','WITHDRAWAL','TRANSFER') NOT NULL,
    amount      DECIMAL(10,2) NOT NULL,
    description VARCHAR(100) DEFAULT NULL,
    created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (account_id) REFERENCES accounts(id)
);

-- ══════════════════════════════════════
-- Seed brugere
-- Passwords er BCrypt-hashede med random salt (cost factor 10)
--
-- admin@ka.dk  / admin123
-- hans@ka.dk   / hans123
-- mette@ka.dk  / mette123
-- lars@ka.dk   / lars123
-- sofia@ka.dk  / sofia123
-- ══════════════════════════════════════

INSERT INTO users (name, email, password, role) VALUES
('Admin Hansen',   'admin@ka.dk', '$2y$10$YL1G0QyFq/VsNcChw5h4BO02.zhR60mYgb8/kR5AhFP9YCPIGcYJi', 'ADMIN'),
('Hans Jensen',    'hans@ka.dk',  '$2y$10$IThUvULgHq6DdN6JwILaEuoEeRqSHtJ1dRsKJhseESNj8zDRRgpf6', 'USER'),
('Mette Nielsen',  'mette@ka.dk', '$2y$10$ycR.5mkdrdY4iB51JOuKn.NiCPH5SmhvqXyD4u6AlT7r79EUZBtse', 'USER'),
('Lars Pedersen',  'lars@ka.dk',  '$2y$10$Tbq1kXo4hFYY1Ar2xg1RdORf3oobTAU0HaMtJ47J1exzm3HKd12nS', 'USER'),
('Sofia Andersen', 'sofia@ka.dk', '$2y$10$ETSoR6Dlcp3ehl0DfdmWIO/lJ8MxrAkAo9e0/.xDPevgyRH0WlcGm', 'USER');

-- ══════════════════════════════════════
-- Seed konti (KUN for USER – admin har ingen konto)
-- ══════════════════════════════════════

INSERT INTO accounts (user_id, balance) VALUES
(2, 24580.50),   -- Hans Jensen      (account_id = 1)
(3, 112000.00),  -- Mette Nielsen    (account_id = 2)
(4, 3200.00),    -- Lars Pedersen    (account_id = 3)
(5, 850.00);     -- Sofia Andersen   (account_id = 4)

-- ══════════════════════════════════════
-- Seed transaktioner – realistiske bevægelser
--
-- Saldoer der skal stemme:
--   Hans  (konto 1):  24.580,50 kr
--   Mette (konto 2): 112.000,00 kr
--   Lars  (konto 3):   3.200,00 kr
--   Sofia (konto 4):     850,00 kr
-- ══════════════════════════════════════

-- ────────────────────────────────────
-- Hans Jensen (account_id = 1)
-- Fuldtidsansat, åbnede konto jan. med opsparing, løn fra marts
-- ────────────────────────────────────
INSERT INTO transactions (account_id, type, amount, description, created_at) VALUES
-- Januar 2026
(1, 'DEPOSIT',     5000.00, 'Overførsel fra gammel bank',  '2026-01-02 09:30:00'),
(1, 'WITHDRAWAL',  7200.00, 'Husleje januar',              '2026-01-02 10:00:00'),
(1, 'WITHDRAWAL',  1450.00, 'El/varme/vand',               '2026-01-05 09:00:00'),
(1, 'WITHDRAWAL',   449.00, 'Internet og telefon',         '2026-01-05 09:10:00'),
(1, 'WITHDRAWAL',    79.00, 'Spotify',                     '2026-01-05 09:15:00'),
(1, 'WITHDRAWAL',   299.00, 'Fitness World',               '2026-01-06 07:45:00'),
(1, 'WITHDRAWAL',   395.00, 'Netto ugekøb',                '2026-01-08 17:30:00'),
(1, 'WITHDRAWAL',    45.00, 'Cafe Vivaldi',                '2026-01-10 12:15:00'),
(1, 'WITHDRAWAL',  1299.00, 'Ny vinterjakke',              '2026-01-15 14:00:00'),
(1, 'WITHDRAWAL',   480.00, 'Nytårsmiddag ude',            '2026-01-17 21:00:00'),
(1, 'WITHDRAWAL',   500.00, 'Gave til nevø',               '2026-01-22 11:30:00'),
-- Februar 2026
(1, 'DEPOSIT',     3000.00, 'Overførsel fra opsparing',    '2026-02-01 08:00:00'),
(1, 'WITHDRAWAL',  7200.00, 'Husleje februar',             '2026-02-01 10:00:00'),
(1, 'WITHDRAWAL',  1380.00, 'El/varme/vand',               '2026-02-03 09:00:00'),
(1, 'WITHDRAWAL',   449.00, 'Internet og telefon',         '2026-02-03 09:10:00'),
(1, 'WITHDRAWAL',    79.00, 'Spotify',                     '2026-02-05 08:01:00'),
(1, 'WITHDRAWAL',   299.00, 'Fitness World',               '2026-02-05 08:15:00'),
(1, 'WITHDRAWAL',   410.00, 'Netto ugekøb',                '2026-02-07 17:40:00'),
(1, 'WITHDRAWAL',   235.00, 'Restaurant Madklubben',       '2026-02-09 19:30:00'),
(1, 'TRANSFER',    1500.00, 'Overførsel til Mette',        '2026-02-14 10:00:00'),
(1, 'WITHDRAWAL',   899.00, 'Tøjkøb H&M',                 '2026-02-16 14:20:00'),
(1, 'WITHDRAWAL',  1200.00, 'Tandlæge',                    '2026-02-18 10:30:00'),
(1, 'WITHDRAWAL',   289.00, 'Bogkøb Saxo',                 '2026-02-22 13:00:00'),
(1, 'WITHDRAWAL',   450.00, 'Bilreparation',               '2026-02-25 15:30:00'),
-- Marts 2026
(1, 'DEPOSIT',    28500.00, 'Løn marts',                   '2026-03-01 00:15:00'),
(1, 'WITHDRAWAL',  7200.00, 'Husleje marts',               '2026-03-01 10:00:00'),
(1, 'WITHDRAWAL',  1450.00, 'El/varme/vand',               '2026-03-02 09:00:00'),
(1, 'WITHDRAWAL',   399.00, 'Internet og telefon',         '2026-03-02 09:10:00'),
(1, 'WITHDRAWAL',    79.00, 'Spotify',                     '2026-03-05 08:01:00'),
(1, 'WITHDRAWAL',   299.00, 'Fitness World',               '2026-03-05 08:15:00'),
(1, 'WITHDRAWAL',   409.00, 'Føtex ugekøb',                '2026-03-07 17:30:00'),
(1, 'WITHDRAWAL',    55.00, 'Baresso kaffe',               '2026-03-10 12:15:00'),
(1, 'TRANSFER',    2000.00, 'Overførsel til Mette',        '2026-03-12 14:30:00'),
(1, 'WITHDRAWAL',   320.00, 'Madklub med venner',          '2026-03-13 19:00:00'),
(1, 'WITHDRAWAL',   425.00, 'Netto ugekøb',                '2026-03-14 17:00:00'),
(1, 'WITHDRAWAL',   289.00, 'Restaurant Hos Naboen',       '2026-03-15 19:10:00'),
(1, 'WITHDRAWAL',   178.00, 'Frisør',                      '2026-03-18 12:00:00'),
(1, 'WITHDRAWAL',   389.00, 'Rema 1000 ugekøb',            '2026-03-21 17:45:00'),
(1, 'WITHDRAWAL',   199.00, 'Biograf + snacks',            '2026-03-22 20:00:00'),
(1, 'WITHDRAWAL',   450.00, 'Benzin Q8',                   '2026-03-25 14:00:00'),
(1, 'WITHDRAWAL',  2800.00, 'Weekend i Aarhus',            '2026-03-27 09:00:00'),
(1, 'WITHDRAWAL',    99.00, 'Cafe Kaffebar',               '2026-03-28 15:30:00'),
(1, 'WITHDRAWAL',   120.00, 'Parkering City',              '2026-03-30 11:00:00'),
(1, 'WITHDRAWAL',   499.00, 'A-kasse',                     '2026-03-31 16:00:00'),
-- April 2026
(1, 'DEPOSIT',    28500.00, 'Løn april',                   '2026-04-01 00:15:00'),
(1, 'WITHDRAWAL',  7200.00, 'Husleje april',               '2026-04-01 10:00:00'),
(1, 'WITHDRAWAL',  1380.00, 'El/varme/vand',               '2026-04-02 09:00:00'),
(1, 'WITHDRAWAL',   449.00, 'Internet og telefon',         '2026-04-02 09:10:00'),
(1, 'WITHDRAWAL',    79.00, 'Spotify',                     '2026-04-05 08:01:00'),
(1, 'WITHDRAWAL',   299.00, 'Fitness World',               '2026-04-05 08:15:00'),
(1, 'WITHDRAWAL',    65.00, 'Baresso kaffe',               '2026-04-06 10:30:00'),
(1, 'WITHDRAWAL',   423.00, 'Netto ugekøb',                '2026-04-07 17:35:00'),
(1, 'WITHDRAWAL',  1299.00, 'Indboforsikring kvartal',     '2026-04-08 11:20:00'),
(1, 'WITHDRAWAL',   249.00, 'Ny telefon-cover',            '2026-04-10 14:00:00'),
(1, 'WITHDRAWAL',   199.00, 'Biograf + snacks',            '2026-04-12 20:00:00'),
(1, 'WITHDRAWAL',   187.50, 'Frisør',                      '2026-04-14 13:00:00'),
(1, 'WITHDRAWAL',   281.00, 'Føtex ugekøb',                '2026-04-14 17:00:00'),
(1, 'WITHDRAWAL',   312.00, 'Restaurant Italian',          '2026-04-15 19:00:00'),
(1, 'WITHDRAWAL',   280.00, 'Madklub med venner',          '2026-04-16 19:30:00'),
(1, 'WITHDRAWAL',   620.00, 'Tøjkøb Magasin',             '2026-04-18 16:50:00'),
(1, 'WITHDRAWAL',   189.00, 'Apotek',                      '2026-04-20 10:30:00'),
(1, 'WITHDRAWAL',   398.00, 'Rema 1000 ugekøb',            '2026-04-21 17:00:00'),
(1, 'WITHDRAWAL',   569.00, 'Fødselsdagsgave',             '2026-04-22 11:00:00'),
(1, 'TRANSFER',     500.00, 'Overførsel til Sofia',        '2026-04-24 09:00:00'),
(1, 'WITHDRAWAL',   480.00, 'Benzin Q8',                   '2026-04-25 14:30:00'),
(1, 'WITHDRAWAL',   150.00, 'Cafe Vivaldi',                '2026-04-27 12:00:00'),
(1, 'WITHDRAWAL',   650.00, 'Nye løbesko',                 '2026-04-28 15:00:00'),
-- Maj 2026
(1, 'DEPOSIT',    28500.00, 'Løn maj',                     '2026-05-01 00:15:00'),
(1, 'WITHDRAWAL',  7200.00, 'Husleje maj',                 '2026-05-01 10:00:00'),
(1, 'WITHDRAWAL',   449.00, 'Internet og telefon',         '2026-05-01 10:05:00'),
(1, 'WITHDRAWAL',    79.00, 'Spotify',                     '2026-05-01 10:10:00'),
(1, 'WITHDRAWAL',   688.00, 'Forsikring bil',              '2026-05-01 10:15:00');

-- ────────────────────────────────────
-- Mette Nielsen (account_id = 2)
-- Opsparingskonto, store indskud, få hævninger
-- ────────────────────────────────────
INSERT INTO transactions (account_id, type, amount, description, created_at) VALUES
-- Januar 2026
(2, 'DEPOSIT',   100000.00, 'Arv og opsparing',            '2026-01-02 10:00:00'),
(2, 'WITHDRAWAL',  2300.00, 'Indboforsikring helår',       '2026-01-10 14:00:00'),
(2, 'WITHDRAWAL',   890.00, 'Tandlæge kontrol',            '2026-01-18 11:30:00'),
(2, 'WITHDRAWAL',   350.00, 'Matas og apotek',             '2026-01-22 17:00:00'),
(2, 'WITHDRAWAL',    85.00, 'Emmerys bageri',              '2026-01-25 12:30:00'),
-- Februar 2026
(2, 'DEPOSIT',     5000.00, 'Månedlig opsparing',          '2026-02-01 08:00:00'),
(2, 'WITHDRAWAL',  1200.00, 'El og varme kvartal',         '2026-02-05 09:00:00'),
(2, 'WITHDRAWAL',   380.00, 'Irma dagligvarer',            '2026-02-12 16:30:00'),
(2, 'DEPOSIT',     1500.00, 'Overførsel fra Hans',         '2026-02-14 10:00:00'),
(2, 'WITHDRAWAL',   149.00, 'Bog fra Arnold Busck',        '2026-02-18 10:00:00'),
(2, 'WITHDRAWAL',    75.00, 'Cafe Norden',                 '2026-02-24 14:00:00'),
(2, 'WITHDRAWAL',   299.00, 'Netflix + HBO Max',           '2026-02-26 16:45:00'),
-- Marts 2026
(2, 'DEPOSIT',     5000.00, 'Månedlig opsparing',          '2026-03-01 08:00:00'),
(2, 'WITHDRAWAL',  1450.00, 'El og varme kvartal',         '2026-03-08 12:30:00'),
(2, 'DEPOSIT',     2000.00, 'Overførsel fra Hans',         '2026-03-12 14:30:00'),
(2, 'WITHDRAWAL',   375.00, 'Irma dagligvarer',            '2026-03-15 17:00:00'),
(2, 'WITHDRAWAL',   199.00, 'Zalando tøjkøb',             '2026-03-20 14:15:00'),
(2, 'WITHDRAWAL',    89.00, 'Lagkagehuset',                '2026-03-26 10:45:00'),
(2, 'WITHDRAWAL',   350.00, 'Restaurant Höst',             '2026-03-28 19:00:00'),
-- April 2026
(2, 'DEPOSIT',     5000.00, 'Månedlig opsparing',          '2026-04-01 08:00:00'),
(2, 'WITHDRAWAL',   550.00, 'Tandlæge kontrol',            '2026-04-05 09:45:00'),
(2, 'WITHDRAWAL',   420.00, 'SuperBrugsen dagligvarer',    '2026-04-10 16:30:00'),
(2, 'WITHDRAWAL',   149.00, 'Saxo boghandel',              '2026-04-15 12:00:00'),
(2, 'WITHDRAWAL',   799.00, 'Magasin forårskøb',           '2026-04-22 14:00:00'),
(2, 'WITHDRAWAL',   249.00, 'Blomster og gave',            '2026-04-28 11:30:00'),
-- Maj 2026
(2, 'DEPOSIT',     5000.00, 'Månedlig opsparing',          '2026-05-01 08:00:00'),
(2, 'WITHDRAWAL',   795.00, 'SAS flybillet Kreta',         '2026-05-01 10:30:00'),
(2, 'WITHDRAWAL',   347.00, 'Rejseforsikring Gouda',       '2026-05-01 11:15:00');

-- ────────────────────────────────────
-- Lars Pedersen (account_id = 3)
-- Studerende, SU-indkomst, typisk studieliv
-- ────────────────────────────────────
INSERT INTO transactions (account_id, type, amount, description, created_at) VALUES
-- Januar 2026
(3, 'DEPOSIT',     6397.00, 'SU januar',                   '2026-01-01 00:30:00'),
(3, 'WITHDRAWAL',  3800.00, 'Kollegieværelse',             '2026-01-01 10:00:00'),
(3, 'WITHDRAWAL',   249.00, 'Akademisk Boghandel',         '2026-01-05 14:00:00'),
(3, 'WITHDRAWAL',    78.00, 'Cafe Analog DTU',             '2026-01-08 11:30:00'),
(3, 'WITHDRAWAL',   129.00, 'Biograf CinemaxX',            '2026-01-12 19:00:00'),
(3, 'WITHDRAWAL',    45.00, 'Café Paludan',                '2026-01-15 10:20:00'),
(3, 'WITHDRAWAL',   350.00, 'H&M tøjkøb',                 '2026-01-18 16:30:00'),
(3, 'WITHDRAWAL',    69.00, 'Espresso House',              '2026-01-20 13:00:00'),
(3, 'WITHDRAWAL',   199.00, 'Mobil-abonnement',            '2026-01-22 08:00:00'),
(3, 'WITHDRAWAL',   149.00, 'Fitness World',               '2026-01-23 08:10:00'),
(3, 'WITHDRAWAL',   380.00, 'Nytårsfest indkøb',           '2026-01-24 21:00:00'),
(3, 'WITHDRAWAL',    89.00, 'Just Eat takeaway',           '2026-01-27 18:30:00'),
(3, 'DEPOSIT',      800.00, 'Fødselsdagspenge',            '2026-01-28 17:00:00'),
-- Februar 2026
(3, 'DEPOSIT',     6397.00, 'SU februar',                  '2026-02-01 00:30:00'),
(3, 'WITHDRAWAL',  3800.00, 'Kollegieværelse',             '2026-02-01 10:00:00'),
(3, 'WITHDRAWAL',   389.00, 'Pensum bog statistik',        '2026-02-04 12:15:00'),
(3, 'WITHDRAWAL',    55.00, 'Cafe Analog DTU',             '2026-02-07 14:30:00'),
(3, 'WITHDRAWAL',   199.00, 'Biograf CinemaxX',            '2026-02-10 20:00:00'),
(3, 'WITHDRAWAL',   149.00, 'Fitness World',               '2026-02-11 08:10:00'),
(3, 'WITHDRAWAL',    85.00, 'Valentinschokolade',          '2026-02-14 18:00:00'),
(3, 'WITHDRAWAL',   250.00, 'Valentinsgave',               '2026-02-16 15:00:00'),
(3, 'WITHDRAWAL',   120.00, 'Madklub kollegiet',           '2026-02-18 11:45:00'),
(3, 'TRANSFER',     300.00, 'Overførsel til ven',          '2026-02-22 09:00:00'),
(3, 'WITHDRAWAL',    75.00, 'Wolt takeaway',               '2026-02-24 12:30:00'),
(3, 'WITHDRAWAL',    42.00, 'Espresso House',              '2026-02-26 15:00:00'),
(3, 'WITHDRAWAL',   199.00, 'Mobil-abonnement',            '2026-02-27 08:00:00'),
(3, 'WITHDRAWAL',   250.00, 'Fritidsjob udstyr',           '2026-02-28 14:00:00'),
-- Marts 2026
(3, 'DEPOSIT',     6397.00, 'SU marts',                    '2026-03-01 00:30:00'),
(3, 'WITHDRAWAL',  3800.00, 'Kollegieværelse',             '2026-03-01 10:00:00'),
(3, 'WITHDRAWAL',   450.00, 'Pensum bog økonomi',          '2026-03-04 13:20:00'),
(3, 'WITHDRAWAL',    89.00, 'Just Eat takeaway',           '2026-03-07 15:00:00'),
(3, 'WITHDRAWAL',   199.00, 'Mobil-abonnement',            '2026-03-10 08:00:00'),
(3, 'WITHDRAWAL',   149.00, 'Fitness World',               '2026-03-10 08:10:00'),
(3, 'WITHDRAWAL',   199.00, 'Biograf + popcorn',           '2026-03-12 20:00:00'),
(3, 'WITHDRAWAL',    35.00, '7-Eleven snacks',             '2026-03-16 10:30:00'),
(3, 'WITHDRAWAL',   275.00, 'Uniqlo tøjkøb',              '2026-03-18 17:00:00'),
(3, 'WITHDRAWAL',  1200.00, 'Brugt iPhone køb',            '2026-03-20 12:00:00'),
(3, 'DEPOSIT',      300.00, 'Solgt gamle bøger',           '2026-03-22 09:00:00'),
(3, 'WITHDRAWAL',    62.00, 'Wolt takeaway',               '2026-03-24 18:00:00'),
(3, 'WITHDRAWAL',    68.00, 'Café Paludan',                '2026-03-27 14:00:00'),
(3, 'WITHDRAWAL',   120.00, 'Rejsekort optankning',        '2026-03-28 16:30:00'),
(3, 'WITHDRAWAL',   185.00, 'Pubcrawl Nørrebro',           '2026-03-29 22:00:00'),
-- April 2026
(3, 'DEPOSIT',     6397.00, 'SU april',                    '2026-04-01 00:30:00'),
(3, 'WITHDRAWAL',  3800.00, 'Kollegieværelse',             '2026-04-01 10:00:00'),
(3, 'WITHDRAWAL',   199.00, 'Mobil-abonnement',            '2026-04-02 08:00:00'),
(3, 'WITHDRAWAL',   149.00, 'Fitness World',               '2026-04-02 08:10:00'),
(3, 'WITHDRAWAL',    65.00, 'Cafe Analog DTU',             '2026-04-06 11:30:00'),
(3, 'WITHDRAWAL',   320.00, 'Madklub kollegiet',           '2026-04-10 14:00:00'),
(3, 'WITHDRAWAL',  1860.00, 'Roskilde Festival billet',    '2026-04-14 17:30:00'),
(3, 'WITHDRAWAL',    49.00, 'Espresso House',              '2026-04-18 12:00:00'),
(3, 'WITHDRAWAL',    95.00, 'Just Eat takeaway',           '2026-04-20 19:00:00'),
(3, 'WITHDRAWAL',   245.00, 'Mikkeller bar',               '2026-04-22 22:30:00'),
(3, 'WITHDRAWAL',   155.00, 'Netto ugekøb',                '2026-04-25 16:45:00'),
(3, 'WITHDRAWAL',   350.00, 'Rejsekort optankning',        '2026-04-28 10:00:00'),
-- Maj 2026
(3, 'DEPOSIT',     6397.00, 'SU maj',                      '2026-05-01 00:30:00'),
(3, 'WITHDRAWAL',  3800.00, 'Kollegieværelse',             '2026-05-01 10:00:00'),
(3, 'WITHDRAWAL',   199.00, 'Mobil-abonnement',            '2026-05-01 10:05:00'),
(3, 'WITHDRAWAL',   149.00, 'Fitness World',               '2026-05-01 10:10:00'),
(3, 'WITHDRAWAL',    89.00, 'Wolt takeaway',               '2026-05-01 12:00:00'),
(3, 'WITHDRAWAL',    80.00, 'Cafe Analog DTU',             '2026-05-01 14:30:00');

-- ────────────────────────────────────
-- Sofia Andersen (account_id = 4)
-- Ny bruger, startede i marts, bygger langsomt op
-- ────────────────────────────────────
INSERT INTO transactions (account_id, type, amount, description, created_at) VALUES
-- Marts 2026
(4, 'DEPOSIT',     2000.00, 'Første indbetaling',          '2026-03-10 12:00:00'),
(4, 'WITHDRAWAL',   149.00, 'Mobil-abonnement',            '2026-03-12 14:30:00'),
(4, 'WITHDRAWAL',    79.00, 'Netflix',                     '2026-03-13 08:00:00'),
(4, 'WITHDRAWAL',    75.00, 'Bog fra Saxo',                '2026-03-15 11:00:00'),
(4, 'WITHDRAWAL',   350.00, 'Matas makeup',                '2026-03-18 16:20:00'),
(4, 'WITHDRAWAL',   149.00, 'Spotify + Apple Music',       '2026-03-20 08:05:00'),
(4, 'WITHDRAWAL',   299.00, 'Zara tøjkøb',                '2026-03-22 14:00:00'),
(4, 'WITHDRAWAL',   189.00, 'Rejsekort optankning',        '2026-03-26 10:30:00'),
-- April 2026
(4, 'DEPOSIT',     1500.00, 'Løn deltidsjob',              '2026-04-01 09:00:00'),
(4, 'WITHDRAWAL',   420.00, 'Netto ugekøb',                '2026-04-03 13:45:00'),
(4, 'WITHDRAWAL',   149.00, 'Mobil-abonnement',            '2026-04-05 08:00:00'),
(4, 'WITHDRAWAL',    79.00, 'Netflix',                     '2026-04-05 08:05:00'),
(4, 'WITHDRAWAL',    89.00, 'Lagkagehuset',                '2026-04-08 17:30:00'),
(4, 'WITHDRAWAL',   249.00, 'H&M tøjkøb',                 '2026-04-10 10:00:00'),
(4, 'WITHDRAWAL',   199.00, 'Fitness World',               '2026-04-12 07:30:00'),
(4, 'WITHDRAWAL',   145.00, 'Wolt takeaway',               '2026-04-14 19:00:00'),
(4, 'WITHDRAWAL',   250.00, 'Rejsekort optankning',        '2026-04-16 12:00:00'),
(4, 'DEPOSIT',      800.00, 'Løn deltidsjob',              '2026-04-20 14:00:00'),
(4, 'WITHDRAWAL',   298.00, 'Gave til veninde',            '2026-04-21 11:00:00'),
(4, 'WITHDRAWAL',   350.00, 'Restaurant med veninder',     '2026-04-22 16:30:00'),
(4, 'DEPOSIT',      500.00, 'Overførsel fra Hans',         '2026-04-24 09:00:00'),
(4, 'WITHDRAWAL',   155.00, 'Biograf + snacks',            '2026-04-25 20:00:00'),
(4, 'WITHDRAWAL',   119.00, 'Normal hygiejne',             '2026-04-28 15:00:00'),
-- Maj 2026
(4, 'DEPOSIT',     1000.00, 'Løn deltidsjob',              '2026-05-01 09:00:00'),
(4, 'WITHDRAWAL',   149.00, 'Mobil-abonnement',            '2026-05-01 09:05:00'),
(4, 'WITHDRAWAL',    79.00, 'Netflix',                     '2026-05-01 09:10:00'),
(4, 'WITHDRAWAL',    85.00, 'Emmerys brunch',              '2026-05-01 12:00:00'),
(4, 'WITHDRAWAL',   145.00, 'Netto ugekøb',                '2026-05-01 13:30:00'),
(4, 'WITHDRAWAL',   700.00, 'Sommerkjole Magasin',         '2026-05-01 16:00:00');
