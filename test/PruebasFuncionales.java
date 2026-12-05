import UTIL.ModeloKnn;
import UTIL.SeguridadClaves;
import UTIL.Sesion;
import java.util.*;
import java.io.*;
/** Autopruebas sin SQL ni GUI; otras pruebas requieren servidor y evidencias manuales. */
public final class PruebasFuncionales {
    private static int ok;
    private static void check(boolean b,String mensaje){if(!b)throw new AssertionError(mensaje);ok++;}
    public static void main(String[] args)throws Exception {
        char[] clave="EjemploPruebas123!".toCharArray();
        byte[] sal=SeguridadClaves.salNueva(),hash=SeguridadClaves.derivar(clave,sal,SeguridadClaves.ITERACIONES);
        check(SeguridadClaves.verificar(clave,sal,SeguridadClaves.ITERACIONES,hash),"Verificar hash");
        check(!SeguridadClaves.verificar("Incorrecta".toCharArray(),sal,SeguridadClaves.ITERACIONES,hash),"Rechazar clave");
        Sesion.cerrar();check(!Sesion.puedeEntrenar(),"Anónimo no entrena");
        Sesion.iniciar("test","CONSULTA",1);check(!Sesion.puedeEntrenar(),"Consulta no entrena");
        Sesion.iniciar("test","GERENTE_RRHH",1);check(Sesion.puedeEntrenar(),"Gerente entrena");
        Sesion.iniciar("test","ADMIN",1);check(Sesion.puedeEntrenar(),"Admin entrena");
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
