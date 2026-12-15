
package sgcc;

import java.io.Serializable;

public class Solicitud implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String operacion;
    private final Object[] parametros;

    public Solicitud(String operacion,
                     Object... parametros) {

        this.operacion = operacion;
        this.parametros = parametros.clone();
    }

    public String getOperacion() {

        return operacion;
    }

    public Object[] getParametros() {

        return parametros.clone();
    }
}
