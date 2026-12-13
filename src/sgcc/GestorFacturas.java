package sgcc;

import java.io.Serializable;import java.util.*;
public class GestorFacturas implements Serializable {private static final long serialVersionUID=1L;private final List<Factura> facturas=new ArrayList<>();
 public void crear(Factura f){if(buscar(f.getNumero())!=null)throw new IllegalArgumentException("Número de factura duplicado");facturas.add(f);}public Factura buscar(String numero){for(Factura f:facturas)if(f.getNumero().equalsIgnoreCase(numero.trim()))return f;return null;}public List<Factura> listar(){return Collections.unmodifiableList(facturas);}public List<Factura> listarVencidas(){List<Factura> r=new ArrayList<>();for(Factura f:facturas)if(f.estaVencida())r.add(f);return r;}
}