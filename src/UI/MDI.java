package UI;

import UTIL.DbBean;
import java.sql.SQLException;
import net.sf.jasperreports.engine.JRException;

public class MDI extends javax.swing.JFrame {

    /**
     * Creates new form MDI
     */
    FrmReporteFiltradoEmpresa frmReporteFiltradoEmpresa;
    FrmReporteFiltradoInstitucion frmReporteFiltradoInstitucion;
    /** Contenido normal (el escritorio MDI), que se muestra después de iniciar sesión. */
    private java.awt.Container principal;
    private javax.swing.JMenuItem sMnuUsuarios;
    private static final String TITULO = "Proyecto Final - BD_RRHH";

    public MDI() {
        initComponents();
        principal = getContentPane();
        agregaReportesInstitucion();
        agregaMenuKnn();
        setMinimumSize(new java.awt.Dimension(900, 640));
        setLocationRelativeTo(null);
        this.setExtendedState(javax.swing.JFrame.MAXIMIZED_BOTH);
        mostrarLogin();
    }

    private void agregaMenuKnn() {
        javax.swing.JMenu opciones = new javax.swing.JMenu("KNN (académico)");
        javax.swing.JMenuItem predicciones = new javax.swing.JMenuItem("Entrenar / Consultar predicción");
        predicciones.addActionListener(evt -> abre(new FrmKnn()));
        opciones.add(predicciones);
        jMenuBar5.add(opciones);

        javax.swing.JMenu sesion = new javax.swing.JMenu("Sesión");
        sMnuUsuarios = new javax.swing.JMenuItem("Usuarios y roles");
        sMnuUsuarios.addActionListener(evt -> abre(new FrmUsuarios()));
        sesion.add(sMnuUsuarios);
        javax.swing.JMenuItem salir = new javax.swing.JMenuItem("Cerrar sesión");
        salir.addActionListener(evt -> mostrarLogin());
        sesion.add(salir);
        jMenuBar5.add(sesion);
    }

    /** Cierra la sesión y las ventanas abiertas; sin menú hasta volver a ingresar. */
    private void mostrarLogin() {
        UTIL.Sesion.cerrar();
        for (javax.swing.JInternalFrame ventana : escritorio.getAllFrames()) {
            ventana.dispose();
        }
        setJMenuBar(null);
        PanelLogin login = new PanelLogin(this::mostrarPrincipal);
        setContentPane(login);
        setTitle(TITULO);
        revalidate();
        repaint();
        login.enfocar();
    }

    private void mostrarPrincipal() {
        aplicarPermisos();
        setContentPane(principal);
        setJMenuBar(jMenuBar5);
        setTitle(TITULO + " - " + UTIL.Sesion.nombre() + " (" + UTIL.Sesion.perfil() + ")");
        revalidate();
        repaint();
    }

    /** Habilita cada opción según el permiso "ver" de los roles del usuario. */
    private void aplicarPermisos() {
        permitir("Empleados", sMnuEmpleado);
        permitir("Curriculum", sMnuCv);
        permitir("Habilidades", sMnuHabilidad);
        permitir("Catalogos", sMnuArea, sMnuCargo, sMnuEmpresa, sMnuEstado, sMnuEstadoCiv, sMnuEtnia,
                sMnuGenero, sMnuInstitucion, sMnuRol, sMnuRequisitoRol, sMnuTipoContrato);
        permitir("Contratos", sMnuContrato);
        permitir("Reportes", jMenu1);
        permitir("Seguridad", sMnuUsuarios);
    }

    private void permitir(String modulo, javax.swing.JMenuItem... opciones) {
        boolean puede = UTIL.Sesion.puede(modulo, 'V');
        for (javax.swing.JMenuItem opcion : opciones) {
            opcion.setEnabled(puede);
        }
    }

    private void agregaReportesInstitucion(){
        javax.swing.JMenuItem mnuInstSimple = new javax.swing.JMenuItem("Institución - Simple");
        mnuInstSimple.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                reporteInstitucionSimple();
            }
        });
        javax.swing.JMenuItem mnuInstFiltros = new javax.swing.JMenuItem("Institución - Filtros");
        mnuInstFiltros.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                reporteInstitucionFiltros();
            }
        });
        this.jMenu1.add(mnuInstSimple);
        this.jMenu1.add(mnuInstFiltros);
    }

    private void reporteInstitucionSimple(){
        try{
            String ruta = "src/REPORTES/reporteInstitucionSimple.jasper";
            DbBean db = new DbBean();
            db.connectRep(ruta, null, false);
        }catch(SQLException ex){
            ex.printStackTrace();
        }catch(JRException ex){
            ex.printStackTrace();
        }
    }

    private void reporteInstitucionFiltros(){
        frmReporteFiltradoInstitucion = new FrmReporteFiltradoInstitucion(this.dimH(), this.dimW());
        this.escritorio.add(frmReporteFiltradoInstitucion);
        frmReporteFiltradoInstitucion.setVisible(true);
    }
    
    private int dimH(){
        return this.escritorio.getHeight();
    }
    
    private int dimW(){
        return this.escritorio.getWidth();
    }

    private void abre(javax.swing.JInternalFrame frm){
        if (!UTIL.Sesion.autenticado()) {
            javax.swing.JOptionPane.showMessageDialog(this, "La sesión venció. Vuelva a ingresar.");
            mostrarLogin();
            return;
        }
        this.escritorio.add(frm);
        frm.setVisible(true);
        try{
            frm.setSelected(true);
        }catch(java.beans.PropertyVetoException e){
            e.printStackTrace();
        }
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        escritorio = new javax.swing.JDesktopPane();
        jMenuBar5 = new javax.swing.JMenuBar();
        mnuMantenimiento = new javax.swing.JMenu();
        sMnuArea = new javax.swing.JMenuItem();
        sMnuCargo = new javax.swing.JMenuItem();
        sMnuCv = new javax.swing.JMenuItem();
        sMnuEmpleado = new javax.swing.JMenuItem();
        sMnuEmpresa = new javax.swing.JMenuItem();
        sMnuEstado = new javax.swing.JMenuItem();
        sMnuEstadoCiv = new javax.swing.JMenuItem();
        sMnuEtnia = new javax.swing.JMenuItem();
        sMnuGenero = new javax.swing.JMenuItem();
        sMnuHabilidad = new javax.swing.JMenuItem();
        sMnuInstitucion = new javax.swing.JMenuItem();
        sMnuRol = new javax.swing.JMenuItem();
        sMnuRequisitoRol = new javax.swing.JMenuItem();
        sMnuTipoContrato = new javax.swing.JMenuItem();
        mnuProcesos = new javax.swing.JMenu();
        sMnuContrato = new javax.swing.JMenuItem();
        jMenu1 = new javax.swing.JMenu();
        jMenuItem1 = new javax.swing.JMenuItem();
        jMenuItem2 = new javax.swing.JMenuItem();
        jMenuItem3 = new javax.swing.JMenuItem();
        jMenuItem4 = new javax.swing.JMenuItem();
        jMenuItem5 = new javax.swing.JMenuItem();
        jMenuItem6 = new javax.swing.JMenuItem();
        jMenuItem7 = new javax.swing.JMenuItem();
        jMenuItem8 = new javax.swing.JMenuItem();
        jMenuItem9 = new javax.swing.JMenuItem();
        jMenuItem10 = new javax.swing.JMenuItem();
        jMenuItem11 = new javax.swing.JMenuItem();
        jMenuItem13 = new javax.swing.JMenuItem();
        jMenuItem12 = new javax.swing.JMenuItem();
        jMenuItem14 = new javax.swing.JMenuItem();
        jMenuItem15 = new javax.swing.JMenuItem();
        jMenuItem16 = new javax.swing.JMenuItem();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Proyecto Final - BD_RRHH");

        javax.swing.GroupLayout escritorioLayout = new javax.swing.GroupLayout(escritorio);
        escritorio.setLayout(escritorioLayout);
        escritorioLayout.setHorizontalGroup(
            escritorioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 800, Short.MAX_VALUE)
        );
        escritorioLayout.setVerticalGroup(
            escritorioLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 500, Short.MAX_VALUE)
        );

        getContentPane().add(escritorio, java.awt.BorderLayout.CENTER);

        mnuMantenimiento.setText("Mantenimiento");

        sMnuArea.setText("Area");
        sMnuArea.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuAreaActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuArea);

        sMnuCargo.setText("Cargo");
        sMnuCargo.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuCargoActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuCargo);

        sMnuCv.setText("CV");
        sMnuCv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuCvActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuCv);

        sMnuEmpleado.setText("Empleado");
        sMnuEmpleado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuEmpleadoActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuEmpleado);

        sMnuEmpresa.setText("Empresa");
        sMnuEmpresa.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuEmpresaActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuEmpresa);

        sMnuEstado.setText("Estado");
        sMnuEstado.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuEstadoActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuEstado);

        sMnuEstadoCiv.setText("Estado Civil");
        sMnuEstadoCiv.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuEstadoCivActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuEstadoCiv);

        sMnuEtnia.setText("Etnia");
        sMnuEtnia.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuEtniaActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuEtnia);

        sMnuGenero.setText("Género");
        sMnuGenero.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuGeneroActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuGenero);

        sMnuHabilidad.setText("Habilidades");
        sMnuHabilidad.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuHabilidadActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuHabilidad);

        sMnuInstitucion.setText("Institución Académica");
        sMnuInstitucion.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuInstitucionActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuInstitucion);

        sMnuRol.setText("Rol");
        sMnuRol.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuRolActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuRol);

        sMnuRequisitoRol.setText("Requisito de Rol");
        sMnuRequisitoRol.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuRequisitoRolActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuRequisitoRol);

        sMnuTipoContrato.setText("Tipo de Contrato");
        sMnuTipoContrato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuTipoContratoActionPerformed(evt);
            }
        });
        mnuMantenimiento.add(sMnuTipoContrato);

        jMenuBar5.add(mnuMantenimiento);

        mnuProcesos.setText("Procesos");

        sMnuContrato.setText("Contratos");
        sMnuContrato.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                sMnuContratoActionPerformed(evt);
            }
        });
        mnuProcesos.add(sMnuContrato);

        jMenuBar5.add(mnuProcesos);

        jMenu1.setText("Reportes");
        jMenu1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenu1ActionPerformed(evt);
            }
        });

        jMenuItem1.setText("Empresas - Simple");
        jMenuItem1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem1ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem1);

        jMenuItem2.setText("Empresa - Filtros");
        jMenuItem2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem2ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem2);

        jMenuItem3.setText("Area - Simple");
        jMenuItem3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem3ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem3);

        jMenuItem4.setText("Área - Filtros");
        jMenuItem4.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem4ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem4);

        jMenuItem5.setText("Estado -Simple");
        jMenuItem5.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem5ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem5);

        jMenuItem6.setText("Estado - Filtros");
        jMenuItem6.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem6ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem6);

        jMenuItem7.setText("Cargo - Simple");
        jMenuItem7.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem7ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem7);

        jMenuItem8.setText("Cargo - Filtros");
        jMenuItem8.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem8ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem8);

        jMenuItem9.setText("Género - Simple");
        jMenuItem9.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem9ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem9);

        jMenuItem10.setText("Género - Filtros");
        jMenuItem10.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem10ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem10);

        jMenuItem11.setText("Habilidad - Simple");
        jMenuItem11.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem11ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem11);

        jMenuItem13.setText("Habilidad - Filtros");
        jMenuItem13.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem13ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem13);

        jMenuItem12.setText("Etnia - Simple");
        jMenuItem12.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem12ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem12);

        jMenuItem14.setText("Etnia - Filtros");
        jMenuItem14.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem14ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem14);

        jMenuItem15.setText("Rol - Simple");
        jMenuItem15.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem15ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem15);

        jMenuItem16.setText("Rol - Filtros");
        jMenuItem16.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jMenuItem16ActionPerformed(evt);
            }
        });
        jMenu1.add(jMenuItem16);

        jMenuBar5.add(jMenu1);

        setJMenuBar(jMenuBar5);

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void sMnuAreaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuAreaActionPerformed
        abre(new FrmMantArea());
    }//GEN-LAST:event_sMnuAreaActionPerformed

    private void sMnuCargoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuCargoActionPerformed
        abre(new FrmCargo());
    }//GEN-LAST:event_sMnuCargoActionPerformed

    private void sMnuCvActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuCvActionPerformed
        abre(new FrmCv());
    }//GEN-LAST:event_sMnuCvActionPerformed
    private void sMnuEmpleadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuEmpleadoActionPerformed
        abre(new FrmEmpleado());
    }//GEN-LAST:event_sMnuEmpleadoActionPerformed

    private void sMnuEmpresaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuEmpresaActionPerformed
        abre(new FrmEmpresa());
    }//GEN-LAST:event_sMnuEmpresaActionPerformed

    private void sMnuEstadoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuEstadoActionPerformed
        abre(new FrmMantEstado());
    }//GEN-LAST:event_sMnuEstadoActionPerformed

    private void sMnuEstadoCivActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuEstadoCivActionPerformed
        abre(new FrmMantEstadoCiv());
    }//GEN-LAST:event_sMnuEstadoCivActionPerformed

    private void sMnuEtniaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuEtniaActionPerformed
        abre(new FrmMantEtnia());
    }//GEN-LAST:event_sMnuEtniaActionPerformed

    private void sMnuGeneroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuGeneroActionPerformed
        abre(new FrmGenero());
    }//GEN-LAST:event_sMnuGeneroActionPerformed

    private void sMnuHabilidadActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuHabilidadActionPerformed
        abre(new FrmMantHabilidad());
    }//GEN-LAST:event_sMnuHabilidadActionPerformed

    private void sMnuInstitucionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuInstitucionActionPerformed
        abre(new FrmMantInstitucion());
    }//GEN-LAST:event_sMnuInstitucionActionPerformed

    private void sMnuRolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuRolActionPerformed
        abre(new FrmMantRol());
    }//GEN-LAST:event_sMnuRolActionPerformed

    private void sMnuRequisitoRolActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuRequisitoRolActionPerformed
        java.util.Vector<BEAN.Rol> roles = new DAO.RolDAO().listaRoles(false, "");
        if(roles.isEmpty()){
            javax.swing.JOptionPane.showMessageDialog(this, "No hay roles registrados");
            return;
        }
        String[] nombres = new String[roles.size()];
        for(int i = 0; i < roles.size(); i++){
            nombres[i] = roles.get(i).getIdRol() + " - " + roles.get(i).getDescRol();
        }
        Object sel = javax.swing.JOptionPane.showInputDialog(this, "Seleccione el rol", "Requisito de Rol",
                javax.swing.JOptionPane.QUESTION_MESSAGE, null, nombres, nombres[0]);
        if(sel != null){
            int pos = java.util.Arrays.asList(nombres).indexOf(sel.toString());
            FrmRequisitoRol dlg = new FrmRequisitoRol(this, true, roles.get(pos).getIdRol(), roles.get(pos).getDescRol());
            dlg.setLocationRelativeTo(this);
            dlg.setVisible(true);
        }
    }//GEN-LAST:event_sMnuRequisitoRolActionPerformed

    private void sMnuTipoContratoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuTipoContratoActionPerformed
        abre(new FrmMantTipoContrato());
    }//GEN-LAST:event_sMnuTipoContratoActionPerformed

    private void jMenuItem1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem1ActionPerformed
        // TODO add your handling code here:
        try{
            String ruta = "src/REPORTES/reporteEmpresasSimple.jasper";
            DbBean db = new DbBean();
            db.connectRep(ruta, null, false);
        }catch(SQLException ex){
           ex.printStackTrace();
        }catch(JRException ex){
            ex.printStackTrace();
        }
    }//GEN-LAST:event_jMenuItem1ActionPerformed

    private void jMenu1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenu1ActionPerformed
        // TODO add your handling code here:
       
    }//GEN-LAST:event_jMenu1ActionPerformed

    private void jMenuItem2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem2ActionPerformed
        // TODO add your handling code here:
        frmReporteFiltradoEmpresa = new FrmReporteFiltradoEmpresa(this.dimH(), this.dimW());
        this.escritorio.add(frmReporteFiltradoEmpresa);
        frmReporteFiltradoEmpresa.setVisible(true);
        // frmReporteFiltradoEmpresa.setSize(750, 200);
    }//GEN-LAST:event_jMenuItem2ActionPerformed

    private void jMenuItem3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem3ActionPerformed
        try{
            String r = "src/REPORTES/reporteAreaSimple.jasper";
            DbBean db = new DbBean();
            db.connectRep(r, null, false);
        }catch(SQLException ex){
            ex.printStackTrace();
        }catch(JRException ex){
            ex.printStackTrace();
        }
    }//GEN-LAST:event_jMenuItem3ActionPerformed

    private void jMenuItem4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem4ActionPerformed
        FrmReporteFiltradoArea frm = new FrmReporteFiltradoArea();
        this.escritorio.add(frm);
        frm.setVisible(true);
    }//GEN-LAST:event_jMenuItem4ActionPerformed

    private void jMenuItem5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem5ActionPerformed
        try{
            String r = "src/REPORTES/reporteEstadoSimple.jasper";
            DbBean db = new DbBean();
            db.connectRep(r, null, false);
        }catch(SQLException ex){
            ex.printStackTrace();
        }catch(JRException ex){
            ex.printStackTrace();
        }
    }//GEN-LAST:event_jMenuItem5ActionPerformed

    private void jMenuItem6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem6ActionPerformed
        FrmReporteFiltradoEstado frm = new FrmReporteFiltradoEstado();
        this.escritorio.add(frm);
        frm.setVisible(true);
    }//GEN-LAST:event_jMenuItem6ActionPerformed

    private void jMenuItem7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem7ActionPerformed
    try {
        String ruta = "src/REPORTES/ReporteCargo.jasper";
        DbBean db = new DbBean();
        db.connectRep(ruta, null, false);
    } catch (SQLException ex) {
        ex.printStackTrace();
    } catch (JRException ex) {
        ex.printStackTrace();
    }
    }//GEN-LAST:event_jMenuItem7ActionPerformed

    private void jMenuItem8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem8ActionPerformed
        FrmReporteFiltradoCargo frm = new FrmReporteFiltradoCargo();
        this.escritorio.add(frm);
        frm.setVisible(true);
    }//GEN-LAST:event_jMenuItem8ActionPerformed

    private void jMenuItem9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem9ActionPerformed
   
    try {
        String ruta = "src/REPORTES/ReporteGenero.jasper";
        DbBean db = new DbBean();
        db.connectRep(ruta, null, false);
} catch (SQLException ex) {
    ex.printStackTrace();
} catch (JRException ex) {
    ex.printStackTrace();
}

    }//GEN-LAST:event_jMenuItem9ActionPerformed

    private void jMenuItem10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem10ActionPerformed
    FrmReporteFiltradoGenero frm = new FrmReporteFiltradoGenero();
    this.escritorio.add(frm);
    frm.setVisible(true);

    }//GEN-LAST:event_jMenuItem10ActionPerformed

    private void jMenuItem11ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem11ActionPerformed
       
try {
    String ruta = "src/REPORTES/ReporteHabilidad.jasper";
    DbBean db = new DbBean();
    db.connectRep(ruta, null, false);
} catch (SQLException ex) {
    ex.printStackTrace();
} catch (JRException ex) {
    ex.printStackTrace();
}

    }//GEN-LAST:event_jMenuItem11ActionPerformed

    private void jMenuItem12ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem12ActionPerformed
       try {
    String ruta = "src/REPORTES/ReporteEtnia.jasper";
    DbBean db = new DbBean();
    db.connectRep(ruta, null, false);
} catch (SQLException ex) {
    ex.printStackTrace();
} catch (JRException ex) {
    ex.printStackTrace();
}
    }//GEN-LAST:event_jMenuItem12ActionPerformed

    private void jMenuItem13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem13ActionPerformed

    FrmReporteFiltradoHabilidad frm = new FrmReporteFiltradoHabilidad();
    this.escritorio.add(frm);
    frm.setVisible(true);
  
    }//GEN-LAST:event_jMenuItem13ActionPerformed

    private void jMenuItem14ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem14ActionPerformed
    FrmReporteFiltradoEtnia frm = new FrmReporteFiltradoEtnia();
    this.escritorio.add(frm);
    frm.setVisible(true);
    }//GEN-LAST:event_jMenuItem14ActionPerformed

    private void sMnuContratoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_sMnuContratoActionPerformed
        abre(new FrmContrato());
    }//GEN-LAST:event_sMnuContratoActionPerformed

    private void jMenuItem15ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem15ActionPerformed
        try{
            String ruta = "src/REPORTES/ReporteRol.jasper";
            DbBean db = new DbBean();
            db.connectRep(ruta, null, false);
        }catch(SQLException ex){
            ex.printStackTrace();
        }catch(JRException ex){
            ex.printStackTrace();
        }
    }//GEN-LAST:event_jMenuItem15ActionPerformed

    private void jMenuItem16ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jMenuItem16ActionPerformed
        FrmReporteFiltradoRol frm = new FrmReporteFiltradoRol();
        this.escritorio.add(frm);
        frm.setVisible(true);
    }//GEN-LAST:event_jMenuItem16ActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(MDI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(MDI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(MDI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(MDI.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* La ventana abre en la pantalla de inicio de sesión. */
        java.awt.EventQueue.invokeLater(() -> new MDI().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JDesktopPane escritorio;
    private javax.swing.JMenu jMenu1;
    private javax.swing.JMenuBar jMenuBar5;
    private javax.swing.JMenuItem jMenuItem1;
    private javax.swing.JMenuItem jMenuItem10;
    private javax.swing.JMenuItem jMenuItem11;
    private javax.swing.JMenuItem jMenuItem12;
    private javax.swing.JMenuItem jMenuItem13;
    private javax.swing.JMenuItem jMenuItem14;
    private javax.swing.JMenuItem jMenuItem15;
    private javax.swing.JMenuItem jMenuItem16;
    private javax.swing.JMenuItem jMenuItem2;
    private javax.swing.JMenuItem jMenuItem3;
    private javax.swing.JMenuItem jMenuItem4;
    private javax.swing.JMenuItem jMenuItem5;
    private javax.swing.JMenuItem jMenuItem6;
    private javax.swing.JMenuItem jMenuItem7;
    private javax.swing.JMenuItem jMenuItem8;
    private javax.swing.JMenuItem jMenuItem9;
    private javax.swing.JMenu mnuMantenimiento;
    private javax.swing.JMenu mnuProcesos;
    private javax.swing.JMenuItem sMnuArea;
    private javax.swing.JMenuItem sMnuCargo;
    private javax.swing.JMenuItem sMnuContrato;
    private javax.swing.JMenuItem sMnuCv;
    private javax.swing.JMenuItem sMnuEmpleado;
    private javax.swing.JMenuItem sMnuEmpresa;
    private javax.swing.JMenuItem sMnuEstado;
    private javax.swing.JMenuItem sMnuEstadoCiv;
    private javax.swing.JMenuItem sMnuEtnia;
    private javax.swing.JMenuItem sMnuGenero;
    private javax.swing.JMenuItem sMnuHabilidad;
    private javax.swing.JMenuItem sMnuInstitucion;
    private javax.swing.JMenuItem sMnuRequisitoRol;
    private javax.swing.JMenuItem sMnuRol;
    private javax.swing.JMenuItem sMnuTipoContrato;
    // End of variables declaration//GEN-END:variables
}
