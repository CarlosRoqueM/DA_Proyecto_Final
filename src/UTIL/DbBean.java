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
    private static final String ARCHIVO_CONFIG = "db.properties";

    private final String dbDriver = "com.microsoft.sqlserver.jdbc.SQLServerDriver";
    private final String dbURL;
    private final String login;
    private final String password;
    private Connection dbCon;

    public DbBean() {
        java.util.Properties config = cargarConfig();
        this.dbURL = obligatorio(config, "db.url");
        this.login = obligatorio(config, "db.user");
        this.password = obligatorio(config, "db.password");
    }

    /** Lee db.properties */
    private static java.util.Properties cargarConfig() {
        java.io.File archivo = new java.io.File(ARCHIVO_CONFIG);
        if (!archivo.isFile()) archivo = new java.io.File("..", ARCHIVO_CONFIG);
        java.util.Properties config = new java.util.Properties();
        try (java.io.Reader lector = new java.io.InputStreamReader(
                new java.io.FileInputStream(archivo), java.nio.charset.StandardCharsets.UTF_8)) {
            config.load(lector);
        } catch (java.io.IOException ex) {
            throw error("No se pudo leer " + ARCHIVO_CONFIG
                    + ". Copie db.properties.example como db.properties y complételo.");
        }
        return config;
    }

    private static String obligatorio(java.util.Properties config, String clave) {
        String v = config.getProperty(clave);
        if (v == null || v.trim().isEmpty()) {
            throw error("Falta el valor de " + clave + " en " + ARCHIVO_CONFIG);
        }
        return v.trim();
    }

    private static IllegalStateException error(String mensaje) {
        System.out.println(mensaje);
        if (!java.awt.GraphicsEnvironment.isHeadless()) {
            javax.swing.JOptionPane.showMessageDialog(null, mensaje,
                    "Configuración de base de datos", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return new IllegalStateException(mensaje);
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
    
    /** Abre la conexión si el DAO no llamó antes a conecta(). */
    private void asegurarConexion() throws SQLException {
        if (this.dbCon == null && !conecta()) {
            throw new SQLException("No se pudo conectar a SQL Server.");
        }
    }

    public ResultSet resultadoSQL(String sql)throws SQLException{
        asegurarConexion();
        Statement s = this.dbCon.createStatement();
        ResultSet r = s.executeQuery(sql);
        if(r==null){
            return null;
        }else{
            return r;
        }
    }
    public int ejecutaSQL(String sql)throws SQLException{
        asegurarConexion();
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
