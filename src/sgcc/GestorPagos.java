package sgcc;

import java.io.Serializable;import java.math.BigDecimal;import java.time.LocalDate;import java.util.*;
public class GestorPagos implements Serializable {private static final long serialVersionUID=1L;private final List<Pago> pagos=new ArrayList<>();
 public Pago aplicarPago(Factura f,BigDecimal monto,String referencia){if(referencia==null||referencia.isBlank())throw new IllegalArgumentException("Referencia obligatoria");f.aplicar(monto);Pago p=new Pago(UUID.randomUUID().toString(),f.getNumero(),LocalDate.now(),monto,referencia.trim());pagos.add(p);return p;}public List<Pago> listarPorFactura(String n){List<Pago> r=new ArrayList<>();for(Pago p:pagos)if(p.getFactura().equalsIgnoreCase(n))r.add(p);return r;}
}