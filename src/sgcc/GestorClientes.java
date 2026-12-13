package sgcc;

import java.io.Serializable;import java.util.*;
public class GestorClientes implements Serializable {private static final long serialVersionUID=1L;private final List<Cliente> clientes=new ArrayList<>();
 public void agregar(Cliente c){if(buscar(c.getIdentificacion())!=null)throw new IllegalArgumentException("Identificación duplicada");clientes.add(c);}public Cliente buscar(String id){for(Cliente c:clientes)if(c.getIdentificacion().equalsIgnoreCase(id.trim()))return c;return null;}public List<Cliente> listar(){return Collections.unmodifiableList(clientes);}
}