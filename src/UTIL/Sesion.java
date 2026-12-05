package UTIL;

/** Sesión validada. Ningún usuario anónimo puede operar el KNN. */
public final class Sesion {
    private static String usuario;
    private static String perfil;
    private static int idEmpleado;
    private Sesion() {}
    public static synchronized void iniciar(String u, String p, int id) {
        usuario=u; perfil=p; idEmpleado=id;
    }
    public static synchronized boolean autenticado() { return usuario != null; }
    public static synchronized boolean puedeEntrenar() {
        return autenticado() && ("ADMIN".equals(perfil) || "GERENTE_RRHH".equals(perfil));
    }
    public static synchronized String nombre() { return usuario == null ? "" : usuario; }
    public static synchronized String perfil() { return perfil == null ? "" : perfil; }
    public static synchronized int idEmpleado() { return idEmpleado; }
    public static synchronized void cerrar() { usuario=null; perfil=null; idEmpleado=0; }
}
