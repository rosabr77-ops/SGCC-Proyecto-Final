
package sgcc;

import java.util.List;
import java.util.UUID;

public class PruebaClientesServidor {

    public static void main(String[] args) {

        try {

            ConexionCliente conexion = new ConexionCliente();

            Respuesta login = conexion.enviar(
                    new Solicitud("LOGIN", "admin", "admin123"));

            if (!login.isExitosa()) {
                throw new IllegalStateException(login.getMensaje());
            }

            AccesoSesion acceso =
                    (AccesoSesion) login.getDatos();

            String token = acceso.getToken();

            String id = "CLI-" + UUID.randomUUID()
                    .toString().substring(0, 8);

            System.out.println("SESION AUTORIZADA");

            verificar(conexion.enviar(
                    new Solicitud("CLIENTE_AGREGAR",
                            token, id,
                            "Cliente remoto",
                            "cliente@ejemplo.com",
                            "88888888")));

            Respuesta busqueda = conexion.enviar(
                    new Solicitud("CLIENTE_BUSCAR",
                            token, id));

            verificar(busqueda);

            Cliente cliente = (Cliente) busqueda.getDatos();

            if (cliente == null) {
                throw new IllegalStateException(
                        "Cliente no encontrado");
            }

            System.out.println(
                    "Cliente: " + cliente.getNombre());

            verificar(conexion.enviar(
                    new Solicitud("CLIENTE_ACTUALIZAR",
                            token, id,
                            "Cliente remoto actualizado",
                            "cliente@ejemplo.com",
                            "88888888")));

            Respuesta consulta = conexion.enviar(
                    new Solicitud("CLIENTE_LISTAR", token));

            verificar(consulta);

            List<?> clientes = (List<?>) consulta.getDatos();

            boolean actualizado = clientes.stream()
                    .anyMatch(c -> c instanceof Cliente cli
                        && id.equalsIgnoreCase(
                                cli.getIdentificacion())
                        && "Cliente remoto actualizado"
                                .equals(cli.getNombre()));

            if (!actualizado) {
                throw new IllegalStateException(
                        "No se confirmo la actualizacion");
            }

            System.out.println(
                    "Total clientes: " + clientes.size());

            verificar(conexion.enviar(
                    new Solicitud("LOGOUT", token)));

            Respuesta bloqueada = conexion.enviar(
                    new Solicitud("CLIENTE_LISTAR", token));

            if (bloqueada.isExitosa()
                    || !"Sesion invalida o vencida"
                        .equals(bloqueada.getMensaje())) {

                throw new IllegalStateException(
                        "Error en el control de sesiones");
            }

            System.out.println(
                    "Acceso posterior al cierre: DENEGADO");

            System.out.println(
                    "TODAS LAS PRUEBAS EXITOSAS");

        } catch (Exception ex) {

            throw new IllegalStateException(
                    "Prueba fallida: " + ex.getMessage(), ex);
        }
    }

    private static void verificar(Respuesta respuesta) {

        if (!respuesta.isExitosa()) {

            throw new IllegalStateException(
                    respuesta.getMensaje());
        }

        System.out.println(respuesta.getMensaje());
    }
}
