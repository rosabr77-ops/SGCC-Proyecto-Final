package sgcc;

import java.io.*;import java.nio.file.*;
public class Datos implements Serializable {private static final long serialVersionUID=1L;public GestorClientes clientes=new GestorClientes();public GestorFacturas facturas=new GestorFacturas();public GestorPagos pagos=new GestorPagos();public ServicioAutenticacion autenticacion=new ServicioAutenticacion();
 public static Datos cargar(Path ruta){if(Files.exists(ruta))try(ObjectInputStream in=new ObjectInputStream(Files.newInputStream(ruta))){return (Datos)in.readObject();}catch(Exception ex){throw new IllegalStateException("No se pudo leer el archivo de datos: "+ex.getMessage(),ex);}Datos d=new Datos();d.autenticacion.agregar(new Usuario("admin","admin123".toCharArray(),"ADMIN"));return d;}
 public void guardar(Path ruta){try(ObjectOutputStream out=new ObjectOutputStream(Files.newOutputStream(ruta))){out.writeObject(this);}catch(IOException e){throw new IllegalStateException("No se pudo guardar: "+e.getMessage(),e);}}
}