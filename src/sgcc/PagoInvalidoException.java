package sgcc;
/** Error de negocio al intentar aplicar un abono inválido. */
public class PagoInvalidoException extends IllegalArgumentException {
    public PagoInvalidoException(String mensaje) { super(mensaje); }
}
