-- Seguridad: usuarios (vinculados a Empleado), roles, tabla intermedia Seg_UsuarioRol y permisos.
-- La base restaurada desde el .bak del grupo YA tiene todo esto: no es necesario ejecutarlo alli.
-- Sirve para una base nueva y como evidencia. No borra datos. Ejecutar por lotes (separador GO).

IF OBJECT_ID('dbo.Seg_Usuario','U') IS NULL
CREATE TABLE dbo.Seg_Usuario (
    IdUsuario INT IDENTITY(1,1) PRIMARY KEY,
    NombreUsuario VARCHAR(50) NOT NULL UNIQUE,
    ClaveHash VARCHAR(600) NULL,
    Email VARCHAR(150) NULL,
    IdEmpleado INT NULL REFERENCES dbo.Empleado(IdEmpleado),
    Activo BIT NOT NULL DEFAULT 1,
    Bloqueado BIT NOT NULL DEFAULT 0,
    IntentosFallidos TINYINT NOT NULL DEFAULT 0,
    DebeCambiarClave BIT NOT NULL DEFAULT 0,
    FechaCreacion DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    UltimoAcceso DATETIME2 NULL
);
GO
IF OBJECT_ID('dbo.Seg_RolSistema','U') IS NULL
CREATE TABLE dbo.Seg_RolSistema (
    IdRolSistema INT PRIMARY KEY,
    NombreRol VARCHAR(50) NOT NULL UNIQUE,
    Descripcion VARCHAR(200) NULL,
    Activo BIT NOT NULL DEFAULT 1
);
GO
IF OBJECT_ID('dbo.Seg_UsuarioRol','U') IS NULL
CREATE TABLE dbo.Seg_UsuarioRol (
    IdUsuario INT NOT NULL REFERENCES dbo.Seg_Usuario(IdUsuario),
    IdRolSistema INT NOT NULL REFERENCES dbo.Seg_RolSistema(IdRolSistema),
    FechaAsignacion DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    PRIMARY KEY (IdUsuario, IdRolSistema)
);
GO
IF OBJECT_ID('dbo.Seg_Modulo','U') IS NULL
CREATE TABLE dbo.Seg_Modulo (
    IdModulo INT PRIMARY KEY,
    NombreModulo VARCHAR(50) NOT NULL UNIQUE,
    Descripcion VARCHAR(200) NULL
);
GO
IF OBJECT_ID('dbo.Seg_Permiso','U') IS NULL
CREATE TABLE dbo.Seg_Permiso (
    IdRolSistema INT NOT NULL REFERENCES dbo.Seg_RolSistema(IdRolSistema),
    IdModulo INT NOT NULL REFERENCES dbo.Seg_Modulo(IdModulo),
    PuedeVer BIT NOT NULL, PuedeCrear BIT NOT NULL, PuedeEditar BIT NOT NULL, PuedeEliminar BIT NOT NULL,
    PRIMARY KEY (IdRolSistema, IdModulo)
);
GO
IF OBJECT_ID('dbo.Seg_LogAcceso','U') IS NULL
CREATE TABLE dbo.Seg_LogAcceso (
    IdLog BIGINT IDENTITY(1,1) PRIMARY KEY,
    IdUsuario INT NULL,
    NombreUsuario VARCHAR(50) NOT NULL,
    FechaHora DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
    Exitoso BIT NOT NULL,
    Detalle VARCHAR(200) NULL
);
GO
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_RolSistema WHERE NombreRol='Administrador') INSERT INTO dbo.Seg_RolSistema (IdRolSistema,NombreRol,Descripcion) VALUES (1,'Administrador','Acceso total al sistema, incluida la seguridad');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_RolSistema WHERE NombreRol='Gerente RRHH') INSERT INTO dbo.Seg_RolSistema (IdRolSistema,NombreRol,Descripcion) VALUES (2,'Gerente RRHH','Gestion completa de RRHH; solo consulta en seguridad');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_RolSistema WHERE NombreRol='Analista RRHH') INSERT INTO dbo.Seg_RolSistema (IdRolSistema,NombreRol,Descripcion) VALUES (3,'Analista RRHH','Registra empleados, contratos y CV; no elimina contratos');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_RolSistema WHERE NombreRol='Supervisor') INSERT INTO dbo.Seg_RolSistema (IdRolSistema,NombreRol,Descripcion) VALUES (4,'Supervisor','Consulta empleados, contratos y reportes de su equipo');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_RolSistema WHERE NombreRol='Empleado') INSERT INTO dbo.Seg_RolSistema (IdRolSistema,NombreRol,Descripcion) VALUES (5,'Empleado','Consulta y actualiza su propio CV y habilidades');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Modulo WHERE NombreModulo='Empleados') INSERT INTO dbo.Seg_Modulo (IdModulo,NombreModulo) VALUES (1,'Empleados');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Modulo WHERE NombreModulo='Contratos') INSERT INTO dbo.Seg_Modulo (IdModulo,NombreModulo) VALUES (2,'Contratos');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Modulo WHERE NombreModulo='Curriculum') INSERT INTO dbo.Seg_Modulo (IdModulo,NombreModulo) VALUES (3,'Curriculum');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Modulo WHERE NombreModulo='Habilidades') INSERT INTO dbo.Seg_Modulo (IdModulo,NombreModulo) VALUES (4,'Habilidades');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Modulo WHERE NombreModulo='Catalogos') INSERT INTO dbo.Seg_Modulo (IdModulo,NombreModulo) VALUES (5,'Catalogos');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Modulo WHERE NombreModulo='Seguridad') INSERT INTO dbo.Seg_Modulo (IdModulo,NombreModulo) VALUES (6,'Seguridad');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Modulo WHERE NombreModulo='Reportes') INSERT INTO dbo.Seg_Modulo (IdModulo,NombreModulo) VALUES (7,'Reportes');
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=1 AND IdModulo=1) INSERT INTO dbo.Seg_Permiso VALUES (1,1,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=1 AND IdModulo=2) INSERT INTO dbo.Seg_Permiso VALUES (1,2,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=1 AND IdModulo=3) INSERT INTO dbo.Seg_Permiso VALUES (1,3,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=1 AND IdModulo=4) INSERT INTO dbo.Seg_Permiso VALUES (1,4,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=1 AND IdModulo=5) INSERT INTO dbo.Seg_Permiso VALUES (1,5,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=1 AND IdModulo=6) INSERT INTO dbo.Seg_Permiso VALUES (1,6,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=1 AND IdModulo=7) INSERT INTO dbo.Seg_Permiso VALUES (1,7,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=2 AND IdModulo=1) INSERT INTO dbo.Seg_Permiso VALUES (2,1,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=2 AND IdModulo=2) INSERT INTO dbo.Seg_Permiso VALUES (2,2,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=2 AND IdModulo=3) INSERT INTO dbo.Seg_Permiso VALUES (2,3,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=2 AND IdModulo=4) INSERT INTO dbo.Seg_Permiso VALUES (2,4,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=2 AND IdModulo=5) INSERT INTO dbo.Seg_Permiso VALUES (2,5,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=2 AND IdModulo=6) INSERT INTO dbo.Seg_Permiso VALUES (2,6,1,0,0,0);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=2 AND IdModulo=7) INSERT INTO dbo.Seg_Permiso VALUES (2,7,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=3 AND IdModulo=1) INSERT INTO dbo.Seg_Permiso VALUES (3,1,1,1,1,0);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=3 AND IdModulo=2) INSERT INTO dbo.Seg_Permiso VALUES (3,2,1,1,1,0);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=3 AND IdModulo=3) INSERT INTO dbo.Seg_Permiso VALUES (3,3,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=3 AND IdModulo=4) INSERT INTO dbo.Seg_Permiso VALUES (3,4,1,1,1,1);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=3 AND IdModulo=5) INSERT INTO dbo.Seg_Permiso VALUES (3,5,1,0,0,0);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=3 AND IdModulo=7) INSERT INTO dbo.Seg_Permiso VALUES (3,7,1,0,0,0);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=4 AND IdModulo=1) INSERT INTO dbo.Seg_Permiso VALUES (4,1,1,0,0,0);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=4 AND IdModulo=2) INSERT INTO dbo.Seg_Permiso VALUES (4,2,1,0,0,0);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=4 AND IdModulo=3) INSERT INTO dbo.Seg_Permiso VALUES (4,3,1,0,0,0);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=4 AND IdModulo=4) INSERT INTO dbo.Seg_Permiso VALUES (4,4,1,0,0,0);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=4 AND IdModulo=7) INSERT INTO dbo.Seg_Permiso VALUES (4,7,1,0,0,0);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=5 AND IdModulo=3) INSERT INTO dbo.Seg_Permiso VALUES (5,3,1,1,1,0);
IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Permiso WHERE IdRolSistema=5 AND IdModulo=4) INSERT INTO dbo.Seg_Permiso VALUES (5,4,1,0,0,0);
GO
CREATE OR ALTER VIEW dbo.vw_Seg_PermisosUsuario
AS
SELECT  u.IdUsuario,
        u.NombreUsuario,
        m.NombreModulo,
        CAST(MAX(CAST(p.PuedeVer      AS INT)) AS BIT) AS PuedeVer,
        CAST(MAX(CAST(p.PuedeCrear    AS INT)) AS BIT) AS PuedeCrear,
        CAST(MAX(CAST(p.PuedeEditar   AS INT)) AS BIT) AS PuedeEditar,
        CAST(MAX(CAST(p.PuedeEliminar AS INT)) AS BIT) AS PuedeEliminar
FROM Seg_Usuario u
JOIN Seg_UsuarioRol ur ON ur.IdUsuario   = u.IdUsuario
JOIN Seg_RolSistema r  ON r.IdRolSistema = ur.IdRolSistema AND r.Activo = 1
JOIN Seg_Permiso p     ON p.IdRolSistema = r.IdRolSistema
JOIN Seg_Modulo m      ON m.IdModulo     = p.IdModulo
WHERE u.Activo = 1
GROUP BY u.IdUsuario, u.NombreUsuario, m.NombreModulo;
GO
