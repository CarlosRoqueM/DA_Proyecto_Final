package DAO;
import UTIL.DbBean;
import UTIL.Jwt;
import UTIL.Sesion;
import java.sql.*;
import java.util.*;

/** Login y CRUD sobre Seg_Usuario, Seg_UsuarioRol (intermedia) y Seg_RolSistema. */
public class UsuarioDAO {
    public static final class Resultado {
        public final boolean exitoso;
        public final String mensaje;
        Resultado(boolean e, String m) { exitoso = e; mensaje = m; }
    }
    public static final class Usuario {
        public int id;
        public String nombre = "", email = "", empleado = "";
        public Integer idEmpleado;
        public boolean activo = true, bloqueado;
        public final Map<Integer, String> roles = new LinkedHashMap<Integer, String>();
    }

    private static DbBean abrir() throws SQLException {
        DbBean db = new DbBean();
        if (!db.conecta()) throw new SQLException("No se pudo conectar a SQL Server.");
        return db;
    }

    /** Comprueba la clave contra el JWT guardado; bloquea al tercer intento y registra el acceso. */
    public Resultado login(String nombre, char[] clave) throws SQLException {
        String buscado = nombre.trim();
        if (buscado.length() > 50) buscado = buscado.substring(0, 50);
        DbBean db = abrir();
        try {
            Connection c = db.getConexion();
            Integer id = null;
            String usuario = null, guardado = null;
            boolean activo = false, bloqueado = false;
            try (PreparedStatement ps = c.prepareStatement("SELECT IdUsuario,NombreUsuario,ClaveHash,Activo,Bloqueado"
                    + " FROM dbo.Seg_Usuario WHERE NombreUsuario=?")) {
                ps.setString(1, buscado);
                try (ResultSet r = ps.executeQuery()) {
                    if (r.next()) {
                        id = r.getInt("IdUsuario");
                        usuario = r.getString("NombreUsuario");
                        guardado = r.getString("ClaveHash");
                        activo = r.getBoolean("Activo");
                        bloqueado = r.getBoolean("Bloqueado");
                    }
                }
            }
            String mensaje = "Usuario o clave incorrectos.";
            boolean exitoso = false;
            List<String> roles = new ArrayList<String>();
            Map<String, String> permisos = new HashMap<String, String>();
            if (id != null && !activo) {
                mensaje = "El usuario está inactivo.";
            } else if (id != null && bloqueado) {
                mensaje = "El usuario está bloqueado. Contacte al administrador.";
            } else if (id != null && !Jwt.verificarClave(clave, guardado)) {
                ejecutar(c, "UPDATE dbo.Seg_Usuario SET IntentosFallidos = IntentosFallidos + 1,"
                        + " Bloqueado = CASE WHEN IntentosFallidos >= 2 THEN 1 ELSE 0 END WHERE IdUsuario=?", id);
            } else if (id != null) {
                cargarAccesos(c, id, roles, permisos);
                exitoso = !roles.isEmpty();
                mensaje = exitoso ? "Acceso concedido." : "El usuario no tiene roles asignados.";
                if (exitoso) {
                    ejecutar(c, "UPDATE dbo.Seg_Usuario SET IntentosFallidos=0, UltimoAcceso=SYSDATETIME()"
                            + " WHERE IdUsuario=?", id);
                }
            }
            ejecutar(c, "INSERT INTO dbo.Seg_LogAcceso (IdUsuario,NombreUsuario,Exitoso,Detalle) VALUES (?,?,?,?)",
                    id, buscado, exitoso, mensaje);
            if (exitoso) Sesion.iniciar(id, usuario, roles, permisos);
            return new Resultado(exitoso, mensaje);
        } finally {
            db.desconecta();
        }
    }

    private void cargarAccesos(Connection c, int id, List<String> roles, Map<String, String> permisos)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT r.NombreRol FROM dbo.Seg_UsuarioRol ur"
                + " JOIN dbo.Seg_RolSistema r ON r.IdRolSistema=ur.IdRolSistema AND r.Activo=1 WHERE ur.IdUsuario=?")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) roles.add(r.getString(1));
            }
        }
        try (PreparedStatement ps = c.prepareStatement("SELECT NombreModulo,PuedeVer,PuedeCrear,PuedeEditar,"
                + "PuedeEliminar FROM dbo.vw_Seg_PermisosUsuario WHERE IdUsuario=?")) {
            ps.setInt(1, id);
            try (ResultSet r = ps.executeQuery()) {
                while (r.next()) {
                    permisos.put(r.getString("NombreModulo"),
                            (r.getBoolean("PuedeVer") ? "V" : "") + (r.getBoolean("PuedeCrear") ? "C" : "")
                            + (r.getBoolean("PuedeEditar") ? "E" : "") + (r.getBoolean("PuedeEliminar") ? "D" : ""));
                }
            }
        }
    }

    /** Solo para UTIL.CrearAdmin: crea el administrador o le asigna una clave nueva. */
    public void prepararAdmin(String nombre, char[] clave, int idEmpleado) throws SQLException {
        validar(nombre, clave);
        DbBean db = abrir();
        Connection c = db.getConexion();
        try {
            c.setAutoCommit(false);
            try {
                ejecutar(c, "IF NOT EXISTS (SELECT 1 FROM dbo.Seg_Usuario WHERE NombreUsuario=?)"
                        + " INSERT INTO dbo.Seg_Usuario (NombreUsuario,IdEmpleado) VALUES (?,?)",
                        nombre, nombre, idEmpleado);
                ejecutar(c, "UPDATE dbo.Seg_Usuario SET ClaveHash=?, Activo=1, Bloqueado=0, IntentosFallidos=0"
                        + " WHERE NombreUsuario=?", Jwt.crearClave(clave), nombre);
                ejecutar(c, "INSERT INTO dbo.Seg_UsuarioRol (IdUsuario,IdRolSistema)"
                        + " SELECT u.IdUsuario, r.IdRolSistema FROM dbo.Seg_Usuario u, dbo.Seg_RolSistema r"
                        + " WHERE u.NombreUsuario=? AND r.NombreRol='Administrador' AND NOT EXISTS (SELECT 1"
                        + " FROM dbo.Seg_UsuarioRol x WHERE x.IdUsuario=u.IdUsuario AND x.IdRolSistema=r.IdRolSistema)",
                        nombre);
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        } finally {
            db.desconecta();
        }
    }

    private static void validar(String nombre, char[] clave) {
        if (!nombre.matches("[a-zA-Z0-9._-]{3,50}"))
            throw new IllegalArgumentException("Usuario: 3 a 50 letras, números, punto, guion o guion bajo.");
        if (clave != null && clave.length > 0 && clave.length < 8)
            throw new IllegalArgumentException("La contraseña requiere al menos 8 caracteres.");
    }

    private static void exigir(char accion) {
        if (!Sesion.puede("Seguridad", accion))
            throw new SecurityException("Su rol no permite esta acción (o la sesión venció).");
    }

    public List<Usuario> listar() throws SQLException {
        exigir('V');
        DbBean db = abrir();
        String sql = "SELECT u.IdUsuario,u.NombreUsuario,u.Email,u.IdEmpleado,u.Activo,u.Bloqueado,"
                + " e.Apellidos + ', ' + ISNULL(e.Nombres,'') AS Empleado, r.IdRolSistema, r.NombreRol"
                + " FROM dbo.Seg_Usuario u"
                + " LEFT JOIN dbo.Empleado e ON e.IdEmpleado=u.IdEmpleado"
                + " LEFT JOIN dbo.Seg_UsuarioRol ur ON ur.IdUsuario=u.IdUsuario"
                + " LEFT JOIN dbo.Seg_RolSistema r ON r.IdRolSistema=ur.IdRolSistema"
                + " ORDER BY u.NombreUsuario, r.IdRolSistema";
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql); ResultSet r = ps.executeQuery()) {
            Map<Integer, Usuario> lista = new LinkedHashMap<Integer, Usuario>();
            while (r.next()) {
                Usuario u = lista.get(r.getInt("IdUsuario"));
                if (u == null) {
                    u = new Usuario();
                    u.id = r.getInt("IdUsuario");
                    u.nombre = r.getString("NombreUsuario");
                    u.email = Objects.toString(r.getString("Email"), "");
                    int emp = r.getInt("IdEmpleado");
                    u.idEmpleado = r.wasNull() ? null : emp;
                    u.empleado = Objects.toString(r.getString("Empleado"), "");
                    u.activo = r.getBoolean("Activo");
                    u.bloqueado = r.getBoolean("Bloqueado");
                    lista.put(u.id, u);
                }
                int rol = r.getInt("IdRolSistema");
                if (!r.wasNull()) u.roles.put(rol, r.getString("NombreRol"));
            }
            return new ArrayList<Usuario>(lista.values());
        } finally {
            db.desconecta();
        }
    }

    public Map<Integer, String> roles() throws SQLException {
        return catalogo("SELECT IdRolSistema, NombreRol FROM dbo.Seg_RolSistema WHERE Activo=1 ORDER BY IdRolSistema");
    }

    public Map<Integer, String> empleados() throws SQLException {
        return catalogo("SELECT IdEmpleado, Apellidos + ', ' + ISNULL(Nombres,'') FROM dbo.Empleado ORDER BY Apellidos, Nombres");
    }

    private Map<Integer, String> catalogo(String sql) throws SQLException {
        exigir('V');
        DbBean db = abrir();
        try (PreparedStatement ps = db.getConexion().prepareStatement(sql); ResultSet r = ps.executeQuery()) {
            Map<Integer, String> m = new LinkedHashMap<Integer, String>();
            while (r.next()) m.put(r.getInt(1), r.getString(2));
            return m;
        } finally {
            db.desconecta();
        }
    }

    /** Crea (id = 0) o actualiza el usuario y sus roles en una sola transacción. */
    public void guardar(Usuario u, char[] clave, Set<Integer> idsRol) throws SQLException {
        boolean nuevo = u.id == 0;
        exigir(nuevo ? 'C' : 'E');
        String nombre = u.nombre.trim();
        validar(nombre, clave);
        boolean hayClave = clave != null && clave.length > 0;
        if (nuevo && !hayClave) throw new IllegalArgumentException("Ingrese una contraseña.");
        if (u.idEmpleado == null) throw new IllegalArgumentException("Seleccione el empleado.");
        if (idsRol.isEmpty()) throw new IllegalArgumentException("Asigne al menos un rol.");
        if (u.id == Sesion.idUsuario() && (!u.activo || u.bloqueado || !idsRol.contains(1)))
            throw new IllegalArgumentException("No puede desactivar, bloquear ni quitar el rol Administrador a su propio usuario.");

        DbBean db = abrir();
        Connection c = db.getConexion();
        try {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT COUNT(*) FROM dbo.Seg_Usuario WHERE NombreUsuario=? AND IdUsuario<>?")) {
                    ps.setString(1, nombre);
                    ps.setInt(2, u.id);
                    try (ResultSet r = ps.executeQuery()) {
                        r.next();
                        if (r.getInt(1) > 0) throw new IllegalArgumentException("El nombre de usuario ya existe.");
                    }
                }
                int id = u.id;
                if (nuevo) {
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO dbo.Seg_Usuario (NombreUsuario,ClaveHash,Email,IdEmpleado,Activo)"
                            + " OUTPUT INSERTED.IdUsuario VALUES (?,?,?,?,?)")) {
                        ps.setString(1, nombre);
                        ps.setString(2, Jwt.crearClave(clave));
                        ps.setString(3, u.email.trim().isEmpty() ? null : u.email.trim());
                        ps.setInt(4, u.idEmpleado);
                        ps.setBoolean(5, u.activo);
                        try (ResultSet r = ps.executeQuery()) { r.next(); id = r.getInt(1); }
                    }
                } else {
                    ejecutar(c, "UPDATE dbo.Seg_Usuario SET NombreUsuario=?, Email=?, IdEmpleado=?, Activo=?, Bloqueado=?,"
                            + " IntentosFallidos = CASE WHEN ?=1 THEN IntentosFallidos ELSE 0 END WHERE IdUsuario=?",
                            nombre, u.email.trim().isEmpty() ? null : u.email.trim(), u.idEmpleado,
                            u.activo, u.bloqueado, u.bloqueado, id);
                    if (hayClave) {
                        ejecutar(c, "UPDATE dbo.Seg_Usuario SET ClaveHash=? WHERE IdUsuario=?",
                                Jwt.crearClave(clave), id);
                    }
                }
                ejecutar(c, "DELETE FROM dbo.Seg_UsuarioRol WHERE IdUsuario=?", id);
                for (Integer rol : idsRol) {
                    ejecutar(c, "INSERT INTO dbo.Seg_UsuarioRol (IdUsuario,IdRolSistema) VALUES (?,?)", id, rol);
                }
                c.commit();
            } catch (SQLException | RuntimeException ex) {
                c.rollback();
                throw ex;
            }
        } finally {
            db.desconecta();
        }
    }

    public void eliminar(int id) throws SQLException {
        exigir('D');
        if (id == Sesion.idUsuario()) throw new IllegalArgumentException("No puede eliminar su propio usuario.");
        DbBean db = abrir();
        Connection c = db.getConexion();
        try {
            c.setAutoCommit(false);
            try {
                ejecutar(c, "DELETE FROM dbo.Seg_UsuarioRol WHERE IdUsuario=?", id);
                // El historial de accesos se conserva (queda el nombre de usuario).
                ejecutar(c, "UPDATE dbo.Seg_LogAcceso SET IdUsuario=NULL WHERE IdUsuario=?", id);
                ejecutar(c, "DELETE FROM dbo.Seg_Usuario WHERE IdUsuario=?", id);
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        } finally {
            db.desconecta();
        }
    }

    private static void ejecutar(Connection c, String sql, Object... datos) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < datos.length; i++) ps.setObject(i + 1, datos[i]);
            ps.executeUpdate();
        }
    }
}
