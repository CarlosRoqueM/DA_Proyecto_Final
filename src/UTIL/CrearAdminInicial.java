package UTIL;
import DAO.UsuarioDAO;
import javax.swing.*;
import java.util.Arrays;
/** Ejecutar UNA vez tras aplicar sql/02_usuarios.sql y registrar un Empleado. */
public class CrearAdminInicial {
    public static void main(String[] args) {
        JTextField id=new JTextField(8), nombre=new JTextField(20);
        JPasswordField password=new JPasswordField(20);
        JPanel formulario=new JPanel(new java.awt.GridLayout(3,2,8,8));
        formulario.add(new JLabel("IdEmpleado existente:"));formulario.add(id);
        formulario.add(new JLabel("Nombre de usuario:"));formulario.add(nombre);
        formulario.add(new JLabel("Contraseña (mín. 12):"));formulario.add(password);
        if (JOptionPane.showConfirmDialog(null,formulario,"Crear primer administrador",JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        char[] clave=password.getPassword();
        try {new UsuarioDAO().crearAdminInicial(Integer.parseInt(id.getText()),nombre.getText(),clave);
            JOptionPane.showMessageDialog(null,"Primer administrador creado. Abra la aplicación.");}
        catch(Exception ex) {JOptionPane.showMessageDialog(null,"No se creó el administrador: "+ex.getMessage());}
        finally {Arrays.fill(clave,'\0');}
    }
}
