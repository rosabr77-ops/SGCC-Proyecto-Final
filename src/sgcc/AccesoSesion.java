
package sgcc;

import java.io.Serializable;

public class AccesoSesion implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String usuario;
    private final String rol;
    private final String token;

    public AccesoSesion(
            String usuario,
            String rol,
            String token) {

        this.usuario = usuario;
        this.rol = rol;
        this.token = token;
    }

    public String getUsuario() {
        return usuario;
    }

    public String getRol() {
        return rol;
    }

    public String getToken() {
        return token;
    }
}

