package UI;
import DAO.UsuarioDAO;
import DAO.UsuarioDAO.Usuario;
import UTIL.Sesion;
import java.awt.*;
import java.util.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** CRUD de usuarios y asignación de roles (tabla intermedia Seg_UsuarioRol). */
public class FrmUsuarios extends JInternalFrame {
    private final UsuarioDAO dao = new UsuarioDAO();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new String[]{"Usuario", "Empleado", "Email", "Roles", "Activo", "Bloqueado"}, 0) {
        @Override public boolean isCellEditable(int f, int c) { return false; }
    };
    private final JTable tabla = new JTable(modelo);
    private final JTextField nombre = new JTextField(20);
    private final JTextField email = new JTextField(20);
    private final JPasswordField clave = new JPasswordField(20);
    private final JComboBox<String> empleado = new JComboBox<String>();
    private final JCheckBox activo = new JCheckBox("Activo", true);
    private final JCheckBox bloqueado = new JCheckBox("Bloqueado");
    private final Map<Integer, JCheckBox> roles = new LinkedHashMap<Integer, JCheckBox>();
    private final List<Integer> idsEmpleado = new ArrayList<Integer>();
    private final JButton guardar = new JButton("Guardar");
    private final JButton eliminar = new JButton("Eliminar");
    private List<Usuario> usuarios = new ArrayList<Usuario>();
    private Usuario actual;

    public FrmUsuarios() {
        super("Usuarios y roles", true, true, true, true);
        if (!Sesion.puede("Seguridad", 'V')) throw new SecurityException("Sin acceso a Seguridad.");
        setLayout(new BorderLayout(8, 8));
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabla.getSelectedRow() >= 0) {
                mostrar(usuarios.get(tabla.getSelectedRow()));
            }
        });
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel campos = new JPanel(new GridLayout(5, 2, 8, 6));
        campos.add(new JLabel("Usuario:"));
        campos.add(nombre);
        campos.add(new JLabel("Contraseña (vacía = no cambia):"));
        campos.add(clave);
        campos.add(new JLabel("Empleado:"));
        campos.add(empleado);
        campos.add(new JLabel("Email:"));
        campos.add(email);
        campos.add(activo);
        campos.add(bloqueado);
        JPanel panelRoles = new JPanel(new GridLayout(0, 1));
        panelRoles.setBorder(BorderFactory.createTitledBorder("Roles"));

        JButton nuevo = new JButton("Nuevo");
        nuevo.addActionListener(e -> limpiar());
        guardar.addActionListener(e -> guardar());
        eliminar.addActionListener(e -> eliminar());
        JPanel botones = new JPanel();
        botones.add(nuevo);
        botones.add(guardar);
        botones.add(eliminar);

        JPanel formulario = new JPanel(new BorderLayout(10, 6));
        formulario.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        formulario.add(campos, BorderLayout.CENTER);
        formulario.add(panelRoles, BorderLayout.EAST);
        formulario.add(botones, BorderLayout.SOUTH);
        add(formulario, BorderLayout.SOUTH);

        try {
            for (Map.Entry<Integer, String> r : dao.roles().entrySet()) {
                JCheckBox caja = new JCheckBox(r.getValue());
                roles.put(r.getKey(), caja);
                panelRoles.add(caja);
            }
            for (Map.Entry<Integer, String> e : dao.empleados().entrySet()) {
                idsEmpleado.add(e.getKey());
                empleado.addItem(e.getKey() + " - " + e.getValue());
            }
            recargar();
        } catch (Exception ex) {
            error(ex);
        }
        setSize(900, 540);
    }

    private void recargar() throws Exception {
        usuarios = dao.listar();
        modelo.setRowCount(0);
        for (Usuario u : usuarios) {
            modelo.addRow(new Object[]{u.nombre, u.empleado, u.email,
                String.join(", ", u.roles.values()), u.activo ? "Sí" : "No", u.bloqueado ? "Sí" : "No"});
        }
        limpiar();
    }

    private void mostrar(Usuario u) {
        actual = u;
        nombre.setText(u.nombre);
        email.setText(u.email);
        clave.setText("");
        empleado.setSelectedIndex(u.idEmpleado == null ? -1 : idsEmpleado.indexOf(u.idEmpleado));
        activo.setSelected(u.activo);
        bloqueado.setSelected(u.bloqueado);
        bloqueado.setEnabled(true);
        for (Map.Entry<Integer, JCheckBox> r : roles.entrySet()) {
            r.getValue().setSelected(u.roles.containsKey(r.getKey()));
        }
        guardar.setEnabled(Sesion.puede("Seguridad", 'E'));
        eliminar.setEnabled(Sesion.puede("Seguridad", 'D'));
    }

    private void limpiar() {
        actual = null;
        tabla.clearSelection();
        nombre.setText("");
        email.setText("");
        clave.setText("");
        empleado.setSelectedIndex(-1);
        activo.setSelected(true);
        bloqueado.setSelected(false);
        bloqueado.setEnabled(false);
        for (JCheckBox caja : roles.values()) caja.setSelected(false);
        guardar.setEnabled(Sesion.puede("Seguridad", 'C'));
        eliminar.setEnabled(false);
    }

    private void guardar() {
        Usuario u = new Usuario();
        u.id = actual == null ? 0 : actual.id;
        u.nombre = nombre.getText();
        u.email = email.getText();
        u.idEmpleado = empleado.getSelectedIndex() < 0 ? null : idsEmpleado.get(empleado.getSelectedIndex());
        u.activo = activo.isSelected();
        u.bloqueado = bloqueado.isSelected();
        Set<Integer> elegidos = new LinkedHashSet<Integer>();
        for (Map.Entry<Integer, JCheckBox> r : roles.entrySet()) {
            if (r.getValue().isSelected()) elegidos.add(r.getKey());
        }
        char[] pwd = clave.getPassword();
        try {
            dao.guardar(u, pwd, elegidos);
            recargar();
            JOptionPane.showMessageDialog(this, "Usuario guardado.");
        } catch (Exception ex) {
            error(ex);
        } finally {
            Arrays.fill(pwd, '\0');
        }
    }

    private void eliminar() {
        if (actual == null || JOptionPane.showConfirmDialog(this, "¿Eliminar el usuario " + actual.nombre + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            dao.eliminar(actual.id);
            recargar();
        } catch (Exception ex) {
            error(ex);
        }
    }

    private void error(Exception ex) {
        JOptionPane.showMessageDialog(this, ex.getMessage(), "Usuarios", JOptionPane.ERROR_MESSAGE);
    }
}
