package sgcc;

import java.io.Serializable;
public class Cliente implements Serializable {
 private static final long serialVersionUID=1L;
 private final String identificacion; private String nombre,correo,telefono; private boolean activo=true;
 public Cliente(String identificacion,String nombre,String correo,String telefono){if(identificacion.isBlank()||nombre.isBlank())throw new IllegalArgumentException("Identificación y nombre son obligatorios");this.identificacion=identificacion.trim();actualizarDatos(nombre,correo,telefono);}
 public void actualizarDatos(String nombre,String correo,String telefono){if(nombre==null||nombre.isBlank())throw new IllegalArgumentException("Nombre obligatorio");this.nombre=nombre.trim();this.correo=correo.trim();this.telefono=telefono.trim();}
 public String getIdentificacion(){return identificacion;} public String getNombre(){return nombre;}public String getCorreo(){return correo;}public String getTelefono(){return telefono;}public boolean isActivo(){return activo;}public void setActivo(boolean b){activo=b;}public String toString(){return identificacion+" - "+nombre;}
}