package UTIL;
import DAO.KnnDAO;
import java.io.File;
/** Entrenamiento sólo ADMIN/GERENTE_RRHH; predicción para usuarios autenticados. */
public final class ServicioKnn {
    private static final File ARCHIVO=new File("modelo_knn.csv");
    private ServicioKnn() {}
    public static ModeloKnn entrenar() throws Exception {
        if (!Sesion.puedeEntrenar())throw new SecurityException("Este perfil no puede entrenar el modelo.");
        ModeloKnn m=new ModeloKnn(new KnnDAO().obtenerMuestras());
        m.guardar(ARCHIVO);
        return m;
    }
    public static ModeloKnn.Prediccion consultar(double habilidades, double meses,double previos)throws Exception {
        if (!Sesion.autenticado())throw new SecurityException("Debe iniciar sesión.");
        if(!ARCHIVO.isFile())throw new IllegalStateException("Aún no hay modelo. Un administrador debe entrenarlo primero.");
        return ModeloKnn.cargar(ARCHIVO).predecir(new double[]{habilidades,meses,previos});
    }
}
