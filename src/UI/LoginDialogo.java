package UI;
import UTIL.Sesion;
import DAO.UsuarioDAO;
import java.awt.*;
import javax.swing.*;
import java.util.Arrays;
/** Entrada antes de abrir el menú principal. */
public class LoginDialogo extends JDialog {
    private final JTextField usuario=new JTextField(20);
    private final JPasswordField clave=new JPasswordField(20);
    private boolean correcto=false;
    private LoginDialogo() {
        super((Frame)null,"Iniciar sesión - BD_RRHH",true);
        JPanel campos=new JPanel(new GridLayout(2,2,10,10));
        campos.setBorder(BorderFactory.createEmptyBorder(18,18,12,18));
        campos.add(new JLabel("Usuario:"));campos.add(usuario);
        campos.add(new JLabel("Contraseña:"));campos.add(clave);
        JButton ingresar=new JButton("Ingresar");
        ingresar.addActionListener(e->validar());
        JButton salir=new JButton("Cancelar");
        salir.addActionListener(e->dispose());
        JPanel botones=new JPanel();botones.add(ingresar);botones.add(salir);
        add(campos,BorderLayout.CENTER);add(botones,BorderLayout.SOUTH);
        getRootPane().setDefaultButton(ingresar);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        pack();setLocationRelativeTo(null);
    }
    private void validar() {
        char[] pwd=clave.getPassword();
        try {
            UsuarioDAO.Identidad identidad=new UsuarioDAO().autenticar(usuario.getText(),pwd);
            if(identidad==null) {JOptionPane.showMessageDialog(this,"Credenciales incorrectas o usuario inactivo.");return;}
            Sesion.iniciar(identidad.usuario,identidad.perfil,identidad.idEmpleado);
            correcto=true;dispose();
        }catch(Exception ex) {
            JOptionPane.showMessageDialog(this,"No se pudo iniciar sesión: " + ex.getMessage()
                + "\nCompruebe las tablas SQL y la configuración de conexión.");
        }finally {Arrays.fill(pwd,'\0');clave.setText("");}
    }
    public static boolean ingresar() {LoginDialogo dlg=new LoginDialogo();dlg.setVisible(true);return dlg.correcto;}
}
