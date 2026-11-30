USE formula_1;
GO
EXEC SchimbaVersiune 0;

CREATE TABLE Legaturi_Eliminate
(id_legatura INT PRIMARY KEY IDENTITY,
 NumeTabelSt VARCHAR(50),
 IdSt INT,
 NumeTabelDr VARCHAR(50),
 IdDr INT
);
GO


-- ===== ECHIPE =====
INSERT INTO Echipe (nume, sef_echipa, an_infiintare, id_tara) VALUES
('Aston Martin', 'Andy Cowell',       2021, (SELECT id_tara FROM Tari WHERE nume = 'Marea Britanie')),
('Williams',     'James Vowles',      1977, (SELECT id_tara FROM Tari WHERE nume = 'Marea Britanie')),
('Haas F1 Team', 'Ayao Komatsu',      2016, (SELECT id_tara FROM Tari WHERE nume = 'SUA')),
('Racing Bulls', 'Alan Permane',      2006, (SELECT id_tara FROM Tari WHERE nume = 'Italia')),
('Audi',         'Jonathan Wheatley', 2026, (SELECT id_tara FROM Tari WHERE nume = 'Germania')),
('Cadillac',     'Graeme Lowdon',     2026, (SELECT id_tara FROM Tari WHERE nume = 'SUA'));

-- ===== SEZOANE =====
INSERT INTO Sezoane (an, nr_curse) VALUES
(2016, 21), (2017, 20), (2018, 21), (2019, 21),
(2020, 17), (2021, 22), (2022, 22), (2023, 22);

-- ===== MOTOARE =====
INSERT INTO Motoare (producator, denumire_model, putere_cp) VALUES
('Renault',       'E-Tech RE24', 950),
('Honda',         'RA625H',      1000),
('Audi',          'AFR 26',      1000),
('Red Bull Ford', 'DM01',        1000),
('Cosworth',      'CA2010',      750),
('BMW',           'P84/5',       900),
('Toyota',        'RVX-09',      900);

-- ===== CURSE =====
INSERT INTO Curse (denumire, data_cursa, nr_tururi, id_circuit, id_sezon) VALUES
('Marele Premiu al Monaco', '2023-05-28', 78,
    (SELECT id_circuit FROM Circuite WHERE nume = 'Circuit de Monaco'),
    (SELECT id_sezon FROM Sezoane WHERE an = 2023)),
('Marele Premiu al Marii Britanii', '2023-07-09', 52,
    (SELECT id_circuit FROM Circuite WHERE nume = 'Silverstone Circuit'),
    (SELECT id_sezon FROM Sezoane WHERE an = 2023));

-- ===== SPECTATORI =====
INSERT INTO Spectatori (nume, prenume, email, id_tara) VALUES
('Muller', 'Hans',  'hans.muller@email.com', (SELECT id_tara FROM Tari WHERE nume = 'Germania')),
('Tanaka', 'Yuki',  'yuki.tanaka@email.com', (SELECT id_tara FROM Tari WHERE nume = 'Japonia')),
('Pop',    'Elena', 'elena.pop@email.com',   (SELECT id_tara FROM Tari WHERE nume = 'Romania')),
('Wilson', 'Jack',  'jack.wilson@email.com', (SELECT id_tara FROM Tari WHERE nume = 'Australia'));


-- ===== SPONSORI =====
INSERT INTO Sponsori (nume, domeniu)
SELECT v.nume, v.domeniu
FROM (VALUES ('Aramco', 'Energie'),
             ('Heineken', 'Bauturi'),
             ('MoneyGram', 'Financiar'),
             ('Visa', 'Financiar')) AS v (nume, domeniu)
WHERE NOT EXISTS (SELECT * FROM Sponsori S WHERE S.nume = v.nume);

-- ===== ECHIPESPONSORI =====
INSERT INTO EchipeSponsori (id_echipa, id_sponsor, suma_anuala) VALUES
((SELECT id_echipa FROM Echipe WHERE nume = 'Aston Martin'), (SELECT id_sponsor FROM Sponsori WHERE nume = 'Aramco'),    60000000),
((SELECT id_echipa FROM Echipe WHERE nume = 'Williams'),     (SELECT id_sponsor FROM Sponsori WHERE nume = 'Heineken'),  15000000),
((SELECT id_echipa FROM Echipe WHERE nume = 'Haas F1 Team'), (SELECT id_sponsor FROM Sponsori WHERE nume = 'MoneyGram'), 20000000),
((SELECT id_echipa FROM Echipe WHERE nume = 'Racing Bulls'), (SELECT id_sponsor FROM Sponsori WHERE nume = 'Visa'),      25000000),
((SELECT id_echipa FROM Echipe WHERE nume = 'Racing Bulls'), (SELECT id_sponsor FROM Sponsori WHERE nume = 'Oracle'),    12000000);
GO

SELECT 'Tari' AS tabel, COUNT(*) AS randuri FROM Tari
UNION ALL SELECT 'Spectatori', COUNT(*) FROM Spectatori
UNION ALL SELECT 'Sezoane', COUNT(*) FROM Sezoane
UNION ALL SELECT 'Curse', COUNT(*) FROM Curse
UNION ALL SELECT 'Motoare', COUNT(*) FROM Motoare
UNION ALL SELECT 'Masini', COUNT(*) FROM Masini
UNION ALL SELECT 'Echipe', COUNT(*) FROM Echipe
UNION ALL SELECT 'Sponsori', COUNT(*) FROM Sponsori
UNION ALL SELECT 'EchipeSponsori', COUNT(*) FROM EchipeSponsori;


-- Relatie 1:N -> N:1

ALTER TABLE Sezoane
ADD id_curse INT;
GO

SELECT C.id_sezon, C.id_curse, C.denumire
FROM Curse C
WHERE C.id_curse < (SELECT MAX(C2.id_curse)
                    FROM Curse C2
                    WHERE C2.id_sezon = C.id_sezon);

INSERT INTO Legaturi_Eliminate (NumeTabelSt, IdSt, NumeTabelDr, IdDr)
SELECT 'Sezoane', C.id_sezon, 'Curse', C.id_curse
FROM Curse C
WHERE C.id_curse < (SELECT MAX(C2.id_curse)
                    FROM Curse C2
                    WHERE C2.id_sezon = C.id_sezon);

SELECT * FROM Legaturi_Eliminate;

SELECT S.id_sezon, S.an,
       (SELECT MAX(C.id_curse) FROM Curse C WHERE C.id_sezon = S.id_sezon) AS cursa_pastrata
FROM Sezoane S;

UPDATE Sezoane
SET id_curse = (SELECT MAX(C.id_curse)
                FROM Curse C
                WHERE C.id_sezon = Sezoane.id_sezon);

SELECT * FROM Sezoane;

SELECT name
FROM sys.foreign_keys
WHERE parent_object_id = OBJECT_ID('Curse')
  AND referenced_object_id = OBJECT_ID('Sezoane');

DECLARE @fk NVARCHAR(200);

SELECT @fk = name
FROM sys.foreign_keys
WHERE parent_object_id = OBJECT_ID('Curse')
  AND referenced_object_id = OBJECT_ID('Sezoane');

IF @fk IS NOT NULL
    EXEC('ALTER TABLE Curse DROP CONSTRAINT ' + @fk);

DROP INDEX IF EXISTS idx_curse_sezon_data ON Curse;

ALTER TABLE Curse
DROP COLUMN id_sezon;
GO

ALTER TABLE Sezoane
ADD CONSTRAINT fk_Sezoane_Curse
FOREIGN KEY (id_curse) REFERENCES Curse(id_curse);
GO

SELECT * FROM Curse;                     -- fara id_sezon
SELECT S.an, C.denumire
FROM Sezoane S LEFT JOIN Curse C ON S.id_curse = C.id_curse
ORDER BY S.an;                           -- 2023, 2024, 2025 au cate o cursa; restul NULL


-- Relatie 1:N -> M:N

CREATE TABLE MasiniMotoare
(id_masina INT FOREIGN KEY REFERENCES Masini(id_masina),
 id_motor INT FOREIGN KEY REFERENCES Motoare(id_motor),
 CONSTRAINT pk_MasiniMotoare PRIMARY KEY (id_masina, id_motor)
);
GO

INSERT INTO MasiniMotoare (id_masina, id_motor)
SELECT id_masina, id_motor
FROM Masini;
GO

DECLARE @fk NVARCHAR(200);

SELECT @fk = name
FROM sys.foreign_keys
WHERE parent_object_id = OBJECT_ID('Masini')
  AND referenced_object_id = OBJECT_ID('Motoare');

IF @fk IS NOT NULL
    EXEC('ALTER TABLE Masini DROP CONSTRAINT ' + @fk);

ALTER TABLE Masini
DROP COLUMN id_motor;
GO

SELECT M.id_masina, M.denumire_model, Mo.producator
FROM Masini M
    INNER JOIN MasiniMotoare MM ON M.id_masina = MM.id_masina
    INNER JOIN Motoare Mo ON MM.id_motor = Mo.id_motor
ORDER BY M.id_masina;


-- Relatie M:N -> 1:N

ALTER TABLE Sponsori
ADD id_echipa INT;
GO

INSERT INTO Legaturi_Eliminate (NumeTabelSt, IdSt, NumeTabelDr, IdDr)
SELECT 'Echipe', ES.id_echipa, 'Sponsori', ES.id_sponsor
FROM EchipeSponsori ES
WHERE ES.id_echipa < (SELECT MAX(ES2.id_echipa)
                      FROM EchipeSponsori ES2
                      WHERE ES2.id_sponsor = ES.id_sponsor);

UPDATE Sponsori
SET id_echipa = (SELECT MAX(ES.id_echipa)
                 FROM EchipeSponsori ES
                 WHERE ES.id_sponsor = Sponsori.id_sponsor);
GO

ALTER TABLE Sponsori
ADD CONSTRAINT fk_Sponsori_Echipe
FOREIGN KEY (id_echipa) REFERENCES Echipe(id_echipa);
GO

DROP TABLE EchipeSponsori;
GO

SELECT Sp.nume AS sponsor, E.nume AS echipa
FROM Sponsori Sp
    LEFT JOIN Echipe E ON Sp.id_echipa = E.id_echipa;

SELECT * FROM Legaturi_Eliminate;


-- Relatie 1:N -> 1:1

INSERT INTO Legaturi_Eliminate (NumeTabelSt, IdSt, NumeTabelDr, IdDr)
SELECT 'Tari', S.id_tara, 'Spectatori', S.id_spectator
FROM Spectatori S
WHERE S.id_tara IS NOT NULL
  AND S.id_spectator < (SELECT MAX(S2.id_spectator)
                        FROM Spectatori S2
                        WHERE S2.id_tara = S.id_tara);

UPDATE Spectatori
SET id_tara = NULL
WHERE id_tara IS NOT NULL
  AND id_spectator < (SELECT MAX(S2.id_spectator)
                      FROM Spectatori S2
                      WHERE S2.id_tara = Spectatori.id_tara);
GO

CREATE UNIQUE INDEX ux_Spectatori_id_tara
ON Spectatori (id_tara)
WHERE id_tara IS NOT NULL;
GO

SELECT S.nume, S.prenume, T.nume AS tara
FROM Spectatori S
    LEFT JOIN Tari T ON S.id_tara = T.id_tara;

SELECT * FROM Legaturi_Eliminate;