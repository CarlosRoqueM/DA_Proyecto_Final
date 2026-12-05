package DAO;

import BEAN.Contrato;
import UTIL.DbBean;
import java.sql.ResultSet;
import java.util.Vector;

/**
 * Acceso a la tabla dbo.Contrato de BD_RRHH.
 * Contrato depende de 6 tablas (FK): Empleado, Area, Cargo, Rol, TipoContrato y Estado.
 * Restricciones de la BD que se respetan antes de grabar:
 *   CK_Contrato_Fechas: Fech_Fin IS NULL OR Fech_Fin >= Fech_Ini
 *   CK_Contrato_Sueldo: sueldo >= 0
 */
public class ContratoDAO {

    public ContratoDAO(){
    }

    // Lista los contratos con las descripciones de sus tablas relacionadas.
    // cad filtra por apellidos o nombres del empleado.
    public Vector<Contrato> listaContratos(String cad)throws java.sql.SQLException{
        DbBean db = new DbBean();
        Vector<Contrato> lista = new Vector<Contrato>();
        String sql;
        sql = "select c.IdContrato, c.IdEmpleado, c.IdArea, convert(varchar(10), c.Fech_Ini, 23) as Fech_Ini, "
            + "convert(varchar(10), c.Fech_Fin, 23) as Fech_Fin, c.IdCargo, c.IdRol, c.sueldo, "
            + "isnull(c.IdTipContrato, 0) as IdTipContrato, isnull(c.IdEstado, 0) as IdEstado, "
            + "e.Apellidos + ', ' + isnull(e.Nombres, '') as Empleado, a.DescArea, ca.DescArea as DescCargo, r.DescRol, "
            + "isnull(t.DescTipContrato, '') as DescTipContrato, isnull(es.DescEstado, '') as DescEstado "
            + "from dbo.Contrato c "
            + "inner join dbo.Empleado e on e.IdEmpleado = c.IdEmpleado "
            + "inner join dbo.Area a on a.IdArea = c.IdArea "
            + "inner join dbo.Cargo ca on ca.IdCargo = c.IdCargo "
            + "inner join dbo.Rol r on r.IdRol = c.IdRol "
            + "left join dbo.TipoContrato t on t.IdTipContrato = c.IdTipContrato "
            + "left join dbo.Estado es on es.IdEstado = c.IdEstado ";
        if(!cad.isEmpty()){
            sql = sql + "where e.Apellidos like N'"+ cad.replace("'", "''") +"%' or e.Nombres like N'"+ cad.replace("'", "''") +"%' ";
        }
        sql = sql + "order by c.IdContrato desc";
        try{
            if(!db.conecta()){
                throw new java.sql.SQLException("No se pudo conectar a BD_RRHH.");
            }
            ResultSet rst = db.resultadoSQL(sql);
            while(rst.next()){
                Contrato con = new Contrato();
                con.setIdContrato(rst.getInt(1));
                con.setIdEmpleado(rst.getInt(2));
                con.setIdArea(rst.getInt(3));
                con.setFechIni(rst.getString(4));
                con.setFechFin(rst.getString(5) == null ? "" : rst.getString(5));
                con.setIdCargo(rst.getInt(6));
                con.setIdRol(rst.getInt(7));
                con.setSueldo(rst.getDouble(8));
                con.setIdTipContrato(rst.getInt(9));
                con.setIdEstado(rst.getInt(10));
                con.setNombEmpleado(rst.getString(11));
                con.setDescArea(rst.getString(12));
                con.setDescCargo(rst.getString(13));
                con.setDescRol(rst.getString(14));
                con.setDescTipContrato(rst.getString(15));
                con.setDescEstado(rst.getString(16));
                lista.addElement(con);
            }
            rst.close();
        }catch(java.sql.SQLException e){
            e.printStackTrace();
            throw e;
        }finally{
            db.desconecta();
        }
        return lista;
    }

    public void insertaContrato(Contrato con)throws java.sql.SQLException{
        DbBean db = new DbBean();
        String sql;
        sql = "insert into dbo.Contrato (IdEmpleado, IdArea, Fech_Ini, Fech_Fin, IdCargo, IdRol, sueldo, IdTipContrato, IdEstado) values (";
        sql = sql + con.getIdEmpleado() +", "+ con.getIdArea() +", "
                  + fecha(con.getFechIni()) +", "+ fecha(con.getFechFin()) +", "
                  + con.getIdCargo() +", "+ con.getIdRol() +", "+ monto(con.getSueldo()) +", "
                  + idOpcional(con.getIdTipContrato()) +", "+ idOpcional(con.getIdEstado()) +")";
        try{
            if(!db.conecta()){
                throw new java.sql.SQLException("No se pudo conectar a BD_RRHH.");
            }
            db.ejecutaSQL(sql);
        }catch(java.sql.SQLException e){
            e.printStackTrace();
            throw e;
        }finally{
            db.desconecta();
        }
    }

    public void actualizaContrato(Contrato con)throws java.sql.SQLException{
        DbBean db = new DbBean();
        String sql;
        sql = "update dbo.Contrato set ";
        sql = sql + "IdEmpleado = "+ con.getIdEmpleado() +", "
                  + "IdArea = "+ con.getIdArea() +", "
                  + "Fech_Ini = "+ fecha(con.getFechIni()) +", "
                  + "Fech_Fin = "+ fecha(con.getFechFin()) +", "
                  + "IdCargo = "+ con.getIdCargo() +", "
                  + "IdRol = "+ con.getIdRol() +", "
                  + "sueldo = "+ monto(con.getSueldo()) +", "
                  + "IdTipContrato = "+ idOpcional(con.getIdTipContrato()) +", "
                  + "IdEstado = "+ idOpcional(con.getIdEstado());
        sql = sql + " where IdContrato = "+ con.getIdContrato();
        try{
            if(!db.conecta()){
                throw new java.sql.SQLException("No se pudo conectar a BD_RRHH.");
            }
            if(db.ejecutaSQL(sql)==0){
                throw new java.sql.SQLException("El contrato no existe.");
            }
        }catch(java.sql.SQLException e){
            e.printStackTrace();
            throw e;
        }finally{
            db.desconecta();
        }
    }

    // Ninguna tabla de BD_RRHH tiene FK hacia Contrato, por eso se puede eliminar directamente.
    public void eliminaContrato(int idContrato)throws java.sql.SQLException{
        DbBean db = new DbBean();
        String sql = "delete from dbo.Contrato where IdContrato = "+ idContrato;
        try{
            if(!db.conecta()){
                throw new java.sql.SQLException("No se pudo conectar a BD_RRHH.");
            }
            if(db.ejecutaSQL(sql)==0){
                throw new java.sql.SQLException("El contrato no existe.");
            }
        }catch(java.sql.SQLException e){
            e.printStackTrace();
            throw e;
        }finally{
            db.desconecta();
        }
    }

    // Busca otro contrato del mismo empleado cuyas fechas se crucen con las del contrato que se quiere grabar.
    // Un contrato sin Fech_Fin se considera abierto (sigue vigente).
    // Devuelve "" si no hay cruce, o un texto con el contrato que se cruza.
    // idContrato = 0 al insertar; al actualizar se excluye el propio contrato.
    public String contratoCruzado(int idEmpleado, String fechIni, String fechFin, int idContrato)throws java.sql.SQLException{
        DbBean db = new DbBean();
        String res = "";
        String finNuevo;
        if(fechFin == null || fechFin.isEmpty()){
            finNuevo = fecha("9999-12-31");   // contrato nuevo sin fecha fin = abierto
        }else{
            finNuevo = fecha(fechFin);
        }
        String sql;
        sql = "select top 1 IdContrato, convert(varchar(10), Fech_Ini, 23), isnull(convert(varchar(20), Fech_Fin, 23), 'sin fecha fin') "
            + "from dbo.Contrato "
            + "where IdEmpleado = "+ idEmpleado +" and IdContrato <> "+ idContrato +" "
            + "and Fech_Ini <= "+ finNuevo +" "
            + "and isnull(Fech_Fin, "+ fecha("9999-12-31") +") >= "+ fecha(fechIni) +" "
            + "order by Fech_Ini desc";
        try{
            if(!db.conecta()){
                throw new java.sql.SQLException("No se pudo conectar a BD_RRHH.");
            }
            ResultSet rst = db.resultadoSQL(sql);
            if(rst.next()){
                res = "Contrato N° "+ rst.getInt(1) +" (del "+ rst.getString(2) +" al "+ rst.getString(3) +")";
            }
            rst.close();
        }catch(java.sql.SQLException e){
            e.printStackTrace();
            throw e;
        }finally{
            db.desconecta();
        }
        return res;
    }

    // ---------- Listas para llenar los combos (tablas de las que depende Contrato) ----------

    public Vector<Vector> listaEmpleados()throws java.sql.SQLException{
        return listaCombo("select IdEmpleado, Apellidos + ', ' + isnull(Nombres, '') from dbo.Empleado order by Apellidos, Nombres");
    }

    public Vector<Vector> listaAreas()throws java.sql.SQLException{
        return listaCombo("select IdArea, DescArea + isnull(' - ' + DescSubArea, '') from dbo.Area order by DescArea, DescSubArea");
    }

    public Vector<Vector> listaCargos()throws java.sql.SQLException{
        // En BD_RRHH la descripcion del cargo esta en la columna Cargo.DescArea
        return listaCombo("select IdCargo, DescArea from dbo.Cargo order by IdCargo");
    }

    public Vector<Vector> listaTiposContrato()throws java.sql.SQLException{
        return listaCombo("select IdTipContrato, DescTipContrato from dbo.TipoContrato order by DescTipContrato");
    }

    public Vector<Vector> listaEstados()throws java.sql.SQLException{
        return listaCombo("select IdEstado, DescEstado from dbo.Estado order by IdEstado");
    }

    // Rol trae tambien el sueldo, para proponerlo en el formulario: [IdRol, DescRol, Sueldo]
    public Vector<Vector> listaRoles()throws java.sql.SQLException{
        DbBean db = new DbBean();
        Vector<Vector> lista = new Vector<Vector>();
        String sql = "select IdRol, DescRol, isnull(Sueldo, 0) from dbo.Rol order by DescRol";
        try{
            if(!db.conecta()){
                throw new java.sql.SQLException("No se pudo conectar a BD_RRHH.");
            }
            ResultSet rst = db.resultadoSQL(sql);
            while(rst.next()){
                Vector vec = new Vector();
                vec.addElement(rst.getInt(1));
                vec.addElement(rst.getString(2));
                vec.addElement(rst.getDouble(3));
                lista.addElement(vec);
            }
            rst.close();
        }catch(java.sql.SQLException e){
            e.printStackTrace();
            throw e;
        }finally{
            db.desconecta();
        }
        return lista;
    }

    // Ejecuta un select de 2 columnas (id, descripcion) y lo devuelve como Vector de [id, descripcion]
    private Vector<Vector> listaCombo(String sql)throws java.sql.SQLException{
        DbBean db = new DbBean();
        Vector<Vector> lista = new Vector<Vector>();
        try{
            if(!db.conecta()){
                throw new java.sql.SQLException("No se pudo conectar a BD_RRHH.");
            }
            ResultSet rst = db.resultadoSQL(sql);
            while(rst.next()){
                Vector vec = new Vector();
                vec.addElement(rst.getInt(1));
                vec.addElement(rst.getString(2));
                lista.addElement(vec);
            }
            rst.close();
        }catch(java.sql.SQLException e){
            e.printStackTrace();
            throw e;
        }finally{
            db.desconecta();
        }
        return lista;
    }

    // Fecha para SQL Server: "" -> NULL, "2026-11-18" -> convert(date, N'2026-11-18', 23)
    private String fecha(String f){
        if(f == null || f.isEmpty()){
            return "NULL";
        }
        return "convert(date, N'"+ f.replace("'", "''") +"', 23)";
    }

    // Sueldo con punto decimal y sin notacion cientifica: 4200.5 -> 4200.50
    private String monto(double m){
        return java.math.BigDecimal.valueOf(m).setScale(2, java.math.RoundingMode.HALF_UP).toPlainString();
    }

    // FK opcional: 0 -> NULL
    private String idOpcional(int id){
        if(id <= 0){
            return "NULL";
        }
        return ""+ id;
    }
}
