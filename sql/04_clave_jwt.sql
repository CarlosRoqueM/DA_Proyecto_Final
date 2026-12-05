-- Seg_Usuario.ClaveHash pasa de binario a texto (JWT). Ejecutar una vez; no borra datos.
-- Las claves anteriores dejan de servir: quedan en ClaveHashAnterior como respaldo.
IF EXISTS (SELECT 1 FROM sys.columns c JOIN sys.types t ON t.user_type_id = c.user_type_id
           WHERE c.object_id = OBJECT_ID('dbo.Seg_Usuario') AND c.name = 'ClaveHash' AND t.name = 'varbinary')
    EXEC sp_rename 'dbo.Seg_Usuario.ClaveHash', 'ClaveHashAnterior', 'COLUMN';
GO
IF COL_LENGTH('dbo.Seg_Usuario', 'ClaveHash') IS NULL
    ALTER TABLE dbo.Seg_Usuario ADD ClaveHash VARCHAR(600) NULL;
GO
IF COL_LENGTH('dbo.Seg_Usuario', 'ClaveHashAnterior') IS NOT NULL
    ALTER TABLE dbo.Seg_Usuario ALTER COLUMN ClaveHashAnterior VARBINARY(32) NULL;
GO
IF COL_LENGTH('dbo.Seg_Usuario', 'ClaveSalt') IS NOT NULL
    ALTER TABLE dbo.Seg_Usuario ALTER COLUMN ClaveSalt UNIQUEIDENTIFIER NULL;
GO
