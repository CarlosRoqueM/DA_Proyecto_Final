package BEAN;

public class Contrato {
    private int idContrato;
    private int idEmpleado;
    private int idArea;
    private String fechIni;       // yyyy-MM-dd
    private String fechFin;       // yyyy-MM-dd o "" (sin fecha fin)
    private int idCargo;
    private int idRol;
    private double sueldo;
    private int idTipContrato;    // 0 = sin tipo (NULL en la BD)
    private int idEstado;         // 0 = sin estado (NULL en la BD)

    // Descripciones (solo para mostrar en la tabla del formulario)
    private String nombEmpleado;
    private String descArea;
    private String descCargo;
    private String descRol;
    private String descTipContrato;
    private String descEstado;

    public Contrato() {
    }

    public Contrato(int idContrato, int idEmpleado, int idArea, String fechIni, String fechFin, int idCargo, int idRol, double sueldo, int idTipContrato, int idEstado) {
        this.idContrato = idContrato;
        this.idEmpleado = idEmpleado;
        this.idArea = idArea;
        this.fechIni = fechIni;
        this.fechFin = fechFin;
        this.idCargo = idCargo;
        this.idRol = idRol;
        this.sueldo = sueldo;
        this.idTipContrato = idTipContrato;
        this.idEstado = idEstado;
    }

    public int getIdContrato() {
        return idContrato;
    }

    public void setIdContrato(int idContrato) {
        this.idContrato = idContrato;
    }

    public int getIdEmpleado() {
        return idEmpleado;
    }

    public void setIdEmpleado(int idEmpleado) {
        this.idEmpleado = idEmpleado;
    }

    public int getIdArea() {
        return idArea;
    }

    public void setIdArea(int idArea) {
        this.idArea = idArea;
    }

    public String getFechIni() {
        return fechIni;
    }

    public void setFechIni(String fechIni) {
        this.fechIni = fechIni;
    }

    public String getFechFin() {
        return fechFin;
    }

    public void setFechFin(String fechFin) {
        this.fechFin = fechFin;
    }

    public int getIdCargo() {
        return idCargo;
    }

    public void setIdCargo(int idCargo) {
        this.idCargo = idCargo;
    }

    public int getIdRol() {
        return idRol;
    }

    public void setIdRol(int idRol) {
        this.idRol = idRol;
    }

    public double getSueldo() {
        return sueldo;
    }

    public void setSueldo(double sueldo) {
        this.sueldo = sueldo;
    }

    public int getIdTipContrato() {
        return idTipContrato;
    }

    public void setIdTipContrato(int idTipContrato) {
        this.idTipContrato = idTipContrato;
    }

    public int getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(int idEstado) {
        this.idEstado = idEstado;
    }

    public String getNombEmpleado() {
        return nombEmpleado;
    }

    public void setNombEmpleado(String nombEmpleado) {
        this.nombEmpleado = nombEmpleado;
    }

    public String getDescArea() {
        return descArea;
    }

    public void setDescArea(String descArea) {
        this.descArea = descArea;
    }

    public String getDescCargo() {
        return descCargo;
    }

    public void setDescCargo(String descCargo) {
        this.descCargo = descCargo;
    }

    public String getDescRol() {
        return descRol;
    }

    public void setDescRol(String descRol) {
        this.descRol = descRol;
    }

    public String getDescTipContrato() {
        return descTipContrato;
    }

    public void setDescTipContrato(String descTipContrato) {
        this.descTipContrato = descTipContrato;
    }

    public String getDescEstado() {
        return descEstado;
    }

    public void setDescEstado(String descEstado) {
        this.descEstado = descEstado;
    }
}
