
package sgcc;

import java.io.Serializable;

public class Respuesta implements Serializable {

    private static final long serialVersionUID = 1L;

    private final boolean exitosa;
    private final String mensaje;
    private final Object datos;

    public Respuesta(boolean exitosa,
                     String mensaje,
                     Object datos) {

        this.exitosa = exitosa;
        this.mensaje = mensaje;
        this.datos = datos;
    }

    public boolean isExitosa() {

        return exitosa;
    }

    public String getMensaje() {

        return mensaje;
    }

    public Object getDatos() {

        return datos;
    }
}
