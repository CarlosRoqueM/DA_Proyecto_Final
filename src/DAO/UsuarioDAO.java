package DAO;
import UTIL.DbBean;
import UTIL.SeguridadClaves;
import java.sql.*;

/** Datos de usuarios. SQL parametrizado y credenciales derivadas. */
public class UsuarioDAO {
    public static final class Identidad {
        public final String usuario, perfil;
        public final int idEmpleado;
        public Identidad(String u,String p,int id) {usuario=u;perfil=p;idEmpleado=id;}
    }
    public Identidad autenticar(String nombre, char[] clave) throws Exception {
        DbBean db=new DbBean();
        if (!db.conecta()) throw new SQLException("No se pudo conectar a SQL Server.");
        try (PreparedStatement ps=db.getConexion().prepareStatement(
              "SELECT IdEmpleado,NombreUsuario,HashClave,Sal,Iteraciones,Perfil FROM dbo.Usuario WHERE NombreUsuario=? AND Activo=1")) {
            ps.setString(1,nombre.trim());
            try(ResultSet rs=ps.executeQuery()) {
                if (!rs.next()) return null;
                return SeguridadClaves.verificar(clave,rs.getBytes("Sal"),rs.getInt("Iteraciones"),rs.getBytes("HashClave"))
                    ? new Identidad(rs.getString("NombreUsuario"),rs.getString("Perfil"),rs.getInt("IdEmpleado")) : null;
            }
        }finally {db.desconecta();}
    }
    /** Alta de usuario sólo para ADMIN autenticado; el alta inicial usa método separado. */
    public void crearUsuario(int idEmpleado, String nombre, char[] clave, String perfil) throws Exception {
        if (!UTIL.Sesion.autenticado() || !"ADMIN".equals(UTIL.Sesion.perfil()))
            throw new SecurityException("Sólo el administrador puede crear usuarios.");
        crear(idEmpleado,nombre,clave,perfil,false);
    }
    public void crearAdminInicial(int idEmpleado, String nombre, char[] clave) throws Exception {
        crear(idEmpleado,nombre,clave,"ADMIN",true);
    }
    private void crear(int idEmpleado,String nombre,char[] clave,String perfil,boolean inicial) throws Exception {
        if (!java.util.Arrays.asList("ADMIN","GERENTE_RRHH","CONSULTA").contains(perfil))
            throw new IllegalArgumentException("Perfil no permitido.");
        if (nombre == null || !nombre.matches("[a-zA-Z0-9._-]{3,80}"))
            throw new IllegalArgumentException("El usuario debe tener 3 a 80 caracteres alfanuméricos.");
        if (clave == null || clave.length < 12) throw new IllegalArgumentException("La contraseña requiere al menos 12 caracteres.");
        DbBean db=new DbBean();
        if (!db.conecta()) throw new SQLException("No se pudo conectar a SQL Server.");
        Connection c=db.getConexion();boolean ac=c.getAutoCommit();
        try {
            c.setAutoCommit(false);
            if (inicial) {
                // Evita alta si ya hay cualquier usuario (uso inicial en equipo local/curso).
                try (Statement st=c.createStatement();ResultSet r=st.executeQuery("SELECT COUNT(*) FROM dbo.Usuario WITH (TABLOCKX, HOLDLOCK)")) {
                    r.next(); if (r.getInt(1)>0) throw new SecurityException("Ya hay usuarios. Alta inicial bloqueada.");
                }
            }
            byte[] sal=SeguridadClaves.salNueva();
            byte[] hash=SeguridadClaves.derivar(clave,sal,SeguridadClaves.ITERACIONES);
            try(PreparedStatement ps=c.prepareStatement("INSERT INTO dbo.Usuario (IdEmpleado,NombreUsuario,HashClave,Sal,Iteraciones,Perfil) VALUES (?,?,?,?,?,?)")) {
                ps.setInt(1,idEmpleado);ps.setString(2,nombre);ps.setBytes(3,hash);ps.setBytes(4,sal);
                ps.setInt(5,SeguridadClaves.ITERACIONES);ps.setString(6,perfil);ps.executeUpdate();
            }finally {java.util.Arrays.fill(hash,(byte)0);}
            c.commit();
        }catch(Exception ex){c.rollback();throw ex;}
        finally{c.setAutoCommit(ac);db.desconecta();}
    }
}
