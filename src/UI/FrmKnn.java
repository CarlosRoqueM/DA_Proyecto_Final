package UI;
import UTIL.*;
import javax.swing.*;
import java.awt.*;
/** Interfaz académica KNN. No usar para decisiones laborales automatizadas. */
public class FrmKnn extends JInternalFrame {
    private final JTextField habilidades=new JTextField("2",8);
    private final JTextField meses=new JTextField("12",8);
    private final JTextField previos=new JTextField("1",8);
    private final JTextArea salida=new JTextArea(12,48);
    public FrmKnn(){
        super("KNN - Predicción educativa de rol",true,true,true,true);
        setLayout(new BorderLayout(8,8));
        JLabel titulo=new JLabel("KNN: categoría de rol aproximada (uso académico)");
        titulo.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));
        add(titulo,BorderLayout.NORTH);
        JPanel superior=new JPanel(new GridLayout(4,2,6,6));
        superior.setBorder(BorderFactory.createEmptyBorder(5,15,10,15));
        superior.add(new JLabel("Número de habilidades del perfil:"));superior.add(habilidades);
        superior.add(new JLabel("Meses de experiencia laboral:"));superior.add(meses);
        superior.add(new JLabel("Contratos anteriores:"));superior.add(previos);
        JButton entrenar=new JButton("Entrenar / evaluar (ADMIN / Gerente RRHH)");
        entrenar.setEnabled(Sesion.puedeEntrenar());
        entrenar.addActionListener(e->entrenar());
        JButton predecir=new JButton("Consultar predicción");
        predecir.addActionListener(e->consultar());
        superior.add(entrenar);superior.add(predecir);
        add(superior,BorderLayout.CENTER);
        JPanel abajo=new JPanel(new BorderLayout());
        salida.setEditable(false);salida.setLineWrap(true);salida.setWrapStyleWord(true);
        abajo.add(new JScrollPane(salida),BorderLayout.CENTER);
        JLabel aviso=new JLabel("Solo demostración de algoritmos: NO utilizar para seleccionar, contratar o promover personal.");
        aviso.setForeground(new Color(140,60,0));
        abajo.add(aviso,BorderLayout.SOUTH);
        add(abajo,BorderLayout.SOUTH);
        setSize(740,480);setVisible(true);
        salida.setText("Sesión: "+Sesion.nombre()+" | Perfil: "+Sesion.perfil()+"\n"
            + "KNN clasifica perfiles hipotéticos a partir de registros históricos de contratos.\n"
            + "Variables: cantidad de habilidades, meses de contrato y contratos anteriores.\n"
            + "La evaluación emplea validación dejando uno fuera (LOOCV).\n");
    }
    private void entrenar(){
        try{
            ModeloKnn m=ServicioKnn.entrenar();
            salida.append(String.format(java.util.Locale.ROOT,
                "\nModelo actualizado. Casos: %d; K: %d; exactitud LOOCV: %.1f%%\nArchivo: modelo_knn.csv\n",
                m.size(),m.getK(),100*m.getExactitud()));
        }catch(Exception ex){error(ex);}
    }
    private void consultar(){
        try{
            double h=valor(habilidades.getText()), m=valor(meses.getText()), c=valor(previos.getText());
            ModeloKnn.Prediccion resultado=ServicioKnn.consultar(h,m,c);
            salida.append("\nClasificación orientativa: "+resultado.descripcion+" (ID rol "+resultado.rol+")\n"
               + "Vecinos: "+resultado.vecinos+"; votos por ese rol: "+resultado.coincidencias+"\n");
        }catch(Exception ex){error(ex);}
    }
    private double valor(String dato){double d=Double.parseDouble(dato.trim());if(!Double.isFinite(d)||d<0)throw new IllegalArgumentException("Valores no negativos requeridos");return d;}
    private void error(Exception ex){JOptionPane.showMessageDialog(this,ex.getMessage(),"KNN",JOptionPane.ERROR_MESSAGE);}
}
