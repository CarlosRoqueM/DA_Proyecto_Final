package UTIL;
import java.util.*;

/** Sesión respaldada por un JWT. Si el token vence, se pierden todos los permisos. */
public final class Sesion {
    private static final long DURACION_SEGUNDOS = 60 * 60;
    private static String token;
    private static String usuario;
    private static int idUsuario;
    private static List<String> roles = new ArrayList<String>();
    private static Map<String, String> permisos = new HashMap<String, String>();
    private Sesion() {}

    /** permisos: módulo -> letras V (ver), C (crear), E (editar), D (eliminar). */
    public static synchronized void iniciar(int id, String nombre, List<String> rolesUsuario,
            Map<String, String> permisosUsuario) {
        idUsuario = id;
        usuario = nombre;
        roles = new ArrayList<String>(rolesUsuario);
        permisos = new HashMap<String, String>(permisosUsuario);
        token = Jwt.crear(id, nombre, roles, DURACION_SEGUNDOS);
    }
    public static synchronized boolean autenticado() { return Jwt.valido(token); }
    /** Solo Administrador y Gerente RRHH entrenan el modelo. */
    public static synchronized boolean puedeEntrenar() {
        return autenticado() && (roles.contains("Administrador") || roles.contains("Gerente RRHH"));
    }
    public static synchronized boolean puede(String modulo, char accion) {
        String letras = permisos.get(modulo);
        return autenticado() && letras != null && letras.indexOf(accion) >= 0;
    }
    public static synchronized int idUsuario() { return idUsuario; }
    public static synchronized String nombre() { return usuario == null ? "" : usuario; }
    public static synchronized String perfil() { return String.join(", ", roles); }
    public static synchronized String token() { return token; }
    public static synchronized void cerrar() {
        token = null; usuario = null; idUsuario = 0;
        roles = new ArrayList<String>();
        permisos = new HashMap<String, String>();
    }
}
