package sgcc;

import java.io.Serializable;import java.util.*;
public class ServicioAutenticacion implements Serializable {private static final long serialVersionUID=1L;private final List<Usuario> usuarios=new ArrayList<>();
 public void agregar(Usuario u){usuarios.add(u);}public Usuario iniciarSesion(String nombre,char[] clave){for(Usuario u:usuarios)if(u.getNombreUsuario().equals(nombre)&&u.autenticar(clave))return u;java.util.Arrays.fill(clave,'\0');return null;}
}