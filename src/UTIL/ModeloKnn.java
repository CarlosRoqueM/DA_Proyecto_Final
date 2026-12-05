package UTIL;
import java.util.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
/** KNN supervisado educativo: predicción aproximada de categoría de rol a partir de habilidades, meses de experiencia y contratos previos.
 * NO es una decisión de contratación o promoción. No almacena nombres ni IDs de empleados. */
public final class ModeloKnn {
    public static final class Ejemplo {
        public final double[] x; public final int rol; public final String descripcion;
        public Ejemplo(double[] x, int rol, String desc) {
            if (x==null||x.length!=3||rol<=0)throw new IllegalArgumentException("Ejemplo inválido");
            this.x=x.clone();this.rol=rol;this.descripcion=desc;
        }
    }
    public static final class Prediccion {
        public final int rol; public final String descripcion; public final int vecinos, coincidencias;
        public Prediccion(int r,String d,int k,int n){rol=r;descripcion=d;vecinos=k;coincidencias=n;}
    }
    private final List<Ejemplo> ejemplos=new ArrayList<Ejemplo>();
    private final double[] minimo=new double[3], rango=new double[3];
    private int k;
    private double exactitud;
    public ModeloKnn(List<Ejemplo> datos) {
        if(datos==null||datos.size()<4)throw new IllegalArgumentException("Se necesitan al menos 4 contratos con datos completos.");
        Set<Integer> etiquetas=new HashSet<Integer>();
        for(Ejemplo e:datos){
            for(double v:e.x)if(!Double.isFinite(v)||v<0)throw new IllegalArgumentException("Características inválidas");
            etiquetas.add(e.rol);ejemplos.add(e);
        }
        if(etiquetas.size()<2)throw new IllegalArgumentException("Se necesitan al menos dos roles distintos.");
        for(int j=0;j<3;j++){
            minimo[j]=Double.POSITIVE_INFINITY;double max=Double.NEGATIVE_INFINITY;
            for(Ejemplo e:ejemplos){minimo[j]=Math.min(minimo[j],e.x[j]);max=Math.max(max,e.x[j]);}
            rango[j]=Math.max(1.0,max-minimo[j]);
        }
        k=1;exactitud=-1;
        int maxK=Math.min(7,ejemplos.size()-1);
        for(int intento=1;intento<=maxK;intento+=2){
            int bien=0;
            for(int i=0;i<ejemplos.size();i++)if(predict(ejemplos.get(i).x,intento,i).rol==ejemplos.get(i).rol)bien++;
            double score=(double)bien/ejemplos.size();
            if(score>exactitud){k=intento;exactitud=score;}
        }
    }
    private double dist(double[] a,double[] b) {
        double suma=0;
        for(int i=0;i<3;i++){double d=(a[i]-b[i])/rango[i];suma+=d*d;}
        return Math.sqrt(suma);
    }
    private Prediccion predict(double[] x,int kActual,int excluir) {
        List<Integer> orden=new ArrayList<Integer>();
        for(int i=0;i<ejemplos.size();i++)if(i!=excluir)orden.add(i);
        orden.sort((a,b)->Double.compare(dist(x,ejemplos.get(a).x),dist(x,ejemplos.get(b).x)));
        int tomar=Math.min(kActual,orden.size());
        Map<Integer,Integer> votos=new HashMap<Integer,Integer>();
        Map<Integer,Double> distancias=new HashMap<Integer,Double>();
        Map<Integer,String> nombres=new HashMap<Integer,String>();
        for(int n=0;n<tomar;n++){
            Ejemplo e=ejemplos.get(orden.get(n));
            votos.put(e.rol,votos.getOrDefault(e.rol,0)+1);
            distancias.put(e.rol,distancias.getOrDefault(e.rol,0.0)+dist(x,e.x));
            nombres.put(e.rol,e.descripcion);
        }
        int mejor=-1,votosMejor=-1; double distanciaMejor=Double.POSITIVE_INFINITY;
        for(Integer rol:votos.keySet()) {
            int cantidad=votos.get(rol);double d=distancias.get(rol);
            if(cantidad>votosMejor||(cantidad==votosMejor && d<distanciaMejor)
                ||(cantidad==votosMejor&&d==distanciaMejor&&rol<mejor)){
                mejor=rol;votosMejor=cantidad;distanciaMejor=d;
            }
        }
        return new Prediccion(mejor,nombres.get(mejor),tomar,votosMejor);
    }
    public Prediccion predecir(double[] x) {
        if(x==null||x.length!=3)throw new IllegalArgumentException("Ingrese exactamente 3 características");
        for(double v:x)if(!Double.isFinite(v)||v<0)throw new IllegalArgumentException("Los valores deben ser números no negativos");
        return predict(x,k,-1);
    }
    public int getK(){return k;}
    public int size(){return ejemplos.size();}
    public double getExactitud(){return exactitud;}
    public void guardar(File archivo) throws IOException {
        try(PrintWriter w=new PrintWriter(new OutputStreamWriter(new FileOutputStream(archivo),StandardCharsets.UTF_8))){
            w.println("KNN_RRHH_1");
            for(Ejemplo e:ejemplos){
                String desc=Base64.getEncoder().encodeToString(e.descripcion.getBytes(StandardCharsets.UTF_8));
                w.printf(Locale.ROOT,"%.4f;%.4f;%.4f;%d;%s%n",e.x[0],e.x[1],e.x[2],e.rol,desc);
            }
        }
    }
    public static ModeloKnn cargar(File archivo) throws IOException {
        List<Ejemplo> lista=new ArrayList<Ejemplo>();
        try(BufferedReader r=new BufferedReader(new InputStreamReader(new FileInputStream(archivo),StandardCharsets.UTF_8))){
            if(!"KNN_RRHH_1".equals(r.readLine()))throw new IOException("Formato de modelo incorrecto");
            String linea;
            while((linea=r.readLine())!=null){
                String[] c=linea.split(";",5);
                if(c.length!=5)throw new IOException("Fila dañada en modelo");
                lista.add(new Ejemplo(new double[]{Double.parseDouble(c[0]),Double.parseDouble(c[1]),Double.parseDouble(c[2])},
                    Integer.parseInt(c[3]),new String(Base64.getDecoder().decode(c[4]),StandardCharsets.UTF_8)));
            }
        }
        return new ModeloKnn(lista);
    }
}
