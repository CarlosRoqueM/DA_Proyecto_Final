package UTIL;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Window;
import java.time.LocalDate;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Selecciona fecha desde el Calendario del proyecto; no edita codigo generado por NetBeans. */
public final class SelectorFecha {
    private SelectorFecha() { }

    public static void instalar(javax.swing.JComponent contenedor, JTextField campo,
                                  int x, int y, int ancho) {
        campo.setEditable(false);
        javax.swing.JButton boton = new javax.swing.JButton("▼");
        boton.setMargin(new java.awt.Insets(0, 0, 0, 0));
        boton.setToolTipText("Abrir calendario de fecha");
        // El formulario usa coordenadas absolutas. Reducir el campo antes de ubicar el boton.
        java.awt.Rectangle r = campo.getBounds();
        campo.setBounds(r.x, r.y, Math.max(55, ancho - 26), r.height);
        boton.setBounds(x, y, 24, r.height);
        contenedor.add(boton);
        contenedor.setComponentZOrder(boton, 0);
        boton.addActionListener(evt -> elegir(contenedor, campo));
    }

    public static void elegir(Component padre, JTextField campo) {
        Window ventana = SwingUtilities.getWindowAncestor(padre);
        final JDialog dialogo = new JDialog(ventana, "Seleccionar fecha", JDialog.ModalityType.APPLICATION_MODAL);
        Calendario calendario = new Calendario();
        try {
            calendario.setFecha(campo.getText());
        } catch (RuntimeException ex) {
            calendario.setFecha("");
        }
        calendario.addPropertyChangeListener("fecha", evt -> {
            String valor = calendario.getFecha();
            if (!valor.isEmpty() && LocalDate.parse(valor).isAfter(LocalDate.now())) {
                int r = JOptionPane.showConfirmDialog(dialogo,
                    "La fecha es futura. ¿Desea utilizarla?", "Verificar fecha", JOptionPane.YES_NO_OPTION);
                if (r != JOptionPane.YES_OPTION) return;
            }
            campo.setText(valor);
            dialogo.dispose();
        });
        dialogo.setLayout(new BorderLayout());
        dialogo.add(calendario, BorderLayout.CENTER);
        dialogo.setSize(360, 360);
        dialogo.setLocationRelativeTo(padre);
        dialogo.setVisible(true);
    }
}
