
package sgcc;

import java.io.Serializable;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.security.spec.KeySpec;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;
import java.util.Arrays;
import java.nio.charset.StandardCharsets;

public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String nombreUsuario;
    private final String rol;
    private final String sal;
    private final String hashClave;

    private boolean activo = true;

    // Constructor para nuevos usuarios
    public Usuario(String usuario, char[] clave, String rol) {

        this.nombreUsuario = usuario;
        this.rol = rol;

        byte[] b = new byte[16];

        new SecureRandom().nextBytes(b);

        sal = Base64.getEncoder().encodeToString(b);

        try {
            hashClave = hash(clave, b);
        } finally {
            Arrays.fill(clave, '\0');
        }
    }

    // Constructor para recuperar usuarios desde Derby
    Usuario(String usuario, String rol,
            String sal, String hashClave,
            boolean activo) {

        this.nombreUsuario = usuario;
        this.rol = rol;
        this.sal = sal;
        this.hashClave = hashClave;
        this.activo = activo;
    }

    private static String hash(char[] clave, byte[] sal) {

        PBEKeySpec spec =
            new PBEKeySpec(clave, sal, 120000, 256);

        try {

            byte[] h = SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .getEncoded();

            return Base64.getEncoder().encodeToString(h);

        } catch (Exception e) {

            throw new IllegalStateException(e);

        } finally {

            spec.clearPassword();
        }
    }

    public boolean autenticar(char[] clave) {

        try {

            String h = hash(
                clave,
                Base64.getDecoder().decode(sal)
            );

            return activo && MessageDigest.isEqual(
                h.getBytes(StandardCharsets.UTF_8),
                hashClave.getBytes(StandardCharsets.UTF_8)
            );

        } finally {

            Arrays.fill(clave, '\0');
        }
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getRol() {
        return rol;
    }

    String getSal() {
        return sal;
    }

    String getHashClave() {
        return hashClave;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public boolean tienePermiso(String permiso) {

        return rol.equals("ADMIN")
            || (!permiso.equals("GESTION")
                && rol.equals("SUPERVISOR"))
            || rol.equals("GESTOR");
    }
}
