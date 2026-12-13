package sgcc;

import java.io.Serializable;import java.math.BigDecimal;import java.time.LocalDate;import java.time.temporal.ChronoUnit;
public class Factura implements Serializable {
 private static final long serialVersionUID=1L;
 private final String numero,clienteId;private final LocalDate emision,vencimiento;private final BigDecimal montoOriginal;private BigDecimal pagado=BigDecimal.ZERO;
 public Factura(String numero,String clienteId,LocalDate emision,LocalDate vencimiento,BigDecimal monto){if(numero.isBlank()||clienteId.isBlank()||monto.compareTo(BigDecimal.ZERO)<=0||vencimiento.isBefore(emision))throw new IllegalArgumentException("Datos de factura inválidos");this.numero=numero.trim();this.clienteId=clienteId;this.emision=emision;this.vencimiento=vencimiento;this.montoOriginal=monto.setScale(2,java.math.RoundingMode.HALF_UP);}
 public String getTipo(){return "General";}
 public BigDecimal calcularSaldo(){return montoOriginal.subtract(pagado);}public long calcularDiasMora(){return estaVencida()?ChronoUnit.DAYS.between(vencimiento,LocalDate.now()):0;}public boolean estaVencida(){return calcularSaldo().signum()>0&&LocalDate.now().isAfter(vencimiento);}public String getEstado(){return calcularSaldo().signum()==0?"Pagada":estaVencida()?"Vencida":"Pendiente";}
 public void aplicar(BigDecimal monto){if(monto==null||monto.signum()<=0||monto.compareTo(calcularSaldo())>0)throw new PagoInvalidoException("El pago debe ser positivo y no superar el saldo");pagado=pagado.add(monto);}
 public String getNumero(){return numero;}public String getClienteId(){return clienteId;}public LocalDate getEmision(){return emision;}public LocalDate getVencimiento(){return vencimiento;}public BigDecimal getMontoOriginal(){return montoOriginal;}
}