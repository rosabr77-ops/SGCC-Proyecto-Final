package sgcc;

import java.io.Serializable;import java.math.BigDecimal;import java.time.LocalDate;
public class Pago implements Serializable {private static final long serialVersionUID=1L;private final String id,factura,referencia;private final LocalDate fecha;private final BigDecimal monto;
 public Pago(String id,String factura,LocalDate fecha,BigDecimal monto,String referencia){this.id=id;this.factura=factura;this.fecha=fecha;this.monto=monto;this.referencia=referencia;}
 public String getId(){return id;}public String getFactura(){return factura;}public LocalDate getFecha(){return fecha;}public BigDecimal getMonto(){return monto;}public String getReferencia(){return referencia;}
}