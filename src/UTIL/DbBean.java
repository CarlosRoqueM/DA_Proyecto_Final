package UTIL;
import java.sql.*;
import java.util.HashMap;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

public class DbBean {
    String dbURL = System.getProperty("RRHH_DB_URL", valorEnv("RRHH_DB_URL", "jdbc:sqlserver://localhost:1433;databaseName=BD_RRHH"));
    String dbDriver = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    
    private Connection dbCon;
    private String login = System.getProperty("RRHH_DB_USER", valorEnv("RRHH_DB_USER", "sa"));
    private static String claveEnMemoria;
    private String password; 

    private static String valorEnv(String nombre, String defecto) {
        String v = System.getenv(nombre);
        return v == null || v.trim().isEmpty() ? defecto : v;
    }

    private static synchronized String obtenerClaveSql() {
        String propiedad = System.getProperty("RRHH_DB_PASSWORD");
        if (propiedad != null && !propiedad.isEmpty()) return propiedad;
        String ambiente = System.getenv("RRHH_DB_PASSWORD");
        if (ambiente != null && !ambiente.isEmpty()) return ambiente;
        if (claveEnMemoria == null) {
            javax.swing.JPasswordField campo = new javax.swing.JPasswordField(20);
            int opcion = javax.swing.JOptionPane.showConfirmDialog(null, campo,
                "Clave SQL Server (BD_RRHH) - no se guarda en el proyecto",
                javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.QUESTION_MESSAGE);
            if (opcion == javax.swing.JOptionPane.OK_OPTION) {
                char[] c = campo.getPassword();
                claveEnMemoria = new String(c);
                java.util.Arrays.fill(c,'\0');
            }
        }
        return claveEnMemoria;
    }

    public DbBean() {
        this.password = obtenerClaveSql();
        // La conexión se abre de forma perezosa al ejecutar conecta().
    }
    
    public Connection getConexion() {
        return this.dbCon;
    }

    public boolean conecta(){
        try{
            if(this.dbCon != null && !this.dbCon.isClosed()){
                return true;
            }
        }catch(SQLException ex){
        }
        try{
            Class.forName(this.dbDriver);
        }catch(java.lang.ClassNotFoundException e){
            System.out.println("Error en clase");
            return false;
        }
        if (this.password == null) return false;
        try{
            this.dbCon = DriverManager.getConnection(this.dbURL, this.login, this.password);
        }catch(SQLException ex){
            System.out.println("No hay conexion al servidor");
            return false;
        }
        return true;
    }
    
    public void connectRep(String ruta, HashMap m, boolean sw)throws SQLException, JRException{
        conecta();
        JasperReport reporte = null;
        JasperPrint imp;
        reporte = (JasperReport) JRLoader.loadObjectFromFile(ruta);
        if(sw == false){
            imp = JasperFillManager.fillReport(reporte, null, dbCon);
        }else{
            imp = JasperFillManager.fillReport(reporte, m, dbCon);
        }
        JasperViewer ver = new JasperViewer(imp, false);
        ver.setTitle("Reporte");
        ver.setVisible(true);                
    }
    public void desconecta()throws SQLException{
        if(this.dbCon != null){
            this.dbCon.close();
        }
    }
    
    public ResultSet resultadoSQL(String sql)throws SQLException{
        Statement s = this.dbCon.createStatement();
        ResultSet r = s.executeQuery(sql);
        if(r==null){
            return null;
        }else{
            return r;
        }
    }
    public int ejecutaSQL(String sql)throws SQLException{
        Statement s = this.dbCon.createStatement();
        try {
            return s.executeUpdate(sql);
        } finally {
            s.close();
        }
    }
    public void cerrarTransaccion(ResultSet rst) {
        if (rst == null) {
            return;
        }
        try{
            java.sql.Statement sentencia = rst.getStatement();
            try {
                rst.close();
            } finally {
                sentencia.close();
            }
        }catch(SQLException ex){
            ex.printStackTrace();
        }
    }
}
