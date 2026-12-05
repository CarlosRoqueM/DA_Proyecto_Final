package UI;

import BEAN.Contrato;
import DAO.ContratoDAO;
import UTIL.Calendario;
import java.util.Vector;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;

/**
 * Punto 5 del proyecto: formulario de registro de contratos (tabla dbo.Contrato).
 * Las fechas se eligen con el calendario (UTIL.Calendario); no se escriben a mano.
 */
public class FrmContrato extends javax.swing.JInternalFrame {
    private int idContrato;
    private ContratoDAO conDao;
    private DefaultTableModel dtm;
    private Vector<Contrato> listaContratos;
    private Vector<Vector> listaEmpleados;
    private Vector<Vector> listaAreas;
    private Vector<Vector> listaCargos;
    private Vector<Vector> listaRoles;
    private Vector<Vector> listaTipos;
    private Vector<Vector> listaEstados;

    private Calendario cal;
    private String campoFecha;   // "INI" = se esta eligiendo Fecha inicio, "FIN" = Fecha fin

    public FrmContrato() {
        initComponents();
        conDao = new ContratoDAO();
        dtm = (DefaultTableModel)this.tblContratos.getModel();

        // Calendario dentro del formulario
        cal = new Calendario();
        this.pnlCalendario.setBorder(javax.swing.BorderFactory.createEtchedBorder());
        this.pnlCalendario.add(cal, java.awt.BorderLayout.CENTER);
        cal.addPropertyChangeListener("fecha", evt -> fechaElegida());
        this.lblAviso.setForeground(java.awt.Color.RED);

        // Ancho de columnas de la tabla
        int[] anchos = {35, 170, 150, 80, 140, 80, 80, 70, 140, 75};
        for(int i=0;i<anchos.length;i++){
            this.tblContratos.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }

        llenaCmbEmpleado();
        configuraBuscadorEmpleado();   // permite escribir el nombre del empleado
        llenaCmbArea();
        llenaCmbCargo();
        llenaCmbRol();
        llenaCmbTipContrato();
        llenaCmbEstado();

        limpia();
        llenaTblContratos("");
    }

    private void llenaTblContratos(String cad){
        try{
            listaContratos = conDao.listaContratos(cad);
            dtm.setRowCount(0);
            for(int i=0;i<listaContratos.size();i++){
                Vector vec = new Vector();
                vec.addElement(listaContratos.get(i).getIdContrato());
                vec.addElement(listaContratos.get(i).getNombEmpleado());
                vec.addElement(listaContratos.get(i).getDescArea());
                vec.addElement(listaContratos.get(i).getDescCargo());
                vec.addElement(listaContratos.get(i).getDescRol());
                vec.addElement(listaContratos.get(i).getFechIni());
                vec.addElement(listaContratos.get(i).getFechFin());
                vec.addElement(String.format(java.util.Locale.US, "%.2f", listaContratos.get(i).getSueldo()));
                vec.addElement(listaContratos.get(i).getDescTipContrato());
                vec.addElement(listaContratos.get(i).getDescEstado());
                dtm.addRow(vec);
            }
        }catch(java.sql.SQLException e){
            e.printStackTrace();
            listaContratos = new Vector<Contrato>();
            JOptionPane.showMessageDialog(this, "No se pudo listar Contratos.");
        }
    }

    // ---------- Combos: se llenan desde las tablas de las que depende Contrato ----------

    private void llenaCombo(JComboBox cmb, Vector<Vector> lista){
        cmb.removeAllItems();
        cmb.addItem("");
        for(int i=0;i<lista.size();i++){
            cmb.addItem(lista.get(i).get(0).toString() +" - "+ lista.get(i).get(1).toString());
        }
    }

    private void llenaCmbEmpleado(){
        try{
            this.listaEmpleados = conDao.listaEmpleados();
        }catch(java.sql.SQLException e){
            this.listaEmpleados = new Vector<Vector>();
            JOptionPane.showMessageDialog(this, "No se pudo cargar Empleado.");
        }
        llenaCombo(this.cmbEmpleado, this.listaEmpleados);
    }

    private void llenaCmbArea(){
        try{
            this.listaAreas = conDao.listaAreas();
        }catch(java.sql.SQLException e){
            this.listaAreas = new Vector<Vector>();
            JOptionPane.showMessageDialog(this, "No se pudo cargar Área.");
        }
        llenaCombo(this.cmbArea, this.listaAreas);
    }

    private void llenaCmbCargo(){
        try{
            this.listaCargos = conDao.listaCargos();
        }catch(java.sql.SQLException e){
            this.listaCargos = new Vector<Vector>();
            JOptionPane.showMessageDialog(this, "No se pudo cargar Cargo.");
        }
        llenaCombo(this.cmbCargo, this.listaCargos);
    }

    private void llenaCmbRol(){
        try{
            this.listaRoles = conDao.listaRoles();
        }catch(java.sql.SQLException e){
            this.listaRoles = new Vector<Vector>();
            JOptionPane.showMessageDialog(this, "No se pudo cargar Rol.");
        }
        llenaCombo(this.cmbRol, this.listaRoles);
    }

    private void llenaCmbTipContrato(){
        try{
            this.listaTipos = conDao.listaTiposContrato();
        }catch(java.sql.SQLException e){
            this.listaTipos = new Vector<Vector>();
            JOptionPane.showMessageDialog(this, "No se pudo cargar Tipo de contrato.");
        }
        llenaCombo(this.cmbTipContrato, this.listaTipos);
    }

    private void llenaCmbEstado(){
        try{
            this.listaEstados = conDao.listaEstados();
        }catch(java.sql.SQLException e){
            this.listaEstados = new Vector<Vector>();
            JOptionPane.showMessageDialog(this, "No se pudo cargar Estado.");
        }
        llenaCombo(this.cmbEstado, this.listaEstados);
    }

    // Id del elemento elegido en el combo (0 si no eligio nada)
    private int idCombo(JComboBox cmb, Vector<Vector> lista){
        if(cmb.getSelectedIndex()<=0){
            return 0;
        }
        return Integer.parseInt(lista.get(cmb.getSelectedIndex()-1).get(0).toString());
    }

    // Selecciona en el combo el elemento con ese id
    private void seleccionaCombo(JComboBox cmb, Vector<Vector> lista, int id){
        cmb.setSelectedIndex(0);
        for(int i=0;i<lista.size();i++){
            if(Integer.parseInt(lista.get(i).get(0).toString()) == id){
                cmb.setSelectedIndex(i+1);
            }
        }
    }

    // ---------- Escribir el nombre del empleado en el combo ----------

    // Hace que el combo de Empleado acepte texto y filtre la lista mientras se escribe.
    private void configuraBuscadorEmpleado(){
        this.cmbEmpleado.setEditable(true);
        final javax.swing.JTextField txtEditor = (javax.swing.JTextField)this.cmbEmpleado.getEditor().getEditorComponent();
        txtEditor.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                int k = evt.getKeyCode();
                // Las flechas, Enter y Escape sirven para moverse por la lista, no para filtrar
                if(k == java.awt.event.KeyEvent.VK_UP || k == java.awt.event.KeyEvent.VK_DOWN
                        || k == java.awt.event.KeyEvent.VK_ENTER || k == java.awt.event.KeyEvent.VK_ESCAPE
                        || k == java.awt.event.KeyEvent.VK_LEFT || k == java.awt.event.KeyEvent.VK_RIGHT){
                    return;
                }
                filtraEmpleados(txtEditor.getText());
            }
        });
    }

    // Deja en el combo solo los empleados que contienen el texto escrito (sin importar mayusculas ni tildes)
    private void filtraEmpleados(String texto){
        String buscado = sinTildes(texto.trim());
        javax.swing.DefaultComboBoxModel modelo = new javax.swing.DefaultComboBoxModel();
        for(int i=0;i<this.listaEmpleados.size();i++){
            String item = this.listaEmpleados.get(i).get(0).toString() +" - "+ this.listaEmpleados.get(i).get(1).toString();
            if(buscado.isEmpty() || sinTildes(item).contains(buscado)){
                modelo.addElement(item);
            }
        }
        modelo.setSelectedItem(texto);        // conserva lo que el usuario escribio
        this.cmbEmpleado.setModel(modelo);
        javax.swing.JTextField txtEditor = (javax.swing.JTextField)this.cmbEmpleado.getEditor().getEditorComponent();
        txtEditor.setCaretPosition(txtEditor.getText().length());   // cursor al final
        if(modelo.getSize() > 0 && this.cmbEmpleado.isShowing()){
            this.cmbEmpleado.showPopup();     // muestra las coincidencias
        }else{
            this.cmbEmpleado.hidePopup();
        }
    }

    // "Pérez" -> "perez": para que buscar "perez" o "PEREZ" encuentre "Pérez"
    private String sinTildes(String s){
        String n = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD);
        return n.replaceAll("\\p{M}", "").toLowerCase();
    }

    // Devuelve el IdEmpleado del texto que quedo en el combo, o 0 si no corresponde a ningun empleado.
    // Acepta "12 - Quispe Rojas, Ana" (elegido de la lista) o "Quispe Rojas, Ana" (escrito completo).
    private int idEmpleadoElegido(){
        Object item = this.cmbEmpleado.getEditor().getItem();
        String texto = (item == null) ? "" : item.toString().trim();
        for(int i=0;i<this.listaEmpleados.size();i++){
            String id = this.listaEmpleados.get(i).get(0).toString();
            String nombre = this.listaEmpleados.get(i).get(1).toString();
            if(texto.equals(id +" - "+ nombre) || texto.equalsIgnoreCase(nombre)){
                return Integer.parseInt(id);
            }
        }
        return 0;
    }

    // ---------- Manejo de fechas con el calendario ----------

    // Indica a que campo va la fecha que se elija en el calendario
    private void eligeCampoFecha(String campo){
        this.campoFecha = campo;
        if(campo.equals("INI")){
            this.lblEligiendo.setText("Eligiendo: Fecha inicio");
            this.cal.setFecha(this.txtFechIni.getText());
        }else{
            this.lblEligiendo.setText("Eligiendo: Fecha fin");
            this.cal.setFecha(this.txtFechFin.getText());
        }
    }

    // Se ejecuta cuando el usuario elige un dia (o "Hoy" / "Sin fecha") en el calendario
    private void fechaElegida(){
        String f = this.cal.getFecha();
        if(this.campoFecha.equals("INI")){
            if(f.isEmpty()){
                JOptionPane.showMessageDialog(this, "La fecha de inicio es obligatoria.");
                this.cal.setFecha(this.txtFechIni.getText());
                return;
            }
            this.txtFechIni.setText(f);
        }else{
            this.txtFechFin.setText(f);
        }
        revisaFechas();
    }

    // Aviso en rojo debajo del calendario (regla CK_Contrato_Fechas de la BD)
    private boolean revisaFechas(){
        String ini = this.txtFechIni.getText();
        String fin = this.txtFechFin.getText();
        if(!ini.isEmpty() && !fin.isEmpty() && fin.compareTo(ini) < 0){
            this.lblAviso.setText("<html>La fecha fin no puede ser anterior a la fecha inicio.</html>");
            return false;
        }
        this.lblAviso.setText("");
        return true;
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTitulo = new javax.swing.JLabel();
        lblIdContrato = new javax.swing.JLabel();
        txtIdContrato = new javax.swing.JTextField();
        lblEmpleado = new javax.swing.JLabel();
        cmbEmpleado = new javax.swing.JComboBox();
        lblArea = new javax.swing.JLabel();
        cmbArea = new javax.swing.JComboBox();
        lblCargo = new javax.swing.JLabel();
        cmbCargo = new javax.swing.JComboBox();
        lblRol = new javax.swing.JLabel();
        cmbRol = new javax.swing.JComboBox();
        lblSueldo = new javax.swing.JLabel();
        txtSueldo = new javax.swing.JTextField();
        lblTipContrato = new javax.swing.JLabel();
        cmbTipContrato = new javax.swing.JComboBox();
        lblEstado = new javax.swing.JLabel();
        cmbEstado = new javax.swing.JComboBox();
        lblFechIni = new javax.swing.JLabel();
        txtFechIni = new javax.swing.JTextField();
        btnCalIni = new javax.swing.JButton();
        lblFechFin = new javax.swing.JLabel();
        txtFechFin = new javax.swing.JTextField();
        btnCalFin = new javax.swing.JButton();
        lblEligiendo = new javax.swing.JLabel();
        lblAviso = new javax.swing.JLabel();
        lblBuscar = new javax.swing.JLabel();
        txtBuscar = new javax.swing.JTextField();
        btnGrabar = new javax.swing.JButton();
        btnLimpiar = new javax.swing.JButton();
        btnEliminar = new javax.swing.JButton();
        btnSalir = new javax.swing.JButton();
        pnlCalendario = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblContratos = new javax.swing.JTable();

        setClosable(true);
        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Registro de Contratos - BD_RRHH");
        getContentPane().setLayout(null);

        lblTitulo.setText("REGISTRO DE CONTRATOS");
        getContentPane().add(lblTitulo);
        lblTitulo.setBounds(20, 15, 600, 25);

        lblIdContrato.setText("N° contrato");
        getContentPane().add(lblIdContrato);
        lblIdContrato.setBounds(20, 55, 110, 25);

        txtIdContrato.setEnabled(false);
        getContentPane().add(txtIdContrato);
        txtIdContrato.setBounds(135, 55, 240, 25);

        lblEmpleado.setText("Empleado");
        getContentPane().add(lblEmpleado);
        lblEmpleado.setBounds(20, 90, 110, 25);

        getContentPane().add(cmbEmpleado);
        cmbEmpleado.setBounds(135, 90, 240, 25);

        lblArea.setText("Área");
        getContentPane().add(lblArea);
        lblArea.setBounds(20, 125, 110, 25);

        getContentPane().add(cmbArea);
        cmbArea.setBounds(135, 125, 240, 25);

        lblCargo.setText("Cargo");
        getContentPane().add(lblCargo);
        lblCargo.setBounds(20, 160, 110, 25);

        getContentPane().add(cmbCargo);
        cmbCargo.setBounds(135, 160, 240, 25);

        lblRol.setText("Rol");
        getContentPane().add(lblRol);
        lblRol.setBounds(20, 195, 110, 25);

        cmbRol.addItemListener(this::cmbRolItemStateChanged);
        getContentPane().add(cmbRol);
        cmbRol.setBounds(135, 195, 240, 25);

        lblSueldo.setText("Sueldo (S/)");
        getContentPane().add(lblSueldo);
        lblSueldo.setBounds(20, 230, 110, 25);

        getContentPane().add(txtSueldo);
        txtSueldo.setBounds(135, 230, 240, 25);

        lblTipContrato.setText("Tipo contrato");
        getContentPane().add(lblTipContrato);
        lblTipContrato.setBounds(20, 265, 110, 25);

        getContentPane().add(cmbTipContrato);
        cmbTipContrato.setBounds(135, 265, 240, 25);

        lblEstado.setText("Estado");
        getContentPane().add(lblEstado);
        lblEstado.setBounds(20, 300, 110, 25);

        getContentPane().add(cmbEstado);
        cmbEstado.setBounds(135, 300, 240, 25);

        lblFechIni.setText("Fecha inicio");
        getContentPane().add(lblFechIni);
        lblFechIni.setBounds(20, 335, 110, 25);

        txtFechIni.setEditable(false);
        getContentPane().add(txtFechIni);
        txtFechIni.setBounds(135, 335, 195, 25);

        btnCalIni.setText("▼");
        btnCalIni.setToolTipText("Elegir fecha de inicio en el calendario");
        btnCalIni.addActionListener(this::btnCalIniActionPerformed);
        getContentPane().add(btnCalIni);
        btnCalIni.setBounds(335, 335, 40, 25);

        lblFechFin.setText("Fecha fin");
        getContentPane().add(lblFechFin);
        lblFechFin.setBounds(20, 370, 110, 25);

        txtFechFin.setEditable(false);
        getContentPane().add(txtFechFin);
        txtFechFin.setBounds(135, 370, 195, 25);

        btnCalFin.setText("▼");
        btnCalFin.setToolTipText("Elegir fecha de fin en el calendario");
        btnCalFin.addActionListener(this::btnCalFinActionPerformed);
        getContentPane().add(btnCalFin);
        btnCalFin.setBounds(335, 370, 40, 25);

        lblEligiendo.setText("Eligiendo: Fecha inicio");
        getContentPane().add(lblEligiendo);
        lblEligiendo.setBounds(400, 55, 270, 25);

        pnlCalendario.setLayout(new java.awt.BorderLayout());
        getContentPane().add(pnlCalendario);
        pnlCalendario.setBounds(400, 90, 270, 250);

        lblAviso.setText("");
        getContentPane().add(lblAviso);
        lblAviso.setBounds(400, 345, 270, 40);

        lblBuscar.setText("Buscar empleado");
        getContentPane().add(lblBuscar);
        lblBuscar.setBounds(695, 55, 110, 25);

        txtBuscar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                txtBuscarKeyReleased(evt);
            }
        });
        getContentPane().add(txtBuscar);
        txtBuscar.setBounds(810, 55, 410, 25);

        tblContratos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "N°", "Empleado", "Área", "Cargo", "Rol", "Fecha inicio", "Fecha fin", "Sueldo", "Tipo contrato", "Estado"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblContratos.setAutoResizeMode(javax.swing.JTable.AUTO_RESIZE_OFF);
        tblContratos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblContratosMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblContratos);

        getContentPane().add(jScrollPane1);
        jScrollPane1.setBounds(695, 90, 525, 330);

        btnGrabar.setText("Grabar");
        btnGrabar.addActionListener(this::btnGrabarActionPerformed);
        getContentPane().add(btnGrabar);
        btnGrabar.setBounds(135, 420, 120, 30);

        btnLimpiar.setText("Limpiar");
        btnLimpiar.addActionListener(this::btnLimpiarActionPerformed);
        getContentPane().add(btnLimpiar);
        btnLimpiar.setBounds(275, 420, 120, 30);

        btnEliminar.setText("Eliminar");
        btnEliminar.addActionListener(this::btnEliminarActionPerformed);
        getContentPane().add(btnEliminar);
        btnEliminar.setBounds(415, 420, 120, 30);

        btnSalir.setText("Salir");
        btnSalir.addActionListener(this::btnSalirActionPerformed);
        getContentPane().add(btnSalir);
        btnSalir.setBounds(555, 420, 120, 30);

        setBounds(0, 0, 1250, 510);
    }// </editor-fold>//GEN-END:initComponents

    private void btnCalIniActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalIniActionPerformed
        eligeCampoFecha("INI");
    }//GEN-LAST:event_btnCalIniActionPerformed

    private void btnCalFinActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCalFinActionPerformed
        eligeCampoFecha("FIN");
    }//GEN-LAST:event_btnCalFinActionPerformed

    private void cmbRolItemStateChanged(java.awt.event.ItemEvent evt) {//GEN-FIRST:event_cmbRolItemStateChanged
        // Al elegir un rol se propone su sueldo (se puede modificar)
        if(evt.getStateChange() == java.awt.event.ItemEvent.SELECTED && this.cmbRol.getSelectedIndex()>0){
            double sueldoRol = Double.parseDouble(this.listaRoles.get(this.cmbRol.getSelectedIndex()-1).get(2).toString());
            if(sueldoRol > 0){
                this.txtSueldo.setText(String.format(java.util.Locale.US, "%.2f", sueldoRol));
            }
        }
    }//GEN-LAST:event_cmbRolItemStateChanged

    private void txtBuscarKeyReleased(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_txtBuscarKeyReleased
        this.llenaTblContratos(this.txtBuscar.getText().trim());
    }//GEN-LAST:event_txtBuscarKeyReleased

    private void btnGrabarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnGrabarActionPerformed
        if(valida()==true){
            Contrato con = new Contrato();
            con.setIdEmpleado(idEmpleadoElegido());
            con.setIdArea(idCombo(this.cmbArea, this.listaAreas));
            con.setIdCargo(idCombo(this.cmbCargo, this.listaCargos));
            con.setIdRol(idCombo(this.cmbRol, this.listaRoles));
            con.setSueldo(Double.parseDouble(this.txtSueldo.getText().trim()));
            con.setIdTipContrato(idCombo(this.cmbTipContrato, this.listaTipos));
            con.setIdEstado(idCombo(this.cmbEstado, this.listaEstados));
            con.setFechIni(this.txtFechIni.getText());
            con.setFechFin(this.txtFechFin.getText());

            try{
                // Un empleado no puede tener dos contratos con fechas que se crucen
                String cruce = this.conDao.contratoCruzado(con.getIdEmpleado(), con.getFechIni(), con.getFechFin(), this.idContrato);
                if(!cruce.isEmpty()){
                    JOptionPane.showMessageDialog(this, "No se puede grabar: las fechas se cruzan con el "+ cruce +" del mismo empleado."
                            + "\nSi es una renovación, primero registre la fecha fin del contrato anterior.");
                    return;
                }
                if(this.btnGrabar.getText().equals("Grabar")){
                    this.conDao.insertaContrato(con);
                    JOptionPane.showMessageDialog(this, "Contrato registrado satisfactoriamente");
                }else{
                    con.setIdContrato(this.idContrato);
                    this.conDao.actualizaContrato(con);
                    JOptionPane.showMessageDialog(this, "Contrato actualizado satisfactoriamente");
                }
                limpia();
                this.llenaTblContratos("");
            }catch(java.sql.SQLException e){
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "No se pudo guardar el contrato. Revise los datos y las relaciones seleccionadas.");
            }
        }
    }//GEN-LAST:event_btnGrabarActionPerformed

    private void tblContratosMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblContratosMouseClicked
        int idx = this.tblContratos.getSelectedRow();
        if(idx<0){
            return;
        }
        Contrato con = this.listaContratos.get(idx);
        this.idContrato = con.getIdContrato();
        this.txtIdContrato.setText(""+ con.getIdContrato());
        llenaCombo(this.cmbEmpleado, this.listaEmpleados);    // lista completa (por si estaba filtrada)
        seleccionaCombo(this.cmbEmpleado, this.listaEmpleados, con.getIdEmpleado());
        seleccionaCombo(this.cmbArea, this.listaAreas, con.getIdArea());
        seleccionaCombo(this.cmbCargo, this.listaCargos, con.getIdCargo());
        seleccionaCombo(this.cmbRol, this.listaRoles, con.getIdRol());
        seleccionaCombo(this.cmbTipContrato, this.listaTipos, con.getIdTipContrato());
        seleccionaCombo(this.cmbEstado, this.listaEstados, con.getIdEstado());
        this.txtSueldo.setText(String.format(java.util.Locale.US, "%.2f", con.getSueldo()));   // despues del rol, para no reemplazarlo
        this.txtFechIni.setText(con.getFechIni());
        this.txtFechFin.setText(con.getFechFin());
        eligeCampoFecha("INI");
        revisaFechas();
        this.btnGrabar.setText("Actualiza");
    }//GEN-LAST:event_tblContratosMouseClicked

    private void limpia(){
        this.idContrato = 0;
        this.txtIdContrato.setText("");
        llenaCombo(this.cmbEmpleado, this.listaEmpleados);    // lista completa (por si estaba filtrada)
        this.cmbEmpleado.setSelectedIndex(0);
        this.cmbArea.setSelectedIndex(0);
        this.cmbCargo.setSelectedIndex(0);
        this.cmbRol.setSelectedIndex(0);
        this.txtSueldo.setText("");
        this.cmbTipContrato.setSelectedIndex(0);
        // Un contrato nuevo empieza como "Activo" (si existe ese estado)
        this.cmbEstado.setSelectedIndex(0);
        for(int i=0;i<this.listaEstados.size();i++){
            if(this.listaEstados.get(i).get(1).toString().equalsIgnoreCase("Activo")){
                this.cmbEstado.setSelectedIndex(i+1);
            }
        }
        this.txtFechIni.setText(java.time.LocalDate.now().toString());   // por defecto: hoy
        this.txtFechFin.setText("");
        eligeCampoFecha("INI");
        revisaFechas();

        this.txtBuscar.setText("");
        this.btnGrabar.setText("Grabar");
        this.tblContratos.clearSelection();
    }

    private boolean valida(){
        boolean sw = false;
        String cad = "";
        Object textoEmp = this.cmbEmpleado.getEditor().getItem();
        if(textoEmp == null || textoEmp.toString().trim().isEmpty()){
            cad += "\nDebe seleccionar o escribir el Empleado.";
        }else if(idEmpleadoElegido() == 0){
            cad += "\nEl empleado \""+ textoEmp.toString().trim() +"\" no existe en BD_RRHH."
                 + "\n   Escriba parte del nombre y elíjalo de la lista,"
                 + "\n   o regístrelo primero en Mantenimiento → Empleado.";
        }
        if(this.cmbArea.getSelectedIndex()<=0){
            cad += "\nDebe seleccionar el Área.";
        }
        if(this.cmbCargo.getSelectedIndex()<=0){
            cad += "\nDebe seleccionar el Cargo.";
        }
        if(this.cmbRol.getSelectedIndex()<=0){
            cad += "\nDebe seleccionar el Rol.";
        }
        String sueldo = this.txtSueldo.getText().trim();
        if(sueldo.isEmpty()){
            cad += "\nDebe registrar el Sueldo.";
        }else if(!sueldo.matches("[0-9]{1,8}(\\.[0-9]{1,2})?")){
            cad += "\nEl Sueldo debe ser un número con hasta 2 decimales (use punto, ej. 3500.50).";
        }else if(Double.parseDouble(sueldo) <= 0){
            cad += "\nEl Sueldo debe ser mayor que 0.";
        }
        if(this.txtFechIni.getText().isEmpty()){
            cad += "\nDebe elegir la Fecha inicio en el calendario.";
        }
        if(revisaFechas()==false){
            cad += "\nLa Fecha fin no puede ser anterior a la Fecha inicio.";
        }

        if(cad.isEmpty()){
            sw = true;
        }else{
            JOptionPane.showMessageDialog(this,cad);
        }
        return sw;
    }

    private void btnLimpiarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLimpiarActionPerformed
        limpia();
        this.llenaTblContratos("");
    }//GEN-LAST:event_btnLimpiarActionPerformed

    private void btnEliminarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEliminarActionPerformed
        if(this.idContrato == 0){
            JOptionPane.showMessageDialog(this,"Debe seleccionar un contrato de la tabla.");
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el contrato N° "+ this.idContrato +" de "+ this.cmbEmpleado.getEditor().getItem() +"?\nEsta acción no se puede deshacer.",
                "Eliminar contrato", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if(resp != JOptionPane.YES_OPTION){
            return;
        }
        try{
            this.conDao.eliminaContrato(this.idContrato);
            limpia();
            this.llenaTblContratos("");
            JOptionPane.showMessageDialog(this,"Contrato eliminado satisfactoriamente");
        }catch(java.sql.SQLException e){
            e.printStackTrace();
            JOptionPane.showMessageDialog(this,"No se pudo eliminar el contrato. Puede estar relacionado con otros datos.");
        }
    }//GEN-LAST:event_btnEliminarActionPerformed

    private void btnSalirActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalirActionPerformed
        this.dispose();
    }//GEN-LAST:event_btnSalirActionPerformed

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCalFin;
    private javax.swing.JButton btnCalIni;
    private javax.swing.JButton btnEliminar;
    private javax.swing.JButton btnGrabar;
    private javax.swing.JButton btnLimpiar;
    private javax.swing.JButton btnSalir;
    private javax.swing.JComboBox cmbArea;
    private javax.swing.JComboBox cmbCargo;
    private javax.swing.JComboBox cmbEmpleado;
    private javax.swing.JComboBox cmbEstado;
    private javax.swing.JComboBox cmbRol;
    private javax.swing.JComboBox cmbTipContrato;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblArea;
    private javax.swing.JLabel lblAviso;
    private javax.swing.JLabel lblBuscar;
    private javax.swing.JLabel lblCargo;
    private javax.swing.JLabel lblEligiendo;
    private javax.swing.JLabel lblEmpleado;
    private javax.swing.JLabel lblEstado;
    private javax.swing.JLabel lblFechFin;
    private javax.swing.JLabel lblFechIni;
    private javax.swing.JLabel lblIdContrato;
    private javax.swing.JLabel lblRol;
    private javax.swing.JLabel lblSueldo;
    private javax.swing.JLabel lblTipContrato;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JPanel pnlCalendario;
    private javax.swing.JTable tblContratos;
    private javax.swing.JTextField txtBuscar;
    private javax.swing.JTextField txtFechFin;
    private javax.swing.JTextField txtFechIni;
    private javax.swing.JTextField txtIdContrato;
    private javax.swing.JTextField txtSueldo;
    // End of variables declaration//GEN-END:variables
}
