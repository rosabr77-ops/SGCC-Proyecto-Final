
package sgcc;

public class PruebaConexion {

    public static void main(String[] args) {

        try {

            System.out.println("==============================");
            System.out.println("PRUEBA DE CONEXION SGCC");
            System.out.println("==============================");

            ConexionCliente cliente =
                    new ConexionCliente();

            Solicitud solicitud =
                    new Solicitud("PING");

            System.out.println("Enviando solicitud al servidor...");

            Respuesta respuesta =
                    cliente.enviar(solicitud);

            System.out.println("Respuesta recibida:");
            System.out.println("Exitosa: " + respuesta.isExitosa());
            System.out.println("Mensaje: " + respuesta.getMensaje());

            if (respuesta.isExitosa()) {

                System.out.println(
                        "COMUNICACION EXITOSA");

            } else {

                System.out.println(
                        "COMUNICACION NO EXITOSA");
            }

        } catch (Exception ex) {

            System.err.println(
                    "Error: " + ex.getMessage());
        }
    }
}
