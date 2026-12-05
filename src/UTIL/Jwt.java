package UTIL;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

/**
 * JWT HS256 mínimo para la sesión de la aplicación de escritorio.
 * La llave se genera al iniciar y solo vive en memoria: al cerrar, el token deja de valer.
 */
public final class Jwt {
    private static final byte[] LLAVE = new byte[32];
    static { new SecureRandom().nextBytes(LLAVE); }
    private static final String CABECERA = codificar("{\"alg\":\"HS256\",\"typ\":\"JWT\"}");
    private static final Pattern EXP = Pattern.compile("\"exp\":(\\d+)\\}$");
    private Jwt() {}

    public static String crear(int idUsuario, String usuario, Iterable<String> roles, long segundos) {
        StringBuilder lista = new StringBuilder();
        for (String r : roles) {
            if (lista.length() > 0) lista.append(',');
            lista.append(texto(r));
        }
        long ahora = System.currentTimeMillis() / 1000;
        String cuerpo = "{\"sub\":" + idUsuario + ",\"usr\":" + texto(usuario)
                + ",\"roles\":[" + lista + "],\"iat\":" + ahora + ",\"exp\":" + (ahora + segundos) + "}";
        String datos = CABECERA + "." + codificar(cuerpo);
        return datos + "." + firmar(datos);
    }

    /** true si la firma es correcta y el token no ha vencido. */
    public static boolean valido(String token) {
        if (token == null) return false;
        String[] p = token.split("\\.");
        if (p.length != 3 || !p[0].equals(CABECERA)) return false;
        byte[] esperada = firmar(p[0] + "." + p[1]).getBytes(StandardCharsets.US_ASCII);
        if (!MessageDigest.isEqual(esperada, p[2].getBytes(StandardCharsets.US_ASCII))) return false;
        Matcher m = EXP.matcher(new String(Base64.getUrlDecoder().decode(p[1]), StandardCharsets.UTF_8));
        return m.find() && Long.parseLong(m.group(1)) > System.currentTimeMillis() / 1000;
    }

    /**
     * Valor que se guarda en Seg_Usuario.ClaveHash: un JWT firmado con la propia contraseña.
     * La contraseña no va dentro del token; solo quien la conoce reproduce la firma.
     */
    public static String crearClave(char[] clave) {
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        String datos = CABECERA + "." + codificar("{\"salt\":\""
                + Base64.getUrlEncoder().withoutPadding().encodeToString(sal) + "\"}");
        return datos + "." + firmar(datos, bytes(clave));
    }

    public static boolean verificarClave(char[] clave, String guardado) {
        if (guardado == null || clave.length == 0) return false;
        String[] p = guardado.split("\\.");
        if (p.length != 3) return false;
        return MessageDigest.isEqual(firmar(p[0] + "." + p[1], bytes(clave)).getBytes(StandardCharsets.US_ASCII),
                p[2].getBytes(StandardCharsets.US_ASCII));
    }

    private static byte[] bytes(char[] clave) {
        return new String(clave).getBytes(StandardCharsets.UTF_8);
    }

    private static String texto(String s) {
        return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }
    private static String codificar(String s) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(StandardCharsets.UTF_8));
    }
    private static String firmar(String datos) {
        return firmar(datos, LLAVE);
    }
    private static String firmar(String datos, byte[] llave) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(llave, "HmacSHA256"));
            return Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(mac.doFinal(datos.getBytes(StandardCharsets.US_ASCII)));
        } catch (java.security.GeneralSecurityException ex) {
            throw new IllegalStateException(ex);
        }
    }
}
