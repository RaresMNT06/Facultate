USE ParcDistractii;
GO

CREATE UNIQUE INDEX IX_Categorii_nume_cat_asc_uq ON Categorii (nume_cat ASC);

SELECT * FROM Categorii WHERE nume_cat IN ('pensionari', 'copii');


