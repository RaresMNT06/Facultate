USE Blog224_sem1;

SELECT * FROM Utilizatori;

CREATE UNIQUE INDEX IX_Categorii_nume_cat_asc_uq ON Categorii (nume_cat ASC);