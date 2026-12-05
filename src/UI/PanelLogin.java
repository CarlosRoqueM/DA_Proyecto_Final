package UI;

import DAO.UsuarioDAO;
import UTIL.Sesion;
import java.awt.*;
import java.awt.event.ActionListener;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicPasswordFieldUI;
import javax.swing.plaf.basic.BasicTextFieldUI;

/** Pantalla de inicio de sesión que ocupa toda la ventana principal. */
public class PanelLogin extends JPanel {
    private static final Color FONDO = new Color(0xF1F5F9);
    private static final Color BARRA = new Color(0x0F172A);
    private static final Color BORDE = new Color(0xCBD5E1);
    private static final Color TEXTO = new Color(0x0F172A);
    private static final Color SUAVE = new Color(0x64748B);
    private static final Color AZUL = new Color(0x2563EB);
    private static final Color ROJO = new Color(0xB91C1C);

    private final JTextField usuario = new JTextField(22);
    private final JPasswordField clave = new JPasswordField(22);
    private final JButton ingresar = new JButton("Ingresar");
    private final JLabel aviso = new JLabel(" ");
    private final Runnable alIngresar;

    public PanelLogin(Runnable alIngresar) {
        super(new BorderLayout());
        this.alIngresar = alIngresar;
        setBackground(FONDO);

        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(BARRA);
        barra.setBorder(BorderFactory.createEmptyBorder(16, 28, 16, 28));
        barra.add(texto("Sistema de Recursos Humanos", Font.BOLD, 16, Color.WHITE), BorderLayout.WEST);
        add(barra, BorderLayout.NORTH);

        JPanel centro = new JPanel(new GridBagLayout());
        centro.setOpaque(false);
        centro.add(tarjeta());
        add(centro, BorderLayout.CENTER);
    }

    private JPanel tarjeta() {
        JPanel tarjeta = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = suavizado(g);
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.setColor(new Color(0xE2E8F0));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 18, 18);
                g2.dispose();
            }
        };
        tarjeta.setOpaque(false);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(34, 40, 28, 40));

        preparar(usuario, new BasicTextFieldUI());
        preparar(clave, new BasicPasswordFieldUI());
        clave.setEchoChar('•');

        ingresar.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = suavizado(g);
                g2.setColor(c.isEnabled() ? AZUL : new Color(0x93C5FD));
                g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 10, 10);
                g2.dispose();
                super.paint(g, c);
            }

            @Override
            protected void paintText(Graphics g, AbstractButton b, Rectangle r, String t) {
                g.setColor(Color.WHITE);
                g.drawString(t, r.x, r.y + g.getFontMetrics().getAscent());
            }
        });
        ingresar.setOpaque(false);
        ingresar.setContentAreaFilled(false);
        ingresar.setFocusPainted(false);
        ingresar.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        ingresar.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
        ingresar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        ActionListener enviar = e -> validar();
        usuario.addActionListener(enviar);
        clave.addActionListener(enviar);
        ingresar.addActionListener(enviar);

        aviso.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 12));
        aviso.setForeground(ROJO);
        aviso.setVerticalAlignment(SwingConstants.TOP);
        aviso.setPreferredSize(new Dimension(280, 34));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        agregar(tarjeta, c, texto("Iniciar sesión", Font.BOLD, 24, TEXTO), 6);
        agregar(tarjeta, c, texto("Ingresa tus credenciales para continuar", Font.PLAIN, 13, SUAVE), 24);
        agregar(tarjeta, c, etiqueta("Usuario", usuario), 6);
        agregar(tarjeta, c, usuario, 16);
        agregar(tarjeta, c, etiqueta("Contraseña", clave), 6);
        agregar(tarjeta, c, clave, 22);
        agregar(tarjeta, c, ingresar, 12);
        agregar(tarjeta, c, aviso, 0);
        return tarjeta;
    }

    private static void agregar(JPanel panel, GridBagConstraints c, JComponent componente, int espacio) {
        c.insets = new Insets(0, 0, espacio, 0);
        panel.add(componente, c);
    }

    private static JLabel texto(String contenido, int estilo, int tamano, Color color) {
        JLabel l = new JLabel(contenido);
        l.setFont(new Font(Font.SANS_SERIF, estilo, tamano));
        l.setForeground(color);
        return l;
    }

    private static JLabel etiqueta(String contenido, JComponent campo) {
        JLabel l = texto(contenido, Font.BOLD, 13, TEXTO);
        l.setLabelFor(campo);
        return l;
    }

    private static void preparar(final JTextField campo, javax.swing.plaf.TextUI ui) {
        campo.setUI(ui);
        campo.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        campo.setBackground(Color.WHITE);
        campo.setForeground(TEXTO);
        campo.setCaretColor(TEXTO);
        campo.setOpaque(true);
        campo.setBorder(borde(BORDE));
        campo.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) {
                campo.setBorder(borde(AZUL));
            }

            @Override
            public void focusLost(java.awt.event.FocusEvent e) {
                campo.setBorder(borde(BORDE));
            }
        });
    }

    private static Border borde(Color color) {
        return BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(color),
                BorderFactory.createEmptyBorder(9, 10, 9, 10));
    }

    private static Graphics2D suavizado(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    private void validar() {
        if (!ingresar.isEnabled()) return;
        final String nombre = usuario.getText().trim();
        final char[] pwd = clave.getPassword();
        if (nombre.isEmpty() || pwd.length == 0) {
            mostrar("Escribe tu usuario y contraseña.");
            return;
        }
        ocupado(true);
        // La base está en la nube: se consulta en segundo plano para no congelar la ventana.
        new SwingWorker<UsuarioDAO.Resultado, Void>() {
            @Override
            protected UsuarioDAO.Resultado doInBackground() throws Exception {
                try {
                    return new UsuarioDAO().login(nombre, pwd);
                } finally {
                    Arrays.fill(pwd, '\0');
                }
            }

            @Override
            protected void done() {
                ocupado(false);
                clave.setText("");
                try {
                    UsuarioDAO.Resultado r = get();
                    if (r.exitoso) {
                        alIngresar.run();
                        return;
                    }
                    mostrar(r.mensaje);
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException ex) {
                    Sesion.cerrar();
                    mostrar("No se pudo iniciar sesión: " + ex.getCause().getMessage());
                }
                clave.requestFocusInWindow();
            }
        }.execute();
    }

    private void ocupado(boolean si) {
        usuario.setEnabled(!si);
        clave.setEnabled(!si);
        ingresar.setEnabled(!si);
        ingresar.setText(si ? "Ingresando..." : "Ingresar");
        if (si) aviso.setText(" ");
    }

    private void mostrar(String mensaje) {
        String seguro = String.valueOf(mensaje).replace("&", "&amp;").replace("<", "&lt;");
        aviso.setText("<html><div style='width:200px'>" + seguro + "</div></html>");
        aviso.setToolTipText(mensaje);
    }

    /** Deja el cursor en "Usuario" al aparecer la pantalla. */
    public void enfocar() {
        SwingUtilities.invokeLater(() -> usuario.requestFocusInWindow());
    }
}
