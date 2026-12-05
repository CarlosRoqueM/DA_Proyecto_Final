package UI;

import UTIL.DbBean;
import java.sql.SQLException;
import java.util.HashMap;
import net.sf.jasperreports.engine.JRException;

public class FrmReporteFiltradoInstitucion extends javax.swing.JInternalFrame {

    public FrmReporteFiltradoInstitucion(int mdiH, int mdiW){
        this();
        int slx, sly;
        slx = (mdiW - getWidth()) / 2;
        sly = (mdiH - getHeight()) / 2;
        this.setLocation(Math.max(0, slx), Math.max(0, sly));
    }

    public FrmReporteFiltradoInstitucion() {
        initComponents();
    }

    private void initComponents() {
        lblTitulo = new javax.swing.JLabel();
        lblTipo = new javax.swing.JLabel();
        lblCantidad = new javax.swing.JLabel();
        cmbTipo = new javax.swing.JComboBox<String>();
        txtCantidadResultado = new javax.swing.JTextField();
        btnGenerarReporte = new javax.swing.JButton();

        setClosable(true);
        setIconifiable(true);
        setTitle("Reporte de Instituciones por Tipo");

        lblTitulo.setText("REPORTE DE INSTITUCIONES POR TIPO");
        lblTipo.setText("Tipo de Institución");
        lblCantidad.setText("Número de registros esperados");

        cmbTipo.setModel(new javax.swing.DefaultComboBoxModel<String>(new String[] { "Todos", "Universidad", "Instituto" }));

        btnGenerarReporte.setText("Generar reporte");
        btnGenerarReporte.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnGenerarReporteActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(223, 223, 223)
                        .addComponent(lblTitulo))
                    .addGroup(layout.createSequentialGroup()
                        .addGap(30, 30, 30)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(btnGenerarReporte)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(lblTipo)
                                .addGap(18, 18, 18)
                                .addComponent(cmbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(107, 107, 107)
                                .addComponent(lblCantidad)
                                .addGap(18, 18, 18)
                                .addComponent(txtCantidadResultado, javax.swing.GroupLayout.PREFERRED_SIZE, 95, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addContainerGap(42, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(36, 36, 36)
                .addComponent(lblTitulo)
                .addGap(33, 33, 33)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(lblTipo)
                    .addComponent(cmbTipo, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(lblCantidad)
                    .addComponent(txtCantidadResultado, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(btnGenerarReporte)
                .addContainerGap(50, Short.MAX_VALUE))
        );

        pack();
    }

    private void btnGenerarReporteActionPerformed(java.awt.event.ActionEvent evt) {
        int cantidad = 100;
        String tipo;
        String textoCantidad = this.txtCantidadResultado.getText().trim();

        if (!textoCantidad.isEmpty()) {
            try {
                cantidad = Integer.parseInt(textoCantidad);
                if (cantidad <= 0) {
                    javax.swing.JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor que cero.");
                    return;
                }
            } catch (NumberFormatException ex) {
                javax.swing.JOptionPane.showMessageDialog(this, "Ingrese una cantidad entera válida.");
                return;
            }
        }

        tipo = this.cmbTipo.getSelectedItem().toString();
        if (tipo.equals("Todos")) {
            tipo = "";
        }

        HashMap map = new HashMap();
        map.put("parTipoInstitucion", tipo);
        map.put("cantidadResultado", cantidad);

        try{
            String ruta = "src/REPORTES/reporteInstitucionParametro.jasper";
            DbBean db = new DbBean();
            db.connectRep(ruta, map, true);
        }catch(SQLException ex){
            ex.printStackTrace();
        }catch(JRException ex){
            ex.printStackTrace();
        }
    }

    private javax.swing.JButton btnGenerarReporte;
    private javax.swing.JComboBox<String> cmbTipo;
    private javax.swing.JLabel lblCantidad;
    private javax.swing.JLabel lblTipo;
    private javax.swing.JLabel lblTitulo;
    private javax.swing.JTextField txtCantidadResultado;
}
