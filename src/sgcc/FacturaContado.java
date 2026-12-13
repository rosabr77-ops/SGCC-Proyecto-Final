package sgcc;

import java.math.BigDecimal;
import java.time.LocalDate;
/** Especialización de factura exigible desde su emisión. */
public class FacturaContado extends Factura {
    private static final long serialVersionUID = 1L;
    public FacturaContado(String numero, String clienteId, LocalDate emision, BigDecimal monto) {
        super(numero, clienteId, emision, emision, monto);
    }
    @Override public String getTipo() { return "Contado"; }
    @Override public String getEstado() {
        if (calcularSaldo().signum() == 0) return "Pagada";
        return "Contado pendiente";
    }
}
