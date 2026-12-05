package UI;
import DAO.UsuarioDAO;
import UTIL.Sesion;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
/** Alta de usuarios autorizada únicamente a ADMIN. */
public class FrmUsuarios extends JInternalFrame {
    private final JTextField empleado=new JTextField(12);
    private final JTextField nombre=new JTextField(20);
    private final JPasswordField password=new JPasswordField(20);
    private final JComboBox<String> perfil=new JComboBox<String>(new String[]{"CONSULTA","GERENTE_RRHH","ADMIN"});
    public FrmUsuarios() {
        super("Alta de usuarios - BD_RRHH",true,true,true,true);
        if (!"ADMIN".equals(Sesion.perfil())) throw new SecurityException("Solo ADMIN puede registrar usuarios.");
        setLayout(new BorderLayout());
        JPanel campos=new JPanel(new GridLayout(4,2,8,8));
        campos.setBorder(BorderFactory.createEmptyBorder(15,15,15,15));
        campos.add(new JLabel("IdEmpleado existente:"));campos.add(empleado);
        campos.add(new JLabel("Usuario:"));campos.add(nombre);
        campos.add(new JLabel("Contraseña (12+ caracteres):"));campos.add(password);
        campos.add(new JLabel("Perfil de acceso:"));campos.add(perfil);
        add(campos,BorderLayout.CENTER);
        JButton guardar=new JButton("Registrar usuario");
        guardar.addActionListener(evt->registrar());
        JPanel botones=new JPanel();botones.add(guardar);add(botones,BorderLayout.SOUTH);
        setSize(485,290);
    }
    private void registrar() {
        char[] clave=password.getPassword();
        try {
            new UsuarioDAO().crearUsuario(Integer.parseInt(empleado.getText().trim()),nombre.getText().trim(),clave,(String)perfil.getSelectedItem());
            JOptionPane.showMessageDialog(this,"Usuario creado correctamente.");
            empleado.setText("");nombre.setText("");password.setText("");
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"No se pudo registrar: " + ex.getMessage());}
        finally {Arrays.fill(clave,'\0');}
    }
}
