package sgcc;

import java.math.BigDecimal;
public class ReporteCartera {private final GestorFacturas gestor;public ReporteCartera(GestorFacturas g){gestor=g;}public BigDecimal saldoTotal(){BigDecimal t=BigDecimal.ZERO;for(Factura f:gestor.listar())t=t.add(f.calcularSaldo());return t;}public int vencidas(){return gestor.listarVencidas().size();}}
