package UTIL;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.Arrays;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
/** PBKDF2 + sal aleatoria, sin contraseñas en texto plano. */
public final class SeguridadClaves {
    public static final int ITERACIONES = 210000;
    private SeguridadClaves() {}
    public static byte[] salNueva() { byte[] sal=new byte[16]; new SecureRandom().nextBytes(sal); return sal; }
    public static byte[] derivar(char[] clave, byte[] sal, int iter) throws Exception {
        PBEKeySpec spec = new PBEKeySpec(clave, sal, iter, 256);
        try { return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded(); }
        finally { spec.clearPassword(); }
    }
    public static boolean verificar(char[] clave, byte[] sal, int iter, byte[] esperado) throws Exception {
        byte[] actual=derivar(clave,sal,iter);
        try { return MessageDigest.isEqual(actual, esperado); }
        finally { Arrays.fill(actual,(byte)0); }
    }
}
