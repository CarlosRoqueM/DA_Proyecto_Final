package UTIL;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * Calendario visual (parecido al de Windows) hecho solo con Swing.
 * Muestra un mes completo: se cambia de mes con las flechas y se elige el dia con un clic.
 *
 * Uso desde un formulario:
 *   Calendario cal = new Calendario();
 *   cal.setFecha("2026-11-18");               // marca una fecha (formato yyyy-MM-dd)
 *   String f = cal.getFecha();                // devuelve la fecha elegida o "" si no hay
 *   cal.addPropertyChangeListener("fecha", evt -> { ... });   // avisa cuando el usuario elige
 */
public class Calendario extends JPanel {

    private static final String[] MESES = {"Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"};
    private static final String[] DIAS = {"Lu", "Ma", "Mi", "Ju", "Vi", "Sá", "Do"};
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private static final Color COLOR_SELECCION = new Color(0, 120, 215);
    private static final Color COLOR_HOY = new Color(0, 120, 215);

    private LocalDate mesVisible;      // primer dia del mes que se esta mostrando
    private LocalDate fechaElegida;    // null = sin fecha

    private JLabel lblMes;
    private JButton btnAnterior;
    private JButton btnSiguiente;
    private JButton[] btnDias;
    private JButton btnHoy;
    private JButton btnSinFecha;

    public Calendario() {
        this.mesVisible = LocalDate.now().withDayOfMonth(1);
        this.fechaElegida = null;
        construye();
        dibujaMes();
    }

    private void construye() {
        this.setLayout(new BorderLayout(0, 4));
        this.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        // Cabecera:  <   Noviembre 2026   >
        JPanel pnlCabecera = new JPanel(new BorderLayout());
        btnAnterior = new JButton("<");
        btnSiguiente = new JButton(">");
        btnAnterior.setMargin(new Insets(2, 8, 2, 8));
        btnSiguiente.setMargin(new Insets(2, 8, 2, 8));
        btnAnterior.setToolTipText("Mes anterior");
        btnSiguiente.setToolTipText("Mes siguiente");
        lblMes = new JLabel("", SwingConstants.CENTER);
        lblMes.setFont(lblMes.getFont().deriveFont(Font.BOLD));
        pnlCabecera.add(btnAnterior, BorderLayout.WEST);
        pnlCabecera.add(lblMes, BorderLayout.CENTER);
        pnlCabecera.add(btnSiguiente, BorderLayout.EAST);

        btnAnterior.addActionListener(evt -> cambiaMes(-1));
        btnSiguiente.addActionListener(evt -> cambiaMes(1));

        // Cuadricula: 1 fila de nombres de dia + 6 filas de dias
        JPanel pnlDias = new JPanel(new GridLayout(7, 7, 2, 2));
        for (int i = 0; i < 7; i++) {
            JLabel lbl = new JLabel(DIAS[i], SwingConstants.CENTER);
            lbl.setForeground(Color.GRAY);
            pnlDias.add(lbl);
        }
        btnDias = new JButton[42];
        for (int i = 0; i < 42; i++) {
            JButton btn = new JButton();
            btn.setMargin(new Insets(1, 1, 1, 1));
            btn.setFocusPainted(false);
            btn.addActionListener(evt -> eligeDia(Integer.parseInt(((JButton) evt.getSource()).getText())));
            btnDias[i] = btn;
            pnlDias.add(btn);
        }

        // Pie:  [Hoy]  [Sin fecha]
        JPanel pnlPie = new JPanel(new GridLayout(1, 2, 4, 0));
        btnHoy = new JButton("Hoy");
        btnSinFecha = new JButton("Sin fecha");
        pnlPie.add(btnHoy);
        pnlPie.add(btnSinFecha);
        btnHoy.addActionListener(evt -> {
            mesVisible = LocalDate.now().withDayOfMonth(1);
            eligeDia(LocalDate.now().getDayOfMonth());
        });
        btnSinFecha.addActionListener(evt -> cambiaFecha(null));

        this.add(pnlCabecera, BorderLayout.NORTH);
        this.add(pnlDias, BorderLayout.CENTER);
        this.add(pnlPie, BorderLayout.SOUTH);
    }

    private void cambiaMes(int k) {
        mesVisible = mesVisible.plusMonths(k);
        dibujaMes();
    }

    private void dibujaMes() {
        lblMes.setText(MESES[mesVisible.getMonthValue() - 1] + " " + mesVisible.getYear());
        int primero = mesVisible.getDayOfWeek().getValue() - 1;   // lunes = 0 ... domingo = 6
        int totalDias = mesVisible.lengthOfMonth();
        LocalDate hoy = LocalDate.now();
        Color fondoNormal = new JButton().getBackground();
        Color textoNormal = new JButton().getForeground();

        for (int i = 0; i < 42; i++) {
            JButton btn = btnDias[i];
            int dia = i - primero + 1;
            if (dia < 1 || dia > totalDias) {
                btn.setText("");
                btn.setVisible(false);
                continue;
            }
            LocalDate fecha = mesVisible.withDayOfMonth(dia);
            btn.setVisible(true);
            btn.setText(String.valueOf(dia));
            // Dia normal: plano, como en el calendario de Windows
            btn.setContentAreaFilled(false);
            btn.setOpaque(false);
            btn.setBackground(fondoNormal);
            btn.setForeground(textoNormal);
            btn.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
            if (fecha.equals(hoy)) {
                btn.setBorder(BorderFactory.createLineBorder(COLOR_HOY, 1));   // hoy: recuadro azul
            }
            if (fecha.equals(fechaElegida)) {
                btn.setOpaque(true);                                            // elegido: fondo azul
                btn.setBackground(COLOR_SELECCION);
                btn.setForeground(Color.WHITE);
            }
        }
    }

    private void eligeDia(int dia) {
        cambiaFecha(mesVisible.withDayOfMonth(dia));
    }

    private void cambiaFecha(LocalDate nueva) {
        this.fechaElegida = nueva;
        if (nueva != null) {
            this.mesVisible = nueva.withDayOfMonth(1);
        }
        dibujaMes();
        // Avisa al formulario. Se envia null como valor anterior para que siempre se dispare.
        firePropertyChange("fecha", null, getFecha());
    }

    /** Devuelve la fecha elegida en formato yyyy-MM-dd, o "" si no hay fecha. */
    public String getFecha() {
        if (fechaElegida == null) {
            return "";
        }
        return fechaElegida.format(FORMATO);
    }

    /** Marca una fecha (yyyy-MM-dd). Con "" o null queda sin fecha y se muestra el mes actual. No avisa al formulario. */
    public void setFecha(String fecha) {
        if (fecha == null || fecha.trim().isEmpty()) {
            this.fechaElegida = null;
            this.mesVisible = LocalDate.now().withDayOfMonth(1);
        } else {
            this.fechaElegida = LocalDate.parse(fecha.trim(), FORMATO);
            this.mesVisible = this.fechaElegida.withDayOfMonth(1);
        }
        dibujaMes();
    }
}
