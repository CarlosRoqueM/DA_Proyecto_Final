USE BD_RRHH;
GO
IF OBJECT_ID('dbo.Usuario','U') IS NULL
BEGIN
 CREATE TABLE dbo.Usuario (
    IdUsuario INT IDENTITY(1,1) PRIMARY KEY,
    IdEmpleado INT NOT NULL REFERENCES dbo.Empleado(IdEmpleado),
    NombreUsuario NVARCHAR(80) NOT NULL UNIQUE,
    HashClave VARBINARY(32) NOT NULL,
    Sal VARBINARY(16) NOT NULL,
    Iteraciones INT NOT NULL,
    Perfil VARCHAR(20) NOT NULL CHECK (Perfil IN ('ADMIN','GERENTE_RRHH','CONSULTA')),
    Activo BIT NOT NULL CONSTRAINT DF_Usuario_Activo DEFAULT (1)
 );
END;
GO
-- No crea credenciales predeterminadas.
-- Para registrar al primer ADMIN ejecute UTIL.CrearAdminInicial desde NetBeans.
-- Los usuarios adicionales deben registrarse con hashes PBKDF2 y IdEmpleado real.
