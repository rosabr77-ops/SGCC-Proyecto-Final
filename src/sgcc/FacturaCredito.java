package sgcc;

import java.math.BigDecimal;
import java.time.LocalDate;
/** Especialización de factura con vencimiento a plazo. */
public class FacturaCredito extends Factura {
    private static final long serialVersionUID = 1L;
    public FacturaCredito(String numero, String clienteId, LocalDate emision,
                          LocalDate vencimiento, BigDecimal monto) {
        super(numero, clienteId, emision, vencimiento, monto);
    }
    @Override public String getTipo() { return "Crédito"; }
    @Override public String getEstado() {
        if (calcularSaldo().signum() == 0) return "Pagada";
        return estaVencida() ? "Crédito vencido" : "Crédito vigente";
    }
}
