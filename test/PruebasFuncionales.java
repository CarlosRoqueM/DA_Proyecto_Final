import UTIL.ModeloKnn;
import UTIL.Jwt;
import UTIL.Sesion;
import java.util.*;
import java.io.*;
/** Autopruebas sin SQL ni GUI; otras pruebas requieren servidor y evidencias manuales. */
public final class PruebasFuncionales {
    private static int ok;
    private static void check(boolean b,String mensaje){if(!b)throw new AssertionError(mensaje);ok++;}
    public static void main(String[] args)throws Exception {
        String token=Jwt.crear(1,"test",Arrays.asList("Empleado"),60);
        check(Jwt.valido(token),"JWT válido");
        check(!Jwt.valido(token.substring(0,token.length()-2)+(token.endsWith("AA")?"BB":"AA")),"Firma alterada rechazada");
        check(!Jwt.valido(Jwt.crear(1,"test",Arrays.asList("Empleado"),-1)),"JWT vencido rechazado");
        String guardado=Jwt.crearClave("ClaveDePrueba1".toCharArray());
        check(Jwt.verificarClave("ClaveDePrueba1".toCharArray(),guardado),"Clave correcta");
        check(!Jwt.verificarClave("otraClave1".toCharArray(),guardado),"Clave incorrecta rechazada");
        check(!guardado.contains("ClaveDePrueba1")&&guardado.length()<600,"Clave no visible y cabe en la columna");
        Sesion.cerrar();check(!Sesion.puedeEntrenar(),"Anónimo no entrena");
        Map<String,String> permisos=Collections.singletonMap("Seguridad","V");
        Sesion.iniciar(1,"test",Arrays.asList("Empleado"),permisos);check(!Sesion.puedeEntrenar(),"Empleado no entrena");
        check(Sesion.puede("Seguridad",'V')&&!Sesion.puede("Seguridad",'C'),"Permisos por acción");
        Sesion.iniciar(1,"test",Arrays.asList("Gerente RRHH"),permisos);check(Sesion.puedeEntrenar(),"Gerente entrena");
        Sesion.iniciar(1,"test",Arrays.asList("Administrador"),permisos);check(Sesion.puedeEntrenar(),"Admin entrena");
        List<ModeloKnn.Ejemplo> filas=Arrays.asList(
           new ModeloKnn.Ejemplo(new double[]{1,3,0},1,"Inicial"),
           new ModeloKnn.Ejemplo(new double[]{2,4,0},1,"Inicial"),
           new ModeloKnn.Ejemplo(new double[]{8,72,4},2,"Senior"),
           new ModeloKnn.Ejemplo(new double[]{9,80,5},2,"Senior"));
        ModeloKnn modelo=new ModeloKnn(filas);
        check(modelo.predecir(new double[]{1,3,0}).rol==1,"KNN clase inicial");
        check(modelo.predecir(new double[]{9,78,5}).rol==2,"KNN clase senior");
        check(modelo.getExactitud()>=0 && modelo.getExactitud()<=1,"Exactitud dentro de rango");
        File temporal=File.createTempFile("knn_test", ".csv");
        try{modelo.guardar(temporal);check(ModeloKnn.cargar(temporal).predecir(new double[]{1,3,0}).rol==1,"Persistencia KNN");}
        finally{temporal.delete();}
        check(java.time.LocalDate.parse("2026-02-28").getDayOfMonth()==28,"Fecha válida");
        boolean fallo=false;try{java.time.LocalDate.parse("2026-02-30");}catch(Exception ex){fallo=true;}
        check(fallo,"Fecha inexistente rechazada");
        System.out.println("PRUEBAS SUPERADAS: " + ok);
        Sesion.cerrar();
    }
}
