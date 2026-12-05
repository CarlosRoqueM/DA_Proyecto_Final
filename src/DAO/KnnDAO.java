package DAO;
import UTIL.DbBean;
import UTIL.ModeloKnn;
import java.sql.*;
import java.util.*;
/** Dataset supervisado: contratos existentes como etiquetas de rol; datos NO demográficos. */
public class KnnDAO {
    public List<ModeloKnn.Ejemplo> obtenerMuestras() throws SQLException {
        List<ModeloKnn.Ejemplo> lista=new ArrayList<ModeloKnn.Ejemplo>();
        String sql="SELECT c.IdRol, r.DescRol, "
          + "(SELECT COUNT(*) FROM dbo.HabilEmpleado h WHERE h.IdEmpleado=c.IdEmpleado) AS Habilidades, "
          + "CASE WHEN DATEDIFF(month, c.Fech_Ini, ISNULL(c.Fech_Fin, GETDATE())) < 0 THEN 0 "
          + "ELSE DATEDIFF(month, c.Fech_Ini, ISNULL(c.Fech_Fin, GETDATE())) END AS Meses, "
          + "(SELECT COUNT(*) FROM dbo.Contrato c2 WHERE c2.IdEmpleado=c.IdEmpleado AND c2.IdContrato<c.IdContrato) AS Previos "
          + "FROM dbo.Contrato c INNER JOIN dbo.Rol r ON r.IdRol=c.IdRol "
          + "WHERE c.Fech_Ini IS NOT NULL AND c.IdRol IS NOT NULL";
        DbBean db=new DbBean();
        if(!db.conecta())throw new SQLException("No se pudo conectar a BD_RRHH");
        try(Statement st=db.getConexion().createStatement();ResultSet rs=st.executeQuery(sql)) {
            while(rs.next())lista.add(new ModeloKnn.Ejemplo(new double[]{rs.getInt("Habilidades"),rs.getInt("Meses"),rs.getInt("Previos")},
                    rs.getInt("IdRol"),rs.getString("DescRol")));
        }finally {db.desconecta();}
        return lista;
    }
}
