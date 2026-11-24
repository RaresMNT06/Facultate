USE formula_1;
GO


-- index simplu
CREATE INDEX idx_piloti_nume
ON Piloti (nume);

SELECT nume, prenume FROM Piloti WHERE nume = 'Norris';


-- index compus 

CREATE INDEX idx_curse_sezon_data
ON Curse (id_sezon, data_cursa);

SELECT id_sezon, data_cursa FROM Curse WHERE id_sezon = 2;


-- index unic

CREATE UNIQUE INDEX idx_circuite_nume
ON Circuite (nume);

SELECT nume FROM Circuite WHERE nume = 'Silverstone Circuit';

-- index clustered

CREATE CLUSTERED INDEX idx_versiunebd_versiune
ON VersiuneBD (versiune);

SELECT * FROM VersiuneBD WHERE versiune = 5;


-- index nonclustered

CREATE NONCLUSTERED INDEX idx_bilete_pret
ON Bilete (pret);

SELECT pret FROM Bilete WHERE pret > 400;
