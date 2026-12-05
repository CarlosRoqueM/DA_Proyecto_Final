package UTIL;
import DAO.UsuarioDAO;
import java.util.Arrays;
import javax.swing.*;

/** Run File: crea el primer administrador o le asigna una clave nueva. */
public class CrearAdmin {
    public static void main(String[] args) {
        JTextField nombre = new JTextField("admin", 20), empleado = new JTextField("1", 8);
        JPasswordField password = new JPasswordField(20);
        JPanel form = new JPanel(new java.awt.GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Usuario:")); form.add(nombre);
        form.add(new JLabel("Contraseña (mín. 8):")); form.add(password);
        form.add(new JLabel("IdEmpleado:")); form.add(empleado);
        if (JOptionPane.showConfirmDialog(null, form, "Crear administrador",
                JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        char[] clave = password.getPassword();
        try {
            if (clave.length == 0) throw new IllegalArgumentException("Ingrese una contraseña.");
            new UsuarioDAO().prepararAdmin(nombre.getText().trim(), clave, Integer.parseInt(empleado.getText().trim()));
            JOptionPane.showMessageDialog(null, "Administrador listo. Ejecute el proyecto e inicie sesión.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null, "No se pudo crear: " + ex.getMessage());
        } finally {
            Arrays.fill(clave, '\0');
        }
    }
}
